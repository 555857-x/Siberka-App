package id.ac.ugm.siberka.ui.kawal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.ac.ugm.siberka.domain.Level
import id.ac.ugm.siberka.domain.Verdict
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts

enum class VerdictKind { LINK, APK }

@Composable
fun VerdictCard(v: Verdict, kind: VerdictKind, modifier: Modifier = Modifier) {
    val link = kind == VerdictKind.LINK
    val (title, sub) = when (v.level) {
        Level.AMAN -> "Tidak ditemukan tanda bahaya" to
            (if (link) "Tetap hati-hati dan jangan isi data pribadi jika ragu." else "Tetap pasang aplikasi hanya dari Play Store resmi.")
        Level.WASPADA -> "Waspada!" to
            (if (link) "Ada tanda mencurigakan. Jangan buka link ini dulu." else "Ada tanda mencurigakan. Jangan pasang dulu.")
        Level.BAHAYA -> (if (link) "Link Berbahaya!" else "Aplikasi Berbahaya!") to
            (if (link) "Jangan buka dan jangan isi data apa pun." else "Jangan unduh atau pasang file ini.")
    }
    val (bg, border, fg) = when (v.level) {
        Level.AMAN -> Triple(Color(0xFFE6F7EE), C.Green500, Color(0xFF138A40))
        Level.WASPADA -> Triple(Color(0xFFFFF7D6), C.Yellow200, Color(0xFF8A6D00))
        Level.BAHAYA -> Triple(Color(0xFFFFE8EA), C.Red200, C.Red200)
    }
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier.fillMaxWidth().background(bg, shape).border(1.5.dp, border, shape)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
    ) {
        Text(title, style = ts(17f, FontWeight.Bold, fg, 22f))
        Spacer(Modifier.height(2.dp))
        Text(sub, style = ts(13f, FontWeight.Medium, C.Secondary1000, 18f))
        if (v.reasons.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            v.reasons.forEach { r ->
                Row(Modifier.padding(top = 2.dp)) {
                    Text("•  ", style = ts(13f, FontWeight.Medium, C.Neutral700, 18f))
                    Text(r, style = ts(13f, FontWeight.Medium, C.Neutral700, 18f))
                }
            }
        }
    }
}
