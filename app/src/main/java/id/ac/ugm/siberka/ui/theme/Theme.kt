package id.ac.ugm.siberka.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import id.ac.ugm.siberka.R

/** Token warna dari Figma (Siberka App - High Fidelity). */
object C {
    val Primary100 = Color(0xFFDDCEFD)
    val Primary200 = Color(0xFFBC9DFB)
    val Primary500 = Color(0xFF570AF6)
    val Primary600 = Color(0xFF4C08D7)
    val Primary700 = Color(0xFF4007B7)
    val Primary800 = Color(0xFF350698)
    val Primary1000 = Color(0xFF1F0358)
    val Blue500 = Color(0xFF4E61F6)
    val Secondary100 = Color(0xFFABF3FE)
    val Secondary200 = Color(0xFF81EDFD)
    val Secondary400 = Color(0xFF2DE1FC)
    val Secondary500 = Color(0xFF04DAFA)
    val Secondary700 = Color(0xFF0391A6)
    val Secondary800 = Color(0xFF026C7C)
    val Secondary900 = Color(0xFF014F5B)
    val Secondary1000 = Color(0xFF01333A)
    val Neutral200 = Color(0xFFE2E1E1)
    val Neutral300 = Color(0xFFC8C0C1)
    val Neutral700 = Color(0xFF5F4147)
    val Neutral800 = Color(0xFF402931)
    val Neutral1000 = Color(0xFF161424)
    val WhiteSoft = Color(0xFFF3F7FA)
    val Yellow100 = Color(0xFFFFDB43)
    val Yellow200 = Color(0xFFDFB400)
    val Red200 = Color(0xFFD00416)
    val Green500 = Color(0xFF22C55E)
    val Lavender = Color(0xFFEFE7FF)
    val CyanBg = Color(0xFFDCFAFF)
    val SosBg = Color(0xFFFFF0F1)
    val CallBg = Color(0xFF16132A)
    val NavBg = Color(0xFFEEE6FE)
    val SheetBg = Color(0xFFF8F9FB)
}

val Jakarta = FontFamily(
    Font(R.font.jakarta_regular, FontWeight.Normal),
    Font(R.font.jakarta_medium, FontWeight.Medium),
    Font(R.font.jakarta_semibold, FontWeight.SemiBold),
    Font(R.font.jakarta_bold, FontWeight.Bold),
    Font(R.font.jakarta_extrabold, FontWeight.ExtraBold),
)

val Inter = FontFamily(
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

/** Gaya teks ringkas: ukuran & line-height sesuai Figma. */
fun ts(
    size: Float,
    weight: FontWeight = FontWeight.Normal,
    color: Color = C.Neutral1000,
    lineHeight: Float? = null,
    family: FontFamily = Jakarta,
    letterSpacing: TextUnit = TextUnit.Unspecified,
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (lineHeight ?: (size * 1.5f)).sp,
    color = color,
    letterSpacing = letterSpacing,
)

@Composable
fun SiberkaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = C.Primary500, secondary = C.Secondary500, background = Color.White),
        typography = MaterialTheme.typography.let { t ->
            t.copy(bodyLarge = t.bodyLarge.copy(fontFamily = Jakarta), bodyMedium = t.bodyMedium.copy(fontFamily = Jakarta))
        },
        content = content,
    )
}
