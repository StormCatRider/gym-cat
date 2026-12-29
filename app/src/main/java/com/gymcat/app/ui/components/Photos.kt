/*
╔══════════════════════════════════════════════════════════════════╗
║ PLAIN-ENGLISH GUIDE — ui/components/Photos.kt                      ║
║ Photo helpers used by the timeline (and shrinkPhoto by Body):      ║
║  • rememberPhotoPicker — opens the camera or the gallery and gives ║
║    back a small copy. It's a DRAFT in the cache folder: if you     ║
║    don't publish it, Android deletes it when it needs space.       ║
║  • shrinkPhoto — makes a photo smaller and turns it upright.       ║
║  • FilePhoto — shows a photo file; tap to see it whole.            ║
╚══════════════════════════════════════════════════════════════════╝
*/
package com.gymcat.app.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.gymcat.app.GymCatApp
import com.gymcat.app.ui.theme.GymColors
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The two things you can ask the picker to do. */
class PhotoPicker(val camera: () -> Unit, val gallery: () -> Unit)

/** onPhoto gets the full path of the draft photo. */
@Composable
fun rememberPhotoPicker(onPhoto: (String) -> Unit): PhotoPicker {
    val ctx = LocalContext.current
    val app = ctx.applicationContext as GymCatApp
    // Saved as text, so it survives if Android closes the app while the camera is open.
    var pending by rememberSaveable { mutableStateOf("") }
    fun draft() = File(ctx.cacheDir, "draft_${System.currentTimeMillis()}.jpg")
    fun uriOf(path: String) = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", File(path))
    // Resizing takes up to ~1 s, so it runs in the background; the result comes back on the screen's thread.
    fun finish(f: File) {
        app.appScope.launch(Dispatchers.IO) {
            shrinkPhoto(f)
            withContext(Dispatchers.Main) { onPhoto(f.path) }
        }
    }

    val take = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val f = File(pending)
        if (ok && pending.isNotEmpty() && f.length() > 0) finish(f)
        pending = ""
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted && pending.isNotEmpty()) take.launch(uriOf(pending)) else pending = ""
    }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) app.appScope.launch(Dispatchers.IO) {
            val f = draft()
            runCatching { ctx.contentResolver.openInputStream(uri)?.use { input -> f.outputStream().use { input.copyTo(it) } } }
            if (f.length() > 0) finish(f)
        }
    }
    return PhotoPicker(
        camera = {
            pending = draft().path
            if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) take.launch(uriOf(pending))
            else permission.launch(Manifest.permission.CAMERA)
        },
        gallery = { pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
    )
}

/**
 * Resizes to max 1600 px and re-saves as JPEG 85 % so backups stay small.
 * Phones often save photos lying down plus a note (EXIF) saying "turn me". Re-saving loses
 * that note, so here the photo itself is turned first.
 */
fun shrinkPhoto(f: File) {
    runCatching {
        val degrees = when (ExifInterface(f.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(f.path, opts)
        var sample = 1
        while (maxOf(opts.outWidth, opts.outHeight) / sample > 1600) sample *= 2
        val raw = BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = sample }) ?: return
        val bmp = if (degrees == 0f) raw else Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, Matrix().apply { postRotate(degrees) }, true)
        f.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 85, it) }
    }
}

/** A photo from a file: square at first, tap to see it whole and tap again to go back. */
@Composable
fun FilePhoto(path: String, modifier: Modifier = Modifier) {
    var whole by remember(path) { mutableStateOf(false) }
    val bmp by produceState<ImageBitmap?>(null, path) {
        value = withContext(Dispatchers.IO) { runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull() }
    }
    val b = bmp
    val ratio = if (whole && b != null && b.height > 0) b.width.toFloat() / b.height else 1f
    Box(modifier.fillMaxWidth().aspectRatio(ratio).clip(RoundedCornerShape(20.dp)).background(GymColors.current.track).clickable { whole = !whole }) {
        if (b != null) Image(b, contentDescription = null, modifier = Modifier.fillMaxWidth().aspectRatio(ratio), contentScale = ContentScale.Crop)
    }
}
