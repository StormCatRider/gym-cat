/*
╔══════════════════════════════════════════════════════════════════╗
║ PLAIN-ENGLISH GUIDE — core/programs/Plans12.kt                     ║
║ The 24 twelve-week plans: 2 (women/men) × 4 goals × 3 kinds of     ║
║ equipment. Your level changes the days per week and the sets:      ║
║   beginner 3 days · intermediate 4 days · advanced 5 days.         ║
║                                                                    ║
║ HOW A PLAN IS MADE (like a recipe):                                ║
║  1. dayLayouts → each day is a list of SLOTS ("SQ" = squat).       ║
║     "GA+C1" with a + means both are alternated (a superset).       ║
║     Women and men have different layouts and exercises.            ║
║  2. gym / dumbbells / bodyweight → which exercise fills each slot  ║
║     in block 1, 2 and 3.                                           ║
║  3. scheme → sets, reps and rest for the goal and the block.       ║
║  4. fit → adds or removes sets until the day takes 30–45 minutes.  ║
║                                                                    ║
║ THE 12 WEEKS: three blocks of 4 weeks (Base, Build, Intensity).    ║
║ Effort (RPE) rises for 3 weeks; week 4 is light (half the sets,    ║
║ 90 % of the weight).                                               ║
║                                                                    ║
║ A finished plan is one long list of days: week 1 day 1, day 2 …    ║
║ up to week 12. The app only remembers "which day is next".         ║
║ All plans are ORIGINAL. Sources: docs/PLANS_12_WEEKS.md            ║
╚══════════════════════════════════════════════════════════════════╝
*/
package com.gymcat.app.core.programs

import com.gymcat.app.core.model.EquipmentAccess
import com.gymcat.app.core.model.Goal
import com.gymcat.app.core.model.Level
import com.gymcat.app.core.model.Sex
import kotlin.math.ceil
import kotlin.math.roundToInt

/** The four answers that pick a plan. */
data class PlanKey(val sex: Sex, val goal: Goal, val equipment: EquipmentAccess, val level: Level) {
    /** Saved in the database, e.g. "w12_f_muscle_gym_1". Never change this format. */
    val id: String get() = "w12_" + (if (sex == Sex.FEMALE) "f" else "m") + "_" + goal.name.lowercase() + "_" +
        when (equipment) { EquipmentAccess.FULL_GYM -> "gym"; EquipmentAccess.HOME_DUMBBELLS -> "db"; EquipmentAccess.BODYWEIGHT -> "bw" } +
        "_" + level.ordinal
}

object Plans12 {
    const val WEEKS = 12
    const val BLOCK_WEEKS = 4
    const val MIN_MINUTES = 30
    const val MAX_MINUTES = 45

    fun daysPerWeek(level: Level) = when (level) { Level.BEGINNER -> 3; Level.INTERMEDIATE -> 4; Level.ADVANCED -> 5 }

    // ───────────────────── finding plans ─────────────────────
    private val keys: Map<String, PlanKey> = buildMap {
        for (s in Sex.entries) for (g in Goal.entries) for (e in EquipmentAccess.entries) for (l in Level.entries)
            PlanKey(s, g, e, l).let { put(it.id, it) }
    }
    private val built = HashMap<String, Program>()          // each plan is made once, then reused

    fun isPlan(id: String?) = id != null && id in keys
    fun keyOf(id: String?): PlanKey? = keys[id]

    @Synchronized
    fun byId(id: String?): Program? {
        val k = keys[id] ?: return null
        return built.getOrPut(k.id) { build(k) }
    }

    /** The 24 plans at one level. null filter = show all. */
    fun list(level: Level, sex: Sex? = null, goal: Goal? = null, equipment: EquipmentAccess? = null): List<Program> =
        keys.values.filter { it.level == level && (sex == null || it.sex == sex) && (goal == null || it.goal == goal) &&
            (equipment == null || it.equipment == equipment) }.mapNotNull { byId(it.id) }

    /**
     * Your recommended plan. If you can train fewer days than your level needs,
     * the plan with fewer days is offered (an unfinished 5-day plan helps less).
     * Example: advanced but only 4 days a week → the 4-day version.
     */
    fun recommend(sex: Sex, goal: Goal, equipment: EquipmentAccess, level: Level, days: Int): Program {
        val fits = when { days <= 3 -> Level.BEGINNER; days == 4 -> Level.INTERMEDIATE; else -> Level.ADVANCED }
        val use = if (fits.ordinal < level.ordinal) fits else level
        return byId(PlanKey(sex, goal, equipment, use).id)!!
    }

