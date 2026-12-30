package com.dukaansaathi.feature.home

import kotlin.math.roundToInt
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.layout.Layout
import com.dukaansaathi.core.designsystem.PullToRefresh
import com.dukaansaathi.core.i18n.tr
import com.dukaansaathi.core.designsystem.ErrorSheet
import androidx.compose.ui.platform.LocalContext
import android.net.Uri
import android.content.Intent
import com.dukaansaathi.core.designsystem.*
import com.dukaansaathi.core.model.*
import com.dukaansaathi.domain.cart.pieces
import com.dukaansaathi.ui.theme.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.dukaansaathi.core.i18n.dayText
import com.dukaansaathi.core.i18n.AppLanguage
import androidx.compose.ui.Alignment
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(vm: HomeViewModel, onAddDistributor: () -> Unit, onOpenCart: () -> Unit, onOpenOrder: (String) -> Unit, onOrder: () -> Unit, onViewOrders: () -> Unit) {
    val state by vm.collectAsState()
    LaunchedEffect(Unit) { vm.refresh() }
    var sheetOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    ErrorSheet(state.error, vm::refresh)
    val distributor = state.distributor
    if (distributor == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            if (state.loading) PageSkeleton(products = false, Modifier.weight(1f))
            else NoDistributor(state.distributors.isNotEmpty(), state.error, vm::refresh, onAddDistributor, Modifier.weight(1f))
        }
        return
    }
    val active = state.activeOrder
    // The order card is tall and hangs well over the band; the short "no order" card only a little.
    val cardOver = if (active != null) CARD_OVER_BAND else SHORT_CARD_OVER

    Column(Modifier.fillMaxSize().background(Cream)) {
        // The whole page scrolls as one, so a pull from the top band reloads it.
        PullToRefresh(state.loading, vm::refresh, Modifier.weight(1f)) {
        // Stays behind the clock and battery, so scrolled cards do not run into them.
        Box(Modifier.zIndex(1f).fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(Ds.Gold))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Header band: who I am and who I order from. The order card hangs over its lower edge.
        Column(
            Modifier
                .fillMaxWidth()
                .background(Ds.Gold)
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = (cardOver + CARD_GAP).dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                // Both are white raised tiles on the band, so they read as buttons.
                DistributorChip(distributor, small = true, raised = true, onClick = { sheetOpen = true })
                Spacer(Modifier.weight(1f))
                CartButton(state.cartProducts, onOpenCart, small = true, raised = true)
            }
            Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(headline(active?.status, state.history.isEmpty()), Modifier.weight(1f), fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                LanguageButton()
            }
        }

        val callDistributor = {
            // The dialer opens with the number filled in; the shopkeeper presses call.
            val number = distributor.phone.filter { it.isDigit() }.takeLast(10)
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91$number")))
        }
        if (active != null) {
            ActiveOrderCard(active, distributor.phone.isNotEmpty(), callDistributor, { onOpenOrder(active.id) }, Modifier.pullUp(cardOver.dp).padding(horizontal = 16.dp))
        } else {
            Column(
                Modifier.pullUp(cardOver.dp).padding(horizontal = 16.dp).fillMaxWidth().clip(CardShape).background(Color.White).border(1.dp, CardLine, CardShape).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(distributor.name, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Text(if (state.history.isEmpty()) tr("No orders yet", "अभी कोई ऑर्डर नहीं") else tr("All done", "सब पूरा"), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(tr("Tap Order new stock to start.", "शुरू करने के लिए नया ऑर्डर करें दबाएँ।"), fontSize = 18.sp, color = Ds.Sub)
            }
        }

        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 16.dp)) {
            Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Your orders", "आपके ऑर्डर"), Modifier.weight(1f).padding(horizontal = 4.dp), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                if (state.history.isNotEmpty()) TextAction(tr("View all", "सभी देखें"), onViewOrders)
            }
            // Only the latest few here; the Orders screen has the rest.
            val shown = state.history.take(3)
            if (shown.isEmpty() && state.loading) {
                OrderSkeletons()
            } else if (shown.isEmpty()) {
                Text(tr("No orders here.", "यहाँ कोई ऑर्डर नहीं।"), Modifier.padding(horizontal = 8.dp, vertical = 12.dp), fontSize = 20.sp, color = Ds.Sub)
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                shown.forEach { o -> OrderRow(o, distributor.name) { onOpenOrder(o.id) } }
            }
        }
        }
        }

        // Stays put while the page scrolls, 16dp above the bottom bar.
        PrimaryButton(
            tr("Order new stock", "नया ऑर्डर करें"),
            onOrder,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp),
            height = 64.dp,
            fontSize = 24.sp,
        )
    }

    if (sheetOpen) {
        DistributorSheet(state.distributors, distributor.id, onSelect = vm::selectDistributor, onDismiss = { sheetOpen = false }, onAdd = {
            sheetOpen = false
            onAddDistributor()
        })
    }
}

