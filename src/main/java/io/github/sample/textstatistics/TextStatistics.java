package io.github.sample.textstatistics;

import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Calculates basic statistics for Unicode text. */
public final class TextStatistics {
    private static final Pattern WORD_PATTERN = Pattern.compile("[\\p{L}\\p{N}]+");

    private TextStatistics() {
        // Utility class.
    }

    /** Result of analyzing a text value. */
    public record Result(int characters, int words, int uniqueWords) {
    }

    /**
     * Counts Unicode code points, words, and case-insensitive unique words.
     * A word is a consecutive sequence of Unicode letters or digits.
     *
     * @param text source text; must not be null
     * @return calculated statistics
     */
    public static Result analyze(String text) {
        Objects.requireNonNull(text, "text must not be null");

        int characters = text.codePointCount(0, text.length());
        int words = 0;
        Set<String> uniqueWords = new HashSet<>();
        Matcher matcher = WORD_PATTERN.matcher(text);

        while (matcher.find()) {
            words++;
            uniqueWords.add(matcher.group().toLowerCase(Locale.ROOT));
        }

        return new Result(characters, words, uniqueWords.size());
    }
}
