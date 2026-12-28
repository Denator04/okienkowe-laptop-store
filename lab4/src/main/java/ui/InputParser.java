package ui;

import exceptions.InvalidDataException;
import exceptions.InvalidPriceException;

public final class InputParser {
    private InputParser() {
    }

    public static int parseInt(String text, String fieldName) throws InvalidDataException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Pole \"" + fieldName + "\" musi być liczbą całkowitą");
        }
    }

    public static double parsePrice(String text) throws InvalidPriceException {
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new InvalidPriceException("Cena musi być liczbą (np. 1299.99)");
        }
    }
}