    // ───────────────────── where am I? ─────────────────────
    /** Day number in the list → week 1..12.  Example, 4 days a week: day 17 → 17 ÷ 4 = 4 → week 5. */
    fun weekOf(session: Int, daysPerWeek: Int) = (session / daysPerWeek + 1).coerceIn(1, WEEKS)
    fun blockOf(week: Int) = ((week - 1) / BLOCK_WEEKS).coerceIn(0, 2)          // 0, 1, 2
    fun isLight(week: Int) = week % BLOCK_WEEKS == 0                             // weeks 4, 8, 12

    /** Body-weight ladders start higher for trained people (only when you never set a step). */
    fun ladderStart(level: Level): Map<String, Int> = when (level) {
        Level.BEGINNER -> mapOf("pushup" to 1)
        Level.INTERMEDIATE -> mapOf("pushup" to 3, "pullup" to 2, "squat" to 2, "core" to 1)
        Level.ADVANCED -> mapOf("pushup" to 4, "pullup" to 4, "squat" to 3, "core" to 2, "handstand" to 1)
    }

    // ───────────────────── 1. the days ─────────────────────
    // Slots: SQ squat · HG hip hinge · HT hip thrust · LU lunge · LC leg curl · LX front of thigh ·
    // GA glute isolation · CA calves · HP flat press · IP incline press · FL chest fly · VP overhead press ·
    // VL pulldown/pull-up · HR row · RD rear shoulder · LR side raise · BI biceps · TR triceps ·
    // C1 abs · C2 obliques. A "2" is a different exercise for the same job.
    private class Layout(val en: String, val es: String, val slots: String)

    private fun dayLayouts(k: PlanKey): List<Layout> = if (k.sex == Sex.FEMALE) when (k.level) {
        Level.BEGINNER -> listOf(
            Layout("Glutes + pull", "Glúteo y jalón", "HT|SQ|HR|VP+GA|C1"),
            Layout("Hamstrings + push", "Femoral y empuje", "HG|HP|VL|LU|C2+LC"),
            Layout("Full body", "Cuerpo completo", "SQ2|HT2|HR2|HP2+GA2|C1+LR"),
        )
        Level.INTERMEDIATE -> listOf(
            Layout("Glutes + hamstrings", "Glúteo y femoral", "HT|HG|SQ2|LC+GA|C1"),
            Layout("Upper body A", "Tren superior A", "HP|VL|VP|HR2|C2+RD"),
            Layout("Legs + glutes", "Pierna y glúteo", "SQ|LU|HT2|GA2+C1|LC2"),
            Layout("Upper body B + core", "Tren superior B y abdomen", "HR|HP2|LR+VL2|TR+BI|C1+C2"),
        )
        Level.ADVANCED -> listOf(
            Layout("Glutes + hamstrings", "Glúteo y femoral", "HT|HG|LC+GA|C1"),
            Layout("Upper body A", "Tren superior A", "HP|VL|VP|HR2|C2+LR"),
            Layout("Legs + glutes", "Pierna y glúteo", "SQ|LU|HT2|LX+GA2"),
            Layout("Upper body B + core", "Tren superior B y abdomen", "HR|HP2|RD+LR|BI+TR|C1+C2"),
            Layout("Glutes + core", "Glúteo y abdomen", "HG2|SQ2|LC2+GA|C2+C1"),
        )
    } else when (k.level) {
        Level.BEGINNER -> listOf(
            Layout("Full body A", "Cuerpo completo A", "SQ|HP|HR|VP|BI+TR"),
            Layout("Full body B", "Cuerpo completo B", "HG|IP|VL|LR+BI2|C1"),
            Layout("Full body C", "Cuerpo completo C", "LU|HP2|HR2|VP2+TR2|C2+LC"),
        )
        Level.INTERMEDIATE -> listOf(
            Layout("Upper body A", "Tren superior A", "HP|HR|VP|VL2|BI+TR"),
            Layout("Legs A", "Pierna A", "SQ|HG2|LC+CA|C1"),
            Layout("Upper body B", "Tren superior B", "IP|VL|FL+RD|LR+BI2|TR2"),
            Layout("Legs B", "Pierna B", "HG|LU|LX+CA|C2"),
        )
        Level.ADVANCED -> listOf(
            Layout("Chest + shoulders", "Pecho y hombro", "HP|VP|FL+LR|TR"),
            Layout("Back + biceps", "Espalda y bíceps", "VL|HR|RD+BI|BI2"),
            Layout("Legs A", "Pierna A", "SQ|HG2|LC+CA|C1"),
            Layout("Upper body", "Tren superior", "IP|HR2|VP2+VL2|LR+TR2"),
            Layout("Legs B + arms", "Pierna B y brazos", "HG|LU|LX+C2|BI+TR"),
        )
    }

    // ───────────────────── 2. the exercises ─────────────────────
    // Each list = block 1, block 2, block 3. One name = the same in all 12 weeks.
    private fun l(vararg ids: String) = ids.toList()

