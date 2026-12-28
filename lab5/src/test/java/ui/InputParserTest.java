package ui;

import exceptions.InvalidDataException;
import exceptions.InvalidPriceException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InputParserTest {
    @Test
    void parseInt() throws Exception {
        assertEquals(42, InputParser.parseInt(" 42 ", "x"));
        assertThrows(InvalidDataException.class, () -> InputParser.parseInt("abc", "Rok"));
    }

    @Test
    void parsePriceAcceptsCommaAndDot() throws Exception {
        assertEquals(12.5, InputParser.parsePrice("12,5"));
        assertEquals(12.5, InputParser.parsePrice("12.5"));
        assertThrows(InvalidPriceException.class, () -> InputParser.parsePrice("dużo"));
    }

    @Test
    void errorFromExceptionUsesClassNameAsTitle() {
        FakeMessages fake = new FakeMessages();
        fake.error(new InvalidPriceException("Za tanio"));
        assertEquals("InvalidPriceException", fake.lastErrorTitle);
        assertEquals("Za tanio", fake.lastError);
    }
}
