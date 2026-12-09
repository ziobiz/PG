-- 결제대행사 등록(근원원가): FX 환율 기준 BOT(태국은행) / ECOS(한국은행)
ALTER TABLE tb_pg_agency_cost_policy
    ADD COLUMN IF NOT EXISTS fx_source VARCHAR(8) NOT NULL DEFAULT 'BOT';

COMMENT ON COLUMN tb_pg_agency_cost_policy.fx_source IS
    'DP FX 환율 출처: BOT=태국은행 일평균(THB 경유), ECOS=한국은행 731Y001(KRW 경유)';

-- 기존 등록분: KSNET·TAZAPAY(및 TAZA) = ECOS(한국), 나머지 = BOT(태국)
UPDATE tb_pg_agency_cost_policy
SET fx_source = 'ECOS'
WHERE upper(coalesce(pg_cd, '')) LIKE '%KSNET%'
   OR upper(coalesce(vendor_nm, '')) LIKE '%KSNET%'
   OR upper(coalesce(cost_nm, '')) LIKE '%KSNET%'
   OR upper(coalesce(pg_cd, '')) LIKE '%TAZAPAY%'
   OR upper(coalesce(vendor_nm, '')) LIKE '%TAZAPAY%'
   OR upper(coalesce(cost_nm, '')) LIKE '%TAZAPAY%'
   OR upper(coalesce(pg_cd, '')) LIKE '%TAZA%'
   OR upper(coalesce(vendor_nm, '')) LIKE '%TAZA%'
   OR upper(coalesce(cost_nm, '')) LIKE '%TAZA%';

UPDATE tb_pg_agency_cost_policy
SET fx_source = 'BOT'
WHERE fx_source IS NULL
   OR btrim(fx_source) = ''
   OR upper(btrim(fx_source)) NOT IN ('BOT', 'ECOS');
