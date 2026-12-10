package org.example.kitchennote.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// 食材リストの1品分
@Entity
@Table(name = "foods")
public class Food {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 代表の名前
    @Column(nullable = false, length = 50)
    private String name;

    // 種類(野菜、肉・魚・卵、調味料、その他)
    @Column(nullable = false, length = 20)
    private String kind;

    // 別の書き方。「、」で区切って入れる
    @Column(length = 500)
    private String aliases;

    // 別名を1つずつに分けて返す(「玉ねぎ、玉葱」→ [玉ねぎ, 玉葱])
    public List<String> getAliasList() {
        List<String> result = new ArrayList<>();
        if (aliases == null) {
            return result;
        }
        // 「、」と「,」のどちらで区切っても分けられるようにする
        for (String alias : aliases.split("[、,]")) {
            if (!alias.isBlank()) {
                result.add(alias.strip());
            }
        }
        return result;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }
    public String getAliases() { return aliases; }
    public void setAliases(String aliases) { this.aliases = aliases; }
}