package com.dukaansaathi.feature.catalogue

import com.dukaansaathi.core.i18n.tr
import com.dukaansaathi.core.designsystem.ErrorSheet
import com.dukaansaathi.core.designsystem.Loader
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import com.dukaansaathi.core.i18n.AppLanguage
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CatalogueScreen(vm: CatalogueViewModel, onAddDistributor: () -> Unit, onOpenCart: () -> Unit) {
    val state by vm.collectAsState()
    LaunchedEffect(Unit) { vm.refresh() }
    var sheetOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Product?>(null) }

    val distributor = state.distributor
    ErrorSheet(state.error, vm::refresh)
    if (distributor == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            NoDistributor(state.loading, state.distributors.isNotEmpty(), state.error, vm::refresh, onAddDistributor, Modifier.weight(1f))
        }
        return
    }
    val query = state.query
    val filter = state.filter
    val items = state.items
    val totals = state.totals

    Column(Modifier.fillMaxSize().background(PageBg)) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(Ds.Gold)
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                DistributorChip(distributor, small = true, raised = true, onClick = { sheetOpen = true })
                Spacer(Modifier.weight(1f))
                CartPill(totals.pcs, onOpenCart)
            }
            SearchBox(query, vm::setQuery)
        }

        Row(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(tr("All", "सभी"), filter == CatalogueFilter.All) { vm.setFilter(CatalogueFilter.All) }
            FilterChip(tr("Sweet", "मीठा"), filter == CatalogueFilter.Sweet) { vm.setFilter(CatalogueFilter.Sweet) }
            FilterChip(tr("Salty", "नमकीन"), filter == CatalogueFilter.Salty) { vm.setFilter(CatalogueFilter.Salty) }
        }

        Box(Modifier.weight(1f)) {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items, key = { it.id }) { p ->
                    ProductCard(p, state.quantities[p.id] ?: Qty()) { editing = p }
                }
                if (items.isEmpty()) {
                    item {
                        if (state.loading) Loader(Modifier.padding(vertical = 40.dp))
                        else Text(tr("Nothing found. Try another search.", "कुछ नहीं मिला। दूसरा नाम खोजें।"), Modifier.padding(vertical = 24.dp), fontSize = 20.sp, color = Ds.Sub)
                    }
                }
            }

            if (totals.pcs > 0) {
                val shape = RoundedCornerShape(16.dp)
                Row(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                        .shadow(6.dp, shape)
                        .clip(shape)
                        .background(lerp(Color.White, Ds.Primary, 0.12f))
                        .border(1.5.dp, lerp(Color.White, Ds.Primary, 0.6f), shape)
                        .clickable(onClick = onOpenCart)
                        .heightIn(min = 56.dp)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val ink = lerp(Ds.Primary, Color.Black, 0.3f)
                    Icon(Icons.Outlined.ShoppingCart, null, Modifier.size(24.dp), tint = ink)
                    Text(tr("${pieces(totals.pcs)} added • View cart", "${pieces(totals.pcs)} जोड़े • कार्ट देखें"), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = ink)
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(22.dp), tint = ink)
                }
            }
        }
    }

    editing?.let { p ->
        QuantitySheet(
            product = p,
            qty = state.quantities[p.id] ?: Qty(),
            onChange = { vm.setQty(p.id, it) },
            onDismiss = { editing = null },
        )
    }

    if (sheetOpen) {
        DistributorSheet(state.distributors, distributor.id, onSelect = vm::selectDistributor, onDismiss = { sheetOpen = false }, onAdd = {
            sheetOpen = false
            onAddDistributor()
        })
    }
}

/** Mukta leaves a lot of air above and below a line; this takes [by] off each side. */
private fun Modifier.trimLine(by: Dp) = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val cut = by.roundToPx()
    layout(placeable.width, placeable.height - 2 * cut) { placeable.place(0, -cut) }
}

private val PageBg = Color(0xFFF7F6F2)
private val CardLine = Color(0xFFDDD8CC)

