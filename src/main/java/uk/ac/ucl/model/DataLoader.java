package uk.ac.ucl.model;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

public class DataLoader {

    public static DataFrame loadData(String filePath) {

        DataFrame dataFrame = new DataFrame();

        try (Reader reader = new FileReader("data/patients100.csv");
                CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT)) {

            List<CSVRecord> records = csvParser.getRecords();
            if (records.isEmpty()) {
                System.out.println("CSV file is empty");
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
            e.printStackTrace();
        }
        return dataFrame;
    }

}
