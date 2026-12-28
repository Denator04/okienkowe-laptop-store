package model;

import exceptions.InvalidDataException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class RatingTest {
    @Test
    void validRating() throws Exception {
        Branch b = new Branch("Kraków", 3);
        LocalDateTime date = LocalDateTime.of(2026, 11, 27, 12, 0);
        Rating r = new Rating(4, b, date, "  Polecam  ");
        assertEquals(4, r.getScore());
        assertSame(b, r.getBranch());
        assertEquals(date, r.getCreatedAt());
        assertEquals("Polecam", r.getComment());
        assertNull(r.getId(), "id nada baza przy zapisie");
    }

    @Test
    void commentIsNeverNull() throws Exception {
        Rating r = new Rating(0, new Branch("X", 1), null, null);
        assertEquals("", r.getComment());
        assertNotNull(r.getCreatedAt(), "brak daty -> teraz");
        r.setComment(null);
        assertEquals("", r.getComment());
    }

    @Test
    void scaleIsZeroToFive() throws Exception {
        Branch b = new Branch("X", 1);
        assertDoesNotThrow(() -> new Rating(5, b, null, ""));
        assertThrows(InvalidDataException.class, () -> new Rating(6, b, null, ""));
        assertThrows(InvalidDataException.class, () -> new Rating(-1, b, null, ""));
        assertThrows(InvalidDataException.class, () -> new Rating(3, null, null, ""));
    }
}
