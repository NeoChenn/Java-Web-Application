package uk.ac.ucl.model;

import java.util.ArrayList;
import java.util.List;

public class PatientSearchService {
    private static final String BIRTHDATE_COLUMN = "BIRTHDATE";
    private static final String CITY_COLUMN = "CITY";
    private static final String STATE_COLUMN = "STATE";

    private final DataFrame dataFrame;

    public PatientSearchService(DataFrame dataFrame) {
        this.dataFrame = dataFrame;
    }

    public ArrayList<ArrayList<String>> searchFor(String keyword) {
        ArrayList<ArrayList<String>> results = new ArrayList<>();
        List<Column> columns = dataFrame.getColumns();
        if (columns.isEmpty() || keyword == null || keyword.isBlank()) {
            return results;
        }

        String normalizedKeyword = keyword.trim().toLowerCase();
        int rowCount = columns.get(0).getSize();
        for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
            boolean rowMatches = false;
            for (Column column : columns) {
                String value = column.getRowValue(rowIndex);
                if (value != null && value.toLowerCase().contains(normalizedKeyword)) {
                    rowMatches = true;
                    break;
                }
            }

            if (rowMatches) {
                ArrayList<String> result = new ArrayList<>();
                for (Column column : columns) {
                    result.add(column.getRowValue(rowIndex));
                }
                results.add(result);
            }
        }
        return results;
    }

    public ArrayList<String> findOldestPerson() {
        return findExtremumByBirthDate(true);
    }

    public ArrayList<String> findYoungestPerson() {
        return findExtremumByBirthDate(false);
    }

    public int countPeopleByCity(String city) {
        return countPeopleByColumnValue(CITY_COLUMN, city);
    }

    public int countPeopleByState(String state) {
        return countPeopleByColumnValue(STATE_COLUMN, state);
    }

    private ArrayList<String> findExtremumByBirthDate(boolean oldest) {
        List<Column> columns = dataFrame.getColumns();
        ArrayList<String> selectedRow = new ArrayList<>();
        Column birthDateColumn = dataFrame.getColumnByName(BIRTHDATE_COLUMN);
        if (columns.isEmpty() || birthDateColumn == null) {
            return selectedRow;
        }

        int rowCount = dataFrame.getRowCount();
        String selectedBirthDate = null;
        int selectedRowIndex = -1;

        for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
            String birthDate = birthDateColumn.getRowValue(rowIndex);
            if (birthDate == null || birthDate.isBlank()) {
                continue;
            }

            if (selectedBirthDate == null
                    || (oldest && birthDate.compareTo(selectedBirthDate) < 0)
                    || (!oldest && birthDate.compareTo(selectedBirthDate) > 0)) {
                selectedBirthDate = birthDate;
                selectedRowIndex = rowIndex;
            }
        }

        if (selectedRowIndex == -1) {
            return selectedRow;
        }

        for (Column column : columns) {
            selectedRow.add(column.getRowValue(selectedRowIndex));
        }
        return selectedRow;
    }

    private int countPeopleByColumnValue(String columnName, String targetValue) {
        if (targetValue == null || targetValue.isBlank()) {
            return 0;
        }

        Column targetColumn = dataFrame.getColumnByName(columnName);
        if (targetColumn == null) {
            return 0;
        }

        String normalizedTargetValue = targetValue.trim();
        int count = 0;
        for (int rowIndex = 0; rowIndex < targetColumn.getSize(); rowIndex++) {
            String value = targetColumn.getRowValue(rowIndex);
            if (value != null && value.equalsIgnoreCase(normalizedTargetValue)) {
                count++;
            }
        }
        return count;
    }
}
