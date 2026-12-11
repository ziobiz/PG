-- V352: 가맹점 총판 이동 표시와 이동 내역
SET client_min_messages TO WARNING;

ALTER TABLE tb_org_unit
  ADD COLUMN IF NOT EXISTS merchant_moved_yn VARCHAR(1) DEFAULT 'N';

COMMENT ON COLUMN tb_org_unit.merchant_moved_yn IS '다른 총판으로 이동한 가맹점 Y/N';

CREATE TABLE IF NOT EXISTS tb_merchant_move_log (
  id BIGSERIAL PRIMARY KEY,
  org_unit_id BIGINT NOT NULL,
  comp_id VARCHAR(50) NOT NULL,
  comp_nm VARCHAR(200),
  from_parent_id BIGINT,
  from_parent_code VARCHAR(50),
  from_parent_name VARCHAR(200),
  to_parent_id BIGINT,
  to_parent_code VARCHAR(50),
  to_parent_name VARCHAR(200),
  from_master_dist_id BIGINT,
  from_master_dist_code VARCHAR(50),
  from_master_dist_name VARCHAR(200),
  to_master_dist_id BIGINT,
  to_master_dist_code VARCHAR(50),
  to_master_dist_name VARCHAR(200),
  base_currency VARCHAR(40),
  moved_by VARCHAR(100),
  created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_merchant_move_log_comp ON tb_merchant_move_log (comp_id);
CREATE INDEX IF NOT EXISTS idx_merchant_move_log_created ON tb_merchant_move_log (created_at DESC);
