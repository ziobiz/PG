package com.pg.service;

import com.pg.entity.PgTrnsctn;
import com.pg.integration.pg.ksnet.KsnetApiClient;
import com.pg.integration.pg.ksnet.KsnetCredentials;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

/**
 * KSNET 실패 사유를 결제창 진행 단계와 거래조회로 구분한다.
 */
@Service
public class KsnetFailureReasonService {

    private static final Logger log = LoggerFactory.getLogger(KsnetFailureReasonService.class);

    private final KsnetApiClient apiClient;
    private final KsnetPaymentService ksnetPaymentService;
    private final KsnetCardEnrichService ksnetCardEnrichService;
    private final OrgLookup orgLookup;

    public KsnetFailureReasonService(KsnetApiClient apiClient,
                                     @Lazy KsnetPaymentService ksnetPaymentService,
                                     KsnetCardEnrichService ksnetCardEnrichService,
                                     com.pg.repository.OrgUnitRepository orgUnitRepository) {
        this.apiClient = apiClient;
        this.ksnetPaymentService = ksnetPaymentService;
        this.ksnetCardEnrichService = ksnetCardEnrichService;
        this.orgLookup = new OrgLookup(orgUnitRepository);
    }

    public record Analyzed(String message, String code, String cardMasked) {}

