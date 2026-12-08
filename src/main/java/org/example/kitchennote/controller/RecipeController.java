package org.example.kitchennote.controller;

import jakarta.validation.Valid;
import org.example.kitchennote.entity.Recipe;
import org.example.kitchennote.form.RecipeForm;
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

// @Controller:「これは受付のクラスです」とSpringに知らせる目印
@Controller
public class RecipeController {

    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    // 一覧画面を表示する
    @GetMapping("/recipes")
    public String list(Model model) {
        model.addAttribute("recipes", recipeService.findAll());
        return "recipes/list";
    }

    // 登録画面を表示する
    @GetMapping("/recipes/new")
    public String newForm(Model model) {
        // 空の入れ物と、カテゴリの選択肢をHTMLに渡す
        model.addAttribute("recipeForm", new RecipeForm());
        model.addAttribute("categories", recipeService.findAllCategories());
        return "recipes/form";
    }

    // 詳細画面を表示する。{id}には、レシピの番号が入る
    // @RequestParam:URLの「?servings=3」の数字を受け取る。なくてもよい
    @GetMapping("/recipes/{id}")
    public String detail(@PathVariable("id") Long id,
                         @RequestParam(name = "servings", required = false) Integer servings,
                         Model model) {
        Recipe recipe = recipeService.findById(id);
        // 人数が選ばれていないときは、お手本の人数にする
        if (servings == null || servings < 1) {
            servings = recipe.getServings();
        }
        model.addAttribute("recipe", recipe);
        model.addAttribute("servings", servings);
        model.addAttribute("ingredients", recipeService.calculateIngredients(recipe, servings));
        return "recipes/detail";
    }

    // 登録画面で「保存」が押されたら動く
    // @Valid:RecipeFormに書いたルールでチェックする
    // BindingResult:チェックの結果が入る。必ずRecipeFormのすぐ後ろに書く
    @PostMapping("/recipes")
    public String create(@Valid @ModelAttribute RecipeForm recipeForm,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        // エラーがあれば、保存せずに登録画面をもう一度表示する
        if (bindingResult.hasErrors()) {
            // カテゴリの選択肢は、もう一度渡す必要がある
            model.addAttribute("categories", recipeService.findAllCategories());
            return "recipes/form";
        }

        Long id = recipeService.create(recipeForm);
        // 移動先の画面で、1回だけ表示するメッセージ
        redirectAttributes.addFlashAttribute("message", "レシピを登録しました");
        // 保存が終わったら、登録したレシピの詳細画面に移動する
        return "redirect:/recipes/" + id;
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
        redirectAttributes.addFlashAttribute("message", "レシピを削除しました");
        return "redirect:/recipes";
    }
}