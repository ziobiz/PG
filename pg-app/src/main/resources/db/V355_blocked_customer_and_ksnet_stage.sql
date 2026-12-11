-- V355: 차단고객 설정·등록, KSNET 결제창 진행 단계
SET client_min_messages TO WARNING;

ALTER TABLE pg_trnsctn
  ADD COLUMN IF NOT EXISTS ksnet_checkout_stage VARCHAR(32);

COMMENT ON COLUMN pg_trnsctn.ksnet_checkout_stage IS 'KSNET 결제창 진행 단계 PREPARED|WINDOW_OPENED|AUTH_RESULT|APPROVE_REQUESTED';

CREATE TABLE IF NOT EXISTS tb_hq_blocked_customer_policy (
  id BIGINT PRIMARY KEY,
  enabled_yn VARCHAR(1) NOT NULL DEFAULT 'Y',
  tier1_hours INTEGER NOT NULL DEFAULT 0,
  tier1_min INTEGER NOT NULL DEFAULT 5,
  tier2_hours INTEGER NOT NULL DEFAULT 0,
  tier2_min INTEGER NOT NULL DEFAULT 10,
  tier3_hours INTEGER NOT NULL DEFAULT 1,
  tier3_min INTEGER NOT NULL DEFAULT 0,
  tier4_hours INTEGER NOT NULL DEFAULT 0,
  tier4_min INTEGER NOT NULL DEFAULT 0,
  auto_register_trigger_tier INTEGER NOT NULL DEFAULT 2,
  track_period_mode VARCHAR(8) NOT NULL DEFAULT 'NONE',
  track_period_value INTEGER NOT NULL DEFAULT 0,
  updated_at TIMESTAMP
);

INSERT INTO tb_hq_blocked_customer_policy (id)
SELECT 1
WHERE NOT EXISTS (SELECT 1 FROM tb_hq_blocked_customer_policy WHERE id = 1);

CREATE TABLE IF NOT EXISTS tb_blocked_customer (
  id BIGSERIAL PRIMARY KEY,
  customer_name VARCHAR(200) NOT NULL,
  customer_email VARCHAR(200) NOT NULL,
  name_norm VARCHAR(200) NOT NULL,
  email_norm VARCHAR(200) NOT NULL,
  fail_count INTEGER NOT NULL DEFAULT 0,
  blocked_until TIMESTAMP,
  source VARCHAR(16) NOT NULL DEFAULT 'MANUAL',
  reason VARCHAR(500),
  active_yn VARCHAR(1) NOT NULL DEFAULT 'Y',
  registered_by VARCHAR(64),
  registered_org_unit_id BIGINT,
  registered_comp_id VARCHAR(32),
  registered_comp_nm VARCHAR(200),
  pg_vendor VARCHAR(32),
  released_at TIMESTAMP,
  released_by VARCHAR(64),
  released_reason VARCHAR(500),
  content_updated_at TIMESTAMP,
  content_updated_by VARCHAR(64),
  created_at TIMESTAMP,
  updated_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_blocked_customer_identity
  ON tb_blocked_customer (name_norm, email_norm, active_yn);

CREATE TABLE IF NOT EXISTS tb_blocked_customer_fail_event (
  id BIGSERIAL PRIMARY KEY,
  name_norm VARCHAR(200) NOT NULL,
  email_norm VARCHAR(200) NOT NULL,
  org_unit_id BIGINT,
  trn_id VARCHAR(20),
  outcome_code VARCHAR(32),
  occurred_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_blocked_customer_fail_identity
  ON tb_blocked_customer_fail_event (name_norm, email_norm, occurred_at);

CREATE UNIQUE INDEX IF NOT EXISTS uk_blocked_customer_fail_trn
  ON tb_blocked_customer_fail_event (trn_id)
  WHERE trn_id IS NOT NULL;
