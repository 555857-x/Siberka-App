package id.ac.ugm.siberka.ui.ut

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.ac.ugm.siberka.domain.UtCatalog
import id.ac.ugm.siberka.domain.UtTestConfig
import id.ac.ugm.siberka.ui.components.InputField
import id.ac.ugm.siberka.ui.components.PrimaryButton
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts

/**
 * Tab 1 Dashboard: Toggles blok/misi UT sebelum Start, tombol Start -> pop-up ID & Tag -> Mulai!
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardSetupTab(
    data: DashboardData,
    hasNotifPermission: Boolean,
    onPermissionResult: () -> Unit,
    onSaveConfig: (UtTestConfig) -> Unit,
    onStartSession: (respondentId: String, iterationTag: String, notes: String) -> Unit,
    onOpenNormalPreview: () -> Unit,
) {
    val cfg = data.config
    var showStartPopup by remember { mutableStateOf(false) }

    val defaultId = remember(data.sessions.size) { "R${data.sessions.size + 1}" }
    val lastIterTag = remember(data.sessions) {
        data.sessions.firstOrNull()?.iterationTag?.ifBlank { "Iterasi 1" } ?: "Iterasi 1"
    }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        onPermissionResult()
    }

    if (showStartPopup) {
        StartSessionPopup(
            defaultRespondentId = defaultId,
            defaultIterationTag = lastIterTag,
            onDismiss = { showStartPopup = false },
            onConfirmStart = { id, tag, notes ->
                showStartPopup = false
                onStartSession(id, tag, notes)
            },
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Status Notifikasi Kontrol (Android 13+)
        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Column(
                Modifier.fillMaxWidth().background(Color(0xFFFFF7ED), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Izin Notifikasi Diperlukan (Android 13+)", style = ts(13.5f, FontWeight.Bold, Color(0xFF92400E), 18f))
                Text(
                    "Aktifkan notifikasi agar fasilitator bisa mengakhiri sesi atau melewati misi dari panel notifikasi kapan saja.",
                    style = ts(12f, FontWeight.Medium, Color(0xFF78350F), 17f),
                )
                PrimaryButton(
                    label = "Izinkan Notifikasi Kontrol",
                    onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFFD97706),
                    height = 42.dp,
                )
            }
        }

        // Kartu Ringkas + Preset + Toggles SEBELUM Start
        DashCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Konfigurasi Blok Uji Coba", style = ts(15.5f, FontWeight.Bold, C.Primary1000, 21f))
                    Text(
                        "${cfg.enabledMissionIds.size} dari 10 misi aktif · 100% offline",
                        style = ts(12f, FontWeight.Medium, C.Neutral700, 16f),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PresetChip("Semua (Full)") { onSaveConfig(UtTestConfig()) }
                PresetChip("Simulasi Saja") {
                    onSaveConfig(cfg.copy(enabledMissionIds = setOf("M2", "M3", "M9", "M10")))
                }
                PresetChip("Kawal Saja") {
                    onSaveConfig(cfg.copy(enabledMissionIds = setOf("M5", "M6", "M7", "M8")))
                }
                PresetChip("Ringkas (Tanpa Skala 1–10)") {
                    onSaveConfig(cfg.copy(includeScales = false, includeOpenQuestion = false))
                }
            }
            Spacer(Modifier.height(12.dp))
            ToggleRow("Blok 0 · Welcome Screen", cfg.includeWelcome) { onSaveConfig(cfg.copy(includeWelcome = it)) }
            ToggleRow("Blok 1 · Screener 3 Pertanyaan Persona", cfg.includeScreener) { onSaveConfig(cfg.copy(includeScreener = it)) }
            ToggleRow("SEQ (1–7) & Follow-up Pasca Misi", cfg.includeSeqAndFollowUp) { onSaveConfig(cfg.copy(includeSeqAndFollowUp = it)) }
            ToggleRow("Blok 3 · Kuesioner SUS (10 Item)", cfg.includeSus) { onSaveConfig(cfg.copy(includeSus = it)) }
            ToggleRow("Blok 4 · Skala 1–10 & NPS (5 Item)", cfg.includeScales) { onSaveConfig(cfg.copy(includeScales = it)) }
            ToggleRow("Blok 5 · Pertanyaan Terbuka (Opsional)", cfg.includeOpenQuestion) { onSaveConfig(cfg.copy(includeOpenQuestion = it)) }
            ToggleRow("Blok 6 · Layar Terima Kasih", cfg.includeThankYou) { onSaveConfig(cfg.copy(includeThankYou = it)) }
        }

        // Toggle 10 Misi Individual
        DashCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Pilih Misi (Blok 2)", style = ts(15f, FontWeight.Bold, C.Primary1000, 20f))
                val allOn = cfg.enabledMissionIds.size == UtCatalog.MISSIONS.size
                Text(
                    if (allOn) "Hapus Semua" else "Pilih Semua",
                    style = ts(12f, FontWeight.Bold, C.Primary500, 16f),
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable(role = Role.Button) {
                        val next = if (allOn) emptySet() else UtCatalog.MISSIONS.map { it.id }.toSet()
                        onSaveConfig(cfg.copy(enabledMissionIds = next))
                    }.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            UtCatalog.MISSIONS.forEach { spec ->
                val checked = spec.id in cfg.enabledMissionIds
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            val next = if (checked) cfg.enabledMissionIds - spec.id else cfg.enabledMissionIds + spec.id
                            onSaveConfig(cfg.copy(enabledMissionIds = next))
                        }
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { on ->
                            val next = if (on) cfg.enabledMissionIds + spec.id else cfg.enabledMissionIds - spec.id
                            onSaveConfig(cfg.copy(enabledMissionIds = next))
                        },
                        colors = CheckboxDefaults.colors(checkedColor = C.Primary500),
                    )
                    Column(Modifier.weight(1f)) {
                        Text("${spec.id} · ${spec.title}", style = ts(13f, FontWeight.SemiBold, C.Neutral1000, 18f))
                        Text(
                            "${spec.category}${if (spec.simulation != null) " · Simulasi Keputusan + Audio" else ""}",
                            style = ts(11f, FontWeight.Medium, C.Neutral700, 14f),
                        )
                    }
                }
            }
        }

        // CTA Utama: START USABILITY TESTING
        PrimaryButton(
            label = "Start Usability Testing",
            onClick = { showStartPopup = true },
            modifier = Modifier.fillMaxWidth(),
            color = C.Primary500,
            height = 54.dp,
        )

        PrimaryButton(
            label = "Preview Aplikasi Siberka (Mode Normal)",
            onClick = onOpenNormalPreview,
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            textColor = C.Primary600,
            border = C.Primary200,
            height = 46.dp,
        )

        Text(
            "Tips: Saat sesi aktif, tarik bilah notifikasi untuk 'Lewati Misi' atau 'Akhiri & Simpan' kembali ke Dashboard.",
            style = ts(11.5f, FontWeight.Medium, C.Neutral700, 16f),
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StartSessionPopup(
    defaultRespondentId: String,
    defaultIterationTag: String,
    onDismiss: () -> Unit,
    onConfirmStart: (id: String, tag: String, notes: String) -> Unit,
) {
    var respondentId by remember { mutableStateOf(defaultRespondentId) }
    var iterationTag by remember { mutableStateOf(defaultIterationTag) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Mulai Sesi Usability Testing", style = ts(18f, FontWeight.Bold, C.Primary1000, 24f))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Isi ID & Tag (atau langsung tekan Mulai dengan nilai default):",
                    style = ts(12.5f, FontWeight.Medium, C.Neutral700, 17f),
                )
                Text("ID Responden", style = ts(12f, FontWeight.Bold, C.Primary800, 16f))
                InputField(
                    value = respondentId,
                    onValueChange = { respondentId = it },
                    placeholder = defaultRespondentId,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Tag Iterasi", style = ts(12f, FontWeight.Bold, C.Primary800, 16f))
                InputField(
                    value = iterationTag,
                    onValueChange = { iterationTag = it },
                    placeholder = "Iterasi 1",
                    modifier = Modifier.fillMaxWidth(),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Iterasi 1", "Iterasi 2", "Pilot").forEach { preset ->
                        PresetChip(preset, selected = iterationTag == preset) { iterationTag = preset }
                    }
                }
                Text("Catatan Fasilitator (Opsional)", style = ts(12f, FontWeight.Bold, C.Primary800, 16f))
                InputField(
                    value = notes,
                    onValueChange = { notes = it },
                    placeholder = "Misal: pakai kacamata baca...",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", style = ts(13.5f, FontWeight.SemiBold, C.Neutral700, 18f))
            }
        },
        confirmButton = {
            PrimaryButton(
                label = "Mulai Sekarang",
                onClick = {
                    onConfirmStart(
                        respondentId.ifBlank { defaultRespondentId },
                        iterationTag.ifBlank { defaultIterationTag },
                        notes,
                    )
                },
                color = C.Primary500,
                height = 42.dp,
            )
        },
    )
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = ts(13f, FontWeight.SemiBold, C.Neutral1000, 18f), modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = C.Primary500),
        )
    }
}

@Composable
fun PresetChip(label: String, selected: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(16.dp))
            .background(if (selected) C.Primary500 else C.Lavender)
            .border(1.dp, if (selected) C.Primary700 else C.Primary200, RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(label, style = ts(11.5f, FontWeight.Bold, if (selected) Color.White else C.Primary800, 15f))
    }
}

@Composable
fun DashCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier.fillMaxWidth()
            .background(Color.White, RoundedCornerShape(14.dp))
            .border(1.dp, C.Neutral200, RoundedCornerShape(14.dp))
            .padding(14.dp),
    ) {
        content()
    }
}
