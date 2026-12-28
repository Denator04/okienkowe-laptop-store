package facade;

import dao.TestDatabase;
import exceptions.BranchFullException;
import exceptions.DataFileException;
import model.Branch;
import model.Laptop;
import model.LaptopCondition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FileOperationsTest {
    @TempDir
    Path dir;

    private StoreFacade facade;
    private Branch krakow;

    @BeforeEach
    void setUp() throws Exception {
        facade = new StoreFacade(TestDatabase.clean());
        krakow = facade.addBranch("Kraków", 3);
        facade.addLaptop(krakow, "ThinkPad, T480", "Lenovo", LaptopCondition.WORKING, 2018, 1199, 16, "i5", 85, "P1");
        facade.addLaptop(krakow, "Air", "Apple", LaptopCondition.DAMAGED, 2020, 2500, 8, "M1", 90, "A1");
        facade.addBranch("Pusty", 2);
        facade.rateBranch(krakow, 4, "ok");
    }

    @Test
    void binarySaveAndLoadReplacesDatabase() throws Exception {
        Path file = dir.resolve("stan.bin");
        assertEquals(2, facade.saveBinary(file));

        facade.addBranch("Dopisany po zapisie", 5);
        facade.removeBranch(krakow);
        assertEquals(2, facade.getBranches().size());

        assertEquals(2, facade.loadBinary(file));
        List<Branch> branches = facade.getBranches();
        assertEquals(List.of("Kraków", "Pusty"), branches.stream().map(Branch::getBranchName).toList());
        assertEquals(2, branches.get(0).getLaptopCount());
        assertNotNull(branches.get(0).getLaptopList().get(0).getId(), "laptopy znowu w bazie");
        assertEquals(0, branches.get(0).getRatingCount(), "oceny nie są częścią zapisu");
    }

    @Test
    void loadingBadFileKeepsDatabase() throws Exception {
        Path bad = dir.resolve("zly.bin");
        Files.writeString(bad, "xxx");
        assertThrows(DataFileException.class, () -> facade.loadBinary(bad));
        assertEquals(2, facade.getBranches().size());
    }

    @Test
    void csvExportFromDatabaseAndImport() throws Exception {
        Path file = dir.resolve("krakow.csv");
        assertEquals(2, facade.exportCsv(krakow, file));
        List<String> lines = Files.readAllLines(file);
        assertEquals(3, lines.size());
        assertTrue(lines.get(1).startsWith("Apple,Air,DAMAGED,2020,2500.0"), "HQL: order by marka");
        assertTrue(lines.get(2).contains("\"ThinkPad, T480\""), "przecinek w nazwie -> cudzysłowy");

        Branch empty = facade.getBranches().get(1);
        assertEquals(2, facade.importCsv(empty, file));
        assertEquals(2, facade.getLaptops(empty).size());
        assertEquals(2, facade.getLaptops(krakow).size(), "eksport nie zmienia źródła");

        assertEquals(2, facade.importCsv(krakow, file), "import zastępuje laptopy, nie dubluje");
        assertEquals(2, facade.getLaptops(krakow).size());
    }

    @Test
    void csvImportIsTransactional() throws Exception {
        Path file = dir.resolve("za_duzo.csv");
        Files.writeString(file, "marka,model,stan,rok,cena,ram_gb,procesor,bateria,nr_seryjny\n"
                + "A,1,WORKING,2020,100,8,x,50,s\nA,2,WORKING,2020,100,8,x,50,s\nA,3,WORKING,2020,100,8,x,50,s\n");
        Branch small = facade.getBranches().get(1);
        assertThrows(BranchFullException.class, () -> facade.importCsv(small, file));
        assertEquals(0, facade.getLaptops(small).size(), "rollback – nic nie dopisano");

        Path invalid = dir.resolve("zla_cena.csv");
        Files.writeString(invalid, "marka,model,stan,rok,cena,ram_gb,procesor,bateria,nr_seryjny\n"
                + "A,1,WORKING,2020,-5,8,x,50,s\n");
        DataFileException e = assertThrows(DataFileException.class, () -> facade.importCsv(krakow, invalid));
        assertTrue(e.getMessage().contains("Wiersz 2"));
        List<Laptop> still = facade.getLaptops(krakow);
        assertEquals(2, still.size(), "stare laptopy zostały");
    }
}
