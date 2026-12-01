package id.ac.ugm.siberka.ut

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Pemutar audio lokal (`res/raw/`) yang sadar siklus hidup layar Compose
 * untuk efek dering & suara penelepon/AI pada simulasi Telepon Bank Palsu & Telepon Suara AI.
 */
@Composable
fun SimAudioEffect(
    @RawRes resId: Int?,
    loop: Boolean = false,
    volume: Float = 1.0f,
    onComplete: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnComplete by rememberUpdatedState(onComplete)

    DisposableEffect(resId, loop) {
        if (resId == null) return@DisposableEffect onDispose {}
        var player: MediaPlayer? = null
        var released = false

        try {
            val afd = context.resources.openRawResourceFd(resId)
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = loop
                setVolume(volume, volume)
                setOnCompletionListener {
                    if (!loop && !released) currentOnComplete?.invoke()
                }
                setOnErrorListener { _, _, _ ->
                    if (!loop && !released) currentOnComplete?.invoke()
                    true
                }
                prepare()
                start()
            }
            player = mp
        } catch (_: Throwable) {
            player?.release()
            player = null
        }

        val observer = LifecycleEventObserver { _, event ->
            val mp = player ?: return@LifecycleEventObserver
            runCatching {
                when (event) {
                    Lifecycle.Event.ON_PAUSE -> if (mp.isPlaying) mp.pause()
                    Lifecycle.Event.ON_RESUME -> if (!released && !mp.isPlaying) mp.start()
                    else -> Unit
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            released = true
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching {
                player?.let { mp ->
                    if (mp.isPlaying) mp.stop()
                    mp.release()
                }
            }
            player = null
        }
    }
}
