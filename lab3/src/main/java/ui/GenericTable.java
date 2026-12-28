package ui;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import java.util.List;

public class GenericTable<T> extends JTable {
    private final GenericTableModel<T> tableModel;

    public GenericTable(List<Column<T>> columns, List<T> rows) {
        this.tableModel = new GenericTableModel<>(columns, rows);
        setModel(tableModel);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFillsViewportHeight(true);
        getTableHeader().setReorderingAllowed(false);
    }

    public T getSelectedItem() {
        int viewRow = getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return tableModel.getRow(convertRowIndexToModel(viewRow));
    }

    public void selectItem(T item) {
        int index = tableModel.indexOf(item);
        if (index >= 0) {
            int viewRow = convertRowIndexToView(index);
            setRowSelectionInterval(viewRow, viewRow);
        } else {
            clearSelection();
        }
    }

    public void setItems(List<T> items) {
        tableModel.setRows(items);
    }

    public void refresh() {
        tableModel.refresh();
    }

    public void refreshAndSelect(T item) {
        tableModel.refresh();
        if (item != null) {
            selectItem(item);
        }
    }

    public GenericTableModel<T> getTableModel() {
        return tableModel;
    }
}
