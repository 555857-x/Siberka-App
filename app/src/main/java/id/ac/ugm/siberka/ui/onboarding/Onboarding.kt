package id.ac.ugm.siberka.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.ac.ugm.siberka.ui.components.DesignFrame
import id.ac.ugm.siberka.ui.components.Img
import id.ac.ugm.siberka.ui.components.PrimaryButton
import id.ac.ugm.siberka.ui.components.Screen
import id.ac.ugm.siberka.ui.components.at
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts
import id.ac.ugm.siberka.ui.ut.LocalUtHooks

/* ---------------- Splash (Page 1) ---------------- */

private data class Pat(val src: String, val x: Float, val y: Float)

private val PATTERN = listOf(
    Pat("pat_1.svg", -247f, 29.37f), Pat("pat_2.svg", -120.56f, 27.42f), Pat("pat_3.svg", 5.71f, 27.65f),
    Pat("pat_4.svg", 128.64f, 29.37f), Pat("pat_5.svg", 257f, 26f), Pat("pat_6.svg", 383.27f, 26.23f),
)

@Composable
fun bob(distance: Float, millis: Int): Float {
    val t = rememberInfiniteTransition(label = "bob")
    val v by t.animateFloat(0f, -distance, infiniteRepeatable(tween(millis / 2, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bobY")
    return v
}

@Composable
fun SplashScreen(onStart: () -> Unit) {
    val ut = LocalUtHooks.current
    LaunchedEffect(Unit) { ut.onScreenChanged("splash") }
    Screen(bg = C.Primary500, lightIcons = false) {
        DesignFrame {
            Box(Modifier.fillMaxWidth().height(557.dp).clipToBounds()) {
                Img("splash_bg.svg", Modifier.size(360.dp, 557.dp))
                for (dy in listOf(0f, -156.24f)) PATTERN.forEach { p ->
                    Box(Modifier.at(p.x.dp, (p.y + dy).dp).size(211.235.dp, 241.983.dp), contentAlignment = Alignment.Center) {
                        Img(p.src, Modifier.size(156.259.dp, 203.903.dp).alpha(0.39f).rotate(-162.15f))
                    }
                }
                Box(
                    Modifier.at(0.dp, 44.dp).size(360.dp, 237.dp)
                        .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0f), Color.White))),
                )
            }
            Column(Modifier.align(Alignment.TopCenter).offset(y = 174.dp)) {
                Img("logo.svg", Modifier.padding(start = 12.21.dp).size(64.495.dp, 70.232.dp).rotate(-1.1f))
                Text("Siberka", style = ts(24.415f, FontWeight.Bold, C.Primary500, 36.622f))
            }
            Text(
                "Solusi Belajar Aman Menggunakan HP Anda",
                style = ts(12f, FontWeight.SemiBold, C.Primary700, 18f),
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.TopCenter).offset(y = 283.34.dp).width(256.dp),
            )
            val y = bob(8f, 3200)
            Box(Modifier.at(54.dp, 354.dp).offset(y = y.dp).size(243.605.dp, 296.003.dp), contentAlignment = Alignment.Center) {
                Img("mascot_splash.svg", Modifier.size(191.116.dp, 260.41.dp).rotate(-12.68f), description = "Maskot Siberka")
            }
            PrimaryButton(
                "Mulai Sekarang", onStart,
                Modifier.align(Alignment.BottomCenter).padding(bottom = 41.dp).width(274.dp),
                color = Color.White, textColor = C.Primary500,
            )
        }
    }
}

/* ---------------- Pertanyaan profil (Page 2-5) ---------------- */

data class Question(val icon: String, val iconH: Dp, val title: String, val hint: String, val options: List<String>, val multi: Boolean)

