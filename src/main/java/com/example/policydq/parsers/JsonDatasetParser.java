package com.example.policydq.parsers;

import com.example.policydq.core.DataRecord;
import com.example.policydq.core.Dataset;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Parses a JSON file containing an array of objects into a {@link Dataset}.
 * Each object becomes one {@link DataRecord}; all values are coerced to strings.
 */
public class JsonDatasetParser implements DatasetParser {

    private static final Logger log = LoggerFactory.getLogger(JsonDatasetParser.class);
    private final ObjectMapper mapper;

    public JsonDatasetParser() {
        this.mapper = new ObjectMapper();
    }

    @Override
    public Dataset parse(Path path) throws DatasetParseException {
        log.debug("Parsing JSON file: {}", path);

        try {
            List<Map<String, Object>> rawRecords = mapper.readValue(path.toFile(), new TypeReference<>() {});

            List<DataRecord> records = new ArrayList<>();
            for (int i = 0; i < rawRecords.size(); i++) {
                Map<String, String> fields = new LinkedHashMap<>();
                rawRecords.get(i).forEach((k, v) -> fields.put(k, v == null ? null : v.toString()));
                records.add(new DataRecord(i + 1, fields));
            }
            return new Dataset(records);
        } catch (IOException e) {
            throw new DatasetParseException(
                    path.toString(), "Cannot parse JSON file " + path + ": " + e.getMessage(), e);
        }
    }
}
