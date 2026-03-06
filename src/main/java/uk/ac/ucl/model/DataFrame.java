package uk.ac.ucl.model;

import java.util.ArrayList;
import java.util.List;

public class DataFrame {
    private List<Column> columns = new ArrayList<>();
    final static private int BIRTHDATE_COLUMN_INDEX = 1; 
    final static private int CITY_COLUMN_INDEX = 17;
    final static private int STATE_COLUMN_INDEX = 18;

    public int getBirthDateColumnIndex() {
        return BIRTHDATE_COLUMN_INDEX;
    }

    public int getCityColumnIndex() {
        return CITY_COLUMN_INDEX;
    }

    public int getStateColumnIndex() {
        return STATE_COLUMN_INDEX;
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
        return null; // or throw an exception if column not found
    }

    public void putValue(String columnName, int rowIndex, String value) {
        for (Column column : columns) {
            if (column.getName().equals(columnName)) {
                column.setRowValue(rowIndex, value);
                return;
            }
        }
        // Optionally, throw an exception if column not found
    }

    public void addValue(String columnName, String value) {
        for (Column column : columns) {
            if (column.getName().equals(columnName)) {
                column.addRowValue(value);
                return;
            }
        }
        // Optionally, throw an exception if column not found
    }
}
