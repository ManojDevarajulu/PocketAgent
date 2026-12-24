package dev.pocketagent.fakes

import dev.pocketagent.agent.AgentLoop
import dev.pocketagent.agent.RouteCache
import dev.pocketagent.device.ScreenSerializer
import dev.pocketagent.llm.LlmResult
import dev.pocketagent.playbook.PlaybookStore
import dev.pocketagent.safety.BlockedApps
import dev.pocketagent.safety.SafetyGate
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** A model reply that calls [name]. A list value becomes the fields array of fill_form: node id to text. */
fun toolCall(name: String, vararg args: Pair<String, Any>): LlmResult.Call = LlmResult.Call(
    "c-$name", name,
    JsonObject(
        args.associate { (key, value) ->
            key to when (value) {
                is String -> JsonPrimitive(value)
                is Int -> JsonPrimitive(value)
                is Boolean -> JsonPrimitive(value)
                is List<*> -> buildJsonArray {
                    value.filterIsInstance<Pair<*, *>>().forEach { (id, text) ->
                        add(buildJsonObject { put("node_id", id as String); put("text", text as String) })
                    }
                }
                else -> error("unsupported $value")
            }
        },
    ),
)

fun done(success: Boolean = true) = toolCall("done", "summary" to "finished", "success" to success)

fun testLoop(
    llm: FakeLlm,
    device: FakeDevice,
    ui: FakeUi = FakeUi(),
    routes: RouteCache? = null,
    nowMs: () -> Long = { 0L },
) = AgentLoop(
    llm, device, SafetyGate(BlockedApps(), "dev.pocketagent"), PlaybookStore.load(emptyMap(), BlockedApps()),
    ScreenSerializer("dev.pocketagent"), ui, nowMs = nowMs, routes = routes,
)

class FakeRoutes : RouteCache {
    val saved = HashMap<String, dev.pocketagent.agent.Route>()
    override fun load(task: String) = saved[task]
    override fun save(task: String, route: dev.pocketagent.agent.Route) {
        saved[task] = route
    }
    override fun remove(task: String) {
        saved.remove(task)
    }
}
