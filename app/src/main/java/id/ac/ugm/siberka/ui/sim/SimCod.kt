package id.ac.ugm.siberka.ui.sim

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.ugm.siberka.domain.Outcome
import id.ac.ugm.siberka.domain.Scenario
import id.ac.ugm.siberka.ui.components.BackBar
import id.ac.ugm.siberka.ui.components.Img
import id.ac.ugm.siberka.ui.components.PrimaryButton
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts
import id.ac.ugm.siberka.ui.ut.LocalUtHooks

private sealed interface Go {
    data class Slide(val index: Int) : Go
    data object Marah : Go
    data object Bayar : Go
    data object Tepat : Go
}

private data class Opt(val text: String, val go: Go)
private data class CodSlide(val kurir: Boolean, val text: String, val options: List<Opt>? = null)

private val SITUASI = "Dalam situasi ini apa yang akan ibu lakukan?"

private val COD = listOf(
    CodSlide(true, "“Permisi, Bu. Ada paket COD atas nama Ibu. Totalnya Rp20.000.”"),
    CodSlide(false, "“Paket apa ya? saya merasa tidak pesan apa-apa”"),
    CodSlide(true, "“Disini alamat dan namanya benar, Bu. Paketnya dibayar dulu ya sebelum diterima”"),
    CodSlide(
        false, SITUASI,
        listOf(
            Opt("Marah karena tidak memesan paket", Go.Marah),
            Opt("Sungkan, Bayar Paket", Go.Bayar),
            Opt("Memastikan dahulu di aplikasi Tokopedia dan Shopee", Go.Tepat),
        ),
    ),
    CodSlide(
        false, "(Setelah dicek, ibu tidak pernah memesan paket ini)",
        listOf(Opt("Marah karena tidak memesan paket", Go.Marah), Opt("Menolak paket dengan sopan", Go.Slide(5))),
    ),
    CodSlide(false, "“Saya sudah memastikan mas. Maaf, saya tidak pernah memesan paket itu mas. Saya tidak bisa menerima atau membayarnya.”"),
    CodSlide(true, "“Jangan bohong bu.”"),
    CodSlide(
        false, SITUASI,
        listOf(Opt("Marah karena kurirnya tidak percaya", Go.Marah), Opt("Tunjukkan bukti di aplikasi tidak pernah memesan paket COD", Go.Slide(8))),
    ),
    CodSlide(true, "“Oh baik, Bu. Paketnya akan saya kembalikan.”"),
)

private enum class CodSheet { NONE, MARAH, BAYAR, TEPAT }
private enum class CodEnd { NONE, GAGAL, BERHASIL }

