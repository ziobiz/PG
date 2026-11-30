-- V343: 후속조치 — 원가(계약) 단위 모드(ACTIVE/INACTIVE/OBSERVER) + 시간
-- 결제대행사 설정은 예외(사용안함)만. 원가 미연결 설정은 기존 agency 플래그 폴백.
SET client_min_messages TO WARNING;

ALTER TABLE tb_pg_agency_cost_policy
  ADD COLUMN IF NOT EXISTS pf_mode_auto_void VARCHAR(16) NOT NULL DEFAULT 'INACTIVE',
  ADD COLUMN IF NOT EXISTS pf_mode_email_void VARCHAR(16) NOT NULL DEFAULT 'INACTIVE',
  ADD COLUMN IF NOT EXISTS pf_mode_manual_void VARCHAR(16) NOT NULL DEFAULT 'INACTIVE',
  ADD COLUMN IF NOT EXISTS pf_mode_auto_refund VARCHAR(16) NOT NULL DEFAULT 'INACTIVE',
  ADD COLUMN IF NOT EXISTS pf_mode_manual_refund VARCHAR(16) NOT NULL DEFAULT 'INACTIVE',
  ADD COLUMN IF NOT EXISTS pf_mode_force_refund VARCHAR(16) NOT NULL DEFAULT 'INACTIVE',
  ADD COLUMN IF NOT EXISTS pf_mode_same_day VARCHAR(16) NOT NULL DEFAULT 'INACTIVE',
  ADD COLUMN IF NOT EXISTS pf_void_start_min INTEGER,
  ADD COLUMN IF NOT EXISTS pf_void_end_min INTEGER,
  ADD COLUMN IF NOT EXISTS pf_refund_after_days INTEGER,
  ADD COLUMN IF NOT EXISTS pf_force_after_days INTEGER,
  ADD COLUMN IF NOT EXISTS pf_refund_window_start_min INTEGER;

COMMENT ON COLUMN tb_pg_agency_cost_policy.pf_mode_auto_void IS '후속 무효: ACTIVE|INACTIVE|OBSERVER (계약/원가 본체)';
COMMENT ON COLUMN tb_pg_agency_cost_policy.pf_mode_email_void IS '후속 이메일무효: ACTIVE|INACTIVE|OBSERVER';
COMMENT ON COLUMN tb_pg_agency_cost_policy.pf_mode_manual_void IS '후속 수동무효: ACTIVE|INACTIVE|OBSERVER';
COMMENT ON COLUMN tb_pg_agency_cost_policy.pf_mode_auto_refund IS '후속 환불: ACTIVE|INACTIVE|OBSERVER';
COMMENT ON COLUMN tb_pg_agency_cost_policy.pf_mode_manual_refund IS '후속 수동환불: ACTIVE|INACTIVE|OBSERVER';
COMMENT ON COLUMN tb_pg_agency_cost_policy.pf_mode_force_refund IS '후속 강제환불: ACTIVE|INACTIVE|OBSERVER';
COMMENT ON COLUMN tb_pg_agency_cost_policy.pf_mode_same_day IS '후속 당일환불: ACTIVE|INACTIVE|OBSERVER';

