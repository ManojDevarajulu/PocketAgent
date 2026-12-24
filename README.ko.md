<div align="center">

<p><a href="README.md">English</a> • <strong>한국어</strong> • <a href="README.ja.md">日本語</a> • <a href="README.zh-CN.md">简体中文</a> • <a href="README.pt-BR.md">Português</a> • <a href="README.es.md">Español</a> • <a href="README.de.md">Deutsch</a></p>

<img src="docs/assets/logo.png" alt="Pocket Agent" width="108" />

# Pocket Agent

**모바일용 Skydive — 어떤 AI 모델과도 함께.**  
PC, ADB, 루팅, 백엔드 서버 없이 스마트폰에서 바로 실행되는 오픈소스 온디바이스 Android AI 에이전트입니다.

<a href="https://manojdevarajulu.github.io/PocketAgent/">웹사이트</a> •
<a href="https://github.com/ManojDevarajulu/PocketAgent/releases/latest">APK 다운로드 (Android 11+)</a> •
<a href="LICENSE">AGPL-3.0 라이선스</a>

</div>

---

## Pocket Agent란?

대부분의 모바일 AI 에이전트는 PC에 연결된 USB 케이블, Python, `adb`가 필요합니다.  
**Pocket Agent는 스마트폰 안에서 단독으로 실행됩니다.** 화면 위 플로팅 버블이나 빠른 설정 타일을 눌러 음성 또는 텍스트로 지시하면 Android `AccessibilityService`를 통해 앱을 직접 조작합니다.

---

## 핵심 차별점

* 🎯 **어떤 앱 위에서도 즉시 실행**: 채팅 앱으로 전환할 필요 없이 현재 화면 위 플로팅 버블을 눌러 바로 작업을 시작합니다.
* 🛡️ **결정론적 안전 게이트 (Deterministic Safety Gate)**: AI 모델이 낮출 수 없는 Kotlin 코드 규칙이 위험한 동작을 차단합니다.
  * 금융, 결제, 암호화폐, 비밀번호 관리자, 시스템 설정 앱은 **기본 차단**됩니다.
  * *결제(Pay)*, *전송(Send)*, *삭제(Delete)*, *주문(Order)* 등 되돌리기 어려운 동작은 실행 전 **사용자 확인**을 요청합니다.
  * 화면 텍스트를 신뢰할 수 없는 데이터 경계로 감싸 프롬프트 인젝션을 방어하며, API 키는 **Android Keystore AES-256 GCM**으로 암호화됩니다.
* 🔁 **경로 캐시(Route Replay) & 작업 영수증(Action Receipt)**: 반복 탐색 경로를 로컬에 안전하게 캐시해 실행 속도와 토큰 비용을 줄이고, 작업 종료 후 수행 단계와 안전 검사 내역이 담긴 영수증 카드를 보여줍니다.
* 🔊 **핸즈프리 음성 루프**: 음성으로 작업을 지시하고 진행 상황을 들으며 음성으로 승인할 수 있습니다.
* 🔌 **BYOK (Bring Your Own Key)**: **Gemini**, **Claude(Anthropic)**, **OpenAI**, **Groq**, **DeepSeek**, **OpenRouter**, 또는 HTTPS 기반 로컬 **Ollama** 서버를 직접 연결할 수 있습니다.

---

## 빠른 설치 (APK)

> [!IMPORTANT]
> **Play Protect가 `"보안을 위해 앱이 차단됨"`을 표시할 수 있습니다.**  
> 브라우저, 메신저, 파일 관리자에서 설치한 APK가 `AccessibilityService` 권한을 요청하면 Google Play Protect가 자동으로 차단할 수 있습니다. 이는 권한에 대한 일반 검사이며 Pocket Agent 파일의 문제가 아닙니다.  
> **권장 방법:** **[Obtainium](https://github.com/ImranR98/Obtainium/releases/latest)**(`https://github.com/ManojDevarajulu/PocketAgent`) 또는 `adb install -r pocket-agent-v0.2.0.apk`로 설치하세요.  
> **"무시하고 설치" 버튼이 없는 경우:** 릴리스의 SHA-256 체크섬을 확인한 뒤, **Play 스토어 → 프로필 → Play Protect → 설정**에서 **Play Protect로 앱 검사**를 잠시 끄고 APK를 설치한 다음 즉시 다시 켜세요.

---

## 문서 및 라이선스

* 전체 영문 문서: [README (English)](README.md) · [아키텍처](docs/ARCHITECTURE.md) · [보안 모델](docs/SECURITY_MODEL.md) · [벤치마크](bench/README.md) · [OpenPhoneUse 비교](docs/COMPETITOR_GAP.md)
* 라이선스: [**GNU Affero General Public License v3.0 (AGPL-3.0)**](LICENSE) · [안전 및 윤리 가이드라인](ACCEPTABLE_USE.md)
