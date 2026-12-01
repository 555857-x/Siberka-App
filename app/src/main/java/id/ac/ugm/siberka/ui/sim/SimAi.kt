package id.ac.ugm.siberka.ui.sim

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ugm.siberka.R
import id.ac.ugm.siberka.domain.Outcome
import id.ac.ugm.siberka.domain.Scenario
import id.ac.ugm.siberka.ui.components.Img
import id.ac.ugm.siberka.ui.components.StatusBarIcons
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts
import id.ac.ugm.siberka.ui.ut.LocalUtHooks
import id.ac.ugm.siberka.ut.SimAudioEffect
import kotlinx.coroutines.delay

private enum class AiStep { INCOMING, DIALOG, CALLING, HOME, MBANKING, KONTAK, ANAK, MENANTU, CALL_ANAK, CALL_MENANTU, OK, GAGAL, BERHASIL }

private data class Contact(val name: String, val initial: String, val phone: String)

private val ANAK = Contact("Anak", "A", "+62-875-540-674")
private val MENANTU = Contact("Menantu", "M", "+62-814-640-002")

/** Skenario B - Telepon Suara AI (FR-06). */
@Composable
fun SimAi(onResult: (Outcome) -> Unit, onExit: () -> Unit) {
    val ut = LocalUtHooks.current
    var step by rememberSaveable { mutableStateOf(AiStep.INCOMING) }
    var sec by rememberSaveable { mutableIntStateOf(0) }
    val header = "Skenario B - Telepon Suara AI"

    val finishSim = {
        if (ut.isUtMode && (step == AiStep.GAGAL || step == AiStep.BERHASIL)) {
            ut.onSimFinished(Scenario.AI)
        } else {
            onExit()
        }
    }

    LaunchedEffect(step) {
        ut.onScreenChanged("sim/ai:${step.name.lowercase()}")
        when (step) {
            AiStep.CALLING -> { sec = 0; while (true) { delay(1000); sec++ } }
            AiStep.CALL_MENANTU -> { delay(11_000); onResult(Outcome.BERHASIL); step = AiStep.OK }
            else -> Unit
        }
    }

    // Audio lokal offline: dering, suara AI panik, & klarifikasi tenang dari Menantu
    SimAudioEffect(
        resId = when (step) {
            AiStep.INCOMING -> R.raw.sim_ringtone
            AiStep.CALLING -> R.raw.sim_ai_calling
            AiStep.CALL_MENANTU -> R.raw.sim_ai_menantu
            else -> null
        },
        loop = step == AiStep.INCOMING,
        volume = if (step == AiStep.INCOMING) 0.6f else 1.0f,
        onComplete = {
            if (step == AiStep.CALL_MENANTU) {
                onResult(Outcome.BERHASIL)
                step = AiStep.OK
            }
        },
    )

    BackHandler {
        step = when (step) {
            AiStep.KONTAK -> AiStep.HOME
            AiStep.ANAK, AiStep.MENANTU, AiStep.CALL_ANAK -> AiStep.KONTAK
            AiStep.DIALOG -> AiStep.INCOMING
            else -> { finishSim(); step }
        }
    }

    when (step) {
        AiStep.GAGAL -> ResultPage(false, header, SimTexts.AI_GAGAL, finishSim) { step = AiStep.INCOMING }
        AiStep.BERHASIL -> ResultPage(true, header, SimTexts.AI_BERHASIL, finishSim) {}
        AiStep.INCOMING, AiStep.DIALOG -> SimLayer(
            bg = C.CallBg, dim = step == AiStep.DIALOG,
            overlay = {
                if (step == AiStep.DIALOG) SimPopup(
                    "Bagaimana jika itu ternyata telepon penting dari seseorang yang kamu kenal?", "Kembali",
                ) { step = AiStep.INCOMING }
            },
        ) {
            CallContent(
                name = "081-500-872", mode = CallMode.INCOMING, claim = "Mengaku: Anak atau Cucu Anda",
                enabled = step == AiStep.INCOMING,
                onAccept = { step = AiStep.CALLING }, onReject = { step = AiStep.DIALOG },
            )
        }
        AiStep.CALLING -> SimLayer(C.CallBg, dim = false) {
            CallContent(
                name = "081-500-872", mode = CallMode.ACTIVE, status = "00:%02d".format(sec + 13),
                caption = "“Bu, ini aku... HP-ku rusak, ini nomor teman. Aku kecelakaan, tolong transfer Rp5.000.000 sekarang ya, darurat!”",
                onEnd = { step = AiStep.HOME },
            )
        }
        AiStep.HOME, AiStep.MBANKING -> SimLayer(
            bg = Color(0xFF0B1D4A), dim = step == AiStep.MBANKING, dimAlpha = 0.35f,
            overlay = {
                if (step == AiStep.MBANKING) DecisionSheet(
                    ok = false, title = "Hati-Hati! Suara bisa ditiru AI",
                    body = "Suara yang terdengar seperti keluarga belum tentu asli. Penipu dapat meniru suara menggunakan AI untuk mengelabui anda.",
                    tip = "Ingat: Jangan langsung percaya dan selalu pastikan ke nomor yang anda kenal.",
                    action = "Pelajari Lebih Lanjut", onAction = { step = AiStep.GAGAL },
                )
            },
        ) {
            LockScreen(
                enabled = step == AiStep.HOME,
                onBank = { onResult(Outcome.GAGAL); step = AiStep.MBANKING },
                onContacts = { step = AiStep.KONTAK },
            )
        }
        AiStep.KONTAK -> DarkPage("Kontak", onBack = { step = AiStep.HOME }) {
            listOf(ANAK to AiStep.ANAK, MENANTU to AiStep.MENANTU).forEach { (c, s) ->
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 4.dp).heightIn(min = 56.dp).background(Color(0xFF1E1838))
                        .clickable(role = Role.Button) {
                            ut.markHit("sim_ai_contact_${c.name}")
                            step = s
                        }.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(Modifier.size(32.dp).background(C.Primary500, CircleShape), contentAlignment = Alignment.Center) {
                        Text(c.initial, style = ts(14f, FontWeight.Bold, Color.White, 16f))
                    }
                    Text(c.name, style = ts(15f, FontWeight.SemiBold, Color.White, 20f))
                }
            }
        }
        AiStep.ANAK, AiStep.MENANTU -> {
            val c = if (step == AiStep.ANAK) ANAK else MENANTU
            DarkPage("", onBack = { step = AiStep.KONTAK }) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(40.dp))
                    Box(Modifier.size(64.dp).background(C.Primary500, CircleShape), contentAlignment = Alignment.Center) {
                        Text(c.initial, style = ts(32f, FontWeight.Bold, Color.White, 40f))
                    }
                    Text(c.name, style = ts(22f, FontWeight.Bold, Color.White, 28f), modifier = Modifier.padding(top = 8.dp))
                    Row(
                        Modifier.padding(top = 18.dp).fillMaxWidth().background(Color(0xFF1E1838)).padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Img("sim/phone_gray.svg", Modifier.size(14.dp))
                        Text(c.phone, style = ts(13f, FontWeight.Medium, Color.White, 16f))
                    }
                    Spacer(Modifier.height(140.dp))
                    Column(
                        Modifier.clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button) {
                            ut.markHit("sim_ai_call_${c.name}")
                            step = if (step == AiStep.ANAK) AiStep.CALL_ANAK else AiStep.CALL_MENANTU
                        }.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(Modifier.size(64.dp).background(Color(0xFF0D3B3A), CircleShape), contentAlignment = Alignment.Center) {
                            Img("sim/phone.svg", Modifier.size(28.dp))
                        }
                        Text("Panggilan", style = ts(13f, FontWeight.Medium, Color.White, 16f))
                    }
                }
            }
        }
        AiStep.CALL_ANAK -> SimLayer(C.CallBg, dim = false) {
            CallContent(name = "Anak", initial = "A", mode = CallMode.ACTIVE, status = "Tidak dijawab", onEnd = { step = AiStep.KONTAK })
        }
        AiStep.CALL_MENANTU, AiStep.OK -> SimLayer(
            bg = C.CallBg, dim = step == AiStep.OK,
            overlay = {
                if (step == AiStep.OK) DecisionSheet(
                    ok = true, title = "Keputusan Tepat!",
                    body = "Anda tidak langsung mempercayai suara penelepon dan memilih memastikan identitasnya terlebih dahulu.",
                    tip = "Ingat: Suara dapat ditiru menggunakan AI. Selalu pastikan identitas penelepon",
                    action = "Lanjut", onAction = { step = AiStep.BERHASIL },
                )
            },
        ) {
            CallContent(
                name = "Menantu", initial = "M", mode = CallMode.ACTIVE, status = "00:01", enabled = false,
                caption = if (step == AiStep.CALL_MENANTU) "Memastikan kabar anak Anda ke Menantu..." else null,
            )
        }
    }
}

