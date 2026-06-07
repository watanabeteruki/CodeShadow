package jp.kit.codeshadow;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;
import java.io.File;

import java.util.ArrayList;
import java.util.List;

import com.chaquo.python.PyException;
import com.chaquo.python.PyObject;
import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;

public class MainActivity extends AppCompatActivity {

    // 問題データ）
    private static class Problem {
        String title, description, code, expectedOutput;

        Problem(String title, String description, String code, String expectedOutput) {
            this.title = title;
            this.description = description;
            this.code = code;
            this.expectedOutput = expectedOutput;
        }
    }

    private TypingEngine typingEngine;
    private ScoreManager scoreManager;
    private boolean isUpdating = false;
    private boolean isTraceMode = true; // 現在のモード（true=なぞり打ち, false=自力）

    private android.os.Handler scoreTimerHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable scoreTimerRunnable;

    // UI部品
    private TextView tvBackLayer, tvFrontLayer, tvScore, tvMiss, tvProblemDesc, tvTerminal;
    private EditText etKeyHandler, etSelfCode;
    private Button btnSelectProblem, btnToggleMode, btnRun, btnShowKeyboard;
    private FrameLayout layoutTraceEditor;
    private LinearLayout layoutTerminal;
    private ImageView ivTerminalImage;

    private List<Problem> problemList = new ArrayList<>();
    private Problem currentProblem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (!Python.isStarted()) {
            Python.start(new AndroidPlatform(this));
        }

        SyntaxHighlighter highlighter = new SyntaxHighlighter();
        this.typingEngine = new TypingEngine(highlighter);
        this.scoreManager = new ScoreManager();

        // ビューの紐付け
        tvBackLayer = findViewById(R.id.tv_back_layer);
        tvFrontLayer = findViewById(R.id.tv_front_layer);
        tvScore = findViewById(R.id.tv_score);
        tvMiss = findViewById(R.id.tv_miss);
        tvProblemDesc = findViewById(R.id.tv_problem_desc);
        tvTerminal = findViewById(R.id.tv_terminal);
        etKeyHandler = findViewById(R.id.et_key_handler);
        etSelfCode = findViewById(R.id.et_self_code);
        btnSelectProblem = findViewById(R.id.btn_select_problem);
        btnToggleMode = findViewById(R.id.btn_toggle_mode);
        btnRun = findViewById(R.id.btn_run);
        btnShowKeyboard = findViewById(R.id.btn_show_keyboard);
        layoutTraceEditor = findViewById(R.id.layout_trace_editor);
        layoutTerminal = findViewById(R.id.layout_terminal);
        ivTerminalImage = findViewById(R.id.iv_terminal_image);


        // 問題の登録（第4引数に出力結果）
        // --- ここから問題リスト ---
        problemList.clear(); // 念のためリストを初期化

        problemList.add(new Problem(
                "Level 1: 出力",
                "画面に Hello Python と出力しよう",
                "print(\"Hello Python\")",
                "Hello Python"
        ));

        problemList.add(new Problem(
                "Level 2: for文",
                "for文で0から2まで順番に出力しよう",
                "for i in range(3):\n    print(i)",
                "0\n1\n2"
        ));

        problemList.add(new Problem(
                "Level 3: while文",
                "while文を使ってカウントダウンしよう",
                "count = 3\nwhile count > 0:\n    print(count)\n    count -= 1\nprint(\"Start!\")",
                "3\n2\n1\nStart!"
        ));

        problemList.add(new Problem(
                "Level 4: 条件分岐 (if, elif, else)",
                "数値の大きさを判定しよう",
                "n = 5\nif n > 10:\n    print(\"Large\")\nelif n > 3:\n    print(\"Medium\")\nelse:\n    print(\"Small\")",
                "Medium"
        ));

        problemList.add(new Problem(
                "Level 5: リストと内包表記",
                "リストを操作し、内包表記で要素を2倍にしよう",
                "nums = [1, 2, 3]\nnums.append(4)\ndoubled = [x * 2 for x in nums]\nprint(doubled)",
                "[2, 4, 6, 8]"
        ));

