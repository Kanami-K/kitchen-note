package org.example.kitchennote.form;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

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

    // List:同じ種類のものを順番に並べる入れ物
    // @Valid:中の1行ずつもチェックする
    @Valid
    private List<IngredientForm> ingredients = new ArrayList<>();

    @Valid
    private List<StepForm> steps = new ArrayList<>();

    // RecipeFormが作られたとき、空の行を用意する
    public RecipeForm() {
        // 材料は15行
        for (int i = 0; i < 15; i++) {
            ingredients.add(new IngredientForm());
        }
        // 作り方は10行
        for (int i = 0; i < 10; i++) {
            steps.add(new StepForm());
        }
    }

    public String getName() { return name; }
    public void setName(String name) {
        // strip():前後のスペースを取りのぞく(全角スペースも消える)
        this.name = (name == null) ? null : name.strip();
    }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public Integer getServings() { return servings; }
    public void setServings(Integer servings) { this.servings = servings; }
    public List<IngredientForm> getIngredients() { return ingredients; }
    public void setIngredients(List<IngredientForm> ingredients) { this.ingredients = ingredients; }
    public List<StepForm> getSteps() { return steps; }
    public void setSteps(List<StepForm> steps) { this.steps = steps; }


    // @AssertTrue:結果がtrue(はい)でなければエラーにする
    @AssertTrue(message = "材料を1つ以上入力してください")
    public boolean isIngredientEntered() {
        for (IngredientForm row : ingredients) {
            if (row.getName() != null && !row.getName().isBlank()) {
                return true; // 1つでも入力があればOK
            }
        }
        return false;
    }

    @AssertTrue(message = "作り方を1つ以上入力してください")
    public boolean isStepEntered() {
        for (StepForm row : steps) {
            if (row.getDescription() != null && !row.getDescription().isBlank()) {
                return true;
            }
        }
        return false;
    }
}