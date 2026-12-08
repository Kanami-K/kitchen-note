package org.example.kitchennote.form;

// 登録画面で入力された内容を、一時的に入れておくクラス
public class RecipeForm {

    // 料理名
    private String name;

    // 選んだカテゴリのID(主菜などの番号)
    private Long categoryId;

    // お手本が何人分か
    private Integer servings;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public Integer getServings() { return servings; }
    public void setServings(Integer servings) { this.servings = servings; }
}