private val Cream = Color(0xFFF6F1E4)
private val CardLine = Color(0xFFD6CDB8)
private val Wash = Color(0xFFEFE6CC)
private val Track = Color(0xFFC9C9C9)
private val Pending = Color(0xFFA8A8A8)
private val CardShape = RoundedCornerShape(18.dp)

/** How much of the yellow band the card covers, and the yellow left between the headline and the card. */
private const val CARD_OVER_BAND = 180
private const val SHORT_CARD_OVER = 48
private const val CARD_GAP = 16

/** Moves a child up over what is above it, and lets the next one start right under it. */
private fun Modifier.pullUp(amount: Dp) = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    // Never more than the card's own height: a negative height crashes the screen.
    val up = amount.roundToPx().coerceAtMost(placeable.height)
    layout(placeable.width, placeable.height - up) { placeable.place(0, -up) }
}

private fun headline(status: OrderStatus?, noOrders: Boolean): String = when (status) {
    null -> if (noOrders) tr("Ready for your first order", "पहले ऑर्डर के लिए तैयार") else tr("Ready to order", "ऑर्डर के लिए तैयार")
    OrderStatus.Placed -> tr("Order placed", "ऑर्डर मिल गया")
    OrderStatus.Confirmed -> tr("Order confirmed", "ऑर्डर पक्का हुआ")
    OrderStatus.Packed -> tr("Order packed", "ऑर्डर पैक हुआ")
    else -> tr("Order on the way", "ऑर्डर रास्ते में है")
}

private fun explainer(status: OrderStatus): String = when (status) {
    OrderStatus.Placed -> tr("Waiting for the distributor to confirm", "वितरक के पक्का करने का इंतज़ार")
    OrderStatus.Confirmed -> tr("Confirmed. It will be packed soon", "पक्का हो गया। जल्द पैक होगा")
    OrderStatus.Packed -> tr("Packed and ready to leave", "पैक है, निकलने को तैयार")
    else -> tr("On its way to you", "आपके पास आ रहा है")
}

/** The latest open order: where it is on the five-step line, and a way to call if it is urgent. */
@Composable
private fun ActiveOrderCard(order: Order, canCall: Boolean, onCall: () -> Unit, onClick: () -> Unit, modifier: Modifier) {
    Column(
        modifier.fillMaxWidth().clip(CardShape).background(Color.White).border(1.dp, CardLine, CardShape).clickable(onClick = onClick).padding(16.dp),
    ) {
        Text(tr("Order ${order.number}", "ऑर्डर ${order.number}"), fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(explainer(order.status), Modifier.padding(top = 2.dp, bottom = 16.dp), fontSize = 18.sp, color = Ds.Sub, lineHeight = 24.sp)
        ProgressLine(order)
        Row(
            Modifier.padding(top = 16.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Wash).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                tr("No need to call. We will tell you about every step.", "फ़ोन की ज़रूरत नहीं। हर कदम की ख़बर हम देंगे।"),
                Modifier.weight(1f), fontSize = 17.sp, lineHeight = 23.sp,
            )
            if (canCall) CallButton(onCall)
        }
    }
}

