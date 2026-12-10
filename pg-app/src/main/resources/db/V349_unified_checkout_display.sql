-- V349: 통합결제 카드 — 로고·주문정보·구매자 항목 노출
SET client_min_messages TO WARNING;

ALTER TABLE tb_merchant_profile
  ADD COLUMN IF NOT EXISTS unified_pay_logo_mode VARCHAR(16) NOT NULL DEFAULT 'FOLLOW_WEB',
  ADD COLUMN IF NOT EXISTS unified_pay_logo_url VARCHAR(500),
  ADD COLUMN IF NOT EXISTS unified_pay_html_title VARCHAR(80),
  ADD COLUMN IF NOT EXISTS unified_pay_show_wallet_logo_yn VARCHAR(16) NOT NULL DEFAULT 'Y',
  ADD COLUMN IF NOT EXISTS unified_pay_show_amount_yn VARCHAR(16) NOT NULL DEFAULT 'Y',
  ADD COLUMN IF NOT EXISTS unified_pay_show_order_no_yn VARCHAR(16) NOT NULL DEFAULT 'FOLLOW_WEB',
  ADD COLUMN IF NOT EXISTS unified_pay_show_product_yn VARCHAR(16) NOT NULL DEFAULT 'FOLLOW_WEB',
  ADD COLUMN IF NOT EXISTS unified_pay_show_name_yn VARCHAR(16) NOT NULL DEFAULT 'FOLLOW_WEB',
  ADD COLUMN IF NOT EXISTS unified_pay_show_email_yn VARCHAR(16) NOT NULL DEFAULT 'FOLLOW_WEB',
  ADD COLUMN IF NOT EXISTS unified_pay_show_phone_yn VARCHAR(16) NOT NULL DEFAULT 'FOLLOW_WEB',
  ADD COLUMN IF NOT EXISTS unified_pay_show_country_yn VARCHAR(16) NOT NULL DEFAULT 'FOLLOW_WEB',
  ADD COLUMN IF NOT EXISTS unified_pay_show_shipping_yn VARCHAR(16) NOT NULL DEFAULT 'FOLLOW_WEB';

COMMENT ON COLUMN tb_merchant_profile.unified_pay_logo_mode IS '통합결제 로고 FOLLOW_WEB|FOLLOW_HQ|DEFAULT|HTML|ACTIVE|DISABLED';
COMMENT ON COLUMN tb_merchant_profile.unified_pay_show_wallet_logo_yn IS '통합결제 간편결제 로고 노출 Y|N';
COMMENT ON COLUMN tb_merchant_profile.unified_pay_show_amount_yn IS '통합결제 금액 노출 Y|N';
COMMENT ON COLUMN tb_merchant_profile.unified_pay_show_order_no_yn IS '통합결제 주문번호 노출 FOLLOW_WEB|Y|N';
COMMENT ON COLUMN tb_merchant_profile.unified_pay_show_product_yn IS '통합결제 상품명 노출 FOLLOW_WEB|Y|N';
COMMENT ON COLUMN tb_merchant_profile.unified_pay_show_name_yn IS '통합결제 성명 노출 FOLLOW_WEB|Y|N';
COMMENT ON COLUMN tb_merchant_profile.unified_pay_show_email_yn IS '통합결제 이메일 노출 FOLLOW_WEB|Y|N';
COMMENT ON COLUMN tb_merchant_profile.unified_pay_show_phone_yn IS '통합결제 전화번호 노출 FOLLOW_WEB|Y|N';
COMMENT ON COLUMN tb_merchant_profile.unified_pay_show_country_yn IS '통합결제 국가코드 노출 FOLLOW_WEB|Y|N';
COMMENT ON COLUMN tb_merchant_profile.unified_pay_show_shipping_yn IS '통합결제 배송주소 노출 FOLLOW_WEB|Y|N';