    public Analyzed analyzeExpired(PgTrnsctn t, int staleMinutes) {
        int minutes = Math.max(5, staleMinutes);
        String stage = t != null && t.getKsnetCheckoutStage() != null ? t.getKsnetCheckoutStage().trim() : "";
        boolean hasCard = t != null && BlockedCustomerService.hasCard(t);
        boolean hasTid = t != null && t.getChillTransactionId() != null && !t.getChillTransactionId().isBlank();

        Map<String, Object> inquiry = inquire(t);
        boolean inquiryOk = inquiry != null && Boolean.TRUE.equals(inquiry.get("ok"));
        boolean inquiryTried = inquiry != null;
        String card = inquiryOk ? str(inquiry.get("cardMasked")) : "";
        String inqMsg = inquiryOk ? str(inquiry.get("message")) : "";
        String inqCode = inquiryOk ? str(inquiry.get("code")) : "";
        boolean approved = inquiryOk && Boolean.TRUE.equals(inquiry.get("approved"));
        boolean found = inquiryOk && inquiryLooksFound(inquiry);

        if (found && approved) {
            return new Analyzed(text(
                    "KSNET 전달 완료 — 거래조회 결과 승인은 확인되었으나 " + minutes + "분 안에 완료 반영이 없어 실패로 정리했습니다"
                            + detail(inqMsg, inqCode),
                    "Delivered to KSNET — inquiry shows approval, but completion was not applied within " + minutes + " minutes"
                            + detail(inqMsg, inqCode),
                    "KSNET 伝達完了 — 照会では承認が確認されましたが、" + minutes + "分以内に完了反映がなく失敗として整理しました"
                            + detail(inqMsg, inqCode),
                    "已送达 KSNET — 查询显示已批准，但 " + minutes + " 分钟内未完成入账，已按失败处理"
                            + detail(inqMsg, inqCode),
                    "ส่งถึง KSNET แล้ว — ผลตรวจสอบพบการอนุมัติ แต่ไม่มีการบันทึกเสร็จสิ้นภายใน " + minutes + " นาที จึงจัดเป็นรายการไม่สำเร็จ"
                            + detail(inqMsg, inqCode)
            ), "KSNET_DELIVERED_APPROVED_UNCONFIRMED", card);
        }
        if (found) {
            return new Analyzed(text(
                    "KSNET 전달 완료, 그러나 승인 실패 — 거래는 기록되었으나 승인되지 않았습니다"
                            + detail(inqMsg, inqCode) + cardNote(hasCard || !card.isBlank()),
                    "Delivered to KSNET, but not approved — a transaction was recorded and approval did not complete"
                            + detail(inqMsg, inqCode) + cardNote(hasCard || !card.isBlank()),
                    "KSNET 伝達完了、しかし承認失敗 — 取引は記録されましたが承認されていません"
                            + detail(inqMsg, inqCode) + cardNote(hasCard || !card.isBlank()),
                    "已送达 KSNET，但批准失败 — 交易已记录但未获批准"
                            + detail(inqMsg, inqCode) + cardNote(hasCard || !card.isBlank()),
                    "ส่งถึง KSNET แล้ว แต่ไม่ได้รับการอนุมัติ — มีการบันทึกรายการแต่ยังไม่อนุมัติ"
                            + detail(inqMsg, inqCode) + cardNote(hasCard || !card.isBlank())
            ), "KSNET_DELIVERED_NOT_APPROVED", card);
        }
        if ("APPROVE_REQUESTED".equals(stage) || hasTid) {
            return new Analyzed(text(
                    "KSNET 전달 완료, 그러나 승인 결과 미수신 — 인증 후 승인 요청 단계까지 진행되었으나 완료 통보가 없습니다"
                            + (inquiryTried && !inquiryOk ? " 거래조회에서도 완료 거래를 확인하지 못했습니다." : " 거래조회에 완료 거래가 없습니다."),
                    "Delivered to KSNET, but approval result was not received — authentication reached the approval request, and no completion notice arrived"
                            + (inquiryTried && !inquiryOk ? " Inquiry could not confirm a completed transaction." : " Inquiry found no completed transaction."),
                    "KSNET 伝達完了、しかし承認結果未受信 — 認証後の承認要求まで進みましたが完了通知がありません"
                            + (inquiryTried && !inquiryOk ? " 照会でも完了取引を確認できませんでした。" : " 照会に完了取引がありません。"),
                    "已送达 KSNET，但未收到批准结果 — 认证后已进入批准请求，但没有完成通知"
                            + (inquiryTried && !inquiryOk ? " 查询未能确认已完成交易。" : " 查询没有已完成交易。"),
                    "ส่งถึง KSNET แล้ว แต่ไม่ได้รับผลอนุมัติ — หลังยืนยันตัวตนถึงขั้นขออนุมัติแล้ว แต่ไม่มีการแจ้งเสร็จสิ้น"
                            + (inquiryTried && !inquiryOk ? " การตรวจสอบยืนยันรายการที่เสร็จสิ้นไม่ได้" : " การตรวจสอบไม่พบรายการที่เสร็จสิ้น")
            ), "KSNET_APPROVE_RESULT_MISSING", card);
        }
        if ("WINDOW_OPENED".equals(stage) || "AUTH_RESULT".equals(stage)) {
            return new Analyzed(text(
                    "KSNET 결제창은 열렸으나 인증 결과 미수신 — 카드정보가 돌아오지 않았고, 거래조회에 완료 거래가 없습니다. 구매자 취소, 인증 중단, 또는 결과 미복귀가 해당합니다.",
                    "KSNET payment window opened, but authentication result was not received — card details were not returned, and inquiry found no completed transaction. This includes buyer cancel, stopped authentication, or a missing return.",
                    "KSNET 決済画面は開きましたが認証結果未受信 — カード情報が戻らず、照会に完了取引がありません。購入者取消、認証中断、結果未復帰が該当します。",
                    "KSNET 支付窗口已打开，但未收到认证结果 — 未返回卡信息，查询没有已完成交易。包括买家取消、认证中断或结果未返回。",
                    "หน้าต่างชำระเงิน KSNET เปิดแล้ว แต่ไม่ได้รับผลการยืนยัน — ไม่มีข้อมูลบัตรกลับมา และไม่พบรายการที่เสร็จสิ้น รวมถึงผู้ซื้อยกเลิก การยืนยันหยุดกลางทาง หรือผลไม่กลับมา"
            ), "KSNET_AUTH_RESULT_MISSING", card);
        }
        if ("PREPARED".equals(stage)) {
            return new Analyzed(text(
                    "KSNET 전달 전 중단 — 결제 요청은 준비되었으나 결제창 호출 기록이 없고, 거래조회에 완료 거래가 없습니다.",
                    "Stopped before delivery to KSNET — the payment request was prepared, the payment window open was not recorded, and inquiry found no completed transaction.",
                    "KSNET 伝達前に中断 — 決済要求は準備されましたが決済画面の呼出記録がなく、照会に完了取引がありません。",
                    "在送达 KSNET 前中断 — 支付请求已准备，但没有支付窗口调用记录，查询没有已完成交易。",
                    "หยุดก่อนส่งถึง KSNET — เตรียมคำขอชำระแล้ว แต่ไม่มีบันทึกการเปิดหน้าต่างชำระเงิน และไม่พบรายการที่เสร็จสิ้น"
            ), "KSNET_NOT_DELIVERED", card);
        }
        return new Analyzed(text(
                "KSNET 인증 결과 미수신 — 결제창 진행 기록이 없는 이전 거래이며, 카드정보가 없고 승인·완료 통보가 없어 실패 처리되었습니다"
                        + (hasCard ? " 저장된 카드정보는 있습니다." : " 카드번호가 없어 인증 결과가 돌아오지 않은 상태로 봅니다."),
                "KSNET authentication result was not received — this earlier transaction has no payment-window progress record, and it failed because approval was not completed"
                        + (hasCard ? " Saved card details are present." : " Card number is absent, so the authentication result is treated as not returned."),
                "KSNET 認証結果未受信 — 決済画面の進行記録がない以前の取引で、承認・完了通知がないため失敗処理しました"
                        + (hasCard ? " 保存済みカード情報があります。" : " カード番号がないため、認証結果が戻っていない状態と見ます。"),
                "未收到 KSNET 认证结果 — 该较早交易没有支付窗口进度记录，因未完成批准而按失败处理"
                        + (hasCard ? " 已保存卡信息。" : " 没有卡号，视为认证结果未返回。"),
                "ไม่ได้รับผลการยืนยัน KSNET — รายการก่อนหน้านี้ไม่มีบันทึกขั้นตอนหน้าต่างชำระเงิน และถือว่าไม่สำเร็จเพราะยังไม่อนุมัติ"
                        + (hasCard ? " มีข้อมูลบัตรที่บันทึกไว้" : " ไม่มีหมายเลขบัตร จึงถือว่าผลการยืนยันยังไม่กลับมา")
        ), "KSNET_AUTH_RESULT_MISSING", card);
    }

