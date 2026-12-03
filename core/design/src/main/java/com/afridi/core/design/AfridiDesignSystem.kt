package com.afridi.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import kotlin.math.cos
import kotlin.math.PI
import kotlin.math.sin

object AfridiColors {
    val Black = Color(0xFF0A0A0A)
    val Silver = Color(0xFFE0E0E0)
    val ElectricBlue = Color(0xFF00D4FF)
    val ElectricBlueDim = Color(0xFF008FB3)
    val ElectricBlueGlow = Color(0xFF33E0FF)
    val SurfaceDark = Color(0xFF121212)
    val SurfaceElevated = Color(0xFF1A1A1A)
    val OnSurface = Color(0xFFFFFFFF)
    val OnSurfaceVariant = Color(0xFFB0B0B0)
    val Outline = Color(0xFF333333)
    val GlassSurface = Color(0x1AFFFFFF)
    val GlassBorder = Color(0x33FFFFFF)
    val Success = Color(0xFF00D4FF)
    val Error = Color(0xFF666666)
}

object AfridiTypography {
    val DisplayLarge = TextStyle(fontSize = 34.sp)
    val HeadlineMedium = TextStyle(fontSize = 26.sp)
    val TitleLarge = TextStyle(fontSize = 20.sp)
    val BodyLarge = TextStyle(fontSize = 16.sp)
    val BodyMedium = TextStyle(fontSize = 14.sp)
    val LabelLarge = TextStyle(fontSize = 14.sp)
    val Caption = TextStyle(fontSize = 12.sp)
}

enum class OrbState {
    Idle,
    Listening,
    Thinking,
    Speaking,
    Executing,
    Success,
    Error
}

@Composable
fun AfridiTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    Surface(
        color = AfridiColors.Black,
        modifier = Modifier.fillMaxSize()
    ) {
        content()
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .background(AfridiColors.GlassSurface, shape = CircleShape)
            .border(1.dp, AfridiColors.GlassBorder, shape = CircleShape)
    ) {
        content()
    }
}

@Composable
fun AnimatedAiOrb(
    modifier: Modifier = Modifier,
    orbSize: Dp = 96.dp,
    state: OrbState = OrbState.Idle,
    onClick: (() -> Unit)? = null
) {
    val orbColor = when (state) {
        OrbState.Idle -> AfridiColors.Silver
        OrbState.Listening -> AfridiColors.ElectricBlue
        OrbState.Thinking -> AfridiColors.ElectricBlue
        OrbState.Speaking -> AfridiColors.ElectricBlueGlow
        OrbState.Executing -> AfridiColors.Silver
        OrbState.Success -> AfridiColors.ElectricBlue
        OrbState.Error -> AfridiColors.Error
    }

    Box(
        modifier = modifier
            .size(orbSize)
            .clip(CircleShape)
            .background(orbColor)
            .border(
                2.dp,
                when (state) {
                    OrbState.Idle -> AfridiColors.Outline
                    else -> AfridiColors.ElectricBlue
                },
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "AI",
            color = AfridiColors.Black,
            style = AfridiTypography.LabelLarge,
            modifier = Modifier.align(Alignment.Center)
        )

        if (onClick != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onClick() }
            )
        }
    }
}

@Composable
fun StatusIndicator(
    modifier: Modifier = Modifier,
    state: OrbState,
    label: String
) {
    val dotColor = when (state) {
        OrbState.Idle -> AfridiColors.OnSurfaceVariant
        OrbState.Listening, OrbState.Thinking, OrbState.Speaking, OrbState.Executing -> AfridiColors.ElectricBlue
        OrbState.Success -> AfridiColors.ElectricBlue
        OrbState.Error -> AfridiColors.Error
    }

    Row(
        modifier = modifier,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            style = AfridiTypography.BodyMedium,
            color = AfridiColors.OnSurfaceVariant
        )
    }
}
