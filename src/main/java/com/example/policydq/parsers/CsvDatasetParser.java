package com.example.policydq.parsers;

import com.example.policydq.core.DataRecord;
import com.example.policydq.core.Dataset;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Parses a CSV file (with header row) into a {@link Dataset} using OpenCSV. */
public class CsvDatasetParser implements DatasetParser {

    private static final Logger log = LoggerFactory.getLogger(CsvDatasetParser.class);

    @Override
    public Dataset parse(Path path) throws DatasetParseException {
        log.debug("Parsing CSV file: {}", path);

        try (CSVReader reader = new CSVReader(new FileReader(path.toFile(), StandardCharsets.UTF_8))) {
            String[] headers = reader.readNext();
            if (headers == null) {
                throw new DatasetParseException(path.toString(), "CSV file is empty: " + path);
            }

            List<DataRecord> records = new ArrayList<>();
            String[] row;
            int lineNumber = 2; // 1-based; header is line 1

            while ((row = reader.readNext()) != null) {
                Map<String, String> fields = new LinkedHashMap<>();
                for (int i = 0; i < headers.length; i++) {
                    String value = i < row.length ? row[i] : null;
                    fields.put(headers[i].trim(), value);
                }
                records.add(new DataRecord(lineNumber - 1, fields));
                lineNumber++;
            }

            return new Dataset(records);
        } catch (CsvValidationException e) {
            throw new DatasetParseException(path.toString(), "Malformed CSV at " + path + ": " + e.getMessage(), e);
        } catch (IOException e) {
            throw new DatasetParseException(path.toString(), "Cannot read CSV file " + path + ": " + e.getMessage(), e);
        }
    }
}
