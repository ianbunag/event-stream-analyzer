package com.eventanalyzer;

import com.eventanalyzer.aggregator.AccessRecordAggregator;
import com.eventanalyzer.aggregator.DeviceEventAggregator;
import com.eventanalyzer.aggregator.RecordAggregator;
import com.eventanalyzer.aggregator.SensorReadingAggregator;
import com.eventanalyzer.classifier.AccessRecordClassifier;
import com.eventanalyzer.classifier.DeviceEventClassifier;
import com.eventanalyzer.classifier.RecordClassifier;
import com.eventanalyzer.classifier.SensorReadingClassifier;
import com.eventanalyzer.model.EventRecord;
import com.eventanalyzer.output.JsonReportWriter;
import com.eventanalyzer.output.ReportWriter;
import com.eventanalyzer.parser.KeyValueLineParser;
import com.eventanalyzer.parser.LineParser;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class EventStreamAnalyzer {

    private final LineParser lineParser;
    private final RecordClassifier classifierChain;
    private final Supplier<List<RecordAggregator>> aggregatorFactory;
    private final ReportWriter reportWriter;

    public EventStreamAnalyzer() {
        this(
                new KeyValueLineParser(),
                RecordClassifier.link(
                        new SensorReadingClassifier(),
                        new DeviceEventClassifier(),
                        new AccessRecordClassifier()),
                () -> List.of(
                        new SensorReadingAggregator(),
                        new DeviceEventAggregator(),
                        new AccessRecordAggregator()),
                new JsonReportWriter());
    }

    public EventStreamAnalyzer(
            LineParser lineParser,
            RecordClassifier classifierChain,
            Supplier<List<RecordAggregator>> aggregatorFactory,
            ReportWriter reportWriter) {
        this.lineParser = lineParser;
        this.classifierChain = classifierChain;
        this.aggregatorFactory = aggregatorFactory;
        this.reportWriter = reportWriter;
    }

    public static void main(String[] args) {
        int exitCode = new EventStreamAnalyzer().execute(args, System.err);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    public int execute(String[] args, PrintStream err) {
        CliOptions options;
        try {
            options = parseArgs(args);
        } catch (IllegalArgumentException e) {
            err.println("Error: " + e.getMessage());
            err.println("Usage: --file <filename.txt> [--outdir <directory>]");
            return 1;
        }

        if (!Files.exists(options.inputFile()) || !Files.isRegularFile(options.inputFile())) {
            err.println("Error: Input file does not exist: " + options.inputFile());
            return 1;
        }

        try {
            analyze(options.inputFile(), options.outputDir());
            return 0;
        } catch (IOException e) {
            err.println("Error processing files: " + e.getMessage());
            return 1;
        }
    }

    public void analyze(Path inputFile, Path outputDir) throws IOException {
        List<RecordAggregator> aggregators = aggregatorFactory.get();
        try (Stream<String> lines = Files.lines(inputFile)) {
            lines.map(lineParser::parse)
                    .flatMap(Optional::stream)
                    .map(classifierChain::classify)
                    .flatMap(Optional::stream)
                    .forEach(record -> dispatch(aggregators, record));
        }

        for (RecordAggregator aggregator : aggregators) {
            reportWriter.write(outputDir, aggregator.outputFileName(), aggregator.buildResult());
        }
    }

    private void dispatch(List<RecordAggregator> aggregators, EventRecord record) {
        for (RecordAggregator aggregator : aggregators) {
            aggregator.accept(record);
        }
    }

    private CliOptions parseArgs(String[] args) {
        if (args == null) {
            throw new IllegalArgumentException("Missing required argument: --file");
        }

        Path inputFile = null;
        Path outputDir = Path.of(".");

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--file" -> {
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("Missing value for --file");
                    }
                    inputFile = Path.of(args[++i]);
                }
                case "--outdir" -> {
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("Missing value for --outdir");
                    }
                    outputDir = Path.of(args[++i]);
                }
                default -> throw new IllegalArgumentException("Unknown argument: " + arg);
            }
        }

        if (inputFile == null) {
            throw new IllegalArgumentException("Missing required argument: --file");
        }
        return new CliOptions(inputFile, outputDir);
    }

    private record CliOptions(Path inputFile, Path outputDir) {
    }
}
