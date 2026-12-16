package org.example.kitchennote.repository;

import org.example.kitchennote.entity.Recipe;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    // カテゴリとお気に入りの条件に合うレシピを探す。条件が空(null)のときは、その条件を使わない
    // 料理名と材料名の条件は、書き方のゆれをそろえて比べたいので、RecipeServiceのほうで調べる
    @Query("""
            select r from Recipe r
            where (:categoryId is null or r.category.id = :categoryId)
              and (:favoriteOnly = false or r.favorite = true)
            """)
    List<Recipe> search(@Param("categoryId") Long categoryId,
                        @Param("favoriteOnly") boolean favoriteOnly,
                        Sort sort);

    // 新しく登録した順に、5件だけ取り出す(Top5 = 上から5件)
    List<Recipe> findTop5ByOrderByCreatedAtDesc();

    // お気に入りを、新しく登録した順に5件だけ取り出す
    List<Recipe> findTop5ByFavoriteTrueOrderByCreatedAtDesc();

    // 料理名がぴったり同じレシピを、1件だけ探す(デモの準備で使う)
    // Optional:見つからないこともある、という入れ物
    Optional<Recipe> findFirstByName(String name);
}