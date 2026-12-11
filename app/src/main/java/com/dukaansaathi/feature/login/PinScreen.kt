package com.dukaansaathi.feature.login

import com.dukaansaathi.core.i18n.tr
import androidx.compose.runtime.key
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.imePadding
import com.dukaansaathi.core.designsystem.*
import com.dukaansaathi.core.model.*
import com.dukaansaathi.ui.theme.*
import androidx.compose.runtime.getValue
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun prettyPhone(p: String) = "+91 ${p.take(5)} ${p.drop(5)}"

@Composable
fun PinScreen(vm: PinViewModel, onBack: () -> Unit, onForgot: () -> Unit, onSignedIn: () -> Unit) {
    val state by vm.collectAsState()
    vm.collectSideEffect { if (it is PinSideEffect.SignedIn) onSignedIn() }
    val pin = state.pin
    val error = state.error
    val returning = state.returning

    BackHandler(enabled = state.confirming) { vm.backToFirst() }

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
                Modifier.size(52.dp).clickable { if (state.confirming) vm.backToFirst() else onBack() },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("Back", "वापस"), Modifier.size(32.dp)) }

            Text(if (returning) tr("Welcome back", "फिर स्वागत है") else if (state.confirming) tr("Confirm your PIN", "अपना PIN पक्का करें") else tr("Create your PIN", "अपना PIN बनाएँ"), Modifier.padding(top = 4.dp), fontFamily = Yatra, fontSize = 42.sp, lineHeight = 46.sp)
            Text(
                if (returning) tr("Enter your 4-digit PIN.", "अपना 4 अंकों का PIN डालें।")
            else if (state.confirming) tr("Type the same 4 digits again.", "वही 4 अंक फिर से डालें।")
            else tr("Pick 4 digits you will remember. You will enter it every time you open the app.", "4 ऐसे अंक चुनें जो आपको याद रहें। ऐप खोलने पर हर बार यही डालना होगा।"),
                Modifier.padding(top = 8.dp),
                fontSize = 22.sp,
                color = Ds.Sub,
                lineHeight = 31.sp,
            )

            Row(
                Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth()
                    .drawBehind { drawRect(Ds.Ink, Offset(0f, size.height - 2.dp.toPx()), Size(size.width, 2.dp.toPx())) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(prettyPhone(state.phone), Modifier.weight(1f), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Box(Modifier.heightIn(min = 48.dp).clickable(onClick = onBack).padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
                    Text(
                        tr("Change", "बदलें"),
                        color = Ds.Primary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline,
                    )
                }
            }

            // A fresh input for the confirm step, so the keyboard stays up and starts empty.
            key(state.confirming) { PinInput(pin, vm::setPin, Modifier.padding(top = 28.dp), onDone = vm::submit, autoDone = true) }

            if (error.isNotEmpty()) {
                Text(error, Modifier.padding(top = 12.dp), color = Ds.Stamp, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }

            if (returning) {
                Column(Modifier.padding(top = 14.dp)) {
                    Box(Modifier.heightIn(min = 48.dp).clickable(onClick = onForgot), contentAlignment = Alignment.CenterStart) {
                        Text(tr("Forgot PIN?", "PIN भूल गए?"), color = Ds.Primary, fontSize = 22.sp, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)
                    }
                    Text(tr("Your distributor can give you a reset code.", "आपका वितरक आपको रीसेट कोड दे सकता है।"), fontSize = 18.sp, color = Ds.Sub)
                }
            }
        }

        PrimaryButton(
            if (returning) tr("Login", "लॉगिन") else if (state.confirming) tr("Set PIN and continue", "PIN सेट करें और आगे बढ़ें") else tr("Next", "आगे"),
            onClick = vm::submit,
            enabled = pin.length == PIN_LENGTH,
            loading = state.busy,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 20.dp),
            height = 62.dp,
        )
    }
}
