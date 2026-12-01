package id.ac.ugm.siberka.ui.sim

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ugm.siberka.ui.components.BackBar
import id.ac.ugm.siberka.ui.components.Img
import id.ac.ugm.siberka.ui.components.PrimaryButton
import id.ac.ugm.siberka.ui.components.StatusBarIcons
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.ts
import id.ac.ugm.siberka.ui.ut.LocalUtHooks

@Composable
fun rememberEnter() = remember { MutableTransitionState(false).apply { targetState = true } }

/** Lapisan layar simulasi: isi diredupkan saat [dim], lalu [overlay] di atasnya. */
@Composable
fun SimLayer(
    bg: Color,
    dim: Boolean,
    dimAlpha: Float = 0.25f,
    lightIcons: Boolean = true,
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit,
) {
    StatusBarIcons(lightIcons)
    val a by animateFloatAsState(if (dim) dimAlpha else 1f, tween(250), label = "dim")
    Box(Modifier.fillMaxSize().background(bg)) {
        Box(Modifier.fillMaxSize().alpha(a), content = content)
        overlay()
    }
}

/* ---------- Layar telepon ---------- */
enum class CallMode { INCOMING, ACTIVE }

@Composable
fun CallContent(
    name: String,
    mode: CallMode,
    status: String? = null,
    claim: String? = null,
    initial: String? = null,
    caption: String? = null,
    enabled: Boolean = true,
    onAccept: () -> Unit = {},
    onReject: () -> Unit = {},
    onEnd: () -> Unit = {},
) {
    Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Column(
            Modifier.fillMaxWidth().padding(top = 96.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val ring = rememberInfiniteTransition(label = "ring")
            val r by ring.animateFloat(0f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "r")
            val ringing = mode == CallMode.INCOMING && initial == null
            Box(
                Modifier.size(if (initial != null) 64.dp else 72.dp)
                    .drawBehind {
                        if (ringing) drawCircle(Color(0xFF7A3CFF).copy(alpha = 0.5f * (1 - r)), radius = size.minDimension / 2 + 12.dp.toPx() * r)
                    }
                    .clip(CircleShape)
                    .background(if (initial != null) C.Primary500 else Color(0xFF2A1F5C))
                    .then(if (initial != null) Modifier else Modifier.border(2.dp, Color(0xFF7A3CFF), CircleShape)),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    initial != null -> Text(initial, style = ts(32f, FontWeight.Bold, Color.White, 40f))
                    ringing -> Img("sim/phone_ring.svg", Modifier.size(36.dp))
                    else -> Img("sim/user.svg", Modifier.size(44.dp))
                }
            }
            if (ringing) Text("Panggilan Masuk", style = ts(13f, FontWeight.Medium, Color.White, 16f), modifier = Modifier.padding(top = 12.dp))
            Text(name, style = ts(if (initial != null) 22f else 26f, FontWeight.Bold, Color.White, 34f, letterSpacing = 0.5.sp), modifier = Modifier.padding(top = if (initial != null) 6.dp else 2.dp))
            if (status != null) Text(status, style = ts(13f, FontWeight.SemiBold, C.Secondary500, 16f), modifier = Modifier.padding(top = 2.dp))
            if (claim != null) Text(claim, style = ts(13f, FontWeight.Medium, C.Secondary500, 16f), modifier = Modifier.padding(top = 2.dp))
            if (caption != null) {
                Text(
                    caption,
                    style = ts(14f, FontWeight.Normal, Color.White, 21f).copy(fontStyle = FontStyle.Italic),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(start = 28.dp, end = 28.dp, top = 40.dp)
                        .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        }
        Row(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 150.dp),
            horizontalArrangement = Arrangement.spacedBy(if (mode == CallMode.INCOMING) 98.dp else 18.dp),
        ) {
            if (mode == CallMode.INCOMING) {
                CallButton("Tolak", "sim/hangup.svg", C.Red200, enabled, onReject)
                CallButton("Jawab", "sim/phone.svg", C.Green500, enabled, onAccept)
            } else {
                CallButton("Speaker", "sim/speaker_off.svg", Color(0xFF241C46), false) {}
                CallButton("Akhiri", "sim/hangup.svg", C.Red200, enabled, onEnd)
                CallButton("Mute", "sim/mic_off.svg", Color(0xFF241C46), false) {}
            }
        }
    }
}

