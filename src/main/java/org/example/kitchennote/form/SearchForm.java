package org.example.kitchennote.form;

// 一覧画面の検索条件を入れておくクラス
public class SearchForm {

    // 料理名(一部でOK)
    private String keyword;

    // 材料名(一部でOK)
    private String ingredient;

    // カテゴリのID(空なら、すべて)
    private Long categoryId;

    // trueなら、お気に入りだけ
    private boolean favorite;

    // 並び順。new:新しい順、name:料理名順
    private String sort = "new";

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = blankToNull(keyword); }
    public String getIngredient() { return ingredient; }
    public void setIngredient(String ingredient) { this.ingredient = blankToNull(ingredient); }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }
    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = "name".equals(sort) ? "name" : "new"; }

    // 空の入力は「条件なし(null)」にする。入力があれば前後のスペースを取りのぞく
    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.strip();
    }
}