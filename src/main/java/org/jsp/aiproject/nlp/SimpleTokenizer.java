package org.jsp.aiproject.nlp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Very small tokenizer:
 * - Lowercases text
 * - Splits on non-word characters
 * - Removes empty tokens
 */
public class SimpleTokenizer {

    public List<String> tokenize(String text) {
        if (text == null) return new ArrayList<>();
        String lower = text.toLowerCase(Locale.ROOT);
        // split on anything that's not a letter or digit
        String[] parts = lower.split("[^a-z0-9]+");
        List<String> tokens = new ArrayList<>();
        for (String p : parts) {
            if (p != null && p.length() > 0) {
                tokens.add(p);
            }
        }
        return tokens;
    }
}