package com.se423l.medical.upload;

import com.se423l.medical.model.ReportFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Parses two-column or header+row CSV medical reports into normalized key-value pairs.
 */
public class CsvReportParser implements ReportParser {

    @Override
    public ReportFormat supportedFormat() {
        return ReportFormat.CSV;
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
            String[] parts = trimmed.split(",", 2);
            if (parts.length == 2) {
                String key = parts[0].trim().toLowerCase(Locale.ROOT);
                String value = parts[1].trim();
                if (!key.equals("field") && !key.equals("metric")) {
                    fields.put(key, value);
                }
            }
        }
        return fields;
    }
}
