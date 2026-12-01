package id.ac.ugm.siberka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import id.ac.ugm.siberka.ui.SiberkaApp
import id.ac.ugm.siberka.ui.theme.SiberkaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            SiberkaTheme {
                FigmaScale { SiberkaApp() }
            }
        }
    }
}

/**
 * Desain Figma dibuat untuk lebar 360dp. Density diskalakan supaya 360 unit
 * desain = lebar layar, jadi proporsi sama di semua HP. Skala huruf pengguna
 * tetap dihormati (dibatasi 1.3x agar tata letak tidak pecah).
 */
@Composable
private fun FigmaScale(content: @Composable () -> Unit) {
    BoxWithConstraints {
        val base = LocalDensity.current
        val scale = (maxWidth.value / 360f).coerceIn(0.85f, 1.5f)
        val density = Density(base.density * scale, base.fontScale.coerceAtMost(1.3f))
        CompositionLocalProvider(LocalDensity provides density) { content() }
    }
}
