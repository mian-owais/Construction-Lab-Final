# TDD Notes (Red-Green-Refactor) — SE423L Q1

Feature developed with Test-Driven Development: **Atomic Duplicate Prevention & Session Capacity Enforcement** (`SessionManager.tryReserveSeat`).

## Cycle 1 — Valid & Duplicate Registration
- **RED (Failing Test):** Wrote `shouldRejectDuplicateRegistration()` expecting the first call for `(P-1, SES-1)` to return `CONFIRMED` and the second call to return `DUPLICATE_REJECTED`, while `getRegisteredCount("SES-1")` remained `1`. Before implementation, `tryReserveSeat` threw `UnsupportedOperationException` / returned `CONFIRMED` unconditionally.
- **GREEN (Minimal Implementation):** Added a `Set<String> enrolledParticipants` per session and returned `DUPLICATE_REJECTED` when `enrolledParticipants.contains(participantId)` was true. Test passed.
- **REFACTOR:** Replaced raw string checks and exposed mutable collections with immutable `ConferenceSession` and `Participant` value objects validating invariants at construction time.

## Cycle 2 — Session Capacity Overflow
- **RED (Failing Test):** Wrote `shouldRejectWhenSessionIsFull()` asserting a 3rd distinct participant attempting to book a 2-seat session receives `SESSION_FULL` and `getRemainingSeats("SES-2") == 0`.
- **GREEN (Minimal Implementation):** Added `if (enrolledParticipants.size() >= session.getCapacity()) return RegistrationStatus.SESSION_FULL;`. Test passed.
- **REFACTOR:** Extracted outcome messaging cleanly into `RegistrationService.describeOutcome(status, sessionId)` via a Java 17 exhaustive `switch` expression.

## Cycle 3 — Race Condition Under High Concurrency
- **RED (Failing Test):** Added `shouldNeverExceedCapacityUnderHighConcurrency()` (100 threads racing via `CountDownLatch` for 10 seats) and `shouldPreventDuplicateUnderConcurrency()` (50 simultaneous duplicate attempts). An unsynchronized `HashSet` fails intermittently with over-booking (`confirmed > 10`) or corrupted size.
- **GREEN (Minimal Implementation):** Guarded the check-then-act critical section (`contains` → `size >= capacity` → `add`) inside a `ReentrantLock` acquired with `try { ... } finally { lock.unlock(); }`. Both stress tests passed deterministically.
- **REFACTOR:** Moved the lock inside a private `SessionSlot` class (one lock per session inside a `ConcurrentHashMap`) instead of locking the entire `SessionManager`, eliminating cross-session contention while preserving strict per-session atomicity.