/** The cart, saying how much is in it once something is. */
@Composable
private fun CartPill(pcs: Int, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier
            .shadow(3.dp, shape)
            .clip(shape)
            .background(Color.White)
            .clickable(onClick = onClick)
            .heightIn(min = 46.dp)
            .padding(horizontal = 12.dp)
            .semantics(mergeDescendants = true) { contentDescription = tr("Cart", "कार्ट") },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Outlined.ShoppingCart, null, Modifier.size(23.dp))
        if (pcs > 0) Text(pieces(pcs), fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

/** Type to search, or tap the microphone and say the name. */
@Composable
private fun SearchBox(query: String, onChange: (String) -> Unit) {
    val context = LocalContext.current
    val speech = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let(onChange)
    }
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().shadow(3.dp, shape).clip(shape).background(Color.White).heightIn(min = 56.dp).padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Icons.Rounded.Search, null, Modifier.size(26.dp), tint = Ds.Sub)
        val (search, onSearch) = rememberEndCursorText(query, onChange)
        BasicTextField(
            value = search,
            onValueChange = onSearch,
            modifier = Modifier.weight(1f).semantics { contentDescription = tr("Search products", "सामान खोजें") },
            singleLine = true,
            textStyle = TextStyle(fontFamily = Mukta, fontSize = 20.sp, fontWeight = FontWeight.Medium, color = Ds.Ink),
            cursorBrush = SolidColor(Ds.Primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (search.text.isEmpty()) Text(tr("Search biscuits and cakes", "बिस्कुट और केक खोजें"), fontSize = 19.sp, color = Ds.Sub, maxLines = 1)
                    inner()
                }
            },
        )
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable {
                    val ask = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                        .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        .putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (AppLanguage.hindi) "hi-IN" else "en-IN")
                    try {
                        speech.launch(ask)
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(context, tr("Voice search is not available on this phone", "इस फ़ोन पर बोलकर खोजना उपलब्ध नहीं"), Toast.LENGTH_SHORT).show()
                    }
                }
                .semantics { contentDescription = tr("Search by voice", "बोलकर खोजें") },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Rounded.Mic, null, Modifier.size(26.dp), tint = Ds.Sub) }
    }
}

@Composable
private fun ProductCard(p: Product, qty: Qty, onEdit: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White)
            .border(1.dp, CardLine, shape)
            .clickable(enabled = p.stock != Stock.Out, onClick = onEdit)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProductArt(p.art, Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(p.name, Modifier.trimLine(5.dp), fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp)
            Text(p.size, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Ds.Sub, modifier = Modifier.trimLine(5.dp))
            p.offer?.let {
                Text(
                    tr("Scheme: $it", "स्कीम: $it"),
                    Modifier.clip(RoundedCornerShape(6.dp)).background(Ds.Gold).padding(horizontal = 8.dp),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val (dot, ink, label) = when (p.stock) {
                    Stock.In -> Triple(Ds.Green, Ds.GreenText, tr("In stock", "स्टॉक में है"))
                    Stock.Low -> Triple(Ds.Amber, Ds.AmberText, p.left?.let { tr("Only $it bundles left", "बस $it बंडल बचे") } ?: tr("Few left", "थोड़ा बचा"))
                    Stock.Out -> Triple(Ds.LineStrong, Ds.Sub, tr("Out of stock", "स्टॉक में नहीं"))
                }
                Box(Modifier.size(10.dp).clip(CircleShape).background(dot))
                Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = ink, modifier = Modifier.trimLine(3.dp))
            }
        }
        if (p.stock != Stock.Out) {
            // The whole card opens the quantity sheet; this shows what is chosen.
            val buttonShape = RoundedCornerShape(10.dp)
            val empty = qty.isEmpty
            Row(
                Modifier
                    .heightIn(min = 48.dp)
                    .clip(buttonShape)
                    .background(if (empty) Ds.Primary else Ds.GoldTint)
                    .border(1.5.dp, Ds.Primary, buttonShape)
                    .semantics(mergeDescendants = true) {
                        contentDescription = if (empty) tr("Add ${p.name}", "${p.name} जोड़ें") else tr("${p.name}, ${p.pcs(qty)} pieces. Change", "${p.name}, ${p.pcs(qty)} पीस। बदलें")
                    }
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (empty) Icon(Icons.Rounded.Add, null, Modifier.size(20.dp), tint = Color.White)
                Text(if (empty) tr("Add", "जोड़ें") else pieces(p.pcs(qty)), color = if (empty) Color.White else Ds.Primary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(23.dp)
    Box(
        Modifier
            .heightIn(min = 46.dp)
            .clip(shape)
            .background(if (selected) Ds.Primary else Color.White)
            .border(1.dp, if (selected) Ds.Primary else Ds.LineStrong, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = if (selected) Color.White else Ds.Ink) }
}
