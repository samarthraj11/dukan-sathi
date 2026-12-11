package com.dukaansaathi.feature.orderdetail

import com.dukaansaathi.core.i18n.dayAndTimeText
import com.dukaansaathi.core.i18n.tr
import com.dukaansaathi.core.designsystem.ErrorSheet
import com.dukaansaathi.core.designsystem.Loader
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dukaansaathi.core.designsystem.Avatar
import com.dukaansaathi.core.designsystem.ErrorBar
import com.dukaansaathi.core.designsystem.OrderTimeline
import com.dukaansaathi.core.designsystem.ProductArt
import com.dukaansaathi.core.designsystem.StatusTag
import com.dukaansaathi.core.designsystem.StepState
import com.dukaansaathi.core.designsystem.TimelineStep
import com.dukaansaathi.core.model.Order
import com.dukaansaathi.core.model.OrderStatus
import com.dukaansaathi.core.model.OrderStepAt
import com.dukaansaathi.domain.cart.pieces
import com.dukaansaathi.ui.theme.Ds
import com.dukaansaathi.ui.theme.Yatra
import org.orbitmvi.orbit.compose.collectAsState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val MAIN_STEPS = listOf(OrderStatus.Placed, OrderStatus.Confirmed, OrderStatus.Packed, OrderStatus.OnTheWay, OrderStatus.Delivered)

/** One order: who it is with, what was in it, and how far it has got. */
@Composable
fun OrderDetailScreen(vm: OrderDetailViewModel, onBack: () -> Unit) {
    val state by vm.collectAsState()
    LaunchedEffect(Unit) { vm.load() }
    ErrorSheet(state.error, vm::load)
    val order = state.order
    val distributor = state.distributor

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(Ds.Gold)
                .statusBarsPadding()
                .padding(start = 12.dp, end = 24.dp, top = 8.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.size(52.dp).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("Back", "वापस"), Modifier.size(32.dp))
            }
            if (order != null) {
                Row(
                    Modifier.padding(start = 12.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (distributor != null) Avatar(distributor.initial, distributor.color, 50.dp)
                    Column(Modifier.weight(1f)) {
                        Text(tr("Order ${order.number}", "ऑर्डर ${order.number}"), fontFamily = Yatra, fontSize = 34.sp, lineHeight = 38.sp)
                        Text(
                            listOfNotNull(distributor?.name, dayAndTime(order.placedAt)).joinToString(", "),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 24.sp,
                        )
                    }
                    StatusTag(order.status)
                }
            }
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 18.dp, bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val detail = state.detail
            if (detail == null) {
                if (state.error.isEmpty()) Loader(Modifier.padding(vertical = 32.dp))
            } else {
                Text(tr("Items", "सामान"), fontFamily = Yatra, fontSize = 26.sp)
                detail.lines.forEach { line ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ProductArt(line.art, Modifier.size(60.dp))
                        Column(Modifier.weight(1f)) {
                            Text(line.name, fontSize = 21.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp)
                            Text("${line.size}, ${line.qty.label()}", fontSize = 18.sp, color = Ds.Sub, lineHeight = 22.sp)
                        }
                        Text(pieces(line.pcs), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(color = Ds.Line)
                }
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Text(tr("Total", "कुल"), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text(pieces(detail.lines.sumOf { it.pcs }), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                }

                if (order != null) {
                    Text(tr("Progress", "स्थिति"), Modifier.padding(top = 22.dp, bottom = 8.dp), fontFamily = Yatra, fontSize = 26.sp)
                    OrderTimeline(stepsFor(order, detail.history))
                }
            }
        }
    }
}

private fun dayAndTime(time: Long) = dayAndTimeText(time)

private fun timeOf(history: List<OrderStepAt>, status: OrderStatus) =
    history.firstOrNull { it.status == status }?.let { dayAndTime(it.at) }.orEmpty()

/**
 * The five steps with the times they happened. A step the distributor skipped counts as done, without a
 * time. A rejected or cancelled order ends at the step it stopped on.
 */
private fun stepsFor(order: Order, history: List<OrderStepAt>): List<TimelineStep> {
    if (order.status.isDropped) {
        val reached = MAIN_STEPS.filter { s -> history.any { it.status == s } }
        return reached.map { TimelineStep(it.label, timeOf(history, it), StepState.Done) } +
            TimelineStep(order.status.label, timeOf(history, order.status), StepState.Stopped)
    }
    val now = order.status.step
    return MAIN_STEPS.map { status ->
        when {
            status.step <= now -> TimelineStep(status.label, timeOf(history, status), StepState.Done)
            status.step == now + 1 -> TimelineStep(status.label, tr("Waiting", "इंतज़ार"), StepState.Now)
            else -> TimelineStep(status.label, "", StepState.Todo)
        }
    }
}
