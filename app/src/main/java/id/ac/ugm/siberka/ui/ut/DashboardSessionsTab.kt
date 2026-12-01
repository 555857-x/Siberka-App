package id.ac.ugm.siberka.ui.ut

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.ac.ugm.siberka.domain.UtAnalyticsCalculator
import id.ac.ugm.siberka.domain.UtMissionRecord
import id.ac.ugm.siberka.domain.UtMissionStatus
import id.ac.ugm.siberka.domain.UtSessionRecord
import id.ac.ugm.siberka.domain.UtSessionStatus
import id.ac.ugm.siberka.domain.UtSimDecision
import id.ac.ugm.siberka.ui.components.PrimaryButton
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Tab 4 Dashboard: Daftar seluruh sesi responden, tampilan detail linimasa & jalur layar per misi,
 * serta ekspor JSON (lengkap) & CSV (siap Excel/Sheets) lewat Share Sheet.
 */
@Composable
fun DashboardSessionsTab(
    data: DashboardData,
    onExportJson: () -> Unit,
    onExportCsv: () -> Unit,
) {
    var selectedSessionId by remember { mutableStateOf<String?>(null) }
    val selectedSession = remember(selectedSessionId, data.sessions) {
        data.sessions.firstOrNull { it.id == selectedSessionId }
    }

    if (selectedSession != null) {
        val runs = remember(selectedSession.id, data.missions) {
            data.missions.filter { it.sessionId == selectedSession.id }.sortedBy { it.orderIndex }
        }
        SessionDetailView(
            session = selectedSession,
            missions = runs,
            onBack = { selectedSessionId = null },
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Kartu Ekspor Portabel
        DashCard {
            Text("Ekspor Data Analitik (Offline)", style = ts(14.5f, FontWeight.Bold, C.Primary1000, 20f))
            Spacer(Modifier.height(4.dp))
            Text(
                "${data.sessions.size} sesi · ${data.missions.size} misi · ${data.events.size} event interaksi tersimpan lokal.",
                style = ts(12f, FontWeight.Medium, C.Neutral700, 16f),
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryButton(
                    label = "Ekspor JSON",
                    onClick = onExportJson,
                    modifier = Modifier.weight(1f),
                    enabled = data.sessions.isNotEmpty(),
                    color = C.Primary500,
                    height = 44.dp,
                )
                PrimaryButton(
                    label = "Ekspor CSV",
                    onClick = onExportCsv,
                    modifier = Modifier.weight(1f),
                    enabled = data.sessions.isNotEmpty(),
                    color = C.Secondary800,
                    height = 44.dp,
                )
            }
        }

        if (data.sessions.isEmpty()) {
            DashCard {
                Text("Belum ada sesi terekam.", style = ts(14f, FontWeight.Bold, C.Neutral800, 20f))
                Spacer(Modifier.height(4.dp))
                Text(
                    "Semua sesi yang dimulai (termasuk yang diakhiri lewat notifikasi) akan muncul otomatis di sini.",
                    style = ts(12.5f, FontWeight.Medium, C.Neutral700, 18f),
                )
            }
            return
        }

        data.sessions.forEach { s ->
            val runs = data.missions.filter { it.sessionId == s.id }
            val completed = runs.count { it.isCompleted }
            val tcr = if (runs.isEmpty()) 0f else (completed.toFloat() / runs.size) * 100f
            val dateStr = remember(s.startedAt) {
                SimpleDateFormat("dd MMM HH:mm", Locale("id", "ID")).format(Date(s.startedAt))
            }
            val durStr = s.endedAt?.let {
                val sec = ((it - s.startedAt) / 1000L).coerceAtLeast(0L)
                "${sec / 60}m ${sec % 60}d"
            } ?: "berjalan"

            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(1.dp, C.Neutral200, RoundedCornerShape(14.dp))
                    .clickable(role = Role.Button) { selectedSessionId = s.id }
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${s.respondentId} · ${s.iterationTag}", style = ts(15f, FontWeight.Bold, C.Primary1000, 20f))
                    StatusPill(
                        text = when (s.status) {
                            UtSessionStatus.COMPLETED -> "Selesai"
                            UtSessionStatus.ABORTED -> "Diakhiri Notif"
                            UtSessionStatus.IN_PROGRESS -> "Berjalan"
                        },
                        color = when (s.status) {
                            UtSessionStatus.COMPLETED -> C.Green500
                            UtSessionStatus.ABORTED -> Color(0xFFD97706)
                            UtSessionStatus.IN_PROGRESS -> C.Blue500
                        },
                    )
                }
                Text(
                    "${s.personaLabel.ifBlank { "Tanpa screener" }} · ${s.ageGroup.ifBlank { "-" }}",
                    style = ts(12f, FontWeight.SemiBold, C.Neutral800, 16f),
                )
                Text(
                    "TCR ${String.format(Locale.US, "%.0f", tcr)}% ($completed/${runs.size}) · SUS ${s.susScore?.let { String.format(Locale.US, "%.1f", it) } ?: "—"} · Durasi $durStr · $dateStr",
                    style = ts(11.5f, FontWeight.Medium, C.Neutral700, 16f),
                )
            }
        }
    }
}

