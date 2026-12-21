# Code Quality Notes (SonarQube / SonarLint Readiness) — SE423L Q1

## Static Analysis Rules Checked

| Rule / Category | How Q1 Satisfies It |
| :--- | :--- |
| **Lock Release Safety (`java:S2222`)** | Every `ReentrantLock.lock()` in `SessionManager.SessionSlot` is paired with `unlock()` inside a `finally` block. |
| **Interrupt Handling (`java:S2142`)** | Every `catch (InterruptedException ex)` immediately restores the interrupt flag via `Thread.currentThread().interrupt()` before exiting cleanly. |
| **Resource / Thread Leak Prevention** | `RegistrationPipeline` implements `AutoCloseable`; consumers terminate via explicit poison pills and both `ExecutorService` pools call `shutdown()` + `awaitTermination()` (with `shutdownNow()` fallback). |
| **Encapsulation & Immutability (`java:S2384`)** | Domain classes (`Participant`, `ConferenceSession`, `RegistrationRequest`, `RegistrationRecord`) are `final` with `private final` fields; repository queries return unmodifiable snapshots. |
| **No Swallowed Exceptions (`java:S1166` / `java:S108`)** | Unexpected consumer runtime exceptions are mapped explicitly to `RegistrationStatus.FAILED` records rather than swallowed. |
| **No Busy-Waiting (`java:S2276`)** | Producers/consumers block efficiently on `ArrayBlockingQueue.put()` / `take()` and tests coordinate via `CountDownLatch`. |

## Running SonarQube Scan (Optional — When Server Is Available)
```powershell
mvn -o test package
sonar-scanner -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<YOUR_TOKEN>
```
> **Note:** No local SonarQube server is installed in this sandbox environment. Use VS Code **SonarLint** on `Q1_Event_Registration_System/` or point `sonar-scanner` at your lab/Cloud SonarQube server for a live screenshot.
