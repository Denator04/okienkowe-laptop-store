package ui;

import facade.StoreFacade;
import model.Branch;
import model.LaptopCondition;
import dao.TestDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ClientPanelTest {
    private StoreFacade facade;
    private ClientPanel panel;
    private FakeMessages messages;

    @BeforeEach
    void setUp() throws Exception {
        facade = new StoreFacade(TestDatabase.clean());
        Branch b = facade.addBranch("Gdańsk", 5);
        facade.addLaptop(b, "ZenBook", "Asus", LaptopCondition.WORKING, 2021, 2000, 16, "R7", 90, "A");
        facade.addLaptop(b, "ROG", "Asus", LaptopCondition.DAMAGED, 2020, 2100, 16, "R7", 50, "B");
        panel = new ClientPanel(facade);
        messages = new FakeMessages();
        panel.setMessages(messages);
    }

    @Test
    void reserveWorkingLaptop() {
        panel.getLaptopTable().setRowSelectionInterval(0, 0);
        assertTrue(panel.reserve());
        assertEquals(LaptopCondition.RESERVED, panel.selectedLaptop().getCondition());
        assertEquals(1, messages.infos.size());

        assertFalse(panel.reserve());
        assertEquals("LaptopNotAvailableException", messages.lastErrorTitle);
    }

    @Test
    void reserveDamagedLaptopFails() {
        panel.getLaptopTable().setRowSelectionInterval(1, 1);
        assertFalse(panel.reserve());
        assertEquals("LaptopNotAvailableException", messages.lastErrorTitle);
    }

    @Test
    void reserveWithoutSelection() {
        assertFalse(panel.reserve());
        assertEquals(1, messages.errors.size());
    }

    @Test
    void requestContactIsVisibleForAdmin() throws Exception {
        panel.getLaptopTable().setRowSelectionInterval(0, 0);
        assertTrue(panel.requestContact("Ola", "ola@x.pl", "Czy można obejrzeć?"));
        assertEquals(1, facade.getContactRequests().size());
        assertFalse(panel.requestContact("", "", ""));
        assertEquals("InvalidDataException", messages.lastErrorTitle);
    }

    @Test
    void rateBranchUpdatesBranchTable() {
        assertTrue(panel.rateBranch(5, "Super"));
        assertTrue(panel.rateBranch(4, ""));
        assertEquals(2L, panel.getBranchTable().getValueAt(0, 5));
        assertEquals(String.format("%.2f", 4.5), panel.getBranchTable().getValueAt(0, 6));
        assertFalse(panel.rateBranch(7, ""));
        assertEquals("InvalidDataException", messages.lastErrorTitle);
    }
}
