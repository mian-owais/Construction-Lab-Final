# Code Quality & Static Analysis Report (Q2)

## Scope
Static code-quality inspection following **SonarQube / SpotBugs** rules comparing the intentionally smelly `legacy-baseline/com/se423l/resume/legacy/LegacyResumeScreener.java` against the refactored production code under `src/main/java/com/se423l/resume/`.

## Findings on Legacy Baseline vs. Refactored Fixes

| Rule Category (Sonar / SpotBugs) | Legacy Baseline Issue | Severity | Refactored Status / Fix |
| :--- | :--- | :--- | :--- |
| **Cognitive Complexity (`java:S3776`)** | `screenResume()` mixed validation, parsing, AI call, scoring, storage, and printing in one block. | Critical | **Resolved:** Decomposed into small cohesive methods and single-purpose classes. |
| **Duplicated Code (`cpd`)** | File extension check and skill-matching loop duplicated between `screenResume()` and `batchScreen()`. | Major | **Resolved:** Centralized in `ResumeFormat.fromFileName(...)` and `WeightedScoringPolicy`. |
| **Public Mutable Fields (`java:S1104`)** | `public List<Map<String, Object>> history` and `public String lastError` exposed internal mutable state. | Major | **Resolved:** All fields are `private final`; collections return unmodifiable defensive copies. |
| **Exception Handling (`java:S1181` / `java:S4507`)** | Caught raw `Exception` and called `e.printStackTrace()`, returning magic value `0`. | Critical | **Resolved:** Specific domain exceptions, `java.util.logging.Logger` structured logging, retry + fail-safe fallback with audit trail. |
| **Standard Output Logging (`java:S106`)** | Core business logic used `System.out.println(...)`. | Minor | **Resolved:** Business classes use `java.util.logging.Logger`; `System.out` is isolated strictly to CLI `Main`. |
| **Magic Numbers (`java:S109`)** | Weights `0.5`, `0.2`, `0.3` and thresholds `70`, `50` hardcoded inline. | Minor | **Resolved:** Extracted to `public static final` constants in `WeightedScoringPolicy` and validators. |
| **Null / Invariant Safety (`NP_NULL_ON_SOME_PATH`)** | No null checks on candidate, upload, or required skills. | Major | **Resolved:** Explicit guard clauses (`Objects.requireNonNull` / domain exceptions) plus `assert` for internal invariants. |

## Running SonarQube Scan (When Server/Scanner Is Available)
A ready-to-use `sonar-project.properties` file is included in the project root.

```powershell
# Compile and run tests first
mvn -o test package

# Option A: SonarQube Scanner CLI (requires running SonarQube server + token)
sonar-scanner -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<YOUR_TOKEN>

# Option B: Maven Sonar plugin (requires online repo or cached plugin + server)
mvn sonar:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<YOUR_TOKEN>
```

> **Note:** No local SonarQube server or `sonar-scanner` binary is installed in this sandbox environment. The table above documents the static analysis review manually mapped to SonarQube/SpotBugs rules; run either command above or open the folder in VS Code with **SonarLint** to capture a live IDE/dashboard screenshot.
