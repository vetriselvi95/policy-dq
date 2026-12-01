package com.example.policydq.parsers;

import com.example.policydq.core.Dataset;
import java.nio.file.Path;

/**
 * Parses a file into a {@link Dataset}.
 * Implementations must not return {@code null} from {@link #parse(Path)}.
 */
public interface DatasetParser {

    /**
     * Reads and parses the file at {@code path}.
     *
     * @param path path to the input file
     * @return parsed dataset; never null
     * @throws DatasetParseException on IO or format errors
     */
    Dataset parse(Path path) throws DatasetParseException;
}
