package com.dukaansaathi.feature.account

import androidx.compose.foundation.border
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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

/** Placeholder until ledger, payments and returns are designed. */
@Composable
fun AccountScreen(vm: AccountViewModel, onLogout: () -> Unit) {
    val state by vm.collectAsState()
    vm.collectSideEffect { if (it is AccountSideEffect.LoggedOut) onLogout() }
    if (state.deleteOpen) DeleteSheet(state, vm)
    if (state.editOpen) AddressSheet(state, vm)
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Ds.Gold)
                .statusBarsPadding()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(Modifier.size(60.dp).clip(CircleShape).background(Ds.Ink), contentAlignment = Alignment.Center) {
                Text(state.shopName.take(1).uppercase(), color = Ds.Gold, fontFamily = Yatra, fontSize = 30.sp)
            }
            Column {
                Text(state.shopName, fontFamily = Yatra, fontSize = 26.sp, lineHeight = 30.sp)
                Text("+91 ${state.phone.take(5)} ${state.phone.drop(5)}", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                // Tapping the address, or the prompt to add one, opens the editor.
                Row(
                    Modifier.heightIn(min = 40.dp).clickable(onClick = vm::openEditAddress),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (state.address.isNotEmpty()) {
                        Text(state.address, Modifier.weight(1f, fill = false), fontSize = 17.sp, lineHeight = 22.sp, maxLines = 2)
                    } else {
                        Text(tr("Add shop address", "दुकान का पता जोड़ें"), fontSize = 18.sp, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)
                    }
                    Icon(Icons.Rounded.Edit, tr("Edit address", "पता बदलें"), Modifier.size(20.dp))
                }
            }
        }

        Column(Modifier.weight(1f).padding(horizontal = 24.dp, vertical = 22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(tr("My distributors", "मेरे वितरक"), fontFamily = Yatra, fontSize = 26.sp)
            Column {
                state.distributors.forEach { d ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Avatar(d.initial, d.color, 44.dp)
                        Text(d.name, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(color = Ds.Line)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tr("Language", "भाषा"), Modifier.weight(1f), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                LanguageChip(tr("English", "अंग्रेज़ी"), !AppLanguage.hindi) { AppLanguage.choose(false) }
                LanguageChip("हिन्दी", AppLanguage.hindi) { AppLanguage.choose(true) }
            }
            Text(tr("Ledger, payments and returns are coming soon.", "खाता-बही, भुगतान और वापसी जल्द आ रहे हैं।"), fontSize = 19.sp, color = Ds.Sub)
            Spacer(Modifier.weight(1f))
            OutlineButton(tr("Log out", "लॉग आउट"), vm::logOut)
            Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(onClick = vm::openDelete), contentAlignment = Alignment.Center) {
                Text(tr("Delete account", "खाता हटाएँ"), color = Ds.Stamp, fontSize = 20.sp, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)
            }
        }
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
private fun LanguageChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(23.dp)
    Box(
        Modifier
            .heightIn(min = 46.dp)
            .clip(shape)
            .background(if (selected) Ds.Primary else Color.White)
            .then(if (selected) Modifier else Modifier.border(2.dp, Ds.LineStrong, shape))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = if (selected) Color.White else Ds.Ink)
    }
}