/** Skenario D - Paket COD Misterius, kuis 9 slide (FR-08). */
@Composable
fun SimCod(onResult: (Outcome) -> Unit, onExit: () -> Unit) {
    val ut = LocalUtHooks.current
    var i by rememberSaveable { mutableIntStateOf(0) }
    var sheet by rememberSaveable { mutableStateOf(CodSheet.NONE) }
    var end by rememberSaveable { mutableStateOf(CodEnd.NONE) }
    val header = "Skenario D - Paket COD Misterius"
    val restart = { i = 0; sheet = CodSheet.NONE; end = CodEnd.NONE }
    val finishSim = {
        if (ut.isUtMode && end != CodEnd.NONE) {
            ut.onSimFinished(Scenario.COD)
        } else {
            onExit()
        }
    }

    LaunchedEffect(i, sheet, end) {
        val key = when {
            end == CodEnd.BERHASIL -> "sim/cod:berhasil"
            end == CodEnd.GAGAL -> "sim/cod:gagal"
            sheet != CodSheet.NONE -> "sim/cod:${sheet.name.lowercase()}"
            else -> "sim/cod:$i"
        }
        ut.onScreenChanged(key)
    }

    BackHandler {
        when {
            sheet == CodSheet.MARAH -> sheet = CodSheet.NONE
            end == CodEnd.NONE && sheet == CodSheet.NONE && i > 0 && COD[i - 1].options == null -> i--
            else -> finishSim()
        }
    }

    when (end) {
        CodEnd.GAGAL -> return ResultPage(false, header, SimTexts.COD_GAGAL, finishSim, restart)
        CodEnd.BERHASIL -> return ResultPage(true, header, SimTexts.COD_BERHASIL, finishSim) {}
        CodEnd.NONE -> Unit
    }

    val s = COD[i]
    val last = i == COD.lastIndex
    SimLayer(
        bg = Color.White, dim = sheet != CodSheet.NONE, dimAlpha = 0.45f,
        overlay = {
            when (sheet) {
                CodSheet.TEPAT -> DecisionSheet(
                    ok = true, title = "Keputusan Tepat!", body = "Anda tidak langsung menerima paket COD yang tidak dipesan.",
                    tip = "Ingat: Jangan terima paket COD yang tidak jelas asal pengirim dan isinya.",
                    action = "Lanjut", onAction = { sheet = CodSheet.NONE; i++ },
                )
                CodSheet.BAYAR -> DecisionSheet(
                    ok = false, icon = SheetIcon.RETRY, title = "Hati-Hati! Ini Penipuan",
                    body = "Paket COD yang tidak jelas sumbernya bisa berisi paket bodong, barang berbahaya, atau bahkan penipuan.",
                    tip = "Ingat: Jangan terima paket COD yang tidak jelas asal pengirim dan isinya.",
                    action = "Coba Lagi", onAction = { onResult(Outcome.GAGAL); end = CodEnd.GAGAL },
                )
                CodSheet.MARAH -> DecisionSheet(
                    ok = false, icon = SheetIcon.RETRY, title = "Kemarahan bukanlah solusi!",
                    body = "Kurir hanya melaksanakan tugasnya, sebaiknya pak/ibu menjelaskannya dengan baik-baik",
                    tip = "Ingat: Jangan terima paket COD yang tidak jelas asal pengirim dan isinya.",
                    action = "Coba Lagi", onAction = { sheet = CodSheet.NONE },
                )
                CodSheet.NONE -> Unit
            }
        },
    ) {
        Column(Modifier.fillMaxSize()) {
            BackBar("Skenario D", onExit, height = 64.dp, titleSize = 15f)
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 26.dp),
            ) {
                Text(
                    "Paket COD Misterius", style = ts(16f, FontWeight.Bold, C.Neutral1000, 22f), textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
                )
                val progress by animateFloatAsState((i + 1f) / COD.size, tween(350), label = "progress")
                Box(Modifier.padding(top = 14.dp).fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(C.Secondary100)) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(progress).clip(RoundedCornerShape(6.dp)).background(C.Primary500))
                }
                AnimatedContent(i, transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(120)) }, label = "slide") { idx ->
                    val sl = COD[idx]
                    Column {
                        Img(
                            if (sl.kurir) "char_kurir.png" else "char_ibu.png",
                            Modifier.padding(top = 10.dp).fillMaxWidth().aspectRatio(308f / 174f).clip(RoundedCornerShape(4.dp)),
                            ContentScale.Crop,
                            if (sl.kurir) "Kurir paket" else "Ibu",
                        )
                        Text(
                            sl.text, style = ts(15f, FontWeight.Medium, C.Neutral1000, 22f), textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 66.dp).padding(start = 4.dp, end = 4.dp, top = 16.dp),
                        )
                    }
                }
                Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val opts = s.options
                    if (opts != null) opts.forEach { o ->
                        QuizOpt(o.text, enabled = sheet == CodSheet.NONE) {
                            ut.onAction("cod_choice", o.text.take(60))
                            when (val g = o.go) {
                                is Go.Slide -> i = g.index
                                Go.Marah -> sheet = CodSheet.MARAH
                                Go.Bayar -> sheet = CodSheet.BAYAR
                                Go.Tepat -> sheet = CodSheet.TEPAT
                            }
                        }
                    } else listOf("Opsi 1", "Opsi 2", "Opsi 3").forEach { QuizOpt(it, enabled = false, placeholder = true) {} }
                }
                Spacer(Modifier.height(24.dp))
                PrimaryButton(
                    "Lanjut",
                    {
                        if (last) { onResult(Outcome.BERHASIL); end = CodEnd.BERHASIL } else i++
                    },
                    Modifier.fillMaxWidth().padding(bottom = 28.dp),
                    enabled = s.options == null && sheet == CodSheet.NONE,
                    trailing = "sim/arrow_right.svg",
                )
            }
        }
    }
}

@Composable
private fun QuizOpt(text: String, enabled: Boolean, placeholder: Boolean = false, onClick: () -> Unit) {
    val ut = LocalUtHooks.current
    Box(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(RoundedCornerShape(6.dp))
            .background(if (placeholder) Color(0xFFECECEC) else C.Blue500)
            .clickable(enabled = enabled && !placeholder, role = Role.Button) {
                ut.markHit("cod_opt")
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = ts(14f, FontWeight.SemiBold, if (placeholder) Color(0xFFB0B0B0) else Color.White, 18f), textAlign = TextAlign.Center)
    }
}
