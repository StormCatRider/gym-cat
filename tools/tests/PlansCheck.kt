/*
 PLAIN-ENGLISH GUIDE — tools/tests/PlansCheck.kt
 Tests the 72 versions of the 12-week plans (24 plans × 3 levels) with the REAL app code.
 Run (needs the Kotlin compiler, see tools/tests/run_plans_check.sh).
 lib.txt lines: id|mode|equipment|primary muscles|secondary muscles
*/
import com.gymcat.app.core.calc.SetFlow
import com.gymcat.app.core.model.*
import com.gymcat.app.core.programs.*
import java.io.File

class Ex(val mode: LogMode, val eq: Equipment, val pri: Set<Muscle>, val sec: Set<Muscle>)

fun main(args: Array<String>) {
    val lib = File(args[0]).readLines().associate { ln ->
        val p = ln.split("|"); fun m(s: String) = s.split(",").filter { it.isNotBlank() }.map { Muscle.valueOf(it) }.toSet()
        p[0] to Ex(LogMode.valueOf(p[1]), Equipment.valueOf(p[2]), m(p[3]), m(p[4]))
    }
    var bad = 0; var checks = 0
    fun need(ok: Boolean, msg: () -> String) { checks++; if (!ok) { bad++; if (bad < 60) println("FAIL " + msg()) } }
    fun real(id: String) = if (id.startsWith("ladder:")) Programs.ladder(id.removePrefix("ladder:"))!!.steps.first().exerciseId else id

    val groups = mapOf(
        "chest" to setOf(Muscle.CHEST), "back" to setOf(Muscle.LATS, Muscle.UPPER_BACK),
        "shoulders" to setOf(Muscle.FRONT_DELTS, Muscle.SIDE_DELTS, Muscle.REAR_DELTS),
        "quads" to setOf(Muscle.QUADS), "hams" to setOf(Muscle.HAMSTRINGS), "glutes" to setOf(Muscle.GLUTES), "abs" to setOf(Muscle.ABS, Muscle.OBLIQUES))
    val lower = setOf(Muscle.GLUTES, Muscle.HAMSTRINGS)
    val shapes = HashSet<String>()
    fun share(p: Program, m: Set<Muscle>): Double {
        val it = p.days.take(p.daysPerWeek).flatMap { d -> d.items }.filter { it.minutes == 0 }
        return it.filter { x -> lib[real(x.exerciseId)]!!.pri.any { it in m } }.sumOf { it.sets }.toDouble() / it.sumOf { it.sets }
    }
    for (lv in Level.entries) {
        need(Plans12.list(lv).size == 24) { "24 plans" }
        for (p in Plans12.list(lv)) {
            val k = Plans12.keyOf(p.id)!!
            need(p.days.size == 12 * Plans12.daysPerWeek(lv)) { "${p.id} days ${p.days.size}" }
            need(Programs.byId(p.id) === p) { "${p.id} cached" }
            need(shapes.add(p.days.take(p.daysPerWeek).toString().replace(Regex("rpe=[^,]*"), "") + p.days[p.daysPerWeek * 8])) { "${p.id} repeats another plan" }
            p.days.forEachIndexed { i, d ->
                val week = Plans12.weekOf(i, p.daysPerWeek)
                need(d.nameEn.startsWith("Week $week ")) { "${p.id} $i name" }
                need(d.light == (week % 4 == 0)) { "${p.id} light $week" }
                val m = Plans12.minutes(d)
                if (!d.light) need(m in 30..45) { "${p.id} w$week ${d.nameEn}: $m min ${d.items.map { it.exerciseId + "x" + it.sets }}" }
                else need(m in 14..40) { "${p.id} light w$week $m min" }
                need(d.items.size >= 4) { "${p.id} w$week only ${d.items.size} exercises" }
                need(d.items.map { it.exerciseId }.distinct().size == d.items.size) { "${p.id} repeated exercise w$week" }
                d.items.forEachIndexed { j, x ->
                    val e = lib[real(x.exerciseId)]
                    need(e != null) { "${p.id} unknown ${x.exerciseId}" }
                    if (e == null) return@forEachIndexed
                    if (!x.exerciseId.startsWith("ladder:")) {
                        need((e.mode == LogMode.HOLD) == (x.holdSec > 0)) { "hold ${x.exerciseId}" }
                        need((e.mode == LogMode.CARDIO) == (x.minutes > 0)) { "cardio ${x.exerciseId}" }
                        if (e.mode == LogMode.WEIGHT_REPS || e.mode == LogMode.BODYWEIGHT_REPS) need(x.repMin in 3..x.repMax && x.repMax <= 20) { "reps ${x.exerciseId}" }
                        val ok = when (k.equipment) {
                            EquipmentAccess.FULL_GYM -> true
                            EquipmentAccess.HOME_DUMBBELLS -> e.eq in setOf(Equipment.DUMBBELL, Equipment.BODYWEIGHT, Equipment.NONE)
                            EquipmentAccess.BODYWEIGHT -> e.eq in setOf(Equipment.BODYWEIGHT, Equipment.NONE)
                        }
                        need(ok) { "${p.id} needs ${e.eq}: ${x.exerciseId}" }
                    }
                    need(x.minutes > 0 || x.sets in 2..5) { "${p.id} sets ${x.sets}" }
                    if (x.superset != 0) need(d.items.count { it.superset == x.superset } == 2) { "${p.id} pair" }
                    need((x.rpe == null) == (x.minutes > 0)) { "rpe" }
                }
            }
            // Every big muscle group at least twice a week, in every block.
            for (b in 0..2) for ((g, ms) in groups) {
                val wk = p.days.subList(b * 4 * p.daysPerWeek, b * 4 * p.daysPerWeek + p.daysPerWeek)
                val n = wk.count { d -> d.items.any { x -> x.minutes == 0 && lib[real(x.exerciseId)]!!.let { e -> (e.pri + e.sec).any { it in ms } } } }
                need(n >= 2) { "${p.id} block ${b + 1}: $g only $n day(s)" }
            }
            if (k.sex == Sex.FEMALE) {
                val man = Plans12.byId(k.copy(sex = Sex.MALE).id)!!
                need(share(p, lower) > share(man, lower)) { "${p.id} glute/ham focus" }
                val up = groups["chest"]!! + groups["back"]!! + groups["shoulders"]!! + setOf(Muscle.BICEPS, Muscle.TRICEPS)
                need(share(man, up) > share(p, up)) { "${p.id} men upper focus" }
            }
        }
    }
    // Special plans and one-day routines
    fun item(where: String, x: TemplateItem) {
        val e = lib[real(x.exerciseId)]; need(e != null) { "$where unknown ${x.exerciseId}" }; if (e == null) return
        if (!x.exerciseId.startsWith("ladder:")) {
            need((e.mode == LogMode.HOLD || e.mode == LogMode.STRETCH) == (x.holdSec > 0)) { "$where hold ${x.exerciseId}" }
            need((e.mode == LogMode.CARDIO) == (x.minutes > 0)) { "$where cardio ${x.exerciseId}" }
        }
        need(x.sets in 1..5 && (x.minutes > 0 || x.holdSec > 0 || (x.repMin in 1..x.repMax && x.repMax <= 30))) { "$where dose ${x.exerciseId}" }
    }
    fun day(where: String, items: List<TemplateItem>) {
        items.forEach { item(where, it) }
        need(items.map { it.exerciseId }.distinct().size == items.size) { "$where repeated ${items.map { it.exerciseId }}" }
        items.filter { it.superset != 0 }.groupBy { it.superset }.forEach { (g, l) -> need(l.size == 2 && items.indexOf(l[1]) == items.indexOf(l[0]) + 1) { "$where pair $g" } }
    }
    need(SpecialPlans.all.size == 12) { "12 special" }
    for (p in SpecialPlans.all) {
        need(p.weeks == 12 && p.days.size == 12 * p.daysPerWeek && Programs.byId(p.id) === p) { "${p.id} size" }
        p.days.forEachIndexed { i, d -> day("${p.id} $i", d.items); need(d.nameEs.startsWith("Sem ${Plans12.weekOf(i, p.daysPerWeek)} ")) { "${p.id} name" }
            need(d.light == Plans12.isLight(Plans12.weekOf(i, p.daysPerWeek))) { "${p.id} light" } }
        val r = Plans12.minuteRange(p); println("${p.id}: ${r.first}-${r.last} min")
        need(r.first >= 12 && r.last <= 55) { "${p.id} $r" }
    }
    println(QuickRoutines.all.joinToString { it.id + " " + it.minutes })
    need(QuickRoutines.all.map { it.id }.distinct().size == 14) { "quick" }
    QuickRoutines.all.forEach { day(it.id, it.items); need(it.minutes in 5..45) { it.id } }
    need(Plans12.weekOf(16, 4) == 5 && Plans12.weekOf(15, 4) == 4) { "weekOf" }
    need(Plans12.recommend(Sex.MALE, Goal.MUSCLE, EquipmentAccess.FULL_GYM, Level.ADVANCED, 4).daysPerWeek == 4) { "recommend" }
    // Summary: day 1 100×10 (133.3) → week 11 120×8 (152). A light week with a bigger number must not count.
    val p = Plans12.byId("w12_m_muscle_gym_0")!!
    fun r(s: Int, lb: Double, reps: Int) = PlanResult(s, "bb_back_squat", LogMode.WEIGHT_REPS, lb, reps, 0)
    val s = PlanMath.summary(p, listOf(PlanWorkout(0, 40.0, 1000.0), PlanWorkout(30, 41.0, 960.0)), listOf(r(0, 100.0, 10), r(30, 120.0, 8), r(33, 200.0, 8)))
    need(s.done == 2 && s.planned == 36 && s.percent == 5) { "summary days" }
    need(s.changes.single().let { it.before.toInt() == 133 && it.after == 152.0 }) { "summary change ${s.changes}" }
    need(s.weeklyVolume[0] == 1000.0 && s.weeklyVolume[10] == 960.0) { "weekly volume" }
    need(!PlanMath.earnsBadge(26, 36) && PlanMath.earnsBadge(27, 36)) { "badge" }
    // Live workout rules (core/calc/SetFlow.kt)
    fun x(id: Long, done: Boolean = false, warm: Boolean = false, drop: Boolean = false, own: Boolean = false) = SetFlow.S(id, done, warm, drop, own)
    need(SetFlow.spreadTo(listOf(x(1, done = true), x(2), x(3), x(4)), 2) == setOf(2L, 3L, 4L)) { "spread: done sets stay" }
    need(SetFlow.spreadTo(listOf(x(1), x(2, own = true), x(3, drop = true), x(4)), 1) == setOf(1L, 4L)) { "spread: own and drop stay" }
    need(SetFlow.spreadTo(listOf(x(1, warm = true), x(2, warm = true), x(3)), 1) == setOf(1L)) { "spread: a warm-up changes alone" }
    need(SetFlow.spreadTo(listOf(x(1, own = true), x(2)), 1) == setOf(1L, 2L)) { "spread: the current one always changes" }
    need(SetFlow.current(listOf(x(1, done = true), x(2)))?.id == 2L && SetFlow.current(listOf(x(1, done = true)))?.id == 1L) { "current set" }
    val plain = listOf(SetFlow.Ex(0, 0, 2), SetFlow.Ex(1, 0, 3), SetFlow.Ex(2, 0, 0))
    need(SetFlow.afterSet(plain, 1) == 1 && SetFlow.afterExercise(plain, 0) == 1 && SetFlow.afterExercise(plain, 1) == 0) { "next exercise" }
    need(SetFlow.afterExercise(listOf(SetFlow.Ex(0, 0, 1), SetFlow.Ex(1, 0, 0)), 0) == null) { "all done" }
    val pair = listOf(SetFlow.Ex(0, 1, 2), SetFlow.Ex(1, 1, 2), SetFlow.Ex(2, 0, 3))
    need(SetFlow.afterSet(pair, 0) == 1 && SetFlow.afterSet(pair, 1) == 0) { "superset alternates" }
    if (args.size > 1) for (id in args.drop(1)) Programs.byId(id)!!.let { q -> println("\n== ${q.nameEs} (${q.daysPerWeek} d)"); listOf(0, 4, 8).forEach { w ->
        q.days.subList(w * q.daysPerWeek, (w + 1) * q.daysPerWeek).forEach { d -> println("${d.nameEs} [${Plans12.minutes(d)} min]: " + d.items.joinToString { x -> "${x.exerciseId} ${x.sets}×" + (if (x.minutes > 0) "${x.minutes}min" else if (x.holdSec > 0) "${x.holdSec}s" else "${x.repMin}-${x.repMax}") + (if (x.superset > 0) "⇄${x.superset}" else "") }) } } }
    println(if (bad == 0) "ALL $checks PLAN CHECKS PASSED" else "$bad FAILED of $checks"); if (bad > 0) kotlin.system.exitProcess(1)
}
