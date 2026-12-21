package com.se423l.medical.upload;

import com.se423l.medical.model.ReportFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lightweight zero-dependency parser for flat JSON medical report payloads.
 */
public class JsonReportParser implements ReportParser {
    private static final Pattern ENTRY_PATTERN =
            Pattern.compile("\"([^\"]+)\"\\s*:\\s*(?:\"([^\"]*)\"|(-?\\d+(?:\\.\\d+)?))");

    @Override
    public ReportFormat supportedFormat() {
        return ReportFormat.JSON;
    }

    @Override
    public Map<String, String> parseFields(String rawContent) {
        Map<String, String> fields = new LinkedHashMap<>();
        Matcher matcher = ENTRY_PATTERN.matcher(rawContent);
        while (matcher.find()) {
            String key = matcher.group(1).trim().toLowerCase(Locale.ROOT);
            String value = matcher.group(2) != null ? matcher.group(2).trim() : matcher.group(3).trim();
            fields.put(key, value);
        }
        return fields;
    }
}
