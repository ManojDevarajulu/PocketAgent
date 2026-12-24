package dev.pocketagent.agent

import dev.pocketagent.device.DeviceAction
import dev.pocketagent.device.Screen
import dev.pocketagent.device.ScreenNode

/** One navigation step that can be done again without the model. It names elements by label, never by position. */
sealed interface RouteStep {
    data class Tap(val packageName: String, val label: String, val role: String) : RouteStep

    /** Scroll until [label] shows. */
    data class Find(val packageName: String, val label: String) : RouteStep
    data class Scroll(val packageName: String, val direction: dev.pocketagent.device.Direction) : RouteStep
    data class OpenApp(val name: String) : RouteStep
    data object Back : RouteStep
    data object Home : RouteStep
}

data class Route(val steps: List<RouteStep>)

/** Where routes are kept between tasks. */
interface RouteCache {
    fun load(task: String): Route?
    fun save(task: String, route: Route)
    fun remove(task: String)
}

/**
 * Collects the navigation of one task. Anything that cannot be repeated safely (typing, sending, a confirmation,
 * a question to the user, a toggle) spoils the whole run. The last tap the model chose, and everything after it,
 * is left out: that tap usually does the thing the task is about, so the model looks at the screen and decides it
 * again every time.
 */
class RouteRecorder {
    private val steps = ArrayList<RouteStep>()
    private var replayed = 0
    private var spoiled = false

    fun spoil() {
        spoiled = true
    }

    /** A step that came from the saved route; it is never cut off again. */
    fun replayed(step: RouteStep) {
        add(step)
        replayed = steps.size
    }

    fun add(step: RouteStep) {
        val label = when (step) {
            is RouteStep.Tap -> step.label
            is RouteStep.Find -> step.label
            else -> null
        }
        if (label != null && !safeLabel(label)) spoil()
        if (!spoiled) steps += step
    }

    /** A tap on [node] of [screen], or nothing and a spoiled run when it could not be found again. */
    fun tap(screen: Screen, node: ScreenNode?) {
        val label = node?.label()
        if (node == null || label == null || node.isPassword || isToggle(node) ||
            RouteReplay.target(RouteStep.Tap(node.packageName, label, node.role), screen) == null
        ) {
            spoil()
        } else {
            add(RouteStep.Tap(node.packageName, label, node.role))
        }
    }

    fun route(): Route? {
        if (spoiled) return null
        val lastTap = steps.indexOfLast { it is RouteStep.Tap }
        val kept = if (lastTap >= replayed) steps.take(lastTap) else steps
        return if (kept.size in MIN_STEPS..MAX_STEPS) Route(kept.toList()) else null
    }

    /** A switch or checkbox: tapping it again would undo what the first run did. */
    private fun isToggle(node: ScreenNode): Boolean =
        TOGGLE.containsMatchIn(node.role) || node.children.any { isToggle(it) }

    /** Short, and nothing that looks like an address or a number, since labels are written to storage. */
    private fun safeLabel(label: String): Boolean =
        label.length <= MAX_LABEL && '@' !in label && !LONG_NUMBER.containsMatchIn(label.replace(" ", ""))

    private companion object {
        const val MIN_STEPS = 2
        const val MAX_STEPS = 15
        const val MAX_LABEL = 40
        val LONG_NUMBER = Regex("""\d{5,}""")
        val TOGGLE = Regex("switch|check|toggle|radio", RegexOption.IGNORE_CASE)
    }
}

/** Finds a saved step on the screen as it is now. */
object RouteReplay {
    /** The one element the step names, in the same app, or null when the screen is not what was saved. */
    fun target(step: RouteStep.Tap, screen: Screen): ScreenNode? {
        if (screen.packageName != step.packageName) return null
        return screen.all()
            .filter { it.packageName == step.packageName && it.role == step.role && it.label() == step.label }
            .take(2).toList().singleOrNull()
    }

    /** The action for a single-action step, or null when the screen has moved away from the route. */
    fun action(step: RouteStep, screen: Screen): Pair<DeviceAction, ScreenNode?>? = when (step) {
        is RouteStep.Tap -> target(step, screen)?.let { DeviceAction.Tap(it) to it }
        is RouteStep.Scroll ->
            if (screen.packageName == step.packageName) DeviceAction.Scroll(step.direction, null) to null else null
        is RouteStep.OpenApp -> DeviceAction.OpenApp(step.name) to null
        RouteStep.Back -> DeviceAction.Back to null
        RouteStep.Home -> DeviceAction.Home to null
        is RouteStep.Find -> null
    }
}
