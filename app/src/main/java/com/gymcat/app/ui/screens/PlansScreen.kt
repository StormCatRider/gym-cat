/*
╔══════════════════════════════════════════════════════════════════╗
║ PLAIN-ENGLISH GUIDE — ui/screens/PlansScreen.kt                    ║
║ The 12-week plans, in three screens:                               ║
║  • PlansScreen       — filters (women/men, goal, equipment, level) ║
║                        and the list. The one that fits your        ║
║                        profile is marked "Suggested".              ║
║  • PlanDetailScreen  — the whole plan before you start: 3 blocks,  ║
║                        12 weeks, every day and exercise. Tap a     ║
║                        week to open it.                            ║
║  • PlanSummaryScreen — days done, time, weight per week and how    ║
║                        your exercises changed.                     ║
║  • QuickScreen       — one-day routines: start now, or copy to     ║
║                        "My routines".                              ║
║ The plans themselves are made in core/programs (Plans12.kt,        ║
║ SpecialPlans.kt, QuickRoutines.kt).                                ║
╚══════════════════════════════════════════════════════════════════╝
*/
package com.gymcat.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.gymcat.app.R
import com.gymcat.app.core.model.EquipmentAccess
import com.gymcat.app.core.model.Goal
import com.gymcat.app.core.model.Level
import com.gymcat.app.core.model.LogMode
import com.gymcat.app.core.model.Sex
import com.gymcat.app.core.programs.PlanSummary
import com.gymcat.app.core.programs.Plans12
import com.gymcat.app.core.programs.Program
import com.gymcat.app.core.programs.ProgramDay
import com.gymcat.app.core.programs.Programs
import com.gymcat.app.core.programs.QuickGear
import com.gymcat.app.core.programs.QuickRoutines
import com.gymcat.app.core.programs.SpecialPlans
import com.gymcat.app.core.programs.TemplateItem
import com.gymcat.app.data.AppSettings
import com.gymcat.app.ui.Fmt
import com.gymcat.app.ui.MainViewModel
import com.gymcat.app.ui.components.Cat
import com.gymcat.app.ui.components.CatArt
import com.gymcat.app.ui.components.ColumnChart
import com.gymcat.app.ui.components.ExerciseArt
import com.gymcat.app.ui.components.GCard
import com.gymcat.app.ui.components.Muted
import com.gymcat.app.ui.components.Pill
import com.gymcat.app.ui.components.SectionTitle
import com.gymcat.app.ui.components.StatBox
import com.gymcat.app.ui.theme.GymColors

/** Reads a saved word ("MUSCLE") as a choice; falls back when it isn't valid. */
private inline fun <reified T : Enum<T>> pick(name: String, fallback: T): T = enumValues<T>().firstOrNull { it.name == name } ?: fallback

/** The plan that fits your profile (Settings / first questions). */
fun recommendedPlan(s: AppSettings): Program = Plans12.recommend(pick(s.sex, Sex.MALE), pick(s.goal, Goal.GENERAL),
    pick(s.equipment, EquipmentAccess.FULL_GYM), pick(s.level, Level.BEGINNER), s.weeklyGoal)

/** "Glute bridge" or, for a ladder, the ladder's name. */
fun itemName(vm: MainViewModel, it: TemplateItem): String =
    if (it.exerciseId.startsWith("ladder:")) Programs.ladder(it.exerciseId.removePrefix("ladder:"))?.let { l -> l.emoji + " " + l.name(vm.es) } ?: it.exerciseId
    else vm.exName(it.exerciseId)

