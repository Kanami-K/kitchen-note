package org.example.kitchennote.service;

import org.example.kitchennote.entity.Recipe;
import org.example.kitchennote.repository.RecipeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

// @Service:「これは処理担当のクラスです」とSpringに知らせる目印
@Service
public class RecipeService {

    // DBから出し入れする係。finalは「後から別のものに入れ替えない」という意味
    private final RecipeRepository recipeRepository;

    // コンストラクタ。起動時にSpringがRecipeRepositoryを用意して渡してくれる
    public RecipeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    // レシピを全件、新しく登録した順に取り出す
    public List<Recipe> findAll() {
        // DESCは「大きい順」。日時の場合は「新しい順」になる
        return recipeRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }
}