@Composable
private fun CallButton(label: String, icon: String, bg: Color, enabled: Boolean, onClick: () -> Unit) {
    val ut = LocalUtHooks.current
    Column(
        Modifier.clip(RoundedCornerShape(12.dp)).clickable(enabled = enabled, role = Role.Button) {
            ut.markHit("call_$label")
            onClick()
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(72.dp).background(bg, CircleShape), contentAlignment = Alignment.Center) {
            Img(icon, Modifier.size(if (icon.contains("off")) 24.dp else 32.dp))
        }
        Text(label, style = ts(13f, FontWeight.Medium, Color.White, 16f))
    }
}

/* ---------- Notifikasi atas ---------- */
@Composable
fun BoxScope.SimToast(icon: String, text: String, red: Boolean = false) {
    AnimatedVisibility(
        visibleState = rememberEnter(),
        enter = slideInVertically { -it } + fadeIn(),
        modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).shadow(8.dp, RoundedCornerShape(6.dp)).background(Color.White, RoundedCornerShape(6.dp))
                .padding(horizontal = 12.dp).semantics { liveRegion = LiveRegionMode.Assertive },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.size(32.dp).background(if (red) Color(0xFFFFE8EA) else Color(0xFFEEF2F7), CircleShape), contentAlignment = Alignment.Center) {
                Img(icon, Modifier.size(18.dp))
            }
            Text(text, style = ts(14f, FontWeight.SemiBold, C.Neutral1000, 18f))
        }
    }
}

/* ---------- Bottom sheet keputusan ---------- */
enum class SheetIcon { LEARN, RETRY, NEXT }

@Composable
fun BoxScope.DecisionSheet(
    ok: Boolean,
    title: String,
    body: String,
    tip: String,
    action: String,
    onAction: () -> Unit,
    icon: SheetIcon = if (ok) SheetIcon.NEXT else SheetIcon.LEARN,
) {
    Scrim()
    AnimatedVisibility(
        visibleState = rememberEnter(),
        enter = slideInVertically { it },
        modifier = Modifier.align(Alignment.BottomCenter),
    ) {
        Column(
            Modifier.fillMaxWidth().background(C.SheetBg, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 15.dp, bottom = 24.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(40.dp, 4.dp).background(C.Primary100, RoundedCornerShape(4.dp)))
            Spacer(Modifier.height(18.dp))
            Img(if (ok) "sim/check_circle.svg" else "sim/x_circle.svg", Modifier.size(46.dp))
            Text(title, style = ts(19f, FontWeight.Bold, C.Neutral1000, 26f), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp))
            Text(body, style = ts(13.5f, FontWeight.Medium, Color(0xFF707070), 19f), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
            Row(
                Modifier.padding(top = 18.dp).fillMaxWidth().background(C.Lavender, RoundedCornerShape(8.dp)).padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Img("sim/bulb.svg", Modifier.size(20.dp))
                Text(tip, style = ts(12f, FontWeight.SemiBold, C.Primary500, 17f))
            }
            PrimaryButton(
                action, onAction, Modifier.padding(top = 18.dp).fillMaxWidth(),
                leading = when (icon) { SheetIcon.LEARN -> "sim/cap.svg"; SheetIcon.RETRY -> "sim/refresh.svg"; else -> null },
                trailing = if (icon == SheetIcon.NEXT) "sim/arrow_right.svg" else null,
            )
        }
    }
}

@Composable
private fun BoxScope.Scrim() {
    Box(
        Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.35f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
    )
}

