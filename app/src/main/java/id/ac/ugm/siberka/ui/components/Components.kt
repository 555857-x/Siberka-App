package id.ac.ugm.siberka.ui.components

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import coil3.compose.AsyncImage
import id.ac.ugm.siberka.ui.theme.C
import id.ac.ugm.siberka.ui.theme.Inter
import id.ac.ugm.siberka.ui.theme.ts
import id.ac.ugm.siberka.ui.ut.LocalUtHooks

/** Gambar dari `assets/img/<name>` (SVG dirender Coil + AndroidSVG, PNG langsung). */
@Composable
fun Img(
    name: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.FillBounds,
    description: String? = null,
) {
    AsyncImage(
        model = "file:///android_asset/img/$name",
        contentDescription = description,
        modifier = modifier,
        contentScale = contentScale,
    )
}

/** Atur warna ikon status bar: [light] = ikon putih (untuk latar gelap/ungu). */
@Composable
fun StatusBarIcons(light: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !light
            isAppearanceLightNavigationBars = !light
        }
    }
}

/** Layar polos dengan latar penuh (termasuk di balik status bar). */
@Composable
fun Screen(
    bg: Color,
    lightIcons: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    StatusBarIcons(lightIcons)
    Box(
        modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        content = content,
    )
}

/** Tombol utama 48dp (Inter SemiBold 16). */
@Composable
fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = C.Blue500,
    textColor: Color = Color.White,
    height: Dp = 48.dp,
    textStyle: TextStyle = ts(16f, FontWeight.SemiBold, textColor, 20f, Inter),
    leading: String? = null,
    trailing: String? = null,
    border: Color? = null,
) {
    val ut = LocalUtHooks.current
    Row(
        modifier
            .height(height)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(RoundedCornerShape(12.dp))
            .background(color)
            .let { if (border != null) it.border(1.5.dp, border, RoundedCornerShape(12.dp)) else it }
            .clickable(enabled = enabled, role = Role.Button) {
                ut.markHit("btn_$label")
                onClick()
            }
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) { Img(leading, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
        androidx.compose.material3.Text(label, style = textStyle.copy(color = textColor))
        if (trailing != null) { Spacer(Modifier.width(8.dp)); Img(trailing, Modifier.size(20.dp)) }
    }
}

/** Header ungu 80dp dengan tombol kembali (layar fitur & simulasi). */
@Composable
fun BackBar(
    title: String,
    onBack: () -> Unit,
    red: Boolean = false,
    height: Dp = 80.dp,
    titleSize: Float = 17.2f,
) {
    val bg = if (red) C.Red200 else C.Primary500
    StatusBarIcons(light = true)
    Row(
        Modifier
            .fillMaxWidth()
            .background(bg)
            .statusBarsPadding()
            .height(height)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BackButton(onBack, "arrow_up_white.svg")
        Spacer(Modifier.width(13.dp))
        androidx.compose.material3.Text(title, style = ts(titleSize, FontWeight.Bold, C.WhiteSoft, titleSize * 1.5f), maxLines = 1)
    }
}

@Composable
fun BackButton(onBack: () -> Unit, icon: String) {
    val ut = LocalUtHooks.current
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button) {
                ut.markHit("btn_back")
                onBack()
            }
            .semantics { contentDescription = "Kembali" },
        contentAlignment = Alignment.Center,
    ) {
        Img(icon, Modifier.size(25.7.dp).rotate(-90f))
    }
}