val QUESTIONS = listOf(
    Question(
        "q_apps.svg", 46.915.dp, "Aplikasi apa yang biasa digunakan?", "Boleh pilih lebih dari satu",
        listOf("Whatsapp", "Mobile Banking", "Email", "Instagram / Facebook", "Shopee / Tokopedia"), true,
    ),
    Question(
        "q_message.svg", 46.68.dp, "Pernah menerima pesan mencurigakan di HP Anda?", "Tidak ada jawaban yang salah",
        listOf("Belum pernah", "Pernah, langsung saya abaikan", "Pernah, lalu saya tekan link-nya", "Pernah, lalu saya isi datanya"), false,
    ),
    Question(
        "q_phone.svg", 46.68.dp, "Bagaimana jika ada telepon yang mengaku petugas bank?", "Dan meminta informasi rekening Anda",
        listOf("Langsung saya tutup teleponnya", "Saya tanya dulu, baru ditutup", "Kadang saya ikuti arahannya", "Saya berikan informasinya"), false,
    ),
    Question(
        "q_lock.svg", 46.68.dp, "Pernahkah Anda membagikan kode OTP ke orang lain?", "Kode 6 angka rahasia yang masuk lewat SMS",
        listOf("Tidak pernah", "Pernah, ke keluarga dekat saja", "Pernah, ke petugas yang menelepon", "Pernah, ke orang yang belum dikenal"), false,
    ),
)

/** Alur 4 pertanyaan profil. Tombol back sistem kembali ke pertanyaan sebelumnya (FR-16). */
@Composable
fun QuestionFlow(onBackToSplash: () -> Unit, onFinish: (List<Set<Int>>) -> Unit) {
    val ut = LocalUtHooks.current
    var step by rememberSaveable { mutableIntStateOf(0) }
    val saved = rememberSaveable { arrayListOf<ArrayList<Int>>(arrayListOf(), arrayListOf(), arrayListOf(), arrayListOf()) }
    val answers = remember { mutableStateListOf<Set<Int>>().apply { saved.forEach { add(it.toSet()) } } }

    LaunchedEffect(step) { ut.onScreenChanged("pertanyaan:$step") }
    BackHandler { if (step > 0) step-- else onBackToSplash() }

    Screen(bg = Color.White) {
        AnimatedContent(step, transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) }, label = "q") { s ->
            val q = QUESTIONS[s]
            QuestionPage(
                step = s, q = q, picked = answers[s],
                onToggle = { i ->
                    val cur = answers[s]
                    val next = if (q.multi) (if (i in cur) cur - i else cur + i) else setOf(i)
                    answers[s] = next
                    saved[s] = ArrayList(next)
                },
                onNext = { if (s < QUESTIONS.lastIndex) step = s + 1 else onFinish(answers.toList()) },
            )
        }
    }
}

