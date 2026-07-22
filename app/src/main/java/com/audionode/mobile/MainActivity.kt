package com.audionode.mobile

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.audionode.mobile.ui.navigation.NavGraph
import com.audionode.mobile.ui.theme.AudioNodeMobileTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        // Permission handled in Compose UI, but we can log it here if needed
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initial permission check if needed, though handled in HomeScreen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Optional: Request on startup or wait for user action
        }

        setContent {
            AudioNodeMobileTheme {
                NavGraph()
            }
        }
    }
}
