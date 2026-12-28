package ui;

import facade.StoreFacade;
import model.Branch;
import model.Laptop;
import model.LaptopCondition;
import dao.TestDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class AdminPanelTest {
    private StoreFacade facade;
    private AdminPanel panel;
    private FakeMessages messages;
    private Branch krakow;

    @BeforeEach
    void setUp() throws Exception {
        facade = new StoreFacade(TestDatabase.clean());
        krakow = facade.addBranch("Kraków", 2);
        facade.addLaptop(krakow, "MacBook Air", "Apple", LaptopCondition.WORKING, 2020, 2500, 8, "M1", 90, "A");
        panel = new AdminPanel(facade);
        messages = new FakeMessages();
        panel.setMessages(messages);
    }

    @Test
    void addBranchSelectsNewBranch() throws Exception {
        assertTrue(panel.addBranch("Łódź", "3"));
        assertEquals("Łódź", panel.selectedBranch().getBranchName());
        assertEquals(2, panel.getBranchTable().getRowCount());
    }

    @Test
    void addBranchWithBadCapacityShowsError() throws Exception {
        assertFalse(panel.addBranch("Łódź", "dużo"));
        assertEquals("InvalidDataException", messages.lastErrorTitle);
        assertFalse(panel.addBranch("Kraków", "3"));
        assertEquals("DuplicateBranchException", messages.lastErrorTitle);
    }

    @Test
    void removeBranchAfterConfirmation() throws Exception {
        messages.confirmAnswer = false;
        assertFalse(panel.removeBranch());
        assertEquals(1, facade.getBranches().size());
        messages.confirmAnswer = true;
        assertTrue(panel.removeBranch());
        assertTrue(facade.getBranches().isEmpty());
        assertEquals(0, panel.getLaptopTable().getRowCount());
    }

    @Test
    void removeBranchWithoutSelection() throws Exception {
        panel.getBranchTable().clearSelection();
        assertFalse(panel.removeBranch());
        assertEquals(1, messages.errors.size());
    }

    @Test
    void addLaptopAndFullBranch() throws Exception {
        assertTrue(panel.addLaptop("Dell", "XPS 13", LaptopCondition.WORKING,
                "2021", "3200,50", "16", "i7", "90", "D1"));
        assertEquals(2, panel.getLaptopTable().getRowCount());
        assertEquals("XPS 13", panel.selectedLaptop().getModel());

        assertFalse(panel.addLaptop("HP", "Pavilion", LaptopCondition.WORKING,
                "2019", "900", "8", "i5", "60", "H1"));
        assertEquals("BranchFullException", messages.lastErrorTitle);
    }

    @Test
    void addLaptopWithNegativePriceShowsError() throws Exception {
        assertFalse(panel.addLaptop("Dell", "XPS", LaptopCondition.WORKING,
                "2021", "-1", "16", "i7", "90", "D1"));
        assertEquals("InvalidPriceException", messages.lastErrorTitle);
    }

    @Test
    void removeLaptop() throws Exception {
        assertFalse(panel.removeLaptop());
        panel.getLaptopTable().setRowSelectionInterval(0, 0);
        assertTrue(panel.removeLaptop());
        assertTrue(facade.getLaptops(krakow).isEmpty());
    }

    @Test
    void changeConditionAndPrice() throws Exception {
        panel.getLaptopTable().setRowSelectionInterval(0, 0);
        Laptop laptop = panel.selectedLaptop();
        assertTrue(panel.changeCondition(LaptopCondition.IN_REPAIR));
        assertEquals(LaptopCondition.IN_REPAIR, panel.selectedLaptop().getCondition(), "nowy odczyt z bazy");
        assertTrue(panel.changePrice("1999.99"));
        assertEquals(1999.99, facade.getLaptops(krakow).get(0).getPrice());
        assertFalse(panel.changePrice("0"));
        assertEquals("InvalidPriceException", messages.lastErrorTitle);
        assertEquals(laptop, panel.selectedLaptop(), "zaznaczenie zostaje po odświeżeniu");
    }

    @Test
    void changeConditionWithoutSelectionShowsError() throws Exception {
        assertFalse(panel.changeCondition(LaptopCondition.DAMAGED));
        assertEquals("LaptopNotFoundException", messages.lastErrorTitle);
    }

    @Test
    void contactButtonShowsNumberOfRequests() throws Exception {
        assertEquals("Prośby o kontakt (0)", panel.getContactButton().getText());
        facade.requestContact(krakow, facade.getLaptops(krakow).get(0), "Jan", "123", "?");
        panel.updateContactButton();
        assertEquals("Prośby o kontakt (1)", panel.getContactButton().getText());
    }

    @Test
    void saveAndLoadBinary(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("stan.bin");
        assertTrue(panel.saveBinary(file));
        assertTrue(panel.addBranch("Łódź", "3"));
        assertEquals(2, panel.getBranchTable().getRowCount());
        assertTrue(panel.loadBinary(file));
        assertEquals(1, panel.getBranchTable().getRowCount(), "stan sprzed dodania Łodzi");
        assertEquals("Kraków", panel.selectedBranch().getBranchName());
        assertEquals(1, panel.getLaptopTable().getRowCount());
        assertFalse(panel.loadBinary(dir.resolve("nie_ma.bin")));
        assertEquals("DataFileException", messages.lastErrorTitle);
    }

    @Test
    void importCsvReplacesLaptopsOfSelectedBranch(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("import.csv");
        Files.writeString(file, "marka,model,stan,rok,cena,ram_gb,procesor,bateria,nr_seryjny\n"
                + "Dell,\"XPS 13, 2021\",WORKING,2021,3200,16,i7,90,D1\n"
                + "HP,Pavilion,Uszkodzony,2019,900,8,i5,60,H1\n");
        assertTrue(panel.importCsv(file));
        assertEquals(2, panel.getLaptopTable().getRowCount());
        assertEquals("Dell", panel.getLaptopTable().getValueAt(0, 0));
        assertEquals("XPS 13, 2021", panel.getLaptopTable().getValueAt(0, 1));
        assertEquals(2, panel.selectedBranch().getLaptopCount());
    }
}
