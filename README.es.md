<div align="center">

<p><a href="README.md">English</a> • <a href="README.ko.md">한국어</a> • <a href="README.ja.md">日本語</a> • <a href="README.zh-CN.md">简体中文</a> • <a href="README.pt-BR.md">Português</a> • <strong>Español</strong> • <a href="README.de.md">Deutsch</a></p>

<img src="docs/assets/logo.png" alt="Pocket Agent" width="108" />

# Pocket Agent

**Skydive para Móvil — compatible con cualquier IA.**  
Agente de IA open-source para Android que funciona directamente en tu teléfono: sin PC, sin ADB, sin root y sin servidor externo.

<a href="https://manojdevarajulu.github.io/PocketAgent/es/">Sitio web</a> •
<a href="https://github.com/ManojDevarajulu/PocketAgent/releases/latest">Descargar APK (Android 11+)</a> •
<a href="LICENSE">Licencia AGPL-3.0</a>

</div>

---

## ¿Qué es Pocket Agent?

La mayoría de los agentes móviles requieren una PC con Python, `adb` y cable USB.  
**Pocket Agent se ejecuta completamente en tu teléfono.** Toca la burbuja flotante o el acceso rápido, habla o escribe tu tarea y operará tus apps mediante `AccessibilityService`.

---

## Diferencias Clave

* 🎯 **Burbuja flotante sobre cualquier app**: Actúa directamente sobre lo que ves sin cambiar a otra pantalla de chat.
* 🛡️ **Safety Gate determinista**: Reglas en Kotlin que el modelo de IA no puede rebajar:
  * Bancos, pagos, cripto, gestores de contraseñas y ajustes del sistema están **bloqueados por defecto**.
  * Acciones irreversibles (*Pagar*, *Enviar*, *Eliminar*, *Comprar*) se detienen y piden tu **confirmación explícita**.
  * Las contraseñas nunca llegan al modelo y las claves se cifran con **Android Keystore AES-256 GCM**.
* 🔁 **Caché de Rutas (Route Replay) y Recibo de Acciones (Action Receipt)**: Reutiliza navegación segura en tareas repetidas y muestra un resumen con pasos, tiempos y controles de seguridad.
* 🔊 **Modo Voz Manos Libres**: Habla para dar órdenes, escucha el progreso y confirma por voz.
* 🔌 **BYOK**: Usa **Gemini**, **Claude (Anthropic)**, **OpenAI**, **Groq**, **DeepSeek**, **OpenRouter** o **Ollama** local por HTTPS.

---

## Instalación Rápida (APK)

> [!IMPORTANT]
> **Play Protect puede mostrar `"App bloqueada para proteger tu dispositivo"`.**  
> Android bloquea automáticamente cualquier APK abierto desde navegador, chat o gestor de archivos que solicite `AccessibilityService`; es una regla por permiso, no un fallo de Pocket Agent.  
> **Recomendado:** Instala con **[Obtainium](https://github.com/ImranR98/Obtainium/releases/latest)** (`https://github.com/ManojDevarajulu/PocketAgent`) o con `adb install -r pocket-agent-v0.3.0.apk`.  
> **Si no aparece "Instalar de todos modos":** verifica el SHA-256 de la release, abre **Play Store → Perfil → Play Protect → Ajustes**, desactiva brevemente **Analizar apps con Play Protect**, instala el APK y vuelve a activarlo de inmediato.

---

## Documentación y Licencia

* Documentación completa (EN): [README (English)](README.md) · [Arquitectura](docs/ARCHITECTURE.md) · [Seguridad](docs/SECURITY_MODEL.md) · [Bench](bench/README.md) · [Comparativa OpenPhoneUse](docs/COMPETITOR_GAP.md)
* Licencia: [**GNU Affero General Public License v3.0 (AGPL-3.0)**](LICENSE) · [Uso Aceptable](ACCEPTABLE_USE.md)
