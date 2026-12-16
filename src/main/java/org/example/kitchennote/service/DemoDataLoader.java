package org.example.kitchennote.service;

import org.example.kitchennote.entity.MenuItem;
import org.example.kitchennote.entity.Recipe;
import org.example.kitchennote.form.IngredientForm;
import org.example.kitchennote.form.RecipeForm;
import org.example.kitchennote.repository.FoodRepository;
import org.example.kitchennote.repository.RecipeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Optional;

// 発表のデモ用に、アプリの起動時にデータを準備するクラス
// レシピは、同じ名前のものがなければ登録する(何回起動しても増えない)
// CommandLineRunner:アプリが起動し終わったときに、run() を1回動かしてくれる
// application.properties の kitchennote.demo=true のときだけ動く
@Component
public class DemoDataLoader implements CommandLineRunner {

    // @Value:application.properties の値を読む(書いていなければ false)
    @Value("${kitchennote.demo:false}")
    private boolean demo;

    private final RecipeRepository recipeRepository;
    private final RecipeService recipeService;
    private final MenuService menuService;
    private final FoodRepository foodRepository;

    public DemoDataLoader(RecipeRepository recipeRepository, RecipeService recipeService,
                          MenuService menuService, FoodRepository foodRepository) {
        this.recipeRepository = recipeRepository;
        this.recipeService = recipeService;
        this.menuService = menuService;
        this.foodRepository = foodRepository;
    }

