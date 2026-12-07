-- 가맹점별 tp(Tazapay) 결제수단 스코프. 빈 값=본사설정 따름.
-- 예: CARD / KAKAOPAY / NAVERPAY,PAYCO / APM(간편결제만·카드제외)
ALTER TABLE tb_merchant_pg_binding
    ADD COLUMN IF NOT EXISTS tazapay_method_scope VARCHAR(120) NOT NULL DEFAULT '';

COMMENT ON COLUMN tb_merchant_pg_binding.tazapay_method_scope IS
    'tp(Tazapay) 가맹 허용 수단 CSV. 빈값=본사설정 따름. CARD,KAKAOPAY,NAVERPAY,PAYCO,SAMSUNGPAY 또는 APM(카드제외 간편결제). HQ 노출과 교집합.';
