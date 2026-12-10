package org.example.kitchennote.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QuantityCalculatorTest {

    private final QuantityCalculator calculator = new QuantityCalculator();

    // assertEquals(正しい答え, 実際の計算結果):同じなら合格
    @Test
    void 人数に合わせて計算する() {
        assertEquals("大さじ3", calculator.calculate("大さじ2", 2, 3));
        assertEquals("2枚(600g)", calculator.calculate("1枚(300g)", 2, 4));
        assertEquals("4〜6個", calculator.calculate("2〜3個", 2, 4));
    }

    @Test
    void 分数や小数も計算する() {
        assertEquals("大さじ1と1/2", calculator.calculate("大さじ1", 2, 3));
        assertEquals("1個", calculator.calculate("1/2個", 2, 4));
        assertEquals("37.5g", calculator.calculate("25g", 2, 3));
        // 「4・1/2」は「4と1/2」として計算する
        assertEquals("9カップ", calculator.calculate("4・1/2カップ", 2, 4));
    }

    @Test
    void 数字がない分量はそのまま返す() {
        assertEquals("少々", calculator.calculate("少々", 2, 4));
    }

    @Test
    void クイズの答え合わせ() {
        // しょうゆ大さじ4(2人分)を、3人分にすると?
        assertEquals("大さじ6", calculator.calculate("大さじ4", 2, 3));
    }

    @Test
    void 同じ単位は合計する() {
        assertEquals("大さじ3", calculator.total(List.of("大さじ2", "大さじ1")));
        assertEquals("1と1/2個", calculator.total(List.of("1個", "1/2個")));
    }

    @Test
    void 単位がちがう量や重さはそろえて合計する() {
        assertEquals("1700ml", calculator.total(List.of("4と1/2カップ", "800ml")));
        assertEquals("大さじ5 + 小さじ1", calculator.total(List.of("大さじ4", "小さじ4")));
        assertEquals("700g", calculator.total(List.of("200g", "0.5kg")));
    }

    @Test
    void 数えるものの単位がちがうときは並べる() {
        assertEquals("2枚 + 1/4個", calculator.total(List.of("2枚", "1/4個")));
    }

    @Test
    void 少々は1回だけ表示する() {
        assertEquals("少々", calculator.total(List.of("少々", "少々")));
    }
}