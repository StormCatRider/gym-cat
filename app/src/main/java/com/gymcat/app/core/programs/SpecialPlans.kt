/*
╔══════════════════════════════════════════════════════════════════╗
║ PLAIN-ENGLISH GUIDE — core/programs/SpecialPlans.kt                ║
║ 12 special plans of 12 weeks, each with one clear aim: glutes,     ║
║ V-shape back, chest and arms, core, first pull-up, run 5K, short   ║
║ 20-minute days, kettlebell, bands, mobility and push/pull/legs.    ║
║                                                                    ║
║ They work like Plans12.kt (3 blocks, light weeks 4, 8 and 12) but  ║
║ here every day is written by hand:                                 ║
║   main("bb_hip_thrust")         → the big lift of the day          ║
║   more("db_rdl")                → second exercises                 ║
║   small("hip_abduction", pair=1)→ small ones; same pair number =   ║
║                                   alternated (superset)            ║
║   Up to 3 names = block 1, block 2, block 3.                       ║
╚══════════════════════════════════════════════════════════════════╝
*/
package com.gymcat.app.core.programs

import kotlin.math.roundToInt

object SpecialPlans {
    /** One exercise of a day, before it's turned into the 3 blocks. */
    private class Slot(val ids: List<String>, val sets: Int, val reps: List<IntRange>, val rest: Int, val pair: Int = 0,
                       val warm: Boolean = false, val hold: List<Int>? = null, val minutes: List<Int>? = null)
    private class Day(val en: String, val es: String, vararg val slots: Slot)

    private val heavy = listOf(8..10, 6..8, 5..7)
    private val medium = listOf(10..12, 8..12, 8..10)
    private val light = listOf(12..15, 12..15, 15..20)
    private val body = listOf(8..12, 10..12, 10..15)
    private val hard = listOf(3..5, 4..6, 5..8)               // hard body-weight moves

    private fun main(vararg id: String, sets: Int = 4, reps: List<IntRange> = heavy, warm: Boolean = false) = Slot(id.toList(), sets, reps, 120, warm = warm)
    private fun more(vararg id: String, sets: Int = 3, reps: List<IntRange> = medium, rest: Int = 75, pair: Int = 0) = Slot(id.toList(), sets, reps, rest, pair)
    private fun small(vararg id: String, sets: Int = 3, reps: List<IntRange> = light, rest: Int = 60, pair: Int = 0) = Slot(id.toList(), sets, reps, rest, pair)
    private fun hold(vararg id: String, sets: Int = 3, sec: List<Int> = listOf(25, 35, 45), pair: Int = 0) =
        Slot(id.toList(), sets, emptyList(), 45, pair, hold = sec)
    private fun stretch(vararg id: String, sec: List<Int> = listOf(30, 40, 45)) = Slot(id.toList(), 1, emptyList(), 5, hold = sec)
    private fun cardio(vararg id: String, min: List<Int>) = Slot(id.toList(), 1, emptyList(), 0, minutes = min)

    /** Picks one exercise per block and turns the slots into a normal 12-week program. startRpe rises 0.5 a week. */
    private fun twelveWeeks(id: String, en: String, es: String, dEn: String, dEs: String, startRpe: Double, vararg days: Day): Program {
        val list = (1..Plans12.WEEKS).flatMap { week ->
            val b = Plans12.blockOf(week); val easy = Plans12.isLight(week)
            days.mapIndexed { d, day ->
                ProgramDay("Week $week · Day ${d + 1} · ${day.en}", "Sem $week · Día ${d + 1} · ${day.es}", day.slots.map { s ->
                    val ex = s.ids[b % s.ids.size]
                    val rpe = if (easy) 6.0 else startRpe + 0.5 * ((week - 1) % Plans12.BLOCK_WEEKS)
                    when {
                        s.minutes != null -> TemplateItem(ex, 1, minutes = s.minutes[b])
                        s.hold != null -> TemplateItem(ex, s.sets, holdSec = s.hold[b], rpe = rpe, restSec = s.rest, superset = s.pair)
                        else -> TemplateItem(ex, s.sets, s.reps[b].first, s.reps[b].last, rpe, s.rest, s.warm, superset = s.pair)
                    }
                }, light = easy)
            }
        }
        return Program(id, en, es, dEn, dEs, days.size, list, Plans12.WEEKS)
    }

