package com.flavor.huhobot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** 聊天违禁词过滤：字面、大小写不敏感、最长匹配。 */
public final class ReviewFilter {

    private ReviewFilter() {
    }

    public static String filter(String text, List<String> words, String replacement) {
        if (text == null || text.isEmpty() || words == null || words.isEmpty()) {
            return text;
        }
        List<String> candidates = new ArrayList<>();
        for (String word : words) {
            if (word != null && !word.isBlank()) {
                candidates.add(word);
            }
        }
        if (candidates.isEmpty()) {
            return text;
        }
        candidates.sort(Comparator.comparingInt(String::length).reversed());
        String mask = replacement == null || replacement.isEmpty() ? "*" : replacement;

        StringBuilder result = new StringBuilder(text.length());
        int index = 0;
        while (index < text.length()) {
            String matched = null;
            for (String word : candidates) {
                if (index + word.length() <= text.length()
                        && text.regionMatches(true, index, word, 0, word.length())) {
                    matched = word;
                    break;
                }
            }
            if (matched == null) {
                result.append(text.charAt(index));
                index++;
                continue;
            }
            int length = matched.codePointCount(0, matched.length());
            result.append(mask.repeat(Math.max(1, length)));
            index += matched.length();
        }
        return result.toString();
    }
}
