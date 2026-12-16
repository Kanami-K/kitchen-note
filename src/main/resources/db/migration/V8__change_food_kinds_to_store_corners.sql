-- 食材の種類を、スーパーの売り場に合わせて分け直す
-- 野菜・果物 / 肉 / 魚 / 卵・乳製品 / 豆腐・大豆製品 / 缶詰・乾物 / 調味料 / その他

-- 1. 野菜は「野菜・果物」の売り場にする
UPDATE foods SET kind = '野菜・果物' WHERE kind = '野菜';

-- 2. 「肉・魚・卵」に入っていたものを、売り場ごとに分ける
UPDATE foods SET kind = '魚' WHERE name = '鮭';
UPDATE foods SET kind = '缶詰・乾物' WHERE name IN ('ツナ缶', 'ホールトマト缶');
UPDATE foods SET kind = '卵・乳製品' WHERE name IN ('卵', '牛乳', 'バター');
UPDATE foods SET kind = '豆腐・大豆製品' WHERE name IN ('豆腐', '油揚げ');
-- 残りの「肉・魚・卵」(鶏肉、豚肉、ベーコンなど)は「肉」にする
UPDATE foods SET kind = '肉' WHERE kind = '肉・魚・卵';

-- 3. 鮭の別名に「生鮭」を足す(最初のままのときだけ)
UPDATE foods SET aliases = 'さけ、生鮭' WHERE name = '鮭' AND aliases = 'さけ';

-- 4. よく使う食材を足す(同じ名前がもうあれば足さない)
INSERT INTO foods (name, kind, aliases)
SELECT '牛こま切れ肉', '肉', '牛こま、牛小間' WHERE NOT EXISTS (SELECT 1 FROM foods WHERE name = '牛こま切れ肉');
INSERT INTO foods (name, kind, aliases)
SELECT '豚ロース薄切り肉', '肉', '豚ロース' WHERE NOT EXISTS (SELECT 1 FROM foods WHERE name = '豚ロース薄切り肉');
INSERT INTO foods (name, kind, aliases)
SELECT 'ハム', '肉', NULL WHERE NOT EXISTS (SELECT 1 FROM foods WHERE name = 'ハム');
INSERT INTO foods (name, kind, aliases)
SELECT 'レモン', '野菜・果物', NULL WHERE NOT EXISTS (SELECT 1 FROM foods WHERE name = 'レモン');
INSERT INTO foods (name, kind, aliases)
SELECT 'バナナ', '野菜・果物', NULL WHERE NOT EXISTS (SELECT 1 FROM foods WHERE name = 'バナナ');
INSERT INTO foods (name, kind, aliases)
SELECT 'しらたき', '豆腐・大豆製品', '糸こんにゃく' WHERE NOT EXISTS (SELECT 1 FROM foods WHERE name = 'しらたき');
INSERT INTO foods (name, kind, aliases)
SELECT '乾燥わかめ', '缶詰・乾物', 'わかめ' WHERE NOT EXISTS (SELECT 1 FROM foods WHERE name = '乾燥わかめ');
INSERT INTO foods (name, kind, aliases)
SELECT 'かつお節', '缶詰・乾物', 'かつおぶし' WHERE NOT EXISTS (SELECT 1 FROM foods WHERE name = 'かつお節');