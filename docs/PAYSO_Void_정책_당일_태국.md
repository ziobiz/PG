# PAYSO Void 정책 (ICOPAY 운영)

## 공식 API (Web API Guideline v1.2.4)

- 엔드포인트: `POST /payment/gateway/v2/payment/voidpayment`
- **정산 전(Void)** 만 제공. 공개 가이드에 **정산 후 Refund REST 없음**.
- 실패 코드 예: `4A010` — cannot be voided (정산·창 종료 후).
- Void 응답: `status` / `voidedAt` / `transaction` JSON **만**. **VO Post Back 재송 규정 없음**.
- §15 Webhook/Postback: `postbackUrl` = *notifications upon **successful payment*** (승인 성공 통보).
  VO/VOIDED 이벤트·재통보 문구 없음 → **Void 후 Post Back 기대 금지**.

## 운영 확인 (문서화 · 2026-11-27 · 2026-11-30 보강)

- API 스펙에 고정 HH:mm 마감 문구는 없으나, **실무상 Void는 태국(`Asia/Bangkok`) 달력 당일 승인 건만 성공**하는 것으로 본다.
- 익일·정산 완료 건은 ICOPAY Void 대신 **결제대행사 포털 환불**.
- 포털에서 VO로 바뀌어도 Order Detail Post Back 기록이 CP/COMPLETED 만인 사례 확인
  → PAYSO→NOTI VO 웹훅 없음이 정상(문서·실측 일치).

## ICOPAY 반영

| 구분 | 동작 |
|------|------|
| 후속조치 무효 창 | 본사 「시간 선택 국가」Zone의 **당일 시작~마감** (통상 Bangkok) |
| 자동무효 / 자동환불(창 내) | 동일 Void API → 성공·이미 VO면 ICOPAY 상태 갱신 |
| 강제환불 | ICOPAY **수동 반영**(빨간 확인) — Void API 미호출 |
| **NOTI·가맹 통보** | Void Post Back 없으므로 ICOPAY가 `/noti/payso` 로 **무효·환불 미러** (`PaysoNotiMirrorService`) + 가맹 아웃바운드 |
| 운영 절차(포털 선처리) | PAYSO 포털에서 VO 확인 → ICOPAY 결제내역 **무효처리** → NOTI·가맹 통보 |
| 구매자·가맹 API | PG명 미노출(ICOPAY 중립) |

코드 앵커: `PaysoApiClient` · `PaysoPaymentService#requestVoid` · `PaysoNotiMirrorService`
· `PayListActionService` · `PayFollowPolicyService#isVoidRefundWindowFollowTransaction`
· `PgAgencyPayFollowCapability` · NOTI `lib/paysoNoti.js` · `lib/paysoIngress.js`.