    private fun gym(slot: String, k: PlanKey): List<String> {
        val w = k.sex == Sex.FEMALE; val g = k.goal
        return when (slot) {
            "SQ" -> when (g) {
                Goal.STRENGTH -> l("bb_back_squat")
                Goal.MUSCLE -> if (w) l("smith_squat", "smith_squat", "hack_squat") else l("bb_back_squat", "bb_back_squat", "hack_squat")
                Goal.FAT_LOSS -> if (w) l("db_goblet_squat", "smith_squat", "smith_squat") else l("db_goblet_squat", "leg_press", "bb_back_squat")
                Goal.GENERAL -> if (w) l("db_goblet_squat", "leg_press", "smith_squat") else l("leg_press", "db_goblet_squat", "bb_back_squat")
            }
            "SQ2" -> l("leg_press", "hack_squat", "leg_press")
            "HG" -> when (g) {
                Goal.STRENGTH -> if (w) l("sumo_deadlift") else l("bb_deadlift")
                Goal.MUSCLE -> l("bb_rdl")
                Goal.FAT_LOSS -> l("db_rdl", "bb_rdl", "bb_rdl")
                Goal.GENERAL -> if (w) l("db_rdl", "cable_pull_through", "bb_rdl") else l("bb_rdl", "trap_bar_deadlift", "trap_bar_deadlift")
            }
            "HG2" -> if (w) l("cable_pull_through", "back_extension", "bb_rdl") else l("back_extension", "db_rdl", "back_extension")
            "HT" -> if (g == Goal.STRENGTH || g == Goal.MUSCLE) l("bb_hip_thrust") else l("machine_hip_thrust", "bb_hip_thrust", "bb_hip_thrust")
            "HT2" -> l("smith_hip_thrust", "machine_hip_thrust", "smith_hip_thrust")
            "LU" -> if (w) l("db_bulgarian", "db_reverse_lunge", "smith_bulgarian") else l("db_lunge_walking", "db_bulgarian", "db_step_up")
            "LC" -> l("leg_curl_lying", "leg_curl_seated", "leg_curl_lying")
            "LC2" -> l("leg_curl_seated", "leg_curl_lying", "leg_curl_seated")
            "LX" -> l("leg_extension")
            "GA" -> l("hip_abduction", "cable_glute_kickback", "hip_abduction")
            "GA2" -> l("cable_glute_kickback", "hip_abduction", "cable_glute_kickback")
            "CA" -> l("calf_raise_standing", "calf_raise_seated", "calf_raise_leg_press")
            "HP" -> when {
                g == Goal.STRENGTH || (!w && g == Goal.MUSCLE) -> l("bb_bench_press")
                w -> l("db_bench_press", "machine_chest_press", "db_bench_press")
                else -> l("db_bench_press", "bb_bench_press", "bb_bench_press")
            }
            "HP2" -> if (w) l("machine_chest_press", "db_incline_press", "machine_chest_press") else l("db_bench_press", "machine_chest_press", "db_bench_press")
            "IP" -> l("db_incline_press", "bb_incline_press", "db_incline_press")
            "FL" -> l("cable_fly", "pec_deck", "cable_incline_fly")
            "VP" -> when {
                w -> l("db_shoulder_press_seated", "machine_shoulder_press", "db_shoulder_press_seated")
                g == Goal.STRENGTH -> l("bb_ohp")
                else -> l("db_shoulder_press_seated", "bb_ohp", "db_shoulder_press_seated")
            }
            "VP2" -> l("machine_shoulder_press", "arnold_press", "machine_shoulder_press")
            "VL" -> when {
                w -> l("lat_pulldown_wide", "lat_pulldown_close", "lat_pulldown_wide")
                k.level == Level.BEGINNER -> l("lat_pulldown_wide")
                else -> l("lat_pulldown_wide", "lat_pulldown_wide", "pl_pullup")
            }
            "VL2" -> l("lat_pulldown_close", "lat_pulldown_underhand", "straight_arm_pulldown")
            "HR" -> if (w) l("cable_row_seated", "machine_row", "cable_row_seated") else l("bb_row", "tbar_row", "bb_row")
            "HR2" -> if (w) l("db_row_one_arm", "db_chest_supported_row", "machine_row") else l("cable_row_seated", "db_chest_supported_row", "machine_row")
            "RD" -> l("face_pull", "reverse_pec_deck", "cable_rear_delt_fly")
            "LR" -> l("db_lateral_raise", "cable_lateral_raise", "machine_lateral_raise")
            "BI" -> if (w) l("db_curl", "cable_curl", "hammer_curl") else l("bb_curl", "db_incline_curl", "ez_preacher_curl")
            "BI2" -> l("hammer_curl", "cable_hammer_curl", "concentration_curl")
            "TR" -> if (w) l("pushdown_rope", "cable_overhead_extension", "pushdown_bar") else l("ez_skull_crusher", "pushdown_bar", "cable_overhead_extension")
            "TR2" -> l("pushdown_rope", "db_overhead_extension", "pushdown_single")
            "C1" -> if (w) l("dead_bug", "plank", "hollow_hold") else l("plank", "hanging_knee_raise", "cable_crunch")
            "C2" -> l("pallof_press", "side_plank", "cable_woodchop")
            "CF" -> if (w) l("incline_walk", "stair_climber", "incline_walk") else l("rowing_machine", "stationary_bike", "treadmill_run")
            else -> emptyList()
        }
    }

