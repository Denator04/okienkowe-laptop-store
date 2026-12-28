package ui;

import facade.StoreFacade;
import model.Branch;
import model.Laptop;
import model.LaptopCondition;
import model.StoreManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AdminPanelTest {
    private StoreFacade facade;
    private AdminPanel panel;
    private FakeMessages messages;
    private Branch krakow;

    @BeforeEach
    void setUp() throws Exception {
        facade = new StoreFacade(new StoreManager());
        krakow = facade.addBranch("Kraków", 2);
        facade.addLaptop(krakow, "MacBook Air", "Apple", LaptopCondition.WORKING, 2020, 2500, 8, "M1", 90, "A");
        panel = new AdminPanel(facade);
        messages = new FakeMessages();
        panel.setMessages(messages);
    }

    @Test
    void addBranchSelectsNewBranch() {
        assertTrue(panel.addBranch("Łódź", "3"));
        assertEquals("Łódź", panel.selectedBranch().getBranchName());
        assertEquals(2, panel.getBranchTable().getRowCount());
    }

    @Test
    void addBranchWithBadCapacityShowsError() {
        assertFalse(panel.addBranch("Łódź", "dużo"));
        assertEquals("InvalidDataException", messages.lastErrorTitle);
        assertFalse(panel.addBranch("Kraków", "3"));
        assertEquals("DuplicateBranchException", messages.lastErrorTitle);
    }

    @Test
    void removeBranchAfterConfirmation() {
        messages.confirmAnswer = false;
        assertFalse(panel.removeBranch());
        assertEquals(1, facade.getBranches().size());
        messages.confirmAnswer = true;
        assertTrue(panel.removeBranch());
        assertTrue(facade.getBranches().isEmpty());
        assertEquals(0, panel.getLaptopTable().getRowCount());
    }

    @Test
    void removeBranchWithoutSelection() {
        panel.getBranchTable().clearSelection();
        assertFalse(panel.removeBranch());
        assertEquals(1, messages.errors.size());
    }

    @Test
    void addLaptopAndFullBranch() {
        assertTrue(panel.addLaptop("Dell", "XPS 13", LaptopCondition.WORKING,
                "2021", "3200,50", "16", "i7", "90", "D1"));
        assertEquals(2, panel.getLaptopTable().getRowCount());
        assertEquals("XPS 13", panel.selectedLaptop().getModel());

        assertFalse(panel.addLaptop("HP", "Pavilion", LaptopCondition.WORKING,
                "2019", "900", "8", "i5", "60", "H1"));
        assertEquals("BranchFullException", messages.lastErrorTitle);
    }

    @Test
    void addLaptopWithNegativePriceShowsError() {
        assertFalse(panel.addLaptop("Dell", "XPS", LaptopCondition.WORKING,
                "2021", "-1", "16", "i7", "90", "D1"));
        assertEquals("InvalidPriceException", messages.lastErrorTitle);
    }

    @Test
    void removeLaptop() {
        assertFalse(panel.removeLaptop());
        panel.getLaptopTable().setRowSelectionInterval(0, 0);
        assertTrue(panel.removeLaptop());
        assertEquals(0, krakow.getLaptopCount());
    }

    @Test
    void changeConditionAndPrice() {
        panel.getLaptopTable().setRowSelectionInterval(0, 0);
        Laptop laptop = panel.selectedLaptop();
        assertTrue(panel.changeCondition(LaptopCondition.IN_REPAIR));
        assertEquals(LaptopCondition.IN_REPAIR, laptop.getCondition());
        assertTrue(panel.changePrice("1999.99"));
        assertEquals(1999.99, laptop.getPrice());
        assertFalse(panel.changePrice("0"));
        assertEquals("InvalidPriceException", messages.lastErrorTitle);
        assertSame(laptop, panel.selectedLaptop(), "zaznaczenie zostaje po odświeżeniu");
    }

    @Test
    void changeConditionWithoutSelectionShowsError() {
        assertFalse(panel.changeCondition(LaptopCondition.DAMAGED));
        assertEquals("LaptopNotFoundException", messages.lastErrorTitle);
    }

    @Test
    void contactButtonShowsNumberOfRequests() throws Exception {
        assertEquals("Prośby o kontakt (0)", panel.getContactButton().getText());
        facade.requestContact(krakow, krakow.getLaptopList().get(0), "Jan", "123", "?");
        panel.updateContactButton();
        assertEquals("Prośby o kontakt (1)", panel.getContactButton().getText());
    }
}
