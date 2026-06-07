package jp.kit.codeshadow;

import java.util.HashMap;
import java.util.Map;

public class ScoreManager {
    private long startTime;
    private int missCount;
    private final Map<Character, Integer> missKeysMap;

    public ScoreManager() {
        this.missKeysMap = new HashMap<>();
    }

    public void startTimer() {
        this.startTime = System.currentTimeMillis();
        this.missCount = 0;
        this.missKeysMap.clear();
    }

    public void recordMissKey(char key) {
        this.missCount++;
        missKeysMap.put(key, missKeysMap.getOrDefault(key, 0) + 1);
    }

    public int getMissCount() {
        return this.missCount;
    }

    // 統計結果を文字列（レポート）にして返す
    public String calculateFinalStats(int totalChars, int finalScore) {
        double durationSec = (System.currentTimeMillis() - this.startTime) / 1000.0;
        if (durationSec == 0) durationSec = 0.1;

        // 1分間あたりの入力文字数（CPM）を計算
        int cpm = (int) Math.round((totalChars / durationSec) * 60);
        int accuracy = (int) Math.round(((double) (totalChars - this.missCount) / totalChars) * 100);
        if (accuracy < 0) accuracy = 0;

        char worstKey = ' ';
        int maxMiss = 0;
        for (Map.Entry<Character, Integer> entry : missKeysMap.entrySet()) {
            if (entry.getValue() > maxMiss) {
                maxMiss = entry.getValue();
                worstKey = entry.getKey();
            }
        }

        StringBuilder report = new StringBuilder();
        report.append("クリアタイム: ").append(String.format("%.1f", durationSec)).append(" 秒\n");
        report.append("タイピング速度: ").append(cpm).append(" 文字 / 分\n"); // ★単位を分かりやすく変更
        report.append("正確性: ").append(accuracy).append(" %\n");
        report.append("最終スコア: ").append(finalScore).append(" 点\n");
        report.append("最も苦戦したキー: ");
        if (maxMiss > 0) {
            String keyName = (worstKey == '\n') ? "Enter" : String.valueOf(worstKey);
            report.append("'").append(keyName).append("' (").append(maxMiss).append("回ミス)");
        } else {
            report.append("なし");
        }

        return report.toString();
    }
}