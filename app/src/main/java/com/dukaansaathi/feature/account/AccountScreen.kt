package com.dukaansaathi.feature.account

import androidx.compose.foundation.border
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.material3.Icon
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.dukaansaathi.core.i18n.AppLanguage
import com.dukaansaathi.core.i18n.tr
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.clickable
import com.dukaansaathi.core.designsystem.*
import com.dukaansaathi.core.model.*
import com.dukaansaathi.ui.theme.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Who the shop is, its distributors and language. Ledger, payments and returns are still to come. */
@Composable
fun AccountScreen(vm: AccountViewModel, onAddDistributor: () -> Unit, onLogout: () -> Unit) {
    val state by vm.collectAsState()
    vm.collectSideEffect { if (it is AccountSideEffect.LoggedOut) onLogout() }
    LaunchedEffect(Unit) { vm.refresh() }
    if (state.deleteOpen) DeleteSheet(state, vm)
    if (state.editOpen) AddressSheet(state, vm)
    Column(Modifier.fillMaxSize().background(PageBg)) {
        // Stays behind the clock and battery while the page scrolls.
        Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(Ds.Gold))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Header(state, vm::openEditAddress)
            Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                Heading(tr("My distributors", "मेरे वितरक"))
                Distributors(state, vm::select, onAddDistributor)

                Heading(tr("App language", "ऐप की भाषा"), Modifier.padding(top = 20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LanguageChip("English", !AppLanguage.hindi, Modifier.weight(1f)) { AppLanguage.choose(false) }
                    LanguageChip("हिन्दी", AppLanguage.hindi, Modifier.weight(1f)) { AppLanguage.choose(true) }
                }

                Heading(tr("Coming soon", "जल्द आ रहा है"), Modifier.padding(top = 20.dp))
                ComingSoon()

                LogOutButton(vm::logOut, Modifier.padding(top = 20.dp))
                Box(Modifier.padding(top = 6.dp).fillMaxWidth().heightIn(min = 48.dp).clickable(onClick = vm::openDelete), contentAlignment = Alignment.Center) {
                    Text(tr("Delete account", "खाता हटाएँ"), color = Ds.Stamp, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private val PageBg = Color(0xFFF7F6F2)
private val CardLine = Color(0xFFDDD8CC)

@Composable
private fun Header(state: AccountState, onEditAddress: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Ds.Gold).padding(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 16.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.padding(top = 4.dp).size(72.dp).clip(CircleShape).background(Ds.Ink), contentAlignment = Alignment.Center) {
            Text(state.shopName.take(1).uppercase(), color = Ds.Gold, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f)) {
            Text(state.shopName, fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.PhoneAndroid, null, Modifier.size(20.dp))
                Text("+91 ${state.phone.take(5)} ${state.phone.drop(5)}", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            }
            // Tapping the address, or the prompt to add one, opens the editor.
            Column(Modifier.padding(top = 4.dp).heightIn(min = 48.dp).clickable(onClick = onEditAddress), verticalArrangement = Arrangement.Center) {
                val ink = lerp(Ds.Primary, Color.Black, 0.3f)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.address.isNotEmpty()) {
                        Text(state.address, Modifier.weight(1f, fill = false), fontSize = 17.sp, lineHeight = 22.sp, maxLines = 2)
                    } else {
                        Text(tr("Add shop address", "दुकान का पता जोड़ें"), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ink, textDecoration = TextDecoration.Underline)
                    }
                    Icon(Icons.Rounded.Edit, tr("Edit address", "पता बदलें"), Modifier.size(20.dp), tint = ink)
                }
                if (state.address.isEmpty()) {
                    Text(tr("So your distributor can find the shop", "ताकि वितरक दुकान पहचान सके"), fontSize = 15.sp, color = Ds.Sub)
                }
            }
        }
    }
}

@Composable
private fun Heading(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.padding(start = 2.dp, bottom = 8.dp), fontSize = 21.sp, fontWeight = FontWeight.Bold)
}

private fun Modifier.card(): Modifier {
    val shape = RoundedCornerShape(16.dp)
    return fillMaxWidth().clip(shape).background(Color.White).border(1.dp, CardLine, shape)
}

/** Each distributor with the one Home orders from ticked, and a way to add another. */
@Composable
private fun Distributors(state: AccountState, onSelect: (String) -> Unit, onAdd: () -> Unit) {
    Column(Modifier.card()) {
        state.distributors.forEach { d ->
            val selected = d.id == state.selectedId
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(d.id) }
                    .semantics(mergeDescendants = true) { this.selected = selected }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Avatar(d.initial, d.color, 50.dp)
                Column(Modifier.weight(1f)) {
                    Text(d.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 25.sp)
                    Text(d.note, fontSize = 16.sp, color = Ds.Sub, lineHeight = 21.sp)
                }
                if (selected) {
                    Box(Modifier.size(28.dp).clip(CircleShape).background(Ds.Primary), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Check, null, Modifier.size(18.dp), tint = Color.White)
                    }
                } else {
                    Box(Modifier.size(28.dp).border(3.dp, Ds.LineStrong, CircleShape))
                }
            }
            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = Ds.Line)
        }
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onAdd).heightIn(min = 54.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val ink = lerp(Ds.Primary, Color.Black, 0.3f)
            Icon(Icons.Rounded.Add, null, Modifier.padding(end = 8.dp).size(24.dp), tint = ink)
            Text(tr("Add distributor", "वितरक जोड़ें"), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = ink)
        }
    }
}