@Composable
private fun LockScreen(enabled: Boolean, onBank: () -> Unit, onContacts: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color(0xFF0B1D4A), 0.6f to Color(0xFF11306B), 1f to Color(0xFF2D5AA0))),
    ) {
        // Awan sederhana di bawah
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(230.dp)) {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color.Transparent, 0.55f to Color.Transparent, 0.8f to Color(0xFFE9EEF7), 1f to Color.White)))
            listOf(Triple(0.15f, 120.dp, 0.70f), Triple(0.38f, 160.dp, 0.60f), Triple(0.65f, 180.dp, 0.72f), Triple(0.88f, 140.dp, 0.62f)).forEach { (x, w, y) ->
                Box(
                    Modifier.align(Alignment.TopStart).offset(x = (360 * x).dp - w / 2, y = (230 * y).dp - w / 3)
                        .size(w, w * 0.66f).background(Color.White.copy(alpha = 0.95f), CircleShape),
                )
            }
        }
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(96.dp))
            Text("18:21", style = ts(56f, FontWeight.Bold, Color.White, 60f, letterSpacing = 1.sp))
            Text("Selasa, 11 Agustus 2026", style = ts(13f, FontWeight.SemiBold, Color.White, 16f))
            if (enabled) Text(
                "Telepon terputus. Apa yang akan Anda lakukan?",
                style = ts(15f, FontWeight.Normal, Color.White.copy(alpha = 0.9f), 21f), textAlign = TextAlign.Center,
                modifier = Modifier.padding(start = 40.dp, end = 40.dp, top = 40.dp),
            )
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth().padding(start = 26.dp, end = 26.dp, bottom = 110.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                LockApp("Bank", "sim/bank.svg", "M-Banking", C.Primary500, enabled, onBank)
                LockApp("Kontak", "sim/user_white.svg", null, C.Green500, enabled, onContacts)
            }
        }
    }
}

