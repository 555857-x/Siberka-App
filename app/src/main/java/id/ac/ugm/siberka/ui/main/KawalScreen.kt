package id.ac.ugm.siberka.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.ac.ugm.siberka.ui.components.Card
import id.ac.ugm.siberka.ui.components.IconTile
import id.ac.ugm.siberka.ui.components.Img
import id.ac.ugm.siberka.ui.components.SectionBar
import id.ac.ugm.siberka.ui.components.Tab
import id.ac.ugm.siberka.ui.components.TabScaffold
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts
import id.ac.ugm.siberka.ui.ut.LocalUtHooks

private data class Feature(val route: String, val title: String, val desc: String, val icon: String, val chev: String, val border: Color, val tile: Boolean = false)

@Composable
fun KawalScreen(onTab: (Tab) -> Unit, onOpen: (String) -> Unit) {
    val ut = LocalUtHooks.current
    LaunchedEffect(Unit) { ut.onScreenChanged("kawal") }
    val features = listOf(
        Feature("cek-link", "Cek Link Mencurigakan", "Tempel Link yang Anda terima untuk diperiksa keamanannya", "ic_link.svg", "chevron_purple.svg", C.Primary500, tile = true),
        Feature("periksa-apk", "Pemindaian APK", "Periksa file aplikasi atau undangan (.apk) sebelum dibuka", "tile_apk.svg", "chevron_purple.svg", C.Primary500),
        Feature("sos", "Tombol SOS Darurat", "Hubungi bantuan segera jika Anda merasa menjadi korban penipuan", "tile_sos.svg", "chevron_red.svg", C.Red200),
        Feature("bantuan", "Bantuan", "Chat dengan AI, sukarelawan terlatih, atau mitra resmi", "tile_bantuan.svg", "chevron_yellow.svg", C.Yellow100),
    )
    TabScaffold(
        active = Tab.KAWAL, onTab = onTab,
        topBar = { SectionBar("hdr_kawal.svg", 32.dp, 31.dp, "Kawal", "Alat Perlindungan") },
        contentPadding = PaddingValues(start = 20.dp, end = 19.dp, top = 19.5.dp, bottom = 24.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 85.dp)
                .background(C.Yellow100, RoundedCornerShape(13.dp))
                .padding(horizontal = 19.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(Modifier.size(38.261.dp)) {
                Img("shield_yellow.svg", Modifier.fillMaxSize())
                Img("shield_plus.svg", Modifier.offset(13.dp, 12.57.dp).size(12.dp, 13.78.dp))
            }
            Column {
                Text("Alat Perlindungan Anda", style = ts(18f, FontWeight.SemiBold, C.Secondary1000, 27f))
                Text("Gunakan alat ini kapan saja anda butuh bantuan.", style = ts(11f, FontWeight.SemiBold, C.Secondary1000, 15f))
            }
        }
        Spacer(Modifier.height(21.dp))
        Text("Fitur", style = ts(22f, FontWeight.Bold, C.Neutral1000, 33f))
        Spacer(Modifier.height(8.75.dp))
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            features.forEach { f ->
                FeatureCard(f) {
                    ut.markHit("kawal_${f.route}")
                    onOpen(f.route)
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(f: Feature, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().heightIn(min = 77.dp), radius = 13.dp, border = f.border, onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (f.tile) IconTile(f.icon, 22.6.dp, 11.6.dp) else Img(f.icon, Modifier.size(47.115.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(f.title, style = ts(16f, FontWeight.Bold, C.Secondary1000, 20f))
                Text(f.desc, style = ts(12f, FontWeight.SemiBold, C.Secondary700, 15f))
            }
            Img(f.chev, Modifier.size(36.dp))
        }
    }
}

