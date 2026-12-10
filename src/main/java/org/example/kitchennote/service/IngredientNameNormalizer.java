package org.example.kitchennote.service;

import java.text.Normalizer;

// 材料名を「比べるための形」にそろえるクラス
// 例:「ジャガイモ」「じゃがいも」→ どちらも「じゃがいも」、「水 A」→「水」
public class IngredientNameNormalizer {

    // 材料名を、比べるための形にする
    public static String key(String name) {
        if (name == null) {
            return "";
        }
        // 1. 全角の英数字や記号、半角カタカナを、ふつうの形にそろえる
        String text = Normalizer.normalize(name, Normalizer.Form.NFKC);
        // 2. かっこの中を取りのぞく(「玉ねぎ(中)」→「玉ねぎ」)
        text = text.replaceAll("\\(.*?\\)|【.*?】", "");
        // 3. 最後についている「 A」「 B」のような印を取りのぞく(「水 A」→「水」)
        text = text.replaceAll("\\s+[A-Za-z]$", "");
        // 4. ★や●などの記号と、空白を取りのぞく
        text = text.replaceAll("[★☆●○◎◆◇※*\\s]", "");
        // 5. カタカナをひらがなにする(「ジャガイモ」→「じゃがいも」)
        StringBuilder result = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c >= 'ァ' && c <= 'ヶ') {
                c = (char) (c - 0x60);
            }
            result.append(c);
        }
        return result.toString();
    }
}