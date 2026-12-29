/*
╔══════════════════════════════════════════════════════════════════╗
║ PLAIN-ENGLISH GUIDE — ui/components/MuscleMap.kt                   ║
║ Front + back body figure (man or woman, from your profile).        ║
║ Each muscle is colored by how many sets it got this week:          ║
║   color strength = sets ÷ 10  (10+ sets = full accent color)       ║
║ Sets count: primary muscle +1 per working set, secondary +0.5.     ║
║ Example: 3 bench sets → chest +3, front delts/triceps +1.5 each.   ║
║                                                                    ║
║ The drawing is a free one (MIT license, by Hicham ELABBASSI). It   ║
║ lives in assets/muscle_map.txt, one shape per line:                ║
║   FIGURE|MUSCLE|path      (path = the outline, like in an SVG)     ║
║ Figures are 540 × 1000 and are scaled to fit the screen.           ║
║ To change the drawing: tools/muscles/build_muscle_map.mjs          ║
╚══════════════════════════════════════════════════════════════════╝
*/
package com.gymcat.app.ui.components

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.gymcat.app.core.model.Muscle
import com.gymcat.app.ui.theme.GymColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** One shape of the drawing. muscle = null for what isn't trained (kind says which: BODY, REST or HAIR). */
private class BodyShape(val kind: String, val muscle: Muscle?, val path: Path)

/** Reads the drawing once and keeps it in memory. */
private object BodyArt {
    const val W = 540f
    const val H = 1000f
    @Volatile private var saved: Map<String, List<BodyShape>>? = null

    fun load(ctx: Context): Map<String, List<BodyShape>> {
        saved?.let { return it }
        val muscles = Muscle.entries.associateBy { it.name }
        val all = ctx.assets.open("muscle_map.txt").bufferedReader().useLines { lines ->
            lines.filter { !it.startsWith("#") && it.isNotBlank() }
                .map { it.split("|") }
                .filter { it.size == 3 && it[1] != "BOX" }
                .map { (figure, kind, d) -> figure to BodyShape(kind, muscles[kind], PathParser().parsePathString(d).toPath()) }
                .toList()
        }.groupBy({ it.first }, { it.second })
        saved = all
        return all
    }
}

@Composable
fun MuscleMap(sets: Map<Muscle, Double>, female: Boolean, frontLabel: String, backLabel: String) {
    val c = GymColors.current
    val ctx = LocalContext.current.applicationContext
    // Read in the background; the figures appear a moment later, without freezing the screen.
    val art by produceState(emptyMap<String, List<BodyShape>>()) { value = withContext(Dispatchers.IO) { BodyArt.load(ctx) } }
    val body = if (c.dark) Color(0xFF2A3340) else Color(0xFFE3E8EE)      // skin between the muscles
    val rest = if (c.dark) Color(0xFF36414F) else Color(0xFFD3DAE3)      // head, hands, knees, feet
    val empty = if (c.dark) Color(0xFF445163) else Color(0xFFC3CDD8)     // muscle with no sets yet
    val hair = if (c.dark) Color(0xFF10161E) else Color(0xFF1F3A5A)      // Gym Cat navy
    val who = if (female) "FEMALE" else "MALE"
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        for ((label, view) in listOf(frontLabel to "FRONT", backLabel to "BACK")) {
            Column(Modifier.weight(1f).padding(horizontal = 4.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(Modifier.fillMaxWidth().aspectRatio(BodyArt.W / BodyArt.H)) {
                    val k = size.width / BodyArt.W
                    scale(k, k, pivot = Offset.Zero) {
                        art["${who}_$view"].orEmpty().forEach { s ->
                            val col = when {
                                s.muscle != null -> lerp(empty, c.accent, ((sets[s.muscle] ?: 0.0) / 10.0).toFloat().coerceIn(0f, 1f))
                                s.kind == "BODY" -> body
                                s.kind == "HAIR" -> hair
                                else -> rest
                            }
                            drawPath(s.path, col)
                        }
                    }
                }
                Muted(label)
            }
        }
    }
}
