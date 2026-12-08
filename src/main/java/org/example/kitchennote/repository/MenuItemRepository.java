package org.example.kitchennote.repository;

import org.example.kitchennote.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    // その日の献立を、追加した順に取り出す
    List<MenuItem> findByMenuDateOrderById(LocalDate menuDate);

    // その日の献立に、同じレシピがもう入っているか探す
    Optional<MenuItem> findByMenuDateAndRecipeId(LocalDate menuDate, Long recipeId);
}