-- レシピの表に「何人分」の列を足す
-- すでに登録済みのレシピがあれば、1人分として扱う
ALTER TABLE recipes ADD COLUMN servings INTEGER DEFAULT 1 NOT NULL;