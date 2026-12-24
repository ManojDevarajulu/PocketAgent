package dev.pocketagent.agent

import dev.pocketagent.device.DeviceAction
import dev.pocketagent.device.Screen
import dev.pocketagent.device.node
import dev.pocketagent.device.screenOf
import dev.pocketagent.fakes.FakeDevice
import dev.pocketagent.fakes.FakeLlm
import dev.pocketagent.fakes.FakeRoutes
import dev.pocketagent.fakes.FakeUi
import dev.pocketagent.fakes.done
import dev.pocketagent.fakes.testLoop
import dev.pocketagent.fakes.toolCall
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RouteReplayTest {
    private fun screen(vararg labels: String, pkg: String = "com.app"): Screen = screenOf(
        *labels.mapIndexed { i, l -> node("a${i + 1}", role = "button", text = l, clickable = true, packageName = pkg) }.toTypedArray(),
        packageName = pkg,
    )

    private val start = screen("Display")
    private val middle = screen("Theme")
    private val last = screen("Dark")
    private val end = screen("Saved")
    private fun tap() = toolCall("tap", "node_id" to "a1")

    private fun tappedLabels(device: FakeDevice) = device.actions.filterIsInstance<DeviceAction.Tap>().map { it.node.label() }

    private suspend fun record(routes: FakeRoutes) {
        val llm = FakeLlm(listOf(tap(), tap(), tap(), done()))
        testLoop(llm, FakeDevice(listOf(middle, last, end)), routes = routes).run("dark mode", start)
    }

    @Test
    fun aSuccessfulRunIsSavedWithoutItsLastTap() = runTest {
        val routes = FakeRoutes()
        record(routes)
        assertEquals(listOf("Display", "Theme"), routes.saved.getValue("dark mode").steps.map { (it as RouteStep.Tap).label })
    }

    @Test
    fun aRepeatRunReplaysWithoutAskingTheModelForThoseSteps() = runTest {
        val routes = FakeRoutes()
        record(routes)
        val device = FakeDevice(listOf(middle, last, end))
        val llm = FakeLlm(listOf(tap(), done()))
        val outcome = testLoop(llm, device, routes = routes).run("dark mode", start)

        assertEquals(listOf("Display", "Theme", "Dark"), tappedLabels(device))
        assertEquals(2, llm.turns.size)
        assertEquals(2, outcome.receipt.replayed)
        assertTrue(outcome.success)
        // Running it again must not make the saved route shorter.
        assertEquals(2, routes.saved.getValue("dark mode").steps.size)
    }

    @Test
    fun finishingRightAfterAReplayKeepsTheWholeRoute() = runTest {
        val routes = FakeRoutes()
        record(routes)
        testLoop(FakeLlm(listOf(done())), FakeDevice(listOf(middle, last)), routes = routes).run("dark mode", start)
        assertEquals(2, routes.saved.getValue("dark mode").steps.size)
    }

    @Test
    fun aDifferentScreenFallsBackToTheModel() = runTest {
        val routes = FakeRoutes()
        record(routes)
        val changed = screen("Something else")
        val device = FakeDevice(listOf(changed, changed))
        val llm = FakeLlm(listOf(done(false)))
        testLoop(llm, device, routes = routes).run("dark mode", start)

        assertEquals(listOf("Display"), tappedLabels(device))
        assertTrue(llm.turns.single().text.contains("Something else"))
        assertNull(routes.saved["dark mode"], "a route that no longer works is dropped")
    }

    @Test
    fun aFirstStepThatScrolledAndFailedStillShowsTheModelTheCurrentScreen() = runTest {
        val routes = FakeRoutes().apply { save("go", Route(listOf(RouteStep.Find("com.app", "Missing"), RouteStep.Back))) }
        val llm = FakeLlm(listOf(done(false)))
        testLoop(llm, FakeDevice(listOf(screen("Scrolled here"))), routes = routes).run("go", start)
        assertTrue(llm.turns.single().text.contains("Scrolled here"))
    }

    @Test
    fun aTargetWithTheSameLabelInAnotherAppIsNotTapped() = runTest {
        val routes = FakeRoutes().apply { save("go", Route(listOf(RouteStep.Tap("com.app", "Display", "button"), RouteStep.Back))) }
        val other = screen("Display", pkg = "com.other")
        val device = FakeDevice(listOf(other))
        testLoop(FakeLlm(listOf(done(false))), device, routes = routes).run("go", other)
        assertTrue(device.actions.isEmpty())
    }

    @Test
    fun replayNeverTapsSomethingThatNeedsConfirmation() = runTest {
        val routes = FakeRoutes().apply { save("go", Route(listOf(RouteStep.Tap("com.app", "Send", "button"), RouteStep.Back))) }
        val screen = screen("Send")
        val device = FakeDevice(listOf(screen))
        val ui = FakeUi()
        testLoop(FakeLlm(listOf(done(false))), device, ui, routes).run("go", screen)

        assertTrue(device.actions.isEmpty())
        assertTrue(ui.confirmRequests.isEmpty(), "the model's own path asks, a replay just stops")
    }

    @Test
    fun replayNeverOpensOrActsInABlockedApp() = runTest {
        val routes = FakeRoutes().apply { save("go", Route(listOf(RouteStep.OpenApp("PhonePe"), RouteStep.Back))) }
        val screen = screen("Go")
        val device = FakeDevice(listOf(screen))
        val outcome = testLoop(FakeLlm(listOf(done(false))), device, routes = routes).run("go", screen)

        assertTrue(device.actions.isEmpty())
        assertEquals(1, outcome.receipt.refused)
    }

    @Test
    fun aReplayThatLandsInABlockedAppEndsTheTask() = runTest {
        val routes = FakeRoutes().apply { save("go", Route(listOf(RouteStep.Tap("com.app", "Display", "button"), RouteStep.Back))) }
        val bank = screen("Balance", pkg = "com.some.bank")
        val llm = FakeLlm(emptyList())
        val outcome = testLoop(llm, FakeDevice(listOf(bank)), routes = routes).run("go", start)
        assertEquals(EndReason.BLOCKED_APP, outcome.reason)
    }

    @Test
    fun runsWithTypingOrConfirmationsAreNotSaved() = runTest {
        val field = screenOf(node("a1", role = "edit", text = "Search", editable = true))
        val routes = FakeRoutes()
        val llm = FakeLlm(listOf(toolCall("back"), toolCall("type", "node_id" to "a1", "text" to "secret"), toolCall("home"), done()))
        testLoop(llm, FakeDevice(listOf(field, screen("x"), screen("y"))), routes = routes).run("type", field)
        assertTrue(routes.saved.isEmpty())

        val send = screen("Send")
        val confirmed = FakeLlm(listOf(toolCall("back"), tap(), toolCall("home"), done()))
        testLoop(confirmed, FakeDevice(listOf(send, screen("a"), screen("b"))), routes = routes).run("send", start)
        assertTrue(routes.saved.isEmpty())
    }

    @Test
    fun aRunThatFlipsASwitchIsNotSaved() = runTest {
        val row = screenOf(
            node("a1", clickable = true, text = "Dark theme", children = listOf(node("a2", role = "switch"))),
        )
        val routes = FakeRoutes()
        val llm = FakeLlm(listOf(toolCall("back"), tap(), toolCall("home"), toolCall("back"), done()))
        testLoop(llm, FakeDevice(listOf(row, screen("a"), screen("b"), screen("c"))), routes = routes).run("dark", start)
        assertTrue(routes.saved.isEmpty())
    }

    @Test
    fun whatFollowsTheModelsLastTapIsNotSavedEither() = runTest {
        val routes = FakeRoutes()
        val llm = FakeLlm(listOf(tap(), tap(), tap(), toolCall("back"), done()))
        testLoop(llm, FakeDevice(listOf(middle, last, end, last)), routes = routes).run("dark mode", start)
        assertEquals(2, routes.saved.getValue("dark mode").steps.size)
    }

    @Test
    fun personalLookingLabelsSpoilTheRecording() {
        for (label in listOf("jane@example.com", "Call 9876543210", "x".repeat(41))) {
            val recorder = RouteRecorder()
            recorder.add(RouteStep.Tap("com.app", label, "button"))
            recorder.add(RouteStep.Back)
            recorder.add(RouteStep.Home)
            assertNull(recorder.route(), label)
        }
        assertFalse(RouteRecorder().route() != null)
    }
}
