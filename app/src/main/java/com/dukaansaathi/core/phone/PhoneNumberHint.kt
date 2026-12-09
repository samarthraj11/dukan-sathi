package com.dukaansaathi.core.phone

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.auth.api.identity.GetPhoneNumberHintIntentRequest
import com.google.android.gms.auth.api.identity.Identity

/**
 * Google Play services' number picker: a sheet listing the numbers on this phone. Nothing is read until
 * the person taps one, and no permission is needed. Returns a function that opens it; if the phone has
 * no Play services or no numbers, the sheet simply does not appear and the person types the number.
 */
@Composable
fun rememberPhoneNumberHint(onPicked: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
        val data = result.data ?: return@rememberLauncherForActivityResult
        val activity = context.findActivity() ?: return@rememberLauncherForActivityResult
        try {
            val number = Identity.getSignInClient(activity).getPhoneNumberFromIntent(data)
            tenDigits(number)?.let(onPicked)
        } catch (e: Exception) {
            // Cancelled or unreadable: leave the field as it is.
        }
    }
    return remember(context, launcher) {
        {
            val activity = context.findActivity()
            if (activity != null) {
                Identity.getSignInClient(activity)
                    .getPhoneNumberHintIntent(GetPhoneNumberHintIntentRequest.builder().build())
                    .addOnSuccessListener { launcher.launch(IntentSenderRequest.Builder(it).build()) }
                    .addOnFailureListener { }
            }
        }
    }
}

/** "+91 98765 43210" and "919876543210" both become "9876543210"; anything that is not an Indian mobile is dropped. */
internal fun tenDigits(number: String): String? {
    val digits = number.filter(Char::isDigit)
    val local = if (digits.length > 10) digits.takeLast(10) else digits
    return local.takeIf { it.length == 10 && it.first() in '6'..'9' }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
