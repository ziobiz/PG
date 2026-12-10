-- KSNET 성공 승인시각은 한국 벽시계로 저장되어 있었다.
-- 원장 paid_at 규약(태국 표준시)에 맞게 2시간을 뺀다. 같은 거래는 한 번만 보정한다.

CREATE TABLE IF NOT EXISTS tb_ksnet_paid_at_th_fix (
    trn_id VARCHAR(20) PRIMARY KEY,
    paid_at_before TIMESTAMP,
    paid_at_after TIMESTAMP,
    fixed_at TIMESTAMP NOT NULL DEFAULT NOW()
);

INSERT INTO tb_ksnet_paid_at_th_fix (trn_id, paid_at_before, paid_at_after, fixed_at)
SELECT t.trn_id,
       t.paid_at,
       t.paid_at - INTERVAL '2 hours',
       NOW()
FROM pg_trnsctn t
WHERE t.paid_at IS NOT NULL
  AND (
        UPPER(COALESCE(t.van, '')) LIKE '%KSNET%'
        OR UPPER(COALESCE(t.pg_cd, '')) LIKE '%KSNET%'
      )
  AND NOT EXISTS (
        SELECT 1 FROM tb_ksnet_paid_at_th_fix f WHERE f.trn_id = t.trn_id
      );

UPDATE pg_trnsctn t
SET paid_at = f.paid_at_after
FROM tb_ksnet_paid_at_th_fix f
WHERE t.trn_id = f.trn_id
  AND t.paid_at = f.paid_at_before;
