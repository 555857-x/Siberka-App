package id.ac.ugm.siberka.ui.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.ugm.siberka.ui.BerdayaState
import id.ac.ugm.siberka.ui.components.Card
import id.ac.ugm.siberka.ui.components.IconTile
import id.ac.ugm.siberka.ui.components.Img
import id.ac.ugm.siberka.ui.components.SectionBar
import id.ac.ugm.siberka.ui.components.Tab
import id.ac.ugm.siberka.ui.components.TabScaffold
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.Inter
import id.ac.ugm.siberka.ui.theme.ts
import id.ac.ugm.siberka.ui.ut.LocalUtHooks

@Composable
fun BerdayaScreen(state: BerdayaState, onTab: (Tab) -> Unit) {
    val ut = LocalUtHooks.current
    var tab by rememberSaveable { mutableStateOf(0) }
    LaunchedEffect(tab) {
        ut.onScreenChanged(if (tab == 0) "berdaya:skor" else "berdaya:perkembangan")
    }
    LaunchedEffect(state.breakdown) {
        ut.onBerdayaVisible(state.breakdown)
    }
    TabScaffold(
        active = Tab.BERDAYA, onTab = onTab,
        topBar = { SectionBar("hdr_berdaya.svg", 32.dp, 28.68.dp, "Berdaya", "Skor Ketangguhan") },
        contentPadding = PaddingValues(start = 18.5.dp, end = 18.dp, top = 16.dp, bottom = 24.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally)) {
            TabChip("Skor Saya", tab == 0, C.Blue500) { tab = 0 }
            TabChip("Perkembangan", tab == 1, C.Primary500) { tab = 1 }
        }
        AnimatedContent(tab, transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(120)) }, label = "berdaya") { t ->
            Column { if (t == 0) SkorTab(state) else PerkembanganTab(state) }
        }
    }
}

@Composable
private fun TabChip(label: String, on: Boolean, onColor: Color, onClick: () -> Unit) {
    val ut = LocalUtHooks.current
    Box(
        Modifier.heightIn(min = 40.dp).clip(RoundedCornerShape(4.dp))
            .background(if (on) onColor else C.Primary200)
            .clickable(role = Role.Tab) {
                ut.markHit("berdaya_tab_$label")
                onClick()
            }
            .padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, style = ts(13f, FontWeight.SemiBold, Color.White, 16f, Inter)) }
}

@Composable
private fun SkorTab(state: BerdayaState) {
    val b = state.breakdown
    Spacer(Modifier.height(16.dp))
    Box(
        Modifier.padding(start = 1.dp).fillMaxWidth().height(164.dp)
            .shadow(4.dp, RoundedCornerShape(13.dp), spotColor = Color(0x4DF8C47B))
            .background(C.Secondary500, RoundedCornerShape(13.dp))
            .clip(RoundedCornerShape(13.dp))
            .semantics(mergeDescendants = true) { contentDescription = "Skor Ketangguhan ${b.total} persen" },
    ) {
        Box(Modifier.offset(170.dp, 0.dp).size(187.818.dp, 199.758.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(158.dp, 173.051.dp).rotate(-10.88f)) {
                Img("skor_mascot.svg", Modifier.offset((-18.4).dp, (-4).dp).size(194.8.dp, 213.dp))
            }
        }
        Row(Modifier.offset(17.dp, 2.dp), verticalAlignment = Alignment.Top) {
            Text("${b.total}", style = ts(68f, FontWeight.ExtraBold, C.Primary700, 82f))
            Text("%", style = ts(26f, FontWeight.ExtraBold, C.Primary700, 39f), modifier = Modifier.padding(top = 39.dp))
        }
        Text("Skor Ketangguhan", style = ts(38f, FontWeight.Bold, Color.White, 33f), modifier = Modifier.offset(17.dp, 81.dp).width(264.dp))
    }
    Spacer(Modifier.height(16.dp))
    Text("Rangkuman Saya", style = ts(22f, FontWeight.Bold, C.Primary1000, 33f))
    Spacer(Modifier.height(11.dp))
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SkorItem("tile_key.svg", "Perlindungan Kata Sandi & OTP", b.otp)
        SkorItem("tile_apk2.svg", "Ketahanan APK Berbahaya", b.apk)
        SkorItem("tile_link.svg", "Ketahanan Tautan Berbahaya", b.link)
        SkorItem("tile_phone.svg", "Ketahanan Telepon Penipu", b.phone)
    }
}

