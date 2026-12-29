/*
╔══════════════════════════════════════════════════════════════════╗
║ PLAIN-ENGLISH GUIDE — ui/screens/WorkoutScreen.kt                  ║
║ The live workout. For each exercise:                               ║
║  • only ONE exercise is open; the rest are one row each, with      ║
║    their drawings. Tap a row to open it;                           ║
║  • weight and reps are typed ONCE for the whole exercise. Changing ║
║    them applies to the current set and the ones still to do;       ║
║  • one cat face = one set. Tap = done → rest timer starts by       ║
║    itself. Hold = change only that set (type, RPE, note, delete);  ║
║  • last set done → "How heavy did it feel?" once, then the next    ║
║    exercise opens (in a superset it goes to the partner);          ║
║  • tap a drawing = how to do it;                                   ║
║  • menu ⋮: swap (machine busy), skip, move up/down, superset with  ║
║    next, plate calculator.                                         ║
║ The rules (which sets change, what opens next) live in             ║
║ core/calc/SetFlow.kt. The cat button and pictures: WorkoutParts.kt.║
║ Estimated 1RM (Epley and Brzycki) shows when you hold a done set.  ║
║ The screen stays awake (Settings) and a notification shows time.  ║
╚══════════════════════════════════════════════════════════════════╝
*/
package com.gymcat.app.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import com.gymcat.app.R
import com.gymcat.app.core.calc.BodyMath
import com.gymcat.app.core.calc.PlateMath
import com.gymcat.app.core.calc.SetFlow
import com.gymcat.app.core.calc.StrengthMath
import com.gymcat.app.core.model.Drawings
import com.gymcat.app.core.model.Equipment
import com.gymcat.app.core.model.LogMode
import com.gymcat.app.core.model.SetType
import com.gymcat.app.data.db.SetEntity
import com.gymcat.app.service.WorkoutClock
import com.gymcat.app.ui.Fmt
import com.gymcat.app.ui.MainViewModel
import com.gymcat.app.ui.components.BigStepper
import com.gymcat.app.ui.components.Cat
import com.gymcat.app.ui.components.CatArt
import com.gymcat.app.ui.components.CatSetButton
import com.gymcat.app.ui.components.DrawingLoop
import com.gymcat.app.ui.components.Muted
import com.gymcat.app.ui.components.NumberDialog
import com.gymcat.app.ui.components.Pill
import com.gymcat.app.ui.components.RowPicture
import com.gymcat.app.ui.components.StepPictures
import com.gymcat.app.ui.components.Stepper
import com.gymcat.app.ui.theme.GymColors
import kotlinx.coroutines.delay

