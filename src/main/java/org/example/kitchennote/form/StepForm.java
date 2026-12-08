package org.example.kitchennote.form;

import jakarta.validation.constraints.Size;

// 作り方1行分の入れ物
public class StepForm {

    @Size(max = 2000, message = "作り方は1つ2000文字以内で入力してください")
    private String description;

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = (description == null) ? null : description.strip();
    }
}