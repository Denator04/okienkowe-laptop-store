package model;

import exceptions.InvalidDataException;
import exceptions.InvalidPriceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LaptopTest {
    private Laptop laptop;

    @BeforeEach
    void setUp() throws Exception {
        laptop = new Laptop("ThinkPad T480", "Lenovo", LaptopCondition.WORKING, 2018, 1199.0,
                16, "Intel i5", 85, "SN1");
    }

    @Test
    void constructorSetsAllFields() {
        assertEquals("ThinkPad T480", laptop.getModel());
        assertEquals("Lenovo", laptop.getBrand());
        assertEquals(LaptopCondition.WORKING, laptop.getCondition());
        assertEquals(2018, laptop.getYear());
        assertEquals(1199.0, laptop.getPrice());
        assertEquals(16, laptop.getRamGb());
        assertEquals("Intel i5", laptop.getProcessor());
        assertEquals(85, laptop.getBatteryHealth());
        assertEquals("SN1", laptop.getSerialNumber());
    }

    @Test
    @DisplayName("Ujemna cena w konstruktorze -> InvalidPriceException")
    void negativePriceThrows() {
        assertThrows(InvalidPriceException.class,
                () -> new Laptop("X", "Y", LaptopCondition.WORKING, 2020, -5));
    }

    @Test
    void emptyModelOrBrandThrows() {
        assertThrows(InvalidDataException.class,
                () -> new Laptop(" ", "Y", LaptopCondition.WORKING, 2020, 100));
        assertThrows(InvalidDataException.class,
                () -> new Laptop("X", null, LaptopCondition.WORKING, 2020, 100));
        assertThrows(InvalidDataException.class,
                () -> new Laptop("X", "Y", null, 2020, 100));
    }

    @Test
    void invalidRamOrBatteryThrows() {
        assertThrows(InvalidDataException.class,
                () -> new Laptop("X", "Y", LaptopCondition.WORKING, 2020, 100, -1, "c", 50, "s"));
        assertThrows(InvalidDataException.class,
                () -> new Laptop("X", "Y", LaptopCondition.WORKING, 2020, 100, 8, "c", 101, "s"));
    }

    @Test
    void setPriceValidates() throws Exception {
        laptop.setPrice(999.99);
        assertEquals(999.99, laptop.getPrice());
        assertThrows(InvalidPriceException.class, () -> laptop.setPrice(0));
        assertThrows(InvalidPriceException.class, () -> laptop.setPrice(Double.NaN));
        assertEquals(999.99, laptop.getPrice(), "po błędzie cena się nie zmienia");
    }

    @Test
    void setYearValidates() throws Exception {
        laptop.setYear(2015);
        assertEquals(2015, laptop.getYear());
        assertThrows(InvalidDataException.class, () -> laptop.setYear(1900));
        assertThrows(InvalidDataException.class, () -> laptop.setYear(3000));
    }

    @Test
    void setConditionValidates() throws Exception {
        laptop.setCondition(LaptopCondition.DAMAGED);
        assertEquals(LaptopCondition.DAMAGED, laptop.getCondition());
        assertThrows(InvalidDataException.class, () -> laptop.setCondition(null));
    }

    @Test
    void compareToUsesModelBrandYear() throws Exception {
        Laptop sameModelOtherBrand = new Laptop("ThinkPad T480", "Zzz", LaptopCondition.WORKING, 2018, 1);
        Laptop sameModelBrandNewer = new Laptop("ThinkPad T480", "Lenovo", LaptopCondition.WORKING, 2019, 1);
        Laptop otherModel = new Laptop("Aaa", "Lenovo", LaptopCondition.WORKING, 2018, 1);
        assertTrue(laptop.compareTo(sameModelOtherBrand) < 0);
        assertTrue(laptop.compareTo(sameModelBrandNewer) < 0);
        assertTrue(laptop.compareTo(otherModel) > 0);
    }

    @Test
    void equalsAndHashCodeConsistentWithCompareTo() throws Exception {
        Laptop copy = new Laptop("ThinkPad T480", "Lenovo", LaptopCondition.DAMAGED, 2018, 500);
        assertEquals(laptop, copy);
        assertEquals(laptop.hashCode(), copy.hashCode());
        assertEquals(laptop, laptop);
        assertNotEquals(laptop, "tekst");
    }

    @Test
    void matchesModelOrBrandIgnoringCase() {
        assertTrue(laptop.matches("think"));
        assertTrue(laptop.matches("LENOVO"));
        assertTrue(laptop.matches(""));
        assertTrue(laptop.matches(null));
        assertFalse(laptop.matches("apple"));
    }

    @Test
    void toStringContainsData() {
        String s = laptop.toString();
        assertTrue(s.contains("Lenovo"));
        assertTrue(s.contains("Sprawny"));
    }

    @Test
    void validateChecksObjectCreatedByReflection() throws Exception {
        laptop.validate();
        var price = Laptop.class.getDeclaredField("price");
        price.setAccessible(true);
        price.set(laptop, -1.0);
        assertThrows(InvalidPriceException.class, laptop::validate);
    }

    @Test
    void parseConditionAcceptsNameOrPolishText() {
        assertEquals(LaptopCondition.WORKING, LaptopCondition.parse("working"));
        assertEquals(LaptopCondition.IN_REPAIR, LaptopCondition.parse(" W naprawie "));
        assertNull(LaptopCondition.parse("???"));
        assertNull(LaptopCondition.parse(null));
    }

    @Test
    void conditionNamesArePolish() {
        assertEquals("Sprawny", LaptopCondition.WORKING.toString());
        assertEquals("Uszkodzony", LaptopCondition.DAMAGED.toString());
        assertEquals("W naprawie", LaptopCondition.IN_REPAIR.toString());
        assertEquals("W trakcie testów", LaptopCondition.IN_TESTING.toString());
        assertEquals("Zarezerwowany", LaptopCondition.RESERVED.toString());
    }
}