    // Dumbbells at home: no bench needed. A sturdy chair, sofa or step is enough.
    private fun dumbbells(slot: String, k: PlanKey): List<String> {
        val w = k.sex == Sex.FEMALE; val new = k.level == Level.BEGINNER
        return when (slot) {
            "SQ" -> l("db_goblet_squat")
            "SQ2" -> l("db_step_up", "db_goblet_squat", "db_step_up")
            "HG" -> l("db_rdl")
            "HG2" -> l("db_rdl_single", "db_rdl", "db_rdl_single")
            "HT" -> l("db_hip_thrust")
            "HT2" -> l("single_leg_hip_thrust", "db_hip_thrust", "single_leg_hip_thrust")
            "LU" -> if (w) l("db_bulgarian", "db_step_up", "db_reverse_lunge") else l("db_reverse_lunge", "db_bulgarian", "db_lunge_walking")
            "LC" -> if (k.level == Level.ADVANCED) l("db_rdl_single", "nordic_curl", "nordic_curl") else l("glute_bridge_bw", "db_rdl_single", "glute_bridge_bw")
            "LC2" -> l("glute_bridge_bw", "db_rdl_single", "glute_bridge_bw")
            "LX" -> l("db_step_up", "db_lunge_walking", "db_step_up")
            "GA" -> l("lateral_lunge", "single_leg_hip_thrust", "lateral_lunge")
            "GA2" -> l("glute_bridge_bw", "lateral_lunge", "single_leg_hip_thrust")
            "CA" -> l("calf_raise_single_db")
            "HP" -> l("db_floor_press")
            "HP2" -> pushUps(k)
            "IP" -> if (w || new) pushUps(k) else l("pu_decline")
            "FL" -> if (new) emptyList() else l("pu_wide")
            "VP" -> l("db_shoulder_press_standing", "arnold_press", "db_shoulder_press_standing")
            "VP2" -> l("arnold_press", "db_shoulder_press_seated", "arnold_press")
            // Men's back day opens with the row (the big lift); the pullover comes second.
            "VL" -> if (!w && k.level == Level.ADVANCED) l("db_row_one_arm") else l("db_pullover")
            "VL2" -> l("db_pullover")
            "HR", "HR2" -> l("db_row_one_arm", "db_row_one_arm", "db_row_one_arm", "db_pullover")   // the 4th is only a spare
            "RD" -> l("db_rear_delt_fly")
            "LR" -> l("db_lateral_raise", "db_upright_row", "db_lateral_raise")
            "BI" -> l("db_curl", "db_curl", "zottman_curl")
            "BI2" -> l("hammer_curl", "concentration_curl", "hammer_curl")
            "TR" -> l("db_overhead_extension", "db_skull_crusher", "db_overhead_extension")
            "TR2" -> l("db_kickback", "db_tate_press", "db_skull_crusher")
            "C1" -> if (w) l("dead_bug", "plank", "hollow_hold") else l("plank", "reverse_crunch", "lying_leg_raise")
            "C2" -> if (w) l("side_plank", "bird_dog", "side_plank_dip") else l("side_plank", "bicycle_crunch", "side_plank_dip")
            "CF" -> if (new) l("walk") else l("hiit")
            else -> emptyList()
        }
    }

