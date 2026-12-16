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

// 3. 登録画面:材料と作り方の欄を、「＋」ボタンで1つずつ増やす
// 欄はHTMLに最初から全部(材料15行、作り方10行)あって、使わない欄を隠しておく
// data-rows="3" がついた場所の中の、data-row がついた欄に働く
document.querySelectorAll('[data-rows]').forEach(function (box) {
    // Array.from():たくさんの欄を、並びとして扱えるようにする
    var rows = Array.from(box.querySelectorAll('[data-row]'));
    var button = box.querySelector('[data-add-row]');
    // 最初に見せる欄の数(data-rows の数字)
    var minimum = Number(box.dataset.rows);

    // その欄に、何か入力されているか、エラーが出ているか
    function isUsed(row) {
        var fields = Array.from(row.querySelectorAll('input, textarea, select'));
        var filled = fields.some(function (field) {
            return field.value.trim() !== '';
        });
        return filled || row.querySelector('.error') !== null;
    }

    // 入力されている最後の欄が、上から何番目か(なければ -1)
    var last = -1;
    rows.forEach(function (row, index) {
        if (isUsed(row)) {
            last = index;
        }
    });

    // 見せる欄の数:入力されている欄 + 空の欄を1つ。ただし少なくとも minimum 個
    var shown = Math.max(last + 2, minimum);
    rows.forEach(function (row, index) {
        // hidden = true で隠す
        row.hidden = index >= shown;
    });

    // まだ隠れている欄があるときだけ、ボタンを出す
    function updateButton() {
        var hiddenRows = rows.filter(function (row) {
            return row.hidden;
        });
        button.hidden = hiddenRows.length === 0;
    }
    updateButton();

    // ボタンを押したら、隠れている欄のうち一番上のものを出す
    button.addEventListener('click', function () {
        var next = rows.find(function (row) {
            return row.hidden;
        });
        if (next) {
            next.hidden = false;
            // 出した欄に、すぐ入力できるようにする
            var field = next.querySelector('input[type="text"], textarea');
            if (field) {
                field.focus();
            }
        }
        updateButton();
    });
});