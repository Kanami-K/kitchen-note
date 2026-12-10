package org.example.kitchennote.controller;

import org.example.kitchennote.entity.MenuItem;
import org.example.kitchennote.service.MenuService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

// 今日の献立の受付
@Controller
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    // 今日の献立を表示する
    @GetMapping("/menu")
    public String show(Model model) {
        List<MenuItem> items = menuService.findToday();
        model.addAttribute("items", items);
        // 必要な材料をまとめて、HTMLに渡す
        model.addAttribute("needed", menuService.calculateNeeded(items));
        return "menu";
    }

    // 「今日の献立に追加」が押されたら動く
    @PostMapping("/menu")
    public String add(@RequestParam("recipeId") Long recipeId,
                      @RequestParam("servings") int servings,
                      RedirectAttributes redirectAttributes) {
        menuService.add(recipeId, servings);
        redirectAttributes.addFlashAttribute("message", "今日の献立に追加しました！");
        return "redirect:/menu";
    }

    // 「外す」が押されたら動く
    @PostMapping("/menu/{id}/delete")
    public String remove(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        menuService.remove(id);
        redirectAttributes.addFlashAttribute("message", "献立から外しました！");
        return "redirect:/menu";
    }
}