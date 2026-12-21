package com.se423l.medical.upload;

import com.se423l.medical.model.ReportFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Parses colon- or equals-delimited plain-text medical reports.
 */
public class TextReportParser implements ReportParser {

    @Override
    public ReportFormat supportedFormat() {
        return ReportFormat.TXT;
    }

    @Override
    public Map<String, String> parseFields(String rawContent) {
        Map<String, String> fields = new LinkedHashMap<>();
        String[] lines = rawContent.split("\\R");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            int separatorIndex = findSeparator(trimmed);
            if (separatorIndex > 0 && separatorIndex < trimmed.length() - 1) {
                String key = trimmed.substring(0, separatorIndex).trim().toLowerCase(Locale.ROOT);
                String value = trimmed.substring(separatorIndex + 1).trim();
                fields.put(key, value);
            }
        }
        return fields;
    }

    private int findSeparator(String line) {
        int colon = line.indexOf(':');
        int equals = line.indexOf('=');
        if (colon < 0) {
            return equals;
        }
        if (equals < 0) {
            return colon;
        }
        return Math.min(colon, equals);
    }
}
