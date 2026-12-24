<div align="center">

<p><a href="README.md">English</a> • <a href="README.ko.md">한국어</a> • <a href="README.ja.md">日本語</a> • <a href="README.zh-CN.md">简体中文</a> • <a href="README.pt-BR.md">Português</a> • <a href="README.es.md">Español</a> • <strong>Deutsch</strong></p>

<img src="docs/assets/logo.png" alt="Pocket Agent" width="108" />

# Pocket Agent

**Skydive für Mobilgeräte — für jede KI.**  
Ein quelloffener On-Device-KI-Agent für Android: funktioniert komplett auf dem Smartphone, ohne PC, ohne ADB, ohne Root und ohne eigenen Server.

<a href="https://manojdevarajulu.github.io/PocketAgent/de/">Webseite</a> •
<a href="https://github.com/ManojDevarajulu/PocketAgent/releases/latest">APK herunterladen (Android 11+)</a> •
<a href="LICENSE">AGPL-3.0-Lizenz</a>

</div>

---

## Was ist Pocket Agent?

Die meisten mobilen KI-Agenten benötigen einen PC mit Python, `adb` und USB-Kabel.  
**Pocket Agent läuft direkt auf deinem Smartphone.** Tippe auf die schwebende Bubble oder die Schnelleinstellungs-Kachel, sprich oder tippe deine Aufgabe, und die App steuert deine Apps über Androids `AccessibilityService`.

---

## Wichtigste Merkmale

* 🎯 **Schwebende Bubble über jeder App**: Direkt aus dem aktuellen Bildschirm starten, ohne in eine Chat-App zu wechseln.
* 🛡️ **Deterministisches Safety Gate**: Fest codierte Kotlin-Regeln, die kein KI-Modell abschwächen kann:
  * Banking-, Zahlungs-, Krypto-, Passwort-Manager- und System-Einstellungs-Apps sind **standardmäßig gesperrt**.
  * Irreversible Aktionen (*Bezahlen*, *Senden*, *Löschen*, *Bestellen*) stoppen und verlangen deine **ausdrückliche Bestätigung**.
  * Passwortfelder werden ausgeblendet und API-Schlüssel per **Android Keystore AES-256 GCM** verschlüsselt.
* 🔁 **Route Replay & Action Receipt**: Speichert sichere Navigationspfade für wiederkehrende Aufgaben und zeigt danach eine Übersicht über Schritte, Zeiten und Safety-Gate-Prüfungen.
* 🔊 **Freihändige Sprachsteuerung**: Aufgaben per Sprache starten, Rückmeldungen anhören und per Sprache freigeben.
* 🔌 **BYOK (Eigener API-Key)**: Unterstützt **Gemini**, **Claude (Anthropic)**, **OpenAI**, **Groq**, **DeepSeek**, **OpenRouter** sowie lokales **Ollama** über HTTPS.

---

## Schnellinstallation (APK)

> [!IMPORTANT]
> **Play Protect zeigt möglicherweise `"App zur Gerätesicherheit blockiert"` an.**  
> Android blockiert standardmäßig jede über Browser, Messenger oder Dateimanager installierte APK, die `AccessibilityService` anfordert — das betrifft die Berechtigung und ist kein Problem von Pocket Agent.  
> **Empfohlen:** Installation über **[Obtainium](https://github.com/ImranR98/Obtainium/releases/latest)** (`https://github.com/ManojDevarajulu/PocketAgent`) oder via `adb install -r pocket-agent-v0.2.0.apk`.  
> **Falls "Trotzdem installieren" fehlt:** SHA-256-Prüfsumme verifizieren, im **Play Store → Profil → Play Protect → Einstellungen** kurz **Apps mit Play Protect scannen** deaktivieren, APK installieren und sofort wieder aktivieren.

---

## Dokumentation & Lizenz

* Vollständige Doku (EN): [README (English)](README.md) · [Architektur](docs/ARCHITECTURE.md) · [Sicherheitsmodell](docs/SECURITY_MODEL.md) · [Bench](bench/README.md) · [OpenPhoneUse-Vergleich](docs/COMPETITOR_GAP.md)
* Lizenz: [**GNU Affero General Public License v3.0 (AGPL-3.0)**](LICENSE) · [Nutzungsrichtlinien](ACCEPTABLE_USE.md)
