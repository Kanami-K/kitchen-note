package org.example.kitchennote.service;

import org.example.kitchennote.entity.MenuItem;
import org.example.kitchennote.entity.Recipe;
import org.example.kitchennote.repository.MenuItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

// 今日の献立の処理担当
@Service
public class MenuService {

    private final MenuItemRepository menuItemRepository;
    private final RecipeService recipeService;

    public MenuService(MenuItemRepository menuItemRepository, RecipeService recipeService) {
        this.menuItemRepository = menuItemRepository;
        this.recipeService = recipeService;
    }

    // 今日の献立を取り出す。LocalDate.now()は「今日の日付」
    public List<MenuItem> findToday() {
        return menuItemRepository.findByMenuDateOrderById(LocalDate.now());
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
        // 1より小さい数が送られてきたら、お手本の人数にする
        item.setServings(servings < 1 ? recipe.getServings() : servings);
        menuItemRepository.save(item);
    }

    // 献立から外す(レシピは消えない)
    @Transactional
    public void remove(Long id) {
        menuItemRepository.deleteById(id);
    }
}