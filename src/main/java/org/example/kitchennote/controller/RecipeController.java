package org.example.kitchennote.controller;

import jakarta.validation.Valid;
import org.example.kitchennote.entity.Recipe;
import org.example.kitchennote.form.RecipeForm;
import org.example.kitchennote.form.SearchForm;
import org.example.kitchennote.service.FoodService;
import org.example.kitchennote.service.RecipeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

// @Controller:「これは受付のクラスです」とSpringに知らせる目印
@Controller
public class RecipeController {

    private final RecipeService recipeService;
    private final FoodService foodService;

    public RecipeController(RecipeService recipeService, FoodService foodService) {
        this.recipeService = recipeService;
        this.foodService = foodService;
    }

    // 一覧画面を表示する。URLの ?keyword=鶏 などが、SearchFormに入る
    @GetMapping("/recipes")
    public String list(@ModelAttribute SearchForm searchForm, Model model) {
        model.addAttribute("recipes", recipeService.search(searchForm));
        model.addAttribute("categories", recipeService.findAllCategories());
        return "recipes/list";
    }

    // 登録画面を表示する
    @GetMapping("/recipes/new")
    public String newForm(Model model) {
        model.addAttribute("recipeForm", new RecipeForm());
        prepareForm(model, "レシピを登録", "/recipes", "/recipes");
        return "recipes/form";
    }

    // 登録画面で「保存」が押されたら動く
    @PostMapping("/recipes")
    public String create(@Valid @ModelAttribute RecipeForm recipeForm,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        // エラーがあれば、保存せずに登録画面をもう一度表示する
        if (bindingResult.hasErrors()) {
            prepareForm(model, "レシピを登録", "/recipes", "/recipes");
            return "recipes/form";
        }
        Long id = recipeService.create(recipeForm);
        redirectAttributes.addFlashAttribute("message", "レシピを登録しました！");
        return "redirect:/recipes/" + id;
    }

    // 詳細画面を表示する。{id}には、レシピの番号が入る
    @GetMapping("/recipes/{id}")
    public String detail(@PathVariable("id") Long id,
                         @RequestParam(name = "servings", required = false) Integer servings,
                         Model model) {
        Recipe recipe = recipeService.findById(id);
        // 人数が選ばれていないときは、お手本の人数にする。99より大きいときは99にする
        if (servings == null || servings < 1) {
            servings = recipe.getServings();
        }
        servings = Math.min(servings, 99);
        model.addAttribute("recipe", recipe);
        model.addAttribute("servings", servings);
        model.addAttribute("ingredients", recipeService.calculateIngredients(recipe, servings));
        return "recipes/detail";
    }

    // 編集画面を表示する。登録画面に、今の内容を入れて使い回す
    @GetMapping("/recipes/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        Recipe recipe = recipeService.findById(id);
        model.addAttribute("recipeForm", recipeService.toForm(recipe));
        prepareForm(model, "レシピを編集", "/recipes/" + id, "/recipes/" + id);
        return "recipes/form";
    }

    // 編集画面で「保存」が押されたら動く
    @PostMapping("/recipes/{id}")
    public String update(@PathVariable("id") Long id,
                         @Valid @ModelAttribute RecipeForm recipeForm,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            prepareForm(model, "レシピを編集", "/recipes/" + id, "/recipes/" + id);
            return "recipes/form";
        }
        recipeService.update(id, recipeForm);
        redirectAttributes.addFlashAttribute("message", "レシピを更新しました！");
        return "redirect:/recipes/" + id;
    }

    // ☆/★が押されたら、お気に入りを切り替える
    // back:押した画面(list か detail)。一覧のときは、検索条件をつけたまま戻る
    @PostMapping("/recipes/{id}/favorite")
    public String toggleFavorite(@PathVariable("id") Long id,
                                 @RequestParam(name = "back", defaultValue = "list") String back,
                                 @ModelAttribute SearchForm searchForm) {
        recipeService.toggleFavorite(id);
        if (back.equals("detail")) {
            return "redirect:/recipes/" + id;
        }
        // 「#recipe-8」をつけると、押したレシピの位置まで画面が戻る
        return "redirect:" + listUrl(searchForm) + "#recipe-" + id;
    }

    // 削除の確認画面を表示する(まだ消さない)
    @GetMapping("/recipes/{id}/delete")
    public String confirmDelete(@PathVariable("id") Long id, Model model) {
        model.addAttribute("recipe", recipeService.findById(id));
        return "recipes/delete";
    }

    // 確認画面で「削除する」が押されたら、本当に消す
    @PostMapping("/recipes/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        recipeService.delete(id);
        redirectAttributes.addFlashAttribute("message", "レシピを削除しました！");
        return "redirect:/recipes";
    }

    // 登録画面に必要なものを渡す(登録と編集で共通)
    // pageTitle:画面の名前、formAction:保存先、cancelUrl:キャンセルの戻り先
    private void prepareForm(Model model, String pageTitle, String formAction, String cancelUrl) {
        model.addAttribute("categories", recipeService.findAllCategories());
        model.addAttribute("pageTitle", pageTitle);
        model.addAttribute("formAction", formAction);
        model.addAttribute("cancelUrl", cancelUrl);
        // 材料名の入力候補(食材リストの名前)
        model.addAttribute("foodNames", foodService.findAllNames());
    }

    // 検索条件をつけた一覧のURLを作る(例:/recipes?ingredient=鶏&favorite=true)
    private String listUrl(SearchForm form) {
        UriComponentsBuilder url = UriComponentsBuilder.fromPath("/recipes");
        if (form.getKeyword() != null) {
            url.queryParam("keyword", form.getKeyword());
        }
        if (form.getIngredient() != null) {
            url.queryParam("ingredient", form.getIngredient());
        }
        if (form.getCategoryId() != null) {
            url.queryParam("categoryId", form.getCategoryId());
        }
        if (form.isFavorite()) {
            url.queryParam("favorite", true);
        }
        if (form.getSort().equals("name")) {
            url.queryParam("sort", "name");
        }
        // encode():日本語などを、URLで使える形にする
        return url.encode().build().toUriString();
    }
}