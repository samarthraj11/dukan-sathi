package com.dukaansaathi.feature.cart

import com.dukaansaathi.core.i18n.tr
import com.dukaansaathi.core.designsystem.ErrorSheet
import com.dukaansaathi.core.designsystem.*
import com.dukaansaathi.core.model.*
import com.dukaansaathi.domain.cart.pieces
import com.dukaansaathi.ui.theme.*
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.ui.text.style.TextDecoration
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
import androidx.compose.material.icons.rounded.Star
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

@Composable
fun CartScreen(vm: CartViewModel, onBack: () -> Unit, onOpenCatalogue: () -> Unit, onPlaced: (String) -> Unit) {
    val state by vm.collectAsState()
    LaunchedEffect(Unit) { vm.refresh() }
    vm.collectSideEffect { if (it is CartSideEffect.OrderPlaced) onPlaced(it.orderId) }
    ErrorSheet(state.error, vm::placeOrder)
    val distributor = state.distributor
    val t = state.totals

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(52.dp).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("Back to catalogue", "सामान की सूची पर वापस"), Modifier.size(32.dp))
                }
                Text(tr("Cart", "कार्ट"), fontFamily = Yatra, fontSize = 36.sp)
            }
            if (distributor != null) {
                Row(
                    Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Ds.GoldTint)
                        .padding(start = 6.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Avatar(distributor.initial, distributor.color, 30.dp)
                    Text(distributor.name.substringBefore(' '), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (t.lines.isEmpty()) {
            Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("Your cart is empty.", "आपका कार्ट खाली है।"), fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(20.dp))
                PrimaryButton(tr("Open catalogue", "सामान देखें"), onOpenCatalogue)
            }
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        Modifier
                            .heightIn(min = 48.dp)
                            .clickable(onClick = vm::clearCart)
                            .semantics { contentDescription = tr("Clear cart", "कार्ट खाली करें") }
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(tr("Clear cart", "कार्ट खाली करें"), color = Ds.Stamp, fontSize = 20.sp, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)
                    }
                }
                HorizontalDivider(color = Ds.Line)
                t.lines.forEach { line ->
                    val product = line.product
                    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            ProductArt(product.art, Modifier.size(60.dp))
                            Column(Modifier.weight(1f)) {
                                Text(product.name, fontSize = 21.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp)
                                Text("${line.qty.label()}, ${line.pcs} " + tr("pcs", "पीस"), fontSize = 18.sp, color = Ds.Sub, lineHeight = 22.sp)
                            }
                        }
                        CartUnitRow(tr("Peti", "पेटी"), line.qty.peti, product) { vm.setQty(product.id, line.qty.copy(peti = it.coerceAtLeast(0))) }
                        CartUnitRow(tr("Bundle", "बंडल"), line.qty.bundle, product) { vm.setQty(product.id, line.qty.copy(bundle = it.coerceAtLeast(0))) }
                    }
                    HorizontalDivider(color = Ds.Line)
                }

                Row(Modifier.padding(top = 16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Text(tr("Total", "कुल"), fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Text(pieces(t.pcs), fontSize = 34.sp, fontWeight = FontWeight.Bold)
                }

                Row(Modifier.padding(top = 10.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoChip(tr("On delivery", "डिलीवरी पर"), WalletIcon, Ds.Soft, Ds.Ink, Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(12.dp))
            PrimaryButton(
                tr("Place order", "ऑर्डर करें"),
                onClick = vm::placeOrder,
                loading = state.placing,
                height = 70.dp,
                fontSize = 26.sp,
            )
        }
    }
}

/** One unit of a cart line with its own minus and plus; taking both to zero removes the line. */
@Composable
private fun CartUnitRow(title: String, count: Int, product: Product, onCount: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Stepper(count, product.name, title.lowercase(), onCount)
    }
}

@Composable
private fun InfoChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    fill: androidx.compose.ui.graphics.Color,
    ink: androidx.compose.ui.graphics.Color,
    modifier: Modifier,
) {
    Row(
        modifier.clip(RoundedCornerShape(10.dp)).background(fill).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, null, Modifier.size(26.dp), tint = ink)
        Text(label, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ink)
    }
}
