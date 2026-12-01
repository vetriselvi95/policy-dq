package com.example.policydq.unit.parsers;

import static org.junit.jupiter.api.Assertions.*;

import com.example.policydq.core.Dataset;
import com.example.policydq.parsers.DatasetParseException;
import com.example.policydq.parsers.JsonDatasetParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class JsonDatasetParserTest {

    private final JsonDatasetParser parser = new JsonDatasetParser();

    @TempDir
    Path tmp;

    @Test
    void parseValidJsonArray() throws Exception {
        Path file = writeJson(
                """
                [{"id":"1","name":"Alice","age":"30"},{"id":"2","name":"Bob","age":"25"}]
                """);
        Dataset dataset = parser.parse(file);

        assertEquals(2, dataset.size());
        assertEquals("Alice", dataset.records().get(0).field("name"));
        assertEquals("25", dataset.records().get(1).field("age"));
    }

    @Test
    void recordIndexIsOneBased() throws Exception {
        Path file = writeJson("""
                [{"id":"1"},{"id":"2"}]
                """);
        Dataset dataset = parser.parse(file);

        assertEquals(1, dataset.records().get(0).index());
        assertEquals(2, dataset.records().get(1).index());
    }

    @Test
    void nullJsonValueBecomesNullString() throws Exception {
        Path file = writeJson("""
                [{"id":"1","name":null}]
                """);
        Dataset dataset = parser.parse(file);

        assertNull(dataset.records().get(0).field("name"));
    }

    @Test
    void malformedJsonThrowsParseException() throws Exception {
        Path file = writeJson("{not-valid-json");
        assertThrows(DatasetParseException.class, () -> parser.parse(file));
    }

    @Test
    void missingFileSurfacesClearMessage() {
        Path missing = tmp.resolve("does-not-exist.json");
        DatasetParseException ex = assertThrows(DatasetParseException.class, () -> parser.parse(missing));
        assertTrue(ex.getMessage().contains("does-not-exist.json"));
    }

    private Path writeJson(String content) throws Exception {
        Path file = tmp.resolve("test.json");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }
}
