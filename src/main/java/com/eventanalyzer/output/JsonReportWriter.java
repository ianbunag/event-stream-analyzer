package com.eventanalyzer.output;

import tools.jackson.core.util.DefaultIndenter;
import tools.jackson.core.util.DefaultPrettyPrinter;
import tools.jackson.core.util.Separators;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class JsonReportWriter implements ReportWriter {

    private final ObjectWriter writer;

    public JsonReportWriter() {
        DefaultIndenter indenter = new DefaultIndenter("  ", DefaultIndenter.SYS_LF);
        Separators separators = Separators.createDefaultInstance()
                .withObjectNameValueSpacing(Separators.Spacing.AFTER)
                .withObjectEmptySeparator("")
                .withArrayEmptySeparator("");
        DefaultPrettyPrinter printer = new DefaultPrettyPrinter()
                .withSeparators(separators)
                .withObjectIndenter(indenter)
                .withArrayIndenter(indenter);
        this.writer = new ObjectMapper().writer().with(printer);
    }

    @Override
    public void write(Path outputDir, String fileName, Map<String, Object> data) throws IOException {
        Files.createDirectories(outputDir);
        Path target = outputDir.resolve(fileName);
        if (data == null || data.isEmpty()) {
            Files.writeString(target, "{}");
            return;
        }
        writer.writeValue(target.toFile(), data);
    }
}
