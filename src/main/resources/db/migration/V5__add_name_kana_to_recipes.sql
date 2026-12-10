-- レシピの表に「よみがな」の列を足す
ALTER TABLE recipes ADD COLUMN name_kana VARCHAR(255);
-- 登録済みのレシピは、とりあえず料理名を入れておく
UPDATE recipes SET name_kana = name;
-- これからは必ず何か入るようにする
ALTER TABLE recipes ALTER COLUMN name_kana SET NOT NULL;