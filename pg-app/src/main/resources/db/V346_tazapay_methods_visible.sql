-- Tazapay URL/인라인 결제창 노출 수단(본사). CARD + 한국 APM(카카오·네이버·페이코·삼성). 토스 제외.
ALTER TABLE tb_hq_api_config
    ADD COLUMN IF NOT EXISTS tazapay_methods_visible VARCHAR(200) NOT NULL DEFAULT 'CARD,KAKAOPAY,NAVERPAY,PAYCO,SAMSUNGPAY';

COMMENT ON COLUMN tb_hq_api_config.tazapay_methods_visible IS
    'Tazapay 결제창 노출 수단 CSV (CARD,KAKAOPAY,NAVERPAY,PAYCO,SAMSUNGPAY). 가맹은 본사설정 따름.';
