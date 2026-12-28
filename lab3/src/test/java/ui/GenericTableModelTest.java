package ui;

import model.Branch;
import model.Laptop;
import model.LaptopCondition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GenericTableModelTest {
    private List<Laptop> rows;
    private GenericTableModel<Laptop> model;

    @BeforeEach
    void setUp() throws Exception {
        rows = new ArrayList<>();
        rows.add(new Laptop("MacBook", "Apple", LaptopCondition.WORKING, 2020, 2500, 8, "M1", 90, "S1"));
        model = new GenericTableModel<>(TableColumns.laptops(), rows);
    }

    @Test
    void dimensionsAndHeaders() {
        assertEquals(1, model.getRowCount());
        assertEquals(9, model.getColumnCount());
        assertEquals("Marka", model.getColumnName(0));
        assertEquals(Integer.class, model.getColumnClass(3));
    }

    @Test
    void valuesComeFromGetters() {
        assertEquals("Apple", model.getValueAt(0, 0));
        assertEquals("Sprawny", model.getValueAt(0, 2));
        assertEquals(2020, model.getValueAt(0, 3));
        assertEquals("90%", model.getValueAt(0, 7));
    }

    @Test
    void modelKeepsReferenceToList() throws Exception {
        rows.add(new Laptop("XPS", "Dell", LaptopCondition.DAMAGED, 2021, 3000));
        model.refresh();
        assertEquals(2, model.getRowCount(), "model widzi zmiany w tej samej liście");
    }

    @Test
    void getRowAndIndexOf() {
        assertSame(rows.get(0), model.getRow(0));
        assertNull(model.getRow(5));
        assertNull(model.getRow(-1));
        assertEquals(0, model.indexOf(rows.get(0)));
    }

    @Test
    void setRowsReplacesData() {
        model.setRows(List.of());
        assertEquals(0, model.getRowCount());
    }

    @Test
    void sameModelWorksForBranches() throws Exception {
        Branch b = new Branch("Kraków", 4);
        b.addLaptop(rows.get(0));
        GenericTableModel<Branch> branchModel = new GenericTableModel<>(TableColumns.branches(), List.of(b));
        assertEquals("Kraków", branchModel.getValueAt(0, 0));
        assertEquals(1, branchModel.getValueAt(0, 1));
        assertEquals(String.format("%.1f%%", 25.0), branchModel.getValueAt(0, 3));
    }

    @Test
    void contactRequestColumns() {
        var r = new model.ContactRequest("Jan", "123", "Kraków", rows.get(0), "Hej",
                java.time.LocalDateTime.of(2026, 1, 2, 3, 4));
        GenericTableModel<model.ContactRequest> m =
                new GenericTableModel<>(TableColumns.contactRequests(), List.of(r));
        assertEquals("2026-01-02 03:04", m.getValueAt(0, 0));
        assertEquals("Apple MacBook", m.getValueAt(0, 4));
    }
}
