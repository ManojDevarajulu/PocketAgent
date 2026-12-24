<div align="center">

<p><a href="README.md">English</a> • <a href="README.ko.md">한국어</a> • <a href="README.ja.md">日本語</a> • <a href="README.zh-CN.md">简体中文</a> • <strong>Português</strong> • <a href="README.es.md">Español</a> • <a href="README.de.md">Deutsch</a></p>

<img src="docs/assets/logo.png" alt="Pocket Agent" width="108" />

# Pocket Agent

**Skydive para Celular — compatível com qualquer IA.**  
Agente de IA open-source que roda diretamente no seu Android, sem PC, sem ADB, sem root e sem servidor próprio.

<a href="https://manojdevarajulu.github.io/PocketAgent/pt-br/">Site</a> •
<a href="https://github.com/ManojDevarajulu/PocketAgent/releases/latest">Baixar APK (Android 11+)</a> •
<a href="LICENSE">Licença AGPL-3.0</a>

</div>

---

## O que é o Pocket Agent?

A maioria dos agentes móveis exige um PC com Python, `adb` e cabo USB.  
**O Pocket Agent roda inteiramente no seu telefone.** Toque na bolha flutuante ou no bloco de Configurações Rápidas, dê o comando por voz ou texto, e ele opera seus aplicativos diretamente via `AccessibilityService`.

---

## Principais Diferenciais

* 🎯 **Bolha flutuante sobre qualquer app**: Não precisa abrir outro chat; ative direto sobre a tela atual.
* 🛡️ **Safety Gate determinístico**: Regras fixas em Kotlin que o modelo de IA não consegue burlar:
  * Apps de banco, pagamentos, cripto, gerenciadores de senha e configurações do sistema são **bloqueados por padrão**.
  * Ações irreversíveis (*Pagar*, *Enviar*, *Excluir*, *Pedir*) pausam e pedem sua **confirmação explícita**.
  * Campos de senha ficam ocultos da IA e chaves BYOK são criptografadas com **Android Keystore AES-256 GCM**.
* 🔁 **Cache de Rotas (Route Replay) & Recibo de Ações (Action Receipt)**: Reaproveita caminhos seguros em tarefas repetidas e mostra um cartão final com passos, tempos e bloqueios de segurança.
* 🔊 **Loop de Voz Mãos-Livres**: Peça tarefas por voz, ouça as legendas e aprove verbalmente.
* 🔌 **BYOK**: Funciona com **Gemini**, **Claude (Anthropic)**, **OpenAI**, **Groq**, **DeepSeek**, **OpenRouter** ou **Ollama** local via HTTPS.

---

## Instalação Rápida (APK)

> [!IMPORTANT]
> **O Play Protect pode exibir `"App bloqueado para proteger seu dispositivo"`.**  
> O Android bloqueia automaticamente qualquer APK baixado via navegador, chat ou gerenciador de arquivos que peça permissão de `AccessibilityService`—não é um problema no Pocket Agent.  
> **Recomendado:** Instale pelo **[Obtainium](https://github.com/ImranR98/Obtainium/releases/latest)** (`https://github.com/ManojDevarajulu/PocketAgent`) ou via `adb install -r pocket-agent-v0.2.0.apk`.  
> **Se não houver "Instalar assim mesmo":** verifique o SHA-256 da release, vá em **Play Store → Perfil → Play Protect → Configurações**, desative temporariamente **Verificar apps com o Play Protect**, instale o APK e reative logo em seguida.

---

## Documentação e Licença

* Documentação completa (EN): [README (English)](README.md) · [Arquitetura](docs/ARCHITECTURE.md) · [Segurança](docs/SECURITY_MODEL.md) · [Bench](bench/README.md) · [Comparativo OpenPhoneUse](docs/COMPETITOR_GAP.md)
* Licença: [**GNU Affero General Public License v3.0 (AGPL-3.0)**](LICENSE) · [Diretrizes de Uso](ACCEPTABLE_USE.md)
