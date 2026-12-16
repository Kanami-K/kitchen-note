// Kitchen Note で使う JavaScript
// どの画面でも読みこまれるので、その画面にある部品にだけ働く

// 1. 削除の前に確認する
// data-confirm="〇〇" がついたフォームを送る前に、確認のメッセージを出す
document.querySelectorAll('form[data-confirm]').forEach(function (form) {
    // submit:フォームが送られようとしたとき
    form.addEventListener('submit', function (event) {
        // confirm():「OK」と「キャンセル」のメッセージを出す。キャンセルを押すと false
        if (!confirm(form.dataset.confirm)) {
            // preventDefault():送るのをやめる
            event.preventDefault();
        }
    });
});

// 2. 一覧の検索:カテゴリ・並び順・お気に入りを選んだら、すぐに検索する
// data-auto-search がついたフォームの中の、選ぶ欄(select)とチェックボックスに働く
document.querySelectorAll('form[data-auto-search]').forEach(function (form) {
    form.querySelectorAll('select, input[type="checkbox"]').forEach(function (field) {
        // change:選んだものが変わったとき
        field.addEventListener('change', function () {
            // フォームを送る(検索ボタンを押したのと同じ)
            form.submit();
        });
    });
});