package org.example.kitchennote.controller;

import org.example.kitchennote.service.RecipeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// @Controller:「これは受付のクラスです」とSpringに知らせる目印
@Controller
public class RecipeController {

    private final RecipeService recipeService;

    // RecipeServiceのときと同じDI。Springが部品を渡してくれる
    public RecipeController(RecipeService recipeService) {
        this.recipeService = recipeService;
    }

    // ブラウザで /recipes が開かれたら、このメソッドが動く
    @GetMapping("/recipes")
    public String list(Model model) {
        // Modelは、HTMLにデータを渡すための箱。「recipes」という名前で入れる
        model.addAttribute("recipes", recipeService.findAll());
        // templates/recipes/list.html を表示する(.htmlは書かない)
        return "recipes/list";
    }
}