# Event Stream Analyzer

A Java 27 command-line application that parses plain-text IoT/Smart-Building event logs (`key=value` pairs), classifies each record into **Sensor Readings**, **Device Events**, or **Access Records**, computes per-category aggregations, and writes pretty-printed JSON reports.

**Design Document:** [docs/Design.pdf](docs/Design.pdf)

## Prerequisites

- **Java 17+**

## Building & Packaging

Build the project and package the runnable shaded JAR:

```bash
./mvnw package
```

This produces `target/JohnIan_Bunag_EventStreamAnalyzer.jar`.

## Running Tests

Run the full unit and end-to-end test suite:

```bash
./mvnw test
```

## Usage

```bash
java -jar target/JohnIan_Bunag_EventStreamAnalyzer.jar --file <filename.txt> [--outdir <directory>]
```

- `--file <filename.txt>` *(required)*: Path to the input plain-text log file.
- `--outdir <directory>` *(optional)*: Output directory for JSON reports (defaults to the current directory `.`).

### Example

```bash
java -jar target/JohnIan_Bunag_EventStreamAnalyzer.jar --file examples/sample-input-file.txt --outdir results/
```

This generates three JSON files in `results/`:
- `sensors.json`
- `devices.json`
- `access.json`