@Composable
private fun ComingSoon() {
    Row(Modifier.card().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(Modifier.size(64.dp).clip(CircleShape).background(Ds.GoldTint), contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Rounded.ReceiptLong, null, Modifier.size(32.dp), tint = lerp(Ds.Primary, Color.Black, 0.3f))
        }
        Text(
            tr("Ledger, payments and returns are coming soon.", "खाता-बही, भुगतान और वापसी जल्द आ रहे हैं।"),
            Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp,
        )
    }
}

@Composable
private fun LogOutButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)
    val ink = lerp(Ds.Primary, Color.Black, 0.3f)
    Row(
        modifier.fillMaxWidth().clip(shape).background(Color.White).border(1.5.dp, lerp(Color.White, Ds.Primary, 0.6f), shape).clickable(onClick = onClick).heightIn(min = 56.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.AutoMirrored.Rounded.Logout, null, Modifier.padding(end = 10.dp).size(24.dp), tint = ink)
        Text(tr("Log out", "लॉग आउट"), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ink)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeleteSheet(state: AccountState, vm: AccountViewModel) {
    ModalBottomSheet(
        onDismissRequest = vm::closeDelete,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
    ) {
        Column(
            Modifier
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(tr("Delete your account?", "अपना खाता हटाएँ?"), fontFamily = Yatra, fontSize = 30.sp, lineHeight = 34.sp)
            Text(
                tr("This removes your number, name and PIN for good. Orders that are still open are cancelled. Enter your PIN to confirm.", "इससे आपका नंबर, नाम और पिन हमेशा के लिए हट जाएँगे। जो ऑर्डर चल रहे हैं वे रद्द हो जाएँगे। पक्का करने के लिए अपना पिन डालें।"),
                fontSize = 20.sp,
                color = Ds.Sub,
                lineHeight = 28.sp,
            )
            PinInput(state.pin, vm::setPin, onDone = vm::confirmDelete)
            if (state.deleteError.isNotEmpty()) {
                Text(state.deleteError, color = Ds.Stamp, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 26.sp)
            }
            PrimaryButton(
                tr("Delete account", "खाता हटाएँ"),
                onClick = vm::confirmDelete,
                enabled = state.pin.length == PIN_LENGTH,
                loading = state.deleting,
                height = 62.dp,
                color = Ds.Stamp,
            )
            OutlineButton(tr("Keep my account", "मेरा खाता रखें"), vm::closeDelete)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddressSheet(state: AccountState, vm: AccountViewModel) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val (text, onText) = rememberEndCursorText(state.draft, vm::setDraft) { it.take(200) } // the server's limit
    val shape = RoundedCornerShape(12.dp)
    val style = TextStyle(fontFamily = Mukta, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ds.Ink)
    ModalBottomSheet(
        onDismissRequest = vm::closeEditAddress,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
    ) {
        Column(
            Modifier
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(tr("Shop address", "दुकान का पता"), fontFamily = Yatra, fontSize = 30.sp, lineHeight = 34.sp)
            Text(
                tr("Your distributor sees this with your orders, so they can tell shops apart.", "आपका वितरक इसे आपके ऑर्डर के साथ देखता है, ताकि दुकानों में फ़र्क कर सके।"),
                fontSize = 20.sp,
                color = Ds.Sub,
                lineHeight = 28.sp,
            )
            BasicTextField(
                value = text,
                onValueChange = onText,
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
                textStyle = style,
                cursorBrush = SolidColor(Ds.Primary),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { vm.saveAddress() }),
                decorationBox = { inner ->
                    Box(
                        Modifier.fillMaxWidth().heightIn(min = 72.dp).border(2.5.dp, Ds.Primary, shape).padding(horizontal = 16.dp, vertical = 14.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (text.text.isEmpty()) Text(tr("Area, city", "इलाका, शहर"), style = style, color = Ds.LineStrong)
                        inner()
                    }
                },
            )
            if (state.editError.isNotEmpty()) {
                Text(state.editError, color = Ds.Stamp, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 26.sp)
            }
            PrimaryButton(tr("Save", "सेव करें"), onClick = vm::saveAddress, loading = state.saving, height = 62.dp)
            OutlineButton(tr("Cancel", "रद्द करें"), vm::closeEditAddress)
        }
    }
}

@Composable
private fun LanguageChip(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(27.dp)
    Row(
        modifier
            .heightIn(min = 54.dp)
            .clip(shape)
            .background(if (selected) Ds.Primary else Color.White)
            .border(1.dp, if (selected) Ds.Primary else Ds.LineStrong, shape)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) { this.selected = selected },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selected) Icon(Icons.Rounded.Check, null, Modifier.padding(end = 8.dp).size(22.dp), tint = Color.White)
        Text(label, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else Ds.Ink)
    }
}
