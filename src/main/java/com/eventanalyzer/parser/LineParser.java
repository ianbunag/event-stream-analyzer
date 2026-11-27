package com.eventanalyzer.parser;

import java.util.Map;
import java.util.Optional;

@FunctionalInterface
public interface LineParser {

    Optional<Map<String, String>> parse(String line);
}
