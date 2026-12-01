package id.ac.ugm.siberka.ui.ut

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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.ugm.siberka.domain.UtCatalog
import id.ac.ugm.siberka.domain.UtFollowUpKind
import id.ac.ugm.siberka.domain.UtMissionSpec
import id.ac.ugm.siberka.ui.components.Img
import id.ac.ugm.siberka.ui.components.InputField
import id.ac.ugm.siberka.ui.components.PrimaryButton
import id.ac.ugm.siberka.ui.components.StatusBarIcons
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts

@Composable
private fun UtPageShell(
    badge: String,
    progressFraction: Float? = null,
    content: @Composable () -> Unit,
    bottomAction: @Composable () -> Unit,
) {
    StatusBarIcons(light = true)
    Column(Modifier.fillMaxSize().background(C.SheetBg).imePadding()) {
        Column(
            Modifier.fillMaxWidth().background(C.Primary500).statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(badge, style = ts(13f, FontWeight.Bold, C.Secondary100, 18f))
            if (progressFraction != null) {
                Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color.White.copy(alpha = 0.25f))) {
                    Box(
                        Modifier.fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                            .height(6.dp).clip(RoundedCornerShape(3.dp)).background(C.Secondary400),
                    )
                }
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            content()
        }
        Box(
            Modifier.fillMaxWidth().background(Color.White)
                .border(1.dp, C.Neutral200)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            bottomAction()
        }
    }
}

/* ---------------- Blok 0: Welcome ---------------- */

@Composable
fun UtWelcomeScreen(onStart: () -> Unit) {
    UtPageShell(
        badge = "UJI COBA SIBERKA",
        content = {
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Img("logo.svg", Modifier.size(72.dp, 78.dp))
            }
            Text(
                UtCatalog.WELCOME_TITLE,
                style = ts(24f, FontWeight.Bold, C.Primary1000, 32f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Box(
                Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp))
                    .border(1.dp, C.Primary100, RoundedCornerShape(14.dp))
                    .padding(18.dp),
            ) {
                Text(
                    UtCatalog.WELCOME_DESC,
                    style = ts(15f, FontWeight.Medium, C.Neutral800, 23f),
                )
            }
        },
        bottomAction = {
            PrimaryButton("Mulai Uji Coba", onStart, Modifier.fillMaxWidth(), color = C.Primary500, height = 52.dp)
        },
    )
}

/* ---------------- Blok 1: Screener 3 Pertanyaan Persona ---------------- */

