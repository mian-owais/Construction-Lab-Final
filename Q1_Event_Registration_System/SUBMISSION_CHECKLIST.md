# Q1 Submission Checklist — Event Registration System

## Automated Artifacts (Ready)
- [x] Maven project with JUnit 5 + Surefire + Compiler + executable JAR (`pom.xml`)
- [x] Separate modules: `model`, `registration`, `session`, `record`, `concurrency`
- [x] Concurrency: `ExecutorService`, `CompletableFuture`, bounded `BlockingQueue` Producer-Consumer, per-session `ReentrantLock`
- [x] JUnit 5 tests: valid, duplicate, capacity limits, 100-thread race stress test, 50-thread duplicate stress test, pipeline test
- [x] GitHub Actions CI workflow (`.github/workflows/ci.yml`)
- [x] Docs: `docs/TDD_NOTES.md`, `docs/CONCURRENCY_DEMO.md`, `docs/CODE_QUALITY.md`, `GIT_WORKFLOW.md`
- [x] `sonar-project.properties`

## Manual Steps & Screenshots Required
1. **Local Maven Build & Demo Screenshot**
   ```powershell
   cd Q1_Event_Registration_System
   mvn -o test package
   java -jar target/event-registration-system-1.0.0.jar
   ```
2. **GitHub Repository Link & Branch History**
   - Follow `GIT_WORKFLOW.md` to initialize Git, commit on `feature/...` branches, merge to `main`, and push to your GitHub repo.
   - Paste your GitHub repository link into your final submission sheet.
3. **GitHub Actions Pipeline Success Screenshot**
   - Open the **Actions** tab in your GitHub repository and screenshot the green passing `Event Registration CI (SE423L Q1)` workflow run.
4. **SonarQube / SonarLint Screenshot (Optional)**
   - Run SonarLint in VS Code or `sonar-scanner` with `sonar-project.properties`.
