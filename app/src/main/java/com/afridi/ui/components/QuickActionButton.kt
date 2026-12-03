package com.afridi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import com.afridi.core.design.AfridiColors
import com.afridi.core.design.AfridiTheme
import com.afridi.core.design.AfridiTypography
import com.afridi.core.design.GlassSurface

@Composable
fun QuickActionButton(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .size(88.dp)
            .clickable(enabled = true, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlassSurface(
            modifier = Modifier
                .size(56.dp)
                .padding(8.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
        }
        Text(
            text = label,
            style = AfridiTypography.LabelLarge,
            color = AfridiColors.OnSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun VoiceActionButton(
    modifier: Modifier = Modifier,
    isListening: Boolean = false,
    onClick: () -> Unit
) {
    val pulse by androidx.compose.animation.core.animateFloatAsState(
        if (isListening) 1.05f else 1f,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 1000)
    )

    Column(
        modifier = modifier
            .clickable(enabled = true, onClick = onClick)
            .scale(pulse),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(
                    if (isListening) AfridiColors.ElectricBlue else AfridiColors.SurfaceElevated,
                    shape = androidx.compose.foundation.shape.CircleShape
                )
                .border(
                    if (isListening) 3.dp else 1.dp,
                    if (isListening) AfridiColors.ElectricBlue else AfridiColors.Outline,
                    shape = androidx.compose.foundation.shape.CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Voice",
                tint = if (isListening) AfridiColors.Black else AfridiColors.OnSurfaceVariant,
                modifier = Modifier.size(32.dp)
            )
        }
        Text(
            text = if (isListening) "Listening" else "Voice",
            style = AfridiTypography.LabelLarge,
            color = if (isListening) AfridiColors.ElectricBlue else AfridiColors.OnSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
fun SettingsShortcut(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    label: String,
    onClick: () -> Unit
) {
    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(enabled = true, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(32.dp),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = label,
                style = AfridiTypography.BodyMedium,
                color = AfridiColors.OnSurface
            )
        }
    }
}