/** "Week 5 of 12 · Block 2: Build" + a progress bar. session = next day to do. */
@Composable
fun PlanProgress(plan: Program, session: Int) {
    val c = GymColors.current
    val week = Plans12.weekOf(session, plan.daysPerWeek)
    val blocks = stringArrayResource(R.array.plan_blocks)
    Text(stringResource(R.string.week_n_of, week, plan.weeks) + " · " + blocks[Plans12.blockOf(week)], color = c.text, fontWeight = FontWeight.Medium)
    LinearProgressIndicator(progress = { session.toFloat() / plan.days.size }, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), color = c.accent)
    Muted(stringResource(R.string.days_of_goal, session, plan.days.size), size = 12)
}

// ───────────────────────── 1. list with filters ─────────────────────────
@Composable
fun PlansScreen(vm: MainViewModel, nav: NavHostController) {
    val c = GymColors.current
    val s by vm.settings.collectAsState()
    val states by vm.programs.collectAsState()
    val es = vm.es
    // Saved as numbers so they survive turning the phone. -1 = no filter.
    var sex by rememberSaveable { mutableStateOf(pick(vm.settings.value.sex, Sex.MALE).ordinal) }
    var goal by rememberSaveable { mutableStateOf(-1) }
    var gear by rememberSaveable { mutableStateOf(pick(vm.settings.value.equipment, EquipmentAccess.FULL_GYM).ordinal) }
    var level by rememberSaveable { mutableStateOf(Plans12.keyOf(recommendedPlan(vm.settings.value).id)?.level?.ordinal ?: 0) }
    val best = recommendedPlan(s)
    val list = Plans12.list(Level.entries[level], Sex.entries.getOrNull(sex), Goal.entries.getOrNull(goal), EquipmentAccess.entries.getOrNull(gear))
        .sortedByDescending { it.id == best.id }                      // suggested first

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            TextButton(onClick = { nav.popBackStack() }) { Text("‹ " + stringResource(R.string.back)) }
            Text(stringResource(R.string.plans12), fontWeight = FontWeight.Bold, fontSize = 24.sp, color = c.text)
            Muted(stringResource(R.string.plans12_intro))
        }
        item {
            FilterRow(listOf(stringResource(R.string.male), stringResource(R.string.female)), sex) { sex = it }
            FilterRow(stringArrayResource(R.array.goals).toList(), goal) { goal = it }
            FilterRow(stringArrayResource(R.array.equipment_access).toList(), gear) { gear = it }
            FilterRow(stringArrayResource(R.array.plan_levels).toList(), level, canClear = false) { level = it }
        }
        items(list, key = { it.id }) { p ->
            val st = states.firstOrNull { it.programId == p.id }
            GCard(onClick = { nav.navigate("plan/${p.id}") }) {
                Text(p.name(es), fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = c.text)
                Row(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (p.id == best.id) Pill(stringResource(R.string.suggested))
                    if (st?.active == true) Pill(stringResource(R.string.active), c.good)
                }
                Muted(p.desc(es))
                Muted(stringResource(R.string.days_per_week_n, p.daysPerWeek) + " · " + stringResource(R.string.minutes_30_45))
            }
        }
        // ── Plans with one aim. The filters above don't change this list.
        item { SectionTitle(stringResource(R.string.special_plans)); Muted(stringResource(R.string.special_plans_intro), Modifier.padding(start = 4.dp)) }
        items(SpecialPlans.all, key = { it.id }) { p ->
            val range = Plans12.minuteRange(p)
            GCard(onClick = { nav.navigate("plan/${p.id}") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(p.name(es), Modifier.weight(1f), fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = c.text)
                    if (states.any { it.programId == p.id && it.active }) Pill(stringResource(R.string.active), c.good)
                }
                Muted(p.desc(es))
                Muted(stringResource(R.string.days_per_week_n, p.daysPerWeek) + " · " + stringResource(R.string.minutes_range, range.first, range.last))
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

/** One row of chips. Tapping the chosen chip again removes the filter (unless canClear = false). */
@Composable
private fun FilterRow(options: List<String>, selected: Int, canClear: Boolean = true, onPick: (Int) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEachIndexed { i, o -> FilterChip(selected == i, { onPick(if (selected == i && canClear) -1 else i) }, { Text(o) }) }
    }
}

// ───────────────────────── 2. the whole plan ─────────────────────────
@Composable
fun PlanDetailScreen(vm: MainViewModel, nav: NavHostController, id: String) {
    val c = GymColors.current
    val states by vm.programs.collectAsState()
    val active by vm.active.collectAsState()
    val plan = Programs.byId(id)?.takeIf { it.weeks > 0 }
    if (plan == null) { Muted("?"); return }
    val es = vm.es
    val range = remember(id) { Plans12.minuteRange(plan) }
    val st = states.firstOrNull { it.programId == id }
    val next = st?.nextDay ?: 0
    val isActive = st?.active == true
    val finished = next >= plan.days.size
    val halfway = next > 0 && !finished
    var openWeek by rememberSaveable { mutableStateOf(-1) }            // -1 = not touched yet: open the current week
    var askRestart by remember { mutableStateOf(false) }
    val nowWeek = Plans12.weekOf(if (finished) 0 else next, plan.daysPerWeek)
    val shown = if (openWeek == -1) nowWeek else openWeek
    val blocks = stringArrayResource(R.array.plan_blocks)
    val blockInfo = stringArrayResource(R.array.plan_block_info)

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            TextButton(onClick = { nav.popBackStack() }) { Text("‹ " + stringResource(R.string.back)) }
            Text(plan.name(es), fontWeight = FontWeight.Bold, fontSize = 22.sp, color = c.text)
            Muted(plan.desc(es))
        }
        item {
            GCard {
                Text(stringResource(R.string.days_per_week_n, plan.daysPerWeek) + " · " + stringResource(R.string.minutes_range, range.first, range.last),
                    fontWeight = FontWeight.SemiBold, color = c.text)
                if (halfway) { Spacer(Modifier.height(6.dp)); PlanProgress(plan, next) }
                Row(Modifier.padding(top = 8.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when {
                        isActive -> {
                            Button(onClick = { vm.startProgramDay { nav.navigate("workout") } }, enabled = active == null) { Text(stringResource(R.string.start_next_day)) }
                            OutlinedButton(onClick = { vm.stopProgram() }) { Text(stringResource(R.string.pause_plan)) }
                        }
                        halfway -> Button(onClick = { vm.activateProgram(id) }) { Text(stringResource(R.string.continue_plan)) }
                        !finished -> Button(onClick = { vm.activateProgram(id) }) { Text(stringResource(R.string.follow_program)) }
                    }
                    if (halfway || finished) {
                        OutlinedButton(onClick = { nav.navigate("planSummary/$id") }) { Text(stringResource(R.string.plan_summary)) }
                        TextButton(onClick = { askRestart = true }) { Text(stringResource(R.string.restart_plan)) }
                    }
                }
            }
        }
        item {
            GCard {
                Text(stringResource(R.string.how_plan_works), fontWeight = FontWeight.SemiBold, color = c.text)
                Muted(stringResource(R.string.plan_rules))
                Spacer(Modifier.height(6.dp))
                Muted("⚠️ " + stringResource(R.string.plan_safety))
            }
        }
        for (b in 0..2) {
            item(key = "block$b") { SectionTitle(blocks[b]); Muted(blockInfo[b], Modifier.padding(start = 4.dp)) }
            items((b * 4 + 1..b * 4 + 4).toList(), key = { "week$it" }) { week ->
                val from = (week - 1) * plan.daysPerWeek
                val days = plan.days.subList(from, from + plan.daysPerWeek)
                val open = shown == week
                GCard(onClick = { openWeek = if (open) 0 else week }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val mark = if (next >= from + plan.daysPerWeek) "✅ " else if (halfway && week == nowWeek) "👉 " else ""
                        Text(mark + stringResource(R.string.week_n, week), Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = c.text)
                        if (Plans12.isLight(week)) Pill(stringResource(R.string.light_week), c.good)
                        Text(if (open) "  ▴" else "  ▾", color = c.text2)
                    }
                    if (open) days.forEachIndexed { i, d ->
                        Spacer(Modifier.height(10.dp))
                        PlanDay(vm, d, done = from + i < next)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
    if (askRestart) AlertDialog(onDismissRequest = { askRestart = false },
        title = { Text(stringResource(R.string.restart_plan)) },
        text = { Text(stringResource(R.string.restart_plan_body)) },
        confirmButton = { TextButton(onClick = { askRestart = false; openWeek = -1; vm.activateProgram(id, restart = true) }) { Text(stringResource(R.string.restart_plan)) } },
        dismissButton = { TextButton(onClick = { askRestart = false }) { Text(stringResource(R.string.cancel)) } })
}

/** One day: name, minutes and "3 × 8–10  Bench press". ⇄ = alternate with the next one. */
@Composable
private fun PlanDay(vm: MainViewModel, d: ProgramDay, done: Boolean) {
    val c = GymColors.current
    // "Week 5 · Day 2 · Legs" → "Day 2 · Legs" (the week is already in the card's title)
    Text((if (done) "✓ " else "") + d.name(vm.es).substringAfter(" · "), color = c.text, fontWeight = FontWeight.Medium)
    val effort = d.items.firstNotNullOfOrNull { it.rpe }
    Muted(stringResource(R.string.about_minutes, Plans12.minutes(d)) + (effort?.let { " · RPE " + Fmt.num(it) } ?: ""), size = 12)
    d.items.forEachIndexed { i, x ->
        val sets = if (d.light && x.minutes == 0) Plans12.lightSets(x.sets) else x.sets
        ItemRow(vm, x, sets, pair = x.superset != 0 && d.items.getOrNull(i + 1)?.superset == x.superset)
    }
}

/** "Bench press ⇄        3 × 8–10" with its little picture. */
@Composable
private fun ItemRow(vm: MainViewModel, x: TemplateItem, sets: Int, pair: Boolean) {
    val c = GymColors.current
    val e = vm.ex(x.exerciseId)
    val dose = when {
        x.minutes > 0 -> "${x.minutes} min"
        x.holdSec > 0 -> "$sets × ${x.holdSec} s"
        x.repMin == x.repMax -> "$sets × ${x.repMax}"
        else -> "$sets × ${x.repMin}–${x.repMax}"
    }
    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (e != null) ExerciseArt(e.id, e.catArt, e.emoji, 34.dp)
        Text(itemName(vm, x) + if (pair) "  ⇄" else "", Modifier.weight(1f).padding(horizontal = 8.dp), color = c.text, fontSize = 14.sp)
        Muted(dose)
    }
}

// ───────────────────────── 3. summary ─────────────────────────
@Composable
fun PlanSummaryScreen(vm: MainViewModel, nav: NavHostController, id: String) {
    val c = GymColors.current
    val s by vm.settings.collectAsState()
    val plan = Programs.byId(id)?.takeIf { it.weeks > 0 }
    if (plan == null) { Muted("?"); return }
    val sum by produceState<PlanSummary?>(null, id) { value = vm.repo.planSummary(id) }
    val states by vm.programs.collectAsState()
    val finished = (states.firstOrNull { it.programId == id }?.nextDay ?: 0) >= plan.days.size

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = { nav.popBackStack() }) { Text("‹ " + stringResource(R.string.back)) }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            CatArt(if (finished) Cat.FINISHED else Cat.THINKING, if (finished) "🏁" else "🤔", 120.dp)
            Text(stringResource(if (finished) R.string.plan_done_title else R.string.plan_so_far), fontWeight = FontWeight.Bold, fontSize = 22.sp, color = c.text)
            Muted(plan.name(vm.es))
        }
        val r = sum
        if (r != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatBox(stringResource(R.string.days_done), "${r.done} / ${r.planned} (${r.percent} %)", Modifier.weight(1f))
                StatBox(stringResource(R.string.duration), Fmt.duration((r.minutes * 60).toLong()), Modifier.weight(1f))
            }
            StatBox(stringResource(R.string.volume), Fmt.weight(r.volumeLb, s.metric), Modifier.fillMaxWidth())
            GCard {
                Text(stringResource(R.string.weight_per_week), fontWeight = FontWeight.SemiBold, color = c.text)
                Muted(stringResource(R.string.weight_per_week_note), size = 12)
                Spacer(Modifier.height(8.dp))
                ColumnChart(r.weeklyVolume, (1..plan.weeks).map { it.toString() })
            }
            GCard {
                Text(stringResource(R.string.before_after), fontWeight = FontWeight.SemiBold, color = c.text)
                if (r.changes.isEmpty()) Muted(stringResource(R.string.before_after_empty))
                else Muted(stringResource(R.string.before_after_note), size = 12)
                r.changes.forEach { ch ->
                    fun show(v: Double) = when (ch.mode) {
                        LogMode.WEIGHT_REPS -> Fmt.weight(v, s.metric)
                        LogMode.HOLD -> Fmt.duration(v.toLong())
                        else -> "${v.toInt()} reps"
                    }
                    val pct = if (ch.before > 0) Math.round((ch.after / ch.before - 1) * 100).toInt() else 0
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(vm.exName(ch.exerciseId), color = c.text)
                            Muted(show(ch.before) + " → " + show(ch.after))
                        }
                        Text((if (pct > 0) "+" else "") + "$pct %", fontWeight = FontWeight.Bold, color = if (pct > 0) c.good else c.text2)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (finished) Button(onClick = { nav.navigate("plans") }) { Text(stringResource(R.string.next_plan)) }
            OutlinedButton(onClick = { nav.navigate("home") { popUpTo("home") { inclusive = true } } }) { Text(stringResource(R.string.tab_home)) }
        }
        Spacer(Modifier.height(24.dp))
    }
}

