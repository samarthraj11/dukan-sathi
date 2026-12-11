package com.dukaansaathi.feature.adddistributor

import com.dukaansaathi.core.i18n.tr
import com.dukaansaathi.core.designsystem.ErrorSheet
import com.dukaansaathi.core.designsystem.Loader
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dukaansaathi.core.designsystem.Avatar
import com.dukaansaathi.core.designsystem.ErrorBar
import com.dukaansaathi.core.designsystem.PIN_LENGTH
import com.dukaansaathi.core.designsystem.PinInput
import com.dukaansaathi.core.designsystem.PrimaryButton
import com.dukaansaathi.core.designsystem.rememberEndCursorText
import com.dukaansaathi.core.model.FoundDistributor
import com.dukaansaathi.ui.theme.Ds
import com.dukaansaathi.ui.theme.Mukta
import com.dukaansaathi.ui.theme.Yatra
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

/** Search a distributor by name, then add it with the PIN they gave the shop. */
@Composable
fun AddDistributorScreen(vm: AddDistributorViewModel, onBack: () -> Unit) {
    val state by vm.collectAsState()
    ErrorSheet(state.searchError, vm::retry)
    vm.collectSideEffect { if (it is AddDistributorSideEffect.Added) onBack() }
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    LaunchedEffect(Unit) { vm.load() }
    val (query, onQuery) = rememberEndCursorText(state.query, vm::setQuery)

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.size(52.dp).clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("Back", "वापस"), Modifier.size(32.dp))
            }
            Text(tr("Add distributor", "वितरक जोड़ें"), fontFamily = Yatra, fontSize = 36.sp)
        }

        Row(
            Modifier
                .padding(top = 20.dp)
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .border(2.dp, Ds.LineStrong, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Rounded.Search, null, Modifier.size(28.dp), tint = Ds.Sub)
            BasicTextField(
                value = query,
                onValueChange = onQuery,
                modifier = Modifier.weight(1f).focusRequester(focus).semantics { contentDescription = tr("Search distributor", "वितरक खोजें") },
                singleLine = true,
                textStyle = TextStyle(fontFamily = Mukta, fontSize = 23.sp, fontWeight = FontWeight.Medium, color = Ds.Ink),
                cursorBrush = SolidColor(Ds.Primary),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Search),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (query.text.isEmpty()) Text(tr("Distributor name", "वितरक का नाम"), fontSize = 23.sp, color = Ds.Sub)
                        inner()
                    }
                },
            )
        }

        LazyColumn(Modifier.weight(1f).padding(top = 8.dp)) {
            items(state.results, key = { it.id }) { d ->
                Result(d) {
                    focusManager.clearFocus()
                    vm.choose(d)
                }
                HorizontalDivider(color = Ds.Line)
            }
            val nothing = state.results.isEmpty() && state.searchError.isEmpty()
            if (nothing) {
                item {
                    if (state.searching) Loader(Modifier.padding(vertical = 28.dp))
                    else Text(
                        if (state.query.isBlank()) tr("No distributors yet.", "अभी कोई वितरक नहीं।") else tr("No distributor with that name.", "इस नाम का कोई वितरक नहीं।"),
                        Modifier.padding(vertical = 18.dp),
                        fontSize = 20.sp,
                        color = Ds.Sub,
                    )
                }
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Ds.GoldTint)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Outlined.Info, null, Modifier.size(28.dp))
            Text(tr("Ask your distributor for their PIN.", "अपने वितरक से उनका PIN माँगें।"), fontSize = 19.sp, fontWeight = FontWeight.Medium, lineHeight = 26.sp)
        }
    }

    state.chosen?.let { PinSheet(it, state, vm) }
}

@Composable
private fun Result(d: FoundDistributor, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(enabled = !d.added, onClick = onClick).padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Avatar(d.name.take(1).uppercase(), d.color, 52.dp, faded = d.added)
        Column(Modifier.weight(1f)) {
            Text(d.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)
            Text(tr("Number ends ${d.phoneEnding}", "नंबर के अंत में ${d.phoneEnding}"), fontSize = 17.sp, color = Ds.Sub)
        }
        if (d.added) {
            Text(tr("Added", "जुड़ा हुआ"), fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = Ds.Sub)
        } else {
            Box(
                Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp)).background(Ds.Primary).padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) { Text(tr("Add", "जोड़ें"), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PinSheet(d: FoundDistributor, state: AddDistributorState, vm: AddDistributorViewModel) {
    ModalBottomSheet(
        onDismissRequest = vm::dismiss,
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
            Text(d.name, fontFamily = Yatra, fontSize = 30.sp, lineHeight = 34.sp)
            Text(tr("Enter the 4-digit PIN they gave you.", "उन्होंने जो 4 अंकों का PIN दिया वह डालें।"), fontSize = 20.sp, color = Ds.Sub)
            PinInput(state.pin, vm::setPin, onDone = vm::join, autoDone = true)
            if (state.pinError.isNotEmpty()) {
                Text(state.pinError, color = Ds.Stamp, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 26.sp)
            }
            PrimaryButton(
                tr("Add distributor", "वितरक जोड़ें"),
                onClick = vm::join,
                enabled = state.pin.length == PIN_LENGTH,
                loading = state.joining,
                height = 62.dp,
            )
        }
    }
}
