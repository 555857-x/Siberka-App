package id.ac.ugm.siberka.ui.ut

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.ac.ugm.siberka.domain.UtAnalyticsCalculator
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts
import java.util.Locale

/**
 * Tab 2 Dashboard: Ringkasan KPI (TCR, SUS, SEQ, Misclick, Safe Decision, NPS),
 * grafik Direct/Indirect/Give-up, perbandingan Iterasi A -> B, dan rincian per misi M1-M10.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardSummaryTab(data: DashboardData) {
    val allTags = remember(data.sessions) { data.sessions.map { it.iterationTag }.distinct().sorted() }
    var selectedTag by remember { mutableStateOf("Semua") }
    var selectedPersona by remember { mutableStateOf("Semua") }

    val filteredSessions = remember(data.sessions, selectedTag, selectedPersona) {
        data.sessions.filter { s ->
            (selectedTag == "Semua" || s.iterationTag == selectedTag) &&
                (selectedPersona == "Semua" || s.personaKey == selectedPersona)
        }
    }
    val summary = remember(filteredSessions, data.missions) {
        UtAnalyticsCalculator.summarize(filteredSessions, data.missions)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Filter Iterasi & Persona
        DashCard {
            Text("Filter Analisis", style = ts(13.5f, FontWeight.Bold, C.Primary1000, 18f))
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PresetChip("Semua Iterasi", selectedTag == "Semua") { selectedTag = "Semua" }
                allTags.forEach { tag ->
                    PresetChip(tag, selectedTag == tag) { selectedTag = tag }
                }
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PresetChip("Semua Persona", selectedPersona == "Semua") { selectedPersona = "Semua" }
                PresetChip("Bu Sri", selectedPersona == "BU_SRI") { selectedPersona = "BU_SRI" }
                PresetChip("Pak Budi", selectedPersona == "PAK_BUDI") { selectedPersona = "PAK_BUDI" }
                PresetChip("Pak Bambang", selectedPersona == "PAK_BAMBANG") { selectedPersona = "PAK_BAMBANG" }
            }
        }

        if (summary.sessionCount == 0) {
            DashCard {
                Text("Belum ada data sesi yang cocok.", style = ts(14f, FontWeight.Bold, C.Neutral800, 20f))
                Spacer(Modifier.height(4.dp))
                Text(
                    "Mulai sesi Usability Testing di tab Uji Coba untuk mulai mengumpulkan metrik TCR, SUS, misclick, heatmap, dan jalur layar.",
                    style = ts(12.5f, FontWeight.Medium, C.Neutral700, 18f),
                )
            }
            return
        }

        // KPI Grid Utama (Target Proposal GEMASTIK)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiBox(
                modifier = Modifier.weight(1f),
                label = "TCR (Target ≥80%)",
                value = fmtPct(summary.tcrPct),
                sub = "${summary.directCount + summary.indirectCount}/${summary.totalMissionRuns} misi selesai",
                accent = if (summary.tcrPct >= 80f) C.Green500 else Color(0xFFD97706),
            )
            KpiBox(
                modifier = Modifier.weight(1f),
                label = "Skor SUS (Target ≥70)",
                value = summary.meanSus?.let { fmt1(it) } ?: "—",
                sub = summary.meanSus?.let { UtAnalyticsCalculator.susGrade(it) } ?: "Belum diisi",
                accent = if ((summary.meanSus ?: 0f) >= 70f) C.Green500 else C.Primary500,
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiBox(
                modifier = Modifier.weight(1f),
                label = "Misclick Rate",
                value = fmtPct(summary.meanMisclickRatePct),
                sub = "${summary.totalDeadClicks} dead · ${summary.totalWrongNavs} off-path · ${summary.totalRageClicks} rage",
                accent = if (summary.meanMisclickRatePct <= 15f) C.Green500 else C.Red200,
            )
            KpiBox(
                modifier = Modifier.weight(1f),
                label = "Keputusan Aman",
                value = summary.safeDecisionRatePct?.let { fmtPct(it) } ?: "—",
                sub = "${summary.safeDecisionCount} aman · ${summary.riskyDecisionCount} berisiko",
                accent = if ((summary.safeDecisionRatePct ?: 0f) >= 75f) C.Green500 else C.Red200,
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiBox(
                modifier = Modifier.weight(1f),
                label = "Waktu & Hesitasi",
                value = "${fmt1(summary.avgTimeOnTaskSec)} dtk",
                sub = "Hesitasi awal: ${fmt1(summary.avgHesitationSec)} dtk",
                accent = C.Blue500,
            )
            KpiBox(
                modifier = Modifier.weight(1f),
                label = "SEQ & NPS",
                value = summary.meanSeq?.let { "${fmt1(it)} / 7" } ?: "—",
                sub = "NPS: ${summary.npsNetScore?.let { fmtSigned(it) } ?: "—"} · ${summary.sessionCount} sesi",
                accent = C.Primary600,
            )
        }

        // Stacked Bar Direct / Indirect / Give-Up
        DashCard {
            Text("Distribusi Penyelesaian Misi (Maze-Style)", style = ts(14f, FontWeight.Bold, C.Primary1000, 19f))
            Spacer(Modifier.height(10.dp))
            val total = summary.totalMissionRuns.coerceAtLeast(1).toFloat()
            val wDirect = summary.directCount / total
            val wIndirect = summary.indirectCount / total
            val wGiveUp = summary.giveUpCount / total
            Row(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(8.dp)).background(C.Neutral200)) {
                if (wDirect > 0f) Box(Modifier.weight(wDirect).fillMaxHeight().background(C.Green500))
                if (wIndirect > 0f) Box(Modifier.weight(wIndirect).fillMaxHeight().background(Color(0xFFF59E0B)))
                if (wGiveUp > 0f) Box(Modifier.weight(wGiveUp).fillMaxHeight().background(C.Red200))
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Direct: ${fmtPct(summary.directRatePct)}", style = ts(11.5f, FontWeight.Bold, Color(0xFF15803D), 15f))
                Text("Indirect: ${fmtPct(summary.indirectRatePct)}", style = ts(11.5f, FontWeight.Bold, Color(0xFFB45309), 15f))
                Text("Give-up: ${fmtPct(summary.giveUpRatePct)}", style = ts(11.5f, FontWeight.Bold, C.Red200, 15f))
            }
        }

        // Skala 1-10 Ringkas
        if (summary.avgScaleEase != null) {
            DashCard {
                Text("Rata-rata Skala 1–10 (Blok 4)", style = ts(14f, FontWeight.Bold, C.Primary1000, 19f))
                Spacer(Modifier.height(8.dp))
                ScaleMetricBar("Kemudahan Penggunaan", summary.avgScaleEase)
                ScaleMetricBar("Kejelasan Tulisan & Tampilan", summary.avgScaleReadability)
                ScaleMetricBar("Manfaat Latihan Simulasi", summary.avgScaleHelpfulness)
                ScaleMetricBar("Kepercayaan Fitur Perlindungan", summary.avgScaleTrust)
            }
        }

        // Perbandingan Iterasi Before -> After (jika >= 2 tag iterasi)
        if (allTags.size >= 2) {
            val comp = remember(allTags, data.sessions, data.missions) {
                UtAnalyticsCalculator.compareIterations(allTags.first(), allTags.last(), data.sessions, data.missions)
            }
            DashCard {
                Text("Bukti Iterasi: ${comp.baseTag} → ${comp.nextTag}", style = ts(14.5f, FontWeight.Bold, C.Primary1000, 20f))
                Spacer(Modifier.height(8.dp))
                DeltaLine("TCR", fmtPct(comp.base.tcrPct), fmtPct(comp.next.tcrPct), comp.tcrDelta, higherIsBetter = true, suffix = "%")
                if (comp.susDelta != null) {
                    DeltaLine("SUS", fmt1(comp.base.meanSus!!), fmt1(comp.next.meanSus!!), comp.susDelta, higherIsBetter = true, suffix = "")
                }
                DeltaLine("Misclick Rate", fmtPct(comp.base.meanMisclickRatePct), fmtPct(comp.next.meanMisclickRatePct), comp.misclickDelta, higherIsBetter = false, suffix = "%")
                if (comp.safeDecisionDelta != null) {
                    DeltaLine("Keputusan Aman", fmtPct(comp.base.safeDecisionRatePct!!), fmtPct(comp.next.safeDecisionRatePct!!), comp.safeDecisionDelta, higherIsBetter = true, suffix = "%")
                }
                DeltaLine("Rata-rata Waktu", "${fmt1(comp.base.avgTimeOnTaskSec)}s", "${fmt1(comp.next.avgTimeOnTaskSec)}s", comp.avgTimeDeltaSec, higherIsBetter = false, suffix = "s")
            }
        }

        // Rincian Per Misi
        DashCard {
            Text("Rincian Metrik per Misi", style = ts(14.5f, FontWeight.Bold, C.Primary1000, 20f))
            Spacer(Modifier.height(8.dp))
            summary.byMission.forEach { m ->
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 6.dp)
                        .background(C.SheetBg, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${m.missionId} · ${m.title}", style = ts(13f, FontWeight.Bold, C.Primary1000, 17f))
                        Text("TCR ${fmtPct(m.tcrPct)} (${m.attempts}x)", style = ts(12f, FontWeight.Bold, if (m.tcrPct >= 80f) Color(0xFF15803D) else Color(0xFFB45309), 16f))
                    }
                    Text(
                        "Direct ${m.directCount} · Indirect ${m.indirectCount} · Give-up ${m.giveUpCount} · Waktu ${fmt1(m.avgTimeSec)}s · Hesitasi ${fmt1(m.avgHesitationSec)}s",
                        style = ts(11f, FontWeight.Medium, C.Neutral700, 15f),
                    )
                    val extra = buildList {
                        add("Misclick ${fmtPct(m.avgMisclickPct)}")
                        if (m.totalRageClicks > 0) add("Rage ${m.totalRageClicks}x")
                        add("Scroll ${fmt1(m.avgScrollDepthPct)}%")
                        if (m.safeCount + m.riskyCount > 0) add("Aman ${m.safeCount} / Risiko ${m.riskyCount}")
                        m.avgSeq?.let { add("SEQ ${fmt1(it)}/7") }
                        m.comprehensionAccPct?.let { add("Paham Skor ${fmtPct(it)}") }
                    }.joinToString(" · ")
                    Text(extra, style = ts(11f, FontWeight.SemiBold, C.Primary700, 15f))
                }
            }
        }
    }
}

@Composable
private fun KpiBox(modifier: Modifier, label: String, value: String, sub: String, accent: Color) {
    DashCard(modifier) {
        Text(label, style = ts(11f, FontWeight.Bold, C.Neutral700, 14f))
        Spacer(Modifier.height(4.dp))
        Text(value, style = ts(22f, FontWeight.ExtraBold, accent, 27f))
        Spacer(Modifier.height(2.dp))
        Text(sub, style = ts(10.5f, FontWeight.Medium, C.Neutral700, 14f))
    }
}

@Composable
private fun ScaleMetricBar(label: String, value: Float?) {
    if (value == null) return
    Column(Modifier.padding(vertical = 4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = ts(12f, FontWeight.SemiBold, C.Neutral800, 16f))
            Text("${fmt1(value)} / 10", style = ts(12f, FontWeight.Bold, C.Primary700, 16f))
        }
        Spacer(Modifier.height(3.dp))
        Box(Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)).background(C.Lavender)) {
            Box(Modifier.fillMaxWidth((value / 10f).coerceIn(0f, 1f)).height(7.dp).clip(RoundedCornerShape(4.dp)).background(C.Primary500))
        }
    }
}

@Composable
private fun DeltaLine(label: String, before: String, after: String, delta: Float, higherIsBetter: Boolean, suffix: String) {
    val improved = if (higherIsBetter) delta >= 0f else delta <= 0f
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = ts(12f, FontWeight.SemiBold, C.Neutral800, 16f), modifier = Modifier.weight(1f))
        Text("$before → $after", style = ts(12f, FontWeight.Medium, C.Neutral700, 16f))
        Spacer(Modifier.padding(horizontal = 4.dp))
        Text(
            "${fmtSigned(delta)}$suffix",
            style = ts(12f, FontWeight.Bold, if (improved) Color(0xFF15803D) else C.Red200, 16f),
        )
    }
}

private fun fmt1(v: Float) = String.format(Locale.US, "%.1f", v)
private fun fmtPct(v: Float) = String.format(Locale.US, "%.0f%%", v)
private fun fmtSigned(v: Float) = String.format(Locale.US, "%+.1f", v)
