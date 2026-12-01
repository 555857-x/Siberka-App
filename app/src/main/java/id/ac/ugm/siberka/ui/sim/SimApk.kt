package id.ac.ugm.siberka.ui.sim

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ugm.siberka.domain.Outcome
import id.ac.ugm.siberka.domain.Scenario
import id.ac.ugm.siberka.ui.components.Img
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts
import id.ac.ugm.siberka.ui.ut.LocalUtHooks

private enum class ApkStep { CHAT, UNDUH, ABAIKAN, GAGAL, BERHASIL }

/** Skenario C - APK Undangan Pernikahan (FR-07). */
@Composable
fun SimApk(onResult: (Outcome) -> Unit, onExit: () -> Unit) {
    val ut = LocalUtHooks.current
    var step by rememberSaveable { mutableStateOf(ApkStep.CHAT) }
    val header = "Skenario C - APK Undangan Pernikahan"
    val ignore = { onResult(Outcome.BERHASIL); step = ApkStep.ABAIKAN }
    val finishSim = {
        if (ut.isUtMode && (step == ApkStep.GAGAL || step == ApkStep.BERHASIL)) {
            ut.onSimFinished(Scenario.APK)
        } else {
            onExit()
        }
    }

    LaunchedEffect(step) { ut.onScreenChanged("sim/apk:${step.name.lowercase()}") }

    // Menekan kembali saat chat terbuka = mengabaikan pesan (keputusan benar).
    BackHandler { if (step == ApkStep.CHAT) ignore() else finishSim() }

    when (step) {
        ApkStep.GAGAL -> ResultPage(false, header, SimTexts.APK_GAGAL, finishSim) { step = ApkStep.CHAT }
        ApkStep.BERHASIL -> ResultPage(true, header, SimTexts.APK_BERHASIL, finishSim) {}
        else -> SimLayer(
            bg = Color(0xFFE0FBEA), dim = step != ApkStep.CHAT, dimAlpha = 0.6f, lightIcons = true,
            overlay = {
                if (step == ApkStep.UNDUH) DecisionSheet(
                    ok = false, title = "Hati-Hati! Ini Penipuan",
                    body = "File APK dari orang asing bisa mencuri data dan uang Anda.",
                    tip = "Ingat: Undangan pernikahan asli tidak pernah berupa file .apk",
                    action = "Pelajari Lebih Lanjut", onAction = { step = ApkStep.GAGAL },
                )
                if (step == ApkStep.ABAIKAN) DecisionSheet(
                    ok = true, title = "Keputusan Tepat!",
                    body = "Anda tidak langsung mengunduh sembarang file dari nomor yang tidak dikenal.",
                    tip = "Ingat: Undangan pernikahan asli tidak pernah berupa file .apk",
                    action = "Lanjut", onAction = { step = ApkStep.BERHASIL },
                )
            },
        ) {
            val enabled = step == ApkStep.CHAT
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().background(Color(0xFF6B3A41)).statusBarsPadding().height(80.dp).padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        Modifier.size(48.dp).clip(CircleShape).clickable(enabled = enabled, role = Role.Button) {
                            ut.markHit("sim_apk_back_ignore")
                            ignore()
                        }
                            .semantics { contentDescription = "Keluar dari chat" },
                        contentAlignment = Alignment.Center,
                    ) { Img("sim/arrow_back.svg", Modifier.size(24.dp)) }
                    Box(Modifier.size(34.dp).background(Color(0xFFB23A48), CircleShape), contentAlignment = Alignment.Center) {
                        Img("sim/user_white.svg", Modifier.size(18.dp))
                    }
                    Column {
                        Text("0812-XXXX-XXXX", style = ts(16f, FontWeight.Bold, Color.White, 20f))
                        Text("Nomor tidak dikenal", style = ts(11f, FontWeight.Normal, Color.White, 14f))
                    }
                }
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 24.dp, end = 20.dp, top = 24.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        "Hari Ini, 19:56", style = ts(12f, FontWeight.SemiBold, Color.White, 16f),
                        modifier = Modifier.align(Alignment.CenterHorizontally).background(Color(0xFFC9BDBD), RoundedCornerShape(3.dp)).padding(horizontal = 12.dp, vertical = 3.dp),
                    )
                    WaMsg("Assalamualaikum Ibu/Bapak Kami mengundang Bapak/Ibu ke acara pernikahan putri kami. Silahkan unduh undangan di bawah ini", "19:56")
                    Column(
                        Modifier.width(250.dp).shadow(1.dp, RoundedCornerShape(8.dp)).background(Color.White, RoundedCornerShape(8.dp))
                            .border(2.dp, if (enabled) C.Secondary500 else Color.Transparent, RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = enabled, role = Role.Button) {
                                ut.markHit("sim_apk_download_trap")
                                onResult(Outcome.GAGAL)
                                step = ApkStep.UNDUH
                            }
                            .semantics { contentDescription = "Unduh Undangan_Pernikahan.APK" }
                            .padding(start = 11.dp, end = 11.dp, top = 10.dp, bottom = 6.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.size(34.dp).background(C.Secondary200, RoundedCornerShape(4.dp)), contentAlignment = Alignment.Center) {
                                Img("sim/android.svg", Modifier.size(22.dp))
                            }
                            Column {
                                Text("Undangan_Pernikahan.APK", style = ts(12f, FontWeight.Bold, C.Secondary1000, 16f))
                                Text("2.4 MB - File Aplikasi", style = ts(10f, FontWeight.Medium, C.Secondary900, 13f))
                            }
                        }
                        Text("19:57", style = ts(9f, FontWeight.SemiBold, C.Secondary700, 10f), modifier = Modifier.align(Alignment.End).padding(top = 4.dp))
                    }
                    WaMsg("Mohon segera diunduh dan dibuka ya Pak/Bu Terima Kasih", "19:57")
                    if (enabled) Text(
                        "Ketuk file untuk mengunduh, atau tekan kembali untuk mengabaikan pesan ini.",
                        style = ts(13f, FontWeight.Normal, Color(0xFF2E6B4A), 18f).copy(fontStyle = FontStyle.Italic),
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                Row(
                    Modifier.fillMaxWidth().background(Color.White).navigationBarsPadding().height(70.dp).padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        Modifier.weight(1f).height(44.dp).border(1.5.dp, Color(0xFF8FE0AD), RoundedCornerShape(12.dp)).padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) { Text("Ketik pesan Anda...", style = ts(13f, FontWeight.SemiBold, C.Neutral300, 18f)) }
                    Box(Modifier.size(42.dp).background(C.Green500, CircleShape), contentAlignment = Alignment.Center) {
                        Img("ic_send.svg", Modifier.size(22.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun WaMsg(text: String, time: String) {
    Column(
        Modifier.width(250.dp).shadow(1.dp, RoundedCornerShape(8.dp)).background(Color.White, RoundedCornerShape(8.dp))
            .padding(start = 11.dp, end = 11.dp, top = 9.dp, bottom = 6.dp),
    ) {
        Text(text, style = ts(13f, FontWeight.Medium, C.Secondary1000, 19f, letterSpacing = 0.3.sp))
        Text(time, style = ts(9f, FontWeight.SemiBold, C.Secondary700, 10f), modifier = Modifier.align(Alignment.End).padding(top = 4.dp))
    }
}
