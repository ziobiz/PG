-- 기본 결제한도 기준통화. 총판은 한도 기본 통화, 가맹은 FOLLOW(총판설정 따름) 또는 DIRECT(직접선택).
ALTER TABLE tb_settlement_setting ADD COLUMN IF NOT EXISTS pay_lmt_currency VARCHAR(8);
ALTER TABLE tb_settlement_setting ADD COLUMN IF NOT EXISTS pay_lmt_currency_mode VARCHAR(8);

-- 기존 총판 한도 금액의 단위를 유지한 채 기본 통화로 저장합니다. 이후에는 저장된 기본값을 사용합니다.
UPDATE tb_settlement_setting ss
SET pay_lmt_currency = UPPER(TRIM(SPLIT_PART(mp.base_currency, ',', 1)))
FROM tb_merchant_profile mp
JOIN tb_org_unit ou ON ou.id = mp.org_unit_id
WHERE ss.org_unit_id = mp.org_unit_id
  AND ou.org_level = 'MASTER_DIST'
  AND (ss.pay_lmt_currency IS NULL OR BTRIM(ss.pay_lmt_currency) = '')
  AND mp.base_currency IS NOT NULL
  AND BTRIM(SPLIT_PART(mp.base_currency, ',', 1)) <> '';

UPDATE tb_settlement_setting ss
SET pay_lmt_currency_mode = 'FOLLOW'
FROM tb_org_unit ou
WHERE ss.org_unit_id = ou.id
  AND ou.org_level = 'MERCHANT'
  AND (ss.pay_lmt_currency_mode IS NULL OR BTRIM(ss.pay_lmt_currency_mode) = '');