    @Override
    public void run(String... args) {
        // デモの設定がオフなら、何もしない
        if (!demo) {
            return;
        }

        // 1. デモで使う3品を登録する(同じ名前のレシピがもうあれば、登録しない)
        // 材料は {まとまり, 材料名, 分量}。まとまりがないときは ""
        // カテゴリの番号:主菜1、副菜2、汁物3、主食4、お菓子・デザート5、その他6
        prepare("ミネストローネ", "みねすとろーね", 3L, 4,
                new String[][]{
                        {"", "じゃがいも", "1個"},
                        {"", "にんじん", "2/3本"},
                        {"", "たまねぎ", "1/2個"},
                        {"", "キャベツ", "2枚"},
                        {"", "にんにくのみじん切り", "大さじ1"},
                        {"", "ホールトマト缶", "200g"},
                        {"A", "水", "4・1/2カップ"},
                        {"A", "味の素コンソメ固形", "3個"}},
                new String[]{
                        "じゃがいも、にんじん、たまねぎ、キャベツは1cm角に切る。",
                        "鍋ににんにくを入れて弱火にかけ、香りが出たら1を加えて炒める。",
                        "ホールトマト缶とAを加え、中火で10分ほど煮る。"});

        // 「ジャガイモ」「玉ねぎ」は、まとまる様子を見せるために、わざと違う書き方にしている
        prepare("ジャーマンポテト", "じゃーまんぽてと", 2L, 2,
                new String[][]{
                        {"", "ジャガイモ", "2個"},
                        {"", "玉ねぎ", "1/2個"},
                        {"", "ベーコン", "50g"},
                        {"", "おろしにんにく", "小さじ1"},
                        {"", "オリーブオイル", "大さじ1"},
                        {"", "塩こしょう", "少々"}},
                new String[]{
                        "じゃがいもは皮をむいて一口大に切り、電子レンジで5分加熱する。",
                        "玉ねぎは薄切り、ベーコンは1cm幅に切る。",
                        "フライパンにオリーブオイルとおろしにんにくを入れて弱火にかけ、香りが出たら玉ねぎとベーコンを炒める。",
                        "じゃがいもを加えて焼き色がつくまで炒め、塩こしょうで味をととのえる。"});

        Long potofuId = prepare("野菜がたっぷり！簡単ポトフ", "やさいがたっぷりかんたんぽとふ", 3L, 4,
                new String[][]{
                        {"", "じゃがいも", "2個"},
                        {"", "にんじん", "1本"},
                        {"", "たまねぎ", "1個"},
                        {"", "キャベツ", "1/4個"},
                        {"", "パプリカ", "1/2個"},
                        {"", "すりおろし生姜", "小さじ1"},
                        {"", "水", "800ml"},
                        {"", "コンソメ", "大さじ1と1/2"}},
                new String[]{
                        "野菜を大きめに切る。",
                        "鍋に全部の材料を入れ、ふたをして中火で20分ほど煮る。"});

        // 2. 一覧や検索をデモらしくするための料理(主菜・副菜・汁物・主食・お菓子・その他)
        // 引数:料理名, よみがな, カテゴリ, 何人分, お気に入り, メモ, 出典, ページ, 材料, 作り方
        prepare("鶏ももの胡椒焼き", "とりもものこしょうやき", 1L, 2, true,
                "皮をパリッと焼くのがコツ。", null, null,
                new String[][]{
                        {"", "鶏もも肉", "1枚(300g)"},
                        {"", "塩", "小さじ1/2"},
                        {"", "粗びき黒こしょう", "小さじ1"},
                        {"", "サラダ油", "小さじ1"},
                        {"", "しょうゆ", "大さじ1"}},
                new String[]{
                        "鶏肉に塩とこしょうをまぶす。",
                        "フライパンに油を熱し、皮目から中火で5分焼く。",
                        "裏返してふたをし、弱火で5分焼く。",
                        "しょうゆを回しかけて、からめる。"});

        prepare("鶏の照り焼き", "とりのてりやき", 1L, 2, false, null, "わが家の定番レシピ帳", 24,
                new String[][]{
                        {"", "鶏もも肉", "1枚"},
                        {"", "サラダ油", "小さじ1"},
                        {"A", "しょうゆ", "大さじ2"},
                        {"A", "みりん", "大さじ2"},
                        {"A", "酒", "大さじ1"},
                        {"A", "砂糖", "小さじ1"}},
                new String[]{
                        "鶏肉の余分な脂を取り、フォークで数か所に穴をあける。",
                        "Aを混ぜておく。",
                        "フライパンで皮目から焼き、焼き色がついたら裏返して、中まで火を通す。",
                        "Aを加え、とろみが出るまでからめる。"});

        prepare("豚の生姜焼き", "ぶたのしょうがやき", 1L, 2, false, null, null, null,
                new String[][]{
                        {"", "豚ロース薄切り肉", "200g"},
                        {"", "たまねぎ", "1/2個"},
                        {"", "サラダ油", "小さじ1"},
                        {"", "キャベツ", "2枚"},
                        {"A", "しょうゆ", "大さじ2"},
                        {"A", "みりん", "大さじ1"},
                        {"A", "酒", "大さじ1"},
                        {"A", "すりおろし生姜", "小さじ2"}},
                new String[]{
                        "たまねぎは薄切り、キャベツは千切りにする。Aを混ぜておく。",
                        "フライパンに油を熱し、豚肉とたまねぎを炒める。",
                        "Aを加えて、からめながら炒める。キャベツと一緒に盛る。"});

        prepare("肉じゃが", "にくじゃが", 1L, 4, true, "次の日のほうが味がしみておいしい。", null, null,
                new String[][]{
                        {"", "牛こま切れ肉", "200g"},
                        {"", "じゃがいも", "3個"},
                        {"", "にんじん", "1本"},
                        {"", "たまねぎ", "1個"},
                        {"", "しらたき", "1袋"},
                        {"", "サラダ油", "大さじ1"},
                        {"", "水", "1カップ"},
                        {"A", "しょうゆ", "大さじ3"},
                        {"A", "みりん", "大さじ3"},
                        {"A", "砂糖", "大さじ2"}},
                new String[]{
                        "じゃがいもとにんじんは一口大、たまねぎはくし形に切る。",
                        "鍋に油を熱し、牛肉を炒める。色が変わったら野菜としらたきを加えて炒める。",
                        "水とAを加え、落としぶたをして中火で15分ほど煮る。"});

        prepare("鮭のムニエル", "さけのむにえる", 1L, 2, false, null, null, null,
                new String[][]{
                        {"", "生鮭", "2切れ"},
                        {"", "塩こしょう", "少々"},
                        {"", "小麦粉", "大さじ1"},
                        {"", "バター", "10g"},
                        {"", "レモン", "1/4個"}},
                new String[]{
                        "鮭に塩こしょうをふり、小麦粉を薄くまぶす。",
                        "フライパンにバターを溶かし、鮭を両面こんがり焼く。",
                        "器に盛り、レモンを添える。"});

        prepare("ほうれん草のおひたし", "ほうれんそうのおひたし", 2L, 2, true, null, null, null,
                new String[][]{
                        {"", "ほうれん草", "1束"},
                        {"", "しょうゆ", "大さじ1"},
                        {"", "かつお節", "少々"}},
                new String[]{
                        "ほうれん草を塩ゆでして水にとり、水気をしぼる。",
                        "4cmの長さに切って器に盛り、しょうゆとかつお節をかける。"});

        prepare("ポテトサラダ", "ぽてとさらだ", 2L, 4, false, null, null, null,
                new String[][]{
                        {"", "じゃがいも", "3個"},
                        {"", "きゅうり", "1本"},
                        {"", "にんじん", "1/3本"},
                        {"", "ハム", "4枚"},
                        {"", "マヨネーズ", "大さじ4"},
                        {"", "塩こしょう", "少々"}},
                new String[]{
                        "じゃがいもとにんじんをゆでて、じゃがいもはつぶす。",
                        "きゅうりは薄切りにして塩もみし、ハムは1cm角に切る。",
                        "全部をマヨネーズと塩こしょうであえる。"});

        prepare("ブロッコリーと鶏むねのサラダ", "ぶろっこりーととりむねのさらだ", 2L, 2, false, null, null, null,
                new String[][]{
                        {"", "ブロッコリー", "1株"},
                        {"", "鶏むね肉", "1枚"},
                        {"", "マヨネーズ", "大さじ2"},
                        {"", "塩", "少々"}},
                new String[]{
                        "ブロッコリーは小房に分けて、電子レンジで3分加熱する。",
                        "鶏むね肉はゆでて、食べやすくさく。",
                        "マヨネーズと塩であえる。"});

        prepare("豆腐とわかめの味噌汁", "とうふとわかめのみそしる", 3L, 2, false, null, null, null,
                new String[][]{
                        {"", "豆腐", "1/2丁"},
                        {"", "乾燥わかめ", "小さじ2"},
                        {"", "長ねぎ", "1/4本"},
                        {"", "水", "400ml"},
                        {"", "だしの素", "小さじ1"},
                        {"", "味噌", "大さじ2"}},
                new String[]{
                        "鍋に水とだしの素を入れて火にかける。",
                        "さいの目に切った豆腐とわかめを入れて、ひと煮立ちさせる。",
                        "火を止めて味噌を溶き入れ、小口切りの長ねぎを散らす。"});

        prepare("親子丼", "おやこどん", 4L, 2, true, null, null, null,
                new String[][]{
                        {"", "鶏もも肉", "1枚"},
                        {"", "たまねぎ", "1/2個"},
                        {"", "卵", "3個"},
                        {"", "ごはん", "2杯"},
                        {"A", "水", "100ml"},
                        {"A", "しょうゆ", "大さじ2"},
                        {"A", "みりん", "大さじ2"},
                        {"A", "砂糖", "小さじ2"},
                        {"A", "だしの素", "小さじ1/2"}},
                new String[]{
                        "鶏肉は一口大、たまねぎは薄切りにする。",
                        "フライパンにAを入れて煮立て、鶏肉とたまねぎを5分煮る。",
                        "溶き卵を回し入れ、半熟になったらごはんにのせる。"});

        prepare("オムライス", "おむらいす", 4L, 2, false, null, null, null,
                new String[][]{
                        {"", "ごはん", "2杯"},
                        {"", "鶏もも肉", "100g"},
                        {"", "たまねぎ", "1/4個"},
                        {"", "ケチャップ", "大さじ4"},
                        {"", "卵", "4個"},
                        {"", "バター", "10g"},
                        {"", "塩こしょう", "少々"}},
                new String[]{
                        "鶏肉とたまねぎを小さく切って炒め、ごはんとケチャップを加えてチキンライスにする。",
                        "フライパンにバターを溶かし、溶き卵の半分を広げて焼く。",
                        "チキンライスの半分をのせて包む。もう1人分も同じように作る。"});

        prepare("バナナマフィン", "ばななまふぃん", 5L, 6, false, "バナナは黒くなったくらいが甘くておいしい。", null, null,
                new String[][]{
                        {"", "バナナ", "2本"},
                        {"", "ホットケーキミックス", "150g"},
                        {"", "卵", "1個"},
                        {"", "牛乳", "50ml"},
                        {"", "サラダ油", "大さじ3"},
                        {"", "砂糖", "大さじ2"}},
                new String[]{
                        "ボウルでバナナをつぶし、卵、牛乳、サラダ油、砂糖を混ぜる。",
                        "ホットケーキミックスを加えて、さっくり混ぜる。",
                        "カップに入れて、180度のオーブンで20分焼く。"});

        prepare("和風ドレッシング", "わふうどれっしんぐ", 6L, 4, false, null, null, null,
                new String[][]{
                        {"", "しょうゆ", "大さじ3"},
                        {"", "酢", "大さじ3"},
                        {"", "サラダ油", "大さじ2"},
                        {"", "砂糖", "小さじ1"},
                        {"", "すりおろしたまねぎ", "大さじ1"}},
                new String[]{
                        "全部の材料をよく混ぜる。"});

        // 3. 今日の献立を、ポトフ(4人分)だけにする
        for (MenuItem item : menuService.findToday()) {
            menuService.remove(item.getId());
        }
        menuService.add(potofuId, 4);

        // 4. 食材リストの「にんにく」の別名を、最初の状態(大蒜だけ)に戻す
        foodRepository.findByName("にんにく").ifPresent(food -> {
            food.setAliases("大蒜");
            foodRepository.save(food);
        });

        System.out.println("デモの準備ができました(レシピの登録、今日の献立、にんにくの別名)");
    }

