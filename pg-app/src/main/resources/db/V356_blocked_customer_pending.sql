-- V356: 차단관리 대기·보류, 결제 전 안내 표시 시각
SET client_min_messages TO WARNING;

ALTER TABLE tb_blocked_customer
  ADD COLUMN IF NOT EXISTS notice_shown_at TIMESTAMP;

COMMENT ON COLUMN tb_blocked_customer.notice_shown_at IS '차단 대기 고객 결제 안내를 표시한 시각';
COMMENT ON COLUMN tb_blocked_customer.active_yn IS 'Y 등록, N 해지, C 집계 중, P 대기, H 보류';

UPDATE tb_blocked_customer
SET active_yn = 'P',
    blocked_until = NULL,
    registered_by = NULL
WHERE active_yn = 'Y'
  AND source = 'AUTO'
  AND registered_by = 'AUTO';
