package uk.ac.ucl.model;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AgeDistributionService {
    private static final String BIRTHDATE_COLUMN = "BIRTHDATE";
    private static final Logger LOGGER = Logger.getLogger(AgeDistributionService.class.getName());
    private final DataFrame dataFrame;

    public AgeDistributionService(DataFrame dataFrame) {
        this.dataFrame = dataFrame;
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
            } catch (DateTimeParseException e) {
                LOGGER.log(Level.WARNING, "Invalid birth date at row " + rowIndex + ": " + birthDateValue, e);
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
