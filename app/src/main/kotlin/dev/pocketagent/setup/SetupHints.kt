package dev.pocketagent.setup

/** Short help under the provider picker. [forProvider] takes a preset id, or null for "Other address". */
object SetupHints {
    private const val HTTPS = "A server on your own computer or network needs an https:// address: " +
        "Android blocks plain http in this app."

    fun forProvider(id: String?): String? = when (id) {
        "gemini" -> "No key yet? Google AI Studio (aistudio.google.com/apikey) offers a free tier. Check its current limits."
        "groq" -> "No key yet? Groq (console.groq.com/keys) offers a free tier. Check its current limits."
        "ollama", null -> HTTPS
        else -> null
    }
}
