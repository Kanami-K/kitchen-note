package org.example.kitchennote.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// 材料1行分の入れ物
public class IngredientForm {

    // 材料名(例:鶏もも肉)
    @Size(max = 100, message = "材料名は100文字以内で入力してください")
    private String name;

    // 分量(例:1枚)
    @Size(max = 50, message = "分量は50文字以内で入力してください")
    private String quantity;

    // まとまり。A、B、C、Dのどれか(なしなら null)
    @Pattern(regexp = "[A-D]", message = "まとまりはA〜Dから選んでください")
    private String groupLabel;

    public String getName() { return name; }
    public void setName(String name) {
        this.name = (name == null) ? null : name.strip();
    }
    public String getQuantity() { return quantity; }
    public void setQuantity(String quantity) {
        this.quantity = (quantity == null) ? null : quantity.strip();
    }
    public String getGroupLabel() { return groupLabel; }
    public void setGroupLabel(String groupLabel) {
        // 「-」を選んだとき(空)は、まとまりなし(null)にする
        this.groupLabel = (groupLabel == null || groupLabel.isBlank()) ? null : groupLabel;
    }

    // 分量だけ入っていて、材料名が空の行はエラーにする(そのままだと、保存のときに消えてしまうため)
    @AssertTrue(message = "材料名も入れてください")
    public boolean isNameFilled() {
        boolean noName = (name == null || name.isBlank());
        boolean hasQuantity = (quantity != null && !quantity.isBlank());
        return !(noName && hasQuantity);
    }
}