    // ───────────────────── glutes ─────────────────────
    private fun glutesGym() = twelveWeeks("s12_glutes_gym", "Glutes · Gym", "Glúteo · Gimnasio",
        "Glutes three times a week, plus one upper-body day to stay balanced.",
        "Glúteo tres veces por semana, más un día de tren superior para no descuidarlo.", 7.5,
        Day("Heavy glutes", "Glúteo pesado", main("bb_hip_thrust", warm = true), more("bb_rdl"), more("db_bulgarian", "db_reverse_lunge", "smith_bulgarian"),
            small("hip_abduction", "cable_glute_kickback", pair = 1), hold("dead_bug", "plank", "hollow_hold", sets = 2, pair = 1)),
        Day("Upper body", "Tren superior", main("lat_pulldown_wide", "lat_pulldown_close", "lat_pulldown_wide", sets = 3), more("db_bench_press", "machine_chest_press", "db_incline_press"),
            more("cable_row_seated", "machine_row"), small("db_lateral_raise", "cable_lateral_raise", pair = 1), small("pushdown_rope", "db_curl", pair = 1)),
        Day("Glutes + quads", "Glúteo y cuádriceps", main("smith_squat", "hack_squat", "smith_squat"), more("machine_hip_thrust", "smith_hip_thrust"),
            more("db_step_up", "leg_press", "db_step_up"), small("cable_glute_kickback", "hip_abduction", pair = 1), small("leg_curl_seated", "leg_curl_lying", pair = 1)),
        Day("Glutes + core", "Glúteo y abdomen", main("cable_pull_through", "back_extension", "cable_pull_through", reps = medium), more("bb_glute_bridge", reps = light),
            more("lateral_lunge", "db_rdl_single"), small("hip_abduction", pair = 1), hold("side_plank", "copenhagen_plank", "side_plank", sets = 2, pair = 1)))

    private fun glutesHome() = twelveWeeks("s12_glutes_home", "Glutes · Dumbbells", "Glúteo · Mancuernas",
        "Three days at home. You need dumbbells and a sturdy sofa or chair.",
        "Tres días en casa. Necesitas mancuernas y un sofá o silla firme.", 7.5,
        Day("Hip thrust", "Hip thrust", main("db_hip_thrust", reps = medium), more("db_rdl"), more("db_reverse_lunge", "db_bulgarian"),
            small("glute_bridge_bw", pair = 1), hold("dead_bug", "hollow_hold", sets = 2, pair = 1)),
        Day("One leg at a time", "Una pierna a la vez", main("db_bulgarian", "db_step_up", "db_bulgarian", sets = 3, reps = medium), more("single_leg_hip_thrust", reps = body),
            more("db_rdl_single"), small("lateral_lunge"), hold("side_plank", sets = 2)),
        Day("Glutes + upper body", "Glúteo y tren superior", main("db_goblet_squat", reps = medium), more("db_hip_thrust", reps = light),
            more("db_row_one_arm", pair = 1), more("db_floor_press", pair = 1), small("db_lateral_raise", sets = 2)))

