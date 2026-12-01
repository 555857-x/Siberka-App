package id.ac.ugm.siberka.ut

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.Collections

/**
 * Menangkap thumbnail layar ringan (maks 270x600 WebP ~15-25 KB) paling banyak SEKALI per screenKey
 * agar Heatmap Dashboard memiliki latar layar asli tanpa membebani performa atau penyimpanan.
 */
object ScreenSnapshotter {
    private val inFlight = Collections.synchronizedSet(mutableSetOf<String>())

    fun sanitizeKey(screenKey: String): String =
        screenKey.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifEmpty { "screen" }

    fun snapshotFile(context: Context, screenKey: String): File {
        val dir = File(context.filesDir, "ut_screens").apply { mkdirs() }
        return File(dir, "${sanitizeKey(screenKey)}.webp")
    }

    fun hasSnapshot(context: Context, screenKey: String): Boolean =
        snapshotFile(context, screenKey).let { it.exists() && it.length() > 512L }

    fun captureOnceIfMissing(activity: Activity, screenKey: String, scope: CoroutineScope) {
        val file = snapshotFile(activity, screenKey)
        if (file.exists() && file.length() > 512L) return
        val key = sanitizeKey(screenKey)
        if (!inFlight.add(key)) return

        val view = activity.window?.decorView?.rootView ?: run {
            inFlight.remove(key)
            return
        }
        val w = view.width
        val h = view.height
        if (w <= 0 || h <= 0 || activity.isFinishing || activity.isDestroyed) {
            inFlight.remove(key)
            return
        }

        val targetW = 270
        val targetH = ((h.toFloat() / w) * targetW).toInt().coerceIn(200, 640)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val raw = runCatching { Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888) }.getOrNull()
            if (raw == null) {
                inFlight.remove(key)
                return
            }
            try {
                PixelCopy.request(
                    activity.window,
                    raw,
                    { result ->
                        if (result == PixelCopy.SUCCESS) {
                            scope.launch(Dispatchers.IO) {
                                saveScaledWebp(raw, targetW, targetH, file)
                                raw.recycle()
                                inFlight.remove(key)
                            }
                        } else {
                            raw.recycle()
                            inFlight.remove(key)
                        }
                    },
                    Handler(Looper.getMainLooper()),
                )
            } catch (_: Throwable) {
                raw.recycle()
                inFlight.remove(key)
            }
        } else {
            val scaled = runCatching {
                val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                canvas.scale(targetW.toFloat() / w, targetH.toFloat() / h)
                view.draw(canvas)
                bmp
            }.getOrNull()
            if (scaled == null) {
                inFlight.remove(key)
                return
            }
            scope.launch(Dispatchers.IO) {
                writeWebp(scaled, file)
                scaled.recycle()
                inFlight.remove(key)
            }
        }
    }

    private fun saveScaledWebp(src: Bitmap, targetW: Int, targetH: Int, out: File) {
        val scaled = Bitmap.createScaledBitmap(src, targetW, targetH, true)
        try {
            writeWebp(scaled, out)
        } finally {
            if (scaled !== src) scaled.recycle()
        }
    }

    private fun writeWebp(bmp: Bitmap, out: File) {
        runCatching {
            val tmp = File(out.parentFile, "${out.name}.tmp")
            FileOutputStream(tmp).use { fos ->
                val fmt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Bitmap.CompressFormat.WEBP_LOSSY
                } else {
                    @Suppress("DEPRECATION")
                    Bitmap.CompressFormat.WEBP
                }
                bmp.compress(fmt, 70, fos)
            }
            tmp.renameTo(out)
        }
    }
}
