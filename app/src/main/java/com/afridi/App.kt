package com.afridi.app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.afridi.core.design.AfridiColors
import com.afridi.core.design.AfridiTheme
import com.afridi.ui.DashboardScreen
import com.afridi.ui.LaunchScreen

class App : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AfridiApp()
        }
    }
}

@Composable
fun AfridiApp() {
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        Log.i("AFRIDI_STARTUP", "Splash shown; dismissing after splash duration")
        delay(1200L)
        showSplash = false
        Log.i("AFRIDI_STARTUP", "Splash dismissed; dashboard requested")
    }

    AnimatedVisibility(
        visible = showSplash,
        enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(800)),
        exit = fadeOut(animationSpec = androidx.compose.animation.core.tween(800))
    ) {
        if (showSplash) {
            LaunchScreen()
        }
    }

    if (!showSplash) {
        DashboardScreen()
    }
}
