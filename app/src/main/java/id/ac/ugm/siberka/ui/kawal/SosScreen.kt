package id.ac.ugm.siberka.ui.kawal

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.ac.ugm.siberka.ui.components.BackBar
import id.ac.ugm.siberka.ui.components.Img
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts
import id.ac.ugm.siberka.ui.ut.LocalUtHooks

/** Nomor relawan (contoh) & polisi. */
const val RELAWAN_NUMBER = "08001234567"
const val POLISI_NUMBER = "110"

/** Buka aplikasi telepon dengan nomor terisi (ACTION_DIAL, tanpa izin CALL_PHONE). */
fun dial(context: Context, number: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Aplikasi telepon tidak ditemukan. Hubungi $number", Toast.LENGTH_LONG).show()
    }
}

/** FR-15: SOS darurat. Pada mode UT, ACTION_DIAL selalu dicegat agar tidak memanggil nomor sungguhan. */
@Composable
fun SosScreen(onBack: () -> Unit, onChat: () -> Unit) {
    val ctx = LocalContext.current
    val ut = LocalUtHooks.current
    val scroll = rememberScrollState()
    var simDialogLabel by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { ut.onScreenChanged("kawal/sos") }
    LaunchedEffect(scroll.value, scroll.maxValue) {
        if (scroll.maxValue > 0) ut.onScrollDepth((scroll.value.toFloat() / scroll.maxValue) * 100f)
    }

    fun handleSosAction(choiceKey: String, displayLabel: String, number: String?) {
        ut.markHit("sos_$choiceKey")
        if (ut.isUtMode) {
            ut.onSosChoice(choiceKey)
            simDialogLabel = displayLabel
        } else if (number != null) {
            dial(ctx, number)
        } else {
            onChat()
        }
    }

    if (simDialogLabel != null) {
        AlertDialog(
            onDismissRequest = {
                simDialogLabel = null
                if (ut.activeMissionId == "M7") ut.completeCurrentGoalMission()
            },
            title = { Text("Simulasi Bantuan Darurat", style = ts(18f, FontWeight.Bold, C.Neutral1000, 24f)) },
            text = {
                Text(
                    "Anda memilih: $simDialogLabel.\n\nSelama uji coba berlangsung, panggilan telepon sungguhan dinonaktifkan agar aman.",
                    style = ts(14f, FontWeight.Medium, C.Neutral800, 20f),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        simDialogLabel = null
                        if (ut.activeMissionId == "M7") ut.completeCurrentGoalMission()
                    },
                ) {
                    Text(
                        if (ut.activeMissionId == "M7") "Selesai Misi" else "Mengerti",
                        style = ts(14f, FontWeight.Bold, C.Primary500, 18f),
                    )
                }
            },
        )
    }

    Column(Modifier.fillMaxSize().background(C.SosBg)) {
        BackBar("SOS Darurat", onBack, red = true)
        Column(
            Modifier.weight(1f).verticalScroll(scroll).navigationBarsPadding()
                .padding(start = 19.5.dp, end = 19.dp, top = 22.5.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val pulse = rememberInfiniteTransition(label = "pulse")
                val p by pulse.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart), label = "p")
                Box(
                    Modifier.size(88.dp)
                        .drawBehind {
                            val r = size.minDimension / 2 + 16.dp.toPx() * p
                            drawCircle(C.Red200.copy(alpha = 0.45f * (1f - p)), radius = r)
                        }
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { handleSosAction("POLISI_110_PULSE", "Telepon Darurat Polisi (110)", POLISI_NUMBER) }
                        .semantics { contentDescription = "Telepon darurat 110" },
                ) { Img("sos_phone.svg", Modifier.fillMaxSize()) }
                Text("Bantuan Darurat", style = ts(38f, FontWeight.Bold, C.Red200, 57f))
                Text(
                    "Kami siap membantu Bapak/Ibu sekarang. Anda tidak sendirian.",
                    style = ts(18f, FontWeight.SemiBold, C.Secondary1000, 22f), textAlign = TextAlign.Center,
                )
            }
            Row(
                Modifier.fillMaxWidth().heightIn(min = 101.dp)
                    .background(Color(0x1AFFDB43), RoundedCornerShape(13.dp))
                    .border(1.dp, C.Yellow200, RoundedCornerShape(13.dp))
                    .padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(Modifier.size(54.dp).background(C.Yellow200, RoundedCornerShape(4.776.dp)), contentAlignment = Alignment.Center) {
                    Img("ic_chat_warn.svg", Modifier.size(27.507.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Sudah terlanjur transfer?", style = ts(16.631f, FontWeight.Bold, C.Secondary1000, 20f))
                    Text("Segera hubungi bank Anda dan minta blokir transaksi sekarang.", style = ts(13.107f, FontWeight.SemiBold, C.Secondary1000, 16.384f))
                }
            }
            SosButton("ic_phone_white.svg", 29.dp, 33.14.dp, "Hubungi Relawan Sekarang", "Respons dalam 5 menit", C.Red200) {
                handleSosAction("RELAWAN", "Hubungi Relawan Sekarang", RELAWAN_NUMBER)
            }
            SosButton("ic_police.svg", 29.dp, 33.14.dp, "Hubungi Polisi (110)", "Laporan Penipuan Siber", C.Red200) {
                handleSosAction("POLISI_110", "Hubungi Polisi (110)", POLISI_NUMBER)
            }
            SosButton("ic_chat.svg", 25.6.dp, 23.6.dp, "Chat dengan sukarelawan terlatih dan mitra resmi", null, C.Neutral800, left = true) {
                if (ut.isUtMode && ut.activeMissionId == "M7") {
                    handleSosAction("CHAT_RELAWAN", "Chat dengan sukarelawan terlatih dan mitra resmi", null)
                } else {
                    ut.markHit("sos_chat")
                    onChat()
                }
            }
        }
    }
}

@Composable
private fun SosButton(icon: String, w: Dp, h: Dp, title: String, sub: String?, bg: Color, left: Boolean = false, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 65.dp).clip(RoundedCornerShape(12.dp)).background(bg)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(17.dp, if (left) Alignment.Start else Alignment.CenterHorizontally),
    ) {
        Img(icon, Modifier.size(w, h))
        Column(horizontalAlignment = if (left) Alignment.Start else Alignment.CenterHorizontally) {
            Text(title, style = ts(16f, FontWeight.ExtraBold, Color.White, 21.191f), textAlign = if (left) TextAlign.Start else TextAlign.Center)
            if (sub != null) Text(sub, style = ts(12f, FontWeight.Bold, Color.White, 14.13f))
        }
    }
}
