package com.pg.service;

import com.pg.entity.*;
import com.pg.repository.*;
import com.pg.util.FeeChannelTxnUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;

/**
 * 월 거래액 약정. 승인(status=10) 거래만 FIAT+QR+CRYPTO 합산하며 패널티 B는
 * shortfall*pct/100 + fixed 이다. usageRate와는 완전히 별도이다.
 */
@Service
public class VolumeCommitmentService {
    public static final String REASON = "MONTHLY_VOLUME_PENALTY";
    private final VolumeCommitmentRepository policyRepo;
    private final VolumeCommitmentResultRepository resultRepo;
    private final CommissionPolicyRepository commissionRepo;
    private final PgAgencyCostPolicyRepository costRepo;
    private final PgTrnsctnRepository txnRepo;
    private final MerchantReceivableRepository receivableRepo;
    private final UrlPayDisplayFxService fx;

    public VolumeCommitmentService(VolumeCommitmentRepository policyRepo,
            VolumeCommitmentResultRepository resultRepo, CommissionPolicyRepository commissionRepo,
            PgAgencyCostPolicyRepository costRepo, PgTrnsctnRepository txnRepo,
            MerchantReceivableRepository receivableRepo, UrlPayDisplayFxService fx) {
        this.policyRepo=policyRepo; this.resultRepo=resultRepo; this.commissionRepo=commissionRepo;
        this.costRepo=costRepo; this.txnRepo=txnRepo; this.receivableRepo=receivableRepo; this.fx=fx;
    }

    public Map<String,Object> merchantPolicy(String merchantId) {
        Effective e = effective(merchantId);
        Map<String,Object> m = new LinkedHashMap<>();
        VolumeCommitment own = policyRepo.findByMerchantId(normKey(merchantId)).orElse(null);
        m.put("merchantId", normKey(merchantId)); m.put("mode", own != null ? own.getMode() : "FOLLOW");
        m.put("monthlyAmount", plain(own != null ? own.getMonthlyAmount() : e.amount));
        m.put("penaltyPct", plain(own != null ? own.getPenaltyPct() : e.pct));
        m.put("penaltyFixed", plain(own != null ? own.getPenaltyFixed() : e.fixed));
        m.put("billingCcy", own != null ? own.getBillingCcy() : e.ccy);
        m.put("exemptMonths", own != null ? nz(own.getExemptMonths()) : e.exempt);
        m.put("effectiveMode", e.use ? "USE" : "UNUSED");
        return m;
    }

    @Transactional
    public Map<String,Object> saveMerchantPolicy(Map<String,Object> body) {
        String mid=normKey(str(body,"merchantId")); if(mid.isBlank()) throw new IllegalArgumentException("merchantId가 필요합니다.");
        VolumeCommitment p=policyRepo.findByMerchantId(mid).orElseGet(VolumeCommitment::new); p.setMerchantId(mid);
        String mode=mode(str(body,"mode"), true); p.setMode(mode);
        p.setMonthlyAmount(nonNegative(body.get("monthlyAmount"))); p.setPenaltyPct(nonNegative(body.get("penaltyPct")));
        p.setPenaltyFixed(nonNegative(body.get("penaltyFixed"))); p.setBillingCcy(ccy(str(body,"billingCcy")));
        p.setExemptMonths(exempt(str(body,"exemptMonths"))); policyRepo.save(p);
        return merchantPolicy(mid);
    }

    /** 첫 차기 정산에서 호출되어 전월 평가·미수금 생성 후 기존 FIFO가 같은 정산에 적용한다. */
    @Transactional
    public void ensurePreviousMonthPenalty(String merchantId, LocalDate settlementDate) {
        if (merchantId == null || merchantId.isBlank()) return;
        YearMonth ym=YearMonth.from(settlementDate != null ? settlementDate : LocalDate.now()).minusMonths(1);
        String key=normKey(merchantId);
        if(resultRepo.findByResultTypeAndTargetKeyAndChannelAndTargetMonth("MERCHANT",key,"ALL",ym.toString()).isPresent()) return;
        Effective e=effective(key); VolumeCommitmentResult r=base("MERCHANT",key,"ALL",ym,e.ccy,e.amount,e.pct,e.fixed);
        if(!e.use || isExempt(e.exempt,ym)) { r.setStatus("EXEMPT"); resultRepo.save(r); return; }
        BigDecimal approved=approved(key,ym,e.ccy,null,null); finish(r,approved);
        if(r.getPayableAmount().signum()>0) {
            MerchantReceivable mr=new MerchantReceivable(); mr.setMerchantId(key); mr.setTitle("월 거래액 약정 미달 패널티");
            mr.setTotalAmount(r.getPayableAmount()); mr.setRemainingAmount(r.getPayableAmount()); mr.setAppliedAmount(BigDecimal.ZERO);
            mr.setStatus("PENDING"); mr.setReasonCode(REASON); mr.setBillingCcy(e.ccy); mr.setCreatedBy("SYSTEM");
            mr.setMemo("VOLUME_PENALTY:"+ym); receivableRepo.save(mr); r.setReceivableId(mr.getId()); r.setStatus("RECEIVABLE");
        } else r.setStatus("NO_SHORTFALL");
        resultRepo.save(r);
    }

