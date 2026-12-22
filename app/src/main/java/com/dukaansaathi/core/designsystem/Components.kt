package com.dukaansaathi.core.designsystem

import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.ui.layout.layout
import com.dukaansaathi.core.i18n.tr
import kotlinx.coroutines.delay
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.semantics.password
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import com.dukaansaathi.ui.theme.Ds
import com.dukaansaathi.ui.theme.Mukta
import com.dukaansaathi.ui.theme.Yatra
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.Stroke
import com.dukaansaathi.core.model.Motif
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dukaansaathi.core.model.Art
import com.dukaansaathi.core.model.Distributor

@Composable
fun Avatar(initial: String, color: Color, size: Dp = 38.dp, faded: Boolean = false) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = if (faded) 0.55f else 1f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(initial, color = Color.White, fontFamily = Yatra, fontSize = (size.value * 0.52f).sp)
    }
}

/** Simple drawn pack, tinted per product. Replaced by real photos later. */
@Composable
fun ProductArt(art: Art, modifier: Modifier = Modifier) {
    Canvas(modifier.aspectRatio(1f)) {
        val u = size.width / 64f
        fun o(x: Float, y: Float) = Offset(x * u, y * u)
        fun sz(w: Float, h: Float) = Size(w * u, h * u)
        val biscuit = Color(0xFFDDB574)
        val biscuitDark = Color(0xFFBF9650)

        // Tile, then an upright packet with crimped ends and a white label.
        drawRoundRect(lerp(art.pack, Color.White, 0.78f), cornerRadius = CornerRadius(10 * u, 10 * u))
        drawRoundRect(art.pack, o(11f, 6f), sz(42f, 52f), CornerRadius(3 * u, 3 * u))
        val crimp = lerp(art.pack, Color.Black, 0.18f)
        drawRect(crimp, o(11f, 6f), sz(42f, 4f))
        drawRect(crimp, o(11f, 54f), sz(42f, 4f))
        for (i in 0..6) {
            drawLine(lerp(art.pack, Color.White, 0.35f), o(14f + i * 6f, 6.5f), o(14f + i * 6f, 9.5f), strokeWidth = 1f * u)
            drawLine(lerp(art.pack, Color.White, 0.35f), o(14f + i * 6f, 54.5f), o(14f + i * 6f, 57.5f), strokeWidth = 1f * u)
        }
        drawRoundRect(Color.White, o(14f, 14f), sz(36f, 30f), CornerRadius(3 * u, 3 * u))
        drawRoundRect(art.accent, o(14f, 47f), sz(36f, 4f), CornerRadius(1.5f * u, 1.5f * u))

        when (art.motif) {
            Motif.Round -> {
                drawCircle(biscuit, 11 * u, o(32f, 29f))
                drawCircle(biscuitDark, 8 * u, o(32f, 29f), style = Stroke(1f * u))
                for (i in 0 until 8) {
                    val ang = Math.toRadians(i * 45.0)
                    drawCircle(biscuitDark, 1.1f * u, o(32f + 5.2f * Math.cos(ang).toFloat(), 29f + 5.2f * Math.sin(ang).toFloat()))
                }
            }
            Motif.Square -> {
                drawRoundRect(biscuit, o(21f, 18f), sz(22f, 22f), CornerRadius(2 * u, 2 * u))
                for (r in 0..2) for (k in 0..2) drawCircle(biscuitDark, 1.3f * u, o(26f + k * 6f, 23f + r * 6f))
            }
            Motif.Butter -> {
                drawCircle(biscuit, 10 * u, o(30f, 32f))
                drawCircle(biscuitDark, 7 * u, o(30f, 32f), style = Stroke(1f * u))
                drawRoundRect(art.accent2, o(33f, 17f), sz(13f, 8f), CornerRadius(1.5f * u, 1.5f * u))
                drawLine(Color.White, o(35f, 19.5f), o(41f, 19.5f), strokeWidth = 1.2f * u)
            }
            Motif.Drop -> {
                val drop = Path().apply {
                    moveTo(32 * u, 17 * u)
                    cubicTo(40 * u, 27 * u, 42 * u, 31 * u, 42 * u, 34 * u)
                    cubicTo(42 * u, 40 * u, 37 * u, 42 * u, 32 * u, 42 * u)
                    cubicTo(27 * u, 42 * u, 22 * u, 40 * u, 22 * u, 34 * u)
                    cubicTo(22 * u, 31 * u, 24 * u, 27 * u, 32 * u, 17 * u)
                    close()
                }
                drawPath(drop, art.pack.copy(alpha = 0.35f))
                drawPath(drop, art.accent, style = Stroke(1.6f * u))
                drawCircle(Color.White, 2.2f * u, o(28f, 33f))
            }
            Motif.Sandwich -> {
                drawRoundRect(biscuit, o(19f, 19f), sz(26f, 8f), CornerRadius(3.5f * u, 3.5f * u))
                drawRoundRect(art.accent2, o(18f, 27f), sz(28f, 6f), CornerRadius(3 * u, 3 * u))
                drawRoundRect(biscuit, o(19f, 33f), sz(26f, 8f), CornerRadius(3.5f * u, 3.5f * u))
                for (k in 0..2) drawCircle(biscuitDark, 1f * u, o(25f + k * 7f, 23f))
            }
            Motif.TwoTone -> {
                drawCircle(Color(0xFFFFF6E3), 11 * u, o(32f, 29f))
                drawArc(art.accent2, 90f, 180f, true, o(21f, 18f), sz(22f, 22f))
                drawCircle(art.accent2, 11 * u, o(32f, 29f), style = Stroke(1f * u))
                drawCircle(Color(0xFFFFF6E3), 2.4f * u, o(27f, 29f))
                drawCircle(art.accent2, 2.4f * u, o(37f, 29f))
            }
            Motif.Cake -> {
                drawRoundRect(Color(0xFFF1D9A0), o(19f, 24f), sz(26f, 14f), CornerRadius(2 * u, 2 * u))
                drawRoundRect(art.accent2, o(18f, 19f), sz(28f, 7f), CornerRadius(3 * u, 3 * u))
                if (art.pack == Color(0xFFA58BD0)) {
                    drawCircle(Color(0xFFD9695A), 2f * u, o(25f, 22.5f))
                    drawCircle(Color(0xFF6FAF77), 2f * u, o(32f, 22.5f))
                    drawCircle(Color(0xFFD9695A), 2f * u, o(39f, 22.5f))
                } else {
                    drawRect(art.accent2, o(23f, 26f), sz(3f, 5f))
                    drawRect(art.accent2, o(35f, 26f), sz(3f, 7f))
                }
            }
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 64.dp,
    fontSize: TextUnit = 24.sp,
    loading: Boolean = false,
    color: Color = Ds.Primary,
) {
    // Tonal: a pale wash of the colour, a mid-tone outline and a deepened label.
    val container = androidx.compose.ui.graphics.lerp(Color.White, color, 0.15f)
    val outline = androidx.compose.ui.graphics.lerp(Color.White, color, 0.6f)
    val label = androidx.compose.ui.graphics.lerp(color, Color.Black, 0.3f)
    val active = enabled || loading
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(height),
        enabled = enabled && !loading,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.5.dp, if (active) outline else outline.copy(alpha = 0.5f)),
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = label,
            // Full colour while working, faded only when there is nothing to do yet.
            disabledContainerColor = if (loading) container else container.copy(alpha = 0.5f),
            disabledContentColor = if (loading) label else label.copy(alpha = 0.5f),
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(
                Modifier.size(30.dp).semantics { contentDescription = tr("Please wait", "कृपया रुकें") },
                color = label,
                strokeWidth = 3.dp,
            )
        } else {
            Text(text, fontSize = fontSize, fontWeight = FontWeight.Bold)
        }
    }
}

