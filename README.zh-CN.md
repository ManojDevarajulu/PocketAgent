<div align="center">

<p><a href="README.md">English</a> • <a href="README.ko.md">한국어</a> • <a href="README.ja.md">日本語</a> • <strong>简体中文</strong> • <a href="README.pt-BR.md">Português</a> • <a href="README.es.md">Español</a> • <a href="README.de.md">Deutsch</a></p>

<img src="docs/assets/logo.png" alt="Pocket Agent" width="108" />

# Pocket Agent

**移动端 Skydive — 适配任意 AI 模型。**  
无需电脑、无需 ADB、无需 Root、无需后端服务器，完全运行在 Android 手机本地的开源 AI 智能体。

<a href="https://manojdevarajulu.github.io/PocketAgent/">官方网站</a> •
<a href="https://github.com/ManojDevarajulu/PocketAgent/releases/latest">下载 APK (Android 11+)</a> •
<a href="LICENSE">AGPL-3.0 协议</a>

</div>

---

## 什么是 Pocket Agent？

大多数手机 AI 智能体都依赖电脑端的 Python、`adb` 和 USB 数据线。  
**Pocket Agent 完全在手机上独立运行。** 只需点击屏幕上的悬浮球或下拉快捷开关，通过语音或文字下达指令，它就会通过 Android `AccessibilityService` 直接在当前应用中替你操作。

---

## 核心优势

* 🎯 **跨应用悬浮球即时触发**: 无需切回聊天窗口，在任意应用界面上点击悬浮球即可直接执行任务。
* 🛡️ **确定性安全门控 (Deterministic Safety Gate)**: 由纯 Kotlin 代码规则保护安全，AI 模型无法绕过或降级：
  * 默认**禁止访问**银行、支付、加密货币、密码管理器及系统设置应用。
  * 在执行 *付款 (Pay)*、*发送 (Send)*、*删除 (Delete)*、*下单 (Order)* 等不可逆操作前**必须人工确认**。
  * 对屏幕文本施加非信任边界隔离提示词注入，API 密钥使用 **Android Keystore AES-256 GCM** 本地加密存储。
* 🔁 **路径缓存 (Route Replay) 与操作回执 (Action Receipt)**: 本地安全缓存重复任务的导航路径以减少模型调用和耗时，并在任务结束后展示包含步骤、耗时与安全拦截记录的回执卡片。
* 🔊 **全语音免提闭环**: 支持语音下单、语音播报执行步骤与语音确认。
* 🔌 **自带密钥 (BYOK)**: 支持 **Gemini**、**Claude (Anthropic)**、**OpenAI**、**Groq**、**DeepSeek**、**OpenRouter**，以及基于 HTTPS 的本地 **Ollama** 服务。

---

## 快速安装 (APK)

> [!IMPORTANT]
> **Play 保护机制可能会提示 `"已拦截不安全的应用"`。**  
> 当从浏览器、聊天软件或文件管理器直接安装请求 `AccessibilityService` 权限的 APK 时，Android 会按权限规则自动拦截，这并非 Pocket Agent 文件本身的问题。  
> **推荐方式：** 使用 **[Obtainium](https://github.com/ImranR98/Obtainium/releases/latest)**（添加 `https://github.com/ManojDevarajulu/PocketAgent`）或通过电脑执行 `adb install -r pocket-agent-v0.3.0.apk` 安装。  
> **若界面没有"仍要安装"选项：** 先核对 Release 中的 SHA-256 校验和，随后前往 **Play 商店 → 头像 → Play 保护机制 → 设置**，暂时关闭 **使用 Play 保护机制扫描应用**，安装 APK 后立即重新开启。

---

## 文档与开源协议

* 英文完整文档：[README (English)](README.md) · [架构说明](docs/ARCHITECTURE.md) · [安全模型](docs/SECURITY_MODEL.md) · [基准测试](bench/README.md) · [与 OpenPhoneUse 对比](docs/COMPETITOR_GAP.md)
* 开源协议：[**GNU Affero General Public License v3.0 (AGPL-3.0)**](LICENSE) · [安全与道德使用准则](ACCEPTABLE_USE.md)