@Composable
private fun QuestionPage(step: Int, q: Question, picked: Set<Int>, onToggle: (Int) -> Unit, onNext: () -> Unit) {
    DesignFrame {
        Row(
            Modifier.align(Alignment.TopCenter).offset(y = 25.dp)
                .semantics { contentDescription = "Pertanyaan ${step + 1} dari 4" },
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            repeat(4) { i ->
                Box(Modifier.size(70.dp, 9.dp).background(if (i == step) C.Primary500 else C.Secondary100, RoundedCornerShape(10.dp)))
            }
        }
        Img(q.icon, Modifier.at(32.04.dp, 99.5.dp).size(44.68.dp, q.iconH))
        Column(Modifier.at(30.dp, 153.16.dp).width(306.dp)) {
            Text(q.title, style = ts(22f, FontWeight.Bold, Color(0xFF3F211F), 33f))
            Text(q.hint, style = ts(16f, FontWeight.Normal, C.Secondary800, 24f))
            Spacer(Modifier.height(31.dp))
            Column(Modifier.padding(start = 1.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                q.options.forEachIndexed { i, opt -> OptionRow(opt, i in picked, q.multi) { onToggle(i) } }
            }
        }
        PrimaryButton(
            "Lanjut", onNext,
            Modifier.align(Alignment.BottomCenter).padding(bottom = 41.dp).width(274.dp),
            enabled = picked.isNotEmpty(), trailing = "arrow_right.svg",
        )
    }
}

@Composable
private fun OptionRow(label: String, on: Boolean, multi: Boolean, onClick: () -> Unit) {
    val ut = LocalUtHooks.current
    val tall = label.length > 20
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .width(304.dp)
            .heightIn(min = if (tall) 63.dp else 56.dp)
            .background(if (on) C.Primary500.copy(alpha = 0.12f) else C.Secondary800.copy(alpha = 0.1f), shape)
            .border(1.5.dp, if (on) C.Primary500 else C.Blue500, shape)
            .clickable(role = if (multi) Role.Checkbox else Role.RadioButton) {
                ut.markHit("onboarding_opt")
                onClick()
            }
            .semantics { selected = on }
            .padding(start = if (tall) 18.dp else 21.dp, end = 18.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            Modifier.size(24.dp)
                .background(if (on) C.Primary500 else Color.Transparent, RoundedCornerShape(8.dp))
                .border(1.5.dp, C.Primary500, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) { if (on) Img("sim/check_white.svg", Modifier.size(14.dp)) }
        Text(label, style = ts(18f, FontWeight.SemiBold, C.Primary700, if (tall) 21f else 27f), modifier = Modifier.weight(1f))
    }
}

/* ---------------- Profil Anda Sudah Siap (FR-02) ---------------- */

@Composable
fun ProfilSiapScreen(onOpen: (String) -> Unit) {
    val ut = LocalUtHooks.current
    LaunchedEffect(Unit) { ut.onScreenChanged("profil-siap") }
    data class Item(val icon: String, val w: Dp, val h: Dp, val title: String, val desc: String, val route: String)
    val items = listOf(
        Item("ic_siaga.svg", 29.06.dp, 32.01.dp, "Siaga", "Skenario modus penipuan yang sering terjadi", "siaga"),
        Item("ic_berdaya.svg", 28.84.dp, 28.68.dp, "Berdaya", "Pantau kemajuan perlindungan Anda", "berdaya"),
        Item("ic_kawal.svg", 29.06.dp, 32.01.dp, "Kawal", "Berbagai fitur untuk melindungi keamanan digital anda", "kawal"),
    )
    Screen(bg = C.Primary500, lightIcons = true) {
        DesignFrame {
            Box(Modifier.at(0.dp, 450.dp).fillMaxSize().background(Color.White))
            Box(Modifier.at(88.94.dp, 121.dp).size(167.791.dp, 166.388.dp), contentAlignment = Alignment.Center) {
                Img("mascot_profil.svg", Modifier.padding(bottom = 8.dp).size(141.816.dp, 147.99.dp).rotate(11.98f))
            }
            Img("profil_curve.svg", Modifier.at(0.dp, 182.77.dp).size(360.dp, 637.233.dp))
            Img("profil_sparkle.svg", Modifier.at(33.dp, 32.dp).size(281.04.dp, 126.41.dp))
            Text(
                "Profil Anda Sudah Siap",
                style = ts(32f, FontWeight.Bold, Color.White, 31f), textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.TopCenter).offset(x = 0.5.dp, y = 59.dp).width(245.dp),
            )
            Text("Hal yang kami siapkan", style = ts(22f, FontWeight.Bold, C.Secondary1000, 33f), modifier = Modifier.at(28.dp, 246.dp).width(276.dp))
            Column(Modifier.at(30.dp, 293.dp).width(300.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items.forEach { it ->
                    val shape = RoundedCornerShape(12.dp)
                    Row(
                        Modifier.fillMaxWidth()
                            .background(C.Lavender, shape)
                            .border(1.5.dp, C.Secondary500, shape)
                            .clickable(role = Role.Button) {
                                ut.markHit("profil_${it.route}")
                                onOpen(it.route)
                            }
                            .padding(start = 17.dp, end = 24.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(13.dp),
                    ) {
                        Img(it.icon, Modifier.size(it.w, it.h))
                        Column {
                            Text(it.title, style = ts(15.719f, FontWeight.Bold, C.Primary1000, 23.579f))
                            Text(it.desc, style = ts(11f, FontWeight.Normal, C.Primary700, 15f))
                        }
                    }
                }
            }
            PrimaryButton(
                "Masuk", { onOpen("siaga") },
                Modifier.align(Alignment.BottomCenter).padding(bottom = 41.dp).width(274.dp),
            )
        }
    }
}
