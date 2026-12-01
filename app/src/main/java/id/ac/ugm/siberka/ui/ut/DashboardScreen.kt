package id.ac.ugm.siberka.ui.ut

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ugm.siberka.ui.components.StatusBarIcons
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts

private enum class DashTab(val label: String) {
    SETUP("Uji Coba"),
    SUMMARY("Ringkasan"),
    HEATMAP("Heatmap"),
    SESSIONS("Sesi & Ekspor"),
}

/**
 * Dashboard Analitik Usability Testing Siberka (Layar Awal Developer).
 */
@Composable
fun DashboardScreen(vm: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory)) {
    val data by vm.data.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var activeTabIdx by rememberSaveable { mutableIntStateOf(0) }
    var hasNotifPerm by remember { mutableStateOf(vm.notif.hasNotificationPermission()) }

    StatusBarIcons(light = true)
    Column(Modifier.fillMaxSize().background(C.SheetBg)) {
        // Header Dashboard
        Row(
            Modifier.fillMaxWidth().background(C.Primary500).statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("Siberka UT Analytics", style = ts(18f, FontWeight.Bold, Color.White, 24f))
                Text(
                    "Lab Usability Testing Offline · ${data.sessions.size} Responden",
                    style = ts(11.5f, FontWeight.Medium, C.Secondary100, 15f),
                )
            }
            Box(
                Modifier.clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text("v2.0 UT", style = ts(11f, FontWeight.Bold, Color.White, 14f))
            }
        }

        // Konten Scroll per Tab
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
            when (DashTab.entries[activeTabIdx]) {
                DashTab.SETUP -> DashboardSetupTab(
                    data = data,
                    hasNotifPermission = hasNotifPerm,
                    onPermissionResult = { hasNotifPerm = vm.notif.hasNotificationPermission() },
                    onSaveConfig = { vm.saveConfig(it) },
                    onStartSession = { id, tag, notes -> vm.startTesting(id, tag, notes) },
                    onOpenNormalPreview = { vm.controller.openNormalPreview() },
                )
                DashTab.SUMMARY -> DashboardSummaryTab(data = data)
                DashTab.HEATMAP -> DashboardHeatmapTab(data = data)
                DashTab.SESSIONS -> DashboardSessionsTab(
                    data = data,
                    onExportJson = { vm.exportJson(context) },
                    onExportCsv = { vm.exportCsv(context) },
                )
            }
        }

        // Bottom Navigation 4 Tab Dashboard
        Row(
            Modifier.fillMaxWidth().background(Color.White)
                .border(1.dp, C.Neutral200)
                .navigationBarsPadding()
                .height(62.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            DashTab.entries.forEachIndexed { idx, tab ->
                val on = idx == activeTabIdx
                Box(
                    Modifier.weight(1f).height(46.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (on) C.Primary500 else Color.Transparent)
                        .clickable(role = Role.Tab) { activeTabIdx = idx },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        tab.label,
                        style = ts(11.5f, if (on) FontWeight.Bold else FontWeight.SemiBold, if (on) Color.White else C.Neutral700, 15f),
                    )
                }
            }
        }
    }
}
