package uk.ac.ucl.model;

import java.io.FileWriter;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

public class DataLoader {
    private static final Logger LOGGER = Logger.getLogger(DataLoader.class.getName());

    public static DataFrame loadData(String filePath) {

        DataFrame dataFrame = new DataFrame();

        try (Reader reader = new FileReader(filePath);
                CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT)) {

            List<CSVRecord> records = csvParser.getRecords();
            if (records.isEmpty()) {
                LOGGER.warning("CSV file is empty: " + filePath);
                return dataFrame;
            }

            for (int j = 0; j < records.get(0).size(); j++) {
                Column column = new Column(records.get(0).get(j));
                for (int i = 1; i < records.size(); i++) {
                    CSVRecord csvRecord = records.get(i);
                    column.addRowValue(csvRecord.get(j));
                }
                dataFrame.addColumn(column);
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load CSV data from " + filePath, e);
        }
        return dataFrame;
    }

    public static void saveData(DataFrame dataFrame, String filePath) throws IOException {
        List<Column> columns = dataFrame.getColumns();
        try (Writer writer = new FileWriter(filePath);
                CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT)) {

            csvPrinter.printRecord(dataFrame.getColumnNames());

            int rowCount = dataFrame.getRowCount();
            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
                List<String> rowValues = new java.util.ArrayList<>();
                for (Column column : columns) {
                    rowValues.add(column.getRowValue(rowIndex));
                }
                csvPrinter.printRecord(rowValues);
            }

            csvPrinter.flush();
        }
    }

}
