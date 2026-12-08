package org.example.kitchennote.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// 分量を人数に合わせて計算するクラス
// @Component:Springに「部品として用意してね」と知らせる目印
@Component
public class QuantityCalculator {

    // 文字の中から数字を探すための形(「1と1/2」「1/2」「2」「1.5」を見つける)
    private static final Pattern NUMBER =
            Pattern.compile("(?:(\\d+)[と ])?(\\d+)/(\\d+)|\\d+(?:\\.\\d+)?");

    // 例:calculate("大さじ2", 2, 3) → 「大さじ3」
    public String calculate(String quantity, int baseServings, int targetServings) {
        // 分量がないときや、人数が同じときは、そのまま返す
        if (quantity == null || baseServings == targetServings) {
            return quantity;
        }

        // 全角の数字などを半角にそろえる(「２」→「2」、「½」→「1/2」)
        String text = Normalizer.normalize(
                quantity.replaceAll("([½¼¾⅓⅔])", " $1"), Normalizer.Form.NFKC).replace('⁄', '/');

        // 数字を見つけるたびに計算して、置きかえる
        Matcher matcher = NUMBER.matcher(text);
        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            // お手本の分量 × 作る人数 ÷ お手本の人数
            double amount = toNumber(matcher) * targetServings / baseServings;
            // すぐ後ろがgやmlなどの英字なら、分数ではなく小数で表す
            boolean useDecimal = text.substring(matcher.end()).matches("(?s)\\s*[a-zA-Z].*");
            matcher.appendReplacement(result, format(amount, useDecimal));
        }
        matcher.appendTail(result);
        return result.toString().strip();
    }

    // 見つけた文字を、計算できる数にする(「1と1/2」→ 1.5)
    private double toNumber(Matcher matcher) {
        // 分数でないとき
        if (matcher.group(3) == null) {
            return Double.parseDouble(matcher.group());
        }
        double whole = (matcher.group(1) == null) ? 0 : Double.parseDouble(matcher.group(1));
        double top = Double.parseDouble(matcher.group(2));
        // 0で割らないように、分母は1以上にする
        double bottom = Math.max(1, Double.parseDouble(matcher.group(3)));
        return whole + top / bottom;
    }

    // 計算した数を、読みやすい文字にする(1.5 →「1と1/2」)
    private String format(double amount, boolean useDecimal) {
        long whole = (long) Math.floor(amount + 0.000001);
        double rest = amount - whole;

        // ぴったりの数なら、そのまま返す
        if (rest < 0.000001) {
            return String.valueOf(whole);
        }

        // 2分の、3分の、4分の、で表せるなら分数にする
        if (!useDecimal) {
            for (int bottom = 2; bottom <= 4; bottom++) {
                long top = Math.round(rest * bottom);
                if (Math.abs(rest * bottom - top) < 0.000001) {
                    return (whole > 0 ? whole + "と" : "") + top + "/" + bottom;
                }
            }
        }

        // それ以外は、四捨五入した小数にする
        int digits = (amount < 1) ? 2 : 1;
        return BigDecimal.valueOf(amount).setScale(digits, RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString();
    }
}