    public String authAbortMessage(String reason, PgTrnsctn t) {
        String stage = t != null && t.getKsnetCheckoutStage() != null ? t.getKsnetCheckoutStage().trim() : "";
        boolean opened = "WINDOW_OPENED".equals(stage) || "AUTH_RESULT".equals(stage) || "APPROVE_REQUESTED".equals(stage);
        if (reason != null && "AUTH_FAILED".equalsIgnoreCase(reason.trim())) {
            return text(
                    "KSNET 인증 실패 — 결제창이 인증 실패를 반환했습니다."
                            + (opened ? " 결제창은 열린 상태였습니다." : " 결제창 호출 기록은 확인되지 않았습니다.")
                            + " 승인 전이라 카드정보가 없을 수 있습니다.",
                    "KSNET authentication failed — the payment window returned an authentication failure."
                            + (opened ? " The payment window had been opened." : " Payment window open was not recorded.")
                            + " Card details may be absent because approval had not started.",
                    "KSNET 認証失敗 — 決済画面が認証失敗を返しました。"
                            + (opened ? " 決済画面は開かれていました。" : " 決済画面の呼出記録は確認できませんでした。")
                            + " 承認前のためカード情報がない場合があります。",
                    "KSNET 认证失败 — 支付窗口返回了认证失败。"
                            + (opened ? " 支付窗口已经打开。" : " 未记录支付窗口调用。")
                            + " 因尚未批准，卡信息可能不存在。",
                    "การยืนยัน KSNET ไม่สำเร็จ — หน้าต่างชำระเงินส่งผลยืนยันไม่สำเร็จกลับมา"
                            + (opened ? " หน้าต่างชำระเงินถูกเปิดแล้ว" : " ไม่พบบันทึกการเปิดหน้าต่างชำระเงิน")
                            + " ข้อมูลบัตรอาจไม่มีเพราะยังไม่ถึงขั้นอนุมัติ"
            );
        }
        return text(
                "구매자 취소 — 결제창을 닫거나 인증을 취소했습니다."
                        + (opened ? " KSNET 결제창은 열린 뒤 결과가 완료되지 않았습니다." : " 결제창 호출 전에 중단되었을 수 있습니다.")
                        + " 승인 전이라 카드정보가 없을 수 있습니다.",
                "Buyer cancelled — the payment window was closed or authentication was cancelled."
                        + (opened ? " The KSNET payment window opened and did not finish." : " It may have stopped before the payment window opened.")
                        + " Card details may be absent because approval had not started.",
                "購入者取消 — 決済画面を閉じるか認証を取り消しました。"
                        + (opened ? " KSNET 決済画面は開いた後、結果が完了しませんでした。" : " 決済画面の呼出前に中断した可能性があります。")
                        + " 承認前のためカード情報がない場合があります。",
                "买家取消 — 关闭了支付窗口或取消了认证。"
                        + (opened ? " KSNET 支付窗口打开后未完成。" : " 可能在打开支付窗口前中断。")
                        + " 因尚未批准，卡信息可能不存在。",
                "ผู้ซื้อยกเลิก — ปิดหน้าต่างชำระเงินหรือยกเลิกการยืนยัน"
                        + (opened ? " หน้าต่างชำระเงิน KSNET เปิดแล้วแต่ยังไม่เสร็จ" : " อาจหยุดก่อนเปิดหน้าต่างชำระเงิน")
                        + " ข้อมูลบัตรอาจไม่มีเพราะยังไม่ถึงขั้นอนุมัติ"
        );
    }