@Composable
private fun SkorItem(icon: String, title: String, value: Int) {
    val shape = RoundedCornerShape(12.dp)
    val progress = remember { Animatable(0f) }
    LaunchedEffect(value) { progress.animateTo(value / 100f, tween(800)) }
    Column(
        Modifier.fillMaxWidth().background(C.Lavender, shape).border(1.5.dp, C.Secondary500, shape)
            .padding(start = 19.dp, end = 19.dp, top = 13.dp, bottom = 16.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Img(icon, Modifier.size(47.115.dp))
            Text(title, style = ts(16f, FontWeight.Bold, C.Neutral1000, 19f), modifier = Modifier.padding(start = 14.dp).weight(1f))
            Text("$value", style = ts(22f, FontWeight.Bold, C.Primary1000, 33f), modifier = Modifier.padding(start = 8.dp))
        }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(6.716.dp).clip(RoundedCornerShape(3.358.dp)).background(C.Secondary500)) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(progress.value).clip(RoundedCornerShape(3.358.dp)).background(C.Primary500))
        }
    }
}

private val DAYS = listOf("Sab", "Min", "Sen", "Sel", "Rab", "Kam", "Jum")
private val ActiveBrush = Brush.verticalGradient(listOf(C.Primary500, C.Secondary700))

@Composable
private fun PerkembanganTab(state: BerdayaState) {
    val cal = state.calendar
    Spacer(Modifier.height(16.dp))
    Box(
        Modifier.padding(start = 1.5.dp).fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(4.dp), spotColor = Color(0x4D585C5F))
            .background(Color.White, RoundedCornerShape(4.dp))
            .padding(start = 19.dp, end = 19.dp, top = 9.dp, bottom = 14.dp),
    ) {
        Column {
            Text(cal.monthLabel, style = ts(20.081f, FontWeight.Bold, C.Primary1000, 30.121f))
            Spacer(Modifier.height(12.dp))
            val rows = (cal.offset + cal.daysInMonth + 6) / 7
            Column(verticalArrangement = Arrangement.spacedBy(5.6.dp)) {
                for (r in 0 until rows) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        for (c in 0 until 7) {
                            val day = r * 7 + c - cal.offset + 1
                            if (day < 1 || day > cal.daysInMonth) {
                                Spacer(Modifier.size(35.6.dp))
                            } else {
                                val active = day in cal.activeDays
                                Box(
                                    Modifier.size(35.6.dp).clip(CircleShape)
                                        .then(if (active) Modifier.background(ActiveBrush) else Modifier.background(C.Secondary500))
                                        .semantics { contentDescription = "Tanggal $day, ${if (active) "aktif" else "tidak aktif"}" },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("$day", style = ts(11f, if (day == cal.today) FontWeight.ExtraBold else FontWeight.SemiBold, Color.White, 12f), textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                DAYS.forEach { d ->
                    Text(d, style = ts(12.568f, FontWeight.SemiBold, C.Primary500, 18.852f), textAlign = TextAlign.Center, modifier = Modifier.width(35.6.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Img("dot_active.svg", Modifier.size(16.dp))
                Text("Aktif Harian", style = ts(11f, FontWeight.SemiBold, C.Secondary1000, 12f), modifier = Modifier.padding(start = 5.dp))
                Spacer(Modifier.width(48.dp))
                Img("dot_inactive.svg", Modifier.size(16.dp))
                Text("Tidak Aktif", style = ts(11f, FontWeight.SemiBold, C.Secondary1000, 12f), modifier = Modifier.padding(start = 5.dp))
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    Text("Pencapaian Bulan Ini", style = ts(22f, FontWeight.Bold, C.Primary1000, 33f))
    Spacer(Modifier.height(19.dp))
    val diff = state.breakdown.total - state.baseTotal
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Capai(
            { IconTile("ic_trend.svg", 20.6.dp, 11.9.dp) },
            when {
                diff > 0 -> "Skor naik $diff poin"
                diff < 0 -> "Skor turun ${-diff} poin"
                else -> "Skor tetap"
            },
            "Dari ${state.baseTotal} ke ${state.breakdown.total} bulan ini",
        )
        Capai(
            { Img("tile_grad.svg", Modifier.size(47.115.dp)) },
            "${state.simsThisMonth} simulasi diselesaikan",
            "${state.scenariosThisMonth} skenario penipuan",
        )
        Capai(
            { IconTile("ic_fire.svg", 18.4.dp, 18.6.dp) },
            "Streak ${state.streak} Hari berturut-turut",
            if (state.streak > 0) "Terus semangat belajar!" else "Ayo mulai latihan hari ini!",
        )
    }
}

@Composable
private fun Capai(icon: @Composable () -> Unit, title: String, sub: String) {
    Card(Modifier.fillMaxWidth().heightIn(min = 77.dp), bg = Color(0x33ABF3FE), radius = 13.dp, border = C.Primary500) {
        Row(
            Modifier.fillMaxSize().padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            icon()
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = ts(16f, FontWeight.Bold, C.Secondary1000, 20f))
                Text(sub, style = ts(12f, FontWeight.SemiBold, C.Secondary700, 15f))
            }
        }
    }
}

