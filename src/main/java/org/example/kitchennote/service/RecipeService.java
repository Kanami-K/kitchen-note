package org.example.kitchennote.service;

import org.example.kitchennote.entity.Category;
import org.example.kitchennote.entity.Ingredient;
import org.example.kitchennote.entity.Recipe;
import org.example.kitchennote.entity.RecipeStep;
import org.example.kitchennote.form.IngredientForm;
import org.example.kitchennote.form.RecipeForm;
import org.example.kitchennote.form.SearchForm;
import org.example.kitchennote.form.StepForm;
import org.example.kitchennote.repository.CategoryRepository;
import org.example.kitchennote.repository.RecipeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// @Service:「これは処理担当のクラスです」とSpringに知らせる目印
@Service
public class RecipeService {

    // 材料名の最後の「 A」「 B」を見つけるための形(例:「水 A」→ 水 と A に分ける)
    private static final Pattern GROUP_MARK = Pattern.compile("(.+?)[\\s\\u3000]+([A-D\\uFF21-\\uFF24])");

    private final RecipeRepository recipeRepository;
    private final CategoryRepository categoryRepository;
    private final QuantityCalculator quantityCalculator;
    private final FoodService foodService;

    public RecipeService(RecipeRepository recipeRepository,
                         CategoryRepository categoryRepository,
                         QuantityCalculator quantityCalculator,
                         FoodService foodService) {
        this.recipeRepository = recipeRepository;
        this.categoryRepository = categoryRepository;
        this.quantityCalculator = quantityCalculator;
        this.foodService = foodService;
    }

    // 検索条件に合うレシピを取り出す
    // @Transactional(readOnly = true):読むだけの処理。材料を取り出すあいだ、DBとのつながりを保つ
    @Transactional(readOnly = true)
    public List<Recipe> search(SearchForm form) {
        // 料理名順なら、よみがなで並べる。よみがなが同じなら料理名で
        Sort sort = "name".equals(form.getSort())
                ? Sort.by("nameKana").and(Sort.by("name"))
                : Sort.by(Sort.Direction.DESC, "createdAt");
        // 1. カテゴリとお気に入りの条件で、DBから取り出す
        List<Recipe> recipes = recipeRepository.search(form.getCategoryId(), form.isFavorite(), sort);

        // 2. 料理名と材料名の条件は、書き方のゆれをそろえてから比べる
        String keyword = toSearchKey(form.getKeyword());
        String ingredient = toSearchKey(form.getIngredient());
        // 食材リストの対応表(例:玉ねぎ → たまねぎ)。材料名で探すときだけ使う
        Map<String, String> nameTable = (ingredient == null) ? Map.of() : foodService.nameTable();
        // 探す材料の代表の名前(食材リストになければ null)
        String foodName = (ingredient == null) ? null : nameTable.get(ingredient);

        List<Recipe> result = new ArrayList<>();
        for (Recipe recipe : recipes) {
            if (keyword != null && !matchesName(recipe, keyword)) {
                continue;
            }
            if (ingredient != null && !hasIngredient(recipe, ingredient, foodName, nameTable)) {
                continue;
            }
            result.add(recipe);
        }
        return result;
    }

    // 料理名かよみがなに、探す言葉が入っているか(カタカナとひらがなの違いは気にしない)
    private boolean matchesName(Recipe recipe, String keyword) {
        String name = toSearchKey(recipe.getName());
        String kana = toSearchKey(recipe.getNameKana());
        return (name != null && name.contains(keyword)) || (kana != null && kana.contains(keyword));
    }

    // 探す材料がレシピに入っているか
    // 例:「たまねぎ」で探すと、「玉ねぎ」「玉葱(中)」と書いたレシピも見つかる
    private boolean hasIngredient(Recipe recipe, String ingredient, String foodName,
                                  Map<String, String> nameTable) {
        for (Ingredient row : recipe.getIngredients()) {
            String key = toSearchKey(row.getName());
            if (key == null) {
                continue;
            }
            // 名前の一部が同じ(「鶏」で「鶏もも肉」も見つかる)
            if (key.contains(ingredient)) {
                return true;
            }
            // 食材リストで、同じ食材とされている
            if (foodName != null && foodName.equals(nameTable.get(key))) {
                return true;
            }
        }
        return false;
    }