/** Header ungu "Ikon  Judul — Subjudul" (Kawal / Berdaya). */
@Composable
fun SectionBar(icon: String, iconW: Dp, iconH: Dp, title: String, subtitle: String) {
    StatusBarIcons(light = true)
    Row(
        Modifier
            .fillMaxWidth()
            .background(C.Primary500)
            .statusBarsPadding()
            .height(80.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        val style = ts(16.074f, FontWeight.Bold, C.WhiteSoft, 24.111f)
        Img(icon, Modifier.size(iconW, iconH))
        androidx.compose.material3.Text(title, style = style)
        Box(Modifier.size(8.8.dp, 1.5.dp).background(C.WhiteSoft, RoundedCornerShape(1.dp)))
        androidx.compose.material3.Text(subtitle, style = style)
    }
}

enum class Tab(val route: String, val label: String, val on: String, val off: String, val w: Dp, val h: Dp) {
    KAWAL("kawal", "Kawal", "nav_kawal.svg", "nav_kawal_off.svg", 22.2.dp, 27.13.dp),
    BERDAYA("berdaya", "Berdaya", "nav_berdaya_on.svg", "nav_berdaya_off.svg", 28.84.dp, 28.68.dp),
    SIAGA("siaga", "Siaga", "nav_siaga_on.svg", "nav_siaga_off.svg", 25.dp, 28.dp),
}

/** Bottom navigation 3 tab (FR-03). */
@Composable
fun BottomNav(active: Tab, onSelect: (Tab) -> Unit) {
    val ut = LocalUtHooks.current
    Box(
        Modifier
            .fillMaxWidth()
            .background(C.NavBg)
            .navigationBarsPadding()
            .height(82.dp),
    ) {
        Row(Modifier.fillMaxSize()) {
            Tab.entries.forEach { t ->
                val on = t == active
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable(role = Role.Tab) {
                            ut.markHit("nav_${t.route}")
                            if (!on) onSelect(t)
                        }
                        .semantics { contentDescription = t.label },
                ) {
                    if (on) Box(Modifier.fillMaxWidth().height(4.dp).background(C.Primary500))
                    Img(
                        if (on) t.on else t.off,
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 26.dp)
                            .size(t.w, t.h),
                    )
                }
            }
        }
    }
}

/** Kerangka tab utama: app bar + konten scroll + bottom nav. */
@Composable
fun TabScaffold(
    active: Tab,
    onTab: (Tab) -> Unit,
    topBar: @Composable () -> Unit,
    contentPadding: PaddingValues,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scroll = rememberScrollState()
    val ut = LocalUtHooks.current
    LaunchedEffect(scroll.value, scroll.maxValue) {
        if (scroll.maxValue > 0) {
            val pct = (scroll.value.toFloat() / scroll.maxValue.toFloat()) * 100f
            ut.onScrollDepth(pct)
        }
    }
    Column(Modifier.fillMaxSize().background(Color.White)) {
        topBar()
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scroll)
                .padding(contentPadding),
            content = content,
        )
        BottomNav(active, onTab)
    }
}

/** Kotak ikon biru muda 47dp. */
@Composable
fun IconTile(icon: String, w: Dp, h: Dp, bg: Color = C.Secondary200, size: Dp = 47.115.dp, radius: Dp = 4.167.dp) {
    Box(Modifier.size(size).background(bg, RoundedCornerShape(radius)), contentAlignment = Alignment.Center) {
        Img(icon, Modifier.size(w, h))
    }
}

/** Kolom input bergaya Figma (border biru muda, ikon kiri). */
@Composable
fun InputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    icon: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Done,
    onDone: () -> Unit = {},
    enabled: Boolean = true,
    borderColor: Color = C.Secondary200,
    singleLine: Boolean = true,
    label: String = placeholder,
) {
    var focused by remember { mutableStateOf(false) }
    val ut = LocalUtHooks.current
    Row(
        modifier
            .heightIn(min = 48.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .border(1.5.dp, if (focused) C.Primary500 else borderColor, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) Img(icon, Modifier.size(24.dp))
        val style = ts(13f, FontWeight.SemiBold, C.Neutral1000, 18f)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            maxLines = if (singleLine) 1 else 4,
            textStyle = style,
            cursorBrush = SolidColor(C.Primary500),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(onDone = { onDone() }, onSend = { onDone() }, onGo = { onDone() }),
            modifier = Modifier
                .weight(1f)
                .onFocusChanged {
                    focused = it.isFocused
                    if (it.isFocused) ut.markHit("input_$label")
                }
                .semantics { contentDescription = label },
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) androidx.compose.material3.Text(placeholder, style = style.copy(color = C.Neutral300))
                    inner()
                }
            },
        )
    }
}

/** Kartu putih dengan bayangan halus. */
@Composable
fun Card(
    modifier: Modifier = Modifier,
    bg: Color = Color.White,
    radius: Dp = 12.dp,
    border: Color? = null,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 1.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    val ut = LocalUtHooks.current
    Box(
        modifier
            .shadow(elevation, shape, ambientColor = Color(0x0A1B1C1D), spotColor = Color(0x0A1B1C1D))
            .background(bg, shape)
            .let { if (border != null) it.border(borderWidth, border, shape) else it }
            .clip(shape)
            .let {
                if (onClick != null) it.clickable(role = Role.Button) {
                    ut.markHit("card_click")
                    onClick()
                } else it
            },
        content = content,
    )
}

@Composable
fun RowScope.Fill() = Spacer(Modifier.weight(1f))

@Composable
fun ColumnScope.Fill() = Spacer(Modifier.weight(1f))
