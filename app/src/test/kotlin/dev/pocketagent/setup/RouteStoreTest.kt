package dev.pocketagent.setup

import dev.pocketagent.agent.Route
import dev.pocketagent.agent.RouteStep
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class RouteStoreTest {
    private class MapStore : KeyValueStore {
        val strings = HashMap<String, String>()
        override fun getString(key: String) = strings[key]
        override fun putString(key: String, value: String?) {
            if (value == null) strings.remove(key) else strings[key] = value
        }
        override fun getBoolean(key: String, default: Boolean) = default
        override fun putBoolean(key: String, value: Boolean) = Unit
    }

    private val route = Route(
        listOf(RouteStep.OpenApp("Maps"), RouteStep.Tap("com.maps", "Saved", "button"), RouteStep.Back),
    )

    @Test
    fun savedRoutesSurviveAndMatchTheSameTaskOnly() {
        val store = MapStore()
        RouteStore(store).save("Open my saved places", route)
        assertEquals(route, RouteStore(store).load("  open my   saved places. "))
        assertNull(RouteStore(store).load("open my saved place"))
        assertFalse(store.strings.values.joinToString().contains("saved places"), "the task's words are not stored")
    }

    @Test
    fun keepsOnlyTheNewestRoutesAndCanForget() {
        val routes = RouteStore(MapStore())
        repeat(31) { routes.save("task $it", route) }
        assertNull(routes.load("task 0"))
        assertEquals(route, routes.load("task 30"))
        routes.remove("task 30")
        assertNull(routes.load("task 30"))
        routes.clear()
        assertNull(routes.load("task 29"))
    }

    @Test
    fun unreadableDataIsTreatedAsEmpty() {
        val store = MapStore()
        RouteStore(store).save("t", route)
        store.strings.keys.toList().forEach { store.strings[it] = "not json" }
        assertNull(RouteStore(store).load("t"))
    }
}
