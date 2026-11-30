-- V344: 월 거래액 약정·미달 패널티 및 원가 약정 지급 추적
SET client_min_messages TO WARNING;

CREATE TABLE IF NOT EXISTS tb_volume_commitment (
  id BIGSERIAL PRIMARY KEY,
  merchant_id VARCHAR(50) NOT NULL UNIQUE,
  mode VARCHAR(16) NOT NULL DEFAULT 'FOLLOW',
  monthly_amount NUMERIC(21,8) NOT NULL DEFAULT 0,
  penalty_pct NUMERIC(7,4) NOT NULL DEFAULT 0,
  penalty_fixed NUMERIC(21,8) NOT NULL DEFAULT 0,
  billing_ccy VARCHAR(3) NOT NULL DEFAULT 'KRW',
  exempt_months TEXT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS tb_volume_commitment_result (
  id BIGSERIAL PRIMARY KEY,
  result_type VARCHAR(16) NOT NULL DEFAULT 'MERCHANT',
  target_key VARCHAR(50) NOT NULL,
  channel VARCHAR(16) NOT NULL DEFAULT 'ALL',
  target_month VARCHAR(7) NOT NULL,
  billing_ccy VARCHAR(3) NOT NULL,
  committed_amount NUMERIC(21,8) NOT NULL DEFAULT 0,
  approved_amount NUMERIC(21,8) NOT NULL DEFAULT 0,
  shortfall_amount NUMERIC(21,8) NOT NULL DEFAULT 0,
  penalty_pct NUMERIC(7,4) NOT NULL DEFAULT 0,
  penalty_fixed NUMERIC(21,8) NOT NULL DEFAULT 0,
  payable_amount NUMERIC(21,8) NOT NULL DEFAULT 0,
  applied_amount NUMERIC(21,8) NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  receivable_id BIGINT,
  evaluated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  applied_at TIMESTAMP,
  CONSTRAINT uk_volume_commitment_result UNIQUE (result_type, target_key, channel, target_month)
);

CREATE INDEX IF NOT EXISTS ix_volume_commitment_result_month
  ON tb_volume_commitment_result(target_month, result_type, status);

ALTER TABLE tb_commission_policy
  ADD COLUMN IF NOT EXISTS volume_commitment_mode VARCHAR(16) NOT NULL DEFAULT 'UNUSED',
  ADD COLUMN IF NOT EXISTS volume_commitment_amount NUMERIC(21,8) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS volume_penalty_pct NUMERIC(7,4) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS volume_penalty_fixed NUMERIC(21,8) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS volume_billing_ccy VARCHAR(3) NOT NULL DEFAULT 'KRW',
  ADD COLUMN IF NOT EXISTS volume_exempt_months TEXT;

ALTER TABLE tb_pg_agency_cost_policy
  ADD COLUMN IF NOT EXISTS volume_card_mode VARCHAR(16) NOT NULL DEFAULT 'UNUSED',
  ADD COLUMN IF NOT EXISTS volume_card_amount NUMERIC(21,8) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS volume_card_penalty_pct NUMERIC(7,4) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS volume_card_penalty_fixed NUMERIC(21,8) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS volume_qr_mode VARCHAR(16) NOT NULL DEFAULT 'UNUSED',
  ADD COLUMN IF NOT EXISTS volume_qr_amount NUMERIC(21,8) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS volume_qr_penalty_pct NUMERIC(7,4) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS volume_qr_penalty_fixed NUMERIC(21,8) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS volume_exempt_months TEXT;

COMMENT ON TABLE tb_volume_commitment IS '가맹별 월 거래액 약정(가맹당 1건, FIAT+QR+CRYPTO 합산)';
COMMENT ON TABLE tb_volume_commitment_result IS '월 약정 평가·패널티/원가 지급 추적';
