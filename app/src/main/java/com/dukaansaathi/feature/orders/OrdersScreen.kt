package com.dukaansaathi.feature.orders

import com.dukaansaathi.core.designsystem.PullToRefresh
import com.dukaansaathi.core.i18n.tr
import com.dukaansaathi.core.designsystem.ErrorSheet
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import com.dukaansaathi.core.i18n.timeText

/** Orders from every distributor: this month's total on top, then each order as a card. */
@Composable
fun OrdersScreen(vm: OrdersViewModel, onOpenOrder: (String) -> Unit) {
    val state by vm.collectAsState()
    ErrorSheet(state.error, vm::refresh)
    LaunchedEffect(Unit) { vm.refresh() }

    Column(Modifier.fillMaxSize().background(PageBg)) {
        // Stays behind the clock and battery, so scrolled cards do not run into them.
        Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(Ds.Gold))
        PullToRefresh(state.refreshing, vm::refresh, Modifier.weight(1f)) {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
                item { Header(state, vm) }
                item { Filters(state, vm) }
                val shown = state.shown
                if (shown.isEmpty()) {
                    item { Text(tr("No orders here.", "यहाँ कोई ऑर्डर नहीं।"), Modifier.padding(horizontal = 24.dp, vertical = 16.dp), fontSize = 20.sp, color = Ds.Sub) }
                }
                items(shown, key = { it.id }) { o ->
                    val d = state.distributors.firstOrNull { it.id == o.distributorId } ?: return@items
                    OrderCard(o, d) { onOpenOrder(o.id) }
                }
            }
        }
    }
}

private val PageBg = Color(0xFFF7F6F2)
private val CardLine = Color(0xFFDDD8CC)

/** The yellow band with the title, and the month's card hanging over its lower edge. */
@Composable
private fun Header(state: OrdersState, vm: OrdersViewModel) {
    Column(
        Modifier
            .fillMaxWidth()
            .drawBehind { drawRect(Ds.Gold, size = Size(size.width, (size.height - 90.dp.toPx()).coerceAtLeast(0f))) }
            .padding(start = 16.dp, end = 16.dp, top = 14.dp),
    ) {
        Row(Modifier.padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(tr("Orders", "ऑर्डर"), fontSize = 32.sp, fontWeight = FontWeight.Bold, lineHeight = 38.sp)
                Text(tr("Your order summary and history", "आपके ऑर्डर का हिसाब"), fontSize = 17.sp, color = Ds.Sub)
            }
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = vm::toggleSearch)
                    .semantics { contentDescription = if (state.searching) tr("Close search", "खोज बंद करें") else tr("Search orders", "ऑर्डर खोजें") },
                contentAlignment = Alignment.Center,
            ) { Icon(if (state.searching) Icons.Rounded.Close else Icons.Rounded.Search, null, Modifier.size(28.dp)) }
        }
        if (state.searching) SearchBox(state.query, vm::setQuery)
        MonthCard(state)
    }
}

@Composable
private fun SearchBox(query: String, onChange: (String) -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val style = TextStyle(fontFamily = Mukta, fontSize = 20.sp, color = Ds.Ink)
    BasicTextField(
        value = query,
        onValueChange = onChange,
        modifier = Modifier.padding(top = 10.dp).fillMaxWidth().focusRequester(focus),
        singleLine = true,
        textStyle = style,
        cursorBrush = SolidColor(Ds.Primary),
        decorationBox = { inner ->
            Box(Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White).heightIn(min = 52.dp).padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) Text(tr("Order number or distributor", "ऑर्डर नंबर या वितरक"), style = style, color = Ds.Sub)
                inner()
            }
        },
    )
}

