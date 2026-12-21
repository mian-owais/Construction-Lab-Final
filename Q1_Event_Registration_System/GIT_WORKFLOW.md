# Git & GitHub Actions Workflow Guide (Q1)

> **Important Note on `.github/workflows/ci.yml`:** GitHub Actions only executes workflows located at the **root** of a Git repository. Push `Q1_Event_Registration_System/` as its **own dedicated GitHub repository** (recommended) so `.github/workflows/ci.yml` runs automatically on every push and PR.

## Recommended Branching & Commit Sequence

```powershell
cd Q1_Event_Registration_System
git init -b main

# 1. Domain models & Maven setup
git checkout -b feature/domain-and-session-manager
git add pom.xml src/main/java/com/se423l/event/model src/main/java/com/se423l/event/session src/main/java/com/se423l/event/record src/main/java/com/se423l/event/registration
git commit -m "feat: add modular event domain, session locks, and record repository"

# 2. Merge back to main
git checkout main
git merge --no-ff feature/domain-and-session-manager -m "merge: integrate domain and session management modules"

# 3. Producer-Consumer & CompletableFuture pipeline
git checkout -b feature/producer-consumer-pipeline
git add src/main/java/com/se423l/event/concurrency src/main/java/com/se423l/event/Main.java
git commit -m "feat: implement bounded producer-consumer pipeline with CompletableFuture"
git checkout main
git merge --no-ff feature/producer-consumer-pipeline -m "merge: integrate concurrent registration pipeline"

# 4. TDD tests, CI workflow & documentation
git checkout -b feature/tdd-tests-and-ci
git add src/test .github docs sonar-project.properties GIT_WORKFLOW.md README.md SUBMISSION_CHECKLIST.md
git commit -m "test(ci): add concurrency JUnit 5 suite, GitHub Actions CI, and TDD notes"
git checkout main
git merge --no-ff feature/tdd-tests-and-ci -m "merge: add automated tests and CI pipeline"

# 5. Connect remote GitHub repository and push
git remote add origin https://github.com/<YOUR-USERNAME>/se423l-q1-event-registration.git
git push -u origin main --all
```

## Verify GitHub Actions Pipeline
1. Open `https://github.com/<YOUR-USERNAME>/se423l-q1-event-registration/actions`
2. Confirm the **Event Registration CI (SE423L Q1)** workflow triggered automatically and shows a green checkmark (`mvn -B test package`).
3. Capture screenshots of:
   - Repository commit/branch graph (`Insights → Network` or `git log --graph --oneline --all`)
   - Successful green GitHub Actions run (`build-and-test` job output showing `Tests run: ..., Failures: 0, Errors: 0`)
