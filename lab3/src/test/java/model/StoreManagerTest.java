package model;

import exceptions.BranchFullException;
import exceptions.BranchNotFoundException;
import exceptions.DuplicateBranchException;
import exceptions.LaptopNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class StoreManagerTest {
    private StoreManager manager;
    private Branch krakow;
    private Branch warszawa;
    private Laptop mac;

    @BeforeEach
    void setUp() throws Exception {
        manager = new StoreManager();
        krakow = manager.addBranch("Kraków", 4);
        warszawa = manager.addBranch("Warszawa", 1);
        mac = new Laptop("MacBook", "Apple", LaptopCondition.WORKING, 2020, 3000);
        krakow.addLaptop(mac);
    }

    @Test
    void addDuplicateBranchThrows() {
        assertThrows(DuplicateBranchException.class, () -> manager.addBranch("kraków", 3));
    }

    @Test
    void getAndRemoveBranch() throws Exception {
        assertSame(krakow, manager.getBranch("Kraków"));
        manager.removeBranch(krakow);
        assertThrows(BranchNotFoundException.class, () -> manager.getBranch("Kraków"));
        assertThrows(BranchNotFoundException.class, () -> manager.removeBranch(krakow));
    }

    @Test
    void sortBranchesByLoadSortsSameListInstance() throws Exception {
        List<Branch> view = manager.getBranches();
        warszawa.addLaptop(new Laptop("XPS", "Dell", LaptopCondition.WORKING, 2021, 3000));
        manager.sortBranchesByLoad();
        assertSame(warszawa, view.get(0), "ta sama referencja widzi nową kolejność");
        assertSame(krakow, view.get(1));
    }

    @Test
    void findEmpty() {
        assertEquals(List.of(warszawa), manager.findEmpty());
    }

    @Test
    void transferLaptop() throws Exception {
        manager.transferLaptop(mac, krakow, warszawa);
        assertTrue(warszawa.getLaptopList().contains(mac));
        assertFalse(krakow.getLaptopList().contains(mac));
        assertThrows(LaptopNotFoundException.class, () -> manager.transferLaptop(mac, krakow, warszawa));
        assertThrows(BranchFullException.class, () -> {
            Laptop other = new Laptop("Other", "Acer", LaptopCondition.WORKING, 2020, 100);
            krakow.addLaptop(other);
            manager.transferLaptop(other, krakow, warszawa);
        });
    }

    @Test
    void totalValue() {
        assertEquals(3000, manager.totalValue(), 0.001);
    }

    @Test
    void contactRequests() {
        ContactRequest r = new ContactRequest("Jan", "123", "Kraków", mac, "?", LocalDateTime.now());
        manager.addContactRequest(r);
        assertEquals(List.of(r), manager.getContactRequests());
        manager.removeContactRequest(r);
        assertTrue(manager.getContactRequests().isEmpty());
    }
}
