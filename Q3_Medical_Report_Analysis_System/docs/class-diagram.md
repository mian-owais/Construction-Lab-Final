# Class Diagram — AI-Based Medical Report Analysis System (Q3)

```mermaid
classDiagram
    direction TB

    class ReportCategory {
        <<enumeration>>
        BLOOD_TEST
        RADIOLOGY
        PATHOLOGY
        UNKNOWN
    }

    class ReportFormat {
        <<enumeration>>
        TXT
        CSV
        JSON
        +fromFileName(String) ReportFormat
    }

    class SeverityLevel {
        <<enumeration>>
        NORMAL
        WARNING
        CRITICAL
    }

    class AnalysisFinding {
        -label: String
        -detail: String
        -severity: SeverityLevel
    }

    class MedicalReport {
        -reportId: String
        -patientId: String
        -sourceFileName: String
        -format: ReportFormat
        -declaredCategory: ReportCategory
        -rawContent: String
        -extractedFields: Map~String, String~
        -uploadedAt: Instant
    }

    class AnalysisResult {
        -reportId: String
        -patientId: String
        -sourceFileName: String
        -category: ReportCategory
        -overallSeverity: SeverityLevel
        -summary: String
        -findings: List~AnalysisFinding~
        -processedByThread: String
        -processedAt: Instant
        -durationMillis: long
    }

    class ReportParser {
        <<interface>>
        +supportedFormat() ReportFormat
        +parseFields(String) Map~String, String~
    }

    class TextReportParser
    class CsvReportParser
    class JsonReportParser

    class ReportUploadManager {
        -parsers: Map~ReportFormat, ReportParser~
        +registerParser(ReportParser) void
        +uploadFromFile(Path) MedicalReport
        +uploadFromContent(String, String) MedicalReport
    }

    class MedicalReportProcessor {
        <<interface>>
        +getSupportedCategory() ReportCategory
        +canProcess(MedicalReport) boolean
        +process(MedicalReport) AnalysisResult
    }

    class AbstractMedicalReportProcessor {
        <<abstract>>
        +canProcess(MedicalReport) boolean
        +process(MedicalReport) AnalysisResult
        #extractFindings(MedicalReport) List~AnalysisFinding~
        #buildSummary(MedicalReport, List~AnalysisFinding~, SeverityLevel) String
        #computeOverallSeverity(List~AnalysisFinding~) SeverityLevel
    }

    class BloodTestReportProcessor
    class RadiologyReportProcessor
    class PathologyReportProcessor

    class ReportProcessorRegistry {
        -processors: Map~ReportCategory, MedicalReportProcessor~
        +register(MedicalReportProcessor) void
        +resolveProcessor(MedicalReport) Optional~MedicalReportProcessor~
        +createDefault() ReportProcessorRegistry
    }

    class ResultManager {
        -resultsByReportId: Map~String, AnalysisResult~
        -processingErrors: List~String~
        +storeResult(AnalysisResult) void
        +recordError(String, String) void
        +getAllResults() List~AnalysisResult~
        +groupByCategory() Map~ReportCategory, List~AnalysisResult~~
        +countBySeverity() Map~SeverityLevel, Long~
    }

    class MedicalReportAnalysisService {
        -uploadManager: ReportUploadManager
        -processorRegistry: ReportProcessorRegistry
        -resultManager: ResultManager
        -workerThreadCount: int
        +analyzeFilesConcurrently(List~Path~) List~AnalysisResult~
    }

    ReportParser <|.. TextReportParser
    ReportParser <|.. CsvReportParser
    ReportParser <|.. JsonReportParser
    ReportUploadManager o-- ReportParser
    ReportUploadManager ..> MedicalReport : creates

    MedicalReportProcessor <|.. AbstractMedicalReportProcessor
    AbstractMedicalReportProcessor <|-- BloodTestReportProcessor
    AbstractMedicalReportProcessor <|-- RadiologyReportProcessor
    AbstractMedicalReportProcessor <|-- PathologyReportProcessor
    ReportProcessorRegistry o-- MedicalReportProcessor

    MedicalReportAnalysisService --> ReportUploadManager
    MedicalReportAnalysisService --> ReportProcessorRegistry
    MedicalReportAnalysisService --> ResultManager
    ResultManager o-- AnalysisResult
    AnalysisResult *-- AnalysisFinding
    MedicalReport --> ReportFormat
    MedicalReport --> ReportCategory
    AnalysisFinding --> SeverityLevel
```

## Design Highlights (CLO-1: Abstraction, Modularity, Concurrency)

| Principle | How It Is Applied |
| :--- | :--- |
| **Abstraction** | `ReportParser` and `MedicalReportProcessor` define stable contracts; `AbstractMedicalReportProcessor` encapsulates the shared analysis template (timing, thread attribution, severity rollup, result creation). |
| **Open-Closed (Extensibility)** | Adding a new category (e.g., `CARDIOLOGY` ECG report) only requires a new subclass of `AbstractMedicalReportProcessor` registered in `ReportProcessorRegistry` — `MedicalReportAnalysisService` remains untouched. |
| **Encapsulation** | `MedicalReport` and `AnalysisResult` are `final` immutable objects exposing unmodifiable defensive copies of maps/lists. |
| **High Cohesion / Low Coupling** | Separate packages for `upload`, `analysis`, `result`, `model`, and `service` ensure each module owns one responsibility and collaborates solely through clean interfaces/value objects. |
| **Concurrency Safety** | `MedicalReportAnalysisService` uses a bounded fixed `ExecutorService` thread pool with named threads (`med-worker-N`) and graceful `shutdown()` / `awaitTermination()`, while `ResultManager` aggregates into a `ConcurrentHashMap`. |
