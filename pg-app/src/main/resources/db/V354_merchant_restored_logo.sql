-- V354: 복원한 가맹점 표시
SET client_min_messages TO WARNING;

ALTER TABLE tb_org_unit
  ADD COLUMN IF NOT EXISTS merchant_restored_yn VARCHAR(1) DEFAULT 'N';

COMMENT ON COLUMN tb_org_unit.merchant_restored_yn IS '이동 복원 후 가맹점 Y/N';

UPDATE tb_org_unit o
SET merchant_restored_yn = 'Y'
WHERE EXISTS (
  SELECT 1
  FROM tb_merchant_move_log m
  WHERE m.org_unit_id = o.id
    AND COALESCE(m.restored_yn, 'N') = 'Y'
    AND m.id = (
      SELECT m2.id
      FROM tb_merchant_move_log m2
      WHERE m2.org_unit_id = o.id
      ORDER BY m2.created_at DESC NULLS LAST, m2.id DESC
      LIMIT 1
    )
);