// ───────────────────────── 4. one-day routines ─────────────────────────
@Composable
fun QuickScreen(vm: MainViewModel, nav: NavHostController) {
    val c = GymColors.current
    val es = vm.es
    val active by vm.active.collectAsState()
    var gear by rememberSaveable { mutableStateOf(-1) }               // -1 = all
    var open by rememberSaveable { mutableStateOf("") }               // id of the card that shows its exercises
    val copied = stringResource(R.string.quick_copied)

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            TextButton(onClick = { nav.popBackStack() }) { Text("‹ " + stringResource(R.string.back)) }
            Text(stringResource(R.string.quick_routines), fontWeight = FontWeight.Bold, fontSize = 24.sp, color = c.text)
            Muted(stringResource(R.string.quick_intro))
            FilterRow(stringArrayResource(R.array.quick_gear).toList(), gear) { gear = it }
        }
        items(QuickRoutines.all.filter { gear == -1 || it.gear == QuickGear.entries[gear] }, key = { it.id }) { q ->
            GCard(onClick = { open = if (open == q.id) "" else q.id }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(q.emoji + " " + q.name(es), Modifier.weight(1f), fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = c.text)
                    Muted(stringResource(R.string.about_minutes, q.minutes))
                }
                Muted(q.note(es))
                if (open == q.id) {
                    q.items.forEachIndexed { i, x -> ItemRow(vm, x, x.sets, pair = x.superset != 0 && q.items.getOrNull(i + 1)?.superset == x.superset) }
                    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { vm.startQuick(q) { nav.navigate("workout") } }, enabled = active == null) { Text(stringResource(R.string.start)) }
                        OutlinedButton(onClick = { vm.copyQuick(q) { vm.toast.value = copied } }) { Text(stringResource(R.string.quick_copy)) }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