        problemList.add(new Problem(
                "Level 6: 辞書、集合、タプル",
                "dict, set, tuple の基本操作を確認しよう",
                "t = (1, 2)\ns = {1, 2, 2}\nd = {\"A\": 1, \"B\": 2}\nprint(t[0])\nprint(len(s))\nprint(d[\"A\"])",
                "1\n2\n1"
        ));

        problemList.add(new Problem(
                "Level 7: 関数とファイル操作",
                "関数を定義し、with構文でファイルを操作しよう",
                "def save_data(msg):\n    with open(\"log.txt\", \"w\") as f:\n        f.write(msg)\n    return True\n\nif save_data(\"Done\"):\n    print(\"Saved\")\n    exit()",
                "Saved"
        ));

        problemList.add(new Problem(
                "Level 8: mathモジュール",
                "mathを使って円周率や平方根を計算しよう",
                "import math\nprint(round(math.pi, 2))\nprint(math.sqrt(16))",
                "3.14\n4.0"
        ));

        problemList.add(new Problem(
                "Level 9: timeとcalendar",
                "時間を止めたり、カレンダーを読み込もう",
                "import time, calendar\ntime.sleep(1)\nprint(\"Wake up!\")\ncal = calendar.month(2026, 6)\nprint(\"Calendar loaded\")",
                "Wake up!\nCalendar loaded"
        ));

        problemList.add(new Problem(
                "Level 10: randomモジュール",
                "リストの中からランダムに要素を選ぼう",
                "import random\nitems = [\"Apple\", \"Banana\", \"Cherry\"]\nprint(random.choice(items))\nprint(random.randint(1, 100))",
                "Banana\n42" // ※仮想ターミナルなのでダミーの固定出力を設定
        ));

        problemList.add(new Problem(
                "Level 11: numpyモジュール",
                "numpyで配列の計算をしてみよう",
                "import numpy as np\narr = np.array([1, 2, 3])\nprint(arr * 2)",
                "[2 4 6]"
        ));

        problemList.add(new Problem(
                "Level 12: matplotlibモジュール",
                "matplotlibでグラフを描画して保存しよう",
                "import matplotlib.pyplot as plt\nplt.plot([1, 2, 3], [4, 5, 6])\nplt.title(\"My Graph\")\nplt.savefig(\"plot.png\")\nprint(\"Image Saved\")",
                "Image Saved"
        ));
        // --- 問題ここまで ---
        // ボタンのイベント登録
        btnSelectProblem.setOnClickListener(v -> showProblemSelectionDialog());

        btnToggleMode.setOnClickListener(v -> {
            isTraceMode = !isTraceMode;
            applyModeUI();
        });

        // 実行ボタン（仮想ターミナルでのコードチェック）
        btnRun.setOnClickListener(v -> executeVirtualTerminal());

        btnShowKeyboard.setOnClickListener(v -> {
            etKeyHandler.requestFocus();
            showKeyboard(etKeyHandler);
        });

        layoutTraceEditor.setOnClickListener(v -> {
            etKeyHandler.requestFocus();
            showKeyboard(etKeyHandler);
        });

