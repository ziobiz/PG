-- V354: 복원한 가맹점 표시
SET client_min_messages TO WARNING;

ALTER TABLE tb_org_unit
  ADD COLUMN IF NOT EXISTS merchant_restored_yn VARCHAR(1) DEFAULT 'N';

COMMENT ON COLUMN tb_org_unit.merchant_restored_yn IS '이동을 복원한 가맹점 Y/N';

UPDATE tb_org_unit
SET merchant_restored_yn = 'N'
WHERE merchant_restored_yn IS NULL;

UPDATE tb_org_unit o
SET merchant_restored_yn = 'Y'
WHERE EXISTS (
  SELECT 1
  FROM tb_merchant_move_log l
  WHERE l.org_unit_id = o.id
    AND l.id = (
      SELECT l2.id
      FROM tb_merchant_move_log l2
      WHERE l2.org_unit_id = o.id
      ORDER BY l2.created_at DESC NULLS LAST, l2.id DESC
      LIMIT 1
    )
    AND UPPER(COALESCE(l.restored_yn, 'N')) = 'Y'
);
