package ui;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class GenericTableModel<T> extends AbstractTableModel {
    private final List<Column<T>> columns;
    private List<T> rows;

    public GenericTableModel(List<Column<T>> columns, List<T> rows) {
        this.columns = columns;
        this.rows = rows;
    }

    public void setRows(List<T> rows) {
        this.rows = rows;
        fireTableDataChanged();
    }

    public void refresh() {
        fireTableDataChanged();
    }

    public T getRow(int index) {
        if (index < 0 || index >= rows.size()) {
            return null;
        }
        return rows.get(index);
    }

    public int indexOf(T item) {
        return rows.indexOf(item);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.size();
    }

    @Override
    public String getColumnName(int column) {
        return columns.get(column).name();
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return columns.get(column).type();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return columns.get(columnIndex).getter().apply(rows.get(rowIndex));
    }
}