    // Body weight: needs a pull-up bar, or a sturdy low bar for rows.
    // "ladder:…" = the step of that skill ladder you are on now.
    private fun bodyweight(slot: String, k: PlanKey): List<String> {
        val w = k.sex == Sex.FEMALE; val new = k.level == Level.BEGINNER; val adv = k.level == Level.ADVANCED
        return when (slot) {
            "SQ" -> l("ladder:squat")
            "SQ2" -> if (new) l("sq_bodyweight") else l("sq_bodyweight", "jump_squat", "jump_squat")
            "HG" -> if (new) l("glute_bridge_bw") else l("single_leg_hip_thrust", "nordic_curl", "nordic_curl")
            "HG2" -> if (new) l("glute_bridge_bw") else l("nordic_curl", "single_leg_hip_thrust", "nordic_curl")
            "HT" -> if (new) l("glute_bridge_bw", "single_leg_hip_thrust", "single_leg_hip_thrust") else l("single_leg_hip_thrust")
            "HT2" -> if (new) l("glute_bridge_bw") else l("single_leg_hip_thrust", "glute_bridge_bw", "single_leg_hip_thrust")
            "LU" -> if (adv) l("sq_bulgarian_bw", "sq_shrimp", "sq_bulgarian_bw") else l("sq_bulgarian_bw")
            "LC", "LC2" -> if (new) l("glute_bridge_bw") else l("glute_bridge_bw", "nordic_curl", "glute_bridge_bw")
            "LX" -> if (new) l("sumo_squat_hold") else l("sissy_squat", "jump_squat", "sissy_squat")
            "GA" -> l("bird_dog", "sumo_squat_hold", "bird_dog")
            "GA2" -> l("sumo_squat_hold", "bird_dog", "sumo_squat_hold")
            "HP" -> l("ladder:pushup")
            "HP2" -> pushUps(k)
            "IP" -> if (w || new) pushUps(k) else l("pu_decline")
            "FL" -> if (new) emptyList() else l("pu_wide")
            "VP" -> l("ladder:handstand")
            "VP2" -> l("pike_pushup")
            "VL" -> l("ladder:pullup")
            "VL2" -> if (new) l("pl_scap_pull", "pl_negative", "pl_negative") else l("pl_negative", "pl_chinup", "pl_chinup")
            "HR", "HR2" -> l("inverted_row")
            "RD" -> l("pl_scap_pull")
            "BI" -> if (new) emptyList() else l("pl_chinup")
            "TR" -> l("dip_bench")
            "TR2" -> if (new) l("dip_bench") else l("pu_diamond")
            "C1" -> if (!w) l("ladder:core") else if (new) l("dead_bug", "reverse_crunch", "hollow_hold") else l("hollow_hold", "lying_leg_raise", "hollow_hold")
            "C2" -> if (w) l("side_plank", "side_plank_dip", "heel_taps") else l("side_plank", "mountain_climber", "bicycle_crunch")
            "CF" -> if (new) l("walk") else l("hiit")
            else -> emptyList()
        }
    }

    private fun pushUps(k: PlanKey): List<String> = when (k.level) {
        Level.BEGINNER -> if (k.sex == Sex.FEMALE) l("pu_wall", "pu_incline", "pu_knee") else l("pu_incline", "pu_knee", "pu_standard")
        Level.INTERMEDIATE -> if (k.sex == Sex.FEMALE) l("pu_incline", "pu_knee", "pu_standard") else l("pu_standard")
        Level.ADVANCED -> if (k.sex == Sex.FEMALE) l("pu_knee", "pu_standard", "pu_standard") else l("pu_standard", "pu_wide", "pu_decline")
    }

    private fun pool(slot: String, k: PlanKey) = when (k.equipment) {
        EquipmentAccess.FULL_GYM -> gym(slot, k)
        EquipmentAccess.HOME_DUMBBELLS -> dumbbells(slot, k)
        EquipmentAccess.BODYWEIGHT -> bodyweight(slot, k)
    }

    // ───────────────────── facts about some exercises ─────────────────────
    val holds = setOf("plank", "side_plank", "dead_bug", "bird_dog", "hollow_hold", "sumo_squat_hold")      // logged in seconds
    val cardio = setOf("incline_walk", "stair_climber", "rowing_machine", "stationary_bike", "treadmill_run", "walk", "hiit")
    /** Done one side at a time, so a set takes twice as long. */
    val perSide = setOf("db_lunge_walking", "db_reverse_lunge", "db_bulgarian", "smith_bulgarian", "db_step_up", "lateral_lunge",
        "db_row_one_arm", "db_rdl_single", "single_leg_hip_thrust", "sq_bulgarian_bw", "sq_shrimp", "side_plank", "side_plank_dip",
        "bird_dog", "cable_glute_kickback", "calf_raise_single_db", "pallof_press", "cable_woodchop", "pushdown_single", "concentration_curl",
        "copenhagen_plank", "band_pallof", "kb_press", "kb_row", "kb_clean", "kb_windmill", "turkish_getup",
        "st_hip_flexor", "st_hamstring_seated", "st_pigeon", "st_figure4", "st_quad_standing", "st_calf_wall", "st_thoracic_open_book", "st_chest_doorway",
        "st_cross_body_shoulder", "st_triceps_overhead", "st_lat_side_bend", "st_neck_side", "st_worlds_greatest", "st_9090", "st_spinal_twist",
        "st_ankle_knee_wall", "st_wrist_flexor", "st_glute_seated")
    private val barbell = setOf("bb_back_squat", "bb_deadlift", "sumo_deadlift", "trap_bar_deadlift", "bb_rdl", "bb_hip_thrust",
        "bb_bench_press", "bb_incline_press", "bb_ohp", "bb_row", "smith_squat")
    /** Easy with only body weight → more reps. */
    private val easyBody = setOf("glute_bridge_bw", "sq_bodyweight", "pu_wall", "mountain_climber", "bicycle_crunch", "heel_taps",
        "reverse_crunch", "lying_leg_raise", "side_plank_dip", "hanging_knee_raise", "pl_scap_pull", "jump_squat")
    /** Hard at any level → fewer reps. */
    private val hardBody = setOf("nordic_curl", "pl_pullup", "pl_chinup", "pl_negative", "sq_shrimp", "pike_pushup")
    /** Small or awkward to load: never done with heavy, low reps. */
    private val neverHeavy = setOf("db_pullover", "back_extension", "cable_pull_through", "db_rdl_single", "db_step_up",
        "straight_arm_pulldown", "db_lunge_walking")
    private val bodyIds = setOf("sissy_squat", "single_leg_hip_thrust", "sq_bulgarian_bw", "dip_bench") + easyBody + hardBody

