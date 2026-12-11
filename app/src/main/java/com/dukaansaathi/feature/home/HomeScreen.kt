package com.dukaansaathi.feature.home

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
import androidx.compose.material3.Icon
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

@Composable
fun HomeScreen(vm: HomeViewModel, onAddDistributor: () -> Unit, onOpenCart: () -> Unit, onOpenOrder: (String) -> Unit, onOrder: () -> Unit) {
    val state by vm.collectAsState()
    LaunchedEffect(Unit) { vm.refresh() }
    var sheetOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    ErrorSheet(state.error, vm::refresh)
    val distributor = state.distributor
    if (distributor == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            NoDistributor(state.loading, state.distributors.isNotEmpty(), state.error, vm::refresh, onAddDistributor, Modifier.weight(1f))
        }
        return
    }
    val active = state.activeOrder

    Column(Modifier.fillMaxSize()) {
        // The whole page scrolls as one, so a pull from the top band reloads it.
        PullToRefresh(state.loading, vm::refresh, Modifier.weight(1f)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Header band: who I am, who I order from, and where my order is.
        Column(
            Modifier
                .fillMaxWidth()
                .background(Ds.Gold)
                .statusBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Ds.Ink)
                        .semantics { contentDescription = state.shopName },
                    contentAlignment = Alignment.Center,
                ) { Text(state.shopName.take(1).uppercase(), color = Ds.Gold, fontFamily = Yatra, fontSize = 26.sp) }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DistributorChip(distributor, onClick = { sheetOpen = true })
                    CartButton(state.cartProducts, onOpenCart)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (active != null) {
                    Text(tr("Order ${active.number}", "ऑर्डर ${active.number}"), fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Text(active.status.label, fontFamily = Yatra, fontSize = 38.sp, lineHeight = 42.sp)
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(5) { n ->
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (n + 1 <= active.status.step) Ds.Ink else Color.White),
                            )
                        }
                    }
                } else {
                    Text(distributor.name, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Text(if (state.history.isEmpty()) tr("No orders yet", "अभी कोई ऑर्डर नहीं") else tr("All done", "सब पूरा"), fontFamily = Yatra, fontSize = 38.sp, lineHeight = 42.sp)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        when (active?.status) {
                            null -> tr("Ready to order", "ऑर्डर के लिए तैयार")
                            OrderStatus.Placed -> tr("Waiting to confirm", "पक्का होने का इंतज़ार")
                            OrderStatus.Confirmed -> tr("Being packed soon", "जल्द पैक होगा")
                            OrderStatus.Packed -> tr("Ready to leave", "निकलने को तैयार")
                            else -> tr("Coming to you", "आपके पास आ रहा है")
                        },
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Ds.Ink)
                            .clickable(enabled = distributor.phone.isNotEmpty()) {
                                // The dialer opens with the number filled in; the shopkeeper presses call.
                                val number = distributor.phone.filter { it.isDigit() }.takeLast(10)
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91$number")))
                            }
                            .semantics { contentDescription = tr("Call ${distributor.name}", "${distributor.name} को फ़ोन करें") },
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Rounded.Phone, null, Modifier.size(24.dp), tint = Color.White) }
                }
            }
        }

        Column(
            Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Column {
                Text(tr("Order history", "ऑर्डर का इतिहास"), fontFamily = Yatra, fontSize = 26.sp, modifier = Modifier.padding(bottom = 4.dp))
                if (state.history.isEmpty()) {
                    Text(tr("No orders yet.", "अभी कोई ऑर्डर नहीं।"), Modifier.padding(vertical = 12.dp), fontSize = 20.sp, color = Ds.Sub)
                }
                state.history.forEachIndexed { index, o ->
                    if (index > 0) HorizontalDivider(color = Ds.Line)
                    Row(
                        Modifier.fillMaxWidth().clickable { onOpenOrder(o.id) }.padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(o.number, fontSize = 21.sp, fontWeight = FontWeight.Bold, lineHeight = 25.sp)
                            Text(o.whenText, fontSize = 17.sp, color = Ds.Sub)
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(pieces(o.pcs), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            StatusTag(o.status)
                        }
                    }
                }
            }
        }
        }
        }

        // Stays put while the page scrolls, 16dp above the bottom bar.
        PrimaryButton(
            tr("Order", "ऑर्डर करें"),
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
