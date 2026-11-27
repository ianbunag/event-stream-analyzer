package com.eventanalyzer.parser;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class KeyValueLineParser implements LineParser {

    @Override
    public Optional<Map<String, String>> parse(String line) {
        if (line == null || line.isBlank()) {
            return Optional.empty();
        }

        Map<String, String> fields = new LinkedHashMap<>();
        int index = 0;
        int length = line.length();

        while (index < length) {
            index = skipWhitespace(line, index);
            if (index >= length) {
                break;
            }

            int equalsIndex = findKeyEnd(line, index);
            if (equalsIndex <= index) {
                return Optional.empty();
            }

            String key = line.substring(index, equalsIndex);
            index = equalsIndex + 1;
            if (index >= length) {
                return Optional.empty();
            }

            if (line.charAt(index) == '"') {
                int closingQuote = line.indexOf('"', index + 1);
                if (closingQuote < 0) {
                    return Optional.empty();
                }
                int afterQuote = closingQuote + 1;
                if (afterQuote < length && !Character.isWhitespace(line.charAt(afterQuote))) {
                    return Optional.empty();
                }
                fields.put(key, line.substring(index + 1, closingQuote));
                index = afterQuote;
            } else {
                int valueEnd = findUnquotedValueEnd(line, index);
                if (valueEnd == index) {
                    return Optional.empty();
                }
                fields.put(key, line.substring(index, valueEnd));
                index = valueEnd;
            }
        }

        return fields.isEmpty()
                ? Optional.empty()
                : Optional.of(Collections.unmodifiableMap(fields));
    }

    private int skipWhitespace(String line, int start) {
        int index = start;
        while (index < line.length() && Character.isWhitespace(line.charAt(index))) {
            index++;
        }
        return index;
    }

    private int findKeyEnd(String line, int start) {
        int index = start;
        while (index < line.length()) {
            char c = line.charAt(index);
            if (c == '=') {
                return index;
            }
            if (Character.isWhitespace(c)) {
                return -1;
            }
            index++;
        }
        return -1;
    }

    private int findUnquotedValueEnd(String line, int start) {
        int index = start;
        while (index < line.length() && !Character.isWhitespace(line.charAt(index))) {
            index++;
        }
        return index;
    }
}
