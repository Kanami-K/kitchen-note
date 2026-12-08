package org.example.kitchennote.service;

// 材料1行分の表示内容(材料名、お手本の分量、作る量)
// record:データをまとめて持つだけの、短く書けるクラス
public record IngredientAmount(String name, String baseQuantity, String quantity) {
}