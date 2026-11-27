# Requirements

* [ ] Design
  * [ ] Create a PDF design document and save it in your repository's `docs/` folder.
  * [ ] Write a problem statement (4 points) describing the problem being solved in your own words.
  * [ ] Document your pattern selection (8 points) by identifying at least two design patterns (e.g., Factory, Strategy, Observer) and explaining where and why they are applied.
  * [ ] Discuss the consequences (6 points) of your chosen patterns, including benefits and trade-offs like extensibility and testability.
  * [ ] Include a UML class diagram (7 points) that shows major classes, relationships, and labels where each design pattern appears.
    * [ ] Consider using Astah, draw.io, or PlantUML
  * [ ] Add an extensibility section (roughly half a page) explaining how to add a new record type (Network Logs), a new input format (JSON Lines), and a new output format (CSV) without changing the core logic.
* [ ] Application
  * [ ] Build a command-line application in Java 17+ that processes plain-text files using only Jackson or Gson for JSON processing and Maven or Gradle for builds.
  * [ ] Keep parsing, classification, aggregation, and output separated into distinct responsibilities without giant if/else chains.
  * [ ] Parse `key=value` pairs, handling double-quoted values that contain spaces. No need to handle escaped quotes inside.
  * [ ] Silently skip any malformed, corrupted, invalid types, or invalid lines without halting execution.
  * [ ] Implement CLI arguments requiring `--file <filename.txt>` and accepting an optional `--outdir <directory>` (defaulting to the current directory).
    * [ ] java -jar FirstName_LastName_EventStreamAnalyzer.jar --file events.txt --outdir results/
    * [ ] Main class must be named EventStreamAnalyzer
  * [ ] Handle missing files or CLI errors by outputting a clear error message and exiting with a non-zero code.
* [ ] Classification and Aggregation
  * [ ] **Sensor Readings:** Group by sensor name and calculate count, minimum, median, average, maximum, and population standard deviation.
    * [ ] For an even number of values, take the average of the two middle values
    * [ ] For an odd number of values, take the single middle value.
    * [ ] Round all decimal values to exactly 1 decimal place, and format integer values without a decimal point.
  * [ ] **Device Events:** Group by severity and device, calculating the count per severity, count per device, and finding the most frequent severity per device (using CRITICAL > ERROR > WARN > INFO for tie-breaking).
    * [ ] Round all decimal values to exactly 1 decimal place, and format integer values without a decimal point.
  * [ ] **Access Records:** Group by door and calculate the count of GRANTED vs. DENIED, record the min and max duration, calculate the 50th, 90th, and 99th percentiles using the nearest-rank method, and list users with 3 or more DENIED attempts.
    * [ ] Nearest rank method: Given a sorted list of N values, the p-th percentile is the value at index ceil(p/100 * N) - 1 (0-indexed)
    * [ ] Round all decimal values to exactly 1 decimal place, and format integer values without a decimal point.
* [ ] Output
  * [ ] Write the aggregated results into three separate JSON files: `sensors.json`, `devices.json`, and `access.json`.
  * [ ] Generate an empty JSON object `{}` for any record type that does not exist in the input file.
  * [ ] Format all output JSON files with pretty-printing using 2-space indentation.
* [ ] Submission
  * [ ] Write a minimum of 15 JUnit 5 tests covering the parser, each aggregator, and specific edge cases.
  * [ ] Create a `README.md` containing build and run instructions, and explicitly state that the nearest-rank method is used for percentiles.
  * [ ] Submit the final assignment via Canvas, including a link to your GitHub repository.
  * [ ] Ensure all work complies with the specifications listed in the Event_Stream_Analyzer_Homework_Updated.pdf file.