    // ───────────────────── back, chest, arms ─────────────────────
    private fun vTaper() = twelveWeeks("s12_vshape_gym", "Wide back and shoulders · Gym", "Espalda ancha y hombro · Gimnasio",
        "The V shape: lats and side shoulders twice a week, with legs and chest included.",
        "La forma en V: dorsales y hombro lateral dos veces por semana, sin dejar pierna ni pecho.", 7.5,
        Day("Wide back", "Espalda ancha", main("lat_pulldown_wide", "pl_pullup", "pl_pullup", reps = listOf(8..10, 5..8, 6..10)), more("tbar_row", "bb_row"), more("straight_arm_pulldown", "machine_pullover"),
            small("face_pull", "reverse_pec_deck", pair = 1), small("db_incline_curl", "cable_curl", pair = 1)),
        Day("Shoulders + chest", "Hombro y pecho", main("bb_ohp", "db_shoulder_press_seated", "bb_ohp", warm = true), more("db_incline_press", "bb_incline_press"),
            small("cable_lateral_raise", "db_lateral_raise", "machine_lateral_raise", sets = 4), small("cable_rear_delt_fly", "face_pull", pair = 1), small("pushdown_bar", "pushdown_rope", pair = 1)),
        Day("Legs", "Pierna", main("bb_back_squat", "hack_squat", "bb_back_squat", warm = true), more("bb_rdl"), small("leg_curl_lying", "leg_curl_seated", pair = 1),
            small("calf_raise_standing", pair = 1), hold("plank", "hollow_hold")),
        Day("Thick back + side shoulders", "Espalda y hombro lateral", main("cable_row_seated", "db_chest_supported_row", "cable_row_seated"), more("lat_pulldown_close", "lat_pulldown_underhand"),
            small("machine_lateral_raise", "cable_lateral_raise", sets = 4), small("db_shrug", pair = 1), small("hammer_curl", pair = 1)))

    private fun chestArms() = twelveWeeks("s12_chest_arms_gym", "Chest and arms · Gym", "Pecho y brazos · Gimnasio",
        "Chest and arms twice a week, with back and legs to stay balanced.",
        "Pecho y brazos dos veces por semana, con espalda y pierna para mantener el equilibrio.", 7.5,
        Day("Heavy chest + triceps", "Pecho pesado y tríceps", main("bb_bench_press", warm = true), more("db_incline_press", "bb_incline_press"), small("cable_fly", "pec_deck"),
            small("ez_skull_crusher", "cable_overhead_extension", pair = 1), small("pushdown_rope", "pushdown_bar", pair = 1)),
        Day("Back + biceps", "Espalda y bíceps", main("bb_row", "tbar_row", "bb_row"), more("lat_pulldown_wide"), small("face_pull"),
            small("bb_curl", "ez_preacher_curl", pair = 1), small("hammer_curl", "cable_hammer_curl", pair = 1)),
        Day("Legs", "Pierna", main("bb_back_squat", "leg_press", "bb_back_squat", warm = true), more("bb_rdl"), small("leg_extension", pair = 1), small("leg_curl_seated", pair = 1), small("cable_crunch", "hanging_knee_raise")),
        Day("Upper chest + arms", "Pecho alto y brazos", main("db_incline_press", "smith_incline_press", "db_incline_press"), more("machine_chest_press", "dip_parallel", "dip_parallel", reps = body),
            small("cable_curl", "db_incline_curl", pair = 1), small("db_overhead_extension", "pushdown_rope", pair = 1), small("db_lateral_raise")))

    // ───────────────────── body weight ─────────────────────
    private fun core() = twelveWeeks("s12_core", "Core and posture", "Abdomen y postura",
        "Abs, obliques, glutes and upper back, with no equipment. It makes the middle stronger; it doesn't burn belly fat by itself.",
        "Abdomen, oblicuos, glúteo y espalda alta, sin equipo. Fortalece el centro del cuerpo; por sí solo no quita grasa de la panza.", 7.0,
        Day("Front", "Frente", hold("dead_bug", "hollow_hold", sets = 4), small("reverse_crunch", "lying_leg_raise", pair = 1), hold("plank", pair = 1), small("glute_bridge_bw"), small("bicycle_crunch", "v_up", "v_up", reps = body)),
        Day("Sides", "Costados", hold("side_plank", "copenhagen_plank", "side_plank", sets = 4), small("heel_taps", "side_plank_dip", pair = 1), hold("bird_dog", pair = 1), small("single_leg_hip_thrust", reps = body), small("mountain_climber")),
        Day("Everything", "Todo", hold("hollow_hold", sets = 4, sec = listOf(20, 30, 40)), small("flutter_kicks", pair = 1), hold("side_plank", pair = 1), small("crunch", "lying_leg_raise"), small("sq_bodyweight"), hold("plank", sets = 2)))

