package dev.pocketagent.setup

import org.junit.Test
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SetupHintsTest {
    @Test
    fun freeKeyProvidersSayWhereToGetAKey() {
        assertTrue(SetupHints.forProvider("gemini")!!.contains("aistudio.google.com"))
        assertTrue(SetupHints.forProvider("groq")!!.contains("console.groq.com"))
        assertNull(SetupHints.forProvider("openai"))
    }

    @Test
    fun localAndCustomServersAreToldToUseHttps() {
        assertTrue(SetupHints.forProvider("ollama")!!.contains("https://"))
        assertTrue(SetupHints.forProvider(null)!!.contains("https://"))
    }
}
