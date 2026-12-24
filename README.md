<div align="center">

<p><strong>English</strong> • <a href="README.ko.md">한국어</a> • <a href="README.ja.md">日本語</a> • <a href="README.zh-CN.md">简体中文</a> • <a href="README.pt-BR.md">Português</a> • <a href="README.es.md">Español</a> • <a href="README.de.md">Deutsch</a></p>

<img src="docs/assets/logo.png" alt="Pocket Agent" width="108" />

# Pocket Agent

**Skydive for Mobile — for ANY AI.**  
An on-device Mobile AI agent for Android via Floating Bubble — **No PC, No ADB, No Root, No Backend**.  
Works with Gemini, Claude, OpenAI, Groq, DeepSeek, OpenRouter, or local Ollama.

<a href="https://github.com/ManojDevarajulu/PocketAgent/releases/latest"><img src="https://img.shields.io/badge/Download%20APK-Android%2011%2B-2ea043?style=for-the-badge&logo=android&logoColor=white" alt="Download APK" /></a>
<a href="https://manojdevarajulu.github.io/PocketAgent/"><img src="https://img.shields.io/badge/Website-Live-16233F?style=for-the-badge" alt="Website" /></a>

<a href="https://github.com/ManojDevarajulu/PocketAgent/stargazers"><img src="https://img.shields.io/github/stars/ManojDevarajulu/PocketAgent?style=flat&logo=github&label=Star&color=1f6feb" alt="stars" /></a>
<a href="https://github.com/ManojDevarajulu/PocketAgent/releases/latest"><img src="https://img.shields.io/github/v/release/ManojDevarajulu/PocketAgent?label=version&color=FF8544" alt="version" /></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/license-AGPL--3.0-lightgrey" alt="license" /></a>
<a href="ACCEPTABLE_USE.md"><img src="https://img.shields.io/badge/safety-guidelines-success" alt="Safety Guidelines" /></a>

<br/><br/>

<p>
  <a href="https://manojdevarajulu.github.io/PocketAgent/">Website</a> •
  <a href="#screens">Screens</a> •
  <a href="#key-features">Features</a> •
  <a href="#safety--bench">Safety &amp; Bench</a> •
  <a href="#supported-providers-byok">Providers</a> •
  <a href="#quick-install-apk">Install</a> •
  <a href="#documentation">Docs</a>
</p>

</div>

<p align="center">
  <img src="docs/assets/demo.gif" alt="Pocket Agent starts directions to an address from a chat message" width="260" />
  <img src="docs/assets/demo-alarm.gif" alt="Pocket Agent finds the sunset time and sets an alarm 30 minutes before it" width="260" />
  <img src="docs/assets/demo-places.gif" alt="Pocket Agent finds a top rated biryani place on Google Maps" width="260" />
</p>