@Composable
private fun MonthCard(state: OrdersState) {
    val shape = RoundedCornerShape(18.dp)
    val perDistributor = state.perDistributor
    Column(Modifier.padding(top = 16.dp).fillMaxWidth().shadow(3.dp, shape).clip(shape).background(Color.White).padding(18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(tr("This month", "इस महीने"), fontSize = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                val n = state.monthOrders
                val count = if (n == 1) tr("1 order", "1 ऑर्डर") else tr("$n orders", "$n ऑर्डर")
                val who = perDistributor.singleOrNull()?.first?.name
                Text(
                    if (who == null) count else "$count • $who",
                    Modifier.clip(RoundedCornerShape(14.dp)).background(Ds.Soft).padding(horizontal = 12.dp, vertical = 2.dp),
                    fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            tr("${pieces(state.monthPcs)} ordered", "${pieces(state.monthPcs)} मँगाए"),
            Modifier.padding(top = 6.dp), fontSize = 36.sp, fontWeight = FontWeight.Bold, color = lerp(Ds.Primary, Color.Black, 0.45f),
        )
        if (perDistributor.isNotEmpty()) {
            Row(Modifier.padding(top = 8.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                perDistributor.forEach { (d, total) ->
                    Box(Modifier.weight(total.toFloat()).height(14.dp).clip(RoundedCornerShape(7.dp)).background(d.color))
                }
            }
            Column(Modifier.padding(top = 8.dp)) {
                perDistributor.forEach { (d, total) ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(12.dp).clip(CircleShape).background(d.color))
                        Text("${pieces(total)} • ${d.name}", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        HorizontalDivider(Modifier.padding(vertical = 10.dp), color = Ds.Line)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.CheckCircle, null, Modifier.size(20.dp), tint = Ds.Green)
            Text(tr("Your orders go straight to the distributor", "आपके ऑर्डर सीधे वितरक तक पहुँचते हैं"), fontSize = 15.sp, color = Ds.Sub, lineHeight = 20.sp)
        }
    }
}

/** All, one distributor picked from a list, and the status chips. They narrow the list together. */
@Composable
private fun Filters(state: OrdersState, vm: OrdersViewModel) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Chip(tr("All", "सभी"), state.filter == ALL_DISTRIBUTORS && state.status == StatusFilter.Any, vm::showAll)
        DistributorPicker(state, vm::setFilter)
        Chip(tr("Pending", "इंतज़ार में"), state.status == StatusFilter.Pending) { vm.toggleStatus(StatusFilter.Pending) }
        Chip(tr("On the way", "रास्ते में"), state.status == StatusFilter.OnTheWay) { vm.toggleStatus(StatusFilter.OnTheWay) }
        Chip(tr("Delivered", "पहुँच गए"), state.status == StatusFilter.Delivered) { vm.toggleStatus(StatusFilter.Delivered) }
    }
}

@Composable
private fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(23.dp)
    Box(
        Modifier
            .heightIn(min = 46.dp)
            .clip(shape)
            .background(if (selected) Ds.Primary else Color.White)
            .border(1.dp, if (selected) Ds.Primary else Ds.LineStrong, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = if (selected) Color.White else Ds.Ink, maxLines = 1) }
}

@Composable
private fun DistributorPicker(state: OrdersState, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val picked = state.active.firstOrNull { it.id == state.filter }
    val shown = picked ?: state.active.singleOrNull()
    val shape = RoundedCornerShape(23.dp)
    Box {
        Row(
            Modifier
                .heightIn(min = 46.dp)
                .clip(shape)
                .background(if (picked != null) lerp(Color.White, Ds.Primary, 0.12f) else Color.White)
                .border(1.5.dp, if (picked != null) Ds.Primary else Ds.LineStrong, shape)
                .clickable { open = true }
                .padding(start = if (shown != null) 7.dp else 16.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (shown != null) Avatar(shown.initial, shown.color, 30.dp)
            Text(shown?.name ?: tr("Distributor", "वितरक"), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Icon(Icons.Rounded.KeyboardArrowDown, null, Modifier.size(22.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = Color.White) {
            DropdownMenuItem(text = { Text(tr("All distributors", "सभी वितरक"), fontSize = 19.sp) }, onClick = { open = false; onPick(ALL_DISTRIBUTORS) })
            state.active.forEach { d ->
                DropdownMenuItem(
                    text = { Text(d.name, fontSize = 19.sp) },
                    leadingIcon = { Avatar(d.initial, d.color, 30.dp) },
                    onClick = { open = false; onPick(d.id) },
                )
            }
        }
    }
}

@Composable
private fun OrderCard(order: Order, distributor: Distributor, onOpen: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White)
            .border(1.dp, CardLine, shape)
            .clickable(onClick = onOpen)
            .padding(start = 14.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Avatar(distributor.initial, distributor.color, 48.dp)
        Column(Modifier.weight(1f)) {
            Text(distributor.name, fontSize = 19.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp)
            // Today's orders say when; older ones only the day.
            val today = tr("Today", "आज")
            val whenPlaced = if (order.date == today) "$today, ${timeText(order.placedAt)}" else order.date
            Text("${order.number} • $whenPlaced", fontSize = 15.sp, color = Ds.Sub, lineHeight = 20.sp)
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(pieces(order.pcs), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            StatusPill(order.status)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, Modifier.size(24.dp), tint = Ds.LineStrong)
    }
}

@Composable
private fun StatusPill(status: OrderStatus) {
    val (fill, ink, icon) = when (status) {
        OrderStatus.Placed -> Triple(Ds.GoldTint, lerp(Ds.Amber, Color.Black, 0.3f), Icons.Outlined.Schedule)
        OrderStatus.Confirmed, OrderStatus.Packed -> Triple(Ds.GreenTint, Ds.GreenText, Icons.Outlined.Schedule)
        OrderStatus.OnTheWay -> Triple(Ds.GreenTint, Ds.GreenText, Icons.Outlined.LocalShipping)
        OrderStatus.Delivered -> Triple(Ds.Soft, Ds.Sub, Icons.Outlined.CheckCircle)
        OrderStatus.Rejected, OrderStatus.Cancelled -> Triple(Ds.Soft, Ds.Stamp, Icons.Rounded.Close)
    }
    Row(
        Modifier.clip(RoundedCornerShape(8.dp)).background(fill).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(icon, null, Modifier.size(15.dp), tint = ink)
        Text(status.label, color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}