    private fun firstPullup() = twelveWeeks("s12_first_pullup", "First pull-up", "Primera dominada",
        "From hanging to your first strict pull-up. You need a bar and a resistance band. The pull-up ladder moves you up when you're ready.",
        "De colgarte a tu primera dominada estricta. Necesitas una barra y una liga. La escalera de dominada te sube de nivel cuando estés listo.", 7.5,
        Day("Pull-up practice", "Práctica de dominada", main("ladder:pullup", reps = hard), more("inverted_row", reps = body), small("band_pull_apart"),
            small("pu_incline", "pu_knee", "pu_standard", reps = body, pair = 1), hold("dead_bug", "hollow_hold", pair = 1)),
        Day("Strong back", "Espalda fuerte", more("band_row", sets = 4), more("pl_scap_pull", reps = body), small("band_curl", pair = 1), small("band_face_pull", pair = 1), small("sq_bodyweight", "sq_bulgarian_bw", reps = body), hold("plank", sets = 2)),
        Day("Lower slowly", "Bajar lento", main("pl_negative", reps = hard), more("pl_band", reps = body), more("inverted_row", sets = 2, reps = body), small("glute_bridge_bw", pair = 1), small("lying_leg_raise", "reverse_crunch", pair = 1)))

    // ───────────────────── at home, short ─────────────────────
    private fun express() = twelveWeeks("s12_express", "20 minutes · Dumbbells", "20 minutos · Mancuernas",
        "Three short full-body days for busy weeks. Everything goes in pairs to save time.",
        "Tres días cortos de cuerpo completo para semanas ocupadas. Todo va en pares para ahorrar tiempo.", 7.5,
        Day("A", "A", more("db_goblet_squat", rest = 60, pair = 1), more("db_floor_press", rest = 60, pair = 1), small("db_row_one_arm", sets = 2, pair = 2), hold("plank", sets = 2, pair = 2)),
        Day("B", "B", more("db_rdl", rest = 60, pair = 1), more("db_shoulder_press_standing", rest = 60, pair = 1), small("db_reverse_lunge", sets = 2, pair = 2), hold("dead_bug", sets = 2, pair = 2)),
        Day("C", "C", more("db_hip_thrust", rest = 60, pair = 1), more("db_row_one_arm", rest = 60, pair = 1), small("db_curl", sets = 2, pair = 2), small("db_overhead_extension", sets = 2, pair = 2)))

    private fun kettlebell() = twelveWeeks("s12_kettlebell", "Kettlebell", "Pesa rusa",
        "Strength and conditioning with one kettlebell. Learn the swing and the clean with a light one first.",
        "Fuerza y condición con una pesa rusa. Aprende primero el swing y la cargada con poco peso.", 7.0,
        Day("Swing + press", "Swing y empuje", more("kb_deadlift", "kb_swing", "kb_swing", sets = 4, reps = light), more("kb_press"), more("kb_goblet_squat"), more("kb_row", rest = 60), hold("dead_bug", "plank", sets = 2)),
        Day("Legs + core", "Pierna y abdomen", more("kb_goblet_squat", "kb_front_squat", "kb_front_squat", sets = 4), more("kb_swing", reps = light), more("sq_bulgarian_bw", reps = body), small("kb_windmill", sets = 2, reps = listOf(5..6, 6..8, 6..8)), hold("side_plank", sets = 2)),
        Day("Full body", "Cuerpo completo", more("kb_deadlift", "kb_clean", "kb_clean", sets = 4, reps = listOf(8..10, 6..8, 6..8)), more("kb_row"), more("pu_incline", "pu_standard", "pu_standard", reps = body),
            more("turkish_getup", sets = 2, reps = listOf(1..2, 2..3, 2..3), rest = 60), small("kb_swing", reps = light)))

