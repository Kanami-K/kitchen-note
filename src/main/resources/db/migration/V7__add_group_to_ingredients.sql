-- 材料の表に「まとまり(A、B…)」の列を足す。空なら、まとまりなし
ALTER TABLE ingredients ADD COLUMN group_label VARCHAR(5);