@Composable
fun WorkoutScreen(vm: MainViewModel, nav: NavHostController) {
    val c = GymColors.current
    val ctx = LocalContext.current
    val active by vm.active.collectAsState()
    val sets by vm.activeSets.collectAsState()
    val s by vm.settings.collectAsState()
    val restEnd by WorkoutClock.restEndMs.collectAsState()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    // Which exercise is open. null = the first one with sets to do.
    var openPick by rememberSaveable { mutableStateOf<Int?>(null) }
    var topMenu by remember { mutableStateOf(false) }
    var showFinish by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(500) } }

    // Keep the screen awake during the workout (Settings → Keep screen on).
    DisposableEffect(s.keepScreenOn) {
        val w = (ctx as? Activity)?.window
        if (s.keepScreenOn) w?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { w?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
    // Ask for notification permission the first time (for the timer notification).
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (s.workoutNotification && android.os.Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    val w = active
    if (w == null) {
        Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            CatArt(Cat.EMPTY, "🎒", 120.dp)
            Muted(stringResource(R.string.no_active_workout))
            TextButton(onClick = { nav.popBackStack() }) { Text(stringResource(R.string.back)) }
        }
        return
    }

    // Restart the timer notification if the app was closed mid-workout (safe to call twice).
    LaunchedEffect(w.id) { com.gymcat.app.service.WorkoutService.start(ctx, w.title, w.startMs) }
    val groups = sets.groupBy { it.exerciseOrder }.toSortedMap()
    val orders = groups.keys.toList()
    val flow = groups.map { (o, l) -> SetFlow.Ex(o, l.first().superset, l.count { !it.done }) }
    val open = openPick?.takeIf { it in groups } ?: flow.firstOrNull { it.pending > 0 }?.order
    val allDone = stringResource(R.string.all_sets_done)
    fun goNext(from: Int) { openPick = SetFlow.afterExercise(flow, from); if (openPick == null) vm.toast.value = allDone }

    // Bring the open exercise to the top of the list.
    val listState = rememberLazyListState()
    LaunchedEffect(open) { val i = orders.indexOf(open); if (i >= 0) listState.animateScrollToItem(i) }

    Column(Modifier.fillMaxSize()) {
        // ── Top bar: day, plan, running time, finish. "Discard" is inside ⋮ so it isn't tapped by mistake.
        Row(Modifier.fillMaxWidth().padding(start = 18.dp, top = 10.dp, bottom = 10.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            val parts = w.title.split(" · ")           // "Plan name · Day name" → the day is the big one
            Column(Modifier.weight(1f)) {
                Text(parts.last(), fontWeight = FontWeight.Bold, fontSize = 21.sp, color = c.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text((listOf(Fmt.duration((now - w.startMs) / 1000)) + parts.dropLast(1)).joinToString(" · "),
                    fontSize = 13.sp, color = c.text2, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Button(onClick = { showFinish = true }) { Text(stringResource(R.string.finish)) }
            Box {
                IconButton(onClick = { topMenu = true }) { Icon(Icons.Filled.MoreVert, stringResource(R.string.more_options), tint = c.text) }
                DropdownMenu(expanded = topMenu, onDismissRequest = { topMenu = false }) {
                    // Manual rest timer (you chose auto + manual)
                    listOf(60, 90, 120, 180).forEach { sec ->
                        DropdownMenuItem(text = { Text(stringResource(R.string.rest_n, Fmt.duration(sec.toLong()))) },
                            onClick = { topMenu = false; WorkoutClock.startRest(sec) })
                    }
                    DropdownMenuItem(text = { Text(stringResource(R.string.discard), color = c.bad) }, onClick = { topMenu = false; showDiscard = true })
                }
            }
        }

        LazyColumn(Modifier.weight(1f).padding(horizontal = 12.dp), state = listState, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(orders, key = { it }) { order ->
                val list = groups[order] ?: emptyList()
                // In a superset, the rest timer waits until you finish the partner exercise's set.
                val group = list.firstOrNull()?.superset ?: 0
                val partnerWaits = group != 0 && groups[order + 1]?.any { it.superset == group && !it.done } == true
                if (order != open) ClosedExercise(vm, list) { openPick = order }
                else ExerciseBlock(vm, nav, order, list, isLast = order == orders.last(), nextSameSuperset = partnerWaits,
                    onSetDone = { finished, asks ->
                        if (!finished) openPick = SetFlow.afterSet(flow, order)
                        else if (asks) openPick = order              // stay: "how heavy did it feel?"
                        else goNext(order)
                    },
                    onRated = { goNext(order) },
                    onMoved = { delta -> openPick = (order + delta).takeIf { it in groups } ?: order },
                    onRemoved = { openPick = null })
            }
            item {
                OutlinedButton(onClick = { vm.pickMode.value = "workout"; nav.navigate("library") }, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text("＋ " + stringResource(R.string.add_exercise))
                }
            }
        }

        // ── Rest timer: a low bar under the list, so it never covers an exercise
        if (restEnd > now) Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 10.dp).clip(RoundedCornerShape(22.dp))
            .background(RestBar).padding(start = 18.dp, end = 6.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.rest), fontSize = 14.sp, color = Color(0xFFC5D8EC))
            Text(Fmt.duration((restEnd - now) / 1000), Modifier.weight(1f).padding(start = 10.dp), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
            TextButton(onClick = { WorkoutClock.addRest(30) }) { Text("+30 s", color = Color.White) }
            TextButton(onClick = { WorkoutClock.skipRest() }) { Text(stringResource(R.string.skip), color = Color.White, fontWeight = FontWeight.Bold) }
        }
    }

    if (showDiscard) AlertDialog(
        onDismissRequest = { showDiscard = false },
        title = { Text(stringResource(R.string.discard_title)) },
        text = { Text(stringResource(R.string.discard_body)) },
        confirmButton = { TextButton(onClick = { showDiscard = false; vm.discardWorkout(); nav.popBackStack() }) { Text(stringResource(R.string.discard), color = c.bad) } },
        dismissButton = { TextButton(onClick = { showDiscard = false }) { Text(stringResource(R.string.cancel)) } },
    )
    val emptyMsg = stringResource(R.string.nothing_logged)
    if (showFinish) FinishDialog(hasRoutine = w.routineId != null, onDismiss = { showFinish = false }) { rating, notes, saveBack ->
        showFinish = false
        vm.finishWorkout(rating, notes, saveBack, emptyMsg) { saved ->
            if (saved) nav.navigate("finish") { popUpTo("home") } else nav.popBackStack("home", inclusive = false)
        }
    }
}

/** Navy of the rest bar (same in light and dark mode). */
private val RestBar = Color(0xFF1F3A5A)

private fun SetEntity.isWarmup() = type == SetType.WARMUP.name

/** "3 × 8–12", "3 × 0:30" or "20 min". */
private fun goalText(sets: List<SetEntity>, mode: LogMode): String {
    val f = sets.firstOrNull { !it.isWarmup() } ?: sets.first()
    val n = sets.count { !it.isWarmup() }
    return when {
        mode == LogMode.CARDIO -> "${f.seconds / 60} min"
        mode == LogMode.HOLD || mode == LogMode.STRETCH -> "$n × ${Fmt.duration(f.seconds.toLong())}"
        f.targetMax > 0 -> "$n × " + (if (f.targetMin in 1 until f.targetMax) "${f.targetMin}–" else "") + f.targetMax
        else -> "$n × ${f.reps}"
    }
}

/** What goes under each cat: "60 × 5", "+10 × 8", "12", "0:30" or "20 min". */
private fun setText(s: SetEntity, mode: LogMode, metric: Boolean): String {
    val lb = Fmt.weightNum(s.lb, metric)
    return when (mode) {
        LogMode.WEIGHT_REPS -> if (s.lb == 0.0 && !s.done) "" else "$lb × ${s.reps}"
        LogMode.BODYWEIGHT_REPS -> if (s.lb == 0.0) "× ${s.reps}" else (if (s.lb > 0) "+" else "") + "$lb × ${s.reps}"
        LogMode.HOLD, LogMode.STRETCH -> Fmt.duration(s.seconds.toLong())
        LogMode.CARDIO -> "${s.seconds / 60} min"
    }
}

/** An exercise that isn't open: drawings, name and how it's going. */
@Composable
private fun ClosedExercise(vm: MainViewModel, sets: List<SetEntity>, onOpen: () -> Unit) {
    val c = GymColors.current
    val first = sets.firstOrNull() ?: return
    val e = vm.ex(first.exerciseId)
    val work = sets.filter { !it.isWarmup() }.ifEmpty { sets }
    val doneN = work.count { it.done }
    val complete = sets.all { it.done }
    var howTo by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(c.card).clickable { onOpen() }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
        RowPicture(first.exerciseId, e?.catArt, e?.emoji ?: "🏋️", small = complete) { howTo = true }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(e?.name(vm.es) ?: first.exerciseId, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = c.text)
            Muted(when {
                complete -> stringResource(R.string.n_sets, work.size)
                doneN > 0 -> stringResource(R.string.sets_done_of, doneN, work.size)
                else -> goalText(sets, e?.mode ?: LogMode.WEIGHT_REPS)
            } + if (first.superset != 0) " · " + stringResource(R.string.superset) else "")
        }
        if (complete) Icon(Icons.Filled.Check, stringResource(R.string.done), tint = c.good, modifier = Modifier.padding(end = 8.dp))
    }
    if (howTo) HowToSheet(vm, first.exerciseId) { howTo = false }
}

/**
 * One thing you can type about a set (weight, reps, seconds…).
 *  show = the number on screen · step = one tap of − or + · typed = a number from the keyboard
 *  copy = takes ONLY this value from the first set to the second (so weight doesn't drag reps along)
 */
private class SetField(
    val label: String,
    val show: (SetEntity) -> String,
    val step: (SetEntity, Int) -> SetEntity,
    val typed: (SetEntity, Double) -> SetEntity,
    val copy: (SetEntity, SetEntity) -> SetEntity,
)

/** Which numbers each kind of exercise needs. */
@Composable
private fun fieldsFor(mode: LogMode, dumbbell: Boolean, metric: Boolean): List<SetField> {
    val unit = Fmt.weightUnit(metric)
    val signed = mode != LogMode.WEIGHT_REPS                 // body weight: − means help from a band or machine
    val unknown = stringResource(R.string.weight_unknown)
    val weight = SetField(
        stringResource(if (signed) R.string.weight_extra else if (dumbbell) R.string.weight_per_db else R.string.weight_in, unit),
        { if (!signed && it.lb == 0.0 && !it.done) unknown else (if (signed && it.lb > 0) "+" else "") + Fmt.weightNum(it.lb, metric) },
        { s, dir -> s.copy(lb = stepWeight(s.lb, dir, metric, signed)) },
        { s, v -> s.copy(lb = Fmt.toLb(v, metric).let { lb -> if (signed) lb else lb.coerceAtLeast(0.0) }) },
        { from, to -> to.copy(lb = from.lb) })
    val reps = SetField(stringResource(R.string.reps), { it.reps.toString() },
        { s, dir -> s.copy(reps = (s.reps + dir).coerceAtLeast(0)) }, { s, v -> s.copy(reps = v.toInt().coerceAtLeast(0)) },
        { from, to -> to.copy(reps = from.reps) })
    val seconds = SetField(stringResource(R.string.seconds), { it.seconds.toString() },
        { s, dir -> s.copy(seconds = (s.seconds + 5 * dir).coerceAtLeast(0)) }, { s, v -> s.copy(seconds = v.toInt().coerceAtLeast(0)) },
        { from, to -> to.copy(seconds = from.seconds) })
    val minutes = SetField(stringResource(R.string.minutes), { (it.seconds / 60).toString() },
        { s, dir -> s.copy(seconds = (s.seconds + 60 * dir).coerceAtLeast(0)) }, { s, v -> s.copy(seconds = (v * 60).toInt().coerceAtLeast(0)) },
        { from, to -> to.copy(seconds = from.seconds) })
    val distance = SetField(Fmt.distUnit(metric), { Fmt.distNum(it.miles, metric) },
        { s, dir -> s.copy(miles = (s.miles + 0.1 * dir).coerceAtLeast(0.0)) }, { s, v -> s.copy(miles = Fmt.toMi(v, metric).coerceAtLeast(0.0)) },
        { from, to -> to.copy(miles = from.miles) })
    return when (mode) {
        LogMode.WEIGHT_REPS, LogMode.BODYWEIGHT_REPS -> listOf(weight, reps)
        LogMode.HOLD -> listOf(weight, seconds)
        LogMode.STRETCH -> listOf(seconds)
        LogMode.CARDIO -> listOf(minutes, distance)
    }
}

/** The − value + controls of a set. onChange gets the changed set and the field that changed. */
@Composable
private fun SetFields(set: SetEntity, fields: List<SetField>, onChange: (SetEntity, SetField) -> Unit) {
    var typing by remember(set.id) { mutableStateOf<Int?>(null) }       // which number is being typed
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        fields.forEachIndexed { i, f ->
            BigStepper(f.label, f.show(set), Modifier.weight(1f), onStep = { dir -> onChange(f.step(set, dir), f) }, onType = { typing = i })
        }
    }
    typing?.let { i ->
        val f = fields[i]
        // "?" (weight not known yet) starts as an empty box.
        NumberDialog(f.show(set).takeIf { it.any(Char::isDigit) }?.removePrefix("+") ?: "", onDismiss = { typing = null }, title = f.label) { v ->
            typing = null; onChange(f.typed(set, v), f)
        }
    }
}