    // 比べるための形にする(カタカナ→ひらがな、全角→半角、英字は小文字)。空なら null
    private String toSearchKey(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return IngredientNameNormalizer.key(text).toLowerCase();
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
            result.add(new IngredientAmount(ingredient.getName(), ingredient.getGroupLabel(),
                    ingredient.getQuantity(), quantity));
        }
        // まとまりのない材料を先に、そのあとA、B…の順に並べる(同じまとまりの中は登録した順のまま)
        result.sort(Comparator.comparing(IngredientAmount::group,
                Comparator.nullsFirst(String::compareTo)));
        return result;
    }

    // カテゴリを全件、ID順に取り出す(登録画面の選択肢に使う)
    public List<Category> findAllCategories() {
        return categoryRepository.findAll(Sort.by("id"));
    }

    // 新しいレシピとして保存する
    // @Transactional:途中で失敗したら、保存を全部なかったことにする
    @Transactional
    public Long create(RecipeForm form) {
        Recipe recipe = new Recipe();
        applyForm(form, recipe);
        recipeRepository.save(recipe);
        // 保存したレシピのIDを返す(登録後に詳細画面へ移動するため)
        return recipe.getId();
    }

    // 登録済みのレシピを、入力内容で書きかえる
    @Transactional
    public void update(Long id, RecipeForm form) {
        Recipe recipe = findById(id);
        // 材料と作り方をいったん全部外す(DBからも消える)
        recipe.getIngredients().clear();
        recipe.getSteps().clear();
        // 入力内容で、作り直す
        applyForm(form, recipe);
        recipeRepository.save(recipe);
    }

    // 登録済みのレシピを、入力画面用のRecipeFormに詰めかえる(編集画面で使う)
    public RecipeForm toForm(Recipe recipe) {
        // 新しいRecipeFormには、空の行(材料15行、作り方10行)が用意されている
        RecipeForm form = new RecipeForm();
        form.setName(recipe.getName());
        // よみがなが料理名から作ったものなら、入力欄は空にしておく
        if (!recipe.getNameKana().equals(toSortKana(null, recipe.getName()))) {
            form.setNameKana(recipe.getNameKana());
        }
        form.setCategoryId(recipe.getCategory().getId());
        form.setServings(recipe.getServings());
        form.setSourceUrl(recipe.getSourceUrl());
        form.setSourceName(recipe.getSourceName());
        form.setBookPage(recipe.getBookPage());
        form.setMemo(recipe.getMemo());
        form.setFavorite(recipe.isFavorite());

        // 上の行から順に、登録済みの材料を入れていく
        List<Ingredient> ingredients = recipe.getIngredients();
        for (int i = 0; i < ingredients.size() && i < form.getIngredients().size(); i++) {
            form.getIngredients().get(i).setName(ingredients.get(i).getName());
            form.getIngredients().get(i).setQuantity(ingredients.get(i).getQuantity());
            form.getIngredients().get(i).setGroupLabel(ingredients.get(i).getGroupLabel());
        }

        // 作り方も同じように入れていく
        List<RecipeStep> steps = recipe.getSteps();
        for (int i = 0; i < steps.size() && i < form.getSteps().size(); i++) {
            form.getSteps().get(i).setDescription(steps.get(i).getDescription());
        }
        return form;
    }

    // お気に入りを切り替える(★なら☆に、☆なら★に)
    @Transactional
    public void toggleFavorite(Long id) {
        Recipe recipe = findById(id);
        // ! は「反対にする」という意味
        recipe.setFavorite(!recipe.isFavorite());
    }

    // レシピを削除する。材料と作り方も一緒に消える
    @Transactional
    public void delete(Long id) {
        Recipe recipe = findById(id);
        recipeRepository.delete(recipe);
    }

    // 入力内容を、保存用のRecipeに詰めかえる(登録と編集で共通)
    private void applyForm(RecipeForm form, Recipe recipe) {
        // 選ばれたIDのカテゴリをDBから探す。なければエラーにする
        Category category = categoryRepository.findById(form.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("カテゴリが見つかりません"));

        recipe.setName(form.getName());
        recipe.setNameKana(toSortKana(form.getNameKana(), form.getName()));
        recipe.setCategory(category);
        recipe.setServings(form.getServings());
        recipe.setSourceUrl(form.getSourceUrl());
        recipe.setSourceName(form.getSourceName());
        recipe.setBookPage(form.getBookPage());
        recipe.setMemo(form.getMemo());
        recipe.setFavorite(form.isFavorite());

        // 材料を上から1行ずつ見ていく。空の行は飛ばす
        int displayOrder = 1;
        for (IngredientForm row : form.getIngredients()) {
            if (row.getName() == null || row.getName().isBlank()) {
                continue;
            }
            String name = row.getName();
            String group = row.getGroupLabel();
            // まとまりを選んでいなくても、材料名が「水 A」なら、水 と A に分ける
            Matcher matcher = GROUP_MARK.matcher(name);
            if (matcher.matches()) {
                name = matcher.group(1);
                if (group == null) {
                    // 全角の「A」も、半角の「A」にそろえる
                    group = Normalizer.normalize(matcher.group(2), Normalizer.Form.NFKC);
                }
            }
            Ingredient ingredient = new Ingredient();
            ingredient.setName(name);
            ingredient.setGroupLabel(group);
            ingredient.setQuantity(row.getQuantity());
            ingredient.setDisplayOrder(displayOrder);
            recipe.addIngredient(ingredient);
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
    }

    // 並び替え用のよみがなを作る。空なら料理名を使い、カタカナはひらがなにする
    private String toSortKana(String kana, String name) {
        String text = (kana == null || kana.isBlank()) ? name : kana.strip();
        StringBuilder result = new StringBuilder();
        for (char c : text.toCharArray()) {
            // 「ァ」から「ヶ」のカタカナは、番号を0x60引くと、同じ音のひらがなになる
            if (c >= 'ァ' && c <= 'ヶ') {
                c = (char) (c - 0x60);
            }
            result.append(c);
        }
        return result.toString();
    }
}