@Composable
fun UtScreenerScreen(onSubmit: (age: String, personaKey: String, personaLabel: String, scamExp: String) -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var ageIdx by rememberSaveable { mutableIntStateOf(-1) }
    var personaIdx by rememberSaveable { mutableIntStateOf(-1) }
    var expIdx by rememberSaveable { mutableIntStateOf(-1) }

    val canNext = when (step) {
        0 -> ageIdx >= 0
        1 -> personaIdx >= 0
        else -> expIdx >= 0
    }

    UtPageShell(
        badge = "PROFIL SINGKAT · ${step + 1} DARI 3",
        progressFraction = (step + 1f) / 3f,
        content = {
            when (step) {
                0 -> {
                    Text("Berapa usia Bapak/Ibu saat ini?", style = ts(21f, FontWeight.Bold, C.Primary1000, 29f))
                    UtCatalog.AGE_OPTIONS.forEachIndexed { idx, opt ->
                        ChoiceTile(opt, ageIdx == idx) { ageIdx = idx }
                    }
                }
                1 -> {
                    Text("Bagaimana kebiasaan Bapak/Ibu menggunakan HP sehari-hari?", style = ts(21f, FontWeight.Bold, C.Primary1000, 29f))
                    UtCatalog.PERSONA_OPTIONS.forEachIndexed { idx, p ->
                        ChoiceTile(p.optionText, personaIdx == idx) { personaIdx = idx }
                    }
                }
                else -> {
                    Text("Apakah Bapak/Ibu pernah menerima telepon atau pesan yang terasa mencurigakan?", style = ts(21f, FontWeight.Bold, C.Primary1000, 29f))
                    UtCatalog.SCAM_EXP_OPTIONS.forEachIndexed { idx, opt ->
                        ChoiceTile(opt, expIdx == idx) { expIdx = idx }
                    }
                }
            }
        },
        bottomAction = {
            PrimaryButton(
                label = if (step < 2) "Lanjut" else "Selesai Profil & Mulai Misi",
                onClick = {
                    if (step < 2) {
                        step++
                    } else {
                        val p = UtCatalog.PERSONA_OPTIONS[personaIdx]
                        onSubmit(UtCatalog.AGE_OPTIONS[ageIdx], p.key, p.label, UtCatalog.SCAM_EXP_OPTIONS[expIdx])
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = canNext,
                color = C.Primary500,
                height = 52.dp,
            )
        },
    )
}

/* ---------------- Blok 2A: Mission Intro (Sebelum Masuk ke Siberka) ---------------- */

@Composable
fun UtMissionIntroScreen(
    spec: UtMissionSpec,
    missionIndex: Int,
    totalMissions: Int,
    onStartMission: () -> Unit,
) {
    UtPageShell(
        badge = "MISI $missionIndex DARI $totalMissions · ${spec.category.uppercase()}",
        progressFraction = missionIndex.toFloat() / totalMissions.coerceAtLeast(1),
        content = {
            Box(
                Modifier.background(C.Lavender, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text("${spec.id} · ${spec.category}", style = ts(12f, FontWeight.Bold, C.Primary700, 16f))
            }
            Text(spec.title, style = ts(24f, FontWeight.Bold, C.Primary1000, 32f))
            Box(
                Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp))
                    .border(1.5.dp, C.Primary200, RoundedCornerShape(14.dp))
                    .padding(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Petunjuk Tugas:", style = ts(13f, FontWeight.Bold, C.Primary600, 18f))
                    Text(spec.instruction, style = ts(16f, FontWeight.SemiBold, C.Neutral1000, 24f))
                }
            }
            Text(
                "Tidak perlu terburu-buru. Tekan tombol di bawah jika Bapak/Ibu sudah siap memulai.",
                style = ts(13f, FontWeight.Medium, C.Neutral700, 19f),
            )
        },
        bottomAction = {
            PrimaryButton("Mulai Misi", onStartMission, Modifier.fillMaxWidth(), color = C.Primary500, height = 52.dp)
        },
    )
}

/* ---------------- Blok 2B: SEQ (1-7) & Follow-Up Pasca Misi ---------------- */

@Composable
fun UtMissionPostScreen(
    spec: UtMissionSpec,
    missionIndex: Int,
    totalMissions: Int,
    onSubmit: (seq: Int?, followUp1: String, followUp2: String) -> Unit,
) {
    var seq by rememberSaveable(spec.id) { mutableIntStateOf(0) }
    var ans1 by rememberSaveable(spec.id) { mutableStateOf("") }
    var ans2 by rememberSaveable(spec.id) { mutableStateOf("") }

    val fu = spec.followUp
    val needAns1 = fu.kind == UtFollowUpKind.CHOICE || fu.kind == UtFollowUpKind.M4_COMPREHENSION
    val needAns2 = fu.kind == UtFollowUpKind.M4_COMPREHENSION
    val ready = seq in 1..7 && (!needAns1 || ans1.isNotBlank()) && (!needAns2 || ans2.isNotBlank())

    UtPageShell(
        badge = "EVALUASI MISI $missionIndex / $totalMissions · ${spec.shortTitle.uppercase()}",
        progressFraction = missionIndex.toFloat() / totalMissions.coerceAtLeast(1),
        content = {
            // SEQ 1-7
            Column(
                Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp))
                    .border(1.dp, C.Neutral200, RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Seberapa mudah langkah tadi dilakukan?", style = ts(18f, FontWeight.Bold, C.Primary1000, 25f))
                NumericScaleRow(min = 1, max = 7, selected = seq, onSelect = { seq = it })
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("1 = Sangat Sulit", style = ts(11.5f, FontWeight.SemiBold, C.Neutral700, 15f))
                    Text("7 = Sangat Mudah", style = ts(11.5f, FontWeight.SemiBold, C.Primary600, 15f))
                }
            }

            // Follow-up Question 1
            if (fu.kind != UtFollowUpKind.NONE && fu.question.isNotBlank()) {
                Column(
                    Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp))
                        .border(1.dp, C.Neutral200, RoundedCornerShape(14.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(fu.question, style = ts(16f, FontWeight.Bold, C.Primary1000, 23f))
                    when (fu.kind) {
                        UtFollowUpKind.CHOICE, UtFollowUpKind.M4_COMPREHENSION -> {
                            fu.options.forEach { opt ->
                                ChoiceTile(opt, ans1 == opt) { ans1 = opt }
                            }
                        }
                        UtFollowUpKind.OPEN -> {
                            InputField(
                                value = ans1,
                                onValueChange = { ans1 = it },
                                placeholder = "Ketik jawaban singkat (opsional)...",
                                singleLine = false,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 84.dp),
                            )
                        }
                        UtFollowUpKind.NONE -> Unit
                    }
                }
            }

            // Follow-up Question 2 (M4 Kalender)
            if (fu.kind == UtFollowUpKind.M4_COMPREHENSION && fu.question2.isNotBlank()) {
                Column(
                    Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp))
                        .border(1.dp, C.Neutral200, RoundedCornerShape(14.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(fu.question2, style = ts(16f, FontWeight.Bold, C.Primary1000, 23f))
                    fu.options2.forEach { opt ->
                        ChoiceTile(opt, ans2 == opt) { ans2 = opt }
                    }
                }
            }
        },
        bottomAction = {
            PrimaryButton(
                label = "Lanjut",
                onClick = { onSubmit(seq.takeIf { it in 1..7 }, ans1, ans2) },
                modifier = Modifier.fillMaxWidth(),
                enabled = ready,
                color = C.Primary500,
                height = 52.dp,
            )
        },
    )
}

