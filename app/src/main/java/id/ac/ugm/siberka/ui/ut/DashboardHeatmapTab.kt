package id.ac.ugm.siberka.ui.ut

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.ugm.siberka.domain.UtCatalog
import id.ac.ugm.siberka.domain.UtEventType
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts
import id.ac.ugm.siberka.ut.ScreenSnapshotter
import java.util.Locale

/**
 * Tab 3 Dashboard: Visualisasi Click Heatmap ringan di atas thumbnail layar WebP asli,
 * lengkap dengan penanda Hit (hijau), Misclick/Dead-click (merah X), Rage Click (oranye),
 * dan indikator kedalaman Scroll di sisi kanan.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardHeatmapTab(data: DashboardData) {
    val context = LocalContext.current
    val allTags = remember(data.sessions) { data.sessions.map { it.iterationTag }.distinct().sorted() }
    var selectedTag by remember { mutableStateOf("Semua") }
    var selectedMission by remember { mutableStateOf("Semua") }
    var showHeat by remember { mutableStateOf(true) }
    var showDots by remember { mutableStateOf(true) }
    var onlyMisclicks by remember { mutableStateOf(false) }

    val matchingSessionIds = remember(data.sessions, selectedTag) {
        data.sessions.filter { selectedTag == "Semua" || it.iterationTag == selectedTag }.map { it.id }.toSet()
    }
    val scopedEvents = remember(data.events, matchingSessionIds, selectedMission) {
        data.events.filter { e ->
            e.sessionId in matchingSessionIds &&
                (selectedMission == "Semua" || e.missionId == selectedMission)
        }
    }

    val screens = remember(scopedEvents) {
        scopedEvents
            .groupBy { it.screenKey }
            .entries
            .sortedByDescending { entry -> entry.value.count { it.eventType == UtEventType.TAP } }
            .map { it.key }
    }
    var selectedScreen by remember(screens) { mutableStateOf(screens.firstOrNull().orEmpty()) }
    if (selectedScreen.isEmpty() && screens.isNotEmpty()) {
        selectedScreen = screens.first()
    }

    val screenEvents = remember(scopedEvents, selectedScreen) {
        scopedEvents.filter { it.screenKey == selectedScreen }
    }
    val tapEvents = remember(screenEvents, onlyMisclicks) {
        screenEvents.filter { it.eventType == UtEventType.TAP && (!onlyMisclicks || it.isMisclick) }
    }
    val allTapsOnScreen = remember(screenEvents) { screenEvents.filter { it.eventType == UtEventType.TAP } }
    val misclicksOnScreen = remember(allTapsOnScreen) { allTapsOnScreen.count { it.isMisclick } }
    val rageOnScreen = remember(allTapsOnScreen) { allTapsOnScreen.count { it.isRageClick } }
    val maxScrollDepth = remember(screenEvents) { screenEvents.maxOfOrNull { it.scrollDepthPct } ?: 0f }

    val snapshotBitmap = remember(selectedScreen) {
        if (selectedScreen.isBlank()) null
        else {
            val file = ScreenSnapshotter.snapshotFile(context, selectedScreen)
            if (file.exists()) runCatching { BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() }.getOrNull()
            else null
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DashCard {
            Text("Filter Heatmap & Layar", style = ts(14f, FontWeight.Bold, C.Primary1000, 19f))
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PresetChip("Semua Iterasi", selectedTag == "Semua") { selectedTag = "Semua" }
                allTags.forEach { t -> PresetChip(t, selectedTag == t) { selectedTag = t } }
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PresetChip("Semua Misi", selectedMission == "Semua") { selectedMission = "Semua" }
                UtCatalog.MISSIONS.forEach { m ->
                    PresetChip(m.id, selectedMission == m.id) { selectedMission = m.id }
                }
            }
            if (screens.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("Pilih Layar (${screens.size}):", style = ts(11.5f, FontWeight.Bold, C.Neutral700, 15f))
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    screens.forEach { sc ->
                        val tapCount = scopedEvents.count { it.screenKey == sc && it.eventType == UtEventType.TAP }
                        PresetChip("$sc ($tapCount)", selectedScreen == sc) { selectedScreen = sc }
                    }
                }
            }
        }

        if (screens.isEmpty()) {
            DashCard {
                Text("Belum ada rekaman klik pada filter ini.", style = ts(14f, FontWeight.Bold, C.Neutral800, 20f))
                Spacer(Modifier.height(4.dp))
                Text(
                    "Jalankan minimal 1 misi Usability Testing untuk melihat Heatmap klik, misclick, rage click, dan kedalaman scroll.",
                    style = ts(12.5f, FontWeight.Medium, C.Neutral700, 18f),
                )
            }
            return
        }

        // Layer Toggles
        DashCard {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PresetChip("Heat Blobs", showHeat) { showHeat = !showHeat }
                PresetChip("Titik Klik", showDots) { showDots = !showDots }
                PresetChip("Hanya Misclick", onlyMisclicks) { onlyMisclicks = !onlyMisclicks }
            }
            Spacer(Modifier.height(10.dp))

            // Pratinjau Layar + Canvas Heatmap (360:800) + Bar Kedalaman Scroll
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.width(248.dp)
                        .aspectRatio(360f / 800f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1F1C2E))
                        .border(2.dp, C.Primary500, RoundedCornerShape(16.dp)),
                ) {
                    if (snapshotBitmap != null) {
                        Image(
                            bitmap = snapshotBitmap,
                            contentDescription = "Snapshot $selectedScreen",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.FillBounds,
                        )
                    } else {
                        Column(
                            Modifier.fillMaxSize().padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(selectedScreen, style = ts(14f, FontWeight.Bold, Color.White, 20f), textAlign = TextAlign.Center)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Snapshot layar akan tertangkap otomatis saat layar dibuka di sesi UT.",
                                style = ts(11f, FontWeight.Medium, Color.White.copy(alpha = 0.7f), 15f),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    // Overlay Heatmap & Tap Markers
                    Canvas(Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        if (showHeat) {
                            tapEvents.forEach { ev ->
                                val cx = ev.xNorm * w
                                val cy = ev.yNorm * h
                                val radius = w * 0.14f
                                val centerColor = if (ev.isMisclick) Color(0x88FF1E38) else Color(0x77FF9800)
                                val midColor = if (ev.isMisclick) Color(0x44FF5722) else Color(0x38FFEB3B)
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(centerColor, midColor, Color.Transparent),
                                        center = Offset(cx, cy),
                                        radius = radius,
                                    ),
                                    radius = radius,
                                    center = Offset(cx, cy),
                                )
                            }
                        }
                        if (showDots) {
                            tapEvents.forEach { ev ->
                                val cx = ev.xNorm * w
                                val cy = ev.yNorm * h
                                if (ev.isRageClick) {
                                    drawCircle(
                                        color = Color(0xFFFF6D00),
                                        radius = 16f,
                                        center = Offset(cx, cy),
                                        style = Stroke(width = 3f),
                                    )
                                }
                                if (ev.isMisclick) {
                                    // Tanda X merah untuk misclick / dead-click
                                    val s = 8f
                                    drawCircle(Color.White.copy(alpha = 0.85f), radius = 11f, center = Offset(cx, cy))
                                    drawLine(C.Red200, Offset(cx - s, cy - s), Offset(cx + s, cy + s), strokeWidth = 3.5f)
                                    drawLine(C.Red200, Offset(cx + s, cy - s), Offset(cx - s, cy + s), strokeWidth = 3.5f)
                                } else {
                                    // Titik hijau untuk tap interaktif valid
                                    drawCircle(Color.White, radius = 8f, center = Offset(cx, cy))
                                    drawCircle(C.Green500, radius = 5.5f, center = Offset(cx, cy))
                                }
                            }
                        }
                    }
                }

                // Indikator Kedalaman Scroll di kanan bingkai HP
                Spacer(Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Scroll", style = ts(10.5f, FontWeight.Bold, C.Primary800, 14f))
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier.width(14.dp).height(220.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(C.Lavender)
                            .border(1.dp, C.Primary200, RoundedCornerShape(7.dp)),
                    ) {
                        val frac = (maxScrollDepth / 100f).coerceIn(0.05f, 1f)
                        Box(
                            Modifier.fillMaxWidth().height((220f * frac).dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(C.Secondary700),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("${String.format(Locale.US, "%.0f", maxScrollDepth)}%", style = ts(11f, FontWeight.Bold, C.Primary700, 14f))
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Text("● Hijau = Hit", style = ts(11f, FontWeight.Bold, Color(0xFF15803D), 14f))
                Text("✕ Merah = Misclick", style = ts(11f, FontWeight.Bold, C.Red200, 14f))
                Text("◎ Oranye = Rage", style = ts(11f, FontWeight.Bold, Color(0xFFEA580C), 14f))
            }
        }

        // Statistik Layar Terpilih + Target Terbanyak
        DashCard {
            val rate = if (allTapsOnScreen.isEmpty()) 0f else (misclicksOnScreen.toFloat() / allTapsOnScreen.size) * 100f
            Text("Statistik Layar: $selectedScreen", style = ts(14f, FontWeight.Bold, C.Primary1000, 19f))
            Spacer(Modifier.height(6.dp))
            Text(
                "Total Tap: ${allTapsOnScreen.size} · Misclick: $misclicksOnScreen (${String.format(Locale.US, "%.0f", rate)}%) · Rage Click: $rageOnScreen · Max Scroll: ${String.format(Locale.US, "%.0f", maxScrollDepth)}%",
                style = ts(12f, FontWeight.SemiBold, C.Neutral800, 17f),
            )
            val targets = remember(allTapsOnScreen) {
                allTapsOnScreen.groupingBy { it.targetTag ?: (it.detail ?: "area_kosong") }.eachCount()
                    .entries.sortedByDescending { it.value }.take(6)
            }
            if (targets.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("Target & Area Paling Sering Diketuk:", style = ts(12f, FontWeight.Bold, C.Primary800, 16f))
                targets.forEach { (tag, cnt) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("• $tag", style = ts(12f, FontWeight.Medium, C.Neutral800, 16f))
                        Text("${cnt}x", style = ts(12f, FontWeight.Bold, C.Primary700, 16f))
                    }
                }
            }
        }
    }
}
