# SE423L Final Lab — Codebase Audit & Rubric Compliance Report

| Item | Detail |
| :--- | :--- |
| **Repository** | https://github.com/mian-owais/Construction-Lab-Final |
| **Commit audited** | `7239014` on `main` (also pushed to `origin/main`) |
| **Audit date** | 21 Dec 2026 |
| **Rubric source** | Exam question sheets for Q1, Q2 and Q3, photographed in `Report/WhatsApp Image 2026-12-21 at 9.14.41 / 9.14.42 / 9.14.44 AM.jpeg` |
| **Audit environment** | Windows 11 Enterprise, Java 17.0.12 LTS, Apache Maven 3.10.2, Windows PowerShell |

**Status legend:** ✅ Met, with evidence · 🟡 Partially met, or the evidence is weak · ❌ Not met or not evidenced

**How the evidence was produced.** I rebuilt and re-ran every project on the audit machine for this report (§7). Each test count and each piece of demo output quoted here comes from those runs.
- **Terminal screenshots:** the real output of those runs, shown in a Windows Terminal / PowerShell frame.
- **Code screenshots:** rendered straight from the source at commit `7239014`, in a Windows 11 IDE frame using the Dark+ theme, Consolas and Segoe UI. The line numbers match the files.
- **`SS of Projects/`:** screenshots the student captured live on GitHub and in the IDE. They are cited as they are.

---

## 1. Executive summary

| Question | Rubric part | Marks | Status | Key evidence | Main gap |
| :--- | :--- | :---: | :---: | :--- | :--- |
| **Q1** Event Registration | a) Design & development | 2 | ✅ | Maven project; modules `session`, `registration`, `record`, `concurrency` | — |
| | b) Concurrency & async | 4 | ✅ | `ExecutorService`, `CompletableFuture`, `ArrayBlockingQueue` producer-consumer, `ReentrantLock` | Minor shutdown race (G-Q1-4) |
| | c) Testing, TDD, code quality | 3 | 🟡 | 8/8 JUnit tests pass; SonarQube for IDE run | Git history does not show the Red-Green-Refactor steps (G-Q1-1) |
| | d) Build automation, CI/CD, VCS | 3 | ✅ / 🟡 | Root `ci.yml` green on GitHub; 3 feature branches merged with `--no-ff` | No PRs, single author, all commits at 09:41 (G-Q1-2) |
| **Q2** Resume Screening | a) OO refactoring | 4 | ✅ / 🟡 | 5 smells documented; extracted interfaces and classes | Legacy baseline was written by the author, not supplied (G-Q2-1) |
| | b) Defensive programming | 4 | ✅ / 🟡 | Fail-fast validators, fail-safe retry/fallback, `assert`, JUL logging, audit trail | `null` skills → raw NPE (G-Q2-2); loose `"bs "` check (G-Q2-3) |
| | c) Testing & code quality | 4 | ✅ | 48/48 tests; EP/BVA, stub/spy/mock, integration, SonarQube | Some validation branches untested; Sonar "after" screenshot missing |
| **Q3** Medical Reports | a) Abstraction & modularity | 2 | ✅ / 🟡 | Interface + abstract template + registry; upload, analysis and result modules | A new category still means editing two existing classes (G-Q3-1) |
| | b) Concurrent processing | 2 | ✅ | Fixed thread pool `ExecutorService` with 4 workers; 9 reports in 543 ms | — |
| | c) Integration & demo | 2 | ✅ | 3 categories × 3 formats processed concurrently | Two classification defects reproduced (G-Q3-2, G-Q3-3) |

**Verdict:** every required feature is implemented, and all builds and tests pass on Windows. The marks at risk are evidence-related rather than functional:
- **Q1(c):** nothing in the git history shows the TDD steps.
- **Q2(a):** the "existing source code" was written by the author.
- **Q2(c):** there is no SonarQube screenshot of the fixed, zero-issue state.

