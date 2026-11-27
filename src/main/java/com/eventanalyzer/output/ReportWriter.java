package com.eventanalyzer.output;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

public interface ReportWriter {

    void write(Path outputDir, String fileName, Map<String, Object> data) throws IOException;
}