-- 연결된 설정 행의 기존 Y/N·시간을 원가 모드로 시드 (Y→ACTIVE, N→INACTIVE)
UPDATE tb_pg_agency_cost_policy c
SET
  pf_mode_auto_void = CASE WHEN EXISTS (
      SELECT 1 FROM tb_pg_agency a WHERE a.cost_policy_id = c.id
        AND UPPER(TRIM(COALESCE(a.pay_follow_auto_void_yn,'N'))) = 'Y') THEN 'ACTIVE' ELSE 'INACTIVE' END,
  pf_mode_email_void = CASE WHEN EXISTS (
      SELECT 1 FROM tb_pg_agency a WHERE a.cost_policy_id = c.id
        AND UPPER(TRIM(COALESCE(a.pay_follow_email_void_yn,'N'))) = 'Y') THEN 'ACTIVE' ELSE 'INACTIVE' END,
  pf_mode_manual_void = CASE WHEN EXISTS (
      SELECT 1 FROM tb_pg_agency a WHERE a.cost_policy_id = c.id
        AND UPPER(TRIM(COALESCE(a.pay_follow_manual_void_yn,'N'))) = 'Y') THEN 'ACTIVE' ELSE 'INACTIVE' END,
  pf_mode_auto_refund = CASE WHEN EXISTS (
      SELECT 1 FROM tb_pg_agency a WHERE a.cost_policy_id = c.id
        AND UPPER(TRIM(COALESCE(a.pay_follow_auto_refund_yn,'N'))) = 'Y') THEN 'ACTIVE' ELSE 'INACTIVE' END,
  pf_mode_manual_refund = CASE WHEN EXISTS (
      SELECT 1 FROM tb_pg_agency a WHERE a.cost_policy_id = c.id
        AND UPPER(TRIM(COALESCE(a.pay_follow_manual_refund_yn,'N'))) = 'Y') THEN 'ACTIVE' ELSE 'INACTIVE' END,
  pf_mode_force_refund = CASE WHEN EXISTS (
      SELECT 1 FROM tb_pg_agency a WHERE a.cost_policy_id = c.id
        AND UPPER(TRIM(COALESCE(a.pay_follow_force_refund_yn,'N'))) = 'Y') THEN 'ACTIVE' ELSE 'INACTIVE' END,
  pf_mode_same_day = CASE WHEN EXISTS (
      SELECT 1 FROM tb_pg_agency a WHERE a.cost_policy_id = c.id
        AND UPPER(TRIM(COALESCE(a.pay_follow_same_day_refund_yn,'N'))) = 'Y') THEN 'ACTIVE' ELSE 'INACTIVE' END,
  pf_void_start_min = (
      SELECT a.pf_void_start_min FROM tb_pg_agency a WHERE a.cost_policy_id = c.id AND a.pf_void_start_min IS NOT NULL LIMIT 1),
  pf_void_end_min = (
      SELECT a.pf_void_end_min FROM tb_pg_agency a WHERE a.cost_policy_id = c.id AND a.pf_void_end_min IS NOT NULL LIMIT 1),
  pf_refund_after_days = (
      SELECT a.pf_refund_after_days FROM tb_pg_agency a WHERE a.cost_policy_id = c.id AND a.pf_refund_after_days IS NOT NULL LIMIT 1),
  pf_force_after_days = (
      SELECT a.pf_force_after_days FROM tb_pg_agency a WHERE a.cost_policy_id = c.id AND a.pf_force_after_days IS NOT NULL LIMIT 1),
  pf_refund_window_start_min = (
      SELECT a.pf_refund_window_start_min FROM tb_pg_agency a WHERE a.cost_policy_id = c.id AND a.pf_refund_window_start_min IS NOT NULL LIMIT 1);

-- 연결 없는 원가: 벤더 계열 기본
UPDATE tb_pg_agency_cost_policy c
SET
  pf_mode_auto_void = CASE
    WHEN UPPER(REPLACE(TRIM(COALESCE(c.vendor_nm,'')), ' ', '_')) LIKE 'PAYSO%'
      OR UPPER(REPLACE(TRIM(COALESCE(c.vendor_nm,'')), ' ', '_')) LIKE 'KSNET%'
      OR UPPER(REPLACE(TRIM(COALESCE(c.vendor_nm,'')), ' ', '_')) LIKE 'CHILL%'
      THEN 'ACTIVE' ELSE pf_mode_auto_void END,
  pf_mode_email_void = CASE
    WHEN UPPER(REPLACE(TRIM(COALESCE(c.vendor_nm,'')), ' ', '_')) LIKE 'CHILL%'
      THEN 'ACTIVE' ELSE pf_mode_email_void END,
  pf_mode_manual_void = CASE
    WHEN UPPER(REPLACE(TRIM(COALESCE(c.vendor_nm,'')), ' ', '_')) LIKE 'JPAY%'
      THEN 'ACTIVE' ELSE pf_mode_manual_void END,
  pf_mode_auto_refund = CASE
    WHEN UPPER(REPLACE(TRIM(COALESCE(c.vendor_nm,'')), ' ', '_')) LIKE 'OMSPAY%'
      OR UPPER(REPLACE(TRIM(COALESCE(c.vendor_nm,'')), ' ', '_')) LIKE 'OMS%'
      THEN 'INACTIVE' ELSE 'ACTIVE' END,
  pf_mode_manual_refund = CASE
    WHEN UPPER(REPLACE(TRIM(COALESCE(c.vendor_nm,'')), ' ', '_')) LIKE 'JPAY%'
      THEN 'ACTIVE' ELSE pf_mode_manual_refund END,
  pf_mode_force_refund = CASE
    WHEN UPPER(REPLACE(TRIM(COALESCE(c.vendor_nm,'')), ' ', '_')) LIKE 'OMSPAY%'
      OR UPPER(REPLACE(TRIM(COALESCE(c.vendor_nm,'')), ' ', '_')) LIKE 'OMS%'
      THEN 'INACTIVE' ELSE 'ACTIVE' END,
  pf_mode_same_day = CASE
    WHEN UPPER(REPLACE(TRIM(COALESCE(c.vendor_nm,'')), ' ', '_')) LIKE 'ELEMENT%'
      THEN 'ACTIVE' ELSE pf_mode_same_day END
