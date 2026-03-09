package uk.ac.ucl.model;

import java.io.IOException;
import java.util.List;

public class Model {
  private static final String DATA_FILE_PATH = "data/patients100.csv";
  private static final String DATA_JSON_FILE_PATH = "data/patients100.json";
  private final DataFrame dataFrame;
  private final PatientSearchService searchService;
  private final PatientCrudService crudService;
  private final AgeDistributionService ageDistributionService;

  public Model() {
    dataFrame = DataLoader.loadData(DATA_FILE_PATH);
    searchService = new PatientSearchService(dataFrame);
    crudService = new PatientCrudService(dataFrame, DATA_FILE_PATH);
    ageDistributionService = new AgeDistributionService(dataFrame);
  }

  public List<String> getColumnNames() {
    return dataFrame.getColumnNames();
  }

  public List<Column> getColumns() {
    return dataFrame.getColumns();
  }

  public PatientSearchService getSearchService() {
    return searchService;
  }

  public PatientCrudService getCrudService() {
    return crudService;
  }

  public AgeDistributionService getAgeDistributionService() {
    return ageDistributionService;
  }

  public void saveAsJson() throws IOException {
    JSONWriter.write(dataFrame, DATA_JSON_FILE_PATH);
  }
}
