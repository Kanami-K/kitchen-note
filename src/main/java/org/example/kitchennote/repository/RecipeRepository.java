package org.example.kitchennote.repository;

import org.example.kitchennote.entity.Recipe;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    // お気に入りのレシピだけを取り出す。名前からSpringがSQLを作ってくれる
    List<Recipe> findByFavoriteTrue(Sort sort);
}