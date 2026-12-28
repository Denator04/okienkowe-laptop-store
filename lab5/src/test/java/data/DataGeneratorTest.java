package data;

import dao.TestDatabase;
import facade.StoreFacade;
import model.Branch;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DataGeneratorTest {
    @Test
    void isSingleton() {
        assertSame(DataGenerator.getInstance(), DataGenerator.getInstance());
    }

    @Test
    void generatesSeveralBranchesAndManyLaptops() throws Exception {
        List<Branch> branches = DataGenerator.getInstance().createBranches();
        assertTrue(branches.size() >= 3);
        int laptops = 0;
        boolean anyEmpty = false;
        for (Branch b : branches) {
            laptops += b.getLaptopCount();
            anyEmpty |= b.isEmpty();
        }
        assertTrue(laptops >= 10, "kilkanaście laptopów");
        assertTrue(anyEmpty, "jest też pusty oddział");
        assertFalse(DataGenerator.getInstance().createRatings(branches).isEmpty());
    }

    @Test
    void seedOnlyIntoEmptyDatabase() throws Exception {
        StoreFacade facade = new StoreFacade(TestDatabase.clean());
        assertTrue(facade.seedIfEmpty(DataGenerator.getInstance()));
        int count = facade.getBranches().size();
        assertFalse(facade.seedIfEmpty(DataGenerator.getInstance()), "drugi raz nic nie dopisuje");
        assertEquals(count, facade.getBranches().size());
        assertEquals(3, facade.getBranches().get(0).getRatingCount(), "Kraków ma 3 oceny");
    }
}
