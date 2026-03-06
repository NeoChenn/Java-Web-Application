package uk.ac.ucl.model;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JSONWriter {

    public static void write(DataFrame dataFrame, String filePath) throws IOException {
        List<Map<String, String>> records = new ArrayList<>();
        List<Column> columns = dataFrame.getColumns();
        int rowCount = dataFrame.getRowCount();

        for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
            Map<String, String> row = new LinkedHashMap<>();
            for (Column column : columns) {
                row.put(column.getName(), column.getRowValue(rowIndex));
            }
            records.add(row);
        }

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        objectMapper.writeValue(new File(filePath), records);
    }
}
