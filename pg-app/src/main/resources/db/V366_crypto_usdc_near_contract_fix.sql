-- NEAR mainnet USDC (NEP-141) — NearBlocks contract_account_id 기준
UPDATE tb_crypto_asset_network
SET contract_hint = '17208628f84f5d6ad33f0da3bbbeb27ffcb398eac501a31bd6ad2011e36133a1'
WHERE asset_code = 'USDC' AND network_code = 'NEAR';