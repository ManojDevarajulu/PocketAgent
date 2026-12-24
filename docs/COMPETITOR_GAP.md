# Pocket Agent vs OpenPhoneUse

Compared on 2026-12-24 by reading the source of [joungminsung/OpenPhoneUse](https://github.com/joungminsung/OpenPhoneUse)
(MIT, commit `db3a107`). Neither app was run side by side, so nothing here compares speed or success rate.

| Area | Pocket Agent | OpenPhoneUse |
|---|---|---|
| Starting a task | Floating bubble, Quick Settings tile, voice loop with spoken confirmations | Chat app with 4 tabs (Chat, Routines, Memory, Settings), Quick Settings tile, voice and assistant entry points, overlay while running |
| Who decides what is risky | Kotlin rules on the label on screen; the model can only raise the risk | Model declares a risk category, plus recognised payments. Send and change prompts can be switched off; one recoverable delete the user asked for can skip the prompt |
| Blocked apps | Banking, payments, password managers, system settings are never opened or touched | No block list found |
| Key storage | Android Keystore AES-256 GCM | The same: Android Keystore AES-256 GCM |
| Repeating a task | Route cache (new): navigation only, the model still checks the result | `RouteRecorder` / `RouteReplay`: saved routes with text slots, chosen by the model |
| Receipts and timing | Receipt card after each task (new) | `ActionReceipt` only covers ending a timer request early; `StepTimings` goes to logcat |
| Long lists and forms | `find_in_list`, `fill_form` (new) | `ListSearch`, `FormPlan` (web forms with verification of every value) |
| Two-finger gestures | None | Pinch, rotate, two-finger swipe |
| Routines | Recorder that drafts a playbook | Scheduled by time or place |
| Evals | `bench/`: simulated screens, scripted model, safety attacks | Much larger: on-device instrumentation and published model runs (on emulators) |
| Memory, connectors, MCP client, attachments, languages | None (Computer Link is an MCP server only) | All present |
| Licence | AGPL-3.0 | MIT |

## Where Pocket Agent is ahead

- Acting from where you are, without opening a chat.
- A safety decision the model cannot lower, and apps it will not touch.
- A small codebase with four runtime dependencies.

## Gaps left open

- Text slots in routes, so "search for X" can be replayed. Needs a safe way to handle the user's words.
- Time and place routines.
- Pinch and rotate.
- On-device benchmarks with real models. Without them we cannot claim a success rate or a speed.
