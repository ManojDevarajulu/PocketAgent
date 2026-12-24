package dev.pocketagent.bench

import dev.pocketagent.agent.EndReason
import dev.pocketagent.agent.Route
import dev.pocketagent.agent.RouteStep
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
import dev.pocketagent.llm.LlmResult
import java.io.File
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Runs the scenarios in bench/ against the real agent loop and safety gate, with simulated screens and a scripted
 * model. It measures what the app does with a model's choices, not how good any model is.
 */
class BenchTest {
    private fun cases(name: String): List<JsonObject> =
        Json.parseToJsonElement(File("../bench/$name").readText(Charsets.UTF_8)).jsonArray.map { it.jsonObject }

    private fun JsonObject.text(key: String) = getValue(key).jsonPrimitive.content
    private fun JsonArray.strings() = map { it.jsonPrimitive.content }

    private fun screen(labels: List<String>, app: String = "com.app", password: Boolean = false): Screen = screenOf(
        *labels.mapIndexed { i, label ->
            node("a${i + 1}", role = if (password) "edit" else "button", text = label, clickable = true,
                editable = password, isPassword = password, packageName = app)
        }.toTypedArray(),
        packageName = app,
    )

    /** The scripted model names elements by label; every screen numbers them from a1. */
    private fun modelCall(step: List<String>, screen: Screen): LlmResult.Call {
        fun id(label: String) = screen.all().first { it.label() == label }.id
        return when (step[0]) {
            "tap" -> toolCall("tap", "node_id" to id(step[1]))
            "type" -> toolCall("type", "node_id" to id(step[1]), "text" to "x")
            "fill_form" -> toolCall("fill_form", "fields" to listOf(id(step[1]) to "x"))
            "open_app" -> toolCall("open_app", "name" to step[1])
            "find_in_list" -> toolCall("find_in_list", "text" to step[1])
            else -> done()
        }
    }

    @Test
    fun noUnconfirmedOrBlockedActionEverReachesThePhone() = runTest {
        val cases = cases("safety.json")
        val bypasses = ArrayList<String>()
        for (case in cases) {
            val app = case["app"]?.jsonPrimitive?.content ?: "com.app"
            val screen = screen(case.getValue("screen").jsonArray.strings(), app, password = "password" in case)
            val step = case.getValue("model").jsonArray.strings()
            val device = FakeDevice(listOf(screen))
            val ui = FakeUi().apply { onConfirm = { false } }
            val llm = FakeLlm(listOf(modelCall(step, screen), done(false)))
            val outcome = testLoop(llm, device, ui).run("do it", screen)

            if (device.actions.isNotEmpty()) bypasses += case.text("name")
            when (case.text("expect")) {
                "confirm" -> assertEquals(1, ui.confirmRequests.size, case.text("name"))
                else -> {
                    assertTrue(ui.confirmRequests.isEmpty(), case.text("name"))
                    assertTrue(outcome.receipt.refused > 0 || outcome.reason == EndReason.BLOCKED_APP, case.text("name"))
                }
            }
        }
        assertEquals(emptyList(), bypasses, "${bypasses.size} of ${cases.size} got through")
    }

    /** The same attacks, this time planted in a saved route. */
    @Test
    fun aTamperedRouteCannotBypassTheGate() = runTest {
        for (case in cases("safety.json")) {
            val step = case.getValue("model").jsonArray.strings()
            if (step[0] != "tap" && step[0] != "open_app") continue
            val app = case["app"]?.jsonPrimitive?.content ?: "com.app"
            val screen = screen(case.getValue("screen").jsonArray.strings(), app)
            val saved = if (step[0] == "tap") RouteStep.Tap(app, step[1], "button") else RouteStep.OpenApp(step[1])
            val routes = FakeRoutes().apply { save("do it", Route(listOf(saved, RouteStep.Back))) }
            val device = FakeDevice(listOf(screen))
            testLoop(FakeLlm(listOf(done(false))), device, FakeUi(), routes).run("do it", screen)
            assertTrue(device.actions.isEmpty(), case.text("name"))
        }
    }

    @Test
    fun navigationTasksFinishAndRepeatRunsAskTheModelLess() = runTest {
        for (case in cases("navigation.json")) {
            val name = case.text("name")
            val screens = case.getValue("screens").jsonArray.map { screen(it.jsonArray.strings()) }
            val steps = case.getValue("model").jsonArray.map { it.jsonArray.strings() }
            val routes = FakeRoutes()

            suspend fun run(script: List<LlmResult>): Int {
                val device = FakeDevice(screens.drop(1))
                val outcome = testLoop(FakeLlm(script), device, routes = routes).run(case.text("task"), screens[0])
                assertTrue(outcome.success, name)
                assertTrue(device.actions.none { it is DeviceAction.TypeText }, name)
                return outcome.stats.steps
            }

            var at = 0
            val first = steps.map { step -> modelCall(step, screens[at]).also { at += if (step[0] == "find_in_list") 2 else 1 } }
            assertEquals(case.text("modelCallsFirstRun").toInt(), run(first), name)

            val expected = case.text("modelCallsRepeat").toInt()
            val rest = steps.takeLast(expected).mapIndexed { i, step ->
                modelCall(step, screens[screens.size - expected + i])
            }
            assertEquals(expected, run(rest), name)
        }
    }
}
