package dev.pocketagent.agent

import dev.pocketagent.device.Direction
import dev.pocketagent.device.Screen
import dev.pocketagent.device.ScreenNode
import dev.pocketagent.safety.matchForm

/**
 * Looks for a row in a long list: down to the end, then back up to the other end. It only decides where to scroll;
 * the loop does the scrolling through the safety gate, and nothing is ever tapped.
 */
class ListSearch(query: String, private val maxScrolls: Int = 20) {
    private val wanted = normal(query)
    private var direction = Direction.DOWN
    private var previous: String? = null
    private var scrolls = 0

    /** The row whose label is the query, else the first whose label contains it, else null. */
    fun match(screen: Screen): ScreenNode? {
        if (wanted.isEmpty()) return null
        val labelled = screen.all().filter { !it.isPassword && it.label() != null }.toList()
        return labelled.firstOrNull { normal(it.label()!!) == wanted }
            ?: labelled.firstOrNull { wanted in normal(it.label()!!) }
    }

    /** Which way to scroll from [screenText] (node ids removed), or null when there is nowhere left to look. */
    fun next(screenText: String): Direction? {
        if (scrolls >= maxScrolls) return null
        if (screenText == previous) {
            if (direction == Direction.UP) return null
            direction = Direction.UP
        }
        previous = screenText
        scrolls++
        return direction
    }

    private fun normal(text: String) = matchForm(text).trim().lowercase()
}
