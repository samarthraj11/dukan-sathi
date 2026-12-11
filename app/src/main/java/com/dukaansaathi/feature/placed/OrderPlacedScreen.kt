package com.dukaansaathi.feature.placed

import com.dukaansaathi.core.model.OrderStatus
import com.dukaansaathi.core.i18n.AppLanguage
import com.dukaansaathi.core.i18n.tr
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.rounded.Close
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrderPlacedScreen(vm: OrderPlacedViewModel, onDone: () -> Unit) {
    val state by vm.collectAsState()
    val order = state.order ?: return
    val distributor = state.distributor ?: return
    val placedAt = SimpleDateFormat("h:mm a", AppLanguage.locale).format(Date(order.placedAt)).uppercase()
    val steps = listOf(
        TimelineStep(OrderStatus.Placed.label, placedAt, StepState.Done),
        TimelineStep(OrderStatus.Confirmed.label, tr("Waiting", "इंतज़ार"), StepState.Now),
        TimelineStep(OrderStatus.Packed.label, "", StepState.Todo),
        TimelineStep(OrderStatus.OnTheWay.label, "", StepState.Todo),
        TimelineStep(OrderStatus.Delivered.label, "", StepState.Todo),
    )

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().background(Ds.Green)) {
        Column(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 44.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(Modifier.size(72.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Check, null, Modifier.size(42.dp), tint = Ds.Green)
            }
            Text(tr("Order placed", "ऑर्डर हो गया"), color = Color.White, fontFamily = Yatra, fontSize = 40.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Avatar(distributor.initial, distributor.color, 34.dp)
                    Text(order.number, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Text(pieces(order.pcs), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 8.dp, end = 12.dp)
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onDone)
                .semantics { contentDescription = tr("Close", "बंद करें") },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Rounded.Close, null, Modifier.size(30.dp), tint = Color.White) }
        }

        OrderTimeline(steps, Modifier.weight(1f).padding(start = 24.dp, end = 24.dp, top = 22.dp))

        Column(
            Modifier.navigationBarsPadding().padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PrimaryButton(tr("Done", "हो गया"), onDone)
            OutlineButton(tr("Go to home", "होम पर जाएँ"), onDone)
        }
    }
}