/* ---------- Pop-up dialog ---------- */
@Composable
fun BoxScope.SimPopup(text: String, action: String, onAction: () -> Unit) {
    Scrim()
    AnimatedVisibility(rememberEnter(), enter = scaleIn(initialScale = 0.9f) + fadeIn(), modifier = Modifier.align(Alignment.Center)) {
        Column(
            Modifier.width(270.dp).background(Color.White, RoundedCornerShape(8.dp)).padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text, style = ts(14.5f, FontWeight.Medium, C.Neutral1000, 21f), textAlign = TextAlign.Center)
            PrimaryButton(action, onAction, Modifier.padding(top = 14.dp).fillMaxWidth(), height = 44.dp)
        }
    }
}

/* ---------- Halaman hasil akhir (FR-09) ---------- */
data class ResultData(
    val title: String,
    val subtitle: String,
    val listTitle: String,
    val list: List<String>,
    val tipsTitle: String,
    val tips: List<String>,
)

@Composable
fun ResultPage(ok: Boolean, header: String, data: ResultData, onClose: () -> Unit, onRetry: () -> Unit) {
    val ut = LocalUtHooks.current
    val scroll = rememberScrollState()
    LaunchedEffect(scroll.value, scroll.maxValue) {
        if (scroll.maxValue > 0) ut.onScrollDepth((scroll.value.toFloat() / scroll.maxValue) * 100f)
    }
    Column(Modifier.fillMaxSize().background(C.SheetBg)) {
        BackBar(header, onClose, height = 64.dp, titleSize = 15f)
        Column(
            Modifier.weight(1f).verticalScroll(scroll).navigationBarsPadding()
                .padding(start = 22.dp, end = 22.dp, top = 26.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(
                        if (ok) Brush.verticalGradient(listOf(C.Green500, Color(0xFF16A35A)))
                        else Brush.verticalGradient(listOf(Color(0xFFFF3A4C), C.Red200)),
                    )
                    .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.size(46.dp).background(Color.White.copy(alpha = 0.18f), CircleShape), contentAlignment = Alignment.Center) {
                    Img(if (ok) "sim/trophy.svg" else "sim/sad.svg", Modifier.size(24.dp))
                }
                Text(data.title, style = ts(20f, FontWeight.Bold, Color.White, 26f), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 16.dp))
                Text(data.subtitle, style = ts(13.5f, FontWeight.Medium, Color.White, 19f), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp))
            }
            ResultBox(
                bg = if (ok) Color(0xFFDDEFE6) else Color(0xFFF6EFE0),
                border = if (ok) Color(0xFF7FD7A8) else Color(0xFFF2A3A8),
                titleIcon = if (ok) "sim/check_circle.svg" else "sim/warn.svg",
                title = data.listTitle, titleColor = if (ok) C.Neutral1000 else C.Red200,
                items = data.list, itemIcon = if (ok) "sim/check.svg" else "sim/cross.svg",
            )
            ResultBox(
                bg = Color(0xFFF6EFE0), border = Color(0xFFF2D27A),
                titleIcon = "sim/bulb_yellow.svg", title = data.tipsTitle, titleColor = C.Neutral1000,
                items = data.tips, itemIcon = "sim/star.svg",
            )
            Spacer(Modifier.height(4.dp))
            if (ok || ut.isUtMode) PrimaryButton("Selesai", onClose, Modifier.fillMaxWidth())
            else PrimaryButton("Coba Lagi", onRetry, Modifier.fillMaxWidth(), leading = "sim/refresh.svg")
        }
    }
}

@Composable
private fun ResultBox(bg: Color, border: Color, titleIcon: String, title: String, titleColor: Color, items: List<String>, itemIcon: String) {
    Column(
        Modifier.fillMaxWidth().background(bg, RoundedCornerShape(10.dp)).border(1.dp, border, RoundedCornerShape(10.dp))
            .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Img(titleIcon, Modifier.size(16.dp))
            Text(title, style = ts(13.5f, FontWeight.SemiBold, titleColor, 18f))
        }
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items.forEach { t ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Img(itemIcon, Modifier.padding(top = 4.dp).size(11.dp))
                    Text(t, style = ts(13f, FontWeight.Medium, C.Neutral1000, 17f))
                }
            }
        }
    }
}
