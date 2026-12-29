/*
╔══════════════════════════════════════════════════════════════════╗
║ PLAIN-ENGLISH GUIDE — core/programs/PlanMath.kt                    ║
║ The numbers of the "12 weeks done" summary:                        ║
║  • how many planned days you did;                                  ║
║  • total time and weight moved, and weight moved each week;        ║
║  • per exercise: your FIRST day against your BEST day in the       ║
║    last weeks you did it.                                          ║
║ It shows exercises that went down too: it's a report, not a prize. ║
╚══════════════════════════════════════════════════════════════════╝
*/
package com.gymcat.app.core.programs

import com.gymcat.app.core.calc.StrengthMath
import com.gymcat.app.core.model.LogMode

/** One finished workout of the plan. session = its place in the plan (0 = week 1, day 1). */
data class PlanWorkout(val session: Int, val minutes: Double, val volumeLb: Double)

/** Best result of one exercise in one workout. */
data class PlanResult(val session: Int, val exerciseId: String, val mode: LogMode, val lb: Double, val reps: Int, val seconds: Int)

/** before → after. Weight moves: estimated 1RM in lb. Body weight: reps. Holds: seconds. */
data class LiftChange(val exerciseId: String, val mode: LogMode, val before: Double, val after: Double)

data class PlanSummary(
    val planned: Int, val done: Int, val minutes: Double, val volumeLb: Double,
    val weeklyVolume: List<Double>, val changes: List<LiftChange>,
) { val percent: Int get() = if (planned == 0) 0 else done * 100 / planned }

object PlanMath {
    /** The badge asks for at least 75 % of the days, so skipping everything doesn't earn it. */
    const val BADGE_SHARE = 0.75
    fun earnsBadge(done: Int, planned: Int) = planned > 0 && done >= planned * BADGE_SHARE

    private fun score(r: PlanResult): Double = when (r.mode) {
        LogMode.WEIGHT_REPS -> StrengthMath.epley(r.lb, r.reps)
        LogMode.BODYWEIGHT_REPS -> r.reps.toDouble()
        LogMode.HOLD -> r.seconds.toDouble()
        else -> 0.0
    }

    /**
     * Example: squat day 1 → 100 lb × 10 (1RM ≈ 133). Week 11 → 120 lb × 8 (1RM ≈ 152). Shows 133 → 152.
     * Light weeks don't count for "best": they are easy on purpose.
     * Body-weight sets with added or assisted weight are left out, because reps alone would mislead.
     */
    fun summary(plan: Program, workouts: List<PlanWorkout>, results: List<PlanResult>, maxLifts: Int = 8): PlanSummary {
        val perWeek = plan.daysPerWeek
        val weekly = (1..plan.weeks).map { w -> workouts.filter { Plans12.weekOf(it.session, perWeek) == w }.sumOf { it.volumeLb } }
        val changes = results
            .filter { !Plans12.isLight(Plans12.weekOf(it.session, perWeek)) && score(it) > 0 && !(it.mode == LogMode.BODYWEIGHT_REPS && it.lb != 0.0) }
            .groupBy { it.exerciseId }
            .mapNotNull { (id, all) ->
                val days = all.map { it.session }.distinct().sorted()
                if (days.size < 2) return@mapNotNull null
                val first = all.filter { it.session == days.first() }.maxOf { score(it) }
                // "Last weeks you did it" = the last 3 days with that exercise, never the first one.
                val lastDays = days.drop(1).takeLast(3).toSet()
                Triple(days.size, days.first(), LiftChange(id, all.first().mode, first, all.filter { it.session in lastDays }.maxOf { score(it) }))
            }
            .sortedWith(compareByDescending<Triple<Int, Int, LiftChange>> { it.first }.thenBy { it.second })
            .take(maxLifts).map { it.third }
        return PlanSummary(plan.days.size, workouts.map { it.session }.distinct().size, workouts.sumOf { it.minutes },
            workouts.sumOf { it.volumeLb }, weekly, changes)
    }
}