    public List<Map<String,Object>> merchantResults() { return maps(resultRepo.findByResultTypeOrderByTargetMonthDescIdDesc("MERCHANT")); }

    /** 원가 약정은 CARD/QR을 분리 평가하고 payable/appplied를 운영 목록에서 추적한다. */
    @Transactional
    public List<Map<String,Object>> costResults(YearMonth month) {
        YearMonth ym=month != null ? month : YearMonth.now().minusMonths(1);
        for(PgAgencyCostPolicy p:costRepo.findAllByOrderByPgCdAsc()) {
            evaluateCost(p,ym,"CARD",p.getVolumeCardMode(),p.getVolumeCardAmount(),p.getVolumeCardPenaltyPct(),p.getVolumeCardPenaltyFixed());
            evaluateCost(p,ym,"QR",p.getVolumeQrMode(),p.getVolumeQrAmount(),p.getVolumeQrPenaltyPct(),p.getVolumeQrPenaltyFixed());
        }
        return maps(resultRepo.findByResultTypeOrderByTargetMonthDescIdDesc("COST"));
    }

    @Transactional
    public void markCostPaid(long id, BigDecimal amount) {
        VolumeCommitmentResult r=resultRepo.findById(id).orElseThrow();
        if(!"COST".equals(r.getResultType())) throw new IllegalArgumentException("원가 약정 행이 아닙니다.");
        BigDecimal a=nonNegative(amount); r.setAppliedAmount(r.getAppliedAmount().add(a));
        r.setStatus(r.getAppliedAmount().compareTo(r.getPayableAmount())>=0?"PAID":"PARTIAL"); r.setAppliedAt(LocalDateTime.now()); resultRepo.save(r);
    }

    private void evaluateCost(PgAgencyCostPolicy p,YearMonth ym,String ch,String rawMode,BigDecimal amount,BigDecimal pct,BigDecimal fixed) {
        if(p==null||p.getPgCd()==null) return; String md=mode(rawMode,false);
        String key=p.getPgCd().trim().toUpperCase(Locale.ROOT);
        if(resultRepo.findByResultTypeAndTargetKeyAndChannelAndTargetMonth("COST",key,ch,ym.toString()).isPresent()) return;
        VolumeCommitmentResult r=base("COST",key,ch,ym,ccy(p.getCurrencyCode()),nz(amount),nz(pct),nz(fixed));
        if(!"USE".equals(md)||isExempt(p.getVolumeExemptMonths(),ym)){r.setStatus("EXEMPT");resultRepo.save(r);return;}
        finish(r,approved(null,ym,r.getBillingCcy(),p,ch)); r.setStatus(r.getPayableAmount().signum()>0?"PAYABLE":"NO_SHORTFALL"); resultRepo.save(r);
    }

