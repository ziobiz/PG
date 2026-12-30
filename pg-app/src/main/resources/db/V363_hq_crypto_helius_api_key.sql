-- Helius API Key (Solana SPL 입금 감시)
ALTER TABLE tb_hq_api_config ADD COLUMN IF NOT EXISTS crypto_helius_api_key VARCHAR(512);

COMMENT ON COLUMN tb_hq_api_config.crypto_helius_api_key IS
    'Helius API Key (Solana SPL). 비우면 pg.crypto.chain.helius-api-key · HELIUS_API_KEY';