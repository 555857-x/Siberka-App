package id.ac.ugm.siberka.ui.ut

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.IntSize
import id.ac.ugm.siberka.ut.NoOpUtHooks
import id.ac.ugm.siberka.ut.ScreenSnapshotter
import id.ac.ugm.siberka.ut.UtTelemetryHooks
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.hypot

val LocalUtHooks = compositionLocalOf<UtTelemetryHooks> { NoOpUtHooks }

/**
 * Lapisan observasi sentuhan non-blocking (`PointerEventPass.Initial`, tidak pernah mengonsumsi event)
 * untuk menangkap koordinat tap, misclick, rage click, dan gestur scroll pada seluruh layar UT,
 * serta menangkap 1 thumbnail ringan per layar untuk visualisasi Heatmap.
 */
@Composable
fun UtTelemetryHost(
    hooks: UtTelemetryHooks,
    currentScreenKey: String,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val snapScope = rememberCoroutineScope()
    var rootSize by remember { mutableStateOf(IntSize.Zero) }

    // Tangkap snapshot ringan paling banyak 1x per screenKey setelah animasi transisi selesai
    LaunchedEffect(currentScreenKey, hooks.isUtMode) {
        if (!hooks.isUtMode) return@LaunchedEffect
        val activity = context as? Activity ?: return@LaunchedEffect
        if (ScreenSnapshotter.hasSnapshot(activity, currentScreenKey)) return@LaunchedEffect
        delay(450L)
        ScreenSnapshotter.captureOnceIfMissing(activity, currentScreenKey, snapScope)
    }

    CompositionLocalProvider(LocalUtHooks provides hooks) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .onSizeChanged { rootSize = it }
                .pointerInput(hooks) {
                    if (!hooks.isUtMode) return@pointerInput
                    var lastScrollDir = 0 // +1 = down, -1 = up
                    awaitPointerEventScope {
                        while (true) {
                            val downEvent = awaitPointerEvent(PointerEventPass.Initial)
                            val downChange = downEvent.changes.firstOrNull { it.pressed && !it.previousPressed }
                                ?: continue
                            val pointerId = downChange.id
                            val startPos = downChange.position
                            val startTime = System.currentTimeMillis()
                            var maxDist = 0f
                            var lastPos = startPos
                            var totalDy = 0f

                            while (true) {
                                val nextEvent = awaitPointerEvent(PointerEventPass.Initial)
                                val ch = nextEvent.changes.firstOrNull { it.id == pointerId } ?: break
                                val pos = ch.position
                                val dist = hypot(pos.x - startPos.x, pos.y - startPos.y)
                                if (dist > maxDist) maxDist = dist
                                totalDy += (pos.y - lastPos.y)
                                lastPos = pos
                                if (!ch.pressed) {
                                    val elapsed = System.currentTimeMillis() - startTime
                                    if (maxDist < touchSlop && elapsed < 700L) {
                                        val w = rootSize.width.coerceAtLeast(1).toFloat()
                                        val h = rootSize.height.coerceAtLeast(1).toFloat()
                                        val xNorm = pos.x / w
                                        val yNorm = pos.y / h
                                        val xDp = pos.x / density.density
                                        val yDp = pos.y / density.density
                                        hooks.onRawTap(xNorm, yNorm, xDp, yDp)
                                    } else if (abs(totalDy) >= touchSlop) {
                                        val dir = if (totalDy > 0f) 1 else -1
                                        val reversal = lastScrollDir != 0 && dir != lastScrollDir
                                        lastScrollDir = dir
                                        hooks.onScrollGesture(totalDy / density.density, reversal)
                                    }
                                    break
                                }
                            }
                        }
                    }
                },
            content = content,
        )
    }
}