    private fun isBody(id: String) = id.startsWith("ladder:") || id.startsWith("pu_") || id in bodyIds

    // ───────────────────── 3. sets, reps, rest ─────────────────────
    private enum class Role { MAIN, SECOND, SMALL }
    private class Scheme(val min: Int, val max: Int, val rest: Int)

    private fun scheme(id: String, role: Role, k: PlanKey, block: Int): Scheme {
        fun p(a: Scheme, b: Scheme, c: Scheme) = listOf(a, b, c)[block]
        val g = k.goal
        val rest = when (g) { Goal.STRENGTH -> 90; Goal.MUSCLE -> 75; Goal.FAT_LOSS -> 45; Goal.GENERAL -> 60 }
        if (id in hardBody) return Scheme(if (g == Goal.STRENGTH) 3 else 4, if (g == Goal.STRENGTH) 6 else 8, rest + 30)
        if (id in easyBody) return p(Scheme(10, 15, 45), Scheme(12, 15, 45), Scheme(15, 20, 45))
        if (isBody(id)) return when (g) {
            Goal.STRENGTH -> p(Scheme(6, 10, 90), Scheme(6, 8, 105), Scheme(5, 8, 120))
            Goal.MUSCLE -> p(Scheme(8, 12, 75), Scheme(8, 15, 75), Scheme(10, 15, 75))
            Goal.FAT_LOSS -> p(Scheme(10, 15, 45), Scheme(12, 15, 45), Scheme(12, 20, 45))
            Goal.GENERAL -> p(Scheme(8, 12, 60), Scheme(10, 12, 60), Scheme(10, 15, 60))
        }
        val r = if (id in neverHeavy && role == Role.MAIN) Role.SECOND else role
        return when (r) {
            Role.MAIN -> when (g) {
                Goal.STRENGTH -> when {
                    // Real low reps need a bar or a stack. New lifters and dumbbells stay a bit higher.
                    k.equipment != EquipmentAccess.FULL_GYM -> p(Scheme(8, 10, 105), Scheme(6, 8, 120), Scheme(5, 7, 120))
                    k.level == Level.BEGINNER -> p(Scheme(6, 8, 120), Scheme(5, 7, 135), Scheme(5, 6, 150))
                    else -> p(Scheme(5, 6, 150), Scheme(4, 5, 165), Scheme(3, 5, 180))
                }
                Goal.MUSCLE -> p(Scheme(8, 10, 105), Scheme(8, 12, 105), Scheme(6, 8, 120))
                Goal.FAT_LOSS -> p(Scheme(10, 12, 75), Scheme(8, 10, 75), Scheme(6, 8, 90))
                Goal.GENERAL -> p(Scheme(10, 12, 75), Scheme(8, 10, 90), Scheme(6, 8, 90))
            }
            Role.SECOND -> when (g) {
                Goal.STRENGTH -> if (id in neverHeavy) Scheme(8, 10, 75) else p(Scheme(8, 10, 90), Scheme(6, 8, 90), Scheme(5, 7, 105))
                Goal.MUSCLE -> p(Scheme(10, 12, 75), Scheme(8, 12, 75), Scheme(8, 10, 75))
                Goal.FAT_LOSS -> p(Scheme(12, 15, 45), Scheme(10, 12, 45), Scheme(10, 12, 45))
                Goal.GENERAL -> p(Scheme(10, 12, 60), Scheme(10, 12, 60), Scheme(8, 10, 60))
            }
            Role.SMALL -> when (g) {
                Goal.STRENGTH -> p(Scheme(10, 12, 60), Scheme(8, 12, 60), Scheme(8, 10, 60))
                Goal.MUSCLE -> p(Scheme(10, 15, 60), Scheme(12, 15, 60), Scheme(12, 20, 60))
                Goal.FAT_LOSS -> p(Scheme(12, 15, 30), Scheme(12, 15, 30), Scheme(15, 20, 30))
                Goal.GENERAL -> p(Scheme(12, 15, 45), Scheme(12, 15, 45), Scheme(10, 12, 45))
            }
        }
    }

