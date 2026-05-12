package it.unimib.icasiduso.sportrack.utils;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class TextParserTest {

    @Test
    public void parseText_withUnderscores_capitalizesAndJoins() {
        String input = "middle_back";
        String expected = "Middle Back";
        assertEquals(expected, TextParser.parseText(input));
    }

    @Test
    public void parseText_withSingleWord_capitalizes() {
        String input = "biceps";
        String expected = "Biceps";
        assertEquals(expected, TextParser.parseText(input));
    }

    @Test
    public void parseText_withEmptyString_returnsEmpty() {
        String input = "";
        String expected = "";
        assertEquals(expected, TextParser.parseText(input));
    }
}
