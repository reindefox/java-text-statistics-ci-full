package io.github.sample.textstatistics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TextStatisticsTest {
    @Test
    void countsCharactersWordsAndCaseInsensitiveUniqueWords() {
        TextStatistics.Result result = TextStatistics.analyze("Hello, world! HELLO Java 17.");

        assertEquals(28, result.characters());
        assertEquals(5, result.words());
        assertEquals(4, result.uniqueWords());
    }

    @Test
    void handlesCyrillicWords() {
        TextStatistics.Result result = TextStatistics.analyze("Привет, мир! Привет.");

        assertEquals(3, result.words());
        assertEquals(2, result.uniqueWords());
    }

    @Test
    void countsEmojiAsOneUnicodeCharacter() {
        TextStatistics.Result result = TextStatistics.analyze("A😊");

        assertEquals(2, result.characters());
        assertEquals(1, result.words());
    }

    @Test
    void returnsZeroCountsForBlankText() {
        TextStatistics.Result result = TextStatistics.analyze(" \n\t ");

        assertEquals(new TextStatistics.Result(4, 0, 0), result);
    }

    @Test
    void rejectsNullInput() {
        assertThrows(NullPointerException.class, () -> TextStatistics.analyze(null));
    }
}
