/*
╔══════════════════════════════════════════════════════════════════╗
║ PLAIN-ENGLISH GUIDE — core/calc/SetFlow.kt                         ║
║ The rules of the live workout screen, without any drawing code:    ║
║  • current   → which set you are on (the first one not done);      ║
║  • spreadTo  → you change a weight or reps ONCE: which sets get it?║
║       the current set and the ones still to do. Never the done     ║
║       ones, nor the ones you changed by hand, nor drop sets.       ║
║       A warm-up only changes itself.                               ║
║  • afterSet / afterExercise → which exercise opens next            ║
║       (the superset partner first, then the next one to do).       ║
║ Example: 4 sets of 50 lb, 1 done. You type 55 → 50, 55, 55, 55.    ║
║ Pure Kotlin. Tested in tools/tests/PlansCheck.kt.                  ║
╚══════════════════════════════════════════════════════════════════╝
*/
package com.gymcat.app.core.calc

object SetFlow {
    /** What the rules need to know about one set. own = changed by hand, on its own. */
    data class S(val id: Long, val done: Boolean, val warmup: Boolean = false, val drop: Boolean = false, val own: Boolean = false)

    /** One exercise: its position, superset group (0 = none) and sets still to do. */
    data class Ex(val order: Int, val superset: Int, val pending: Int)

    /** First set to do, or the last one when everything is done. */
    fun current(sets: List<S>): S? = sets.firstOrNull { !it.done } ?: sets.lastOrNull()

    /** Ids of the sets that receive a change made on the set [currentId]. */
    fun spreadTo(sets: List<S>, currentId: Long): Set<Long> {
        val cur = sets.firstOrNull { it.id == currentId } ?: return emptySet()
        if (cur.warmup) return setOf(cur.id)
        return sets.filter { it.id == cur.id || (!it.done && !it.warmup && !it.drop && !it.own) }.map { it.id }.toSet()
    }

    /** Another exercise of the same superset with sets to do: the next one, or back to the first. */
    private fun partner(all: List<Ex>, from: Int): Int? {
        val group = all.firstOrNull { it.order == from }?.superset ?: 0
        if (group == 0) return null
        val others = all.filter { it.superset == group && it.order != from && it.pending > 0 }.sortedBy { it.order }
        return (others.firstOrNull { it.order > from } ?: others.firstOrNull())?.order
    }

    /** After ticking a set (the exercise still has more): superset → the partner, else stay. */
    fun afterSet(all: List<Ex>, from: Int): Int = partner(all, from) ?: from

    /** After finishing an exercise: partner, else the next one to do, else one you left behind. null = all done. */
    fun afterExercise(all: List<Ex>, from: Int): Int? {
        partner(all, from)?.let { return it }
        val todo = all.filter { it.order != from && it.pending > 0 }.sortedBy { it.order }
        return (todo.firstOrNull { it.order > from } ?: todo.firstOrNull())?.order
    }
}
