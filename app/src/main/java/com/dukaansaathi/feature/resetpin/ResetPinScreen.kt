package com.dukaansaathi.feature.resetpin

import com.dukaansaathi.core.i18n.tr
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dukaansaathi.core.designsystem.PIN_LENGTH
import com.dukaansaathi.core.designsystem.PinInput
import com.dukaansaathi.core.designsystem.PrimaryButton
import com.dukaansaathi.ui.theme.Ds
import com.dukaansaathi.ui.theme.Yatra
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect

private fun prettyPhone(p: String) = "+91 ${p.take(5)} ${p.drop(5)}"

@Composable
fun ResetPinScreen(vm: ResetPinViewModel, onBack: () -> Unit, onSignedIn: () -> Unit) {
    val state by vm.collectAsState()
    vm.collectSideEffect { if (it is ResetPinSideEffect.SignedIn) onSignedIn() }
    val onCodeStep = state.step == ResetStep.Code
    BackHandler(enabled = !onCodeStep) { vm.backToCode() }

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
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 12.dp),
        ) {
            Box(
                Modifier.size(52.dp).clickable { if (onCodeStep) onBack() else vm.backToCode() },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("Back", "वापस"), Modifier.size(32.dp)) }

            Text(if (onCodeStep) tr("Reset your PIN", "पिन रीसेट करें") else tr("Choose a new PIN", "नया पिन चुनें"), Modifier.padding(top = 4.dp), fontFamily = Yatra, fontSize = 42.sp, lineHeight = 46.sp)
            Text(
                if (onCodeStep) tr("Ask a distributor you have added for a reset code, then type its $RESET_CODE_LENGTH digits here.", "अपने जोड़े हुए वितरक से रीसेट कोड माँगें, फिर उसके $RESET_CODE_LENGTH अंक यहाँ डालें।")
                else tr("Pick $PIN_LENGTH digits you will remember. You will use them to log in.", "$PIN_LENGTH ऐसे अंक चुनें जो आपको याद रहें। इन्हीं से लॉगिन करेंगे।"),
                Modifier.padding(top = 8.dp),
                fontSize = 22.sp,
                color = Ds.Sub,
                lineHeight = 31.sp,
            )

            Row(
                Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .drawBehind { drawRect(Ds.Ink, Offset(0f, size.height - 2.dp.toPx()), Size(size.width, 2.dp.toPx())) },
                verticalAlignment = Alignment.CenterVertically,
            ) { Text(prettyPhone(state.phone), fontSize = 24.sp, fontWeight = FontWeight.Bold) }

            // A fresh input per step, so the keyboard stays up and starts empty.
            key(state.step) {
                if (onCodeStep) PinInput(state.code, vm::setCode, Modifier.padding(top = 28.dp), length = RESET_CODE_LENGTH, onDone = vm::next, autoDone = true)
                else PinInput(state.pin, vm::setPin, Modifier.padding(top = 28.dp), onDone = vm::submit, autoDone = true)
            }

            if (state.error.isNotEmpty()) {
                Text(state.error, Modifier.padding(top = 12.dp), color = Ds.Stamp, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 26.sp)
            }
        }

        PrimaryButton(
            if (onCodeStep) tr("Next", "आगे") else tr("Set new PIN and log in", "नया पिन सेट करें और लॉगिन करें"),
            onClick = { if (onCodeStep) vm.next() else vm.submit() },
            enabled = if (onCodeStep) state.code.length == RESET_CODE_LENGTH else state.pin.length == PIN_LENGTH,
            loading = state.busy,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 20.dp),
            height = 62.dp,
        )
    }
}
