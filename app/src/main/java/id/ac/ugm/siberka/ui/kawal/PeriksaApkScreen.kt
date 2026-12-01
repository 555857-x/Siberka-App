package id.ac.ugm.siberka.ui.kawal

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import id.ac.ugm.siberka.domain.ApkAnalyzer
import id.ac.ugm.siberka.ui.components.BackBar
import id.ac.ugm.siberka.ui.components.Card
import id.ac.ugm.siberka.ui.components.IconTile
import id.ac.ugm.siberka.ui.components.InputField
import id.ac.ugm.siberka.ui.components.PrimaryButton
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.Inter
import id.ac.ugm.siberka.ui.theme.ts
import id.ac.ugm.siberka.ui.ut.LocalUtHooks

/** FR-13: ketik nama file/aplikasi, cek tanda bahaya. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PeriksaApkScreen(onBack: () -> Unit) {
    val ut = LocalUtHooks.current
    val scroll = rememberScrollState()
    var value by rememberSaveable { mutableStateOf("") }
    var checked by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    LaunchedEffect(Unit) { ut.onScreenChanged("kawal/periksa-apk") }
    LaunchedEffect(scroll.value, scroll.maxValue) {
        if (scroll.maxValue > 0) ut.onScrollDepth((scroll.value.toFloat() / scroll.maxValue) * 100f)
    }
    val pick = { v: String -> value = v; checked = false }
    val check = {
        if (value.isNotBlank()) {
            checked = true
            focus.clearFocus()
            ut.onAction("periksa_apk", value.take(80))
        }
    }

    Column(Modifier.fillMaxSize().background(C.CyanBg)) {
        BackBar("Periksa Aplikasi (APK)", onBack)
        Column(
            Modifier.weight(1f).verticalScroll(scroll).imePadding().navigationBarsPadding()
                .padding(start = 19.5.dp, end = 19.dp, top = 19.5.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            Card(Modifier.fillMaxWidth().heightIn(min = 101.dp), bg = Color(0x33ABF3FE), radius = 13.dp, border = C.Primary500) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    IconTile("app_notif.svg", 24.dp, 24.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Periksa Sebelum Install", style = ts(16f, FontWeight.Bold, C.Secondary1000, 20f))
                        Text("Cek keamanan aplikasi dari WhatsApp atau sumber tidak resmi", style = ts(13f, FontWeight.SemiBold, C.Secondary900, 16f))
                    }
                }
            }
            Card(Modifier.fillMaxWidth(), elevation = 2.dp) {
                Column(Modifier.padding(start = 19.dp, end = 13.dp, top = 15.dp, bottom = 28.dp)) {
                    Text("Ketik nama file atau aplikasi:", style = ts(16f, FontWeight.SemiBold, C.Secondary1000, 24f))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Contoh: “UndanganNikah.apk” atau nama yang Anda terima via WhatsApp",
                        style = ts(13f, FontWeight.Medium, C.Secondary900, 16f),
                    )
                    InputField(
                        value = value, onValueChange = pick,
                        placeholder = "Nama file atau aplikasi...",
                        icon = "app_notif_light.svg",
                        imeAction = ImeAction.Go, onDone = check,
                        modifier = Modifier.padding(top = 18.dp).fillMaxWidth(),
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("Coba contoh:", style = ts(13f, FontWeight.SemiBold, C.Secondary1000, 16f))
                    Spacer(Modifier.height(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("UndanganNikah.apk", "HadiahBNI.apk", "WhatsApp").forEach { c ->
                            Box(
                                Modifier.heightIn(min = 36.dp).clip(RoundedCornerShape(20.dp)).background(C.Secondary200)
                                    .clickable(role = Role.Button) {
                                        ut.markHit("apk_chip_$c")
                                        pick(c)
                                    }.padding(horizontal = 16.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) { Text(c, style = ts(12f, FontWeight.SemiBold, C.Primary800, 14f, Inter)) }
                        }
                    }
                }
            }
            AnimatedVisibility(checked, enter = fadeIn()) {
                VerdictCard(ApkAnalyzer.analyze(value), VerdictKind.APK)
            }
            PrimaryButton(
                "Periksa Keamanan Aplikasi", check, Modifier.fillMaxWidth(),
                enabled = value.isNotBlank(), color = C.Primary500,
                textStyle = ts(15f, FontWeight.Bold, Color.White, 18f, Inter),
            )
        }
    }
}

