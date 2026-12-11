-- V353: 업체 이동 복원용 이동 전 설정 스냅샷
SET client_min_messages TO WARNING;

ALTER TABLE tb_merchant_move_log
  ADD COLUMN IF NOT EXISTS settings_snapshot TEXT;

ALTER TABLE tb_merchant_move_log
  ADD COLUMN IF NOT EXISTS restored_yn VARCHAR(1) DEFAULT 'N';

ALTER TABLE tb_merchant_move_log
  ADD COLUMN IF NOT EXISTS restored_at TIMESTAMP;

ALTER TABLE tb_merchant_move_log
  ADD COLUMN IF NOT EXISTS restored_by VARCHAR(100);

COMMENT ON COLUMN tb_merchant_move_log.settings_snapshot IS '이동 직전 업체 설정 스냅샷';
COMMENT ON COLUMN tb_merchant_move_log.restored_yn IS '이동 취소(복원) 여부 Y/N';
