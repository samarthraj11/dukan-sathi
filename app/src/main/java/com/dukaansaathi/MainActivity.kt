package com.dukaansaathi

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import com.dukaansaathi.app.AppContainer
import com.dukaansaathi.app.navigation.DukaanApp
import com.dukaansaathi.core.update.UpdateGate
import com.dukaansaathi.feature.update.UpdateScreen
import com.dukaansaathi.ui.theme.DukaanTheme

class MainActivity : ComponentActivity() {
    private val updates by lazy { UpdateGate(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppContainer.initialize(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.WHITE, AndroidColor.WHITE),
        )
        updates.launcher = registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
            updates.check(autoStart = false)
        }
        setContent {
            DukaanTheme {
                if (updates.required) UpdateScreen(onUpdate = updates::start) else DukaanApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updates.check()
    }
}
