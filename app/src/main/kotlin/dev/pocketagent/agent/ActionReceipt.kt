package dev.pocketagent.agent

import java.util.Locale

/** One step of a task: what was done, how long it took, and whether a saved route did it without the model. */
data class StepTiming(val label: String, val ms: Long, val replayed: Boolean = false)

/**
 * What happened during a task, for the card shown afterwards. It is built by the app from its own actions, never
 * from anything the model says, and is kept in memory only.
 */
data class ActionReceipt(
    val steps: List<StepTiming> = emptyList(),
    /** Times the safety gate refused something: a blocked app or a field that is never typed into. */
    val refused: Int = 0,
    val approved: Int = 0,
    val declined: Int = 0,
) {
    val replayed: Int get() = steps.count { it.replayed }
}

/** The lines of the receipt card. */
object ReceiptText {
    private const val SHOWN_STEPS = 6

    fun lines(receipt: ActionReceipt): List<String> {
        if (receipt.steps.isEmpty() && receipt.refused == 0) return emptyList()
        val head = buildList {
            add(if (receipt.steps.size == 1) "1 step" else "${receipt.steps.size} steps")
            add(seconds(receipt.steps.sumOf { it.ms }))
            if (receipt.replayed > 0) add("${receipt.replayed} from a saved route")
        }.joinToString(" · ")
        val safety = "Safety: ${receipt.refused} refused · ${receipt.approved} approved · ${receipt.declined} declined"
        val hidden = receipt.steps.size - SHOWN_STEPS
        return buildList {
            add(head)
            add(safety)
            if (hidden > 0) add("$hidden earlier steps not shown")
            receipt.steps.takeLast(SHOWN_STEPS).forEach { add("${it.label} · ${seconds(it.ms)}") }
        }
    }

    private fun seconds(ms: Long): String = String.format(Locale.ROOT, "%.1f s", ms / 1000.0)
}
