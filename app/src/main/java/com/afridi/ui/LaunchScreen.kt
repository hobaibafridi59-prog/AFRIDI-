package com.afridi.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import com.afridi.core.design.AfridiColors
import com.afridi.core.design.AfridiTheme
import com.afridi.core.design.AnimatedAiOrb
import com.afridi.core.design.AfridiTypography
import com.afridi.core.design.OrbState

@Composable
fun LaunchScreen() {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 1000)
    )
    val alpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 800)
    )

    LaunchedEffect(Unit) {
        // Splash auto-advances handled by parent
    }

    AfridiTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedAiOrb(
                modifier = Modifier
                    .size(90.dp)
                    .scale(scale)
                    .alpha(alpha),
                state = OrbState.Listening
            )
            Text(
                text = "AFRIDI",
                style = AfridiTypography.DisplayLarge,
                color = AfridiColors.ElectricBlue,
                modifier = Modifier
                    .padding(top = 32.dp)
                    .alpha(alpha)
            )
            Text(
                text = "Premium AI Phone Agent",
                style = AfridiTypography.BodyLarge,
                color = AfridiColors.Silver,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .alpha(alpha)
            )
        }
    }
}
