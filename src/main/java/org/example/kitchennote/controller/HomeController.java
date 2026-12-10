package org.example.kitchennote.controller;

import org.example.kitchennote.service.HomeService;
import org.example.kitchennote.service.MenuService;
import org.example.kitchennote.service.RecipeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

// ホーム画面の受付
@Controller
public class HomeController {

    private final HomeService homeService;
    private final RecipeService recipeService;
    private final MenuService menuService;

    public HomeController(HomeService homeService, RecipeService recipeService, MenuService menuService) {
        this.homeService = homeService;
        this.recipeService = recipeService;
        this.menuService = menuService;
    }

    // 「/」(一番上のページ)が開かれたら、ホーム画面を表示する
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("categories", recipeService.findAllCategories());
        model.addAttribute("menuItems", menuService.findToday());
        model.addAttribute("recent", homeService.findRecent());
        model.addAttribute("favorites", homeService.findFavorites());
        return "home";
    }
}