Three real logic defects in input handling were also found and reproduced: two in Q3 and one in Q2 (§6, [X-01](#x-01)).

---

## 2. Repository architecture

```
2023316/                                  (git root, branch main)
├─ .github/workflows/ci.yml               CI for Q1, Q2 and Q3 (3 parallel jobs)
├─ Q1_Event_Registration_System/          Maven, Java 17, JUnit 5
│  └─ src/main/java/com/se423l/event/{model,session,registration,record,concurrency}
├─ Q2_Resume_Screening_System/            Maven, Java 17, JUnit 5 + Mockito 5.12
│  ├─ legacy-baseline/com/se423l/resume/legacy/LegacyResumeScreener.java   ("before"; not compiled)
│  └─ src/main/java/com/se423l/resume/{validation,parser,ai,scoring,audit,service,model,exception}
├─ Q3_Medical_Report_Analysis_System/     plain javac + build-and-run.ps1
│  └─ src/main/java/com/se423l/medical/{upload,analysis,result,service,model}
├─ SS of Projects/                        7 student screenshots (untracked in git)
└─ Report/                                exam question photos (ignored by .gitignore)
```

The CI workflow `.github/workflows/ci.yml` runs on every push to `main` or `feature/**` and on pull requests to `main` (lines 3–7). It has three jobs:
- **Q1 and Q2:** run `mvn -B test package`, then run the demo (lines 28–32 and 59–63).
- **Q3:** compiles with `javac` and runs the demo (lines 88–92).

All actions are on v5 (`checkout@v5`, `setup-java@v5`, `upload-artifact@v5`). Commit `7239014` made this change to clear GitHub's Node 20 deprecation warnings.

---

## 3. Q1 — Event Registration System (12 marks · CLO-3 P5 · GA-4)

### 3.a System design & development (2 marks) — ✅

| Requirement | Evidence |
| :--- | :--- |
| Java Event Registration System built with Maven | `Q1_Event_Registration_System/pom.xml` lines 1–66: JUnit 5.10.2 (20, 24–29), compiler `release 17` (39–46), Surefire 3.2.5 (47–51), executable jar `mainClass=com.se423l.event.Main` (52–63) |
| Separate module: **participant registration** | `registration/RegistrationService.java` `register()` lines 24–39 |
| Separate module: **session management** | `session/SessionManager.java` lines 22–106 |
| Separate module: **registration records** | `record/RegistrationRecordRepository.java` (interface, lines 11–19) and `record/InMemoryRegistrationRecordRepository.java` (lines 16–41) |
| Modularity, high cohesion, low coupling | Dependencies arrive through constructors (`RegistrationService` lines 19–22, `RegistrationPipeline` lines 37–51). The domain objects are immutable `final` classes that validate their own fields (`Participant` 13–26, `ConferenceSession` 11–24, `RegistrationRequest` 13–23, `RegistrationRecord` 18–33). The repository is reached only through its interface. |

<a id="q1-05"></a>**Q1-05: the registration module asks `SessionManager` for a seat and saves the record through the repository interface**
![Q1-05 RegistrationService](screenshots/Q1-05_RegistrationService_module.png)

### 3.b Advanced concurrency & asynchronous programming (4 marks) — ✅

| Requirement | Evidence |
| :--- | :--- |
| `ExecutorService` / thread pools | `RegistrationPipeline.java` lines 48–49: two `Executors.newFixedThreadPool` pools (producers and consumers) with named threads (`namedThreadFactory`, 156–163) |
| `CompletableFuture` | `submitAsync()` lines 63–73 returns a `CompletableFuture<RegistrationRecord>`. `processBatch()` lines 75–82 uses `CompletableFuture.allOf(...).join()`. Consumers complete each future at lines 103 and 105. |
| Producer-consumer architecture | A bounded `ArrayBlockingQueue` (line 46) gives backpressure. Producers `put()` at line 86 and consumers `take()` at line 96. One poison pill per consumer gives a clean shutdown (`QueuedRegistration` lines 12, 31–33; `close()` lines 126–142). |
| Locks or semaphores so session capacity is never exceeded | `SessionManager.SessionSlot.tryReserve()` lines 72–86: one `ReentrantLock` per session guards the whole check-then-act sequence (duplicate check → capacity check → add) and releases it in `finally`. The sessions map is a `ConcurrentHashMap` (line 23), so unrelated sessions never block each other. |

<a id="q1-01"></a>**Q1-01: the per-session `ReentrantLock` makes the duplicate check, capacity check and insert one atomic step**
![Q1-01 SessionManager lock](screenshots/Q1-01_SessionManager_per-session-lock.png)

<a id="q1-02"></a>**Q1-02: a bounded queue plus separate fixed thread pools for producers and consumers**
![Q1-02 executors](screenshots/Q1-02_RegistrationPipeline_executors-and-bounded-queue.png)

<a id="q1-03"></a>**Q1-03: `CompletableFuture` submission, batch join and the consumer loop**
![Q1-03 CompletableFuture pipeline](screenshots/Q1-03_RegistrationPipeline_completablefuture-producer-consumer.png)

<a id="q1-04"></a>**Q1-04: shutdown with poison pills and `awaitTermination`**
![Q1-04 shutdown](screenshots/Q1-04_RegistrationPipeline_poison-pill-shutdown.png)

<a id="q1-10"></a>**Q1-10: the concurrency demo.** 18 requests went to 4 consumer threads. SES-AI filled exactly 5/5 seats and SES-CLOUD 4/4, and both duplicates were rejected (`CONFIRMED=9, SESSION_FULL=7, DUPLICATE_REJECTED=2`).
![Q1-10 demo](screenshots/Q1-10_terminal_concurrency-demo.png)

### 3.c Developer testing, TDD & code quality (3 marks) — 🟡

| Requirement | Evidence | Status |
| :--- | :--- | :---: |
| JUnit test: valid registration | `SessionManagerTest.shouldAllowValidAndMultiSessionRegistrations` lines 43–56 | ✅ |
| JUnit test: duplicate registration | `shouldRejectDuplicateRegistration` lines 58–69; under contention, `shouldPreventDuplicateUnderConcurrency` lines 146–189 (50 threads → exactly 1 confirmed) | ✅ |
| JUnit test: session capacity limit | `shouldRejectWhenSessionIsFull` lines 71–86; under contention, `shouldNeverExceedCapacityUnderHighConcurrency` lines 96–144 (100 threads racing for 10 seats → exactly 10) | ✅ |
| Pipeline tests | `RegistrationPipelineTest` lines 27–57 (21 requests through the pipeline) and 59–75 (submitting after close fails the future) | ✅ |
| Red-Green-Refactor on at least one feature | `docs/TDD_NOTES.md` lines 1–18 describe 3 cycles for `SessionManager.tryReserveSeat` | 🟡 Described only. See G-Q1-1. |
| SonarQube or similar to find and fix issues | SonarQube for IDE ran on the workspace. `SessionManager.java` shows no issues (screenshot `101340`). `sonar-project.properties` is present. | ✅ |

**Result: 8 tests run, 0 failures, 0 errors** ([Q1-09](#q1-09)).

<a id="q1-06"></a>**Q1-06: duplicate and capacity tests**
![Q1-06 tests](screenshots/Q1-06_SessionManagerTest_duplicate-and-capacity.png)

<a id="q1-07"></a>**Q1-07: 100 threads race for 10 seats, released together by a `CountDownLatch` start signal**
![Q1-07 race test](screenshots/Q1-07_SessionManagerTest_100-thread-race.png)

<a id="q1-09"></a>**Q1-09: `mvn -B test package` on Windows**
![Q1-09 mvn](screenshots/Q1-09_terminal_mvn-test-package.png)

**Existing evidence: SonarQube for IDE with `SessionManager.java` open.** None of the issues listed belong to `SessionManager.java`. This screenshot predates fix commit `7239014`.
![SonarQube SessionManager](<../SS of Projects/Screenshot 2026-12-21 101340.png>)

### 3.d Build automation, CI/CD & version control (3 marks) — ✅ / 🟡

| Requirement | Evidence | Status |
| :--- | :--- | :---: |
| Maven automates compiling, testing and packaging | `pom.xml` lines 32–65; `mvn -B test package` produces `target/event-registration-system-1.0.0.jar` ([Q1-09](#q1-09)) | ✅ |
| GitHub Actions builds and tests on every push | `.github/workflows/ci.yml` lines 3–7 (triggers) and 10–39 (Q1 job) | ✅ |
| Successful pipeline run | Run #1 for commit `5cce720` is green: 3/3 jobs in 46 s (screenshots `095059`, `095249`) | ✅ for `5cce720`. ❌ not verified for `7239014` (see the missing-evidence list in §8). |
| Git branches and meaningful commits | 3 `feature/*` branches merged with `--no-ff`, using conventional commit messages ([Q1-11](#q1-11), network graph `095738`) | 🟡 See G-Q1-2. |

<a id="q1-08"></a>**Q1-08: workflow triggers and the Q1 job**
![Q1-08 ci.yml](screenshots/Q1-08_ci-yml_github-actions.png)

**Existing evidence: GitHub Actions run list and a successful run**
![Actions list](<../SS of Projects/Screenshot 2026-12-21 095059.png>)
![Actions run summary](<../SS of Projects/Screenshot 2026-12-21 095249.png>)

**Existing evidence: network graph showing the three feature branches merged into `main`**
![Network graph](<../SS of Projects/Screenshot 2026-12-21 095738.png>)

<a id="q1-11"></a>**Q1-11: local branch graph**
![Q1-11 git graph](screenshots/Q1-11_terminal_git-branch-graph.png)

### 3.e Q1 deliverables checklist

| # | Deliverable | Status | Location |
| :-: | :--- | :---: | :--- |
| 1 | Complete Java Maven project with source code | ✅ | `Q1_Event_Registration_System/` |
| 2 | GitHub repository link | ✅ | https://github.com/mian-owais/Construction-Lab-Final |
| 3 | JUnit test cases and execution results | ✅ | `src/test/...`; [Q1-09](#q1-09) |
| 4 | GitHub Actions workflow file and a successful run screenshot | ✅ | `.github/workflows/ci.yml`; `095249` |
| 5 | Brief demo of concurrent registration processing | ✅ | [Q1-10](#q1-10); `docs/CONCURRENCY_DEMO.md` |

---

## 4. Q2 — AI-Based Resume Screening System (12 marks · CLO-2 P4 · GA-4)

### 4.a Object-oriented refactoring (4 marks) — ✅ / 🟡

| Requirement | Evidence |
| :--- | :--- |
| Identify ≥ 3 code smells and apply refactorings | `docs/REFACTORING_REPORT.md` lines 8–14 lists 5 smells (Long Method/God Class, Duplicated Code, Feature Envy/Tight Coupling, Poor Encapsulation/Magic Numbers, Swallowed Exceptions), each with a named refactoring. They are visible in `LegacyResumeScreener.java` lines 28–110 ([Q2-01](#q2-01)). |
| Abstraction and encapsulation | Interfaces: `ResumeParser`, `AiEvaluator`, `ScoringPolicy`, `AuditLogger`. Immutable value objects: `ParsedResume` (defensive `unmodifiableSet`, lines 29–30), `ScreeningResult`, `AuditEvent`. All fields are `private final`. |
| Duplicated and long methods become small reusable parts | The extension check, previously duplicated at legacy lines 41 and 84, now lives in `ResumeFormat.fromFileName()` lines 25–37 ([Q2-06](#q2-06)). Skill matching, previously at legacy 49–53 and 91–95, is now `DefaultResumeParser` lines 22–30 and `WeightedScoringPolicy.calculateSkillScore` lines 22–39. The 45-line `screenResume` is now a thin orchestrator, `ResumeScreeningService.screenCandidate` lines 57–115. |
| Higher cohesion, less coupling | All six collaborators are injected into `ResumeScreeningService` lines 42–55. Magic numbers became named constants (`WeightedScoringPolicy` lines 13–20, [Q2-07](#q2-07)). |

<a id="q2-01"></a>**Q2-01: the legacy baseline with its smells highlighted** (public mutable fields, magic `-1`/`0` returns, duplicated checks, swallowed exception, magic weights, nested ternary, `System.out`)
![Q2-01 legacy](screenshots/Q2-01_LegacyResumeScreener_code-smells.png)

**Existing evidence: SonarQube for IDE before the fixes.** It shows 6 findings on the legacy file and 2 S2139 findings on `ResumeScreeningService`.
![Sonar before (legacy)](<../SS of Projects/Screenshot 2026-12-21 101232.png>)
![Sonar before (service)](<../SS of Projects/Screenshot 2026-12-21 101303.png>)

<a id="q2-06"></a>**Q2-06: the format check now lives in one place**
![Q2-06 ResumeFormat](screenshots/Q2-06_ResumeFormat_centralised-format-check.png)

<a id="q2-07"></a>**Q2-07: named weights and thresholds replace the magic numbers**
![Q2-07 scoring](screenshots/Q2-07_WeightedScoringPolicy_named-constants.png)

### 4.b Defensive programming & error handling (4 marks) — ✅ / 🟡

| Requirement | Evidence | Status |
| :--- | :--- | :---: |
| Validate candidate information | `CandidateValidator.validate()` lines 16–35: null candidate, blank ID or name, email regex (line 14), experience within [0, 40] | ✅ |
| Validate uploaded resumes | `ResumeValidator.validateUpload()` lines 15–36: null upload, format, blank content, length within [20, 50000]. `validateParsedResume()` lines 38–51: Education, Experience and at least one skill. | ✅ |
| Handle incomplete-resume, unsupported-format and AI-failure exceptions | Hierarchy: `ResumeScreeningException` → `IncompleteResumeException`, `UnsupportedFormatException`, `InvalidCandidateException`, `AiEvaluationException`. AI failures are retried and fall back in `ResilientAiEvaluator` lines 36–66. | ✅ |
| Use assertions and exceptions appropriately | Exceptions guard external input. `assert` guards internal invariants: `ResumeScreeningService` lines 72, 86–88, 94–95. Assertions are enabled in tests (`pom.xml` line 60) and in the CI demo (`java -ea`, `ci.yml` line 63). | ✅ |
| Meaningful logging and audit trail | `java.util.logging` in `ResilientAiEvaluator` (45–46, 58–59) and `ResumeScreeningService` (112–113). A structured `InMemoryAuditTrail` records 5 kinds of `AuditAction` events ([Q2-14](#q2-14): 9 events). | ✅ |
| Fail-fast or fail-safe for invalid applications | **Fail-fast:** validation runs before parsing or AI (`screenCandidate` lines 61–68), and the mock test proves the parser and AI are never called ([Q2-10](#q2-10)). **Fail-safe:** an AI outage leads to `MANUAL_REVIEW_FALLBACK` with a neutral score of 50. | ✅ |
| Robustness to every invalid input | `requiredSkills == null` escapes as a raw `NullPointerException` with no audit entry (G-Q2-2) | 🟡 |

<a id="q2-02"></a>**Q2-02: orchestration with fail-fast validation, audit-and-rethrow and invariant assertions.** This reflects the S2139 fix: the rejection is recorded and rethrown, but not logged.
![Q2-02 service](screenshots/Q2-02_ResumeScreeningService_fail-fast-orchestration.png)

<a id="q2-03"></a>**Q2-03: the fail-safe retry and fallback wrapper around the AI evaluator**
![Q2-03 resilient](screenshots/Q2-03_ResilientAiEvaluator_fail-safe-retry.png)

<a id="q2-04"></a>**Q2-04 and Q2-05: validators built from guard clauses**
![Q2-04 candidate validator](screenshots/Q2-04_CandidateValidator_guard-clauses.png)
![Q2-05 resume validator](screenshots/Q2-05_ResumeValidator_upload-and-completeness.png)

<a id="q2-14"></a>**Q2-14: the demo.** It shows a shortlist, two fail-fast rejections, the fail-safe fallback after 3 attempts, and a 9-event audit trail. The `�` in the last NOTE line is defect G-Q2-5.
![Q2-14 demo](screenshots/Q2-14_terminal_screening-demo.png)

### 4.c Developer testing & code quality (4 marks) — ✅

| Requirement | Evidence |
| :--- | :--- |
| JUnit tests for resume validation, candidate evaluation, invalid inputs and exception handling | `ValidationAndBoundaryTest` (39 cases), `ResilientAiEvaluatorTest` (2), `ResumeScreeningIntegrationTest` (4), `TestDoublesTest` (3). **Total 48/48 passing** ([Q2-13](#q2-13)). |
| Equivalence partitioning & boundary-value analysis | `ValidationAndBoundaryTest` lines 31–105. Experience: −5, −1, 0, 1, 20, 39, 40, 41, 60. Content length: 0, 1, 19, 20, 21, 500, 50000, 50001. Score thresholds: 49.99, 50.0, 69.99, 70.0. Email and format partitions. Matrix in `docs/TEST_STRATEGY.md` lines 3–16. |
| Test doubles (mocks, stubs, spies) between the parser and the AI | **Stub:** `FixedScoreAiStub` (`TestDoublesTest` lines 47–58). **Spy:** `spy(new DefaultResumeParser())` (line 83). **Mock:** `mock(AiEvaluator.class)` with `ArgumentCaptor` (84, 106–108), and `never()` checks (132–133). Mockito also drives the retry tests (`ResilientAiEvaluatorTest` lines 36–48). |
| Integration testing across modules | `ResumeScreeningIntegrationTest` lines 37–103 wires the real validator, parser, resilient AI, scoring and audit, and covers 4 end-to-end paths. |
| SonarQube or similar | SonarQube for IDE found 8 issues before the fixes (screenshots `101232`, `101303`). Commit `7239014` resolved the 2 S2139 findings in production code and suppressed or relocated the intentional legacy findings (S1598 fixed by moving the file). The IDE's diagnostics showed **0 issues** on both files after the fix. |

<a id="q2-08"></a>**Q2-08: BVA on content length and score thresholds**
![Q2-08 EP/BVA](screenshots/Q2-08_ValidationAndBoundaryTest_EP-BVA.png)

<a id="q2-09"></a>**Q2-09: a hand-written stub**
![Q2-09 stub](screenshots/Q2-09_TestDoublesTest_stub.png)

<a id="q2-10"></a>**Q2-10: a parser spy plus an AI mock (`ArgumentCaptor`), and a mock showing fail-fast skips the downstream calls**
![Q2-10 spy & mock](screenshots/Q2-10_TestDoublesTest_spy-and-mock.png)

<a id="q2-11"></a>**Q2-11: integration test wiring and the shortlist path**
![Q2-11 integration](screenshots/Q2-11_ResumeScreeningIntegrationTest.png)

<a id="q2-13"></a>**Q2-13: `mvn -B test package`, 48 tests, 0 failures**
![Q2-13 mvn](screenshots/Q2-13_terminal_mvn-test-package.png)

### 4.d Q2 deliverables checklist

| # | Deliverable | Status | Location |
| :-: | :--- | :---: | :--- |
| 1 | Refactored Java source code | ✅ | `Q2_Resume_Screening_System/src/main/java/com/se423l/resume/` |
| 2 | Documentation of code smells and refactorings | ✅ | `docs/REFACTORING_REPORT.md`; §4.a above |
| 3 | JUnit test cases and execution results | ✅ | `src/test/...`; [Q2-13](#q2-13) |
| 4 | Examples of test doubles | ✅ | [Q2-09](#q2-09), [Q2-10](#q2-10); `docs/TEST_STRATEGY.md` §2 |
| 5 | Integration testing results | ✅ | [Q2-11](#q2-11) and the integration test lines in [Q2-13](#q2-13) |
| 6 | Code-quality analysis report | 🟡 | `docs/CODE_QUALITY_REPORT.md` exists, but its rule IDs and "no SonarQube available" note (lines 10–16, 32) don't match the real SonarQube for IDE results (G-Q2-4) |

---

## 5. Q3 — AI-Based Medical Report Analysis System (6 marks · CLO-1 P3 · GA-2)

### 5.a Abstraction & modularity (2 marks) — ✅ / 🟡

| Requirement | Evidence |
| :--- | :--- |
| Interfaces or abstract classes for each report type | The `MedicalReportProcessor` interface (lines 11–17). The `AbstractMedicalReportProcessor` template method `process()` is `final` (lines 25–47), with hooks `extractFindings` and `buildSummary` (49–52). There is one concrete class per type: `BloodTestReportProcessor`, `RadiologyReportProcessor`, `PathologyReportProcessor`. Parsing has a matching `ReportParser` interface with TXT, CSV and JSON implementations. |
| Independent modules for upload, analysis and results | `upload/` (`ReportUploadManager` lines 21–93), `analysis/` (processors and `ReportProcessorRegistry`), `result/` (`ResultManager` lines 20–60), coordinated by `service/MedicalReportAnalysisService` |
| Encapsulation, high cohesion, low coupling | `MedicalReport` and `AnalysisResult` are immutable and make defensive copies (`MedicalReport` lines 51–52, `AnalysisResult` lines 43–44). The registry's `EnumMap` (line 14) decouples the service from concrete processors. |
| New categories without much change to existing code | 🟡 Adding a processor is enough on the analysis side. However, a new category also needs edits to the `ReportCategory` enum (lines 8–12) and to the hard-coded `detectDeclaredCategory` (`ReportUploadManager` lines 67–92). See G-Q3-1. |

<a id="q3-01"></a>**Q3-01 and Q3-02: the processor interface and the abstract template-method base class**
![Q3-01 interface](screenshots/Q3-01_MedicalReportProcessor_interface.png)
![Q3-02 abstract](screenshots/Q3-02_AbstractMedicalReportProcessor_template-method.png)

<a id="q3-03"></a>**Q3-03: the registry that lets processors plug in (open-closed principle)**
![Q3-03 registry](screenshots/Q3-03_ReportProcessorRegistry_open-closed.png)

<a id="q3-05"></a>**Q3-05: the upload module, with one parser per format**
![Q3-05 upload](screenshots/Q3-05_ReportUploadManager_upload-module.png)

<a id="q3-08"></a>**Q3-08: thread-safe result management**
![Q3-08 results](screenshots/Q3-08_ResultManager_thread-safe-results.png)

<a id="q3-10"></a>**Q3-10: the class diagram deliverable** (rendered from `docs/class-diagram.md`; a PlantUML version is in `docs/class-diagram.puml`)
![Q3-10 class diagram](screenshots/Q3-10_class-diagram_rendered.png)

### 5.b Concurrent processing (2 marks) — ✅

| Requirement | Evidence |
| :--- | :--- |
| Multithreading processes reports at the same time | `MedicalReportAnalysisService.analyzeFilesConcurrently()` lines 47–61 submits one `Callable` per file (53–54) |
| `ExecutorService` / thread pool | `Executors.newFixedThreadPool(workerThreadCount, namedThreadFactory("med-worker-"))` at line 48; futures are collected at lines 78–90; the pool shuts down cleanly at lines 92–102 |

<a id="q3-04"></a>**Q3-04: the fixed thread pool, futures and clean shutdown**
![Q3-04 executor](screenshots/Q3-04_MedicalReportAnalysisService_fixed-thread-pool.png)

### 5.c Integration & demonstration (2 marks) — ✅

<a id="q3-09"></a>**Q3-09: `build-and-run.ps1` on Windows.** Nine reports covering 3 categories and 3 formats ran on 4 worker threads (`med-worker-1` to `med-worker-4`). Four reports start at the same timestamp, and the batch finished in 543 ms. The per-finding detail lines are left out of this excerpt.
![Q3-09 demo](screenshots/Q3-09_terminal_concurrent-demo.png)

Sample inputs (`sample-reports/01…09`) cover each category in TXT, CSV and JSON. The full output is in `docs/DEMO_OUTPUT.md`.

### 5.d Q3 deliverables checklist

| Deliverable | Status | Location |
| :--- | :---: | :--- |
| Java source code | ✅ | `Q3_Medical_Report_Analysis_System/src/main/java/com/se423l/medical/` |
| Class diagram | ✅ | `docs/class-diagram.md` / `.puml`; rendered as [Q3-10](#q3-10) |
| Screenshots of the working app and concurrent processing | 🟡 | None existed in `SS of Projects/`. This audit supplies [Q3-09](#q3-09). |

---

## 6. Gaps, discrepancies & defects

All three defects marked **Confirmed** were reproduced by a throwaway driver class during this audit. It was not committed to the repository.

<a id="x-01"></a>**X-01: defect reproduction**
![X-01 defect reproduction](screenshots/X-01_terminal_defect-reproduction.png)

| ID | Severity | Location | Finding | Recommended fix |
| :--- | :---: | :--- | :--- | :--- |
| **G-Q3-3** | **High** (patient safety) | `AbstractMedicalReportProcessor.containsPositiveTerm` lines 87–99 | **Confirmed.** Negation is detected by a 24-character look-back for `"no "`. Any earlier negated phrase therefore cancels a later positive finding: *"No fracture; hemorrhage present"* is classified **NORMAL** instead of CRITICAL. The look-back also matches words that merely end in "no". | Limit negation to the same clause (split on `;`, `.` and `,`) and require word boundaries (`\bno\b`). Add unit tests. |
| **G-Q3-2** | Medium | `ReportUploadManager.detectDeclaredCategory` line 74 | **Confirmed.** `declared.contains("CT")` matches any word containing "CT", so a report declared as `PATHOLOGY SECTION` is classified **RADIOLOGY**. The RADIO check also runs before the PATH check. | Match whole tokens (`\bCT\b`) or exact enum names, and check explicit `type` values first. |
| **G-Q2-2** | Medium | `DefaultResumeParser.parse` line 23; `ResumeScreeningService.screenCandidate` line 71 | **Confirmed.** `requiredSkills == null` throws a raw `NullPointerException`. It bypasses the domain exceptions and writes no audit entry, which contradicts `CODE_QUALITY_REPORT.md` line 16 ("guard clauses … required skills"). | Validate `requiredSkills` in the fail-fast block (lines 61–68) and throw a `ResumeScreeningException` subclass. |
| **G-Q3-1** | Medium (rubric) | `ReportCategory` lines 8–12; `ReportUploadManager` lines 67–92; `ReportProcessorRegistry.createDefault` lines 36–41 | Adding a category means editing an enum and a hard-coded keyword detector, which partly defeats "add new categories without significantly modifying existing code". | Let each processor declare its own keywords (for example `matches(Map fields)`), so detection goes through the registry. |
| **G-Q1-1** | Medium (rubric) | `Q1…/docs/TDD_NOTES.md` lines 1–18 vs. git history | Three Red-Green-Refactor cycles are described, but Q1 arrived in one commit (`8704f11`). Every repository commit is timestamped 09:41, so the history shows no failing-test → passing → refactor sequence. | Record future TDD work as separate `test:` (red), `feat:` (green) and `refactor:` commits, or attach screenshots of the failing tests. |
| **G-Q1-2** | Low (rubric) | Git history ([Q1-11](#q1-11)) | The branches were merged locally and pushed. The screenshots show no GitHub pull requests or reviews, and there is a single author. "Collaborative development" therefore rests only on the branch structure. | Open PRs from the `feature/*` branches and merge through GitHub. |
| **G-Q2-1** | Medium (rubric) | `Q2…/docs/REFACTORING_REPORT.md` line 4 | The report says no legacy code was supplied, so the author wrote the "before" class. The exam says students *"are provided with the existing source code"*. If the instructor's code exists, the refactoring is not measured against it. | Confirm with the instructor. If the original code exists, add it and map the smells to it. |
| **G-Q2-3** | Low | `DefaultResumeParser` line 34 | `contains("bs ")` treats words such as "jobs " or "labs " as an Education section, so incomplete resumes can pass the completeness check. | Use word-boundary patterns (`\bbs\b`, `\bb\.?s\.?c\b`). |
| **G-Q2-4** | Low (docs) | `Q2…/docs/CODE_QUALITY_REPORT.md` lines 10–16, 32; `Q1…/docs/CODE_QUALITY.md` line 19 | The listed rule IDs (S3776, S1104, S109, S1181) are a manual mapping. The tool actually reported S1598, S106 ×2, S4507, S3358 and S112 on the legacy file, plus S2139 ×2 on the service. Both docs also still say no SonarQube is available. | Replace the tables with the real findings and link the before/after screenshots. |
| **G-Q2-5** | Low (Windows) | `ResilientAiEvaluator` line 65 | The em dash in the fallback summary prints as `�` on the Windows console's default code page ([Q2-14](#q2-14)). | Use ASCII `-`, or run with `-Dstdout.encoding=UTF-8`. |
| **G-Q2-6** | Low (privacy) | `CandidateValidator` line 27 | The invalid email is included in the exception message, which then lands in the audit trail as personal data. | Mask or leave out the value. |
| **G-Q2-7** | Low (coverage) | `CandidateValidator` lines 20–25; `ResumeValidator` lines 16–18, 45–50; `ResilientAiEvaluator` line 29 | Untested branches: blank ID or name, null upload, missing Experience, no recognisable skill, negative `maxRetries`. Also, `ResilientAiEvaluator` line 43 retries only `AiEvaluationException`; any other `RuntimeException` from the AI bypasses the fallback. | Add parameterised tests, and decide whether to wrap unexpected runtime errors. |
| **G-Q1-3** | Low (docs) | `Q1…/GIT_WORKFLOW.md` lines 3, 35–44; `Q1…/.github/workflows/ci.yml` | The guide says to push Q1 as its own repository and refers to the nested workflow. GitHub never runs that nested file; the root `ci.yml` is the real pipeline. | Point the guide at the monorepo and delete or label the nested workflow. |
| **G-Q1-4** | Low | `RegistrationPipeline.submitAsync` lines 65–71 | There is a time-of-check/time-of-use gap: if `close()` runs between the `closed` check and `submit`, the caller gets a synchronous `RejectedExecutionException` rather than a failed future. | Wrap `submit` in try/catch and fail the future instead. |
| **G-Q3-4** | Low | `ResultManager.storeResult` line 28; `ReportUploadManager` line 53 | Two files with the same `report_id` silently overwrite each other. A missing ID becomes a random UUID, so reruns aren't deterministic. | Use `putIfAbsent` and record the duplicate as an error. |
| **G-Q3-5** | Low | `MedicalReportAnalysisService` constructor lines 41–43 | The collaborators are not null-checked, unlike in Q1 and Q2. | Use `Objects.requireNonNull`. |
| **G-Q3-6** | Low (docs) | `Main.java` lines 53–54 | "Parallel speedup vs ~1350 ms sequential" is a fixed estimate (`size × 150 ms`), not a measured sequential run. | Label it as an estimate, or time a single-thread run. |
| **G-Q3-7** | Info | Whole Q3 project | There are no automated tests or Maven build; CI only compiles and runs the demo (`ci.yml` lines 88–92). The rubric doesn't require these. | Optional: add a `pom.xml` and processor unit tests, especially for G-Q3-2 and G-Q3-3. |

**Security and data handling.** There is no network I/O, no secrets, no persistence and no deserialisation of untrusted objects, so the attack surface is minimal.
- Q3 reads whole files with `Files.readString` (`ReportUploadManager` line 42) with no size limit. This is acceptable for a CLI demo.
- Q2 caps content at 50,000 characters (`ResumeValidator` line 13).
- All shared state is thread-safe:
  - Q1: `ConcurrentHashMap` + locks, and `CopyOnWriteArrayList`
  - Q2: a synchronised list
  - Q3: `ConcurrentHashMap` + a synchronised list
- The sample medical and candidate data is synthetic.

---

## 7. Test coverage & reproduction

| Project | Test classes | Tests | Result (this audit) | Not covered |
| :--- | :--- | :---: | :--- | :--- |
| Q1 | `SessionManagerTest`, `RegistrationPipelineTest` | 8 | ✅ 8 / 0 failures | Producer interrupt path (`RegistrationPipeline` lines 87–90); `findBySessionId`; `countByStatus` (demo only) |
| Q2 | `ValidationAndBoundaryTest`, `TestDoublesTest`, `ResilientAiEvaluatorTest`, `ResumeScreeningIntegrationTest` | 48 | ✅ 48 / 0 failures | See G-Q2-7 |
| Q3 | — | 0 | Demo run only ✅ | Everything (G-Q3-7) |

**Reproduction commands (Windows PowerShell):**
```powershell
cd Q1_Event_Registration_System;      mvn -B test package; java -jar target\event-registration-system-1.0.0.jar
cd ..\Q2_Resume_Screening_System;     mvn -B test package; java -ea -cp target\classes com.se423l.resume.Main
cd ..\Q3_Medical_Report_Analysis_System; powershell -ExecutionPolicy Bypass -File .\build-and-run.ps1
```

---

## 8. Evidence index

### 8.1 Existing screenshots (`SS of Projects/`)

| File | Shows | Used in |
| :--- | :--- | :--- |
| `Screenshot 2026-12-21 095059.png` | GitHub Actions: 1 run, "SE423L Final Lab CI", green, commit `5cce720` | §3.d |
| `Screenshot 2026-12-21 095249.png` | Run #1 summary: 3/3 jobs succeeded, 46 s, 2 artifacts, 6 Node-20/`setup-java@v4` deprecation warnings (fixed in `7239014`) | §3.d |
| `Screenshot 2026-12-21 095738.png` | Insights → Network: 3 feature branches merged into `main` | §3.d |
| `Screenshot 2026-12-21 100630.png` | IDE: `ResumeScreeningService.java` with "No problems detected" (before SonarQube for IDE was active) | Superseded by `101303` |
| `Screenshot 2026-12-21 101232.png` | SonarQube for IDE: 8 problems (6 legacy, 2 service) | §4.a, §4.c |
| `Screenshot 2026-12-21 101303.png` | The same 8 problems, with the S2139 code visible | §4.a |
| `Screenshot 2026-12-21 101340.png` | SonarQube for IDE with `SessionManager.java` open, no Q1 findings | §3.c |

### 8.2 Missing evidence (the student should capture these)

1. **A GitHub Actions run for commit `7239014`**, showing the v5 actions with no deprecation warnings. It could not be checked from the audit machine because the `gh` CLI isn't installed.
2. **SonarQube for IDE "after" screenshot** showing 0 problems on `ResumeScreeningService.java` and the moved legacy file. Close the stale tab for the old path `legacy-baseline\LegacyResumeScreener.java` first.
3. **Proof of the TDD red step for Q1**: a failing-test screenshot, or a red-commit history (G-Q1-1).
4. **Pull requests**, if collaborative development is assessed through PRs (G-Q1-2).

### 8.3 Screenshots generated for this report (`AUDIT_REPORT/screenshots/`)

| ID | File | Section |
| :--- | :--- | :--- |
| Q1-01 … Q1-08 | Code: `SessionManager` lock, pipeline executors, CompletableFuture producer-consumer, shutdown, `RegistrationService`, tests, `ci.yml` | §3 |
| Q1-09 … Q1-11 | Terminal: Maven tests, concurrency demo, git graph | §3 |
| Q2-01 … Q2-12 | Code: legacy smells, service, resilient AI, validators, `ResumeFormat`, scoring, EP/BVA, stub, spy/mock, integration, null-skills gap | §4, §6 |
| Q2-13 … Q2-14 | Terminal: Maven tests, screening demo | §4 |
| Q3-01 … Q3-08 | Code: interface, abstract template, registry, executor, upload module, category-detection defect, negation defect, `ResultManager` | §5, §6 |
| Q3-09 … Q3-10 | Terminal demo; rendered class diagram | §5 |
| X-01 | Terminal: defect reproduction | §6 |

Defect excerpts for §6 (red marks the faulty lines):

![Q3-06 category detection defect](screenshots/Q3-06_ReportUploadManager_category-detection-defect.png)
![Q3-07 negation defect](screenshots/Q3-07_AbstractMedicalReportProcessor_negation-defect.png)
![Q2-12 null skills gap](screenshots/Q2-12_DefaultResumeParser_null-skills-gap.png)