/* ---------------- Blok 3: Kuesioner SUS 10-Item (1-5) ---------------- */

@Composable
fun UtSusScreen(onSubmit: (List<Int>) -> Unit) {
    val answers = remember { mutableStateListOf<Int>().apply { repeat(10) { add(0) } } }
    val answeredCount = answers.count { it in 1..5 }

    UtPageShell(
        badge = "KUESIONER SUS · $answeredCount / 10 TERISI",
        progressFraction = answeredCount / 10f,
        content = {
            Text("Pendapat Bapak/Ibu Tentang Siberka", style = ts(21f, FontWeight.Bold, C.Primary1000, 28f))
            Text(
                "Pilih angka 1 (Sangat Tidak Setuju) sampai 5 (Sangat Setuju) untuk setiap pernyataan.",
                style = ts(13.5f, FontWeight.Medium, C.Neutral700, 19f),
            )
            UtCatalog.SUS_ITEMS.forEachIndexed { idx, item ->
                Column(
                    Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp))
                        .border(1.dp, if (answers[idx] > 0) C.Primary200 else C.Neutral200, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("${idx + 1}. $item", style = ts(14.5f, FontWeight.SemiBold, C.Neutral1000, 21f))
                    NumericScaleRow(min = 1, max = 5, selected = answers[idx], onSelect = { answers[idx] = it })
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("1 = Sangat Tidak Setuju", style = ts(10.5f, FontWeight.Medium, C.Neutral700, 14f))
                        Text("5 = Sangat Setuju", style = ts(10.5f, FontWeight.Medium, C.Primary600, 14f))
                    }
                }
            }
        },
        bottomAction = {
            PrimaryButton(
                label = if (answeredCount == 10) "Lanjut" else "Lengkapi Semua ($answeredCount/10)",
                onClick = { onSubmit(answers.toList()) },
                modifier = Modifier.fillMaxWidth(),
                enabled = answeredCount == 10,
                color = C.Primary500,
                height = 52.dp,
            )
        },
    )
}

/* ---------------- Blok 4: 5 Pertanyaan Skala 1-10 & NPS ---------------- */

@Composable
fun UtScalesScreen(onSubmit: (ease: Int, readability: Int, helpfulness: Int, trust: Int, nps: Int) -> Unit) {
    val scores = remember { mutableStateListOf(0, 0, 0, 0, 0) }
    val filled = scores.count { it in 1..10 }

    UtPageShell(
        badge = "PENILAIAN SKALA 1–10 · $filled / 5 TERISI",
        progressFraction = filled / 5f,
        content = {
            Text("Penilaian Keseluruhan", style = ts(21f, FontWeight.Bold, C.Primary1000, 28f))
            UtCatalog.SCALE_ITEMS.forEachIndexed { idx, spec ->
                Column(
                    Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp))
                        .border(1.dp, if (scores[idx] > 0) C.Primary200 else C.Neutral200, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("${idx + 1}. ${spec.title}", style = ts(15f, FontWeight.Bold, C.Primary1000, 21f))
                    Text(spec.desc, style = ts(12.5f, FontWeight.Medium, C.Neutral700, 17f))
                    NumericScaleRow(min = 1, max = 5, selected = scores[idx], onSelect = { scores[idx] = it })
                    NumericScaleRow(min = 6, max = 10, selected = scores[idx], onSelect = { scores[idx] = it })
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("1 = ${spec.lowLabel}", style = ts(10.5f, FontWeight.Medium, C.Neutral700, 14f))
                        Text("10 = ${spec.highLabel}", style = ts(10.5f, FontWeight.Medium, C.Primary600, 14f))
                    }
                }
            }
        },
        bottomAction = {
            PrimaryButton(
                label = if (filled == 5) "Lanjut" else "Lengkapi Semua ($filled/5)",
                onClick = { onSubmit(scores[0], scores[1], scores[2], scores[3], scores[4]) },
                modifier = Modifier.fillMaxWidth(),
                enabled = filled == 5,
                color = C.Primary500,
                height = 52.dp,
            )
        },
    )
}

