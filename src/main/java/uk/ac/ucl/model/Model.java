package uk.ac.ucl.model;

import java.util.ArrayList;
import java.util.List;

public class Model
{
  private DataFrame dataFrame;

  public Model()
  {
    dataFrame = DataLoader.loadData("data/patient_data.csv");
  }

  public List<String> getColumnNames()
  {
    return dataFrame.getColumnNames();
  }

  public List<Column> getColumns() {
    return dataFrame.getColumns();
  }


  // This also returns dummy data. The real version should use the keyword parameter to search
  // the data and return a list of matching items.
  public ArrayList<ArrayList<String>> searchFor(String keyword)
  {
    ArrayList<ArrayList<String>> results = new ArrayList<>();
    List<Column> columns = getColumns();
    if (columns.isEmpty()) {
      return results;
    }

    int rowCount = columns.get(0).getSize();
    for (int i = 0; i < rowCount; i++) {
      boolean rowMatches = false;
      for (Column column : columns) {
        String value = column.getRowValue(i);
        if (value.contains(keyword)) {
          rowMatches = true;
          break;
        }
      }

      if (rowMatches) {
        ArrayList<String> result = new ArrayList<>();
        for (Column column : columns) {
          result.add(column.getRowValue(i));
        }
        results.add(result);
      }
    }
    return results;
  }

  public ArrayList<String> findOldestPerson()
  {
    List<Column> columns = getColumns();
    ArrayList<String> oldestRow = new ArrayList<>();
    if (columns.isEmpty()) {
      return oldestRow;
    }

    int birthDateColumnIndex = -1;
    List<String> columnNames = getColumnNames();
    for (int i = 0; i < columnNames.size(); i++) {
      if ("BIRTHDATE".equalsIgnoreCase(columnNames.get(i))) {
        birthDateColumnIndex = i;
        break;
      }
    }

    if (birthDateColumnIndex == -1) {
      return oldestRow;
    }

    int rowCount = columns.get(0).getSize();
    String oldestBirthDate = null;
    int oldestRowIndex = -1;

    for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
      String birthDate = columns.get(birthDateColumnIndex).getRowValue(rowIndex);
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

  public int countPeopleByCity(String city)
  {
    if (city == null || city.isBlank()) {
      return 0;
    }

    List<Column> columns = getColumns();
    if (columns.isEmpty()) {
      return 0;
    }

    int cityColumnIndex = -1;
    List<String> columnNames = getColumnNames();
    for (int i = 0; i < columnNames.size(); i++) {
      if ("CITY".equalsIgnoreCase(columnNames.get(i))) {
        cityColumnIndex = i;
        break;
      }
    }

    if (cityColumnIndex == -1) {
      return 0;
    }

    Column cityColumn = columns.get(cityColumnIndex);
    int count = 0;
    for (int rowIndex = 0; rowIndex < cityColumn.getSize(); rowIndex++) {
      String value = cityColumn.getRowValue(rowIndex);
      if (value != null && value.equalsIgnoreCase(city.trim())) {
        count++;
      }
    }
    return count;
  }
}
