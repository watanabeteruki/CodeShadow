package jp.kit.codeshadow;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TypingEngine typingEngine;
    private ScoreManager scoreManager;
    
    private TextView tvBackLayer, tvFrontLayer, tvScore, tvMiss;
    private EditText etKeyHandler;
    
    private final String sampleCode = "for i in range(5):\n    print(\"Hello\")";

    @Override
    protected void Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // 対応するXMLレイアウトを指定

        // クラスのインスタンス化
        SyntaxHighlighter highlighter = new SyntaxHighlighter();
        this.typingEngine = new TypingEngine(highlighter);
        this.scoreManager = new ScoreManager();

        // ビューの紐付け
        tvBackLayer = findViewById(R.id.tv_back_layer);
        tvFrontLayer = findViewById(R.id.tv_front_layer);
        tvScore = findViewById(R.id.tv_score);
        tvMiss = findViewById(R.id.tv_miss);
        etKeyHandler = findViewById(R.id.et_key_handler);

        initGame();
    }

    private void initGame() {
        typingEngine.initStage(sampleCode);
        scoreManager.startTimer();

        // 背景レイヤーには、お手本コードのハイライトをずっと表示しておく（薄いアルファをXML側でかける）
        SyntaxHighlighter tempHighlighter = new SyntaxHighlighter();
        tvBackLayer.setText(tempHighlighter.highlight(sampleCode));

        updateUI();

        // EditTextの文字入力監視（キーボードの入力を1文字ずつフックする）
        etKeyHandler.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    // 入力された最後の1文字を取得
                    char typedChar = s.charAt(s.length() - 1);
                    
                    // エンジンでの判定
                    boolean isCorrect = typingEngine.checkInputKey(typedChar);
                    if (!isCorrect) {
                        scoreManager.recordMissKey(typedChar);
                    }

                    updateUI();

                    // 入力欄は常にクリアして、次の1文字を待つ
                    etKeyHandler.removeTextChangedListener(this);
                    etKeyHandler.setText("");
                    etKeyHandler.addTextChangedListener(this);

                    // ステージクリア判定
                    if (typingEngine.isStageCleared()) {
                        showResultDialog();
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void updateUI() {
        tvFrontLayer.setText(typingEngine.getHighlightedProgress());
        tvScore.setText("SCORE: " + typingEngine.getCurrentScore());
        tvMiss.setText("MISS: " + scoreManager.getMissCount());
    }

    private void showResultDialog() {
        String report = scoreManager.calculateFinalStats(sampleCode.length(), typingEngine.getCurrentScore());
        
        new AlertDialog.Builder(this)
                .setTitle("Stage Cleared!")
                .setMessage(report)
                .setPositiveButton("もう一度", (dialog, id) -> initGame())
                .setCancelable(false)
                .show();
    }
}