    public String approveDeclinedMessage(String pgMessage) {
        String extra = pgMessage != null && !pgMessage.isBlank() ? pgMessage.trim() : "";
        return text(
                "KSNET 전달 완료, 그러나 승인 실패" + (extra.isBlank() ? "." : " — " + extra),
                "Delivered to KSNET, but approval failed" + (extra.isBlank() ? "." : " — " + extra),
                "KSNET 伝達完了、しかし承認失敗" + (extra.isBlank() ? "。" : " — " + extra),
                "已送达 KSNET，但批准失败" + (extra.isBlank() ? "。" : " — " + extra),
                "ส่งถึง KSNET แล้ว แต่การอนุมัติไม่สำเร็จ" + (extra.isBlank() ? "" : " — " + extra)
        );
    }

    public String historicalTimeoutMessage(PgTrnsctn t) {
        return analyzeExpiredWithoutInquiry(t).message();
    }

    private Analyzed analyzeExpiredWithoutInquiry(PgTrnsctn t) {
        boolean hasCard = t != null && BlockedCustomerService.hasCard(t);
        boolean hasTid = t != null && t.getChillTransactionId() != null && !t.getChillTransactionId().isBlank();
        if (hasTid) {
            return new Analyzed(text(
                    "KSNET 전달 완료, 그러나 승인 실패 — 거래번호는 기록되었으나 승인·완료 통보가 없어 실패 처리되었습니다.",
                    "Delivered to KSNET, but approval failed — a transaction id was recorded, and approval was not completed.",
                    "KSNET 伝達完了、しかし承認失敗 — 取引番号は記録されましたが承認・完了通知がありません。",
                    "已送达 KSNET，但批准失败 — 已记录交易号，但未完成批准。",
                    "ส่งถึง KSNET แล้ว แต่การอนุมัติไม่สำเร็จ — มีหมายเลขรายการแต่ยังไม่อนุมัติ"
            ), "KSNET_DELIVERED_NOT_APPROVED", "");
        }
        if (hasCard) {
            return new Analyzed(text(
                    "KSNET 전달 완료, 그러나 승인 실패 — 카드정보는 있으나 승인·완료 통보가 없어 실패 처리되었습니다.",
                    "Delivered to KSNET, but approval failed — card details exist, and approval was not completed.",
                    "KSNET 伝達完了、しかし承認失敗 — カード情報はありますが承認・完了通知がありません。",
                    "已送达 KSNET，但批准失败 — 已有卡信息，但未完成批准。",
                    "ส่งถึง KSNET แล้ว แต่การอนุมัติไม่สำเร็จ — มีข้อมูลบัตรแต่ยังไม่อนุมัติ"
            ), "KSNET_DELIVERED_NOT_APPROVED", "");
        }
        return new Analyzed(text(
                "KSNET 인증 결과 미수신 — 카드정보가 돌아오지 않았고 승인·완료 통보가 없어 실패 처리되었습니다. 결제창 취소, 인증 중단, 또는 결과 미복귀에 해당합니다.",
                "KSNET authentication result was not received — card details were not returned and approval was not completed. This matches a closed window, stopped authentication, or a missing return.",
                "KSNET 認証結果未受信 — カード情報が戻らず承認・完了通知がないため失敗処理しました。決済画面の取消、認証中断、結果未復帰に該当します。",
                "未收到 KSNET 认证结果 — 未返回卡信息且未完成批准。对应关闭支付窗口、认证中断或结果未返回。",
                "ไม่ได้รับผลการยืนยัน KSNET — ไม่มีข้อมูลบัตรกลับมาและยังไม่อนุมัติ ตรงกับการปิดหน้าต่าง การยืนยันหยุดกลางทาง หรือผลไม่กลับมา"
        ), "KSNET_AUTH_RESULT_MISSING", "");
    }

