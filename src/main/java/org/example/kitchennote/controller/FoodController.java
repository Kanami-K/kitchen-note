package org.example.kitchennote.controller;

import org.example.kitchennote.service.FoodService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// 食材リストの受付
@Controller
public class FoodController {

    private final FoodService foodService;

    public FoodController(FoodService foodService) {
        this.foodService = foodService;
    }

    // 食材リストを表示する
    @GetMapping("/foods")
    public String list(Model model) {
        model.addAttribute("foodsByKind", foodService.findAllByKind());
        model.addAttribute("kinds", FoodService.KINDS);
        return "foods";
    }

    // 「追加する」が押されたら動く
    // required = false:空で送られてきてもエラーにしない
    @PostMapping("/foods")
    public String add(@RequestParam("name") String name,
                      @RequestParam("kind") String kind,
                      @RequestParam(name = "aliases", required = false) String aliases,
                      RedirectAttributes redirectAttributes) {
        String problem = foodService.add(name, kind, aliases);
        if (problem != null) {
            // うまくいかなかったら、理由と入力した内容を持って戻る
            redirectAttributes.addFlashAttribute("problem", problem);
            redirectAttributes.addFlashAttribute("name", name);
            redirectAttributes.addFlashAttribute("kind", kind);
            redirectAttributes.addFlashAttribute("aliases", aliases);
            return "redirect:/foods";
        }
        redirectAttributes.addFlashAttribute("message", "「" + name.strip() + "」を追加しました！");
        return "redirect:/foods";
    }

    // 別名の「保存」が押されたら動く
    @PostMapping("/foods/{id}")
    public String updateAliases(@PathVariable("id") Long id,
                                @RequestParam(name = "aliases", required = false) String aliases,
                                RedirectAttributes redirectAttributes) {
        foodService.updateAliases(id, aliases);
        redirectAttributes.addFlashAttribute("message", "別名を保存しました！");
        // #food-〇:保存した食材のところまで画面を戻す(☆ボタンと同じしくみ)
        return "redirect:/foods#food-" + id;
    }

    // 「削除」が押されたら動く
    @PostMapping("/foods/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        foodService.delete(id);
        redirectAttributes.addFlashAttribute("message", "食材を削除しました！");
        return "redirect:/foods";
    }
}