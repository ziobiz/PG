-- NEAR mainnet USDC (NEP-141) — 자동 Jetton/FT 매칭용
UPDATE tb_crypto_asset_network
SET contract_hint = '17208628f84f5d6ad33f0da6bb82afba58b022ae6c821a8bd7bd4b99ad9358'
WHERE asset_code = 'USDC' AND network_code = 'NEAR' AND (contract_hint IS NULL OR TRIM(contract_hint) = '');