/** Five dots joined by a line: green where it has been, amber on the way to the next. */
@Composable
private fun ProgressLine(order: Order) {
    val step = order.status.step // steps before this index are done; this one is awaited
    val steps = listOf(OrderStatus.Placed, OrderStatus.Confirmed, OrderStatus.Packed, OrderStatus.OnTheWay, OrderStatus.Delivered)
    Row(
        Modifier.fillMaxWidth().drawBehind {
            val y = 11.dp.toPx()
            val width = 2.dp.toPx()
            fun cx(i: Int) = size.width / 5f * (i + 0.5f)
            drawLine(Track, Offset(cx(0), y), Offset(cx(4), y), width)
            val last = step.coerceIn(0, 4) // the awaited dot: green runs up to it, amber leaves it
            if (last > 0) drawLine(Ds.Green, Offset(cx(0), y), Offset(cx(last), y), width)
            if (step < 5) drawLine(Ds.Amber, Offset(cx(last), y), Offset((cx(last) + cx(last + 1)) / 2f, y), width)
        },
    ) {
        steps.indices.forEach { i ->
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                val dot = Modifier.size(22.dp).clip(CircleShape)
                when {
                    i < step -> Box(dot.background(Ds.Green), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Check, null, Modifier.size(15.dp), tint = Color.White) }
                    i == step -> Box(dot.background(Color.White).border(6.dp, Ds.Amber, CircleShape))
                    else -> Box(dot.background(Color.White).border(2.dp, Pending, CircleShape))
                }
            }
        }
    }

    // Only the ends and where the order is now are named. With the last step awaited, the one
    // before it is named too, or an order on the way would not say so.
    val named = listOfNotNull(0, step, (step - 1).takeIf { step == steps.lastIndex }, steps.lastIndex).distinct().sorted()
    StepLabels(named, steps.size) {
        named.forEach { i ->
            val reached = i <= step
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    steps[i].label, fontSize = 13.sp, lineHeight = 16.sp, textAlign = TextAlign.Center,
                    fontWeight = if (reached) FontWeight.SemiBold else FontWeight.Normal, color = if (reached) Ds.Ink else Ds.Sub,
                )
                val note = when (i) {
                    0 -> dayText(order.placedAt)
                    step -> tr("waiting", "इंतज़ार")
                    else -> ""
                }
                if (note.isNotEmpty()) Text(note, fontSize = 12.sp, lineHeight = 15.sp, color = Ds.Sub, textAlign = TextAlign.Center)
            }
        }
    }
}

/**
 * Puts each label under its dot, then moves it as far as needed to stay inside the card and clear
 * of its neighbours, so narrow phones and large fonts do not crowd them.
 */
@Composable
private fun StepLabels(positions: List<Int>, count: Int, content: @Composable () -> Unit) {
    Layout(content, Modifier.fillMaxWidth().padding(top = 4.dp)) { measurables, constraints ->
        val width = constraints.maxWidth
        val gap = 8.dp.roundToPx()
        val most = (width - gap * (measurables.size - 1)) / measurables.size
        val labels = measurables.map { it.measure(Constraints(maxWidth = most)) }
        val x = IntArray(labels.size) { k ->
            val centre = width * (positions[k] + 0.5f) / count
            (centre - labels[k].width / 2f).roundToInt().coerceIn(0, width - labels[k].width)
        }
        // Right to left keeps each clear of the next, then left to right of the one before.
        for (k in x.lastIndex - 1 downTo 0) x[k] = minOf(x[k], x[k + 1] - gap - labels[k].width)
        for (k in x.indices) x[k] = maxOf(x[k], if (k == 0) 0 else x[k - 1] + labels[k - 1].width + gap)
        layout(width, labels.maxOf { it.height }) {
            labels.forEachIndexed { k, label -> label.place(x[k], 0) }
        }
    }
}

/** The phone sign in a tinted circle. */
@Composable
private fun CallButton(onClick: () -> Unit) {
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(lerp(Color.White, Ds.Primary, 0.15f))
            .border(1.5.dp, lerp(Color.White, Ds.Primary, 0.6f), CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = tr("Call the distributor", "वितरक को फ़ोन करें") },
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Rounded.Phone, null, Modifier.size(22.dp), tint = lerp(Ds.Primary, Color.Black, 0.3f))
    }
}

/** Just the words and an arrow, with a full-size touch area. */
@Composable
private fun TextAction(text: String, onClick: () -> Unit) {
    val label = lerp(Ds.Primary, Color.Black, 0.3f)
    Row(
        Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(start = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = label)
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, Modifier.size(22.dp), tint = label)
    }
}

/** A white button with a mid-tone border, for the quiet actions on a card. */
@Composable
private fun OutlinedAction(text: String, onClick: () -> Unit, arrow: Boolean = false) {
    val outline = androidx.compose.ui.graphics.lerp(Color.White, Ds.Primary, 0.6f)
    val label = androidx.compose.ui.graphics.lerp(Ds.Primary, Color.Black, 0.3f)
    val shape = RoundedCornerShape(10.dp)
    Row(
        Modifier.heightIn(min = 34.dp).clip(shape).background(Color.White).border(1.5.dp, outline, shape).clickable(onClick = onClick).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(text, Modifier.trimLine(4.dp), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = label)
        if (arrow) Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, Modifier.size(18.dp), tint = label)
    }
}

