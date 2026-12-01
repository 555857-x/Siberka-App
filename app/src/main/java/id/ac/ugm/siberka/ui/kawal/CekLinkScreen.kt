package id.ac.ugm.siberka.ui.kawal

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import id.ac.ugm.siberka.domain.LinkAnalyzer
import id.ac.ugm.siberka.ui.components.BackBar
import id.ac.ugm.siberka.ui.components.Img
import id.ac.ugm.siberka.ui.components.InputField
import id.ac.ugm.siberka.ui.components.PrimaryButton
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.Inter
import id.ac.ugm.siberka.ui.theme.ts
import id.ac.ugm.siberka.ui.ut.LocalUtHooks

/** FR-12: tempel link, lalu dapat putusan Aman / Waspada / Berbahaya. */
@Composable
fun CekLinkScreen(onBack: () -> Unit) {
    val ut = LocalUtHooks.current
    val scroll = rememberScrollState()
    var value by rememberSaveable { mutableStateOf("") }
    var checked by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    LaunchedEffect(Unit) { ut.onScreenChanged("kawal/cek-link") }
    LaunchedEffect(scroll.value, scroll.maxValue) {
        if (scroll.maxValue > 0) ut.onScrollDepth((scroll.value.toFloat() / scroll.maxValue) * 100f)
    }
    val check = {
        if (value.isNotBlank()) {
            checked = true
            focus.clearFocus()
            ut.onAction("cek_link", value.take(80))
        }
    }

    Column(Modifier.fillMaxSize().background(C.CyanBg)) {
        BackBar("Cek Link Mencurigakan", onBack)
        Column(
            Modifier.weight(1f).verticalScroll(scroll).imePadding().navigationBarsPadding()
                .padding(start = 20.dp, end = 19.dp, top = 19.5.dp, bottom = 32.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 85.dp).background(C.Secondary100, RoundedCornerShape(13.dp))
                    .padding(start = 24.dp, end = 22.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Img("info.svg", Modifier.size(28.464.dp))
                Text(
                    "Tempel link yang Anda terima dari SMS, WhatsApp, atau email untuk diperiksa keamanannya.",
                    style = ts(13f, FontWeight.Medium, C.Primary700, 18f),
                )
            }
            Spacer(Modifier.height(32.dp))
            Text("Tempel link disini :", style = ts(18f, FontWeight.SemiBold, C.Neutral1000, 22f))
            Column(Modifier.padding(start = 8.dp, top = 16.dp)) {
                InputField(
                    value = value,
                    onValueChange = { value = it; checked = false },
                    placeholder = "Contoh: http://bank-verifikasi./login",
                    icon = "link_gray.svg",
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Go,
                    onDone = check,
                    modifier = Modifier.fillMaxWidth(),
                    label = "Link yang ingin diperiksa",
                )
                PrimaryButton(
                    "Periksa Link Ini", check,
                    Modifier.padding(top = 16.dp).fillMaxWidth(),
                    enabled = value.isNotBlank(), color = C.Primary500,
                    textStyle = ts(15f, FontWeight.Bold, Color.White, 18f, Inter),
                )
                AnimatedVisibility(checked, enter = fadeIn()) {
                    VerdictCard(LinkAnalyzer.analyze(value), VerdictKind.LINK, Modifier.padding(top = 16.dp))
                }
                Spacer(Modifier.height(32.dp))
                Column(
                    Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp))
                        .border(2.dp, C.Secondary400, RoundedCornerShape(12.dp))
                        .padding(start = 19.dp, end = 13.dp, top = 15.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Tanda-tanda Link Berbahaya:", style = ts(13f, FontWeight.SemiBold, C.Secondary1000, 18f))
                    listOf(
                        "Nama domain aneh (.xyz, .tk, .ml)",
                        "Mengandung kata “login”, “verify”, “update”",
                        "Link diperpendek (bit.ly, tinyurl)",
                        "Dikirim tanpa diminta melalui SMS/WA",
                    ).forEach { t ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Img("warn_tri.svg", Modifier.size(15.dp))
                            Text(t, style = ts(13f, FontWeight.Medium, C.Neutral700, 17f))
                        }
                    }
                }
            }
        }
    }
}