/** A circular loader for content that is still coming from the server. */
@Composable
fun Loader(modifier: Modifier = Modifier, size: Dp = 44.dp) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            Modifier.size(size).semantics { contentDescription = tr("Loading", "लोड हो रहा है") },
            color = Ds.Primary,
            strokeWidth = 4.dp,
        )
    }
}

@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
    fontSize: TextUnit = 22.sp,
    leading: (@Composable () -> Unit)? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(height),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(2.5.dp, Ds.Primary),
        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Ds.Primary),
    ) {
        leading?.invoke()
        Text(text, fontSize = fontSize, fontWeight = FontWeight.Bold)
    }
}

/** Count stepper (peti or bundle): separate remove and add buttons. Big targets, no typing. */
@Composable
fun Stepper(qty: Int, name: String, unit: String, onChange: (Int) -> Unit, size: Dp = 48.dp, outline: Color = Ds.Ink) {
    val shape = RoundedCornerShape(12.dp)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            Modifier
                .size(size)
                .clip(shape)
                .background(Color.White)
                .border(1.5.dp, outline, shape)
                .semantics { contentDescription = tr("Remove one $unit of $name", "$name का एक $unit घटाएँ") }
                .clickable { onChange(qty - 1) },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Rounded.Remove, null, Modifier.size(24.dp)) }
        Box(Modifier.widthIn(min = 36.dp), contentAlignment = Alignment.Center) {
            Text("$qty", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            Modifier
                .size(size)
                .clip(shape)
                .background(Ds.Primary)
                .semantics { contentDescription = tr("Add one $unit of $name", "$name का एक $unit बढ़ाएँ") }
                .clickable { onChange(qty + 1) },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Rounded.Add, null, Modifier.size(24.dp), tint = Color.White) }
    }
}

