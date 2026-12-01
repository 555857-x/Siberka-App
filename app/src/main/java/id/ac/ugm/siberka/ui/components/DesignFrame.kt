package id.ac.ugm.siberka.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max

/**
 * Kanvas 360x800 seperti frame Figma. Elemen diletakkan dengan [at].
 * Kalau layar lebih pendek dari 800dp, kanvas bisa di-scroll; kalau lebih
 * tinggi, kanvas ikut memanjang (elemen bawah ditaruh relatif ke bawah).
 */
@Composable
fun DesignFrame(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val h = max(800.dp, maxHeight)
        Box(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            Box(Modifier.fillMaxWidth().height(h), content = content)
        }
    }
}

fun Modifier.at(x: Dp, y: Dp) = this.offset(x, y)
