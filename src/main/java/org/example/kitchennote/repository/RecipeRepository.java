package org.example.kitchennote.repository;

import org.example.kitchennote.entity.Recipe;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    // 条件に合うレシピを探す。条件が空(null)のときは、その条件を使わない
    // like '%鶏%' は「どこかに鶏が入っている」という意味
    @Query("""
            select r from Recipe r
            where (:keyword is null
                   or lower(r.name) like lower(concat('%', :keyword, '%')))
              and (:ingredient is null
                   or exists (select i from Ingredient i
                              where i.recipe = r
                                and lower(i.name) like lower(concat('%', :ingredient, '%'))))
              and (:categoryId is null or r.category.id = :categoryId)
              and (:favoriteOnly = false or r.favorite = true)
            """)
    List<Recipe> search(@Param("keyword") String keyword,
                        @Param("ingredient") String ingredient,
                        @Param("categoryId") Long categoryId,
                        @Param("favoriteOnly") boolean favoriteOnly,
                        Sort sort);

    // 新しく登録した順に、5件だけ取り出す(Top5 = 上から5件)
    List<Recipe> findTop5ByOrderByCreatedAtDesc();

    // お気に入りを、新しく登録した順に5件だけ取り出す
    List<Recipe> findTop5ByFavoriteTrueOrderByCreatedAtDesc();
}