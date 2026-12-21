-- V360: Omise(Opn) 샌드박스 결제대행사 시드 — THB 카드 인라인
-- API Key(public/secret)는 본사 결제대행사 설정에서 입력(저장소에 시크릿 미포함).
SET client_min_messages TO WARNING;

INSERT INTO tb_pg_agency (
  pg_cd, pg_nm, use_yn, operational_yn, sandbox_yn,
  merchant_mid, api_key, md5_secret_key, endpoint_api, credentials_extra_json,
  integ_noti_yn, integ_url_pay_yn, integ_web_chatbot_yn, integ_api_yn,
  integ_url_pay_repay_yn, integ_api_subscription_yn,
  pay_follow_auto_void_yn, pay_follow_email_void_yn, pay_follow_manual_void_yn,
  pay_follow_auto_refund_yn, pay_follow_manual_refund_yn, pay_follow_force_refund_yn,
  pay_follow_same_day_refund_yn, created_at
)
SELECT
  'OMISE',
  'Omise (THB·카드·Sandbox)',
  'Y',
  'Y',
  'Y',
  NULL,
  NULL,
  NULL,
  'https://api.omise.co',
  '{"env":"SANDBOX","amountModeHint":"STANDARD","settlementCurrencyHint":"THB","publicKey":"","note":"Dashboard test keys: pkey_test_ / skey_test_"}',
  'Y',
  'Y',
  'N',
  'Y',
  'N',
  'N',
  'N',
  'N',
  'N',
  'N',
  'N',
  'N',
  'N',
  NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM tb_pg_agency WHERE UPPER(TRIM(REPLACE(pg_cd, ' ', '_'))) = 'OMISE'
);

UPDATE tb_pg_agency
SET
  pg_nm = COALESCE(NULLIF(TRIM(pg_nm), ''), 'Omise (THB·카드·Sandbox)'),
  sandbox_yn = 'Y',
  use_yn = 'Y',
  operational_yn = 'Y',
  integ_url_pay_yn = 'Y',
  integ_api_yn = 'Y',
  integ_noti_yn = COALESCE(NULLIF(TRIM(integ_noti_yn), ''), 'Y'),
  endpoint_api = COALESCE(NULLIF(TRIM(endpoint_api), ''), 'https://api.omise.co'),
  credentials_extra_json = CASE
    WHEN credentials_extra_json IS NULL OR BTRIM(credentials_extra_json) = '' THEN
      '{"env":"SANDBOX","amountModeHint":"STANDARD","settlementCurrencyHint":"THB","publicKey":"","note":"Dashboard test keys: pkey_test_ / skey_test_"}'
    ELSE credentials_extra_json
  END
WHERE UPPER(TRIM(REPLACE(pg_cd, ' ', '_'))) = 'OMISE';

-- 본사 URL결제설정: STANDARD · 실결제 THB
DO $$
DECLARE
  r RECORD;
  j jsonb;
  omise_cfg jsonb := '{"amountMode":"STANDARD","settlementCurrency":"THB","displayCurrency":"THB","fxMode":"AUTO","displayCurrencyMode":"FIXED"}'::jsonb;
BEGIN
  FOR r IN
    SELECT id, COALESCE(NULLIF(BTRIM(url_pay_display_fx_json), ''), '{}')::jsonb AS fx
    FROM tb_hq_api_config
  LOOP
    j := r.fx;
    IF jsonb_typeof(j->'pgSettings') IS DISTINCT FROM 'object' THEN
      j := jsonb_set(j, '{pgSettings}', '{}'::jsonb, true);
    END IF;
    IF j->'pgSettings'->'OMISE' IS NULL THEN
      j := jsonb_set(j, '{pgSettings,OMISE}', omise_cfg, true);
      UPDATE tb_hq_api_config
      SET url_pay_display_fx_json = j::text
      WHERE id = r.id;
    END IF;
  END LOOP;
END $$;
