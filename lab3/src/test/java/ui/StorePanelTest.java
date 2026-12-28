package ui;

import facade.StoreFacade;
import model.Branch;
import model.LaptopCondition;
import model.StoreManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class StorePanelTest {
    private StoreFacade facade;
    private Branch krakow;
    private Branch warszawa;

    @BeforeEach
    void setUp() throws Exception {
        facade = new StoreFacade(new StoreManager());
        krakow = facade.addBranch("Kraków", 10);
        warszawa = facade.addBranch("Warszawa", 1);
        facade.addLaptop(krakow, "MacBook Air", "Apple", LaptopCondition.WORKING, 2020, 2500, 8, "M1", 90, "A");
        facade.addLaptop(krakow, "XPS 13", "Dell", LaptopCondition.DAMAGED, 2021, 3000, 16, "i7", 80, "B");
        facade.addLaptop(warszawa, "Yoga", "Lenovo", LaptopCondition.WORKING, 2020, 1500, 8, "R5", 70, "C");
    }

    @Test
    void firstBranchSelectedAndLaptopsShown() {
        StorePanel panel = new ClientPanel(facade);
        assertSame(krakow, panel.selectedBranch());
        assertEquals(2, panel.getLaptopTable().getRowCount());
    }

    @Test
    void selectingBranchShowsItsLaptops() {
        StorePanel panel = new AdminPanel(facade);
        panel.getBranchTable().selectItem(warszawa);
        assertEquals(1, panel.getLaptopTable().getRowCount());
        assertEquals("Lenovo", panel.getLaptopTable().getValueAt(0, 0));
    }

    @Test
    void filterTextAppliedOnEnter() {
        StorePanel panel = new ClientPanel(facade);
        panel.getFilterField().setText("dell");
        panel.getFilterField().postActionEvent();
        assertEquals(1, panel.getLaptopTable().getRowCount());
        assertEquals("Dell", panel.getLaptopTable().getValueAt(0, 0));
    }

    @Test
    void conditionComboFilters() {
        StorePanel panel = new ClientPanel(facade);
        panel.getConditionCombo().setSelectedItem(LaptopCondition.DAMAGED);
        assertEquals(1, panel.getLaptopTable().getRowCount());
        panel.getConditionCombo().setSelectedItem(StorePanel.ALL_CONDITIONS);
        assertEquals(2, panel.getLaptopTable().getRowCount());
    }

    @Test
    void sortButtonLogicKeepsSelection() {
        StorePanel panel = new AdminPanel(facade);
        panel.sortBranches();
        assertSame(warszawa, panel.getBranchTable().getTableModel().getRow(0));
        assertSame(krakow, panel.selectedBranch(), "zaznaczenie zostaje na tym samym oddziale");
    }

    @Test
    void refreshAllKeepsLaptopSelection() {
        StorePanel panel = new AdminPanel(facade);
        panel.getLaptopTable().setRowSelectionInterval(1, 1);
        var selected = panel.selectedLaptop();
        panel.refreshAll();
        assertSame(selected, panel.selectedLaptop());
    }

    @Test
    void sortByPriceCheckbox() {
        StorePanel panel = new ClientPanel(facade);
        assertEquals("Apple", panel.getLaptopTable().getValueAt(0, 0));
        panel.getSortByPriceBox().doClick();
        assertEquals("Apple", panel.getLaptopTable().getValueAt(0, 0));
        assertEquals("Dell", panel.getLaptopTable().getValueAt(1, 0));
    }

    @Test
    void mostExpensiveIsSelectedAndFiltersCleared() {
        StorePanel panel = new ClientPanel(facade);
        FakeMessages messages = new FakeMessages();
        panel.setMessages(messages);
        panel.getConditionCombo().setSelectedItem(LaptopCondition.WORKING);
        assertTrue(panel.showMostExpensive());
        assertEquals("XPS 13", panel.selectedLaptop().getModel());
        assertEquals(2, panel.getLaptopTable().getRowCount());
        assertTrue(messages.infos.get(0).contains("XPS 13"));
    }

    @Test
    void mostExpensiveInEmptyBranchShowsError() throws Exception {
        facade.addBranch("Pusty", 3);
        StorePanel panel = new ClientPanel(facade);
        FakeMessages messages = new FakeMessages();
        panel.setMessages(messages);
        panel.getBranchTable().selectItem(facade.getBranches().get(2));
        assertFalse(panel.showMostExpensive());
        assertEquals("LaptopNotFoundException", messages.lastErrorTitle);
    }

    @Test
    void emptyStoreHasNoSelection() {
        StorePanel panel = new ClientPanel(new StoreFacade(new StoreManager()));
        assertNull(panel.selectedBranch());
        assertNull(panel.selectedLaptop());
        assertEquals(0, panel.getLaptopTable().getRowCount());
    }
}
