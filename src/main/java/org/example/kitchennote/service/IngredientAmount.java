package org.example.kitchennote.service;

// 材料1行分の表示内容(材料名、まとまり、お手本の分量、作る量)
// record:データをまとめて持つだけの、短く書けるクラス
public record IngredientAmount(String name, String group, String baseQuantity, String quantity) {
}