package uk.ac.ucl.model;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Model {
  private static final String DATA_FILE_PATH = "data/patients100.csv";
  private static final String DATA_JSON_FILE_PATH = "data/patients100.json";
  private DataFrame dataFrame;
  private static final String BIRTHDATE_COLUMN = "BIRTHDATE";
  private static final String CITY_COLUMN = "CITY";
  private static final String STATE_COLUMN = "STATE";

  public Model() {
    dataFrame = DataLoader.loadData(DATA_FILE_PATH);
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
    List<Column> columns = getColumns();
    ArrayList<String> oldestRow = new ArrayList<>();
    Column birthDateColumn = dataFrame.getColumnByName(BIRTHDATE_COLUMN);
    if (columns.isEmpty() || birthDateColumn == null) {
      return oldestRow;
    }

    int rowCount = dataFrame.getRowCount();
    String oldestBirthDate = null;
    int oldestRowIndex = -1;

    for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
      String birthDate = birthDateColumn.getRowValue(rowIndex);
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
    Column birthDateColumn = dataFrame.getColumnByName(BIRTHDATE_COLUMN);
    if (columns.isEmpty() || birthDateColumn == null) {
      return youngestRow;
    }

    int rowCount = dataFrame.getRowCount();
    String youngestBirthDate = null;
    int youngestRowIndex = -1;

    for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
      String birthDate = birthDateColumn.getRowValue(rowIndex);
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
    return countPeopleByColumnValue(CITY_COLUMN, city);
  }

  public int countPeopleByState(String state) {
    return countPeopleByColumnValue(STATE_COLUMN, state);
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

  public boolean addRow(List<String> rowValues) throws IOException {
    List<Column> columns = getColumns();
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
    List<Column> columns = getColumns();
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
    List<Column> columns = getColumns();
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
    DataLoader.saveData(dataFrame, DATA_FILE_PATH);
  }

  public void saveAsJson() throws IOException {
    JSONWriter.write(dataFrame, DATA_JSON_FILE_PATH);
  }

  public LinkedHashMap<String, Integer> getAgeDistributionByDecade() {
    LinkedHashMap<String, Integer> distribution = new LinkedHashMap<>();
    for (int decade = 0; decade < 100; decade += 10) {
      distribution.put(decade + "-" + (decade + 9), 0);
    }
    distribution.put("100+", 0);

    Column birthDateColumn = dataFrame.getColumnByName(BIRTHDATE_COLUMN);
    if (birthDateColumn == null) {
      return distribution;
    }

    LocalDate today = LocalDate.now();
    for (int rowIndex = 0; rowIndex < birthDateColumn.getSize(); rowIndex++) {
      String birthDateValue = birthDateColumn.getRowValue(rowIndex);
      if (birthDateValue == null || birthDateValue.isBlank()) {
        continue;
      }

      try {
        LocalDate birthDate = LocalDate.parse(birthDateValue);
        int age = Period.between(birthDate, today).getYears();
        if (age < 0) {
          continue;
        }

        String bucketLabel = getAgeBucketLabel(age);
        if (bucketLabel != null && distribution.containsKey(bucketLabel)) {
          distribution.put(bucketLabel, distribution.get(bucketLabel) + 1);
        }
      } catch (DateTimeParseException ignored) {
      }
    }

    return distribution;
  }

  private String getAgeBucketLabel(int age) {
    if (age >= 100) {
      return "100+";
    }

    int lowerBound = (age / 10) * 10;
    int upperBound = lowerBound + 9;
    return lowerBound + "-" + upperBound;
  }
}