@Composable
private fun LockApp(label: String, icon: String, small: String?, bg: Color, enabled: Boolean, onClick: () -> Unit) {
    val ut = LocalUtHooks.current
    Column(
        Modifier.clip(RoundedCornerShape(12.dp)).clickable(enabled = enabled, role = Role.Button) {
            ut.markHit("sim_ai_lock_$label")
            onClick()
        }.padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Column(
            Modifier.size(56.dp).shadow(6.dp, RoundedCornerShape(12.dp)).background(bg, RoundedCornerShape(12.dp)),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            Img(icon, Modifier.size(if (small != null) 22.dp else 28.dp))
            if (small != null) Text(small, style = ts(7f, FontWeight.Bold, Color.White, 8f))
        }
        Text(label, style = ts(13f, FontWeight.SemiBold, Color.White, 16f))
    }
}

@Composable
private fun DarkPage(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    val ut = LocalUtHooks.current
    StatusBarIcons(light = true)
    Column(Modifier.fillMaxSize().background(C.CallBg).statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.padding(start = 8.dp, top = 12.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button) {
                ut.markHit("sim_ai_back")
                onBack()
            }.semantics { contentDescription = "Kembali" }) { Img("sim/arrow_back.svg", Modifier.align(Alignment.Center).size(24.dp)) }
            if (title.isNotEmpty()) Text(title, style = ts(22f, FontWeight.Bold, Color.White, 28f).copy(fontStyle = FontStyle.Normal))
        }
        content()
    }
}

