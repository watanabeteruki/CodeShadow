package jp.kit.codeshadow;

import android.graphics.Color;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;

public class TypingEngine {
    private String targetText;
    private int currentPos;
    private int currentScore;
    private final SyntaxHighlighter highlighter;

    public TypingEngine(SyntaxHighlighter highlighter) {
        this.highlighter = highlighter;
    }

    public void initStage(String targetText) {
        this.targetText = targetText;
        this.currentPos = 0;
        this.currentScore = 1000; // 初期スコア
    }

    // 入力された文字を1文字チェックする（機能1, 3）
    public boolean checkInputKey(char key) {
        if (currentPos >= targetText.length()) return false;

        char expected = targetText.charAt(currentPos);
        
        if (key == expected) {
            currentPos++;
            // 自動インデント処理：改行の直後にスペースが続く場合、自動でカーソルを進める
            while (currentPos < targetText.length() && 
                   targetText.charAt(currentPos) == ' ' && 
                   targetText.charAt(currentPos - 1) == '\n') {
                currentPos++;
            }
            return true;
        } else {
            deductScore(10); // 1ミスにつき10点減点
            return false;
        }
    }

    private void deductScore(int penalty) {
        this.currentScore = Math.max(0, this.currentScore - penalty);
    }

    public int getCurrentScore() {
        return this.currentScore;
    }

    public int getCurrentPos() {
        return this.currentPos;
    }

    public boolean isStageCleared() {
        return this.currentPos >= targetText.length();
    }

    // 前面レイヤー（入力済みは文法色、現在地はカーソル反転）の描画用テキストを生成
    public SpannableStringBuilder getHighlightedProgress() {
        SpannableStringBuilder builder = new SpannableStringBuilder();

        // 1. 入力済みの部分（SyntaxHighlighterで色付け）
        if (currentPos > 0) {
            String typedStr = targetText.substring(0, currentPos);
            builder.append(highlighter.highlight(typedStr));
        }

        // 2. カーソル位置（背景をオレンジに反転）
        if (currentPos < targetText.length()) {
            char nextChar = targetText.charAt(currentPos);
            String cursorStr = (nextChar == '\n') ? "↵\n" : String.valueOf(nextChar);
            
            SpannableString cursorSpan = new SpannableString(cursorStr);
            cursorSpan.setSpan(new BackgroundColorSpan(Color.parseColor("#FFB86C")), 0, 1, 0);
            cursorSpan.setSpan(new ForegroundColorSpan(Color.BLACK), 0, 1, 0);
            builder.append(cursorSpan);
        }

        return builder;
    }
    // ★追加：時間経過でスコアを1減算する（0未満にはならない）
    public void elapseScore() {
        if (this.currentScore > 0) {
            this.currentScore--;
        }
    }
}