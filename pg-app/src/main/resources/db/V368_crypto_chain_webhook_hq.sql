-- 온체인 입금 감시 — Alchemy·Helius 웹훅(무료티어 푸시, 30초 폴링 보조)
ALTER TABLE tb_hq_api_config ADD COLUMN IF NOT EXISTS crypto_chain_webhook_fast_yn VARCHAR(1) DEFAULT 'Y';
ALTER TABLE tb_hq_api_config ADD COLUMN IF NOT EXISTS crypto_alchemy_notify_auth_token VARCHAR(512);
ALTER TABLE tb_hq_api_config ADD COLUMN IF NOT EXISTS crypto_alchemy_webhook_signing_key VARCHAR(512);
ALTER TABLE tb_hq_api_config ADD COLUMN IF NOT EXISTS crypto_alchemy_webhook_ids_json TEXT;
ALTER TABLE tb_hq_api_config ADD COLUMN IF NOT EXISTS crypto_helius_webhook_auth_secret VARCHAR(512);
COMMENT ON COLUMN tb_hq_api_config.crypto_chain_webhook_fast_yn IS 'Y=Alchemy/Helius 웹훅 푸시 처리(폴링 병행)';
COMMENT ON COLUMN tb_hq_api_config.crypto_alchemy_notify_auth_token IS 'Alchemy Webhooks 대시보드 Auth Token(주소 동기화 API)';
COMMENT ON COLUMN tb_hq_api_config.crypto_alchemy_webhook_signing_key IS 'Alchemy Address Activity 웹훅 Signing Key';
COMMENT ON COLUMN tb_hq_api_config.crypto_alchemy_webhook_ids_json IS 'ICOPAY네트워크→Alchemy webhook_id JSON 예 {"BEP20":"wh_..."}';
COMMENT ON COLUMN tb_hq_api_config.crypto_helius_webhook_auth_secret IS 'Helius 웹훅 Authorization 헤더 검증값';