    // お気に入り・メモ・出典がないレシピを用意する
    private Long prepare(String name, String kana, Long categoryId, int servings,
                         String[][] ingredients, String[] steps) {
        return prepare(name, kana, categoryId, servings, false, null, null, null, ingredients, steps);
    }

    // レシピを1品用意して、そのIDを返す。同じ名前のレシピがもうあれば、それを使う
    // memo、sourceName、bookPage は、ないときは null
    private Long prepare(String name, String kana, Long categoryId, int servings,
                         boolean favorite, String memo, String sourceName, Integer bookPage,
                         String[][] ingredients, String[] steps) {
        Optional<Recipe> found = recipeRepository.findFirstByName(name);
        if (found.isPresent()) {
            return found.get().getId();
        }
        // 登録画面と同じ入れ物(RecipeForm)に詰めて、いつもの登録の処理を使う
        RecipeForm form = new RecipeForm();
        form.setName(name);
        form.setNameKana(kana);
        form.setCategoryId(categoryId);
        form.setServings(servings);
        form.setFavorite(favorite);
        form.setMemo(memo);
        form.setSourceName(sourceName);
        form.setBookPage(bookPage);
        for (int i = 0; i < ingredients.length; i++) {
            IngredientForm row = form.getIngredients().get(i);
            row.setGroupLabel(ingredients[i][0]);
            row.setName(ingredients[i][1]);
            row.setQuantity(ingredients[i][2]);
        }
        for (int i = 0; i < steps.length; i++) {
            form.getSteps().get(i).setDescription(steps[i]);
        }
        return recipeService.create(form);
    }
}