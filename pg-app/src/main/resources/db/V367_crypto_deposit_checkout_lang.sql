-- 크립토 입금 건 — 결제창 언어(거래명세서 메일 본문)
ALTER TABLE tb_crypto_deposit_txn ADD COLUMN IF NOT EXISTS checkout_lang VARCHAR(8);
COMMENT ON COLUMN tb_crypto_deposit_txn.checkout_lang IS '결제창 언어 KOR/ENG/JPN/CHN/THA';