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
        assertEquals(7, branchModel.getColumnCount());
        assertEquals("–", branchModel.getValueAt(0, 6), "brak ocen");
    }

    @Test
    void contactRequestColumns() throws Exception {
        new Branch("Kraków", 4).addLaptop(rows.get(0));
        var r = new model.ContactRequest("Jan", "123", rows.get(0), "Hej",
                java.time.LocalDateTime.of(2026, 1, 2, 3, 4));
        GenericTableModel<model.ContactRequest> m =
                new GenericTableModel<>(TableColumns.contactRequests(), List.of(r));
        assertEquals("2026-01-02 03:04", m.getValueAt(0, 0));
        assertEquals("Kraków", m.getValueAt(0, 3));
        assertEquals("Apple MacBook", m.getValueAt(0, 4));
    }

    @Test
    void ratingAndStatsColumns() throws Exception {
        var rating = new model.Rating(4, new Branch("X", 1), java.time.LocalDateTime.of(2026, 5, 6, 7, 8), null);
        var ratingModel = new GenericTableModel<>(TableColumns.ratings(), List.of(rating));
        assertEquals("2026-05-06 07:08", ratingModel.getValueAt(0, 0));
        assertEquals(4, ratingModel.getValueAt(0, 1));
        assertEquals("", ratingModel.getValueAt(0, 2));

        var stat = new model.ConditionStat(LaptopCondition.WORKING, 3, 1500);
        var statModel = new GenericTableModel<>(TableColumns.conditionStats(), List.of(stat));
        assertEquals("Sprawny", statModel.getValueAt(0, 0));
        assertEquals(3L, statModel.getValueAt(0, 1));
        assertEquals(String.format("%.2f", 1500.0), statModel.getValueAt(0, 2));
    }
}
