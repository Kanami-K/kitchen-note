package org.example.kitchennote.service;

import org.example.kitchennote.entity.Food;
import org.example.kitchennote.repository.FoodRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// 食材リストの処理担当
@Service
public class FoodService {

    // 食材の種類(スーパーの売り場)。画面にはこの順番で並べる
    // 買い物のときに、売り場ごとにまとめて買えるようにするため
    public static final List<String> KINDS = List.of(
            "野菜・果物", "肉", "魚", "卵・乳製品", "豆腐・大豆製品", "缶詰・乾物", "調味料", "その他");

    private final FoodRepository foodRepository;

    public FoodService(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    // 食材を、種類ごと・名前順に取り出す
    public List<Food> findAll() {
        return foodRepository.findAll(Sort.by("kind", "name"));
    }

    // 食材を売り場ごとに分けて返す(例:野菜・果物 → [じゃがいも, たまねぎ…])
    public Map<String, List<Food>> findAllByKind() {
        // LinkedHashMap:入れた順番(KINDSの順番)を守ってくれる
        Map<String, List<Food>> result = new LinkedHashMap<>();
        for (String kind : KINDS) {
            result.put(kind, new ArrayList<>());
        }
        for (Food food : foodRepository.findAll(Sort.by("name"))) {
            // 知らない売り場のときは「その他」に入れる
            String kind = result.containsKey(food.getKind()) ? food.getKind() : "その他";
            result.get(kind).add(food);
        }
        return result;
    }

    // 食材の名前だけを取り出す(登録画面の入力候補に使う)
    public List<String> findAllNames() {
        List<String> names = new ArrayList<>();
        for (Food food : foodRepository.findAll(Sort.by("name"))) {
            names.add(food.getName());
        }
        return names;
    }

    // 「比べるための形」から「代表の名前」を引ける対応表を作る
    // 例:たまねぎ → たまねぎ、玉ねぎ → たまねぎ、玉葱 → たまねぎ
    public Map<String, String> nameTable() {
        Map<String, String> table = new HashMap<>();
        for (Food food : foodRepository.findAll()) {
            table.put(IngredientNameNormalizer.key(food.getName()), food.getName());
            for (String alias : food.getAliasList()) {
                // 同じ別名がほかの食材にもあれば、先に登録したほうを使う
                table.putIfAbsent(IngredientNameNormalizer.key(alias), food.getName());
            }
        }
        return table;
    }

    // 代表の名前から、食材の売り場を引ける対応表を作る(例:たまねぎ → 野菜・果物、しょうゆ → 調味料)
    public Map<String, String> kindTable() {
        Map<String, String> table = new HashMap<>();
        for (Food food : foodRepository.findAll()) {
            table.put(food.getName(), food.getKind());
        }
        return table;
    }

    // 食材を追加する。うまくいかないときは、理由の文を返す(うまくいったら null)
    public String add(String name, String kind, String aliases) {
        if (name == null || name.isBlank()) {
            return "食材の名前を入れてください";
        }
        if (name.strip().length() > 50) {
            return "食材の名前は50文字以内で入れてください";
        }
        // すでに名前か別名で登録されていないか調べる(ジャガイモ と じゃがいも も同じとみなす)
        String already = nameTable().get(IngredientNameNormalizer.key(name));
        if (already != null) {
            return "「" + name.strip() + "」は「" + already + "」として登録されています";
        }
        Food food = new Food();
        food.setName(name.strip());
        food.setKind(KINDS.contains(kind) ? kind : "その他");
        food.setAliases(cleanAliases(aliases));
        foodRepository.save(food);
        return null;
    }

    // 別名を書きかえる
    public void updateAliases(Long id, String aliases) {
        // findById:IDで探す。なければ何もしない
        foodRepository.findById(id).ifPresent(food -> {
            food.setAliases(cleanAliases(aliases));
            foodRepository.save(food);
        });
    }

    // 食材を消す(レシピの材料は消えない。献立でまとめるときに使わなくなるだけ)
    public void delete(Long id) {
        foodRepository.deleteById(id);
    }

    // 別名の入力を整える(「,」も「、」にそろえ、空なら null にする)
    private String cleanAliases(String aliases) {
        if (aliases == null || aliases.isBlank()) {
            return null;
        }
        List<String> list = new ArrayList<>();
        for (String alias : aliases.split("[、,，]")) {
            if (!alias.isBlank()) {
                list.add(alias.strip());
            }
        }
        String joined = String.join("、", list);
        // 表の列は500文字までなので、長すぎる分は切る
        return joined.isEmpty() ? null : joined.substring(0, Math.min(joined.length(), 500));
    }
}