    private fun bands() = twelveWeeks("s12_bands", "Resistance bands", "Ligas de resistencia",
        "Full body with bands, at home or traveling. You need a firm place to anchor them. Check them for cracks before each day.",
        "Cuerpo completo con ligas, en casa o de viaje. Necesitas un punto firme para fijarlas. Revisa que no estén agrietadas antes de cada día.", 7.5,
        Day("A", "A", more("band_squat", sets = 4, reps = light), more("band_chest_press", reps = light), more("band_row", reps = light), small("band_lateral_raise", pair = 1), small("band_curl", pair = 1), small("band_pallof", sets = 2)),
        Day("B", "B", more("band_good_morning", sets = 4, reps = light), more("band_overhead_press", reps = light), more("band_face_pull", reps = light), small("band_pushdown", pair = 1), small("band_pull_apart", pair = 1), hold("plank", sets = 2)),
        Day("C", "C", more("sq_bulgarian_bw", reps = body), more("band_row", reps = light), more("pu_incline", "pu_knee", "pu_standard", reps = body), more("band_good_morning", reps = light), small("band_lateral_raise", pair = 1), small("band_pushdown", pair = 1)))

    private fun mobility() = twelveWeeks("s12_mobility", "Mobility and stretching", "Movilidad y estiramiento",
        "Three calm days of about 15 minutes. Good on its own or on your rest days. Stretch until you feel tension, never pain.",
        "Tres días tranquilos de unos 15 minutos. Sirve solo o en tus días de descanso. Estira hasta sentir tensión, nunca dolor.", 5.0,
        Day("Hips + legs", "Cadera y pierna", stretch("st_cat_cow"), stretch("st_hip_flexor"), stretch("st_hamstring_seated"), stretch("st_pigeon", "st_figure4"), stretch("st_butterfly"), stretch("st_quad_standing"), stretch("st_calf_wall"), stretch("st_squat_hold")),
        Day("Back + shoulders", "Espalda y hombro", stretch("st_cat_cow"), stretch("st_thoracic_open_book"), stretch("st_child_pose"), stretch("st_chest_doorway"), stretch("st_cross_body_shoulder"), stretch("st_triceps_overhead"), stretch("st_lat_side_bend"), stretch("st_neck_side")),
        Day("Whole body", "Cuerpo completo", stretch("st_worlds_greatest"), stretch("st_down_dog"), stretch("st_cobra"), stretch("st_9090"), stretch("st_spinal_twist"), stretch("st_hamstring_fold"), stretch("st_ankle_knee_wall"), stretch("st_wrist_flexor")))

    private fun ppl() = twelveWeeks("s12_ppl6_gym", "Push, pull, legs · 6 days", "Empuje, jalón y pierna · 6 días",
        "For experienced lifters who like to train almost every day. Each muscle twice a week.",
        "Para gente con experiencia a la que le gusta entrenar casi diario. Cada músculo dos veces por semana.", 7.5,
        Day("Push A", "Empuje A", main("bb_bench_press", warm = true), more("db_shoulder_press_seated"), small("cable_fly", "pec_deck", pair = 1), small("cable_lateral_raise", pair = 1), small("pushdown_rope")),
        Day("Pull A", "Jalón A", main("bb_row", "pendlay_row", "bb_row"), more("lat_pulldown_wide"), small("face_pull", pair = 1), small("bb_curl", pair = 1), small("hammer_curl")),
        Day("Legs A", "Pierna A", main("bb_back_squat", warm = true), more("bb_rdl"), small("leg_extension", pair = 1), small("calf_raise_standing", pair = 1), hold("plank", "hollow_hold")),
        Day("Push B", "Empuje B", main("bb_ohp", warm = true), more("db_incline_press"), more("machine_chest_press"), small("db_lateral_raise", pair = 1), small("cable_overhead_extension", pair = 1)),
        Day("Pull B", "Jalón B", main("pl_pullup", reps = listOf(4..8, 5..8, 6..10)), more("cable_row_seated"), small("straight_arm_pulldown", pair = 1), small("reverse_pec_deck", pair = 1), small("db_incline_curl", "cable_curl")),
        Day("Legs B", "Pierna B", main("bb_deadlift", sets = 3, warm = true), more("leg_press"), small("leg_curl_seated", pair = 1), small("hip_abduction", pair = 1), small("cable_crunch")))