/**
 * The open exercise.
 * onSetDone(finished, asks): you ticked a set. finished = it was the last one; asks = the RPE question comes now.
 */
@Composable
private fun ExerciseBlock(vm: MainViewModel, nav: NavHostController, order: Int, sets: List<SetEntity>, isLast: Boolean, nextSameSuperset: Boolean,
                          onSetDone: (Boolean, Boolean) -> Unit, onRated: () -> Unit, onMoved: (Int) -> Unit, onRemoved: () -> Unit) {
    val c = GymColors.current
    val s by vm.settings.collectAsState()
    val first = sets.firstOrNull() ?: return
    val e = vm.ex(first.exerciseId)
    val mode = e?.mode ?: LogMode.WEIGHT_REPS
    var menu by remember { mutableStateOf(false) }
    var howTo by remember { mutableStateOf(false) }
    var plates by remember { mutableStateOf<Double?>(null) }
    var askWeight by remember { mutableStateOf<SetEntity?>(null) }      // first time: no weight yet
    var detail by remember { mutableStateOf<Long?>(null) }              // set opened by holding its cat
    val inc = if (s.metric) BodyMath.kgToLb(2.5) else 5.0
    val fields = fieldsFor(mode, e?.equipment == Equipment.DUMBBELL, s.metric)
    val current = sets.firstOrNull { !it.done } ?: sets.last()
    val complete = sets.all { it.done }
    val asksRpe = mode == LogMode.WEIGHT_REPS || mode == LogMode.BODYWEIGHT_REPS

    // Last session + RPE suggestion
    val last by produceState(emptyList<SetEntity>(), first.exerciseId) { value = vm.repo.lastSets(first.exerciseId) }
    val lastTop = last.filter { !it.isWarmup() }.maxByOrNull { StrengthMath.epley(it.lb, it.reps) }
    val suggestion = if (mode == LogMode.WEIGHT_REPS && lastTop != null)
        StrengthMath.suggestNext(lastTop.lb, lastTop.reps, lastTop.rpe, first.targetMax.takeIf { it > 0 } ?: lastTop.reps, first.targetRpe, inc)
    else null

    fun ticked() = onSetDone(sets.count { !it.done } == 1, asksRpe)
    fun tap(set: SetEntity) {
        if (!set.done && mode == LogMode.WEIGHT_REPS && set.lb == 0.0) { askWeight = set; return }
        vm.completeSet(set, nextSameSuperset)
        if (!set.done) ticked()
    }

    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(c.card).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(e?.name(vm.es) ?: first.exerciseId, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = c.text)
                Muted(listOfNotNull(goalText(sets, mode), first.targetRpe?.let { "RPE ${Fmt.num(it)}" },
                    if (first.superset != 0) stringResource(R.string.superset) else null).joinToString(" · "))
            }
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Filled.MoreVert, stringResource(R.string.more_options), tint = c.text) }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text(stringResource(R.string.how_to)) }, onClick = { menu = false; nav.navigate("exercise/${first.exerciseId}") })
                    DropdownMenuItem(text = { Text(stringResource(R.string.edit_one_set)) }, onClick = { menu = false; detail = current.id })
                    DropdownMenuItem(text = { Text(stringResource(R.string.swap_exercise)) }, onClick = { menu = false; vm.pickMode.value = "swap:$order"; nav.navigate("library") })
                    DropdownMenuItem(text = { Text(stringResource(R.string.skip_exercise)) }, onClick = { menu = false; vm.skipExercise(order); onRemoved() })
                    DropdownMenuItem(text = { Text(stringResource(R.string.move_up)) }, onClick = { menu = false; vm.moveExercise(order, -1); onMoved(-1) })
                    DropdownMenuItem(text = { Text(stringResource(R.string.move_down)) }, onClick = { menu = false; vm.moveExercise(order, +1); onMoved(+1) })
                    if (!isLast) DropdownMenuItem(text = { Text(stringResource(R.string.superset_with_next)) }, onClick = { menu = false; vm.toggleSuperset(order) })
                    if (mode == LogMode.WEIGHT_REPS && (e?.equipment == Equipment.BARBELL || e?.equipment == Equipment.SMITH))
                        DropdownMenuItem(text = { Text(stringResource(R.string.plate_calculator)) }, onClick = { menu = false; plates = current.lb })
                }
            }
        }

        StepPictures(first.exerciseId, e?.catArt) { howTo = true }
        val drawing = Drawings.of(first.exerciseId)
        if (drawing?.similar == true) Muted("≈ " + stringResource(R.string.similar_short), size = 12)
        if (drawing == null && e?.catArt == null) TextButton(onClick = { howTo = true }) { Text(stringResource(R.string.how_to)) }

        if (!complete) {
            // Last time + suggestion chip
            if (lastTop != null) {
                val lastTxt = when (mode) {
                    LogMode.WEIGHT_REPS -> "${Fmt.weight(lastTop.lb, s.metric)} × ${lastTop.reps}" + (lastTop.rpe?.let { " @${Fmt.num(it)}" } ?: "")
                    LogMode.BODYWEIGHT_REPS -> "${lastTop.reps} reps"
                    LogMode.HOLD, LogMode.STRETCH -> Fmt.duration(lastTop.seconds.toLong())
                    LogMode.CARDIO -> Fmt.dist(lastTop.miles, s.metric)
                }
                Muted(stringResource(R.string.last_time, lastTxt))
                if (suggestion != null && !current.isWarmup() && suggestion != current.lb && suggestion != lastTop.lb)
                    Pill(stringResource(R.string.suggested_weight, Fmt.weight(suggestion, s.metric))) { vm.spreadChange(current) { it.copy(lb = suggestion) } }
            }
            // One weight and one number of reps for the whole exercise.
            SetFields(current, fields) { changed, f -> vm.spreadChange(current) { f.copy(changed, it) } }
        }

        // ── One cat per set, 5 per line, and "+" at the end (null = the + button)
        var number = 0
        val cells: List<Pair<SetEntity, Int>?> = sets.map { it to (if (it.isWarmup()) 0 else ++number) } + null
        cells.chunked(5).forEach { line ->
            Row(Modifier.fillMaxWidth()) {
                line.forEach { cell ->
                    if (cell == null) Box(Modifier.weight(1f).height(58.dp), contentAlignment = Alignment.Center) {
                        IconButton(onClick = { vm.addSet(order) }) { Icon(Icons.Filled.Add, stringResource(R.string.add_set), tint = c.text2) }
                    } else {
                        val (set, n) = cell
                        val name = if (n == 0) stringResource(R.string.set_warmup) else stringResource(R.string.set_n, n)
                        CatSetButton(if (n == 0) stringResource(R.string.set_warmup_letter) else "$n", setText(set, mode, s.metric), set.done, warmup = n == 0,
                            spoken = stringResource(if (set.done) R.string.spoken_done else R.string.spoken_todo, name) + ", " + setText(set, mode, s.metric),
                            modifier = Modifier.weight(1f), onHold = { detail = set.id }) { tap(set) }
                    }
                }
                repeat(5 - line.size) { Spacer(Modifier.weight(1f)) }
            }
        }

        // ── Everything done: one question for the whole exercise (RPE = 10 − reps you had left)
        if (complete && asksRpe) {
            val work = sets.filter { !it.isWarmup() }.ifEmpty { sets }
            val rating = work.last().rpe
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.how_heavy), Modifier.weight(1f), fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = c.text)
                TextButton(onClick = onRated) { Text(stringResource(R.string.skip)) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(6, 7, 8, 9, 10).forEach { r ->
                    val on = rating == r.toDouble()
                    Box(Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(14.dp)).background(if (on) c.accent else c.accent.copy(alpha = 0.14f)).clickable {
                        // Sets with their own RPE (set by hand) keep it.
                        vm.rateSets(work.filter { it.rpe == null || it.rpe == rating }.map { it.id }, r.toDouble()); onRated()
                    }, contentAlignment = Alignment.Center) { Text("$r", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (on) Color.White else c.text) }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Muted(stringResource(R.string.heavy_low), size = 12); Muted(stringResource(R.string.heavy_high), size = 12)
            }
        }
    }

    if (howTo) HowToSheet(vm, first.exerciseId) { howTo = false }
    askWeight?.let { set ->
        NumberDialog("", onDismiss = { askWeight = null }, title = stringResource(R.string.weight_first) + " (" + Fmt.weightUnit(s.metric) + ")") { v ->
            askWeight = null
            vm.completeWithWeight(set, Fmt.toLb(v, s.metric).coerceAtLeast(0.0), nextSameSuperset)
            ticked()
        }
    }
    sets.firstOrNull { it.id == detail }?.let { set -> SetSheet(vm, set, mode, fields, s.metric) { detail = null } }
    plates?.let { PlateDialog(it, s.plateKg, s.metric) { plates = null } }
}

