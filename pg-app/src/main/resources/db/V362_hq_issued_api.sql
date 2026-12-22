-- V362: 본사 발급 API (OPS Export 등) 토큰 보관
SET client_min_messages TO WARNING;

CREATE TABLE IF NOT EXISTS tb_hq_issued_api (
    api_cd          VARCHAR(40) PRIMARY KEY,
    api_nm          VARCHAR(120) NOT NULL,
    consumer_nm     VARCHAR(120),
    token_value     VARCHAR(256),
    token_source    VARCHAR(20) NOT NULL DEFAULT 'NONE',
    use_yn          VARCHAR(1) NOT NULL DEFAULT 'Y',
    issued_at       TIMESTAMP,
    issued_by       VARCHAR(80),
    rotated_at      TIMESTAMP,
    rotated_by      VARCHAR(80),
    remark          VARCHAR(500),
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE tb_hq_issued_api IS
    '본사가 외부 연동(ON 등)에 발급하는 API 토큰. 가맹 브로커 시크릿과 분리.';
COMMENT ON COLUMN tb_hq_issued_api.token_source IS
    'NONE=미발급, ENV=서버 env 이관, ISSUED=본사 화면 발급';

INSERT INTO tb_hq_issued_api (api_cd, api_nm, consumer_nm, token_source, remark)
VALUES (
    'OPS_EXPORT',
    'OPS Export API',
    'ON',
    'NONE',
    'ON 본사정산 읽기 전용 Export. Authorization Bearer.'
)
ON CONFLICT (api_cd) DO NOTHING;
