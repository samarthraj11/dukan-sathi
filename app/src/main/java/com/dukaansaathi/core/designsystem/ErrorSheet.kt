package com.dukaansaathi.core.designsystem

import com.dukaansaathi.core.i18n.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dukaansaathi.ui.theme.Ds
import com.dukaansaathi.ui.theme.Yatra

/**
 * Slides up when a call to the server fails, with the reason and a way to try again.
 * Pass the screen's current error: nothing shows while it is empty, and closing the sheet hides it until
 * the error changes or clears (a retry clears it first, so a second failure shows the sheet again).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ErrorSheet(error: String, onRetry: () -> Unit) {
    if (error.isEmpty()) return
    var shown by remember { mutableStateOf(true) }
    if (!shown) return
    ModalBottomSheet(
        onDismissRequest = { shown = false },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(Modifier.size(64.dp).clip(CircleShape).background(Ds.GoldTint), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.ErrorOutline, null, Modifier.size(38.dp), tint = Ds.Stamp)
            }
            Text(tr("That did not work", "यह नहीं हो पाया"), fontFamily = Yatra, fontSize = 32.sp, textAlign = TextAlign.Center)
            Text(error, fontSize = 21.sp, color = Ds.Sub, textAlign = TextAlign.Center, lineHeight = 29.sp, fontWeight = FontWeight.Medium)
            PrimaryButton(tr("Try again", "फिर कोशिश करें"), onClick = { shown = false; onRetry() }, height = 62.dp, modifier = Modifier.padding(top = 6.dp))
            OutlineButton(tr("Close", "बंद करें"), onClick = { shown = false }, height = 56.dp)
        }
    }
}