@Composable
private fun SessionDetailView(
    session: UtSessionRecord,
    missions: List<UtMissionRecord>,
    onBack: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PrimaryButton(
            label = "← Kembali ke Daftar Sesi",
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            color = C.Lavender,
            textColor = C.Primary800,
            height = 42.dp,
        )

        DashCard {
            Text("${session.respondentId} · ${session.iterationTag}", style = ts(18f, FontWeight.Bold, C.Primary1000, 24f))
            Spacer(Modifier.height(6.dp))
            DetailLine("Status", session.status.name)
            DetailLine("Usia", session.ageGroup.ifBlank { "-" })
            DetailLine("Persona", session.personaLabel.ifBlank { "-" })
            DetailLine("Pengalaman Penipuan", session.scamExperience.ifBlank { "-" })
            DetailLine(
                "Skor SUS",
                session.susScore?.let { "${String.format(Locale.US, "%.1f", it)} (${UtAnalyticsCalculator.susGrade(it)})" } ?: "-",
            )
            if (session.scaleEase != null) {
                DetailLine(
                    "Skala 1–10",
                    "Mudah:${session.scaleEase} · Jelas:${session.scaleReadability} · Manfaat:${session.scaleHelpfulness} · Percaya:${session.scaleTrust} · NPS:${session.npsScore}",
                )
            }
            if (session.openFeedback.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text("Saran Responden:", style = ts(11.5f, FontWeight.Bold, C.Primary700, 15f))
                Text("“${session.openFeedback}”", style = ts(12.5f, FontWeight.Medium, C.Neutral800, 18f))
            }
            if (session.notes.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                DetailLine("Catatan Fasilitator", session.notes)
            }
        }

        missions.forEach { m ->
            DashCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Misi ${m.missionId}", style = ts(14.5f, FontWeight.Bold, C.Primary1000, 19f))
                    StatusPill(
                        text = when (m.status) {
                            UtMissionStatus.DIRECT_SUCCESS -> "Direct Success"
                            UtMissionStatus.INDIRECT_SUCCESS -> "Indirect"
                            UtMissionStatus.GIVE_UP -> "Give-up"
                            else -> m.status.name
                        },
                        color = when (m.status) {
                            UtMissionStatus.DIRECT_SUCCESS -> C.Green500
                            UtMissionStatus.INDIRECT_SUCCESS -> Color(0xFFD97706)
                            else -> C.Red200
                        },
                    )
                }
                Spacer(Modifier.height(6.dp))
                val goalSec = m.timeToGoalMs?.let { String.format(Locale.US, "%.1f", it / 1000f) } ?: "-"
                val hesSec = m.hesitationMs?.let { String.format(Locale.US, "%.1f", it / 1000f) } ?: "-"
                DetailLine("Waktu ke Tujuan / Hesitasi", "${goalSec}s / ${hesSec}s")
                DetailLine(
                    "Klik & Misclick",
                    "${m.totalTaps} tap · ${m.deadClickCount} dead (${String.format(Locale.US, "%.0f", m.misclickRatePct)}%) · ${m.wrongNavCount} off-path · ${m.rageClickCount} rage",
                )
                DetailLine(
                    "Scroll & Backtrack",
                    "${m.scrollCount}x scroll · ${m.scrollReversalCount} balik arah · max ${String.format(Locale.US, "%.0f", m.maxScrollDepthPct)}% · ${m.backtrackCount} backtrack",
                )
                if (m.simDecision != UtSimDecision.NONE) {
                    DetailLine(
                        "Keputusan Simulasi",
                        if (m.simDecision == UtSimDecision.SAFE) "AMAN (Berhasil)" else "BERISIKO (Gagal)",
                    )
                }
                if (m.sosChoice.isNotBlank()) DetailLine("Pilihan SOS", m.sosChoice)
                m.seqScore?.let { DetailLine("SEQ (1–7)", "$it / 7") }
                if (m.followUpAnswer.isNotBlank()) {
                    val compTag = m.comprehensionCorrect?.let { if (it) " [BENAR]" else " [SALAH]" }.orEmpty()
                    DetailLine("Follow-up 1", "${m.followUpAnswer}$compTag")
                }
                if (m.followUpAnswer2.isNotBlank()) DetailLine("Follow-up 2", m.followUpAnswer2)
                if (m.metaDetail.isNotBlank()) DetailLine("Detail", m.metaDetail)

                if (m.screenPath.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text("Jalur Layar & Dwell Time:", style = ts(11.5f, FontWeight.Bold, C.Primary800, 15f))
                    val pathText = m.screenPath.joinToString(" → ") { v ->
                        "${v.screenKey} (${String.format(Locale.US, "%.1f", v.dwellMs / 1000f)}s)"
                    }
                    Text(pathText, style = ts(11f, FontWeight.Medium, C.Neutral700, 16f))
                }
            }
        }
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Box(
        Modifier.clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 9.dp, vertical = 3.dp),
    ) {
        Text(text, style = ts(11f, FontWeight.Bold, color, 14f))
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 1.5.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("$label: ", style = ts(11.5f, FontWeight.Bold, C.Neutral700, 16f))
        Text(value, style = ts(11.5f, FontWeight.SemiBold, C.Neutral1000, 16f), modifier = Modifier.weight(1f))
    }
}
