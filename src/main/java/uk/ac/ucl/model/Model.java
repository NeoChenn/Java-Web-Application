package uk.ac.ucl.model;

import java.util.ArrayList;
import java.util.List;

public class Model {
  private DataFrame dataFrame;

  public Model() {
    dataFrame = DataLoader.loadData("data/patient_data.csv");
  }

  public List<String> getColumnNames() {
    return dataFrame.getColumnNames();
  }

  public List<Column> getColumns() {
    return dataFrame.getColumns();
  }

  public ArrayList<ArrayList<String>> searchFor(String keyword) {
    ArrayList<ArrayList<String>> results = new ArrayList<>();
    List<Column> columns = getColumns();
    if (columns.isEmpty()) {
      return results;
    }

    if (keyword == null || keyword.isBlank()) {
      return results;
    }

    int rowCount = columns.get(0).getSize();
    for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
      boolean rowMatches = false;
      for (Column column : columns) {
        String value = column.getRowValue(rowIndex);
        if (value.contains(keyword)) {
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
    List<Column> columns = getColumns();
    ArrayList<String> oldestRow = new ArrayList<>();
    if (columns.isEmpty()) {
      return oldestRow;
    }

    int rowCount = columns.get(0).getSize();
    String oldestBirthDate = null;
    int oldestRowIndex = -1;

    for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
      String birthDate = columns.get(dataFrame.getBirthDateColumnIndex()).getRowValue(rowIndex);
      if (birthDate == null || birthDate.isBlank()) {
        continue;
      }

      if (oldestBirthDate == null || birthDate.compareTo(oldestBirthDate) < 0) {
        oldestBirthDate = birthDate;
        oldestRowIndex = rowIndex;
      }
    }

    if (oldestRowIndex == -1) {
      return oldestRow;
    }

    for (Column column : columns) {
      oldestRow.add(column.getRowValue(oldestRowIndex));
    }
    return oldestRow;
  }

  public ArrayList<String> findYoungestPerson() {
    List<Column> columns = getColumns();
    ArrayList<String> youngestRow = new ArrayList<>();
    if (columns.isEmpty()) {
      return youngestRow;
    }

    int rowCount = columns.get(0).getSize();
    String youngestBirthDate = null;
    int youngestRowIndex = -1;

    for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
      String birthDate = columns.get(dataFrame.getBirthDateColumnIndex()).getRowValue(rowIndex);
      if (birthDate == null || birthDate.isBlank()) {
        continue;
      }

      if (youngestBirthDate == null || birthDate.compareTo(youngestBirthDate) > 0) {
        youngestBirthDate = birthDate;
        youngestRowIndex = rowIndex;
      }
    }

    if (youngestRowIndex == -1) {
      return youngestRow;
    }

    for (Column column : columns) {
      youngestRow.add(column.getRowValue(youngestRowIndex));
    }
    return youngestRow;
  }

  public int countPeopleByCity(String city) {
    if (city == null || city.isBlank()) {
      return 0;
    }

    List<Column> columns = getColumns();
    if (columns.isEmpty()) {
      return 0;
    }

    Column cityColumn = columns.get(dataFrame.getCityColumnIndex());
    int count = 0;
    for (int rowIndex = 0; rowIndex < cityColumn.getSize(); rowIndex++) {
      String value = cityColumn.getRowValue(rowIndex);
      if (value != null && value.equalsIgnoreCase(city.trim())) {
        count++;
      }
    }
    return count;
  }

  public int countPeopleByState(String state) {
    if (state == null || state.isBlank()) {
      return 0;
    }

    List<Column> columns = getColumns();
    if (columns.isEmpty()) {
      return 0;
    }

    int stateColumnIndex = dataFrame.getStateColumnIndex();
    Column stateColumn = columns.get(stateColumnIndex);
    int count = 0;
    for (int rowIndex = 0; rowIndex < stateColumn.getSize(); rowIndex++) {
      String value = stateColumn.getRowValue(rowIndex);
      if (value != null && value.equalsIgnoreCase(state.trim())) {
        count++;
      }
    }
    return count;
  }
}
