package id.ac.ugm.siberka.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.ac.ugm.siberka.ui.components.Img
import id.ac.ugm.siberka.ui.components.StatusBarIcons
import id.ac.ugm.siberka.ui.components.Tab
import id.ac.ugm.siberka.ui.components.TabScaffold
import id.ac.ugm.siberka.ui.onboarding.bob
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.Inter
import id.ac.ugm.siberka.ui.theme.ts
import id.ac.ugm.siberka.ui.ut.LocalUtHooks

private data class Skenario(val img: String, val title: String, val desc: String, val route: String)

private val SKENARIO = listOf(
    Skenario("card_cod.png", "Paket COD Misterius", "Kurir datang membawa paket yang tidak Anda ingat pernah pesan.", "sim/cod"),
    Skenario("card_ai.png", "Telepon Suara AI", "Suara yang terdengar seperti keluarga meminta bantuan mendesak.", "sim/ai"),
    Skenario("card_bank.png", "Telepon Petugas Bank Palsu", "Minta Kode OTP sebagai “kode pembatalan”", "sim/bank"),
    Skenario("card_apk.png", "APK Undangan Pernikahan", "Undangan pernikahan dikirim sebagai file .apk dari nomor tak dikenal.", "sim/apk"),
)

/** Beranda Siaga: hero + 4 kartu skenario (FR-04). */
@Composable
fun SiagaScreen(onTab: (Tab) -> Unit, onOpen: (String) -> Unit) {
    val ut = LocalUtHooks.current
    LaunchedEffect(Unit) { ut.onScreenChanged("siaga") }
    TabScaffold(
        active = Tab.SIAGA, onTab = onTab,
        topBar = { SiagaBar() },
        contentPadding = PaddingValues(top = 23.dp, bottom = 24.dp),
    ) {
        Hero(Modifier.align(Alignment.CenterHorizontally))
        Column(Modifier.align(Alignment.CenterHorizontally).width(299.8.dp)) {
            Spacer(Modifier.height(23.6.dp))
            Text("Pilih Skenario Latihan", style = ts(19f, FontWeight.Bold, C.Primary500, 33f))
            Spacer(Modifier.height(8.dp))
            SKENARIO.chunked(2).forEachIndexed { i, row ->
                if (i > 0) Spacer(Modifier.height(15.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    row.forEach { s -> SkenarioCard(s) { onOpen(s.route) } }
                }
            }
        }
    }
}

@Composable
private fun SiagaBar() {
    StatusBarIcons(light = true)
    Row(
        Modifier.fillMaxWidth().background(C.Primary500).statusBarsPadding().height(80.dp).padding(start = 22.dp, end = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text("Budiono Subakti", style = ts(18f, FontWeight.SemiBold, Color.White, 27f))
        Box(Modifier.size(40.dp)) {
            Img("avatar.png", Modifier.size(40.dp).clip(CircleShape), ContentScale.Crop, "Foto profil")
            Img("dot.svg", Modifier.align(Alignment.BottomEnd).size(12.dp))
        }
    }
}

@Composable
private fun Hero(modifier: Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier.size(321.dp, 164.dp)
            .shadow(4.dp, shape, spotColor = Color(0x4DF8C47B))
            .clip(shape)
            .background(C.Secondary100),
    ) {
        fun Modifier.at(x: Float, y: Float) = this.offset(x.dp, y.dp)
        Box(Modifier.at(188.5f, -9f).size(75.dp, 95.dp).background(C.Secondary100))
        Box(Modifier.at(278.5f, -10f).size(75.dp, 95.dp).background(C.Secondary100))
        Img("win_union.svg", Modifier.at(185.5f, -11f).size(79.dp, 99.274.dp))
        Img("win_union.svg", Modifier.at(275.5f, -12f).size(79.dp, 99.274.dp))
        val y = bob(5f, 3400)
        Img("siaga_mascot.svg", Modifier.at(184.5f, 27f + y).size(137.329.dp, 157.047.dp))
        Img("lamp_arm.svg", Modifier.at(128.93f, 45.92f).size(161.3.dp, 99.23.dp))
        GradBox(Modifier.at(15.7f, 135.19f), 193.871.dp, 43.689.dp, Brush.verticalGradient(0.256f to C.Secondary700, 1f to C.Primary600))
        GradBox(Modifier.at(207.93f, 135.19f), 9.83.dp, 43.689.dp, Brush.verticalGradient(listOf(C.Primary700, C.Primary100)), RoundedCornerShape(1.638.dp))
        GradBox(Modifier.at(10.78f, 135.19f), 9.83.dp, 43.689.dp, Brush.verticalGradient(listOf(C.Primary100, C.Primary500)), RoundedCornerShape(1.638.dp))
        GradBox(Modifier.at(1.5f, 123.72f), 225.dp, 14.199.dp, Brush.horizontalGradient(listOf(C.Primary100, C.Primary700)), RoundedCornerShape(1.638.dp))
        Img("lamp_stem.svg", Modifier.at(125.28f, 63.81f).size(26.41.dp, 59.08.dp))
        Box(Modifier.at(113.35f, 118.8f).size(26.76.dp, 4.915.dp).background(C.Primary500, RoundedCornerShape(2.458.dp)))
        Box(Modifier.at(139f, 58f).size(21.781.dp, 23.787.dp), contentAlignment = Alignment.Center) {
            Img("lamp_head.svg", Modifier.size(21.668.dp, 10.834.dp).rotate(127.48f))
        }
        Text("Belajar Apa Hari Ini?", style = ts(26f, FontWeight.Bold, C.Primary500, 39f), modifier = Modifier.at(16f, 14f).width(185.dp))
    }
}

@Composable
private fun GradBox(modifier: Modifier, w: Dp, h: Dp, brush: Brush, shape: Shape = RoundedCornerShape(0.dp)) {
    Box(modifier.size(w, h).clip(shape).background(brush))
}

@Composable
private fun SkenarioCard(s: Skenario, onStart: () -> Unit) {
    val ut = LocalUtHooks.current
    val shape = RoundedCornerShape(6.67.dp)
    Column(
        Modifier.width(142.dp).heightIn(min = 209.5.dp)
            .shadow(6.dp, shape, ambientColor = Color(0x1F131927), spotColor = Color(0x1F131927))
            .background(Color.White, shape)
            .clip(shape)
            .clickable(role = Role.Button) {
                ut.markHit("card_${s.route}")
                onStart()
            },
    ) {
        Img(s.img, Modifier.fillMaxWidth().height(76.dp), ContentScale.Crop)
        Column(Modifier.padding(11.dp)) {
            Text(s.title, style = ts(12.5f, FontWeight.Bold, C.Neutral1000, 17f), minLines = 2)
            Spacer(Modifier.height(2.dp))
            Text(s.desc, style = ts(9.5f, FontWeight.SemiBold, Color(0xFF575757), 13f), minLines = 3)
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier.fillMaxWidth().height(32.dp).background(C.Blue500, shape),
                contentAlignment = Alignment.Center,
            ) { Text("Mulai", style = ts(12f, FontWeight.SemiBold, Color.White, 14f, Inter)) }
        }
    }
}
