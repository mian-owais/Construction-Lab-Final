# Q3 — AI-Based Medical Report Analysis System (SE423L)

**CLO-1 (P3) | GA-2 | 06 Marks**

A modular, concurrent Java 17 application that ingests multi-format medical reports (`.txt`, `.csv`, `.json`), extracts findings across **Blood Test**, **Radiology**, and **Pathology** categories, and aggregates results safely using a fixed `ExecutorService` thread pool.

## Package Structure
- `com.se423l.medical.model` — Immutable domain objects (`MedicalReport`, `AnalysisResult`, `AnalysisFinding`, enums).
- `com.se423l.medical.upload` — `ReportParser` interface, format-specific parsers (`TXT`, `CSV`, `JSON`), and `ReportUploadManager`.
- `com.se423l.medical.analysis` — `MedicalReportProcessor` interface, `AbstractMedicalReportProcessor` template class, concrete processors (`BloodTestReportProcessor`, `RadiologyReportProcessor`, `PathologyReportProcessor`), and `ReportProcessorRegistry`.
- `com.se423l.medical.result` — Thread-safe `ResultManager` using `ConcurrentHashMap`.
- `com.se423l.medical.service` — `MedicalReportAnalysisService` managing bounded `ExecutorService` concurrent execution and clean shutdown.
- `com.se423l.medical.Main` — CLI demonstration runner.

## Quick Start
```powershell
cd Q3_Medical_Report_Analysis_System
powershell -ExecutionPolicy Bypass -File .\build-and-run.ps1
```

## Documentation
- [Class Diagram (Mermaid)](docs/class-diagram.md)
- [Class Diagram (PlantUML)](docs/class-diagram.puml)
- [Captured Demo Output](docs/DEMO_OUTPUT.md)
- [Submission Checklist](SUBMISSION_CHECKLIST.md)