    // ───────────────────── run 5K ─────────────────────
    // times × (run minutes, walk minutes). The last week ends with the 5K.
    private class Run(val times: Int, val run: Double, val walk: Double) { val total: Int get() = (times * (run + walk)).roundToInt() }
    private val runs = listOf(Run(8, 1.0, 2.0), Run(8, 1.5, 2.0), Run(7, 2.0, 2.0), Run(6, 2.0, 2.0),
        Run(6, 3.0, 2.0), Run(5, 4.0, 2.0), Run(4, 6.0, 2.0), Run(4, 4.0, 2.0),
        Run(3, 9.0, 2.0), Run(2, 14.0, 2.0), Run(1, 30.0, 0.0), Run(1, 20.0, 0.0))

    private fun min(x: Double) = if (x % 1.0 == 0.0) "${x.toInt()} min" else "${x.toInt()}:30 min"

    private fun run5k(): Program {
        val days = (1..Plans12.WEEKS).flatMap { week ->
            val r = runs[week - 1]
            fun day(d: Int, en: String, es: String, items: List<TemplateItem>) =
                ProgramDay("Week $week · Day $d · $en", "Sem $week · Día $d · $es", items, light = Plans12.isLight(week))
            // Day 2 also has strength, so from week 5 its run stays short (like week 8).
            val r2 = if (week >= 5) runs[7] else r
            fun how(r: Run) = if (r.walk == 0.0) "Run ${min(r.run)} easy" to "Corre ${min(r.run)} suave"
                else "${r.times} × run ${min(r.run)}, walk ${min(r.walk)}" to "${r.times} × corre ${min(r.run)}, camina ${min(r.walk)}"
            fun run(r: Run) = listOf(TemplateItem("walk", 1, minutes = 5), TemplateItem("outdoor_run", 1, minutes = r.total))
            val strength = listOf(TemplateItem("glute_bridge_bw", 2, 12, 15, 7.0, 45, superset = 1), TemplateItem("calf_raise_single_db", 2, 12, 15, 7.0, 45, superset = 1),
                TemplateItem("sq_bodyweight", 2, 12, 15, 7.0, 60), TemplateItem("side_plank", 2, holdSec = 30, rpe = 7.0, restSec = 30))
            val last = if (week == Plans12.WEEKS) day(3, "Your 5K! (3.1 mi)", "¡Tus 5K!", listOf(TemplateItem("walk", 1, minutes = 5), TemplateItem("outdoor_run", 1, minutes = 35)))
                else day(3, how(r).first, how(r).second, run(r))
            listOf(day(1, how(r).first, how(r).second, run(r)), day(2, how(r2).first + " + strength", how(r2).second + " y fuerza", run(r2) + strength), last)
        }
        return Program("s12_run5k", "Run 5K", "Corre 5K",
            "From walking to running 5 km (3.1 mi). Run slowly enough to talk. Leave a rest day between runs, and repeat a week if it felt too hard.",
            "De caminar a correr 5 km. Corre tan lento que puedas platicar. Deja un día de descanso entre carreras y repite la semana si se te hizo muy pesada.", 3, days, Plans12.WEEKS)
    }

    // Made the first time they're needed.
    val all: List<Program> by lazy {
        listOf(glutesGym(), glutesHome(), vTaper(), chestArms(), core(), firstPullup(), run5k(), express(), kettlebell(), bands(), mobility(), ppl())
    }
    fun byId(id: String?): Program? = if (id?.startsWith("s12_") == true) all.firstOrNull { it.id == id } else null
}
