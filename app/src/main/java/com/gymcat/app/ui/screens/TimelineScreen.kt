/*
╔══════════════════════════════════════════════════════════════════╗
║ PLAIN-ENGLISH GUIDE — ui/screens/TimelineScreen.kt                 ║
║ Your timeline: like a social feed, but only for you. It never      ║
║ leaves the phone (Gym Cat has no internet).                        ║
║  • PostScreen     — write a phrase and/or add a photo about a      ║
║                     workout you finished, then publish it. Also    ║
║                     used to edit a post. One post per workout.     ║
║  • TimelineScreen — all your posts, newest first, joined by a line.║
║  • MotivationCard — on Home: one of your own posts, a different    ║
║                     one each day, to keep you going.               ║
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.gymcat.app.R
import com.gymcat.app.data.db.PostEntity
import com.gymcat.app.data.db.WorkoutEntity
import com.gymcat.app.data.today
import com.gymcat.app.ui.Fmt
import com.gymcat.app.ui.MainViewModel
import com.gymcat.app.ui.components.Cat
import com.gymcat.app.ui.components.EmptyState
import com.gymcat.app.ui.components.FilePhoto
import com.gymcat.app.ui.components.GCard
import com.gymcat.app.ui.components.Muted
import com.gymcat.app.ui.components.Pill
import com.gymcat.app.ui.components.rememberPhotoPicker
import com.gymcat.app.ui.theme.GymColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** Longest phrase you can write. */
private const val MAX_PHRASE = 280

/** "December 28, 2026" / "28 de diciembre de 2026", in the app's language. */
private fun longDate(day: Long): String =
    LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(Locale.getDefault()))