/* ---------------- Blok 5: Open Question (Opsional) ---------------- */

@Composable
fun UtOpenQuestionScreen(onSubmit: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    UtPageShell(
        badge = "MASUKAN & SARAN (OPSIONAL)",
        progressFraction = 0.95f,
        content = {
            Text(UtCatalog.OPEN_Q_TITLE, style = ts(22f, FontWeight.Bold, C.Primary1000, 30f))
            Text(UtCatalog.OPEN_Q_DESC, style = ts(14.5f, FontWeight.Medium, C.Neutral700, 21f))
            InputField(
                value = text,
                onValueChange = { text = it },
                placeholder = "Tuliskan pendapat atau saran di sini...",
                singleLine = false,
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
            )
        },
        bottomAction = {
            PrimaryButton(
                label = if (text.isBlank()) "Lewati & Selesai" else "Kirim & Selesai",
                onClick = { onSubmit(text) },
                modifier = Modifier.fillMaxWidth(),
                color = C.Primary500,
                height = 52.dp,
            )
        },
    )
}

/* ---------------- Blok 6: Thank You ---------------- */

@Composable
fun UtThankYouScreen(onFinish: () -> Unit) {
    UtPageShell(
        badge = "UJI COBA SELESAI",
        progressFraction = 1f,
        content = {
            Spacer(Modifier.height(20.dp))
            Box(
                Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(80.dp).background(Color(0xFFDDEFE6), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Img("sim/check_circle.svg", Modifier.size(46.dp))
                }
            }
            Text(
                UtCatalog.THANK_YOU_TITLE,
                style = ts(24f, FontWeight.Bold, C.Primary1000, 32f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Box(
                Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp))
                    .border(1.dp, C.Primary100, RoundedCornerShape(14.dp))
                    .padding(18.dp),
            ) {
                Text(
                    UtCatalog.THANK_YOU_DESC,
                    style = ts(15f, FontWeight.Medium, C.Neutral800, 23f),
                    textAlign = TextAlign.Center,
                )
            }
            Text(
                "Silakan serahkan kembali HP kepada pendamping.",
                style = ts(13.5f, FontWeight.SemiBold, C.Primary700, 19f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        bottomAction = {
            PrimaryButton(
                label = "Selesai & Simpan ke Dashboard",
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth(),
                color = C.Green500,
                height = 52.dp,
            )
        },
    )
}

/* ---------------- Shared UT Input Components ---------------- */

@Composable
private fun ChoiceTile(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 54.dp)
            .clip(shape)
            .background(if (selected) C.Primary500.copy(alpha = 0.12f) else Color.White)
            .border(if (selected) 2.dp else 1.dp, if (selected) C.Primary500 else C.Neutral300, shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(22.dp).clip(CircleShape)
                .background(if (selected) C.Primary500 else Color.Transparent)
                .border(2.dp, if (selected) C.Primary500 else C.Neutral300, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Box(Modifier.size(8.dp).background(Color.White, CircleShape))
        }
        Text(label, style = ts(14.5f, FontWeight.SemiBold, C.Neutral1000, 21f), modifier = Modifier.weight(1f))
    }
}

@Composable
private fun NumericScaleRow(min: Int, max: Int, selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (n in min..max) {
            val on = selected == n
            val shape = RoundedCornerShape(10.dp)
            Box(
                Modifier.weight(1f).height(46.dp)
                    .clip(shape)
                    .background(if (on) C.Primary500 else C.Lavender)
                    .border(1.5.dp, if (on) C.Primary700 else C.Primary100, shape)
                    .clickable(role = Role.RadioButton) { onSelect(n) },
                contentAlignment = Alignment.Center,
            ) {
                Text("$n", style = ts(16f, FontWeight.Bold, if (on) Color.White else C.Primary1000, 20f))
            }
        }
    }
}
