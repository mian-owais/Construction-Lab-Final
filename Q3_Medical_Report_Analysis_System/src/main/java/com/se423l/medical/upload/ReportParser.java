package com.se423l.medical.upload;

import com.se423l.medical.model.ReportFormat;
import java.util.Map;

/**
 * Abstraction for parsing uploaded medical report content into structured
 * key-value fields based on file format.
 */
public interface ReportParser {
    ReportFormat supportedFormat();

    Map<String, String> parseFields(String rawContent);
}
