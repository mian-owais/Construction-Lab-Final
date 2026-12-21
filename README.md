# SE423L — Software Construction and Development Lab (Final Exam, Fall 2026)

This repository contains the complete Java 17 implementations, test suites, diagrams, CI/CD pipeline, and documentation for all three SE423L Final Lab Exam questions.

## Projects

| Question | Folder | Focus | Key Command |
| :--- | :--- | :--- | :--- |
| **Q1** | [`Q1_Event_Registration_System/`](Q1_Event_Registration_System/) | CLO-3 (P5), GA-4 — Maven, Concurrency (`ExecutorService`, `CompletableFuture`, Producer-Consumer `BlockingQueue`, `ReentrantLock`), TDD, GitHub Actions CI | `cd Q1_Event_Registration_System && mvn -B test package` |
| **Q2** | [`Q2_Resume_Screening_System/`](Q2_Resume_Screening_System/) | CLO-2 (P4), GA-4 — OOP Refactoring, Defensive Programming (fail-fast/fail-safe, custom exceptions, `assert`, JUL logging, audit trail), EP/BVA JUnit 5 tests, Stub/Spy/Mock test doubles, Integration tests | `cd Q2_Resume_Screening_System && mvn -B test package` |
| **Q3** | [`Q3_Medical_Report_Analysis_System/`](Q3_Medical_Report_Analysis_System/) | CLO-1 (P3), GA-2 — Abstraction & Modularity (OCP processor registry, multi-format parsers), Fixed Thread Pool `ExecutorService`, Class Diagrams (PlantUML + Mermaid) | `cd Q3_Medical_Report_Analysis_System && powershell -ExecutionPolicy Bypass -File build-and-run.ps1` |

## CI/CD Pipeline
The root workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml) automatically builds, tests, and executes the demo for **Q1**, **Q2**, and **Q3** on every push or pull request to `main` and `feature/**`.