        showProblemSelectionDialog();
    }

    // モードに応じてUIの表示/非表示を切り替える
    private void applyModeUI() {
        if (currentProblem == null) return;

        tvProblemDesc.setText("【" + currentProblem.title + "】 " + currentProblem.description);

        if (scoreTimerRunnable != null) {
            scoreTimerHandler.removeCallbacks(scoreTimerRunnable);
        }

        // ↓↓ モードや問題が切り替わったら、必ずグラフ画像を隠す！ ↓↓
        if (ivTerminalImage != null) {
            ivTerminalImage.setVisibility(View.GONE);
        }

        if (isTraceMode) {
            btnToggleMode.setText("モード: なぞり打ち");
            btnToggleMode.setBackgroundTintList(getResources().getColorStateList(android.R.color.holo_orange_light, null));

            layoutTraceEditor.setVisibility(View.VISIBLE);
            btnShowKeyboard.setVisibility(View.VISIBLE);
            layoutTerminal.setVisibility(View.GONE);
            etSelfCode.setVisibility(View.GONE);

            initTraceGame();
        } else {
            btnToggleMode.setText("モード: 自力コーディング");
            btnToggleMode.setBackgroundTintList(getResources().getColorStateList(android.R.color.holo_blue_light, null));

            layoutTraceEditor.setVisibility(View.GONE);
            btnShowKeyboard.setVisibility(View.GONE);
            layoutTerminal.setVisibility(View.VISIBLE);
            etSelfCode.setVisibility(View.VISIBLE);

            etSelfCode.setText("");
            tvTerminal.setText("$ 実行待ち...\nコードを書いて「実行」を押してください。");
            etSelfCode.requestFocus();
            showKeyboard(etSelfCode);
        }
    }
    // 自力プログラミング時の実行エンジン
    private void executeVirtualTerminal() {
        String userCode = etSelfCode.getText().toString().trim();
        tvTerminal.setText("$ python main.py\n");

        if (userCode.isEmpty()) {
            tvTerminal.append("Error: コードが入力されていません。\n");
            return;
        }

        // キーボードを隠す
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(etSelfCode.getWindowToken(), 0);
        }

        // 実行前に古い画像を消して、画像エリアを隠す
        File plotFile = new File(getFilesDir(), "plot.png");
        if (plotFile.exists()) {
            plotFile.delete();
        }
        ivTerminalImage.setVisibility(View.GONE);

        // 本物のPythonエンジンを呼び出す
        Python py = Python.getInstance();
        // ↓↓ Pythonの作業フォルダをアプリの内部ストレージに移動させる ↓↓
        PyObject os = py.getModule("os");
        os.callAttr("chdir", getFilesDir().getAbsolutePath());

        PyObject sys = py.getModule("sys");
        PyObject io = py.getModule("io");

        // print() の出力やエラー文をキャッチするための仮想の出力先（StringIO）を作成
        PyObject textOutputStream = io.callAttr("StringIO");
        sys.put("stdout", textOutputStream);
        sys.put("stderr", textOutputStream);

        try {
            // 実行用のまっさらな空間（グローバル変数辞書）を用意する
            PyObject builtins = py.getModule("builtins");
            PyObject globals = builtins.callAttr("dict");

            // ユーザーのコードに、その空間を渡してガチ実行！
            builtins.callAttr("exec", userCode, globals);

            // 出力結果を文字列として取得
            String output = textOutputStream.callAttr("getvalue").toString();
            tvTerminal.append(output + "\n[Process completed with exit code 0]\n");

            // 出力結果が一致するか、または「書いたコードがお手本と一致しているか」をチェック
            boolean isOutputMatch = output.trim().equals(currentProblem.expectedOutput.trim());
            boolean isCodeMatch = userCode.trim().equals(currentProblem.code.trim());

            // 手本の出力結果と一致しているかチェックしてクリア判定
            if (currentProblem != null && (isOutputMatch || isCodeMatch)) {
                tvTerminal.postDelayed(() -> showResultDialog("自力コーディング クリア！\n完璧なプログラムです！", true), 1000);
            }

            // 画像の読み込みと、失敗した時のデバッグメッセージ追加
            if (plotFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(plotFile.getAbsolutePath());
                if (bitmap != null) {
                    ivTerminalImage.setImageBitmap(bitmap);
                    ivTerminalImage.setVisibility(View.VISIBLE);
                } else {
                    tvTerminal.append("\n[システム: グラフ画像は保存されましたが、読み込めませんでした]\n");
                }
            } else {
                // 通常は実行されない
                tvTerminal.append("\n[システム: plot.png が作られていません]\n");
            }

        } catch (PyException e) {
            // 構文エラーや実行時エラーが起きた場合、本物のPythonのエラー文をそのまま表示する
            tvTerminal.append("\n" + e.getMessage() + "\n[Process completed with exit code 1]\n");
        }
    }

    private void showProblemSelectionDialog() {
        String[] titles = new String[problemList.size()];
        for (int i = 0; i < problemList.size(); i++) {
            titles[i] = problemList.get(i).title;
        }

        new AlertDialog.Builder(this)
                .setTitle("プレイする問題を選んでください")
                .setItems(titles, (dialog, which) -> {
                    currentProblem = problemList.get(which);
                    applyModeUI(); // 選択後に現在のモードUIを適用
                })
                .setCancelable(false)
                .show();
    }

    // なぞり打ちモードの初期化
    private void initTraceGame() {
        if (currentProblem == null) return;

        typingEngine.initStage(currentProblem.code);
        scoreManager.startTimer();
        tvProblemDesc.setText("【" + currentProblem.title + "】 " + currentProblem.description);

        SyntaxHighlighter tempHighlighter = new SyntaxHighlighter();
        tvBackLayer.setText(tempHighlighter.highlight(currentProblem.code));
        updateTraceUI();

        isUpdating = true;
        etKeyHandler.setText("");
        isUpdating = false;

        etKeyHandler.getText().clear();
        etKeyHandler.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                if (isUpdating || !isTraceMode) return;

                String inputStr = s.toString();
                int currentPos = typingEngine.getCurrentPos();

                if (inputStr.length() > currentPos) {
                    String newChars = inputStr.substring(currentPos);
                    for (int i = 0; i < newChars.length(); i++) {
                        char c = newChars.charAt(i);
                        if (!typingEngine.checkInputKey(c)) {
                            scoreManager.recordMissKey(c);
                            break;
                        }
                    }
                    updateTraceUI();

                    if (typingEngine.isStageCleared()) {
                        String report = scoreManager.calculateFinalStats(currentProblem.code.length(), typingEngine.getCurrentScore());
                        showResultDialog(report, false);
                    }

                    isUpdating = true;
                    String correctStr = currentProblem.code.substring(0, typingEngine.getCurrentPos());
                    etKeyHandler.setText(correctStr);
                    etKeyHandler.setSelection(correctStr.length());
                    isUpdating = false;

                } else if (inputStr.length() < currentPos) {
                    isUpdating = true;
                    String correctStr = currentProblem.code.substring(0, typingEngine.getCurrentPos());
                    etKeyHandler.setText(correctStr);
                    etKeyHandler.setSelection(correctStr.length());
                    isUpdating = false;
                }
            }
        });

        etKeyHandler.requestFocus();
        showKeyboard(etKeyHandler);

        if (scoreTimerRunnable != null) {
            scoreTimerHandler.removeCallbacks(scoreTimerRunnable);
        }

        // 行数を数える（改行コードの数 + 1）
        int lineCount = currentProblem.code.split("\n").length;
        // 減点間隔（ミリ秒）を計算： 1000ミリ秒（1秒） * 行数
        final long intervalMilliSec = 1000L * lineCount;

        // 定期的に実行される減点ループ処理
        scoreTimerRunnable = new Runnable() {
            @Override
            public void run() {
                // スコアを1減点してUIを更新
                typingEngine.elapseScore();
                updateTraceUI();

                // 指定した間隔（秒数）の後に、自分自身をもう一度呼び出す（ループ）
                scoreTimerHandler.postDelayed(this, intervalMilliSec);
            }
        };

        // タイマースタート
        scoreTimerHandler.post(scoreTimerRunnable);
    }

    private void updateTraceUI() {
        tvFrontLayer.setText(typingEngine.getHighlightedProgress());
        tvScore.setText("SCORE: " + typingEngine.getCurrentScore());
        tvMiss.setText("MISS: " + scoreManager.getMissCount());
    }

    // キーボードを表示する共通処理
    private void showKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    // リザルト画面（自力モードからの呼び出しにも対応）
    private void showResultDialog(String message, boolean isSelfMode) {
        // クリアしたら減点タイマーをストップ
        if (scoreTimerRunnable != null) {
            scoreTimerHandler.removeCallbacks(scoreTimerRunnable);
        }

        // なぞり打ちモードの時は、リザルトメッセージに「実行結果」を追加する
        String displayMessage = message;
        if (!isSelfMode && currentProblem != null) {
            displayMessage = "【実行結果】\n" + currentProblem.expectedOutput + "\n\n" + message;
        }

        new AlertDialog.Builder(this)
                .setTitle("Stage Cleared!")
                .setMessage(displayMessage)
                .setPositiveButton(isSelfMode ? "OK" : "もう一度", (dialog, id) -> {
                    if (!isSelfMode) initTraceGame();
                })
                .setNegativeButton("別の問題へ", (dialog, id) -> showProblemSelectionDialog())
                .setCancelable(false)
                .show();
    }
}