-- TonAPI (TON Jetton) · NearBlocks (NEAR FT)
ALTER TABLE tb_hq_api_config ADD COLUMN IF NOT EXISTS crypto_tonapi_api_key VARCHAR(512);
ALTER TABLE tb_hq_api_config ADD COLUMN IF NOT EXISTS crypto_nearblocks_api_key VARCHAR(512);

COMMENT ON COLUMN tb_hq_api_config.crypto_tonapi_api_key IS
    'TonAPI Bearer (TON). 비우면 pg.crypto.chain.tonapi-api-key · TONAPI_API_KEY';
COMMENT ON COLUMN tb_hq_api_config.crypto_nearblocks_api_key IS
    'NearBlocks Bearer (NEAR FT). 비우면 pg.crypto.chain.nearblocks-api-key · NEARBLOCKS_API_KEY';