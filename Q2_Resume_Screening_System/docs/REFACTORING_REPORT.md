# Refactoring Report — AI-Based Resume Screening System (Q2)

## Baseline Assumption
No legacy Java source file was provided in the workspace at the start of the exam task. A faithful baseline reference was created at [`legacy-baseline/com/se423l/resume/legacy/LegacyResumeScreener.java`](../legacy-baseline/com/se423l/resume/legacy/LegacyResumeScreener.java) (excluded from Maven `src/main/java` so the refactored project builds cleanly) to demonstrate every code smell described in Q2 and document concrete Before → After improvements.

## Identified Code Smells & Applied Refactorings

| # | Code Smell (Before) | Location in Legacy Baseline | Refactoring Technique | After (Refactored Package) |
| :- | :--- | :--- | :--- | :--- |
| 1 | **Long Method / God Class** | `LegacyResumeScreener.screenResume()` handled validation, format checking, parsing, AI call, scoring, storage, and `System.out` printing in one method. | **Extract Class** + **Single Responsibility Principle (SRP)** | Split into cohesive classes: `CandidateValidator`, `ResumeValidator`, `DefaultResumeParser`, `HeuristicAiEvaluator`, `WeightedScoringPolicy`, `InMemoryAuditTrail`, and thin orchestrator `ResumeScreeningService`. |
| 2 | **Duplicated Code** | Extension checking (`endsWith(".txt") ...`) and skill-matching loops were copy-pasted in both `screenResume()` and `batchScreen()`. | **Extract Method / Consolidate into Value Object & Policy** | Centralized format checking in `ResumeFormat.fromFileName(...)` and skill extraction/scoring inside `DefaultResumeParser` + `WeightedScoringPolicy`. |
| 3 | **Feature Envy & Tight Coupling** | Directly instantiated concrete `SimpleAiClient` inside the screener and manipulated raw `HashMap<String, Object>` records everywhere. | **Extract Interface** + **Dependency Injection (DIP)** | Introduced `ResumeParser`, `AiEvaluator`, `ScoringPolicy`, and `AuditLogger` interfaces injected via constructor; enables test doubles (stub, spy, mock) and future AI client swaps. |
| 4 | **Poor Encapsulation & Magic Numbers** | Public mutable fields (`public List<Map<String,Object>> history`, `public String lastError`), raw numeric weights (`0.5`, `0.2`, `0.3`), and thresholds (`70`, `50`). | **Encapsulate Field**, **Replace Magic Number with Named Constant**, **Introduce Value Object** | Immutable domain objects (`CandidateInfo`, `ParsedResume`, `ScreeningResult`, `AuditEvent`) returning unmodifiable defensive copies; named constants in `WeightedScoringPolicy`, `CandidateValidator`, `ResumeValidator`. |
| 5 | **Swallowed Exceptions & Weak Error Handling** | `catch (Exception e) { e.printStackTrace(); return 0; }` and magic `-1` return values hid failures and dropped applications silently. | **Replace Error Code with Exception**, **Guard Clauses**, **Decorator (Retry/Fallback)** | Domain exception hierarchy (`InvalidCandidateException`, `IncompleteResumeException`, `UnsupportedFormatException`, `AiEvaluationException`), explicit **fail-fast** validation, **fail-safe** `ResilientAiEvaluator` with retry + audit trail, `java.util.logging`, and `assert` for internal invariants. |

## Quality Comparison Summary

| Dimension | Legacy Baseline | Refactored Design |
| :--- | :--- | :--- |
| Cohesion | Low (one class mixes 6+ responsibilities) | High (each package/class owns one responsibility) |
| Coupling | High (concrete `SimpleAiClient`, raw `HashMap`) | Low (interfaces injected via constructor) |
| Testability | Hard (cannot mock AI client or inspect audit trail) | Easy (cleanly verified via stubs, spies, mocks, and integration tests) |
| Error Handling | Magic `-1`/`0`, swallowed stack traces | Explicit fail-fast exceptions + fail-safe AI fallback + audit trail |
| Extensibility | Requires editing monolithic method | Swap `AiEvaluator`, `ResumeParser`, or `ScoringPolicy` without touching service |
