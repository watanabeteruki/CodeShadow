package jp.kit.codeshadow;

import android.graphics.Color;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SyntaxHighlighter {
    private final List<String> keywords = Arrays.asList("def", "for", "in", "if", "else", "print", "return");

    // カラーコード定義（Draculaテーマ風）
    private final int COLOR_KEYWORD = Color.parseColor("#FF79C6");
    private final int COLOR_FUNCTION = Color.parseColor("#50FA7B");
    private final int COLOR_STRING = Color.parseColor("#F1FA8C");
    private final int COLOR_NUMBER = Color.parseColor("#BD93F9");
    private final int COLOR_NORMAL = Color.parseColor("#F8F8F2");

    public SpannableString highlight(String code) {
        SpannableString spannable = new SpannableString(code);
        
        // 全体をデフォルトの色にする
        spannable.setSpan(new ForegroundColorSpan(COLOR_NORMAL), 0, code.length(), 0);

        // トークン分解用の正規表現（文字列、数値、単語）
        Pattern pattern = Pattern.compile("(\"[^\"]*\")|('\\s*')|\\b\\d+\\b|\\b\\w+\\b");
        Matcher matcher = pattern.matcher(code);

        while (matcher.find()) {
            String token = matcher.group();
            int start = matcher.start();
            int end = matcher.end();

            if (keywords.contains(token)) {
                // キーワードの着色
                spannable.setSpan(new ForegroundColorSpan(COLOR_KEYWORD), start, end, 0);
            } else if (token.startsWith("\"") || token.startsWith("'")) {
                // 文字列リテラルの着色
                spannable.setSpan(new ForegroundColorSpan(COLOR_STRING), start, end, 0);
            } else if (token.matches("\\d+")) {
                // 数値の着色
                spannable.setSpan(new ForegroundColorSpan(COLOR_NUMBER), start, end, 0);
            } else if (end < code.length() && code.charAt(end) == '(') {
                // 後ろに丸括弧が続く場合は関数名とみなす
                spannable.setSpan(new ForegroundColorSpan(COLOR_FUNCTION), start, end, 0);
            }
        }
        return spannable;
    }
}