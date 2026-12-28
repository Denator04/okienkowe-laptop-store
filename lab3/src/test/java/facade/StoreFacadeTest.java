package facade;

import exceptions.AuthenticationException;
import exceptions.BranchNotFoundException;
import exceptions.InvalidDataException;
import exceptions.InvalidPriceException;
import exceptions.LaptopNotFoundException;
import model.Branch;
import model.ContactRequest;
import model.Laptop;
import model.LaptopCondition;
import model.StoreManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class StoreFacadeTest {
    private StoreFacade facade;
    private Branch branch;
    private Laptop laptop;

    @BeforeEach
    void setUp() throws Exception {
        facade = new StoreFacade(new StoreManager());
        branch = facade.addBranch("Gdańsk", 3);
        laptop = facade.addLaptop(branch, "ZenBook", "Asus", LaptopCondition.WORKING,
                2021, 2000, 16, "Ryzen 7", 90, "AS1");
    }

    @Test
    void loginReturnsRole() throws Exception {
        assertEquals(Role.ADMIN, facade.login("admin", "admin"));
        assertEquals(Role.CLIENT, facade.login("klient", "klient"));
        assertEquals("Administrator", Role.ADMIN.toString());
        assertEquals("Klient", Role.CLIENT.toString());
    }

    @Test
    void wrongLoginThrows() {
        assertThrows(AuthenticationException.class, () -> facade.login("admin", "zle"));
        assertThrows(AuthenticationException.class, () -> facade.login("nikt", "admin"));
        assertThrows(AuthenticationException.class, () -> facade.login(null, null));
    }

    @Test
    void readOperations() {
        assertEquals(1, facade.getBranches().size());
        assertEquals(1, facade.getLaptops(branch).size());
        assertTrue(facade.getLaptops(null).isEmpty());
        assertEquals(1, facade.filterLaptops(branch, "asus", LaptopCondition.WORKING).size());
        assertTrue(facade.filterLaptops(null, "", null).isEmpty());
    }

    @Test
    void filterSortedByPriceAndMostExpensive() throws Exception {
        Laptop cheap = facade.addLaptop(branch, "Aspire", "Acer", LaptopCondition.WORKING,
                2020, 900, 8, "i5", 70, "AC1");
        assertEquals(java.util.List.of(cheap, laptop), facade.filterLaptops(branch, "", null, true));
        assertEquals(java.util.List.of(laptop, cheap), facade.filterLaptops(branch, "", null, false));
        assertSame(laptop, facade.mostExpensive(branch));
        assertThrows(BranchNotFoundException.class, () -> facade.mostExpensive(null));
    }

    @Test
    void sortBranches() throws Exception {
        Branch empty = facade.addBranch("Pusty", 5);
        facade.sortBranchesByLoad();
        assertSame(branch, facade.getBranches().get(0));
        assertSame(empty, facade.getBranches().get(1));
    }

    @Test
    void removeBranch() throws Exception {
        facade.removeBranch(branch);
        assertTrue(facade.getBranches().isEmpty());
    }

    @Test
    void addLaptopWithoutBranchThrows() {
        assertThrows(BranchNotFoundException.class, () -> facade.addLaptop(null, "A", "B",
                LaptopCondition.WORKING, 2020, 100, 8, "c", 50, "s"));
    }

    @Test
    void addLaptopWithBadPriceThrows() {
        assertThrows(InvalidPriceException.class, () -> facade.addLaptop(branch, "A", "B",
                LaptopCondition.WORKING, 2020, -100, 8, "c", 50, "s"));
    }

    @Test
    void adminEditing() throws Exception {
        facade.changeCondition(branch, laptop, LaptopCondition.IN_REPAIR);
        assertEquals(LaptopCondition.IN_REPAIR, laptop.getCondition());
        facade.changePrice(branch, laptop, 1500);
        assertEquals(1500, laptop.getPrice());
        facade.removeLaptop(branch, laptop);
        assertTrue(facade.getLaptops(branch).isEmpty());
    }

    @Test
    void reserveLaptop() throws Exception {
        facade.reserveLaptop(branch, laptop);
        assertEquals(LaptopCondition.RESERVED, laptop.getCondition());
    }

    @Test
    void contactRequestFlow() throws Exception {
        ContactRequest r = facade.requestContact(branch, laptop, " Jan ", "jan@x.pl", "Czy jest gwarancja?");
        assertEquals("Jan", r.customer());
        assertEquals("Gdańsk", r.branchName());
        assertEquals(1, facade.getContactRequests().size());
        facade.closeContactRequest(r);
        assertTrue(facade.getContactRequests().isEmpty());
    }

    @Test
    void contactRequestValidation() throws Exception {
        assertThrows(InvalidDataException.class,
                () -> facade.requestContact(branch, laptop, "", "123", "x"));
        assertThrows(InvalidDataException.class,
                () -> facade.requestContact(branch, laptop, "Jan", null, "x"));
        assertThrows(LaptopNotFoundException.class,
                () -> facade.requestContact(branch, null, "Jan", "1", "x"));
        ContactRequest r = facade.requestContact(branch, laptop, "Jan", "1", null);
        assertEquals("", r.message());
    }
}