/**
 * One tap of − or + on a weight. In lb: ±5 lb. In kg: ±2.5 kg and SNAP to the 2.5 kg grid,
 * so 135 lb (61.2 kg) + tap → 62.5 kg (137.8 lb), not 63.7 kg.
 * allowNegative = bodyweight sets (negative = band/machine assistance).
 */
private fun stepWeight(lb: Double, dir: Int, metric: Boolean, allowNegative: Boolean): Double {
    val next = if (metric) {
        val kg = BodyMath.lbToKg(lb)
        val snapped = if (dir > 0) kotlin.math.floor(kg / 2.5 + 1e-6) * 2.5 + 2.5 else kotlin.math.ceil(kg / 2.5 - 1e-6) * 2.5 - 2.5
        BodyMath.kgToLb(snapped)
    } else {
        if (dir > 0) kotlin.math.floor(lb / 5 + 1e-6) * 5 + 5 else kotlin.math.ceil(lb / 5 - 1e-6) * 5 - 5
    }
    return if (allowNegative) next else next.coerceAtLeast(0.0)
}

/** Panel from the bottom: the drawing moving, how to do it, mistakes and credit. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HowToSheet(vm: MainViewModel, exerciseId: String, onClose: () -> Unit) {
    val c = GymColors.current
    val e = vm.ex(exerciseId)
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = c.card) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(e?.name(vm.es) ?: exerciseId, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = c.text)
            DrawingLoop(exerciseId)
            if (e != null) {
                if (e.howTo(vm.es).isNotBlank()) Text(e.howTo(vm.es), fontSize = 16.sp, lineHeight = 23.sp, color = c.text)
                if (e.mistakes(vm.es).isNotBlank()) Muted(stringResource(R.string.common_mistakes_are, e.mistakes(vm.es)), size = 14)
            }
            Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.ok)) }
        }
    }
}

/** Panel for ONE set (hold its cat): numbers, type, RPE, note and delete. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SetSheet(vm: MainViewModel, set: SetEntity, mode: LogMode, fields: List<SetField>, metric: Boolean, onClose: () -> Unit) {
    val c = GymColors.current
    var note by remember(set.id) { mutableStateOf(set.note) }
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = c.card) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.edit_this_set), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = c.text)
            Muted(stringResource(R.string.only_this_set))
            SetFields(set, fields) { changed, _ -> vm.updateOneSet(changed) }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(SetType.WARMUP to R.string.set_warmup, SetType.WORKING to R.string.set_working, SetType.DROP to R.string.set_drop,
                    SetType.FAILURE to R.string.set_failure).forEach { (type, label) ->
                    FilterChip(selected = set.type == type.name, onClick = { vm.updateSet(set.copy(type = type.name)) }, label = { Text(stringResource(label)) })
                }
            }
            if (mode == LogMode.WEIGHT_REPS || mode == LogMode.BODYWEIGHT_REPS) {
                // RPE chips (how hard it felt). Reps left = 10 − RPE.
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(6.0, 7.0, 7.5, 8.0, 8.5, 9.0, 9.5, 10.0).forEach { r ->
                        FilterChip(selected = set.rpe == r, onClick = { vm.updateSet(set.copy(rpe = if (set.rpe == r) null else r)) }, label = { Text("RPE ${Fmt.num(r)}") })
                    }
                }
            }
            if (set.done && mode == LogMode.WEIGHT_REPS && set.reps > 0)
                Muted(stringResource(R.string.e1rm_both, Fmt.weight(StrengthMath.epley(set.lb, set.reps), metric), Fmt.weight(StrengthMath.brzycki(set.lb, set.reps), metric)), size = 12)
            OutlinedTextField(note, { note = it.take(200); vm.updateSet(set.copy(note = note)) }, Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.note)) }, singleLine = true)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { onClose(); vm.deleteSet(set) }) { Text(stringResource(R.string.delete_set), color = c.bad) }
                Button(onClick = onClose) { Text(stringResource(R.string.done)) }
            }
        }
    }
}

/**
 * Plate calculator: per side = (target − bar) ÷ 2, filled heaviest-first.
 * lb set: 45 bar, 45/35/25/10/5/2.5 plates. kg set (Settings): 20 bar, 25/20/15/10/5/2.5/1.25.
 */
