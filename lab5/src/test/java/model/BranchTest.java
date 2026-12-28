package model;

import exceptions.BranchFullException;
import exceptions.DuplicateLaptopException;
import exceptions.InvalidDataException;
import exceptions.InvalidPriceException;
import exceptions.LaptopNotAvailableException;
import exceptions.LaptopNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BranchTest {
    private Branch branch;
    private Laptop mac;
    private Laptop dell;
    private Laptop hp;

    @BeforeEach
    void setUp() throws Exception {
        branch = new Branch("Kraków", 3);
        mac = new Laptop("MacBook Air", "Apple", LaptopCondition.WORKING, 2020, 2500);
        dell = new Laptop("Latitude", "Dell", LaptopCondition.DAMAGED, 2018, 900);
        hp = new Laptop("EliteBook", "HP", LaptopCondition.WORKING, 2019, 1500);
        branch.addLaptop(mac);
        branch.addLaptop(dell);
    }

    @Test
    void constructorValidates() {
        assertThrows(InvalidDataException.class, () -> new Branch("", 5));
        assertThrows(InvalidDataException.class, () -> new Branch(null, 5));
        assertThrows(InvalidDataException.class, () -> new Branch("X", 0));
    }

    @Test
    void addLaptopAddsToList() throws Exception {
        branch.addLaptop(hp);
        assertEquals(3, branch.getLaptopCount());
        assertTrue(branch.getLaptopList().contains(hp));
    }

    @Test
    void addDuplicateThrows() throws Exception {
        Laptop duplicate = new Laptop("MacBook Air", "Apple", LaptopCondition.DAMAGED, 2020, 100);
        assertThrows(DuplicateLaptopException.class, () -> branch.addLaptop(duplicate));
    }

    @Test
    void addToFullBranchThrows() throws Exception {
        branch.addLaptop(hp);
        assertTrue(branch.isFull());
        Laptop extra = new Laptop("Extra", "Acer", LaptopCondition.WORKING, 2020, 100);
        assertThrows(BranchFullException.class, () -> branch.addLaptop(extra));
    }

    @Test
    void removeLaptop() throws Exception {
        branch.removeLaptop(mac);
        assertFalse(branch.getLaptopList().contains(mac));
        assertThrows(LaptopNotFoundException.class, () -> branch.removeLaptop(mac));
    }

    @Test
    void laptopListIsReadOnly() {
        assertThrows(UnsupportedOperationException.class, () -> branch.getLaptopList().add(hp));
    }

    @Test
    void changeCondition() throws Exception {
        branch.changeCondition(dell, LaptopCondition.IN_REPAIR);
        assertEquals(LaptopCondition.IN_REPAIR, dell.getCondition());
        assertThrows(LaptopNotFoundException.class, () -> branch.changeCondition(hp, LaptopCondition.DAMAGED));
    }

    @Test
    void changePrice() throws Exception {
        branch.changePrice(mac, 2000);
        assertEquals(2000, mac.getPrice());
        assertThrows(InvalidPriceException.class, () -> branch.changePrice(mac, -1));
        assertThrows(LaptopNotFoundException.class, () -> branch.changePrice(hp, 10));
        assertThrows(LaptopNotFoundException.class, () -> branch.changePrice(null, 10));
    }

    @Test
    void reserveWorkingLaptop() throws Exception {
        branch.reserveLaptop(mac);
        assertEquals(LaptopCondition.RESERVED, mac.getCondition());

        assertThrows(LaptopNotAvailableException.class, () -> branch.reserveLaptop(mac));
    }

    @Test
    void reserveDamagedOrMissingLaptopThrows() {
        assertThrows(LaptopNotAvailableException.class, () -> branch.reserveLaptop(dell));
        assertThrows(LaptopNotFoundException.class, () -> branch.reserveLaptop(hp));
    }

    @Test
    void filterByTextAndCondition() {
        assertEquals(List.of(mac), branch.filter("apple", null));
        assertEquals(List.of(dell), branch.filter("", LaptopCondition.DAMAGED));
        assertEquals(2, branch.filter(null, null).size());
        assertTrue(branch.filter("mac", LaptopCondition.DAMAGED).isEmpty());
    }

    @Test
    void countByCondition() {
        assertEquals(1, branch.countByCondition(LaptopCondition.WORKING));
        assertEquals(0, branch.countByCondition(LaptopCondition.IN_REPAIR));
    }

    @Test
    void sorting() {
        assertEquals(List.of(dell, mac), branch.sortByName());
        assertEquals(List.of(dell, mac), branch.sortByPrice());
    }

    @Test
    void maxReturnsMostExpensive() throws Exception {
        assertSame(mac, branch.max());
        branch.addLaptop(hp);
        assertSame(mac, branch.max());
    }

    @Test
    void maxOnEmptyBranchThrows() throws Exception {
        Branch empty = new Branch("Pusty", 2);
        assertThrows(LaptopNotFoundException.class, empty::max);
    }

    @Test
    void valueAndLoad() {
        assertEquals(3400, branch.totalValue(), 0.001);
        assertEquals(66.67, branch.fillPercent(), 0.01);
        assertFalse(branch.isEmpty());
        assertFalse(branch.isFull());
    }

    @Test
    void relationIsBidirectional() throws Exception {
        assertSame(branch, mac.getBranch(), "addLaptop ustawia też laptop.branch");
        branch.clearLaptops();
        assertTrue(branch.isEmpty());
    }

    @Test
    void equalsByNameIgnoringCase() throws Exception {
        assertEquals(branch, new Branch("KRAKÓW", 10));
        assertEquals(branch.hashCode(), new Branch("kraków", 1).hashCode());
        assertNotEquals(branch, new Branch("Gdańsk", 3));
        assertNotEquals(branch, "Kraków");
    }

    @Test
    void ratingStatsAreTransientFields() {
        assertEquals(0, branch.getRatingCount());
        assertNull(branch.getRatingAverage());
        branch.setRatingStats(2, 4.5);
        assertEquals(2, branch.getRatingCount());
        assertEquals(4.5, branch.getRatingAverage());
    }

    @Test
    void gettersAndToString() {
        assertEquals("Kraków", branch.getBranchName());
        assertEquals(3, branch.getMaxCapacity());
        assertEquals("Kraków", branch.toString());
    }
}
