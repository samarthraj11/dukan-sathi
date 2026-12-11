package com.dukaansaathi.core.designsystem

import com.dukaansaathi.core.i18n.tr
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dukaansaathi.core.model.OrderStatus
import com.dukaansaathi.ui.theme.Ds

/** The coloured tag on an order in any list. */
@Composable
fun StatusTag(status: OrderStatus) {
    val (fill, ink) = when (status) {
        OrderStatus.Placed -> Ds.GoldTint to Ds.Ink
        OrderStatus.Confirmed, OrderStatus.Packed, OrderStatus.OnTheWay -> Ds.GreenTint to Ds.GreenText
        OrderStatus.Delivered -> Ds.Soft to Ds.Sub
        OrderStatus.Rejected, OrderStatus.Cancelled -> Ds.Soft to Ds.Stamp
    }
    Text(
        status.label,
        Modifier.clip(RoundedCornerShape(6.dp)).background(fill).padding(horizontal = 10.dp),
        color = ink,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
    )
}

/** A failed load, with a way to try again. */
@Composable
fun ErrorBar(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Ds.GoldTint).clickable(onClick = onRetry).padding(14.dp),
    ) {
        Text(message, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp)
        Text(tr("Tap to try again", "फिर कोशिश करने के लिए छुएँ"), color = Ds.Primary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

/** Home and Catalogue before any distributor has approved this shop. */
@Composable
fun NoDistributor(loading: Boolean, waiting: Boolean, error: String, onRetry: () -> Unit, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when {
            loading -> Loader()
            error.isNotEmpty() -> ErrorBar(error, onRetry)
            else -> {
                Text(if (waiting) tr("Waiting for approval", "मंज़ूरी का इंतज़ार") else tr("Add your distributor", "अपना वितरक जोड़ें"), fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(
                    if (waiting) tr("You can order once they approve you.", "मंज़ूरी मिलते ही आप ऑर्डर कर सकेंगे।") else tr("Search their name and enter their PIN.", "उनका नाम खोजें और उनका PIN डालें।"),
                    fontSize = 20.sp,
                    color = Ds.Sub,
                    textAlign = TextAlign.Center,
                )
                if (waiting) PrimaryButton(tr("Check again", "फिर से जाँचें"), onRetry)
                Box(Modifier.fillMaxWidth()) {
                    if (waiting) OutlineButton(tr("Add distributor", "वितरक जोड़ें"), onAdd) else PrimaryButton(tr("Add distributor", "वितरक जोड़ें"), onAdd)
                }
            }
        }
    }
}
