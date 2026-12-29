/*
╔══════════════════════════════════════════════════════════════════╗
║ PLAIN-ENGLISH GUIDE — ui/components/WorkoutParts.kt                ║
║ Pieces used only by the live workout screen:                       ║
║  • StepPictures — the start and end positions, big, side by side;  ║
║  • RowPicture   — the same, smaller, for the exercises that follow;║
║  • CatSetButton — one set = one cat face. Tap = done. Hold = edit  ║
║                   only that set;                                   ║
║  • BigStepper   — wide  −  value  +  (tap the number to type).     ║
║ Drawings go first here (they explain the movement); the Gym Cat    ║
║ picture is used when an exercise has no drawing.                   ║
╚══════════════════════════════════════════════════════════════════╝
*/
package com.gymcat.app.ui.components

import android.annotation.SuppressLint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymcat.app.R
import com.gymcat.app.core.model.Drawings
import com.gymcat.app.ui.theme.GymColors

private val TileShape = RoundedCornerShape(18.dp)

/** One position of a drawing. Line drawings have a small empty margin, so they're enlarged 8% to fill the tile. */
@SuppressLint("DiscouragedApi")
@Composable
private fun DrawingFrame(file: String, dark: Boolean, modifier: Modifier) {
    val ctx = LocalContext.current
    val id = ctx.resources.getIdentifier(file, "drawable", ctx.packageName)
    if (id != 0) Image(painterResource(id), contentDescription = null, modifier = modifier.scale(if (dark) 1f else 1.08f))
}

/** Big pictures of the open exercise. Tap = how to do it. */
@Composable
fun StepPictures(exerciseId: String, catArt: String?, onClick: () -> Unit) {
    val d = Drawings.of(exerciseId)
    val label = stringResource(R.string.how_to)
    val tap = Modifier.fillMaxWidth().clip(TileShape).clickable(onClickLabel = label, role = Role.Button) { onClick() }
    if (d == null) {
        // No drawing: the cat if there is one (else the "How to" text button on the screen does the job).
        if (catArt != null) Box(tap.background(CatTileLight).padding(8.dp), contentAlignment = Alignment.Center) { CatArt(catArt, "", 130.dp) }
        return
    }
    Row(tap, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        d.files.forEachIndexed { i, file ->
            Column(Modifier.weight(1f).height(160.dp).clip(TileShape).background(if (d.dark) PhotoTileDark else CatTileLight).padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                DrawingFrame(file, d.dark, Modifier.weight(1f).fillMaxWidth().padding(4.dp))
                val name = when { d.frames < 2 -> null; i == 0 -> R.string.pose_start; i == d.frames - 1 -> R.string.pose_end; else -> null }
                // The tile keeps its color in dark mode, so the text color depends on the tile.
                if (name != null) Text(stringResource(name), fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    color = if (d.dark) Color.White else Color(0xFF1F3A5A))
            }
        }
    }
}

/** Picture for a closed exercise: both positions, or only one small picture when it's already done. */
@Composable
fun RowPicture(exerciseId: String, catArt: String?, emoji: String, small: Boolean, onClick: () -> Unit) {
    val d = Drawings.of(exerciseId)
    val label = stringResource(R.string.how_to)
    val tap = Modifier.clip(RoundedCornerShape(16.dp)).clickable(onClickLabel = label, role = Role.Button) { onClick() }
        .semantics { contentDescription = label }
    if (d == null) { CatArt(catArt, emoji, if (small) 52.dp else 72.dp, tap); return }
    val files = if (small || d.frames < 2) listOf(d.icon) else listOf(d.files.first(), d.files.last())
    Row(tap.background(if (d.dark) PhotoTileDark else CatTileLight).padding(5.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        files.forEach { DrawingFrame(it, d.dark, Modifier.size(if (small) 44.dp else 70.dp)) }
    }
}

/** The cat face, drawn on a 56 × 56 grid and stretched to the size of the button. */
private fun catFace(k: Float) = Path().apply {
    moveTo(9 * k, 25 * k)
    lineTo(9 * k, 5 * k); lineTo(21 * k, 12 * k)                                   // left ear
    cubicTo(25.7f * k, 10.7f * k, 30.3f * k, 10.7f * k, 35 * k, 12 * k)            // top of the head
    lineTo(47 * k, 5 * k); lineTo(47 * k, 25 * k)                                  // right ear
    cubicTo(49.7f * k, 28.3f * k, 50.7f * k, 32 * k, 50 * k, 36 * k)
    cubicTo(48 * k, 47.3f * k, 40.7f * k, 53 * k, 28 * k, 53 * k)                  // chin
    cubicTo(15.3f * k, 53 * k, 8 * k, 47.3f * k, 6 * k, 36 * k)
    cubicTo(5.3f * k, 32 * k, 6.3f * k, 28.3f * k, 9 * k, 25 * k)
    close()
}

/**
 * One set. text = what the empty face shows ("2", or "W" for a warm-up); below = "60 × 5".
 * Tap = done / not done. Hold = change only this set.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CatSetButton(text: String, below: String, done: Boolean, warmup: Boolean, spoken: String, modifier: Modifier = Modifier,
                 onHold: () -> Unit, onTap: () -> Unit) {
    val c = GymColors.current
    val haptic = LocalHapticFeedback.current
    val color = if (warmup) c.warn else c.accent
    val editLabel = stringResource(R.string.edit_this_set)
    Column(modifier.clip(RoundedCornerShape(14.dp))
        .combinedClickable(role = Role.Button, onLongClickLabel = editLabel,
            onLongClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); onHold() }) { onTap() }
        .semantics { contentDescription = spoken }
        .padding(vertical = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(54.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val face = catFace(size.width / 56f)
                if (done) drawPath(face, color)
                drawPath(face, color, style = Stroke(width = size.width * 0.045f, join = StrokeJoin.Round))
            }
            if (done) Icon(Icons.Filled.Check, null, Modifier.padding(top = 8.dp).size(28.dp), tint = Color.White)
            else Text(text, Modifier.padding(top = 8.dp), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = c.text)
        }
        Text(below, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.text2, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Wide − value + . Tap the number to type it. */
@Composable
fun BigStepper(label: String, value: String, modifier: Modifier = Modifier, onStep: (Int) -> Unit, onType: () -> Unit) {
    val c = GymColors.current
    val haptic = LocalHapticFeedback.current
    fun step(dir: Int) { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onStep(dir) }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Muted(label, Modifier.padding(bottom = 4.dp), size = 13)
        Row(Modifier.fillMaxWidth().height(56.dp).clip(TileShape).background(c.accent.copy(alpha = 0.14f)), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { step(-1) }, modifier = Modifier.width(46.dp)) { Icon(Icons.Filled.Remove, "− $label", tint = c.text) }
            Text(value, Modifier.weight(1f).clickable { onType() }.padding(vertical = 8.dp), textAlign = TextAlign.Center,
                fontSize = 24.sp, fontWeight = FontWeight.Bold, color = c.text, maxLines = 1)
            IconButton(onClick = { step(+1) }, modifier = Modifier.width(46.dp)) { Icon(Icons.Filled.Add, "+ $label", tint = c.text) }
        }
    }
}
