package com.pg.service;

import com.pg.entity.AppUser;
import com.pg.entity.PgTrnsctn;
import com.pg.integration.pg.PgVendor;
import com.pg.repository.PgTrnsctnRepository;
import com.pg.util.TxnOutcomeReasonApplier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * KSNET 관리자 콘솔에서 이미 취소된 거래를 ICOPAY 상태에 동기화하는 무효 처리.
 * <p>
 * KSNET 취소 API는 호출하지 않는다(이미 KSNET에서 취소된 건에 중복 취소 요청을 막기 위함).
 * 상태를 성공(10) → 무효(40)로 바꾸고, 가맹 통보(PAY_FOLLOW)와 NOTI 무효 미러를 커밋 후 보낸다.
 * 정산 완료 건은 정산 환수 처리가 필요하므로 여기서 처리하지 않는다.
 */
@Service
public class KsnetExternalCancelSyncService {

    static final String ACTION_CODE = "KSNET_EXTERNAL_VOID";

    private final PgTrnsctnRepository trnsctnRepository;
    private final MerchantOutboundNotifyService merchantOutboundNotifyService;
    private final KsnetNotiMirrorService ksnetNotiMirrorService;
    private final OutcomeReasonWarmCoordinator outcomeReasonWarmCoordinator;

    public KsnetExternalCancelSyncService(PgTrnsctnRepository trnsctnRepository,
                                          MerchantOutboundNotifyService merchantOutboundNotifyService,
                                          KsnetNotiMirrorService ksnetNotiMirrorService,
                                          OutcomeReasonWarmCoordinator outcomeReasonWarmCoordinator) {
        this.trnsctnRepository = trnsctnRepository;
        this.merchantOutboundNotifyService = merchantOutboundNotifyService;
        this.ksnetNotiMirrorService = ksnetNotiMirrorService;
        this.outcomeReasonWarmCoordinator = outcomeReasonWarmCoordinator;
    }

    @Transactional
    public Map<String, Object> syncVoid(AppUser user, String trnId, String reason) {
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new IllegalStateException("관리자 전용입니다.");
        }
        if (trnId == null || trnId.isBlank()) {
            throw new IllegalArgumentException("거래번호(trnId)가 필요합니다.");
        }
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("사유(reason)가 필요합니다. 예: KSNET 관리자에서 취소된 건 동기화");
        }
        PgTrnsctn t = trnsctnRepository.findById(trnId.trim())
                .orElseThrow(() -> new IllegalArgumentException("거래를 찾을 수 없습니다."));
        if (!PgVendor.isKsnetFamily(t.getVan())) {
            throw new IllegalStateException("KSNET 거래만 동기화 무효 처리할 수 있습니다.");
        }
        String prevStatus = t.getStatus() != null ? t.getStatus().trim() : "";
        if ("40".equals(prevStatus)) {
            return result(t, prevStatus, "이미 무효(40) 상태입니다.");
        }
        if (!"10".equals(prevStatus)) {
            throw new IllegalStateException("성공(10) 상태 거래만 동기화 무효 처리할 수 있습니다. 현재 상태: " + prevStatus);
        }
        if (t.getSettledYn() != null && "Y".equalsIgnoreCase(t.getSettledYn().trim())) {
            throw new IllegalStateException("정산 완료 거래는 이 기능으로 무효 처리할 수 없습니다. 정산 환수 절차를 사용하세요.");
        }

        String actor = user.getUsername();
        t.setStatus("40");
        t.setPaidAt(null);
        t.setChillPaymentStatus("KSNET external cancel sync");
        Optional<String> recorded = TxnOutcomeReasonApplier.applyIcopayFollowUp(
                t, prevStatus, "40", ACTION_CODE, actor, reason.trim(), null);
        trnsctnRepository.save(t);
        outcomeReasonWarmCoordinator.onRecorded(recorded);

        merchantOutboundNotifyService.scheduleAfterTxnCommit(t, null, "PAY_FOLLOW");
        ksnetNotiMirrorService.scheduleFollowUpAfterCommit(t, "VOID");
        return result(t, "40", "KSNET 외부취소 동기화 무효 처리되었습니다. (KSNET 취소 API 미호출)");
    }

    private static Map<String, Object> result(PgTrnsctn t, String status, String message) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("trnId", t.getTrnId());
        m.put("orderNo", t.getOrderNo());
        m.put("status", status);
        m.put("message", message);
        return m;
    }
}