/** One order: number, date, size, where it stands, what is in it, who it is from, and a way in. */
@Composable
private fun OrderRow(order: Order, distributorName: String, onOpen: () -> Unit) {
    val lines = order.lines
    val shape = RoundedCornerShape(16.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(Color.White).border(1.dp, CardLine, shape).clickable(onClick = onOpen).padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(order.number, Modifier.weight(1f).trimLine(6.dp), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ds.Primary)
            Text(pieces(order.pcs), Modifier.trimLine(6.dp), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        Row(Modifier.padding(top = 2.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(order.date, Modifier.trimLine(4.dp), fontSize = 17.sp, color = Ds.Sub, maxLines = 1)
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) { StatusPill(order.status) }
        }
        Row(Modifier.padding(top = 6.dp).fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (lines.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val count = if (lines.size == 1) tr("1 item", "1 सामान") else tr("${lines.size} items", "${lines.size} सामान")
                        Text(count, Modifier.padding(end = 4.dp).trimLine(4.dp), fontSize = 17.sp)
                        // One product has room for its number of packets; more show as pictures only.
                        lines.take(3).forEach { ProductArt(it.art, Modifier.size(28.dp).clip(RoundedCornerShape(8.dp))) }
                        if (lines.size == 1) Text("x${lines[0].pcs}", fontSize = 17.sp)
                        if (lines.size > 3) Text("+${lines.size - 3}", fontSize = 16.sp, color = Ds.Sub)
                    }
                }
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = Ds.Sub)) { append(tr("Distributor: ", "वितरक: ")) }
                        append(distributorName)
                    },
                    fontSize = 16.sp, lineHeight = 21.sp, modifier = Modifier.trimLine(3.dp),
                )
            }
            OutlinedAction(tr("View order", "ऑर्डर देखें"), onOpen, arrow = true)
        }
    }
}

/** The status and what it means for the shop, in one tinted line. */
@Composable
private fun StatusPill(status: OrderStatus) {
    val note = when (status) {
        OrderStatus.Placed -> tr("Waiting to confirm", "पक्का होना बाकी")
        OrderStatus.Confirmed -> tr("Will be packed", "पैक होगा")
        OrderStatus.Packed -> tr("Ready to leave", "निकलने को तैयार")
        OrderStatus.OnTheWay -> tr("Coming to you", "आ रहा है")
        else -> ""
    }
    val (fill, ink, icon) = when (status) {
        OrderStatus.Placed -> Triple(Ds.GoldTint, lerp(Ds.Amber, Color.Black, 0.3f), Icons.Outlined.Schedule)
        OrderStatus.Confirmed, OrderStatus.Packed, OrderStatus.OnTheWay -> Triple(Ds.GreenTint, Ds.GreenText, Icons.Outlined.Schedule)
        OrderStatus.Delivered -> Triple(Ds.Soft, Ds.Sub, Icons.Rounded.Check)
        OrderStatus.Rejected, OrderStatus.Cancelled -> Triple(Ds.Soft, Ds.Stamp, Icons.Rounded.Close)
    }
    Row(
        Modifier.clip(RoundedCornerShape(8.dp)).background(fill).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(icon, null, Modifier.size(16.dp), tint = ink)
        Text(if (note.isEmpty()) status.label else "${status.label} • $note", color = ink, fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.Bold)
    }
}

/** Flips the whole app between English and Hindi. It names the language it will switch to. */
@Composable
private fun LanguageButton(modifier: Modifier = Modifier) {
    val target = if (AppLanguage.hindi) "English" else "हिन्दी"
    val outline = androidx.compose.ui.graphics.lerp(Color.White, Ds.Primary, 0.6f)
    val label = androidx.compose.ui.graphics.lerp(Ds.Primary, Color.Black, 0.3f)
    val container = androidx.compose.ui.graphics.lerp(Color.White, Ds.Primary, 0.15f)
    Row(
        modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(container)
            .border(1.5.dp, outline, RoundedCornerShape(22.dp))
            .clickable { AppLanguage.choose(!AppLanguage.hindi) }
            .padding(horizontal = 14.dp)
            .semantics { contentDescription = tr("Switch to Hindi", "अंग्रेज़ी में बदलें") },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // A globe is the familiar sign for language; the word names where it goes.
        Icon(Icons.Outlined.Language, null, Modifier.size(20.dp), tint = label)
        Text(target, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = label)
    }
}
