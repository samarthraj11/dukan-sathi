package com.dukaansaathi.feature.login

import com.dukaansaathi.core.i18n.AppLanguage
import com.dukaansaathi.core.i18n.tr
import com.dukaansaathi.core.designsystem.*
import com.dukaansaathi.core.model.*
import com.dukaansaathi.core.phone.rememberPhoneNumberHint
import androidx.compose.runtime.saveable.rememberSaveable
import com.dukaansaathi.ui.theme.*
import androidx.compose.runtime.getValue
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp


@Composable
fun PhoneScreen(vm: PhoneViewModel, onContinue: (String, Boolean, String, String) -> Unit) {
    val state by vm.collectAsState()
    vm.collectSideEffect { if (it is PhoneSideEffect.OpenPin) onContinue(it.phone, it.returning, it.name, it.address) }
    val ready = state.ready
    val pickNumber = rememberPhoneNumberHint(vm::pickPhone)
    // Offered once when the screen opens; typing the number instead is always possible.
    var offered by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!offered && state.phone.isEmpty()) pickNumber()
        offered = true
    }
    val scroll = rememberScrollState()
    val keyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    // maxValue grows as the keyboard rises, so the number field slides up with it.
    LaunchedEffect(keyboardOpen, scroll.maxValue) {
        if (keyboardOpen) scroll.scrollTo(scroll.maxValue)
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(scroll)
                .padding(start = 24.dp, end = 24.dp, top = 20.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                LangTab(tr("English", "अंग्रेज़ी"), !AppLanguage.hindi, 20.sp) { AppLanguage.choose(false) }
                LangTab("हिन्दी", AppLanguage.hindi, 21.sp) { AppLanguage.choose(true) }
            }

            // Rubber-stamp logo: a double border drawn as two thin ones.
            Box(
                Modifier
                    .padding(top = 36.dp)
                    .border(1.5.dp, Ds.Stamp, RoundedCornerShape(6.dp))
                    .padding(3.dp)
                    .border(1.5.dp, Ds.Stamp, RoundedCornerShape(4.dp))
                    .padding(horizontal = 15.dp, vertical = 8.dp),
            ) {
                Column {
                    if (AppLanguage.hindi) {
                        Text("दुकान साथी", color = Ds.Stamp, fontFamily = Yatra, fontSize = 36.sp, maxLines = 1, softWrap = false)
                    } else {
                        Text("Dukaan Saathi", color = Ds.Stamp, fontFamily = Yatra, fontSize = 36.sp, maxLines = 1, softWrap = false)
                        Text("दुकान साथी", color = Ds.Stamp, fontFamily = Yatra, fontSize = 30.sp)
                    }
                }
            }

            Column(Modifier.padding(top = 32.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    tr("Order from your distributor. No calls, no paper slips.", "अपने वितरक से ऑर्डर करें। न फ़ोन, न पर्ची।"),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 34.sp,
                )
                // English readers also see the Hindi line; in Hindi mode the page is Hindi only.
                if (!AppLanguage.hindi) {
                    Text("फ़ोन और पर्ची की ज़रूरत नहीं।", fontSize = 23.sp, fontWeight = FontWeight.Medium, color = Ds.Sub, lineHeight = 32.sp)
                }
            }

            Text(tr("Mobile number / ID", "मोबाइल नंबर / आईडी"), Modifier.padding(top = 32.dp, bottom = 8.dp), fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            PhoneField(state.phone, vm::setPhone, "98765 43210") { vm.continueToPin() }
            if (state.isNew) {
                val focus = LocalFocusManager.current
                SignupField(
                    state.name, vm::setName,
                    tr("Your shop name (optional)", "आपकी दुकान का नाम (वैकल्पिक)"), tr("Shop name", "दुकान का नाम"),
                    limit = 80, ime = ImeAction.Next, autoFocus = true, textSize = 26.sp,
                ) { focus.moveFocus(FocusDirection.Down) }
                SignupField(
                    state.address, vm::setAddress,
                    tr("Shop address (optional)", "दुकान का पता (वैकल्पिक)"), tr("Area, city", "इलाका, शहर"),
                    limit = 200, ime = ImeAction.Done, autoFocus = false, textSize = 22.sp,
                ) { vm.continueToPin() }
            }
            Text(tr("Next you will set a 4-digit PIN. No OTP needed.", "आगे आप 4 अंकों का पिन बनाएँगे। ओटीपी की ज़रूरत नहीं।"), Modifier.padding(top = 8.dp), fontSize = 18.sp, color = Ds.Sub, lineHeight = 25.sp)
        }

        Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = if (keyboardOpen) 12.dp else 32.dp)) {
            if (state.error.isNotEmpty()) {
                Text(state.error, Modifier.padding(bottom = 10.dp), color = Ds.Stamp, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 26.sp)
            }
            PrimaryButton(tr("Continue", "आगे बढ़ें"), vm::continueToPin, enabled = ready, height = 68.dp, fontSize = 25.sp, loading = state.busy)
            // Left out while typing to give the number field more room.
            if (!keyboardOpen) {
                Text(tr("Distributor? Use the number registered with us.", "वितरक हैं? हमारे पास दर्ज नंबर इस्तेमाल करें।"), Modifier.padding(top = 14.dp), fontSize = 18.sp, color = Ds.Sub, lineHeight = 25.sp)
            }
        }
    }
}

/** A labelled box for the optional details of a new shop. [autoFocus] gives it the cursor when it appears. */
@Composable
private fun SignupField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    placeholder: String,
    limit: Int,
    ime: ImeAction,
    autoFocus: Boolean,
    textSize: androidx.compose.ui.unit.TextUnit,
    onAction: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    if (autoFocus) LaunchedEffect(Unit) { focus.requestFocus() }
    val (text, onText) = rememberEndCursorText(value, onChange) { it.take(limit) } // the server's limit
    val shape = RoundedCornerShape(12.dp)
    val style = TextStyle(fontFamily = Mukta, fontSize = textSize, fontWeight = FontWeight.Bold, color = Ds.Ink)

    Text(label, Modifier.padding(top = 20.dp, bottom = 8.dp), fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
    BasicTextField(
        value = text,
        onValueChange = onText,
        modifier = Modifier.fillMaxWidth().focusRequester(focus),
        singleLine = true,
        textStyle = style,
        cursorBrush = SolidColor(Ds.Primary),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ime),
        keyboardActions = KeyboardActions(onNext = { onAction() }, onDone = { onAction() }),
        decorationBox = { inner ->
            Box(
                Modifier.heightIn(min = 72.dp).border(2.5.dp, Ds.Primary, shape).padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (text.text.isEmpty()) Text(placeholder, style = style, color = Ds.LineStrong)
                inner()
            }
        },
    )
}

@Composable
private fun LangTab(label: String, selected: Boolean, size: androidx.compose.ui.unit.TextUnit, onClick: () -> Unit) {
    Box(
        Modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .drawBehind {
                if (selected) drawRect(Ds.Primary, Offset(0f, this.size.height - 3.dp.toPx()), Size(this.size.width, 3.dp.toPx()))
            }
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontSize = size, fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold, color = if (selected) Ds.Ink else Ds.Sub)
    }
}