WHERE NOT EXISTS (SELECT 1 FROM tb_pg_agency a WHERE a.cost_policy_id = c.id);

-- PAYSO / KSNET 원가: 설정 플래그가 전부 N이어도 계열 기본(무효·환불·강제) 보정
UPDATE tb_pg_agency_cost_policy c
SET
  pf_mode_auto_void = 'ACTIVE',
  pf_mode_email_void = 'INACTIVE',
  pf_mode_manual_void = 'INACTIVE',
  pf_mode_auto_refund = 'ACTIVE',
  pf_mode_manual_refund = 'INACTIVE',
  pf_mode_force_refund = 'ACTIVE',
  pf_mode_same_day = 'INACTIVE'
WHERE UPPER(REPLACE(TRIM(COALESCE(c.vendor_nm, c.cost_nm, c.pg_cd, '')), ' ', '_')) LIKE 'PAYSO%'
   OR UPPER(REPLACE(TRIM(COALESCE(c.vendor_nm, c.cost_nm, c.pg_cd, '')), ' ', '_')) LIKE 'KSNET%'
   OR UPPER(TRIM(COALESCE(c.pg_cd, ''))) LIKE 'PS-%'
   OR UPPER(TRIM(COALESCE(c.pg_cd, ''))) LIKE 'KS-%';

-- 원가 모드 ACTIVE/OBSERVER 인 항목은 연결 설정에 자동 상속(Y). 예외 OFF(N)는 이후 UI에서만.
UPDATE tb_pg_agency a
SET
  pay_follow_auto_void_yn = CASE
    WHEN EXISTS (SELECT 1 FROM tb_pg_agency_cost_policy c WHERE c.id = a.cost_policy_id
      AND UPPER(TRIM(c.pf_mode_auto_void)) IN ('ACTIVE','OBSERVER')) THEN 'Y' ELSE 'N' END,
  pay_follow_email_void_yn = CASE
    WHEN EXISTS (SELECT 1 FROM tb_pg_agency_cost_policy c WHERE c.id = a.cost_policy_id
      AND UPPER(TRIM(c.pf_mode_email_void)) IN ('ACTIVE','OBSERVER')) THEN 'Y' ELSE 'N' END,
  pay_follow_manual_void_yn = CASE
    WHEN EXISTS (SELECT 1 FROM tb_pg_agency_cost_policy c WHERE c.id = a.cost_policy_id
      AND UPPER(TRIM(c.pf_mode_manual_void)) IN ('ACTIVE','OBSERVER')) THEN 'Y' ELSE 'N' END,
  pay_follow_auto_refund_yn = CASE
    WHEN EXISTS (SELECT 1 FROM tb_pg_agency_cost_policy c WHERE c.id = a.cost_policy_id
      AND UPPER(TRIM(c.pf_mode_auto_refund)) IN ('ACTIVE','OBSERVER')) THEN 'Y' ELSE 'N' END,
  pay_follow_manual_refund_yn = CASE
    WHEN EXISTS (SELECT 1 FROM tb_pg_agency_cost_policy c WHERE c.id = a.cost_policy_id
      AND UPPER(TRIM(c.pf_mode_manual_refund)) IN ('ACTIVE','OBSERVER')) THEN 'Y' ELSE 'N' END,
  pay_follow_force_refund_yn = CASE
    WHEN EXISTS (SELECT 1 FROM tb_pg_agency_cost_policy c WHERE c.id = a.cost_policy_id
      AND UPPER(TRIM(c.pf_mode_force_refund)) IN ('ACTIVE','OBSERVER')) THEN 'Y' ELSE 'N' END,
  pay_follow_same_day_refund_yn = CASE
    WHEN EXISTS (SELECT 1 FROM tb_pg_agency_cost_policy c WHERE c.id = a.cost_policy_id
      AND UPPER(TRIM(c.pf_mode_same_day)) IN ('ACTIVE','OBSERVER')) THEN 'Y' ELSE 'N' END
WHERE a.cost_policy_id IS NOT NULL;
