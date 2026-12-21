# Q2 — AI-Based Resume Screening System (SE423L)

**CLO-2 (P4) | GA-4 | 12 Marks**

Refactored Java 17 Maven project demonstrating object-oriented refactoring, defensive programming (fail-fast vs. fail-safe boundaries, custom exceptions, Java `assert` invariants, `java.util.logging`, audit trail), JUnit 5 EP/BVA testing, Mockito/stub/spy/mock test doubles, and integration testing.

## Commands
```powershell
cd Q2_Resume_Screening_System
mvn -o test package
java -ea -cp target/classes com.se423l.resume.Main
```

## Deliverables
- Legacy reference baseline: [`legacy-baseline/com/se423l/resume/legacy/LegacyResumeScreener.java`](legacy-baseline/com/se423l/resume/legacy/LegacyResumeScreener.java)
- Refactored Maven source: `src/main/java/com/se423l/resume/`
- Test suite (EP/BVA, test doubles, retry/fallback, integration): `src/test/java/com/se423l/resume/`
- [Refactoring Report](docs/REFACTORING_REPORT.md)
- [Test Strategy (EP/BVA & Test Doubles)](docs/TEST_STRATEGY.md)
- [Code Quality Report](docs/CODE_QUALITY_REPORT.md)
- [Submission Checklist](SUBMISSION_CHECKLIST.md)
