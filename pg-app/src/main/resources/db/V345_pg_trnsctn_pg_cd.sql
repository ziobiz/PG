-- V345: pg_trnsctn 에 실제 결제대행사 설정 코드(pg_cd) 컬럼 추가 + 과거 거래 1회 보정
-- 목적: 결제내역 표시는 대표 van(KSNET, PAYSO 등) 유지, 검색만 세부 결제대행사(KSNET USDP, PAYSO JPDP 등)로 세분 조회

ALTER TABLE pg_trnsctn
    ADD COLUMN IF NOT EXISTS pg_cd VARCHAR(40);

CREATE INDEX IF NOT EXISTS idx_pg_trnsctn_pg_cd
    ON pg_trnsctn (pg_cd);

COMMENT ON COLUMN pg_trnsctn.pg_cd IS '실제 결제에 사용된 결제대행사 설정 코드(tb_pg_agency.pg_cd, 예: KSNET USDP, PAYSO JPDP). 세분 검색용.';

-- 과거 거래(pg_cd IS NULL) 보정: 가맹점 바인딩(tb_merchant_pg_binding) 중 동일 계열 pg_cd 로 매핑
-- 동일 계열 바인딩이 여러 개면 (1) 통화 힌트 일치, (2) 운영(Y), (3) 최근/낮은 id 우선
UPDATE pg_trnsctn t
SET pg_cd = sub.resolved_pg_cd
FROM (
    SELECT DISTINCT ON (t2.trn_id)
           t2.trn_id,
           b.pg_cd AS resolved_pg_cd
    FROM pg_trnsctn t2
    JOIN tb_org_unit o ON o.code = t2.merchant_id
    JOIN tb_merchant_pg_binding b ON b.org_unit_id = o.id
    WHERE t2.pg_cd IS NULL
      AND t2.van IS NOT NULL
      AND TRIM(t2.van) <> ''
      AND b.pg_cd IS NOT NULL
      AND TRIM(b.pg_cd) <> ''
      AND (
          UPPER(TRIM(b.pg_cd)) = UPPER(TRIM(t2.van))
          OR UPPER(TRIM(b.pg_cd)) LIKE UPPER(TRIM(t2.van)) || ' %'
          OR UPPER(TRIM(b.pg_cd)) LIKE UPPER(TRIM(t2.van)) || '_%'
      )
    ORDER BY
        t2.trn_id,
        CASE
            WHEN t2.cur_type IS NOT NULL AND TRIM(t2.cur_type) <> ''
                 AND UPPER(b.pg_cd) LIKE '%' || UPPER(LEFT(TRIM(t2.cur_type), 2)) || '%'
            THEN 0 ELSE 1
        END,
        CASE WHEN UPPER(COALESCE(b.operational_yn, 'N')) = 'Y' THEN 0 ELSE 1 END,
        b.id ASC
) sub
WHERE t.trn_id = sub.trn_id
  AND t.pg_cd IS NULL;
