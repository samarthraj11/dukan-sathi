package com.dukaansaathi.feature.update

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dukaansaathi.core.designsystem.PrimaryButton
import com.dukaansaathi.core.i18n.tr
import com.dukaansaathi.ui.theme.Ds

/** Full-screen stop shown while a newer version is waiting on Google Play. */
@Composable
fun UpdateScreen(onUpdate: () -> Unit) {
    BackHandler {}
    Box(
        Modifier.fillMaxSize().background(Color.White).statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                Modifier.size(104.dp).clip(CircleShape).background(Ds.GoldTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.SystemUpdate, null, Modifier.size(52.dp), tint = Ds.AmberText)
            }
            Text(
                tr("Please update the app", "कृपया ऐप अपडेट करें"),
                fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ds.Ink, textAlign = TextAlign.Center,
            )
            Text(
                tr(
                    "A new version is ready. Update to keep ordering.",
                    "नया वर्ज़न तैयार है। ऑर्डर जारी रखने के लिए अपडेट करें।",
                ),
                fontSize = 18.sp, color = Ds.Sub, textAlign = TextAlign.Center,
            )
        }
        PrimaryButton(
            tr("Update now", "अभी अपडेट करें"), onUpdate,
            Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
        )
    }
}
