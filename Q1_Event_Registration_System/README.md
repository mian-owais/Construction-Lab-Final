# Q1 — Event Registration System (SE423L)

**CLO-3 (P5) | GA-4 | 12 Marks**

Modular Java 17 Maven project implementing concurrent university conference registration with a bounded Producer-Consumer `BlockingQueue`, `ExecutorService` thread pools, `CompletableFuture`, per-session `ReentrantLock` capacity/duplicate guards, JUnit 5 concurrency tests, and GitHub Actions CI.

## Build, Test & Run
```powershell
cd Q1_Event_Registration_System
mvn -o test package
java -jar target/event-registration-system-1.0.0.jar
```

## Deliverables
- Maven project & modular source: `pom.xml`, `src/main/java/com/se423l/event/`
- JUnit 5 tests (valid, duplicate, capacity & concurrency stress): `src/test/java/com/se423l/event/`
- GitHub Actions workflow: `.github/workflows/ci.yml`
- [TDD Notes (Red-Green-Refactor)](docs/TDD_NOTES.md)
- [Concurrency Demo Output](docs/CONCURRENCY_DEMO.md)
- [Code Quality Notes](docs/CODE_QUALITY.md)
- [Git & CI Workflow Guide](GIT_WORKFLOW.md)
- [Submission Checklist](SUBMISSION_CHECKLIST.md)
