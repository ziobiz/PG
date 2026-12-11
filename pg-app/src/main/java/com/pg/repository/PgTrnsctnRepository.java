package com.pg.repository;

import com.pg.entity.PgTrnsctn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PgTrnsctnRepository extends JpaRepository<PgTrnsctn, String>, JpaSpecificationExecutor<PgTrnsctn> {

    Optional<PgTrnsctn> findFirstByChillTransactionIdAndMerchantId(String chillTransactionId, String merchantId);

    /**
     * 동일 MID·다 가맹점 노티가 잘못된 업체코드로 파싱될 때 — 승인번호(TransactionId)는 칠페이 전역 유일로 보고 기존 행에 병합.
     */
    Optional<PgTrnsctn> findFirstByChillTransactionIdOrderByCreatedAtDesc(String chillTransactionId);

    /** OMSPAY OMS 주문코드(SO-…)가 pay_no 에만 남은 경우 */
    Optional<PgTrnsctn> findFirstByPayNoOrderByCreatedAtDesc(String payNo);

    /** OMSPAY 승인번호(approval_no)에 SO- 가 들어간 경우 */
    Optional<PgTrnsctn> findFirstByApprovalNoOrderByCreatedAtDesc(String approvalNo);

    Optional<PgTrnsctn> findFirstByMerchantIdAndOrderNoAndOrigin(String merchantId, String orderNo, String origin);

    @Query("""
            select t.amtKrw, t.curType from PgTrnsctn t
            where t.merchantId = :merchantId and t.status = '10'
              and coalesce(t.paidAt, t.createdAt) >= :fromTs
            """)
    List<Object[]> findApprovedAmountsSince(@Param("merchantId") String merchantId,
                                             @Param("fromTs") LocalDateTime fromTs);

    /** 동일 가맹·주문번호 복수 행 — URL·API 우선 병합·중복 NOTI guest 정리용 */
    List<PgTrnsctn> findByMerchantIdAndOrderNoOrderByCreatedAtAsc(String merchantId, String orderNo);

    /** JPAY 인라인·URL 결제 등 — 주문번호만으로 최신 거래 1건(출처 무관) */
    Optional<PgTrnsctn> findFirstByOrderNoOrderByCreatedAtDesc(String orderNo);

    /** 동일 주문번호 복수 건(무효·성공 등) — JPAY 통합조회 성공 건 우선 매칭용 */
    List<PgTrnsctn> findByOrderNoOrderByCreatedAtDesc(String orderNo);

    /** URL 인라인 DirectCredit 직후 적재(origin=URL) 등 — ChillPay RESULT URL(orderNo·transNo) 역추적 */
    Optional<PgTrnsctn> findFirstByOrderNoAndOriginOrderByCreatedAtDesc(String orderNo, String origin);

    /** 카드 해시·가맹 코드 기준 최신 거래 고객명(리스크 자동등록 이름 표시용) */
    @Query("SELECT t FROM PgTrnsctn t WHERE t.cardPanHash = :hash AND t.merchantId = :merchantId "
            + "AND t.customerNm IS NOT NULL AND TRIM(t.customerNm) <> '' ORDER BY t.createdAt DESC")
    List<PgTrnsctn> findRecentWithCustomerNmByCardPanHashAndMerchantId(
            @Param("hash") String hash, @Param("merchantId") String merchantId, Pageable pageable);

    /** 정산·수수료 집계: 결제일시 = COALESCE(paidAt, createdAt) — 리포트 {@link #findForReportRange} 와 동일 기준 */
    @Query("SELECT t FROM PgTrnsctn t WHERE " +
           "(:merchantId IS NULL OR :merchantId = '' OR t.merchantId = :merchantId) " +
           "AND COALESCE(t.paidAt, t.createdAt) >= :fromDt AND COALESCE(t.paidAt, t.createdAt) <= :toDt " +
           "ORDER BY COALESCE(t.paidAt, t.createdAt) ASC")
    List<PgTrnsctn> findForSettlement(@Param("merchantId") String merchantId,
                                      @Param("fromDt") LocalDateTime fromDt,
                                      @Param("toDt") LocalDateTime toDt);

    /** 정산 리포트: 결제일시 = COALESCE(paidAt, createdAt) */
    @Query("SELECT t FROM PgTrnsctn t WHERE " +
           "COALESCE(t.paidAt, t.createdAt) >= :fromDt AND COALESCE(t.paidAt, t.createdAt) <= :toDt " +
           "AND (:curType IS NULL OR t.curType = :curType) ORDER BY COALESCE(t.paidAt, t.createdAt) ASC")
    List<PgTrnsctn> findForReportRange(@Param("fromDt") LocalDateTime fromDt,
                                       @Param("toDt") LocalDateTime toDt,
                                       @Param("curType") String curType);

    /** 차지백 구간 산정용: 해당 월 환불(30)·강제환불(31) 건수 */
    long countByMerchantIdAndStatusInAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
            String merchantId,
            Collection<String> statuses,
            LocalDateTime createdAtGreaterThanEqual,
            LocalDateTime createdAtLessThan);

    /** 통합정산 등: 칠페이 승인번호 다건으로 최신 내부 상태 조회 */
    List<PgTrnsctn> findAllByChillTransactionIdIn(Collection<String> chillTransactionIds);

    /** 정산 데이터 초기화: 정산 실행 삭제 후 거래의 정산 반영 플래그만 해제(거래·수수료내역 행은 유지). */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE PgTrnsctn t SET t.settledYn = 'N'")
    int clearAllSettlementFlagsOnTransactions();

    /**
     * 메인 대시보드 집계: 결제일시 = COALESCE(paidAt, createdAt), 상한 {@code toExclusive} 미포함.
     * 반환: [전체건수, 승인(10)건수, 승인금액합]
     */
    @Query("SELECT COUNT(t), SUM(CASE WHEN t.status = '10' THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN t.status = '10' THEN COALESCE(t.amtKrw, 0) ELSE 0 END) FROM PgTrnsctn t WHERE " +
           "COALESCE(t.paidAt, t.createdAt) >= :fromInclusive AND COALESCE(t.paidAt, t.createdAt) < :toExclusive")
    Object[] dashboardAggregateAll(@Param("fromInclusive") LocalDateTime fromInclusive,
                                   @Param("toExclusive") LocalDateTime toExclusive);

    @Query("SELECT COUNT(t), SUM(CASE WHEN t.status = '10' THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN t.status = '10' THEN COALESCE(t.amtKrw, 0) ELSE 0 END) FROM PgTrnsctn t WHERE " +
           "COALESCE(t.paidAt, t.createdAt) >= :fromInclusive AND COALESCE(t.paidAt, t.createdAt) < :toExclusive " +
           "AND t.merchantId IN :merchantIds")
    Object[] dashboardAggregateForMerchants(@Param("fromInclusive") LocalDateTime fromInclusive,
                                          @Param("toExclusive") LocalDateTime toExclusive,
                                          @Param("merchantIds") Collection<String> merchantIds);

    /**
     * 통화별 집계(청구 통화 curType 기준). 반환 행: [통화코드, 전체건수, 승인건수, 승인금액합(해당 통화 단위 amtKrw)]
     */
    @Query("SELECT COALESCE(NULLIF(TRIM(t.curType), ''), 'KRW'), COUNT(t), " +
           "SUM(CASE WHEN t.status = '10' THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN t.status = '10' THEN COALESCE(t.amtKrw, 0) ELSE 0 END) FROM PgTrnsctn t WHERE " +
           "COALESCE(t.paidAt, t.createdAt) >= :fromInclusive AND COALESCE(t.paidAt, t.createdAt) < :toExclusive " +
           "GROUP BY COALESCE(NULLIF(TRIM(t.curType), ''), 'KRW') ORDER BY COALESCE(NULLIF(TRIM(t.curType), ''), 'KRW')")
    List<Object[]> dashboardAggregateByCurrencyAll(@Param("fromInclusive") LocalDateTime fromInclusive,
                                                    @Param("toExclusive") LocalDateTime toExclusive);

    @Query("SELECT COALESCE(NULLIF(TRIM(t.curType), ''), 'KRW'), COUNT(t), " +
           "SUM(CASE WHEN t.status = '10' THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN t.status = '10' THEN COALESCE(t.amtKrw, 0) ELSE 0 END) FROM PgTrnsctn t WHERE " +
           "COALESCE(t.paidAt, t.createdAt) >= :fromInclusive AND COALESCE(t.paidAt, t.createdAt) < :toExclusive " +
           "AND t.merchantId IN :merchantIds " +
           "GROUP BY COALESCE(NULLIF(TRIM(t.curType), ''), 'KRW') ORDER BY COALESCE(NULLIF(TRIM(t.curType), ''), 'KRW')")
    List<Object[]> dashboardAggregateByCurrencyForMerchants(@Param("fromInclusive") LocalDateTime fromInclusive,
                                                            @Param("toExclusive") LocalDateTime toExclusive,
                                                            @Param("merchantIds") Collection<String> merchantIds);

    /** 리스크 스코어용: 실패(99/F0)·무효계열·환불·취소 건수 */
    @Query("SELECT SUM(CASE WHEN t.status IN ('99','F0','f0') THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN t.status IN ('21','22','40','41','42') THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN t.status IN ('30','31') THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN t.status = '20' THEN 1 ELSE 0 END) FROM PgTrnsctn t WHERE " +
           "COALESCE(t.paidAt, t.createdAt) >= :f AND COALESCE(t.paidAt, t.createdAt) < :t")
    Object[] dashboardRiskBucketsAll(@Param("f") LocalDateTime f, @Param("t") LocalDateTime t);

    @Query("SELECT SUM(CASE WHEN t.status IN ('99','F0','f0') THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN t.status IN ('21','22','40','41','42') THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN t.status IN ('30','31') THEN 1 ELSE 0 END), " +
           "SUM(CASE WHEN t.status = '20' THEN 1 ELSE 0 END) FROM PgTrnsctn t WHERE " +
           "COALESCE(t.paidAt, t.createdAt) >= :f AND COALESCE(t.paidAt, t.createdAt) < :t " +
           "AND t.merchantId IN :mids")
    Object[] dashboardRiskBucketsMerchants(@Param("f") LocalDateTime f, @Param("t") LocalDateTime t,
                                           @Param("mids") Collection<String> mids);

    @Query("SELECT t.merchantId, COUNT(t) FROM PgTrnsctn t WHERE " +
           "COALESCE(t.paidAt, t.createdAt) >= :f AND COALESCE(t.paidAt, t.createdAt) < :t " +
           "AND t.status IN ('30','31') GROUP BY t.merchantId ORDER BY COUNT(t) DESC")
    List<Object[]> dashboardTopRefundMerchantsAll(@Param("f") LocalDateTime f, @Param("t") LocalDateTime t, Pageable pageable);

    @Query("SELECT t.merchantId, COUNT(t) FROM PgTrnsctn t WHERE " +
           "COALESCE(t.paidAt, t.createdAt) >= :f AND COALESCE(t.paidAt, t.createdAt) < :t " +
           "AND t.status IN ('30','31') AND t.merchantId IN :mids GROUP BY t.merchantId ORDER BY COUNT(t) DESC")
    List<Object[]> dashboardTopRefundMerchantsIn(@Param("f") LocalDateTime f, @Param("t") LocalDateTime t,
                                                   @Param("mids") Collection<String> mids, Pageable pageable);

    /** 일자별 결제내역 삭제(재노티) — created_at 기준 */
    @Query("SELECT t.trnId FROM PgTrnsctn t WHERE t.createdAt >= :from AND t.createdAt < :to " +
           "AND (:merchantId IS NULL OR :merchantId = '' OR t.merchantId = :merchantId)")
    List<String> findTrnIdsByCreatedAtRange(@Param("from") LocalDateTime from,
                                            @Param("to") LocalDateTime to,
                                            @Param("merchantId") String merchantId);

    /** JPAY 요청(08)·오승인(10) 대기 건 — Trade Query 자동 동기화 대상 */
    @Query("SELECT t FROM PgTrnsctn t WHERE t.status IN ('08', '10') " +
           "AND UPPER(t.van) LIKE 'JPAY%' " +
           "AND t.orderNo IS NOT NULL AND TRIM(t.orderNo) <> '' " +
           "AND t.createdAt <= :staleBefore AND t.createdAt >= :notOlderThan " +
           "ORDER BY t.createdAt ASC")
    List<PgTrnsctn> findStaleJpayPendingForReconcile(@Param("staleBefore") LocalDateTime staleBefore,
                                                     @Param("notOlderThan") LocalDateTime notOlderThan,
                                                     Pageable pageable);

    /**
     * ElementPay 요청(08)·선제실패(99) — getStatus 자동 동기화 대상.
     * 웹훅(NOTI→ICOPAY) 누락 시 로컬이 요청에 고착되는 것을 복구.
     */
    @Query("SELECT t FROM PgTrnsctn t WHERE t.status IN ('08', '99') " +
           "AND (UPPER(t.van) = 'ELEMENTPAY' OR UPPER(t.van) LIKE 'ELEMENTPAY_%') " +
           "AND t.orderNo IS NOT NULL AND TRIM(t.orderNo) <> '' " +
           "AND t.createdAt <= :staleBefore AND t.createdAt >= :notOlderThan " +
           "ORDER BY t.createdAt DESC")
    List<PgTrnsctn> findStaleElementPayPendingForReconcile(@Param("staleBefore") LocalDateTime staleBefore,
                                                           @Param("notOlderThan") LocalDateTime notOlderThan,
                                                           Pageable pageable);

    /**
     * OMSPAY 요청(08) — 웹훅 없이 장시간 대기 시 만료(실패) 처리 대상.
     */
    @Query("SELECT t FROM PgTrnsctn t WHERE t.status = '08' " +
           "AND (UPPER(t.van) = 'OMSPAY' OR UPPER(t.van) LIKE 'OMSPAY_%') " +
           "AND t.orderNo IS NOT NULL AND TRIM(t.orderNo) <> '' " +
           "AND t.createdAt <= :staleBefore AND t.createdAt >= :notOlderThan " +
           "ORDER BY t.createdAt ASC")
    List<PgTrnsctn> findStaleOmspayPendingForExpire(@Param("staleBefore") LocalDateTime staleBefore,
                                                    @Param("notOlderThan") LocalDateTime notOlderThan,
                                                    Pageable pageable);

    /**
     * 전 PG 요청(08) — 결제창 이탈·웹훅 미수신 등으로 장시간 「요청」 고착 시 만료(실패) 대상.
     */
    @Query("SELECT t FROM PgTrnsctn t WHERE t.status = '08' " +
           "AND t.orderNo IS NOT NULL AND TRIM(t.orderNo) <> '' " +
           "AND t.createdAt <= :staleBefore AND t.createdAt >= :notOlderThan " +
           "ORDER BY t.createdAt ASC")
    List<PgTrnsctn> findStalePendingForExpire(@Param("staleBefore") LocalDateTime staleBefore,
                                              @Param("notOlderThan") LocalDateTime notOlderThan,
                                              Pageable pageable);

    /**
     * 가맹 수신통보 UI — 결제내역에 남은 결제대행사(van) 목록(중복 제거).
     * 운영 OFF·노티이력 없어도 실제 사용 PG 입구를 보여 주기 위함.
     */
    @Query("SELECT DISTINCT UPPER(TRIM(t.van)) FROM PgTrnsctn t "
            + "WHERE t.merchantId = :merchantId "
            + "AND t.van IS NOT NULL AND TRIM(t.van) <> ''")
    List<String> findDistinctVansByMerchantId(@Param("merchantId") String merchantId);

    /**
     * PAYSO 실패(99)인데 가맹 수신통보 미송신 — PG 웹훅 없이 ICOPAY가 확정한 실패 통보 보강.
     */
    @Query("SELECT t FROM PgTrnsctn t WHERE t.status = '99' " +
           "AND (UPPER(t.van) = 'PAYSO' OR UPPER(t.van) LIKE 'PAYSO_%') " +
           "AND (t.mwOutboundLastSentStatus IS NULL OR TRIM(t.mwOutboundLastSentStatus) = '') " +
           "AND t.orderNo IS NOT NULL AND TRIM(t.orderNo) <> '' " +
           "AND t.createdAt >= :notOlderThan " +
           "ORDER BY t.createdAt ASC")
    List<PgTrnsctn> findPaysoFailedMissingOutbound(@Param("notOlderThan") LocalDateTime notOlderThan,
                                                   Pageable pageable);

    /**
     * QBANG QR 요청(08) — 브라우저와 별도 서버 PL 폴링(승인 즉시 OKAY).
     * createdAt 이 최근(유효시간 상한 내)인 건만.
     */
    @Query("SELECT t FROM PgTrnsctn t WHERE t.status = '08' " +
           "AND (UPPER(t.van) = 'QBANG' OR UPPER(t.van) LIKE 'QBANG_%') " +
           "AND t.chillTransactionId IS NOT NULL AND TRIM(t.chillTransactionId) <> '' " +
           "AND t.orderNo IS NOT NULL AND TRIM(t.orderNo) <> '' " +
           "AND t.createdAt >= :notOlderThan " +
           "ORDER BY t.createdAt ASC")
    List<PgTrnsctn> findRecentQbangPendingForPoll(@Param("notOlderThan") LocalDateTime notOlderThan,
                                                  Pageable pageable);

    /** payer_location_label 미적재·불완전(지역 없음) + IP 보유 — GeoIP 보정 대상 */
    @Query("SELECT t FROM PgTrnsctn t WHERE t.payerClientIp IS NOT NULL AND TRIM(t.payerClientIp) <> '' "
            + "AND (t.payerLocationLabel IS NULL OR TRIM(t.payerLocationLabel) = '' "
            + "OR t.payerLocationLabel NOT LIKE '% | %') "
            + "ORDER BY t.createdAt DESC")
    List<PgTrnsctn> findPayerLocationBackfillCandidates(Pageable pageable);

    /**
     * 카드의 직전 구매자 연락처. 사전 리스크 차단(상태 20·사유 출처 ICOPAY)은 비교 기준에서 뺀다.
     * 차단 건에 새 이메일이 남으면 다음 시도가 그 건과 맞아 필터를 통과하는 것을 막는다.
     */
    @Query("SELECT t FROM PgTrnsctn t WHERE t.cardPanHash = :hash AND t.merchantId = :merchantId "
            + "AND NOT (t.status = '20' AND t.outcomeReasonSource = 'ICOPAY') "
            + "AND (t.customerId IS NOT NULL OR t.customerTel IS NOT NULL OR t.customerNm IS NOT NULL) "
            + "ORDER BY t.createdAt DESC")
    List<PgTrnsctn> findRecentBuyerContextByCardPanHash(@Param("hash") String hash,
                                                         @Param("merchantId") String merchantId,
                                                         Pageable pageable);

    @Query("SELECT COUNT(t) FROM PgTrnsctn t WHERE t.cardPanHash = :hash AND t.merchantId = :merchantId "
            + "AND t.createdAt >= :since")
    long countRecentByCardPanHash(@Param("hash") String hash,
                                  @Param("merchantId") String merchantId,
                                  @Param("since") LocalDateTime since);

    @Query("SELECT COUNT(t) FROM PgTrnsctn t WHERE t.merchantId = :merchantId AND t.customerId = :email "
            + "AND t.createdAt >= :since")
    long countRecentByCustomerEmail(@Param("merchantId") String merchantId,
                                    @Param("email") String email,
                                    @Param("since") LocalDateTime since);

    @Query("SELECT COUNT(t) FROM PgTrnsctn t WHERE t.merchantId = :merchantId AND t.payerClientIp = :ip "
            + "AND t.createdAt >= :since")
    long countRecentByPayerIp(@Param("merchantId") String merchantId,
                              @Param("ip") String ip,
                              @Param("since") LocalDateTime since);

    List<PgTrnsctn> findByCustomerIdIgnoreCase(String customerId);

    org.springframework.data.domain.Page<PgTrnsctn> findByStatus(String status, org.springframework.data.domain.Pageable pageable);

    @Query("SELECT t FROM PgTrnsctn t WHERE t.outcomeReasonCode = :code OR t.outcomeReason LIKE concat('%', :needle, '%')")
    List<PgTrnsctn> findByOutcomeReasonCodeOrReasonContaining(@Param("code") String code, @Param("needle") String needle);
}