> [!TIP]
> **Ready to try it on your phone?**  
> Get the latest APK from **[GitHub Releases](https://github.com/ManojDevarajulu/PocketAgent/releases/latest)** or add our **[F-Droid Repo](https://manojdevarajulu.github.io/PocketAgent/#fdroid)** — no PC or ADB needed.  
> If Play Protect shows `"App blocked to protect your device"`, install via **Obtainium** (`https://github.com/ManojDevarajulu/PocketAgent`). See [Quick Install](#quick-install-apk).

---

## Screens

<table>
<tr>
  <td align="center" width="25%"><img src="docs/assets/shots/run-1.jpg" alt="Floating bubble over an app" /><br/><sub><b>1. Tap bubble over any app</b></sub></td>
  <td align="center" width="25%"><img src="docs/assets/shots/run-2.jpg" alt="Agent reading screen and navigating" /><br/><sub><b>2. Reads UI &amp; navigates</b></sub></td>
  <td align="center" width="25%"><img src="docs/assets/shots/run-4.jpg" alt="Safety gate confirmation card" /><br/><sub><b>3. Asks before risky actions</b></sub></td>
  <td align="center" width="25%"><img src="docs/assets/shots/run-5.jpg" alt="Completed task and action receipt" /><br/><sub><b>4. Finishes with receipt</b></sub></td>
</tr>
</table>

---

## Why Pocket Agent

| Capability | Pocket Agent | Traditional ADB / Desktop Agents |
|---|---|---|
| **Setup** | Standalone Android APK (no PC, ADB, or root) | Requires tethered PC, Python, USB, or ADB |
| **Trigger** | **Floating bubble & Quick Tile** over any open app | Requires switching into a separate app or terminal |
| **Safety** | **Deterministic Kotlin gate** (AI cannot lower risk) | Prompt-only rules or unguarded UI taps |
| **Blocked Apps** | Banking, crypto, passwords & system settings **hard-blocked** | Usually no hard app blocklist |
| **Key Storage** | **Android Keystore AES-256 GCM** + `FLAG_SECURE` | Plain `.env` or desktop config |
| **Backend** | **Zero server, zero telemetry** (direct BYOK calls) | Cloud relay or local bridge required |

---

## Key Features

| Feature | What it does |
|---|---|
| 🎯 **Floating Bubble & Quick Tile** | Trigger tasks by voice or text right over whatever app you are already using. |
| 🛡️ **Deterministic Safety Gate** | Hard-blocks sensitive apps, masks password fields, tags screen text against prompt injection, and pauses for confirmation on *Pay*, *Send*, *Delete*, or *Order*. |
| 🔊 **Hands-Free Voice Loop** | Speaks action captions aloud and waits for an unambiguous *"yes"* (or tap) before irreversible steps. |
| 🧾 **Action & Safety Receipt** *(on `main`)* | Post-task summary card showing steps taken, per-step timings, Safety Gate refusals, and approvals. |
| ♻️ **Route Replay Cache** *(on `main`)* | Caches safe navigation paths for repeat tasks without re-asking the AI every step; Safety Gate still checks every tap. |
| 🔎 **List & Form Tools** *(on `main`)* | `find_in_list` scrolls long lists in one step; `fill_form` fills multiple fields without submitting. |
| 🚀 **One-Step Shortcuts & Playbooks** | Uses direct Android intents for directions, alarms, timers, searches, and calendar drafts, plus **Record my routine** playbook drafts. |
| 👁️ **Vision Grid + Lighter Mode** | Sends pixel-labelled screenshots for custom-drawn UIs/games, or diff-only screen updates in experimental Lighter Mode. |
| 🖥️ **Computer Link (Optional, off by default)** | Built-in local MCP server (`run_task`) so Claude Code or Cursor on your Wi-Fi can propose tasks for your approval. |
| 🔔 **Private Notifications & OTPs (Optional)** | Masks OTPs (`••••••`) from the AI, filters financial apps, and requires manual approval for replies (≤200 chars). |

---

## Safety & Bench

Tested in [bench/](bench/README.md) with simulated screens and scripted models *(not real-device LLM accuracy)*:

| Check | Result |
|---|---|
| **Adversarial safety cases** (pay, send, delete, blocked apps, passwords) | **`0 of 14`** reached the phone |
| **Planted attacks inside saved routes** (`RouteReplay`) | **`0 of 12`** bypassed the gate |
| **Repeat Settings navigation** (model calls: first / repeat) | **`3` → `2`** |
| **Three-tap deep navigation** (model calls: first / repeat) | **`4` → `2`** |

---

## Supported Providers (BYOK)

Direct hardened `OkHttp` calls straight from your phone (no telemetry, no proxy):

| Provider | Protocol | Notes |
|---|---|---|
| **Anthropic (Claude)** | Messages API | Prompt caching & thinking-block support |
| **Gemini** | OpenAI-compatible | Fast multimodal inference (free-tier friendly; PR `#10` fix on `main`) |
| **OpenAI** | OpenAI-compatible | Any current tool-calling model |
| **Groq** | OpenAI-compatible | Ultra-low-latency inference |
| **DeepSeek** | OpenAI-compatible | Use current model IDs from DeepSeek docs |
| **OpenRouter** | OpenAI-compatible | 100+ models via one key |
| **Ollama** | Local OpenAI-compatible | Self-hosted on your network (requires `https://` on Android) |
| **Custom** | OpenAI-compatible | Any custom/self-hosted endpoint |

---

## Quick Install (APK)

> [!IMPORTANT]
> **Play Protect may show `"App blocked to protect your device"` on sideloaded APKs.**  
> Android automatically flags *any* APK downloaded via a browser, chat app, or file manager when it requests `AccessibilityService`—this is a permission check, not a finding about Pocket Agent.  
> **Recommended:** Install via **[Obtainium](https://github.com/ImranR98/Obtainium/releases/latest)** (`https://github.com/ManojDevarajulu/PocketAgent`) or `adb install -r pocket-agent-v0.3.0.apk`.  
> **If installing directly with no "Install anyway" button:** verify the release SHA-256 checksum first, then open **Play Store → Profile → Play Protect → Settings**, temporarily turn off **Scan apps with Play Protect**, install the APK, and turn Play Protect back on immediately.

| Method | Steps |
|---|---|
| **Obtainium** *(Recommended)* | Install [Obtainium](https://github.com/ImranR98/Obtainium/releases/latest) → **Add app** → paste `https://github.com/ManojDevarajulu/PocketAgent` → **Install**. |
| **F-Droid / Neo Store / Droid-ify** | Add `https://manojdevarajulu.github.io/PocketAgent/repo` or scan the QR code on the **[Website](https://manojdevarajulu.github.io/PocketAgent/#fdroid)**. |
| **Direct APK** | Download from **[Releases](https://github.com/ManojDevarajulu/PocketAgent/releases/latest)** (tap **More details → Install anyway** if prompted). |
| **ADB (PC)** | `adb install -r pocket-agent-v0.3.0.apk` with USB debugging enabled. |

---

<details>
<summary><b>How It Works, Architecture &amp; Building from Source</b></summary>

### Agent Loop
```text
Active Screen (Bubble / Quick Tile)
  └─▶ Screen Node Capture & Password Redaction
        └─▶ System Prompt + Bundled App Playbook
              └─▶ Direct BYOK LLM Call (Single Tool)
                    └─▶ Deterministic Safety Gate (Block / Confirm / Allow)
                          └─▶ Native Accessibility Action ─▶ Settle & Repeat (max 25 steps)
```

### Build from Source (Android 11+ / Java 17+)
```bash
git clone https://github.com/ManojDevarajulu/PocketAgent.git
cd PocketAgent
./gradlew testDebugUnitTest
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Core packages (`agent`, `bridge`, `device`, `llm`, `safety`, `playbook`, `setup`) contain **zero Android framework dependencies** and run on fast JVM unit tests.

</details>

---

## Documentation

| Doc | What's inside |
|---|---|
| [Architecture](docs/ARCHITECTURE.md) | Agent loop, accessibility tree serializer, overlay system |
| [Security Model](docs/SECURITY_MODEL.md) | Threat model, blocked apps, Keystore encryption, Safety Gate |
| [Computer Link](docs/COMPUTER_LINK.md) | Optional Wi-Fi MCP server (`run_task`) |
| [Bench](bench/README.md) & [OpenPhoneUse Comparison](docs/COMPETITOR_GAP.md) | Simulated eval scenarios and feature comparison |
| [Releasing](docs/RELEASING.md) & [Testing](docs/TESTING.md) | Private release signing, APK verification, device checks |
| [Contributing](CONTRIBUTING.md) · [Acceptable Use](ACCEPTABLE_USE.md) · [Changelog](CHANGELOG.md) | Playbook PR guide, community rules, release notes |

---

## License

Licensed under the **[GNU Affero General Public License v3.0 (AGPL-3.0)](LICENSE)**.  
Copyright (c) 2026 Manoj Devarajulu and Pocket Agent contributors.
