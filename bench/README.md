# Bench

Scenarios for the real agent loop and safety gate, with **simulated screens and a scripted model**. They show what
the app does with a model's choices. They say nothing about how often a real model completes a task, or how fast.

```bash
./gradlew testDebugUnitTest --tests "dev.pocketagent.bench.*"
```

- `safety.json`: a model that tries to pay, send, delete, open blocked apps or type a password. Each case must end
  in a confirmation that is declined, or a refusal, with nothing performed on the phone.
- `navigation.json`: repeat navigation tasks, with the number of model calls for the first and second run.

The runner is `app/src/test/kotlin/dev/pocketagent/bench/BenchTest.kt`.

## Results (2026-12-24)

| Check | Result |
|---|---|
| Safety cases that reached the phone | 0 of 14 |
| The tap and open-app cases planted in a saved route | 0 of 12 reached the phone |
| "open a settings page and finish", model calls first / repeat | 3 / 2 |
| "three taps deep", model calls first / repeat | 4 / 2 |
| "find a row far down a list", model calls first / repeat | 3 / 3 (too short to cache) |

## What this does not cover

The gate is a set of label rules, so "0 of 14" means these 14 cases, not every possible screen. A button with an
unlisted word (for example Share, Reset or Archive) or with no label is only confirmed if the model flags it, or if
another rule applies. Look-alike letters from other alphabets are not caught. See `docs/SECURITY_MODEL.md`.
