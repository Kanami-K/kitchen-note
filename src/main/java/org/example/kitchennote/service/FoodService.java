package org.example.kitchennote.service;

import org.example.kitchennote.entity.Food;
import org.example.kitchennote.repository.FoodRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// 食材リストの処理担当
@Service
public class FoodService {

    private final FoodRepository foodRepository;

    public FoodService(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    // 食材を、種類ごと・名前順に取り出す
    public List<Food> findAll() {
        return foodRepository.findAll(Sort.by("kind", "name"));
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
}