    private Map<String, Object> inquire(PgTrnsctn t) {
        if (t == null) return null;
        try {
            Optional<KsnetCredentials> cred = resolveCreds(t);
            if (cred.isEmpty() || !cred.get().isTradeUsable()) {
                return Map.of("ok", false, "skipped", true);
            }
            String tid = t.getChillTransactionId();
            if (tid != null && !tid.isBlank()) {
                Map<String, Object> byTid = apiClient.tradeInquire(cred.get(), "TID", tid.trim());
                if (Boolean.TRUE.equals(byTid.get("ok"))) return byTid;
            }
            String payNo = t.getPayNo() != null ? t.getPayNo().trim() : "";
            if (!payNo.isBlank()) {
                Map<String, Object> byPay = apiClient.tradeInquire(cred.get(), "ORDER_NUMB", payNo);
                if (Boolean.TRUE.equals(byPay.get("ok")) && inquiryLooksFound(byPay)) return byPay;
            }
            String orderNo = t.getOrderNo() != null ? t.getOrderNo().trim() : "";
            if (!orderNo.isBlank()) {
                return apiClient.tradeInquire(cred.get(), "ORDER_NUMB", orderNo);
            }
        } catch (Exception e) {
            log.debug("KSNET expire inquiry skip: {}", e.getMessage());
        }
        return Map.of("ok", false);
    }

    private Optional<KsnetCredentials> resolveCreds(PgTrnsctn t) {
        Long orgId = orgLookup.idByCode(t.getMerchantId());
        if (orgId != null) {
            Optional<KsnetCredentials> c = ksnetPaymentService.resolveCredentials(orgId);
            if (c.isPresent() && c.get().isTradeUsable()) return c;
        }
        return ksnetCardEnrichService.resolveCredentials();
    }

    private static boolean inquiryLooksFound(Map<String, Object> inquiry) {
        if (inquiry == null || !Boolean.TRUE.equals(inquiry.get("ok"))) return false;
        if (Boolean.TRUE.equals(inquiry.get("approved"))) return true;
        String card = str(inquiry.get("cardMasked"));
        String auth = str(inquiry.get("authNo"));
        if (!card.isBlank() || !auth.isBlank()) return true;
        String msg = str(inquiry.get("message")).toLowerCase(java.util.Locale.ROOT);
        if (msg.isBlank()) return false;
        return !(msg.contains("not found") || msg.contains("no data") || msg.contains("없")
                || msg.contains("미존재") || msg.contains("존재하지"));
    }

    private static String detail(String msg, String code) {
        String m = msg != null ? msg.trim() : "";
        String c = code != null ? code.trim() : "";
        if (m.isBlank() && c.isBlank()) return "";
        if (m.isBlank()) return " [" + c + "]";
        if (c.isBlank()) return " — " + m;
        return " — " + m + " [" + c + "]";
    }

    private static String cardNote(boolean hasCard) {
        return hasCard ? "" : "";
    }

    private static String text(String ko, String en, String jp, String ch, String th) {
        return ko + " / " + en + " / " + jp + " / " + ch + " / " + th;
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o).trim();
    }

    private static final class OrgLookup {
        private final com.pg.repository.OrgUnitRepository repo;
        OrgLookup(com.pg.repository.OrgUnitRepository repo) { this.repo = repo; }
        Long idByCode(String code) {
            if (code == null || code.isBlank()) return null;
            return repo.findByCode(code.trim()).map(com.pg.entity.OrgUnit::getId).orElse(null);
        }
    }
}
