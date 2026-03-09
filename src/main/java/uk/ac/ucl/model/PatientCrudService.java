package uk.ac.ucl.model;

import java.io.IOException;
import java.util.List;

public class PatientCrudService {
    private final DataFrame dataFrame;
    private final String csvPath;

    public PatientCrudService(DataFrame dataFrame, String csvPath) {
        this.dataFrame = dataFrame;
        this.csvPath = csvPath;
    }

    public boolean addRow(List<String> rowValues) throws IOException {
        List<Column> columns = dataFrame.getColumns();
        if (columns.isEmpty() || rowValues == null || rowValues.size() != columns.size()) {
            return false;
        }

        for (int columnIndex = 0; columnIndex < columns.size(); columnIndex++) {
            String value = rowValues.get(columnIndex);
            columns.get(columnIndex).addRowValue(value == null ? "" : value);
        }
        persistData();
        return true;
    }

    public boolean updateRow(int rowIndex, List<String> rowValues) throws IOException {
        List<Column> columns = dataFrame.getColumns();
        if (columns.isEmpty() || rowValues == null || rowValues.size() != columns.size()) {
            return false;
        }

        int rowCount = dataFrame.getRowCount();
        if (rowIndex < 0 || rowIndex >= rowCount) {
            return false;
        }

        for (int columnIndex = 0; columnIndex < columns.size(); columnIndex++) {
            String value = rowValues.get(columnIndex);
            columns.get(columnIndex).setRowValue(rowIndex, value == null ? "" : value);
        }
        persistData();
        return true;
    }

    public boolean deleteRow(int rowIndex) throws IOException {
        List<Column> columns = dataFrame.getColumns();
        if (columns.isEmpty()) {
            return false;
        }

        int rowCount = dataFrame.getRowCount();
        if (rowIndex < 0 || rowIndex >= rowCount) {
            return false;
        }

        for (Column column : columns) {
            column.removeRowValue(rowIndex);
        }
        persistData();
        return true;
    }

    private void persistData() throws IOException {
        DataLoader.saveData(dataFrame, csvPath);
    }
}
