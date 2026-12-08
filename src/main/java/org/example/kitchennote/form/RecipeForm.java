package org.example.kitchennote.form;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// 登録画面で入力された内容を、一時的に入れておくクラス
public class RecipeForm {

    // @NotBlank:空やスペースだけはダメ  @Size:文字数の制限
    @NotBlank(message = "料理名を入力してください")
    @Size(max = 255, message = "料理名は255文字以内で入力してください")
    private String name;

    // @NotNull:選ばれていないとダメ
    @NotNull(message = "カテゴリを選んでください")
    private Long categoryId;

    // @Min:1より小さい数はダメ
    @NotNull(message = "何人分かを入力してください")
    @Min(value = 1, message = "1以上の数を入力してください")
    private Integer servings;

    public String getName() { return name; }
    public void setName(String name) {
        // strip():前後のスペースを取りのぞく(全角スペースも消える)
        this.name = (name == null) ? null : name.strip();
    }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public Integer getServings() { return servings; }
    public void setServings(Integer servings) { this.servings = servings; }
}