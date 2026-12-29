/*
╔══════════════════════════════════════════════════════════════════╗
║ PLAIN-ENGLISH GUIDE — core/programs/QuickRoutines.kt               ║
║ One-day routines to start right now, without following a plan.     ║
║ You can also copy one to "My routines" and change it.              ║
║ gear = what you need; it's used by the filter on the screen.       ║
╚══════════════════════════════════════════════════════════════════╝
*/
package com.gymcat.app.core.programs

/** What you need for a quick routine (order matters: it matches the "quick_gear" texts). */
enum class QuickGear { NONE, DUMBBELL, KETTLEBELL, GYM }

data class QuickRoutine(val id: String, val emoji: String, val nameEn: String, val nameEs: String,
                        val noteEn: String, val noteEs: String, val gear: QuickGear, val items: List<TemplateItem>) {
    fun name(es: Boolean) = if (es) nameEs else nameEn
    fun note(es: Boolean) = if (es) noteEs else noteEn
    val minutes: Int get() = Plans12.minutes(ProgramDay(nameEn, nameEs, items))
}

object QuickRoutines {
    private fun x(id: String, sets: Int, min: Int, max: Int, rest: Int = 45, pair: Int = 0) = TemplateItem(id, sets, min, max, 7.5, rest, superset = pair)
    private fun h(id: String, sets: Int, sec: Int, rest: Int = 30, pair: Int = 0) = TemplateItem(id, sets, holdSec = sec, rpe = 7.5, restSec = rest, superset = pair)
    private fun s(id: String, sec: Int = 30) = TemplateItem(id, 1, holdSec = sec, restSec = 5)
    private fun c(id: String, min: Int) = TemplateItem(id, 1, minutes = min)

