package org.example.kitchennote.service;

import org.example.kitchennote.entity.Category;
import org.example.kitchennote.entity.Recipe;
import org.example.kitchennote.form.RecipeForm;
import org.example.kitchennote.repository.CategoryRepository;
import org.example.kitchennote.repository.RecipeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// @Service:「これは処理担当のクラスです」とSpringに知らせる目印
@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final CategoryRepository categoryRepository;

    // 使う部品が2つになったので、2つとも受け取る
    public RecipeService(RecipeRepository recipeRepository, CategoryRepository categoryRepository) {
        this.recipeRepository = recipeRepository;
        this.categoryRepository = categoryRepository;
    }

    // レシピを全件、新しく登録した順に取り出す
    public List<Recipe> findAll() {
        return recipeRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    // カテゴリを全件、ID順に取り出す(登録画面の選択肢に使う)
    public List<Category> findAllCategories() {
        return categoryRepository.findAll(Sort.by("id"));
    }

    // 入力内容をレシピとして保存する
    // @Transactional:途中で失敗したら、保存を全部なかったことにする
    @Transactional
    public void create(RecipeForm form) {
        // 選ばれたIDのカテゴリをDBから探す。なければエラーにする
        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("カテゴリが見つかりません"));

        // 入力用のRecipeFormから、保存用のRecipeに詰めかえる
        Recipe recipe = new Recipe();
        recipe.setName(form.getName());
        recipe.setCategory(category);
        recipe.setServings(form.getServings());

        // DBに保存する
        recipeRepository.save(recipe);
    }
}