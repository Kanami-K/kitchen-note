package org.example.kitchennote.service;

import org.example.kitchennote.entity.Category;
import org.example.kitchennote.entity.Ingredient;
import org.example.kitchennote.entity.Recipe;
import org.example.kitchennote.entity.RecipeStep;
import org.example.kitchennote.form.IngredientForm;
import org.example.kitchennote.form.RecipeForm;
import org.example.kitchennote.form.StepForm;
import org.example.kitchennote.repository.CategoryRepository;
import org.example.kitchennote.repository.RecipeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

// @Service:「これは処理担当のクラスです」とSpringに知らせる目印
@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final CategoryRepository categoryRepository;
    private final QuantityCalculator quantityCalculator;

    public RecipeService(RecipeRepository recipeRepository,
                         CategoryRepository categoryRepository,
                         QuantityCalculator quantityCalculator) {
        this.recipeRepository = recipeRepository;
        this.categoryRepository = categoryRepository;
        this.quantityCalculator = quantityCalculator;
    }

    // レシピを全件、新しく登録した順に取り出す
    public List<Recipe> findAll() {
        return recipeRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    // IDを使って、レシピを1件だけ取り出す
    public Recipe findById(Long id) {
        // 見つからなければ「404(ない)」のエラーにする
        return recipeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    // 材料を1つずつ、作る人数に合わせて計算する
    public List<IngredientAmount> calculateIngredients(Recipe recipe, int servings) {
        List<IngredientAmount> result = new ArrayList<>();
        for (Ingredient ingredient : recipe.getIngredients()) {
            String quantity = quantityCalculator.calculate(
                    ingredient.getQuantity(), recipe.getServings(), servings);
            result.add(new IngredientAmount(ingredient.getName(), ingredient.getQuantity(), quantity));
        }
        return result;
    }

    // カテゴリを全件、ID順に取り出す(登録画面の選択肢に使う)
    public List<Category> findAllCategories() {
        return categoryRepository.findAll(Sort.by("id"));
    }

    // 入力内容をレシピとして保存する
    // @Transactional:途中で失敗したら、保存を全部なかったことにする
    @Transactional
    public long create(RecipeForm form) {
        // 選ばれたIDのカテゴリをDBから探す。なければエラーにする
        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("カテゴリが見つかりません"));

        // 入力用のRecipeFormから、保存用のRecipeに詰めかえる
        Recipe recipe = new Recipe();
        recipe.setName(form.getName());
        recipe.setCategory(category);
        recipe.setServings(form.getServings());
        recipe.setSourceUrl(form.getSourceUrl());
        recipe.setSourceName(form.getSourceName());
        recipe.setBookPage(form.getBookPage());
        recipe.setMemo(form.getMemo());
        recipe.setFavorite(form.isFavorite());

        // 材料を上から1行ずつ見ていく
        int displayOrder = 1;
        for (IngredientForm row : form.getIngredients()) {
            // 材料名が空の行は、何もせずに次の行へ進む
            if (row.getName() == null || row.getName().isBlank()) {
                continue;
            }
            Ingredient ingredient = new Ingredient();
            ingredient.setName(row.getName());
            ingredient.setQuantity(row.getQuantity());
            ingredient.setDisplayOrder(displayOrder);
            recipe.addIngredient(ingredient);
            // 番号を1つ増やす
            displayOrder++;
        }

        // 作り方も同じように、上から1行ずつ見ていく
        int stepNumber = 1;
        for (StepForm row : form.getSteps()) {
            if (row.getDescription() == null || row.getDescription().isBlank()) {
                continue;
            }
            RecipeStep step = new RecipeStep();
            step.setDescription(row.getDescription());
            step.setStepNumber(stepNumber);
            recipe.addStep(step);
            stepNumber++;
        }

        // DBに保存する。材料と作り方も一緒に保存される
        recipeRepository.save(recipe);

        // 保存したレシピのIDを返す(登録後に詳細画面へ移動するため)
        return recipe.getId();
    }


    // レシピを削除する。材料と作り方も一緒に消える
    @Transactional
    public void delete(Long id) {
        Recipe recipe = findById(id);
        recipeRepository.delete(recipe);
    }
}