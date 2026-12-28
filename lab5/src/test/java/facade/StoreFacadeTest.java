package facade;

import dao.TestDatabase;
import exceptions.AuthenticationException;
import exceptions.BranchFullException;
import exceptions.BranchNotFoundException;
import exceptions.DuplicateBranchException;
import exceptions.InvalidDataException;
import exceptions.InvalidPriceException;
import exceptions.LaptopNotAvailableException;
import exceptions.LaptopNotFoundException;
import model.Branch;
import model.ConditionStat;
import model.ContactRequest;
import model.Laptop;
import model.LaptopCondition;
import model.Rating;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class StoreFacadeTest {
    private StoreFacade facade;
    private Branch branch;
    private Laptop laptop;

    @BeforeEach
    void setUp() throws Exception {
        facade = new StoreFacade(TestDatabase.clean());
        branch = facade.addBranch("Gdańsk", 3);
        laptop = facade.addLaptop(branch, "ZenBook", "Asus", LaptopCondition.WORKING,
                2021, 2000, 16, "Ryzen 7", 90, "AS1");
    }

    private Laptop reload(Laptop l) throws Exception {
        for (Laptop x : facade.getLaptops(branch)) {
            if (x.getId().equals(l.getId())) {
                return x;
            }
        }
        return null;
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
    void dataIsStoredInDatabase() throws Exception {
        assertNotNull(branch.getId(), "baza nadała klucz główny");
        assertNotNull(laptop.getId());
        Branch fromDb = facade.getBranches().get(0);
        assertEquals(branch, fromDb);
        assertNotSame(branch, fromDb, "nowy obiekt odczytany z bazy");
        assertEquals(1, fromDb.getLaptopCount());
        assertEquals("ZenBook", fromDb.getLaptopList().get(0).getModel());
    }

    @Test
    void readOperations() throws Exception {
        assertEquals(1, facade.getBranches().size());
        assertEquals(1, facade.getLaptops(branch).size());
        assertTrue(facade.getLaptops(null).isEmpty());
        assertEquals(1, facade.filterLaptops(branch, "asus", LaptopCondition.WORKING).size());
        assertEquals(1, facade.filterLaptops(branch, "ZEN", null).size());
        assertTrue(facade.filterLaptops(branch, "dell", null).isEmpty());
        assertTrue(facade.filterLaptops(branch, "", LaptopCondition.DAMAGED).isEmpty());
        assertTrue(facade.filterLaptops(null, "", null).isEmpty());
    }

    @Test
    void filterSortedByPriceAndMostExpensive() throws Exception {
        Laptop cheap = facade.addLaptop(branch, "Aspire", "Acer", LaptopCondition.WORKING,
                2020, 900, 8, "i5", 70, "AC1");
        assertEquals(List.of(cheap, laptop), facade.filterLaptops(branch, "", null, true));
        assertEquals(List.of(laptop, cheap), facade.filterLaptops(branch, "", null, false));
        assertEquals(laptop, facade.mostExpensive(branch));
        assertThrows(BranchNotFoundException.class, () -> facade.mostExpensive(null));
        Branch empty = facade.addBranch("Pusty", 2);
        assertThrows(LaptopNotFoundException.class, () -> facade.mostExpensive(empty));
    }

    @Test
    void sortBranchesByLoadInDatabase() throws Exception {
        Branch empty = facade.addBranch("Pusty", 5);
        Branch full = facade.addBranch("Pełny", 1);
        facade.addLaptop(full, "XPS", "Dell", LaptopCondition.WORKING, 2021, 3000, 16, "i7", 90, "D");
        assertEquals(List.of(branch, empty, full), facade.getBranches(), "domyślnie wg id");
        facade.sortBranchesByLoad();
        assertEquals(List.of(full, branch, empty), facade.getBranches());
    }

    @Test
    void duplicateBranchIgnoresCase() {
        assertThrows(DuplicateBranchException.class, () -> facade.addBranch("gdańsk", 3));
        assertThrows(InvalidDataException.class, () -> facade.addBranch("", 3));
    }

    @Test
    void removeBranchWithLaptopsRatingsAndRequests() throws Exception {
        facade.rateBranch(branch, 5, "super");
        facade.requestContact(branch, laptop, "Jan", "123", "?");
        facade.removeBranch(branch);
        assertTrue(facade.getBranches().isEmpty());
        assertTrue(facade.getContactRequests().isEmpty());
        assertThrows(BranchNotFoundException.class, () -> facade.removeBranch(branch));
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
    void fullBranchRollsBack() throws Exception {
        facade.addLaptop(branch, "A1", "Acer", LaptopCondition.WORKING, 2020, 100, 8, "c", 50, "1");
        facade.addLaptop(branch, "A2", "Acer", LaptopCondition.WORKING, 2020, 100, 8, "c", 50, "2");
        assertThrows(BranchFullException.class, () -> facade.addLaptop(branch, "A3", "Acer",
                LaptopCondition.WORKING, 2020, 100, 8, "c", 50, "3"));
        assertEquals(3, facade.getLaptops(branch).size(), "transakcja wycofana – nic nie dopisano");
    }

    @Test
    void adminEditingIsSavedInDatabase() throws Exception {
        facade.changeCondition(branch, laptop, LaptopCondition.IN_REPAIR);
        assertEquals(LaptopCondition.IN_REPAIR, reload(laptop).getCondition());
        facade.changePrice(branch, laptop, 1500);
        assertEquals(1500, reload(laptop).getPrice());
        assertThrows(InvalidPriceException.class, () -> facade.changePrice(branch, laptop, 0));
        assertEquals(1500, reload(laptop).getPrice(), "rollback – cena bez zmian");
        facade.removeLaptop(branch, laptop);
        assertTrue(facade.getLaptops(branch).isEmpty());
        assertThrows(LaptopNotFoundException.class, () -> facade.removeLaptop(branch, laptop));
    }

    @Test
    void laptopFromOtherBranchIsRejected() throws Exception {
        Branch other = facade.addBranch("Inny", 2);
        assertThrows(LaptopNotFoundException.class, () -> facade.changePrice(other, laptop, 10));
        assertThrows(LaptopNotFoundException.class, () -> facade.changeCondition(branch, null,
                LaptopCondition.DAMAGED));
    }

    @Test
    void reserveLaptop() throws Exception {
        facade.reserveLaptop(branch, laptop);
        assertEquals(LaptopCondition.RESERVED, reload(laptop).getCondition());
        assertThrows(LaptopNotAvailableException.class, () -> facade.reserveLaptop(branch, laptop));
    }

    @Test
    void contactRequestFlow() throws Exception {
        ContactRequest r = facade.requestContact(branch, laptop, " Jan ", "jan@x.pl", "Czy jest gwarancja?");
        assertEquals("Jan", r.getCustomer());
        assertEquals(1, facade.countContactRequests());
        ContactRequest fromDb = facade.getContactRequests().get(0);
        assertEquals("Gdańsk", fromDb.getBranchName());
        assertEquals("ZenBook", fromDb.getLaptop().getModel());
        facade.closeContactRequest(fromDb);
        facade.closeContactRequest(null);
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
        assertEquals("", r.getMessage());
    }

    @Test
    void ratingsCountAndAverageInBranchTable() throws Exception {
        facade.rateBranch(branch, 5, "Świetnie");
        facade.rateBranch(branch, 2, null);
        Branch fromDb = facade.getBranches().get(0);
        assertEquals(2, fromDb.getRatingCount());
        assertEquals(3.5, fromDb.getRatingAverage(), 0.001);

        List<Rating> ratings = facade.getRatings(branch);
        assertEquals(2, ratings.size());
        assertTrue(ratings.stream().anyMatch(r -> r.getComment().isEmpty()), "null -> pusty napis");

        Branch noRatings = facade.addBranch("Bez ocen", 2);
        Branch fromDb2 = facade.getBranches().get(1);
        assertEquals(noRatings, fromDb2);
        assertEquals(0, fromDb2.getRatingCount());
        assertNull(fromDb2.getRatingAverage());
    }

    @Test
    void ratingOutOfScaleIsRejected() {
        assertThrows(InvalidDataException.class, () -> facade.rateBranch(branch, 6, ""));
        assertThrows(InvalidDataException.class, () -> facade.rateBranch(branch, -1, ""));
        assertThrows(BranchNotFoundException.class, () -> facade.rateBranch(null, 3, ""));
    }

    @Test
    void conditionStatsWithCriteriaGroupBy() throws Exception {
        facade.addLaptop(branch, "Aspire", "Acer", LaptopCondition.WORKING, 2020, 1000, 8, "i5", 70, "A");
        facade.addLaptop(branch, "ROG", "Asus", LaptopCondition.DAMAGED, 2020, 500, 16, "R7", 50, "R");
        List<ConditionStat> stats = facade.conditionStats(branch);
        assertEquals(2, stats.size());
        ConditionStat working = stats.get(0);
        assertEquals(LaptopCondition.WORKING, working.condition());
        assertEquals(2, working.count());
        assertEquals(1500, working.averagePrice(), 0.001);
        assertEquals(new ConditionStat(LaptopCondition.DAMAGED, 1, 500), stats.get(1));
        assertTrue(facade.conditionStats(null).isEmpty());
    }
}
