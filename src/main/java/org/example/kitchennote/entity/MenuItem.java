package org.example.kitchennote.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

// 献立に入れた料理1品分
@Entity
@Table(name = "menu_items")
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 献立の日付。LocalDateは「年月日」だけを持つ
    @Column(name = "menu_date", nullable = false)
    private LocalDate menuDate;

    // どのレシピか。@ManyToOneは、レシピの表とつなぐ目印
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipe_id")
    private Recipe recipe;

    // 何人分作るか
    @Column(nullable = false)
    private int servings;

    public Long getId() { return id; }
    public LocalDate getMenuDate() { return menuDate; }
    public void setMenuDate(LocalDate menuDate) { this.menuDate = menuDate; }
    public Recipe getRecipe() { return recipe; }
    public void setRecipe(Recipe recipe) { this.recipe = recipe; }
    public int getServings() { return servings; }
    public void setServings(int servings) { this.servings = servings; }
}