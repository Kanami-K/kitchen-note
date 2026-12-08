package org.example.kitchennote.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.List;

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
    void 違う単位は合計せずに並べる() {
        assertEquals("大さじ4 + 小さじ4", calculator.total(List.of("大さじ4", "小さじ4")));
    }

    @Test
    void 少々は1回だけ表示する() {
        assertEquals("少々", calculator.total(List.of("少々", "少々")));
    }
}