package dev.pocketagent.setup

import dev.pocketagent.agent.Route
import dev.pocketagent.agent.RouteCache
import dev.pocketagent.agent.RouteStep
import dev.pocketagent.device.Direction
import java.security.MessageDigest
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/**
 * The newest [MAX_ROUTES] routes in private preferences. A task is stored as a hash of its text, so only the
 * labels of the buttons on the way are readable. Called from the agent's thread and the settings screen.
 */
class RouteStore(private val store: KeyValueStore) : RouteCache {

    @Synchronized
    override fun load(task: String): Route? {
        val key = keyOf(task)
        return all().firstOrNull { it.first == key }?.second
    }

    @Synchronized
    override fun save(task: String, route: Route) {
        val key = keyOf(task)
        write((all().filter { it.first != key } + (key to route)).takeLast(MAX_ROUTES))
    }

    @Synchronized
    override fun remove(task: String) {
        val key = keyOf(task)
        write(all().filter { it.first != key })
    }

    @Synchronized
    fun clear() = store.putString(KEY, null)

    private fun keyOf(task: String): String {
        val normal = task.trim().trimEnd('.', '!', '?').lowercase().replace(SPACES, " ")
        return MessageDigest.getInstance("SHA-256").digest(normal.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    private fun all(): List<Pair<String, Route>> = try {
        store.getString(KEY)?.let { text ->
            Json.parseToJsonElement(text).jsonArray.map { entry ->
                val item = entry.jsonObject
                item.text("task") to Route(item.getValue("steps").jsonArray.map { decode(it.jsonObject) })
            }
        }.orEmpty()
    } catch (e: IllegalArgumentException) {
        emptyList()
    } catch (e: NoSuchElementException) {
        emptyList()
    }

    private fun write(routes: List<Pair<String, Route>>) {
        val json: JsonArray = buildJsonArray {
            routes.forEach { (task, route) ->
                add(buildJsonObject {
                    put("task", task)
                    putJsonArray("steps") { route.steps.forEach { add(encode(it)) } }
                })
            }
        }
        store.putString(KEY, json.toString())
    }

    private fun encode(step: RouteStep): JsonObject = buildJsonObject {
        when (step) {
            is RouteStep.Tap -> { put("do", "tap"); put("app", step.packageName); put("label", step.label); put("role", step.role) }
            is RouteStep.Find -> { put("do", "find"); put("app", step.packageName); put("label", step.label) }
            is RouteStep.Scroll -> { put("do", "scroll"); put("app", step.packageName); put("direction", step.direction.name) }
            is RouteStep.OpenApp -> { put("do", "open"); put("name", step.name) }
            RouteStep.Back -> put("do", JsonPrimitive("back"))
            RouteStep.Home -> put("do", JsonPrimitive("home"))
        }
    }

    private fun decode(item: JsonObject): RouteStep = when (item.text("do")) {
        "tap" -> RouteStep.Tap(item.text("app"), item.text("label"), item.text("role"))
        "find" -> RouteStep.Find(item.text("app"), item.text("label"))
        "scroll" -> RouteStep.Scroll(item.text("app"), Direction.valueOf(item.text("direction")))
        "open" -> RouteStep.OpenApp(item.text("name"))
        "back" -> RouteStep.Back
        "home" -> RouteStep.Home
        else -> throw IllegalArgumentException("unknown step")
    }

    private fun JsonObject.text(name: String): String = getValue(name).jsonPrimitive.content

    private companion object {
        const val KEY = "routes.saved"
        const val MAX_ROUTES = 30
        val SPACES = Regex("\\s+")
    }
}
