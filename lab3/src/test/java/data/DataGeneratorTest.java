package data;

import model.Branch;
import model.StoreManager;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DataGeneratorTest {
    @Test
    void isSingleton() {
        assertSame(DataGenerator.getInstance(), DataGenerator.getInstance());
    }

    @Test
    void generatesSeveralBranchesAndManyLaptops() throws Exception {
        StoreManager manager = DataGenerator.getInstance().createStoreManager();
        assertTrue(manager.getBranches().size() >= 3);
        int laptops = 0;
        for (Branch b : manager.getBranches()) {
            laptops += b.getLaptopCount();
        }
        assertTrue(laptops >= 10, "kilkanaście laptopów");
        assertFalse(manager.findEmpty().isEmpty(), "jest też pusty oddział");
    }
}
