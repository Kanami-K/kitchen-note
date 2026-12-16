package org.example.kitchennote.service;

import org.example.kitchennote.entity.MenuItem;
import org.example.kitchennote.entity.Recipe;
import org.example.kitchennote.repository.MenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// 今日の献立の処理担当
@Service
public class MenuService {

    private final MenuItemRepository menuItemRepository;
    private final RecipeService recipeService;
    private final QuantityCalculator quantityCalculator;
    private final FoodService foodService;

    public MenuService(MenuItemRepository menuItemRepository,
                       RecipeService recipeService,
                       QuantityCalculator quantityCalculator,
                       FoodService foodService) {
        this.menuItemRepository = menuItemRepository;
        this.recipeService = recipeService;
        this.quantityCalculator = quantityCalculator;
        this.foodService = foodService;
    }

    // 今日の献立を取り出す。LocalDate.now()は「今日の日付」
    public List<MenuItem> findToday() {
        return menuItemRepository.findByMenuDateOrderById(LocalDate.now());
    }

    // 献立の料理に必要な材料を、全部まとめて、スーパーの売り場ごとに分ける
    // 返すもの:売り場 → (材料名 → 合計の分量)。例:野菜・果物 → {じゃがいも → 5個, たまねぎ → 2個}
    public Map<String, Map<String, String>> calculateNeeded(List<MenuItem> items) {
        // 食材リストの対応表(比べるための形 → 代表の名前)
        Map<String, String> nameTable = foodService.nameTable();

        // 1. 同じ食材ごとに、分量を集める(例:しょうゆ → 大さじ3、大さじ1)
        Map<String, List<String>> quantities = new LinkedHashMap<>();
        // 画面に出す名前(食材リストにあれば代表の名前、なければ最初に出てきた書き方)
        Map<String, String> displayNames = new LinkedHashMap<>();
        for (MenuItem item : items) {
            // 献立に入れた人数で計算した材料を、1つずつ見る
            for (IngredientAmount row : recipeService.calculateIngredients(item.getRecipe(), item.getServings())) {
                // 「ジャガイモ」も「じゃがいも」も、比べるための形は「じゃがいも」
                String key = IngredientNameNormalizer.key(row.name());
                // 食材リストにある書き方なら、代表の名前(例:「玉ねぎ」→「たまねぎ」)
                String foodName = nameTable.get(key);
                String group = (foodName != null) ? foodName : key;

                displayNames.putIfAbsent(group, (foodName != null) ? foodName : row.name());
                // その食材が初めてなら、空のリストを用意してから分量を入れる
                quantities.computeIfAbsent(group, g -> new ArrayList<>()).add(row.quantity());
            }
        }

        // 2. 売り場ごとの入れ物を、食材リストと同じ順番(野菜・果物、肉、魚…)で用意する
        Map<String, Map<String, String>> needed = new LinkedHashMap<>();
        for (String kind : FoodService.KINDS) {
            needed.put(kind, new LinkedHashMap<>());
        }

        // 3. 集めた分量を食材ごとに合計して(例:しょうゆ → 大さじ4)、その食材の売り場の入れ物に入れる
        // 食材リストにない材料は「その他」に入れる
        Map<String, String> kindTable = foodService.kindTable();
        for (Map.Entry<String, List<String>> entry : quantities.entrySet()) {
            String name = displayNames.get(entry.getKey());
            String kind = kindTable.getOrDefault(name, "その他");
            if (!needed.containsKey(kind)) {
                kind = "その他";
            }
            needed.get(kind).put(name, quantityCalculator.total(entry.getValue()));
        }

        // 4. 材料が1つもない売り場は、表示しないので消す
        needed.values().removeIf(Map::isEmpty);
        return needed;
    }

    // 今日の献立に追加する
    @Transactional
    public void add(Long recipeId, int servings) {
        Recipe recipe = recipeService.findById(recipeId);
        LocalDate today = LocalDate.now();

        // もう献立に入っていればそれを使い、なければ新しく作る
        MenuItem item = menuItemRepository.findByMenuDateAndRecipeId(today, recipeId)
                .orElseGet(MenuItem::new);
        item.setMenuDate(today);
        item.setRecipe(recipe);
        // 1より小さい数が送られてきたら、お手本の人数にする。99より大きいときは99にする
        item.setServings(servings < 1 ? recipe.getServings() : Math.min(servings, 99));
        menuItemRepository.save(item);
    }

    // 献立から外す(レシピは消えない)
    @Transactional
    public void remove(Long id) {
        menuItemRepository.deleteById(id);
    }
}