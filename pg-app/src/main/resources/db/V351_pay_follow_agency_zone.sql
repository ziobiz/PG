-- V351: 원가 대행사별 후속조치 기준 국가(Zone). NULL/빈값 = 본사 시간 선택 국가 따름.
SET client_min_messages TO WARNING;

ALTER TABLE tb_pg_agency_cost_policy
  ADD COLUMN IF NOT EXISTS pf_follow_ref_zone VARCHAR(64);

ALTER TABLE tb_pg_agency
  ADD COLUMN IF NOT EXISTS pf_follow_ref_zone VARCHAR(64);

COMMENT ON COLUMN tb_pg_agency_cost_policy.pf_follow_ref_zone IS '후속조치 기준 Zone. NULL이면 본사 시간 선택 국가';
COMMENT ON COLUMN tb_pg_agency.pf_follow_ref_zone IS '후속조치 기준 Zone. NULL이면 본사 시간 선택 국가';
