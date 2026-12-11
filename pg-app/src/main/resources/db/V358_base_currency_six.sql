-- 본사·총판 기준 화폐를 최대 6종까지 저장할 수 있도록 길이를 늘립니다.
ALTER TABLE IF EXISTS tb_merchant_profile ALTER COLUMN base_currency TYPE VARCHAR(48);
ALTER TABLE IF EXISTS tb_merchant_move_log ALTER COLUMN base_currency TYPE VARCHAR(48);
