package com.dukaansaathi.feature.cart

import com.dukaansaathi.core.i18n.tr
import com.dukaansaathi.core.designsystem.ErrorSheet
import com.dukaansaathi.core.designsystem.*
import com.dukaansaathi.core.model.*
import com.dukaansaathi.domain.cart.pieces
import com.dukaansaathi.ui.theme.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.LaunchedEffect
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ShoppingCartCheckout
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.graphics.Color

@Composable
fun CartScreen(vm: CartViewModel, onBack: () -> Unit, onOpenCatalogue: () -> Unit, onPlaced: (String) -> Unit, onAddDistributor: () -> Unit) {
    val state by vm.collectAsState()
    LaunchedEffect(Unit) { vm.refresh() }
    vm.collectSideEffect { if (it is CartSideEffect.OrderPlaced) onPlaced(it.orderId) }
    ErrorSheet(state.error, vm::placeOrder)
    ErrorSheet(state.switchError, vm::retrySwitch)
    val distributor = state.distributor
    val t = state.totals
    var sheetOpen by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(CircleShape).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("Back to catalogue", "सामान की सूची पर वापस"), Modifier.size(26.dp))
            }
            Text(tr("Cart", "कार्ट"), Modifier.weight(1f), fontSize = 26.sp, fontWeight = FontWeight.Bold)
            if (distributor != null) {
                val shape = RoundedCornerShape(22.dp)
                Row(
                    Modifier
                        .clip(shape)
                        .background(Ds.GoldTint)
                        .border(1.dp, Ds.Gold, shape)
                        .clickable { sheetOpen = true }
                        .heightIn(min = 40.dp)
                        .padding(start = 5.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Avatar(distributor.initial, distributor.color, 28.dp)
                    Text(distributor.name.substringBefore(' '), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Icon(Icons.Rounded.KeyboardArrowDown, tr("Change distributor", "वितरक बदलें"), Modifier.size(20.dp))
                }
            }
        }

        if (t.lines.isNotEmpty() && !state.switching) {
            Row(
                Modifier
                    .align(Alignment.End)
                    .padding(end = 12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = vm::clearCart)
                    .heightIn(min = 40.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(Icons.Outlined.Delete, null, Modifier.size(19.dp), tint = Ds.Stamp)
                Text(tr("Clear cart", "कार्ट खाली करें"), color = Ds.Stamp, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
        HorizontalDivider(color = Ds.Line)

        val middle = Modifier.weight(1f).fillMaxWidth().background(CartBg)
        if (state.switching) {
            Box(middle, contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.size(34.dp).semantics { contentDescription = tr("Please wait", "कृपया रुकें") })
            }
        } else if (t.lines.isEmpty()) {
            Column(middle.padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("Your cart is empty.", "आपका कार्ट खाली है।"), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(16.dp))
                PrimaryButton(tr("Open catalogue", "सामान देखें"), onOpenCatalogue, height = 52.dp, fontSize = 20.sp)
            }
        } else {
            Column(
                middle.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                t.lines.forEach { line -> CartLineCard(line) { vm.setQty(line.product.id, it) } }
                SummaryCard(t)
            }
            HorizontalDivider(color = Ds.Line)
            Button(
                onClick = vm::placeOrder,
                enabled = !state.placing,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).height(52.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ds.Primary, disabledContainerColor = Ds.Primary, contentColor = Color.White, disabledContentColor = Color.White),
            ) {
                if (state.placing) {
                    CircularProgressIndicator(Modifier.size(26.dp).semantics { contentDescription = tr("Please wait", "कृपया रुकें") }, color = Color.White, strokeWidth = 3.dp)
                } else {
                    Icon(Icons.Outlined.ShoppingCartCheckout, null, Modifier.padding(end = 8.dp).size(22.dp))
                    Text(tr("Place order", "ऑर्डर करें"), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (sheetOpen && distributor != null) {
        DistributorSheet(state.distributors, distributor.id, onSelect = vm::selectDistributor, onDismiss = { sheetOpen = false }, onAdd = {
            sheetOpen = false
            onAddDistributor()
        })
    }
}

@Composable
private fun CartCard(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(Color.White).border(1.dp, Ds.Line, shape).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

@Composable
private fun CartLineCard(line: Line, onQty: (Qty) -> Unit) {
    val product = line.product
    CartCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ProductArt(product.art, Modifier.size(48.dp))
            Column(Modifier.weight(1f)) {
                Text("${product.name} ${product.size}", fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
                Text(tr("1 bundle = $PCS_PER_BUNDLE pcs", "1 बंडल = $PCS_PER_BUNDLE पीस"), fontSize = 15.sp, color = Ds.Sub)
            }
        }
        HorizontalDivider(color = Ds.Line)
        CartUnitRow(tr("Peti", "पेटी"), tr("1 peti = $PCS_PER_PETI pcs", "1 पेटी = $PCS_PER_PETI पीस"), line.qty.peti, product) { onQty(line.qty.copy(peti = it.coerceAtLeast(0))) }
        CartUnitRow(tr("Bundle", "बंडल"), tr("1 bundle = $PCS_PER_BUNDLE pcs", "1 बंडल = $PCS_PER_BUNDLE पीस"), line.qty.bundle, product) { onQty(line.qty.copy(bundle = it.coerceAtLeast(0))) }
        HorizontalDivider(color = Ds.Line)
        Text(tr("Total", "कुल") + ": ${line.qty.label()}, ${pieces(line.pcs)}", fontSize = 14.sp, color = Ds.Sub)
    }
}

/** One unit of a cart line with its own minus and plus; taking both to zero removes the line. */
@Composable
private fun CartUnitRow(title: String, note: String, count: Int, product: Product, onCount: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(note, fontSize = 14.sp, color = Ds.Sub)
        }
        Stepper(count, product.name, title.lowercase(), onCount, size = 40.dp, outline = Ds.LineStrong)
    }
}

@Composable
private fun SummaryCard(totals: Totals) {
    CartCard {
        Text(tr("Order summary", "ऑर्डर का हिसाब"), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(tr("Total quantity", "कुल मात्रा"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    Qty(totals.lines.sumOf { it.qty.peti }, totals.lines.sumOf { it.qty.bundle }).label(),
                    fontSize = 14.sp,
                    color = Ds.Sub,
                )
            }
            Text(pieces(totals.pcs), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
        HorizontalDivider(color = Ds.Line)
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(CartBg).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Outlined.LocalShipping, null, Modifier.size(22.dp))
            Text(tr("Payment on delivery", "सामान मिलने पर पेमेंट"), fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

private val CartBg = Color(0xFFF7F6F2)
