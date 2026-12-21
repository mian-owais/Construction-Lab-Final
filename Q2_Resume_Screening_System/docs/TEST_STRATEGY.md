# Test Strategy — AI-Based Resume Screening System (Q2)

## 1. Equivalence Partitioning (EP) & Boundary-Value Analysis (BVA) Matrix

| Input Parameter | Technique | Partition / Boundary Values Tested | Expected Outcome | Test Class |
| :--- | :--- | :--- | :--- | :--- |
| Experience years (`[0, 40]`) | BVA | `-5, -1` (below min) | `InvalidCandidateException` | `ValidationAndBoundaryTest` |
| Experience years (`[0, 40]`) | BVA | `0, 1, 20, 39, 40` (valid) | Accepted | `ValidationAndBoundaryTest` |
| Experience years (`[0, 40]`) | BVA | `41, 60` (above max) | `InvalidCandidateException` | `ValidationAndBoundaryTest` |
| Candidate email | EP | `""`, `"   "`, `"plainaddress"`, `"user@"`, `"@domain.com"`, `"user@domain"` | `InvalidCandidateException` | `ValidationAndBoundaryTest` |
| Candidate object | EP | `null` | `InvalidCandidateException` | `ValidationAndBoundaryTest` |
| File format | EP | `.txt`, `.PDF`, `.Docx` (supported, case-insensitive) | Accepted | `ValidationAndBoundaryTest` |
| File format | EP | `.exe`, `.png`, `.csv`, no extension, `""` | `UnsupportedFormatException` | `ValidationAndBoundaryTest` |
| Resume content length (`[20, 50000]`) | BVA | `0, 1, 19` (below min), `50001` (above max) | `IncompleteResumeException` | `ValidationAndBoundaryTest` |
| Resume content length (`[20, 50000]`) | BVA | `20, 21, 500, 50000` (valid) | Accepted | `ValidationAndBoundaryTest` |
| Classification threshold (`50.0`, `70.0`) | BVA | `0.0, 49.99` → `REJECTED`; `50.0, 69.99` → `UNDER_REVIEW`; `70.0, 100.0` → `SHORTLISTED`; `fallback=true` → `MANUAL_REVIEW_FALLBACK` | Exact status match | `ValidationAndBoundaryTest` |

## 2. Test Doubles Matrix (`TestDoublesTest.java`)

| Test Double | Implementation | Purpose |
| :--- | :--- | :--- |
| **Stub** | Hand-written `FixedScoreAiStub` implementing `AiEvaluator` | Supplies a deterministic score (`80.0`) without calling external services so total weighted score calculation (`84.0`) can be verified cleanly. |
| **Spy** | `Mockito.spy(new DefaultResumeParser())` | Executes real parsing logic while verifying `parse(...)` was called exactly once with expected arguments. |
| **Mock** | `Mockito.mock(AiEvaluator.class)` & `Mockito.mock(ResumeParser.class)` | Verifies interaction contracts: `ArgumentCaptor` checks parsed skills sent to AI; `verify(..., never())` proves fail-fast validation short-circuits before parsing or AI calls. |

## 3. Resilience & Integration Tests
- **`ResilientAiEvaluatorTest`**: Confirms recovery after 1 transient AI failure (logs `AI_RETRY`) and safe fallback after exhausting `maxRetries` (returns `MANUAL_REVIEW_FALLBACK` score `50.0` and logs `AI_FALLBACK_TRIGGERED`).
- **`ResumeScreeningIntegrationTest`**: Exercises the complete wired pipeline (`CandidateValidator` + `ResumeValidator` + `DefaultResumeParser` + `ResilientAiEvaluator` + `WeightedScoringPolicy` + `InMemoryAuditTrail`) across shortlist, unsupported format, incomplete resume, and AI outage paths.

## 4. Running Tests
```powershell
cd Q2_Resume_Screening_System
mvn -o test
```
Assertions are explicitly enabled in `pom.xml` (`<enableAssertions>true</enableAssertions>`) so Java `assert` invariant checks run during Surefire execution.
