package id.ac.ugm.siberka.ui.kawal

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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ugm.siberka.domain.AiResponder
import id.ac.ugm.siberka.ui.components.BackButton
import id.ac.ugm.siberka.ui.components.Img
import id.ac.ugm.siberka.ui.components.InputField
import id.ac.ugm.siberka.ui.components.StatusBarIcons
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts
import id.ac.ugm.siberka.ui.ut.LocalUtHooks
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChatMsg(val fromAi: Boolean, val text: String, val time: String)

/** Riwayat chat Asisten AI (FR-14). Hanya di memori, tidak dikirim ke mana pun. */
class ChatViewModel : ViewModel() {
    val messages = mutableStateListOf(
        ChatMsg(true, "Halo! Saya Asisten Siberka. Saya siap membantu Anda. Ceritakan apa yang terjadi?", "06:05"),
        ChatMsg(false, "Halo, Jadi pada Rekening ATM Saya terjadi penarikan saldo tanpa saya ketahui hari ini, Kira-kira bagaimana solusi untuk permasalahannya ya?", "06:05"),
        ChatMsg(true, "Terima kasih sudah cerita. Saya mengerti situasi Anda. Langkah pertama yang perlu dilakukan adalah segera hubungi bank Anda di nomor resmi yang tertera di kartu ATM. Apakah Anda butuh bantuan lebih lanjut dari sukarelawan kami?", "06:05"),
    )
    var typing by mutableStateOf(false)
        private set

    private fun now() = SimpleDateFormat("HH:mm", Locale("id", "ID")).format(Date())

    fun send(text: String) {
        val t = text.trim()
        if (t.isEmpty()) return
        messages += ChatMsg(false, t, now())
        typing = true
        viewModelScope.launch {
            delay(900)
            typing = false
            messages += ChatMsg(true, AiResponder.reply(t), now())
        }
    }
}

@Composable
fun BantuanScreen(onBack: () -> Unit, vm: ChatViewModel = viewModel()) {
    val ut = LocalUtHooks.current
    var draft by rememberSaveable { mutableStateOf("") }
    val list = rememberLazyListState()
    LaunchedEffect(Unit) { ut.onScreenChanged("kawal/bantuan") }
    LaunchedEffect(vm.messages.size, vm.typing) {
        val last = vm.messages.size + (if (vm.typing) 1 else 0) - 1
        if (last >= 0) list.animateScrollToItem(last)
    }
    val send = {
        val msg = draft.trim()
        if (msg.isNotEmpty()) ut.onAction("bantuan_send", msg.take(80))
        vm.send(draft)
        draft = ""
    }
    StatusBarIcons(light = false)
    Column(Modifier.fillMaxSize().background(C.CyanBg).imePadding()) {
        // Header putih + stepper
        Column(Modifier.fillMaxWidth().background(Color.White).statusBarsPadding().padding(bottom = 10.dp)) {
            Row(Modifier.padding(start = 12.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                BackButton(onBack, "arrow_up_purple.svg")
                Spacer(Modifier.width(13.dp))
                Text("Asisten AI", style = ts(17.2f, FontWeight.Bold, C.Primary500, 25.8f))
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Top,
            ) {
                Step("ic_ai.svg", "Asisten AI", true)
                StepLine()
                Step("ic_donate.svg", "Sukarelawan", false)
                StepLine()
                Step("ic_verified.svg", "Mitra Resmi", false)
            }
        }
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            state = list,
            contentPadding = PaddingValues(start = 20.dp, end = 15.dp, top = 26.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            itemsIndexed(vm.messages) { _, m -> Bubble(m) }
            if (vm.typing) item { Typing() }
        }
        Row(
            Modifier.fillMaxWidth().background(Color.White).navigationBarsPadding().height(79.dp).padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            InputField(
                value = draft, onValueChange = { draft = it },
                placeholder = "Ketik pesan Anda...",
                imeAction = ImeAction.Send, onDone = send,
                modifier = Modifier.weight(1f),
                label = "Pesan",
            )
            Box(
                Modifier.size(48.dp).clip(CircleShape).background(C.Primary500)
                    .clickable(role = Role.Button) {
                        ut.markHit("bantuan_send")
                        send()
                    }
                    .semantics { contentDescription = "Kirim" },
                contentAlignment = Alignment.Center,
            ) { Img("ic_send.svg", Modifier.size(24.dp)) }
        }
    }
}

@Composable
private fun Step(icon: String, label: String, on: Boolean) {
    Column(Modifier.width(64.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            Modifier.size(28.dp).clip(CircleShape)
                .background(if (on) C.Primary500 else C.Neutral200)
                .then(if (on) Modifier else Modifier.border(0.667.dp, C.Secondary800, CircleShape)),
            contentAlignment = Alignment.Center,
        ) { Img(icon, Modifier.size(if (on) 17.333.dp else 16.dp)) }
        Text(label, style = ts(10f, FontWeight.SemiBold, if (on) C.Primary500 else C.Neutral300, 12f))
    }
}

@Composable
private fun StepLine() {
    Box(Modifier.padding(top = 13.dp).size(15.333.dp, 2.dp).background(Color(0xFFD9D9D9), RoundedCornerShape(1.dp)))
}

@Composable
private fun Bubble(m: ChatMsg) {
    Box(Modifier.fillMaxWidth(), contentAlignment = if (m.fromAi) Alignment.CenterStart else Alignment.CenterEnd) {
        val shape = if (m.fromAi) RoundedCornerShape(12.dp, 12.dp, 12.dp, 0.dp) else RoundedCornerShape(12.dp, 12.dp, 0.dp, 12.dp)
        Column(
            Modifier.widthIn(max = 250.dp)
                .shadow(1.dp, shape)
                .background(if (m.fromAi) Color.White else C.Primary600, shape)
                .padding(start = 13.dp, end = 11.dp, top = 9.dp, bottom = 9.dp),
        ) {
            Text(m.text, style = ts(13f, FontWeight.Medium, if (m.fromAi) C.Secondary1000 else Color.White, 19f, letterSpacing = 0.3.sp))
            Spacer(Modifier.height(8.dp))
            Text(
                m.time,
                style = ts(10f, FontWeight.SemiBold, if (m.fromAi) C.Secondary700 else C.Secondary100, 10f),
                modifier = Modifier.align(if (m.fromAi) Alignment.Start else Alignment.End),
            )
        }
    }
}

@Composable
private fun Typing() {
    val t = rememberInfiniteTransition(label = "typing")
    Row(
        Modifier.background(Color.White, RoundedCornerShape(12.dp, 12.dp, 12.dp, 0.dp)).padding(horizontal = 14.dp, vertical = 12.dp)
            .semantics { contentDescription = "Asisten sedang mengetik" },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        repeat(3) { i ->
            val a by t.animateFloat(1f, 0.25f, infiniteRepeatable(tween(500, delayMillis = i * 150), RepeatMode.Reverse), label = "dot$i")
            Box(Modifier.size(6.dp).alpha(a).background(C.Secondary700, CircleShape))
        }
    }
}
