package uk.ac.ucl.model;

import java.util.ArrayList;
import java.util.List;

public class DataFrame {
    private List<Column> columns = new ArrayList<>();

    public int getColumnIndex(String columnName) {
        if (columnName == null || columnName.isBlank()) {
            return -1;
        }

        for (int index = 0; index < columns.size(); index++) {
            Column column = columns.get(index);
            if (columnName.equalsIgnoreCase(column.getName())) {
                return index;
            }
        }
        return -1;
    }

    public Column getColumnByName(String columnName) {
        int index = getColumnIndex(columnName);
        if (index == -1) {
            return null;
        }
        return columns.get(index);
    }

    public List<Column> getColumns() {
        return columns;
    }

    public void addColumn(Column column) {
        columns.add(column);
    }

    public List<String> getColumnNames() {
        List<String> columnNames = new ArrayList<>();
        for (Column column : columns) {
            columnNames.add(column.getName());
        }
        return columnNames;
    }

    public int getRowCount() {
        if (columns.size() == 0) {
            return 0;
        }
        return columns.get(0).getSize();
    }

    public String getValue(String columnName, int rowIndex) {
        for (Column column : columns) {
            if (column.getName().equals(columnName)) {
                return column.getRowValue(rowIndex);
            }
        }
        return null;
    }

    public void putValue(String columnName, int rowIndex, String value) {
        for (Column column : columns) {
            if (column.getName().equals(columnName)) {
                column.setRowValue(rowIndex, value);
                return;
            }
        }
    }

    public void addValue(String columnName, String value) {
        for (Column column : columns) {
            if (column.getName().equals(columnName)) {
                column.addRowValue(value);
                return;
            }
        }
    }
}
