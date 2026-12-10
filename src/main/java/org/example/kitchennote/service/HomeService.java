package org.example.kitchennote.service;

import org.example.kitchennote.entity.Recipe;
import org.example.kitchennote.repository.RecipeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

// ホーム画面に出すものを集める処理担当
@Service
public class HomeService {

    private final RecipeRepository recipeRepository;

    public HomeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    // 最近登録したレシピ(5件)
    public List<Recipe> findRecent() {
        return recipeRepository.findTop5ByOrderByCreatedAtDesc();
    }

    // お気に入りのレシピ(5件)
    public List<Recipe> findFavorites() {
        return recipeRepository.findTop5ByFavoriteTrueOrderByCreatedAtDesc();
    }
}