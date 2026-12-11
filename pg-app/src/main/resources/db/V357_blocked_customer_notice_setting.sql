-- V357: 차단 대기 고객 최종 결제 안내 사용 여부
SET client_min_messages TO WARNING;

ALTER TABLE tb_hq_blocked_customer_policy
  ADD COLUMN IF NOT EXISTS notice_yn VARCHAR(1) NOT NULL DEFAULT 'N';

COMMENT ON COLUMN tb_hq_blocked_customer_policy.notice_yn IS '대기·보류 고객 최종 결제 안내. Y 사용, N 미사용. 기본 미사용';

ALTER TABLE tb_merchant_profile
  ADD COLUMN IF NOT EXISTS blocked_customer_notice_mode VARCHAR(16) NOT NULL DEFAULT 'FOLLOW_HQ';

COMMENT ON COLUMN tb_merchant_profile.blocked_customer_notice_mode IS '차단알림 설정. FOLLOW_HQ 본사설정 따름, Y 사용, N 미사용';
