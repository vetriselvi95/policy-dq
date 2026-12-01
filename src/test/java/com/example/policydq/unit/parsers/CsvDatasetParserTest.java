package com.example.policydq.unit.parsers;

import static org.junit.jupiter.api.Assertions.*;

import com.example.policydq.core.Dataset;
import com.example.policydq.parsers.CsvDatasetParser;
import com.example.policydq.parsers.DatasetParseException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CsvDatasetParserTest {

    private final CsvDatasetParser parser = new CsvDatasetParser();

    @TempDir
    Path tmp;

    @Test
    void parseValidCsv() throws Exception {
        Path file = writeCsv("id,name,age\n1,Alice,30\n2,Bob,25\n");
        Dataset dataset = parser.parse(file);

        assertEquals(2, dataset.size());
        assertEquals("Alice", dataset.records().get(0).field("name"));
        assertEquals("25", dataset.records().get(1).field("age"));
    }

    @Test
    void recordIndexIsOneBased() throws Exception {
        Path file = writeCsv("id,name\n1,Alice\n2,Bob\n");
        Dataset dataset = parser.parse(file);

        assertEquals(1, dataset.records().get(0).index());
        assertEquals(2, dataset.records().get(1).index());
    }

    @Test
    void missingColumnValueBecomesNull() throws Exception {
        Path file = writeCsv("id,name,age\n1,Alice\n"); // age missing
        Dataset dataset = parser.parse(file);

        assertNull(dataset.records().get(0).field("age"));
    }

    @Test
    void emptyFileThrowsParseException() throws Exception {
        Path file = tmp.resolve("empty.csv");
        Files.writeString(file, "", StandardCharsets.UTF_8);

        assertThrows(DatasetParseException.class, () -> parser.parse(file));
    }

    @Test
    void headerOnlyReturnsEmptyDataset() throws Exception {
        Path file = writeCsv("id,name,age\n");
        Dataset dataset = parser.parse(file);

        assertEquals(0, dataset.size());
    }

    @Test
    void missingFileSurfacesClearMessage() {
        Path missing = tmp.resolve("does-not-exist.csv");
        DatasetParseException ex = assertThrows(DatasetParseException.class, () -> parser.parse(missing));
        assertTrue(ex.getMessage().contains("does-not-exist.csv"));
    }

    private Path writeCsv(String content) throws Exception {
        Path file = tmp.resolve("test.csv");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }
}