    val all = listOf(
        QuickRoutine("q_abs", "🧱", "Short abs", "Abdomen corto", "Front and sides of the core.", "Frente y costados del abdomen.", QuickGear.NONE,
            listOf(h("dead_bug", 2, 30), x("reverse_crunch", 2, 12, 15, 30, 1), h("side_plank", 2, 25, 30, 1), h("plank", 2, 35))),
        QuickRoutine("q_glutes", "🍑", "Glutes at home", "Glúteo en casa", "Only the floor and a chair.", "Solo el piso y una silla.", QuickGear.NONE,
            listOf(x("glute_bridge_bw", 3, 15, 20), x("single_leg_hip_thrust", 3, 10, 12), x("sq_bulgarian_bw", 3, 10, 12), h("bird_dog", 2, 30))),
        QuickRoutine("q_hotel", "🧳", "Hotel room", "Cuarto de hotel", "Full body, no equipment, no jumping.", "Cuerpo completo, sin equipo ni saltos.", QuickGear.NONE,
            listOf(x("sq_bodyweight", 3, 15, 20, 45, 1), x("pu_incline", 3, 10, 15, 45, 1), x("single_leg_hip_thrust", 3, 10, 12), x("dip_bench", 2, 8, 12), h("plank", 2, 40))),
        QuickRoutine("q_hiit", "🔥", "Sweat circuit", "Circuito para sudar", "Fast circuit with jumps. Warm up first.", "Circuito rápido con saltos. Calienta antes.", QuickGear.NONE,
            listOf(x("jump_squat", 3, 10, 12, 20), x("mountain_climber", 3, 20, 30, 20), x("burpee", 3, 6, 10, 30), x("bicycle_crunch", 3, 15, 20, 30))),
        QuickRoutine("q_morning", "🌅", "Good morning", "Buenos días", "Wake up the body slowly.", "Despierta el cuerpo sin prisa.", QuickGear.NONE,
            listOf(s("st_cat_cow", 40), s("st_child_pose"), s("st_down_dog"), s("st_cobra"), s("st_worlds_greatest", 40), s("st_hamstring_fold"), s("st_lat_side_bend"))),
        QuickRoutine("q_desk", "💻", "Desk break", "Pausa de escritorio", "Neck, chest, shoulders and wrists after hours sitting.", "Cuello, pecho, hombros y muñecas después de horas sentado.", QuickGear.NONE,
            listOf(s("st_neck_side"), s("st_chest_doorway"), s("st_cross_body_shoulder"), s("st_triceps_overhead"), s("st_wrist_flexor"), s("st_hip_flexor", 40), s("st_glute_seated"))),
        QuickRoutine("q_hips", "🧘", "Loose hips", "Cadera suelta", "Good after leg day.", "Buena después del día de pierna.", QuickGear.NONE,
            listOf(s("st_hip_flexor", 45), s("st_pigeon", 45), s("st_9090", 45), s("st_butterfly", 45), s("st_figure4", 45), s("st_squat_hold", 45))),
        QuickRoutine("q_db_full", "🏠", "Full body with dumbbells", "Cuerpo completo con mancuernas", "The one to do when you only have one day.", "La que conviene cuando solo tienes un día.", QuickGear.DUMBBELL,
            listOf(x("db_goblet_squat", 3, 10, 12, 60), x("db_floor_press", 3, 10, 12, 60, 1), x("db_row_one_arm", 3, 10, 12, 60, 1), x("db_rdl", 3, 10, 12, 60), x("db_shoulder_press_standing", 2, 10, 12, 60))),
        QuickRoutine("q_db_arms", "💪", "Arms with dumbbells", "Brazos con mancuernas", "Biceps and triceps in pairs.", "Bíceps y tríceps en pares.", QuickGear.DUMBBELL,
            listOf(x("db_curl", 3, 10, 12, 45, 1), x("db_overhead_extension", 3, 10, 12, 45, 1), x("hammer_curl", 3, 10, 12, 45, 2), x("db_skull_crusher", 3, 10, 12, 45, 2), x("zottman_curl", 2, 10, 12), x("db_kickback", 2, 12, 15))),
        QuickRoutine("q_db_shoulders", "🎯", "Shoulders with dumbbells", "Hombro con mancuernas", "Front, side and rear.", "Frente, lado y atrás.", QuickGear.DUMBBELL,
            listOf(x("arnold_press", 3, 8, 12, 75), x("db_lateral_raise", 3, 12, 15, 45, 1), x("db_rear_delt_fly", 3, 12, 15, 45, 1), x("db_shrug", 3, 12, 15), x("db_front_raise", 2, 12, 15))),
        QuickRoutine("q_kb", "🔔", "Kettlebell full body", "Pesa rusa completa", "You should already know the swing.", "Conviene que ya sepas hacer el swing.", QuickGear.KETTLEBELL,
            listOf(x("kb_swing", 4, 12, 15, 45), x("kb_goblet_squat", 3, 10, 12), x("kb_press", 3, 8, 10), x("kb_row", 3, 10, 12))),
        QuickRoutine("q_gym_upper", "🏋️", "Upper body at the gym", "Tren superior en el gimnasio", "Mostly machines, easy to do on a new gym.", "Casi todo en máquinas, fácil en un gimnasio nuevo.", QuickGear.GYM,
            listOf(x("machine_chest_press", 3, 10, 12, 75), x("lat_pulldown_wide", 3, 10, 12, 75), x("machine_shoulder_press", 3, 10, 12, 75), x("cable_row_seated", 3, 10, 12, 75), x("cable_curl", 2, 12, 15, 45, 1), x("pushdown_rope", 2, 12, 15, 45, 1))),
        QuickRoutine("q_gym_legs", "🦵", "Legs at the gym", "Pierna en el gimnasio", "Mostly machines, no barbell.", "Casi todo en máquinas, sin barra.", QuickGear.GYM,
            listOf(x("leg_press", 4, 10, 12, 90), x("machine_hip_thrust", 3, 10, 12, 75), x("leg_curl_seated", 3, 12, 15, 60, 1), x("leg_extension", 3, 12, 15, 60, 1), x("calf_raise_standing", 3, 12, 15, 45))),
        QuickRoutine("q_gym_cardio", "🚣", "Easy cardio + core", "Cardio suave y abdomen", "A light day that still counts.", "Un día ligero que también cuenta.", QuickGear.GYM,
            listOf(c("incline_walk", 12), c("rowing_machine", 8), h("dead_bug", 2, 30), h("side_plank", 2, 25))),
    )
    fun byId(id: String?) = all.firstOrNull { it.id == id }
}