/** Write (or edit) the post of one workout. */
@Composable
fun PostScreen(vm: MainViewModel, nav: NavHostController, workoutId: Long) {
    val c = GymColors.current
    val posts by vm.posts.collectAsState()
    val workouts by vm.workouts.collectAsState()
    val old = posts.firstOrNull { it.workoutId == workoutId }
    // rememberSaveable = what you typed survives turning the phone or a visit to the camera.
    var text by rememberSaveable { mutableStateOf("") }
    var photo by rememberSaveable { mutableStateOf("") }          // full path, "" = no photo
    var loaded by rememberSaveable { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    val picker = rememberPhotoPicker { photo = it }
    // Editing: start with what the post already says (once, so it doesn't erase your changes).
    LaunchedEffect(old?.id) {
        if (old != null && !loaded) {
            text = old.text
            photo = if (old.photo.isBlank()) "" else vm.postPhotoPath(old)
            loaded = true
        }
    }

    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { nav.popBackStack() }) { Text("‹ " + stringResource(R.string.back)) }
            Text(stringResource(if (old == null) R.string.post_new else R.string.post_edit), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = c.text)
        }
        workouts.firstOrNull { it.id == workoutId }?.let { w ->
            GCard {
                Text(w.title, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = c.text)
                Muted(longDate(w.date))
            }
        }
        OutlinedTextField(text, { text = it.take(MAX_PHRASE) }, Modifier.fillMaxWidth(), minLines = 3,
            label = { Text(stringResource(R.string.post_phrase)) },
            placeholder = { Text(stringResource(R.string.post_phrase_hint)) },
            supportingText = { Text("${text.length} / $MAX_PHRASE") })
        // Ideas: tap one to use it, then change it if you like.
        Muted(stringResource(R.string.post_ideas))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            stringArrayResource(R.array.post_phrases).forEach { p -> Pill(p) { text = p } }
        }
        if (photo.isNotBlank()) {
            FilePhoto(photo)
            TextButton(onClick = { photo = "" }) { Text(stringResource(R.string.post_remove_photo), color = c.bad) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = picker.camera) { Text("📷 " + stringResource(R.string.camera)) }
            OutlinedButton(onClick = picker.gallery) { Text("🖼 " + stringResource(R.string.gallery)) }
        }
        Muted(stringResource(R.string.post_private), size = 12)
        Button(onClick = {
            saving = true                                          // avoids publishing twice with a double tap
            vm.savePost(workoutId, text, photo) {
                nav.navigate("timeline") { popUpTo("post/{wid}") { inclusive = true }; launchSingleTop = true }
            }
        }, enabled = !saving && (text.isNotBlank() || photo.isNotBlank()), modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(if (old == null) R.string.post_publish else R.string.save))
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun TimelineScreen(vm: MainViewModel, nav: NavHostController) {
    val c = GymColors.current
    val posts by vm.posts.collectAsState()
    val workouts by vm.workouts.collectAsState()
    val byId = remember(workouts) { workouts.associateBy { it.id } }
    // Newest workout first (not newest post), so an old workout published today keeps its place.
    val list = remember(posts, byId) { posts.filter { it.workoutId in byId }.sortedByDescending { byId.getValue(it.workoutId).startMs } }
    var toDelete by remember { mutableStateOf<PostEntity?>(null) }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Row(Modifier.padding(top = 16.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { nav.popBackStack() }) { Text("‹ " + stringResource(R.string.back)) }
                Text(stringResource(R.string.timeline), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = c.text)
            }
        }
        if (list.isEmpty()) item {
            EmptyState(Cat.EMPTY, "🎒", stringResource(R.string.timeline_empty_title), stringResource(R.string.timeline_empty_body))
        }
        items(list, key = { it.id }) { p ->
            val w = byId.getValue(p.workoutId)
            // The line and its dot are drawn behind the card, in the empty space on the left.
            Column(Modifier.fillMaxWidth().drawBehind {
                val x = 8.dp.toPx()
                drawLine(c.accent.copy(alpha = 0.35f), Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
                drawCircle(c.accent, 6.dp.toPx(), Offset(x, 28.dp.toPx()))
            }.padding(start = 26.dp, bottom = 14.dp)) {
                PostCard(vm, p, w, onOpen = { nav.navigate("workoutDetail/${w.id}") },
                    onEdit = { nav.navigate("post/${w.id}") }, onDelete = { toDelete = p })
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
    toDelete?.let { p ->
        AlertDialog(onDismissRequest = { toDelete = null },
            title = { Text(stringResource(R.string.post_delete)) },
            text = { Text(stringResource(R.string.post_delete_body)) },
            confirmButton = { TextButton(onClick = { vm.deletePost(p); toDelete = null }) { Text(stringResource(R.string.delete), color = c.bad) } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text(stringResource(R.string.cancel)) } })
    }
}

@Composable
private fun PostCard(vm: MainViewModel, p: PostEntity, w: WorkoutEntity, onOpen: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val c = GymColors.current
    val s by vm.settings.collectAsState()
    GCard {
        Muted(longDate(w.date), size = 12)
        Text(w.title, fontWeight = FontWeight.SemiBold, color = c.text)
        Muted(Fmt.duration((w.endMs - w.startMs) / 1000) + " · " + Fmt.kcal(w.kcal) + if (w.miles > 0) " · " + Fmt.dist(w.miles, s.metric) else "")
        if (p.text.isNotBlank()) Text(p.text, Modifier.padding(top = 8.dp), fontSize = 17.sp, color = c.text)
        if (p.photo.isNotBlank()) FilePhoto(vm.postPhotoPath(p), Modifier.padding(top = 10.dp))
        Row {
            TextButton(onClick = onOpen) { Text(stringResource(R.string.post_see_workout)) }
            TextButton(onClick = onEdit) { Text(stringResource(R.string.edit)) }
            TextButton(onClick = onDelete) { Text(stringResource(R.string.delete), color = c.bad) }
        }
    }
}

/** Home: your own words back to you. Shows nothing until you publish something. */
@Composable
fun MotivationCard(vm: MainViewModel, nav: NavHostController) {
    val c = GymColors.current
    val posts by vm.posts.collectAsState()
    if (posts.isEmpty()) return
    // Day number ÷ number of posts, take the remainder → a different post each day, in turns.
    // Example: day 20,815 with 4 posts → remainder 3 → the fourth one.
    val p = posts[(today() % posts.size).toInt()]
    GCard(onClick = { nav.navigate("timeline") }) {
        Muted("💬 " + stringResource(R.string.motivation_title))
        if (p.text.isNotBlank()) Text("“${p.text}”", Modifier.padding(top = 4.dp), fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = c.text)
        if (p.photo.isNotBlank()) FilePhoto(vm.postPhotoPath(p), Modifier.padding(top = 8.dp))
        Muted(stringResource(R.string.motivation_open), Modifier.padding(top = 6.dp), size = 12)
    }
}
