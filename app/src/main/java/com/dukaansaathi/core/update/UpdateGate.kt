package com.dukaansaathi.core.update

import android.app.Activity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability

/**
 * Asks Google Play whether a newer version exists. When it does, [required] turns true and the
 * app shows a screen nobody can get past; its button opens Play's own full-screen update.
 * Builds that did not come from Play (Android Studio, a sent APK) never report an update.
 */
class UpdateGate(private val activity: Activity) {
    private val manager = AppUpdateManagerFactory.create(activity)
    private var info: AppUpdateInfo? = null

    var required by mutableStateOf(false)
        private set

    lateinit var launcher: ActivityResultLauncher<IntentSenderRequest>

    /** Run on every start and resume, so an update left half done carries on. */
    fun check(autoStart: Boolean = true) {
        manager.appUpdateInfo.addOnSuccessListener { found ->
            info = found
            val pending = found.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                found.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            val running = found.updateAvailability() ==
                UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
            required = pending || running
            if (autoStart && running) start()
        }
    }

    fun start() {
        val found = info ?: return check()
        manager.startUpdateFlowForResult(
            found,
            launcher,
            AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
        )
    }
}
