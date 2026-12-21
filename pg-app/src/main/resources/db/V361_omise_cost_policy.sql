-- V361: Omise 근원원가(결제대행사 등록) + tb_pg_agency(OMISE) 연결
-- OM-TH 는 기존 OMSPAY THB 전용. Omise 결제코드는 OMISE (agency pg_cd 와 동일).
SET client_min_messages TO WARNING;

INSERT INTO tb_pg_agency_cost_policy (
  cost_nm, vendor_nm, pg_cd,
  currency_code, display_currency, multi_yn, vat_rate_pct,
  rolling_pct, rolling_days,
  settle_basis, settle_schedule_type, settle_lag_n,
  use_yn, fx_source, card_fee_mode, policy_remark,
  created_at, updated_at
)
SELECT
  'OMISE THB',
  'OMISE',
  'OMISE',
  'THB',
  'THB',
  'N',
  COALESCE((SELECT vat_rate_pct FROM tb_pg_agency_cost_policy WHERE UPPER(TRIM(pg_cd)) = 'PS-TH' LIMIT 1), 7),
  0,
  0,
  'TRANSACTION',
  'T',
  1,
  'Y',
  'BOT',
  'UNIFIED',
  'Omise(Opn) THB card INLINE · sandbox',
  NOW(),
  NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM tb_pg_agency_cost_policy c WHERE UPPER(TRIM(c.pg_cd)) = 'OMISE'
);

UPDATE tb_pg_agency_cost_policy
SET
  cost_nm = 'OMISE THB',
  vendor_nm = 'OMISE',
  currency_code = 'THB',
  display_currency = COALESCE(NULLIF(TRIM(display_currency), ''), 'THB'),
  multi_yn = COALESCE(NULLIF(TRIM(multi_yn), ''), 'N'),
  use_yn = 'Y',
  fx_source = COALESCE(NULLIF(TRIM(fx_source), ''), 'BOT'),
  updated_at = NOW()
WHERE UPPER(TRIM(pg_cd)) = 'OMISE';

UPDATE tb_pg_agency a
SET cost_policy_id = c.id
FROM tb_pg_agency_cost_policy c
WHERE UPPER(TRIM(REPLACE(a.pg_cd, ' ', '_'))) = 'OMISE'
  AND UPPER(TRIM(c.pg_cd)) = 'OMISE'
  AND (a.cost_policy_id IS NULL OR a.cost_policy_id <> c.id);
