# Q2 Submission Checklist — AI-Based Resume Screening System

## Automated Artifacts (Ready)
- [x] Legacy baseline reference (`legacy-baseline/com/se423l/resume/legacy/LegacyResumeScreener.java`)
- [x] Refactored Java Maven project (`pom.xml`, `src/main/java/com/se423l/resume/`)
- [x] JUnit 5 tests covering validation, EP, BVA, and exception paths (`ValidationAndBoundaryTest.java`)
- [x] Test doubles — Stub, Spy, and Mock (`TestDoublesTest.java`)
- [x] Fail-safe retry/fallback tests (`ResilientAiEvaluatorTest.java`)
- [x] Integration tests (`ResumeScreeningIntegrationTest.java`)
- [x] Reports: `docs/REFACTORING_REPORT.md`, `docs/TEST_STRATEGY.md`, `docs/CODE_QUALITY_REPORT.md`
- [x] `sonar-project.properties`

## Manual Screenshots / Scans
1. **Maven Test Execution Screenshot**
   ```powershell
   cd Q2_Resume_Screening_System
   mvn -o test package
   ```
   Capture the Surefire summary showing all tests passing with 0 failures and 0 errors.
2. **CLI Demo Screenshot (Optional)**
   ```powershell
   java -ea -cp target/classes com.se423l.resume.Main
   ```
   Shows fail-fast rejections, fail-safe AI fallback, JUL logs, and the audit trail.
3. **SonarQube / SonarLint Screenshot**
   - Open this folder in VS Code with the **SonarLint** extension enabled (zero issues on `src/main/java/`), **or** run:
     ```powershell
     sonar-scanner -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<YOUR_TOKEN>
     ```
     and screenshot the Quality Gate dashboard.
