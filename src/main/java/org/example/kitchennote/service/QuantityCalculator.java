package org.example.kitchennote.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// 分量を人数に合わせて計算するクラス
// @Component:Springに「部品として用意してね」と知らせる目印
@Component
public class QuantityCalculator {

    // 文字の中から数字を探すための形(「1と1/2」「4・1/2」「1/2」「2」「1.5」を見つける)
    private static final Pattern NUMBER =
            Pattern.compile("(?:(\\d+)[と ・])?(\\d+)/(\\d+)|\\d+(?:\\.\\d+)?");

    // 例:calculate("大さじ2", 2, 3) → 「大さじ3」
    public String calculate(String quantity, int baseServings, int targetServings) {
        // 分量がないときや、人数が同じときは、そのまま返す
        if (quantity == null || baseServings == targetServings) {
            return quantity;
        }

        // 全角の数字などを半角にそろえる(「２」→「2」、「½」→「1/2」)
        String text = toHalfWidth(quantity);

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

    // 数字があった場所につける目印(画面からは入力できない文字)
    private static final String MARK = "\u0000";

    // 量(かさ)と重さを、まとめて出す場所の目印
    private static final String VOLUME = "\u0001かさ";
    private static final String WEIGHT = "\u0001重さ";

    // 「大さじ2」のように、単位が前にある形
    private static final Pattern UNIT_FIRST = Pattern.compile("(大さじ|小さじ)\\s*(.+)");
    // 「200ml」「1カップ」のように、単位が後ろにある形
    private static final Pattern UNIT_LAST =
            Pattern.compile("(.+?)\\s*(カップ|ml|mL|cc|l|L|リットル|g|kg|グラム)");

    // 単位を、mlまたはgにしたときの数(1カップ=200ml、大さじ1=15ml、小さじ1=5ml)
    private static final Map<String, Double> TO_BASE = Map.ofEntries(
            Map.entry("大さじ", 15.0), Map.entry("小さじ", 5.0), Map.entry("カップ", 200.0),
            Map.entry("ml", 1.0), Map.entry("mL", 1.0), Map.entry("cc", 1.0),
            Map.entry("l", 1000.0), Map.entry("L", 1000.0), Map.entry("リットル", 1000.0),
            Map.entry("g", 1.0), Map.entry("グラム", 1.0), Map.entry("kg", 1000.0));

    // 単位をそろえて足せる分量なら、[単位, mlまたはgの数] を返す。足せないなら null
    private Object[] toBase(String quantity) {
        String text = toHalfWidth(quantity).strip();
        String unit;
        String number;
        Matcher first = UNIT_FIRST.matcher(text);
        Matcher last = UNIT_LAST.matcher(text);
        if (first.matches()) {
            unit = first.group(1);
            number = first.group(2);
        } else if (last.matches()) {
            number = last.group(1);
            unit = last.group(2);
        } else {
            return null;
        }
        // 数の部分が、数字1つ(「2」「1と1/2」など)でなければ足さない
        Matcher matcher = NUMBER.matcher(number.strip());
        if (!matcher.matches()) {
            return null;
        }
        return new Object[]{unit, toNumber(matcher) * TO_BASE.get(unit)};
    }

    // 単位のちがう量(かさ)の合計を、読みやすくする
    private String formatVolume(double ml, boolean spoonOnly) {
        if (!spoonOnly) {
            return format(ml, true) + "ml";
        }
        // 大さじと小さじだけなら、大さじで表す(半分までは「大さじ1と1/2」、ほかは小さじを足す)
        double tablespoons = ml / 15;
        if (Math.abs(tablespoons * 2 - Math.round(tablespoons * 2)) < 0.000001) {
            return "大さじ" + format(tablespoons, false);
        }
        long whole = (long) Math.floor(tablespoons + 0.000001);
        String teaspoons = "小さじ" + format((ml - whole * 15) / 5, false);
        return (whole > 0) ? "大さじ" + whole + " + " + teaspoons : teaspoons;
    }

    // 同じ単位の分量を合計する。例:「大さじ2」と「大さじ1」→「大さじ3」
    public String total(List<String> quantities) {
        // 「大さじ」などの単位ごとに、数字の合計を入れておく
        Map<String, List<Double>> totals = new LinkedHashMap<>();

        // 1. 単位のちがう量(かさ)や重さが混ざっているか調べる(例:4と1/2カップ と 800ml)
        Set<String> volumeUnits = new HashSet<>();
        Set<String> weightUnits = new HashSet<>();
        for (String quantity : quantities) {
            Object[] base = (quantity == null) ? null : toBase(quantity);
            if (base != null) {
                String unit = (String) base[0];
                (isWeight(unit) ? weightUnits : volumeUnits).add(unit);
            }
        }
        // 単位が2種類以上あるときだけ、mlやgにそろえて足す
        boolean mixVolume = volumeUnits.size() >= 2;
        boolean mixWeight = weightUnits.size() >= 2;
        // 大さじと小さじだけのときは、mlではなく大さじで表す
        boolean spoonOnly = volumeUnits.stream().allMatch(u -> u.equals("大さじ") || u.equals("小さじ"));
        double volumeTotal = 0;
        double weightTotal = 0;

        for (String quantity : quantities) {
            if (quantity == null || quantity.isBlank()) {
                continue;
            }
            // 2. そろえて足すものは、mlやgの合計に入れる
            Object[] base = toBase(quantity);
            if (base != null) {
                boolean weight = isWeight((String) base[0]);
                if (weight ? mixWeight : mixVolume) {
                    if (weight) {
                        weightTotal += (double) base[1];
                        totals.putIfAbsent(WEIGHT, List.of());
                    } else {
                        volumeTotal += (double) base[1];
                        totals.putIfAbsent(VOLUME, List.of());
                    }
                    continue;
                }
            }

            // 3. そろえないものは、今までどおり単位ごとに足す
            // 「大さじ2」を、数字の「2」と単位の「大さじ」に分ける
            Matcher matcher = NUMBER.matcher(toHalfWidth(quantity));
            List<Double> numbers = new ArrayList<>();
            StringBuilder unit = new StringBuilder();
            while (matcher.find()) {
                numbers.add(toNumber(matcher));
                matcher.appendReplacement(unit, MARK);
            }
            matcher.appendTail(unit);
            String key = unit.toString().replaceAll("\\s+", "");

            // 同じ単位がもうあれば、数字を足す
            List<Double> before = totals.get(key);
            if (before != null) {
                for (int i = 0; i < numbers.size(); i++) {
                    numbers.set(i, before.get(i) + numbers.get(i));
                }
            }
            totals.put(key, numbers);
        }

        // 単位ごとに文字に戻して、「 + 」でつなぐ
        List<String> texts = new ArrayList<>();
        for (Map.Entry<String, List<Double>> entry : totals.entrySet()) {
            // mlやgにそろえたものは、ここで文字にする
            if (entry.getKey().equals(VOLUME)) {
                texts.add(formatVolume(volumeTotal, spoonOnly));
                continue;
            }
            if (entry.getKey().equals(WEIGHT)) {
                texts.add(format(weightTotal, true) + "g");
                continue;
            }
            String text = entry.getKey();
            for (double number : entry.getValue()) {
                int position = text.indexOf(MARK);
                String after = text.substring(position + 1);
                boolean useDecimal = after.matches("(?s)[a-zA-Z].*");
                text = text.substring(0, position) + format(number, useDecimal) + after;
            }
            texts.add(text);
        }
        return String.join(" + ", texts);
    }

    // 重さの単位か(g、kg)
    private boolean isWeight(String unit) {
        return unit.equals("g") || unit.equals("kg") || unit.equals("グラム");
    }

    // 全角の数字などを半角にそろえる
    private String toHalfWidth(String quantity) {
        return Normalizer.normalize(
                quantity.replaceAll("([½¼¾⅓⅔])", " $1"), Normalizer.Form.NFKC).replace('⁄', '/');
    }
}