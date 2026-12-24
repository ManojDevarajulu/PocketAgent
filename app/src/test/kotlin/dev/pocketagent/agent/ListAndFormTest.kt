package dev.pocketagent.agent

import dev.pocketagent.device.DeviceAction
import dev.pocketagent.device.Direction
import dev.pocketagent.device.Screen
import dev.pocketagent.device.node
import dev.pocketagent.device.screenOf
import dev.pocketagent.fakes.FakeDevice
import dev.pocketagent.fakes.FakeLlm
import dev.pocketagent.fakes.done
import dev.pocketagent.fakes.testLoop
import dev.pocketagent.fakes.toolCall
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ListAndFormTest {
    private fun list(vararg rows: String): Screen =
        screenOf(*rows.mapIndexed { i, r -> node("a${i + 1}", role = "row", text = r, clickable = true) }.toTypedArray())

    private fun scrolls(device: FakeDevice) = device.actions.filterIsInstance<DeviceAction.Scroll>().map { it.direction }

    @Test
    fun matchPrefersTheExactLabelAndIgnoresCase() {
        val screen = list("Battery saver", "Battery")
        assertEquals("Battery", ListSearch("battery").match(screen)?.label())
        assertNull(ListSearch("sound").match(screen))
    }

    @Test
    fun turnsAroundAtTheEndAndThenGivesUp() {
        val search = ListSearch("x")
        assertEquals(Direction.DOWN, search.next("one"))
        assertEquals(Direction.DOWN, search.next("two"))
        assertEquals(Direction.UP, search.next("two"))
        assertEquals(Direction.UP, search.next("one"))
        assertNull(search.next("one"))
    }

    @Test
    fun neverScrollsMoreThanTheLimit() {
        val search = ListSearch("x", maxScrolls = 3)
        repeat(3) { assertNotNull(search.next("screen $it")) }
        assertNull(search.next("screen 3"))
    }

    @Test
    fun findInListScrollsUntilTheRowShowsAndNeverTaps() = runTest {
        val first = list("Apps")
        val device = FakeDevice(listOf(list("Display"), list("About phone")))
        val llm = FakeLlm(listOf(toolCall("find_in_list", "text" to "about phone"), done()))
        testLoop(llm, device).run("find about", first)

        assertEquals(listOf(Direction.DOWN, Direction.DOWN), scrolls(device))
        assertTrue(device.actions.all { it is DeviceAction.Scroll })
        assertEquals("found", llm.turns[1].toolResult?.text?.substringBefore(':'))
        assertTrue(llm.turns[1].text.contains("About phone"))
    }

    @Test
    fun findInListStopsWhenItEntersABlockedApp() = runTest {
        val bank = screenOf(packageName = "com.some.bank", appLabel = "Some Bank")
        val llm = FakeLlm(listOf(toolCall("find_in_list", "text" to "x")))
        val outcome = testLoop(llm, FakeDevice(listOf(bank))).run("find", list("a"))
        assertEquals(EndReason.BLOCKED_APP, outcome.reason)
    }

    private fun field(id: String, label: String, password: Boolean = false) =
        node(id, role = "edit", text = label, editable = true, isPassword = password)

    @Test
    fun fillFormTypesEveryFieldWithoutSubmitting() = runTest {
        val blank = screenOf(field("a1", "Name"), field("a2", "City"))
        val afterFirst = screenOf(field("b1", "Asha"), field("b2", "City"))
        val device = FakeDevice(listOf(afterFirst, screenOf(field("c1", "Asha"), field("c2", "Pune"))))
        val llm = FakeLlm(listOf(toolCall("fill_form", "fields" to listOf("a1" to "Asha", "a2" to "Pune")), done()))
        testLoop(llm, device).run("fill", blank)

        val typed = device.actions.filterIsInstance<DeviceAction.TypeText>()
        assertEquals(listOf("Asha", "Pune"), typed.map { it.text })
        assertEquals("b2", typed[1].node.id, "the second field is found again on the new screen")
        assertTrue(typed.none { it.submit })
    }

    @Test
    fun fillFormTypesNothingWhenAnyFieldIsAPassword() = runTest {
        val screen = screenOf(field("a1", "User"), field("a2", "Password", password = true))
        val device = FakeDevice(listOf(screen))
        val llm = FakeLlm(listOf(toolCall("fill_form", "fields" to listOf("a1" to "me", "a2" to "pw")), done(false)))
        val outcome = testLoop(llm, device).run("log in", screen)

        assertTrue(device.actions.isEmpty())
        assertEquals(1, outcome.receipt.refused)
    }

    @Test
    fun fillFormRejectsBadInput() {
        fun parse(vararg fields: Pair<String, String>) = Tools.parse("fill_form", toolCall("fill_form", "fields" to fields.toList()).input)
        assertTrue(parse().isFailure)
        assertTrue(parse(*Array(9) { "a$it" to "x" }).isFailure)
        assertTrue(parse("a1" to "").isFailure)
        assertTrue(parse("a1" to "x", "a1" to "y").isFailure)
        assertTrue(parse("a1" to "x").isSuccess)
    }
}
