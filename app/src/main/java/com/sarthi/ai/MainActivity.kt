package com.sarthi.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.view.WindowCompat
import com.sarthi.ai.ui.SarthiRoot
import com.sarthi.ai.ui.theme.SarthiTheme
import com.sarthi.ai.utils.PermissionsHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val permLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { _ -> }
        setContent {
            SarthiTheme {
                var bootDone by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) {
                    PermissionsHelper.requestInitial(this@MainActivity, permLauncher)
                    bootDone = true
                }
                if (bootDone) SarthiRoot()
            }
        }
    }
}