    /** Effort target. Goes up for 3 weeks, then an easy week. Heavy strength lifts stop at 8.5. */
    private fun rpe(k: PlanKey, week: Int, role: Role): Double {
        if (isLight(week)) return 6.0
        val start = when (k.level) { Level.BEGINNER -> 7.0; Level.INTERMEDIATE -> 7.5; Level.ADVANCED -> 8.0 }
        val e = start + 0.5 * ((week - 1) % BLOCK_WEEKS)
        return if (role == Role.MAIN && k.goal == Goal.STRENGTH) minOf(e, 8.5) else e
    }

    // ───────────────────── 4. how long does it take? ─────────────────────
    /**
     * Minutes = 3 to warm up + work + rest.
     *   work per set = reps × 3.5 s (or the seconds held) + 15 s to get ready; one-side moves count twice
     *   alternated pairs only rest after the second exercise (15 s to change places after the first)
     *   automatic warm-up sets of the first barbell lift ≈ 4 min
     * Example: 3 × 10 with 75 s rest → 3 × (35 + 15 + 75) = 375 s = 6.3 min
     */
    fun minutes(day: ProgramDay): Int {
        var sec = 180.0
        day.items.forEachIndexed { i, it ->
            if (it.minutes > 0) { sec += it.minutes * 60 + 60; return@forEachIndexed }
            val sets = if (day.light) lightSets(it.sets) else it.sets
            val one = if (it.holdSec > 0) it.holdSec.toDouble() else (it.repMin + it.repMax) / 2.0 * 3.5
            val work = one * (if (it.exerciseId in perSide) 2 else 1) + 15
            val pairFirst = it.superset != 0 && day.items.getOrNull(i + 1)?.superset == it.superset
            sec += sets * (work + if (pairFirst) 15 else it.restSec)
            if (it.warmups) sec += 240
        }
        return (sec / 60).roundToInt()
    }

    /** Light week: half the sets, rounded up (same rule as StrengthMath.deloadSets). */
    fun lightSets(sets: Int) = ceil(sets / 2.0).toInt().coerceAtLeast(1)

    /** Shortest and longest normal day of a plan, for "30–45 min". Light weeks are left out. */
    fun minuteRange(p: Program): IntRange {
        val m = p.days.filter { !it.light }.map { minutes(it) }
        return m.min()..m.max()
    }

    /** Changes the number of sets until the day takes 30–45 minutes. */
    private fun fit(items: List<TemplateItem>): List<TemplateItem> {
        var list = items
        fun time() = minutes(ProgramDay("", "", list))
        // An exercise and its superset partner always change together.
        fun change(i: Int, by: Int) {
            val s = list[i].superset
            list = list.mapIndexed { j, x -> if (j == i || (s != 0 && x.superset == s)) x.copy(sets = x.sets + by) else x }
        }
        fun drop(i: Int) { val s = list[i].superset; list = list.filterIndexed { j, x -> !(j == i || (s != 0 && x.superset == s)) } }
        while (time() > MAX_MINUTES) {
            // Too long: take a set from the end of the list (least important first), then a whole exercise.
            val i = list.indices.lastOrNull { it > 0 && list[it].minutes == 0 && list[it].sets > 2 }
            if (i != null) change(i, -1)
            else if (list[0].sets > 3) change(0, -1)
            else drop(list.indices.last { list[it].minutes == 0 })
        }
        while (time() < MIN_MINUTES) {
            val i = list.indices.filter { list[it].minutes == 0 && list[it].sets < 5 }.minByOrNull { list[it].sets * 10 + it } ?: break
            change(i, +1)
        }
        return list
    }