    private BigDecimal approved(String merchant,YearMonth ym,String billing,PgAgencyCostPolicy cost,String channel) {
        BigDecimal sum=BigDecimal.ZERO;
        for(PgTrnsctn t:txnRepo.findForSettlement(merchant,ym.atDay(1).atStartOfDay(),ym.plusMonths(1).atDay(1).atStartOfDay().minusNanos(1))) {
            if(!"10".equals(t.getStatus()!=null?t.getStatus().trim():"")) continue;
            if(cost!=null&&!matchesCost(t,cost)) continue;
            if("QR".equals(channel)!=FeeChannelTxnUtil.isQrTxn(t)) continue;
            if("CARD".equals(channel)&&(FeeChannelTxnUtil.isQrTxn(t)||FeeChannelTxnUtil.isCryptoTxn(t))) continue;
            BigDecimal a=nz(t.getAmtKrw()); String from=ccy(t.getCurType());
            if(!from.equals(billing)) a=fx.convertAmount(a,from,billing).orElse(BigDecimal.ZERO);
            sum=sum.add(a);
        }
        return sum.setScale(8,RoundingMode.HALF_UP);
    }
    private static boolean matchesCost(PgTrnsctn t,PgAgencyCostPolicy p) {
        String van=t.getVan()!=null?t.getVan().trim().toUpperCase(Locale.ROOT):"";
        String pg=p.getPgCd()!=null?p.getPgCd().trim().toUpperCase(Locale.ROOT):"";
        String vendor=p.getVendorNm()!=null?p.getVendorNm().trim().toUpperCase(Locale.ROOT):"";
        return van.equals(pg)||van.startsWith(pg+"_")||(!vendor.isBlank()&&(van.equals(vendor)||van.startsWith(vendor+"_")));
    }
    private Effective effective(String mid) {
        VolumeCommitment own=policyRepo.findByMerchantId(normKey(mid)).orElse(null);
        CommissionPolicy hq=commissionRepo.findByScope("DEFAULT").orElse(null);
        String m=own!=null?mode(own.getMode(),true):"FOLLOW"; boolean follow="FOLLOW".equals(m);
        String hm=hq!=null?mode(hq.getVolumeCommitmentMode(),false):"UNUSED";
        return new Effective(follow?"USE".equals(hm):"USE".equals(m),
                follow?nz(hq!=null?hq.getVolumeCommitmentAmount():null):nz(own.getMonthlyAmount()),
                follow?nz(hq!=null?hq.getVolumePenaltyPct():null):nz(own.getPenaltyPct()),
                follow?nz(hq!=null?hq.getVolumePenaltyFixed():null):nz(own.getPenaltyFixed()),
                follow?ccy(hq!=null?hq.getVolumeBillingCcy():null):ccy(own.getBillingCcy()),
                follow?nz(hq!=null?hq.getVolumeExemptMonths():null):nz(own.getExemptMonths()));
    }
    private static VolumeCommitmentResult base(String type,String key,String ch,YearMonth ym,String ccy,BigDecimal amt,BigDecimal pct,BigDecimal fixed){
        VolumeCommitmentResult r=new VolumeCommitmentResult();r.setResultType(type);r.setTargetKey(key);r.setChannel(ch);r.setTargetMonth(ym.toString());
        r.setBillingCcy(ccy);r.setCommittedAmount(nz(amt));r.setPenaltyPct(nz(pct));r.setPenaltyFixed(nz(fixed));return r;
    }
    private static void finish(VolumeCommitmentResult r, BigDecimal approved) {
        r.setApprovedAmount(approved);
        BigDecimal s = r.getCommittedAmount().subtract(approved).max(BigDecimal.ZERO);
        r.setShortfallAmount(s);
        /* 미달 없을 때 고정액만으로 부과하지 않음. 미달 시에만 미달액×% + 고정 */
        if (s.signum() <= 0) {
            r.setPayableAmount(BigDecimal.ZERO);
            return;
        }
        r.setPayableAmount(s.multiply(r.getPenaltyPct())
                .divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP)
                .add(r.getPenaltyFixed())
                .setScale(8, RoundingMode.HALF_UP));
    }
    private static boolean isExempt(String csv,YearMonth ym){return Arrays.stream(nz(csv).split("[,\\s]+")).anyMatch(ym.toString()::equals);}
    private static String exempt(String s){if(s==null||s.isBlank())return "";for(String x:s.split("[,\\s]+"))if(!x.matches("\\d{4}-(0[1-9]|1[0-2])"))throw new IllegalArgumentException("면제월은 YYYY-MM 형식입니다.");return s.trim();}
    private static String mode(String s,boolean follow){String u=s!=null?s.trim().toUpperCase(Locale.ROOT):"";if("USE".equals(u)||"UNUSED".equals(u)||(follow&&"FOLLOW".equals(u)))return u;return follow?"FOLLOW":"UNUSED";}
    /** 빈값·공백·null → 0. 천단위 콤마·공백 제거 후 파싱. */
    private static BigDecimal nonNegative(Object o) {
        if (o == null) return BigDecimal.ZERO;
        String s = o.toString().trim();
        if (s.isEmpty() || "-".equals(s) || "—".equals(s)) return BigDecimal.ZERO;
        s = s.replace(",", "").replace(" ", "").replace("%", "");
        try {
            return new BigDecimal(s).max(BigDecimal.ZERO);
        } catch (Exception e) {
            throw new IllegalArgumentException("금액/비율 형식이 올바르지 않습니다.");
        }
    }
    private static String ccy(String s){String u=s!=null?s.trim().toUpperCase(Locale.ROOT):"KRW";return u.matches("[A-Z]{3}")?u:"KRW";}
    private static String str(Map<String,Object> m,String k){Object v=m!=null?m.get(k):null;return v!=null?v.toString():null;}
    private static String normKey(String s){return s!=null?s.trim():"";} private static BigDecimal nz(BigDecimal v){return v!=null?v:BigDecimal.ZERO;} private static String nz(String v){return v!=null?v:"";} private static String plain(BigDecimal v){return nz(v).stripTrailingZeros().toPlainString();}
    private static List<Map<String,Object>> maps(List<VolumeCommitmentResult> rows){List<Map<String,Object>> out=new ArrayList<>();for(VolumeCommitmentResult r:rows){Map<String,Object>m=new LinkedHashMap<>();m.put("id",r.getId());m.put("type",r.getResultType());m.put("targetKey",r.getTargetKey());m.put("channel",r.getChannel());m.put("targetMonth",r.getTargetMonth());m.put("billingCcy",r.getBillingCcy());m.put("committedAmount",r.getCommittedAmount());m.put("approvedAmount",r.getApprovedAmount());m.put("shortfallAmount",r.getShortfallAmount());m.put("payableAmount",r.getPayableAmount());m.put("appliedAmount",r.getAppliedAmount());m.put("status",r.getStatus());m.put("receivableId",r.getReceivableId());out.add(m);}return out;}
    private record Effective(boolean use,BigDecimal amount,BigDecimal pct,BigDecimal fixed,String ccy,String exempt){}
}
