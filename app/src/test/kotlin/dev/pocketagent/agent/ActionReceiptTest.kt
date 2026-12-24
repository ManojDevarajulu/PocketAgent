package dev.pocketagent.agent

import dev.pocketagent.device.node
import dev.pocketagent.device.screenOf
import dev.pocketagent.fakes.FakeDevice
import dev.pocketagent.fakes.FakeLlm
import dev.pocketagent.fakes.FakeUi
import dev.pocketagent.fakes.done
import dev.pocketagent.fakes.testLoop
import dev.pocketagent.fakes.toolCall
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ActionReceiptTest {
    private fun button(id: String, text: String) = node(id, role = "button", text = text, clickable = true)

    @Test
    fun recordsEachStepWithItsDuration() = runTest {
        var now = 0L
        val device = FakeDevice(listOf(screenOf(button("a1", "Wi-Fi")), screenOf(button("b1", "Home network"))))
        val llm = FakeLlm(listOf(toolCall("tap", "node_id" to "a1"), done()))
        val outcome = testLoop(llm, device, nowMs = { now.also { now += 100 } }).run("open wifi", screenOf(button("a1", "Wi-Fi")))

        assertEquals(listOf("Tapping Wi-Fi", "Finishing"), outcome.receipt.steps.map { it.label })
        assertTrue(outcome.receipt.steps.all { it.ms > 0 })
        assertEquals(0, outcome.receipt.refused)
    }

    @Test
    fun countsGrantedAndDeclinedConfirmations() = runTest {
        val screen = screenOf(button("a1", "Send"))
        val answers = ArrayDeque(listOf(true, false))
        val ui = FakeUi().apply { onConfirm = { answers.removeFirst() } }
        val llm = FakeLlm(listOf(toolCall("tap", "node_id" to "a1"), toolCall("tap", "node_id" to "a1"), done(false)))
        val outcome = testLoop(llm, FakeDevice(listOf(screen, screen)), ui).run("send it", screen)

        assertEquals(1, outcome.receipt.approved)
        assertEquals(1, outcome.receipt.declined)
    }

    @Test
    fun countsRefusalsIncludingABlockedAppAtTheStart() = runTest {
        val screen = screenOf(button("a1", "Go"))
        val llm = FakeLlm(listOf(toolCall("open_app", "name" to "PhonePe"), done(false)))
        val refused = testLoop(llm, FakeDevice(listOf(screen))).run("pay", screen)
        assertEquals(1, refused.receipt.refused)

        val bank = screenOf(packageName = "com.some.bank", appLabel = "Some Bank")
        val blockedAtStart = testLoop(FakeLlm(emptyList()), FakeDevice(listOf(bank))).run("pay", bank)
        assertEquals(EndReason.BLOCKED_APP, blockedAtStart.reason)
        assertEquals(1, blockedAtStart.receipt.refused)
    }

    @Test
    fun receiptTextSaysWhatHappenedAndCapsTheStepList() {
        val receipt = ActionReceipt(
            steps = (1..9).map { StepTiming("Tapping item $it", 1_250, replayed = it <= 2) },
            refused = 1, approved = 2, declined = 0,
        )
        val lines = ReceiptText.lines(receipt)
        assertEquals("9 steps · 11.3 s · 2 from a saved route", lines.first())
        assertEquals("Safety: 1 refused · 2 approved · 0 declined", lines[1])
        assertTrue(lines.any { it == "3 earlier steps not shown" })
        assertEquals("Tapping item 9 · 1.3 s", lines.last())
        assertTrue(ReceiptText.lines(ActionReceipt()).isEmpty())
    }
}