    // ───────────────────── putting it together ─────────────────────
    private fun blockDay(layout: Layout, k: PlanKey, block: Int): List<TemplateItem> {
        val used = mutableSetOf<String>()
        val items = mutableListOf<TemplateItem>()
        // Shorter tail when the day also ends with cardio.
        val withCardio = k.goal == Goal.FAT_LOSS || k.goal == Goal.GENERAL
        var pair = 0
        layout.slots.split("|").forEachIndexed { pos, group ->
            // Pick this block's exercise; if the day already has it, take another from the same list.
            val ids = group.split("+").mapNotNull { slot ->
                val p = pool(slot, k)
                if (p.isEmpty()) null else (listOf(p[block % p.size]) + p).firstOrNull { it !in used }?.also { used += it }
            }
            if (ids.size > 1) pair++
            ids.forEach { id ->
                val role = when { pos == 0 -> Role.MAIN; ids.size == 1 && !group.startsWith("C") -> Role.SECOND; else -> Role.SMALL }
                val s = scheme(id, role, k, block)
                val sets = when (role) {
                    Role.MAIN -> if (k.level == Level.BEGINNER) 3 else 4
                    Role.SECOND -> 3
                    Role.SMALL -> if (k.level == Level.BEGINNER) 2 else 3
                }
                items += if (id in holds) TemplateItem(id, sets, holdSec = listOf(25, 35, 45)[block], restSec = minOf(s.rest, 45),
                        superset = if (ids.size > 1) pair else 0)
                    else TemplateItem(id, sets, s.min, s.max, restSec = s.rest, warmups = pos == 0 && id in barbell,
                        superset = if (ids.size > 1) pair else 0)
            }
        }
        if (withCardio) {
            val min = if (k.goal == Goal.FAT_LOSS) listOf(8, 10, 10)[block] else 6
            pool("CF", k).let { items += TemplateItem(it[block % it.size], 1, minutes = min) }
        }
        return fit(items)
    }

    private fun build(k: PlanKey): Program {
        val layouts = dayLayouts(k)
        val blocks = (0..2).map { b -> layouts.map { blockDay(it, k, b) } }
        val days = (1..WEEKS).flatMap { week ->
            layouts.mapIndexed { d, lay ->
                ProgramDay("Week $week · Day ${d + 1} · ${lay.en}", "Sem $week · Día ${d + 1} · ${lay.es}",
                    blocks[blockOf(week)][d].mapIndexed { i, it ->
                        if (it.minutes > 0) it else it.copy(rpe = rpe(k, week, if (i == 0) Role.MAIN else Role.SECOND)) },
                    light = isLight(week))
            }
        }
        val en = names(k, false); val es = names(k, true)
        return Program(k.id, en.first, es.first, en.second, es.second, layouts.size, days, WEEKS)
    }

    private fun names(k: PlanKey, es: Boolean): Pair<String, String> {
        val w = k.sex == Sex.FEMALE
        fun t(en: String, sp: String) = if (es) sp else en
        val who = if (w) t("Women", "Mujer") else t("Men", "Hombre")
        val goal = when (k.goal) {
            Goal.STRENGTH -> t("Strength", "Fuerza"); Goal.MUSCLE -> t("Muscle", "Músculo")
            Goal.FAT_LOSS -> t("Fat loss", "Bajar grasa"); Goal.GENERAL -> t("Fitness", "Condición")
        }
        val gear = when (k.equipment) {
            EquipmentAccess.FULL_GYM -> t("Gym", "Gimnasio"); EquipmentAccess.HOME_DUMBBELLS -> t("Dumbbells", "Mancuernas")
            EquipmentAccess.BODYWEIGHT -> t("Body weight", "Peso corporal")
        }
        val focus = if (w) t("More work for glutes, hamstrings and core.", "Más trabajo de glúteo, femoral y abdomen.")
            else t("More work for chest, shoulders, back and arms.", "Más trabajo de pecho, hombro, espalda y brazos.")
        val how = when (k.goal) {
            Goal.STRENGTH -> t("Fewer reps, more weight and longer rests.", "Menos repeticiones, más peso y descansos largos.")
            Goal.MUSCLE -> t("Medium and high reps, close to your limit.", "Repeticiones medias y altas, cerca de tu límite.")
            Goal.FAT_LOSS -> t("Weights to keep muscle, short rests and cardio at the end. Fat loss also depends on what you eat.",
                "Pesas para conservar músculo, descansos cortos y cardio al final. Bajar grasa también depende de lo que comes.")
            Goal.GENERAL -> t("A bit of everything: strength, muscle and cardio.", "Un poco de todo: fuerza, músculo y cardio.")
        }
        val need = when (k.equipment) {
            EquipmentAccess.FULL_GYM -> ""
            EquipmentAccess.HOME_DUMBBELLS -> t(" You need dumbbells, a sturdy chair or step and, on some days, something to hold your feet.", " Necesitas mancuernas, una silla o escalón firme y, en algunos días, dónde sujetar los pies.")
            EquipmentAccess.BODYWEIGHT -> t(" You need a pull-up bar, a low bar that holds your weight, a sturdy chair and something to hold your feet.", " Necesitas una barra para dominadas, una barra baja que aguante tu peso, una silla firme y dónde sujetar los pies.")
        }
        return "$who · $goal · $gear" to "$focus $how$need"
    }
}