/** Cart icon for the top of a screen; the badge shows how many products are in the cart. */
@Composable
fun CartButton(products: Int, onClick: () -> Unit, modifier: Modifier = Modifier, small: Boolean = false, raised: Boolean = false) {
    Box(
        modifier
            .size(if (raised) 46.dp else if (small) 40.dp else 52.dp)
            .then(if (raised) Modifier.shadow(3.dp, RoundedCornerShape(12.dp)) else Modifier)
            .clip(RoundedCornerShape(if (small) 12.dp else 14.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .semantics { contentDescription = if (products == 0) tr("Cart, empty", "कार्ट, खाली") else tr("Cart, $products products", "कार्ट, $products सामान") },
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Outlined.ShoppingCart, null, Modifier.size(if (small) 23.dp else 30.dp))
        if (products > 0) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = if (small) 2.dp else 4.dp, end = if (small) 2.dp else 4.dp)
                    .defaultMinSize(minWidth = if (small) 19.dp else 22.dp, minHeight = if (small) 19.dp else 22.dp)
                    .clip(CircleShape)
                    .background(Ds.Primary),
                contentAlignment = Alignment.Center,
            ) { Text("$products", color = Color.White, fontSize = if (small) 12.sp else 14.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

/** Shows who the shop is ordering from. Tapping opens the distributor sheet. */
@Composable
fun DistributorChip(distributor: Distributor, onClick: () -> Unit, compact: Boolean = false, small: Boolean = false, raised: Boolean = false, modifier: Modifier = Modifier) {
    Row(
        modifier
            .then(if (raised) Modifier.shadow(3.dp, RoundedCornerShape(14.dp)) else Modifier)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .heightIn(min = if (raised) 46.dp else if (small) 40.dp else if (compact) 48.dp else 52.dp)
            .padding(start = if (raised) 6.dp else if (small) 5.dp else if (compact) 6.dp else 8.dp, end = if (raised) 10.dp else if (small) 8.dp else 12.dp, top = 4.dp, bottom = 4.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = tr("Ordering from ${distributor.name}. Change distributor", "${distributor.name} से ऑर्डर। वितरक बदलें")
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (small) 6.dp else if (compact) 8.dp else 10.dp),
    ) {
        Avatar(distributor.initial, distributor.color, if (raised) 34.dp else if (small) 28.dp else if (compact) 34.dp else 38.dp)
        Text(distributor.name, fontSize = if (raised) 19.sp else if (small) 17.sp else if (compact) 20.sp else 21.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Icon(Icons.Rounded.KeyboardArrowDown, null, Modifier.size(if (small) 18.dp else if (compact) 20.dp else 22.dp))
    }
}

/** [icon] is the outline; [selectedIcon] the filled one shown on the current tab. */
enum class Tab(val route: String, private val english: String, private val hindi: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    Home("home", "Home", "होम", Icons.Outlined.Home, Icons.Filled.Home),
    Catalogue("catalogue", "Catalogue", "सामान", Icons.AutoMirrored.Outlined.MenuBook, Icons.AutoMirrored.Filled.MenuBook),
    Orders("orders", "Orders", "ऑर्डर", Icons.Outlined.ContentPaste, Icons.Filled.ContentPaste),
    Account("account", "Account", "खाता", Icons.Outlined.PersonOutline, Icons.Filled.Person);

    val label: String get() = tr(english, hindi)
}

@Composable
fun BottomNav(current: Tab, onSelect: (Tab) -> Unit) {
    Column(Modifier.background(Color.White).navigationBarsPadding()) {
        HorizontalDivider(color = Ds.Line)
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            Tab.entries.forEach { tab ->
                val selected = tab == current
                val tint = if (selected) Ds.Primary else Ds.Sub
                Column(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 68.dp)
                        .clickable { onSelect(tab) }
                        .drawBehind { if (selected) drawRect(Ds.Gold, size = Size(size.width, 4.dp.toPx())) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(if (selected) tab.selectedIcon else tab.icon, null, Modifier.size(30.dp), tint = tint)
                    Text(
                        tab.label,
                        color = tint,
                        fontSize = 16.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

const val PIN_LENGTH = 4

/** One writing line per digit (a PIN has 4, a reset code 6); a dot, or the digit when [reveal], appears on each one entered. */
@Composable
fun PinBlanks(value: String, length: Int = PIN_LENGTH, reveal: Boolean = false) {
    val blink = rememberInfiniteTransition(label = "cursor").animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(530, easing = LinearEasing), RepeatMode.Reverse),
        label = "cursorAlpha",
    )
    Row(
        Modifier
            .fillMaxWidth()
            .semantics { contentDescription = tr("${value.length} of $length digits entered", "$length में से ${value.length} अंक डाले") },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        repeat(length) { i ->
            val filled = i < value.length
            val lineColor = if (filled) Ds.Ink else Color(0xFF8E8E8E)
            Box(
                Modifier
                    .weight(1f)
                    .height(50.dp)
                    .drawBehind {
                        val w = 4.dp.toPx()
                        drawRect(lineColor, Offset(0f, size.height - w), Size(size.width, w))
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (filled && reveal) Text(value[i].toString(), fontSize = 34.sp, fontWeight = FontWeight.Bold)
                else if (filled) Box(Modifier.size(20.dp).clip(CircleShape).background(Ds.Ink))
                else if (i == value.length) Box(
                    Modifier.width(2.5.dp).height(30.dp).graphicsLayer { alpha = blink.value }.background(Ds.Primary),
                )
            }
        }
    }
}

/**
 * The PIN boxes, typed with the phone's own number keyboard. The text field is invisible and sits over
 * the boxes, so tapping them brings the keyboard back. The view model empties [value] after a wrong PIN.
 */
@Composable
fun PinInput(
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = PIN_LENGTH,
    onDone: () -> Unit = {},
    // Goes on by itself once the last digit is typed, for keyboards with no Done key. Not for risky steps.
    autoDone: Boolean = false,
) {
    val focus = remember { FocusRequester() }
    // Held here so every key press shows at once; the view model answers a frame late.
    var text by remember { mutableStateOf(value) }
    LaunchedEffect(value) { if (value.isEmpty()) text = "" }
    LaunchedEffect(Unit) { focus.requestFocus() }
    var reveal by remember { mutableStateOf(false) }
    var filled by remember { mutableStateOf(0) }
    LaunchedEffect(filled) {
        if (filled > 0) {
            delay(180) // long enough to see the last digit land
            onDone()
        }
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) {
            PinBlanks(text, length, reveal)
            BasicTextField(
                value = text,
                onValueChange = { typed ->
                    val clean = typed.filter(Char::isDigit).take(length)
                    if (clean != text) {
                        text = clean
                        onChange(clean)
                        if (autoDone && clean.length == length) filled++
                    }
                },
                modifier = Modifier.matchParentSize().focusRequester(focus).semantics { password(); contentDescription = tr("PIN", "पिन") },
                singleLine = true,
                textStyle = TextStyle(color = Color.Transparent),
                cursorBrush = SolidColor(Color.Transparent),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                // The keyboard's Done key does what the button below does, instead of only closing the keyboard.
                keyboardActions = KeyboardActions(onDone = { onDone() }),
            )
        }
        Box(
            Modifier
                .padding(start = 8.dp)
                .size(48.dp)
                .clickable { reveal = !reveal }
                .semantics { contentDescription = if (reveal) tr("Hide digits", "अंक छिपाएँ") else tr("Show digits", "अंक दिखाएँ") },
            contentAlignment = Alignment.Center,
        ) {
            Icon(if (reveal) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, null, Modifier.size(30.dp), tint = Ds.Sub)
        }
    }
}

/** Icon for the Cart's payment chip lives here so screens share one import. */
val WalletIcon: ImageVector = Icons.Outlined.AccountBalanceWallet

/** Pull down to reload. The spinner uses the app's own soft colours. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun PullToRefresh(refreshing: Boolean, onRefresh: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val state = androidx.compose.material3.pulltorefresh.rememberPullToRefreshState()
    androidx.compose.material3.pulltorefresh.PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        indicator = {
            androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.Indicator(
                state = state,
                isRefreshing = refreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = Color.White,
                color = Ds.Primary,
            )
        },
        content = { content() },
    )
}

/** Mukta leaves a lot of air above and below a line; this takes [by] off each side. */
fun Modifier.trimLine(by: Dp) = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val cut = by.roundToPx()
    layout(placeable.width, placeable.height - 2 * cut) { placeable.place(0, -cut) }
}