@Composable
fun PlateDialog(targetLb: Double, kgPlates: Boolean, metric: Boolean, onDismiss: () -> Unit) {
    var target by remember { mutableStateOf(targetLb) }
    val res = if (kgPlates) PlateMath.perSide(BodyMath.lbToKg(target), PlateMath.KG_BAR, PlateMath.KG_PLATES)
    else PlateMath.perSide(target, PlateMath.LB_BAR, PlateMath.LB_PLATES)
    val unit = if (kgPlates) "kg" else "lb"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.plate_calculator)) },
        text = {
            Column {
                Stepper(stringResource(R.string.target), Fmt.weight(target, metric),
                    { target = (target - 5).coerceAtLeast(0.0) }, { target += 5 },
                    editValue = Fmt.weightNum(target, metric), onSet = { v -> target = Fmt.toLb(v, metric).coerceIn(0.0, 2000.0) })
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.bar_is, "${Fmt.num(if (kgPlates) PlateMath.KG_BAR else PlateMath.LB_BAR)} $unit"))
                Text(stringResource(R.string.per_side) + ": " + if (res.perSide.isEmpty()) "—" else res.perSide.joinToString(" + ") { Fmt.num(it) } + " $unit",
                    fontWeight = FontWeight.Bold, fontSize = 18.sp)
                if (res.leftover > 0.01) Muted(stringResource(R.string.plates_leftover, Fmt.num(res.leftover) + " $unit"))
                Muted(stringResource(R.string.plates_total, Fmt.num(res.achieved) + " $unit"))
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.ok)) } },
    )
}

/** End-of-workout: rating (1–5), notes, and "save changes back to the routine". */
@Composable
private fun FinishDialog(hasRoutine: Boolean, onDismiss: () -> Unit, onFinish: (Int, String, Boolean) -> Unit) {
    var rating by remember { mutableStateOf(4) }
    var notes by remember { mutableStateOf("") }
    var saveBack by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.finish_title)) },
        text = {
            Column {
                Muted(stringResource(R.string.how_did_it_feel))
                Row { listOf("😫", "😕", "🙂", "😀", "🤩").forEachIndexed { i, emo ->
                    TextButton(onClick = { rating = i + 1 }) { Text(emo, fontSize = if (rating == i + 1) 30.sp else 22.sp) }
                } }
                OutlinedTextField(notes, { notes = it.take(500) }, label = { Text(stringResource(R.string.notes)) }, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(saveBack, { saveBack = it })
                    Text(if (hasRoutine) stringResource(R.string.save_changes_routine) else stringResource(R.string.save_as_routine))
                }
            }
        },
        confirmButton = { Button(onClick = { onFinish(rating, notes, saveBack) }) { Text(stringResource(R.string.finish)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
