package com.afridi.ui

import android.Manifest
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalContentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.icons.default.Mic
import androidx.compose.material3.icons.default.MicOff
import androidx.compose.material3.icons.default.Settings
import androidx.compose.material3.icons.default.Teleport
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.afridi.core.design.AfridiColors
import com.afridi.core.design.AfridiTheme
import com.afridi.core.design.AfridiTypography
import com.afridi.core.design.AnimatedAiOrb
import com.afridi.core.design.GlassSurface
import com.afridi.core.design.OrbState
import com.afridi.core.design.StatusIndicator
import com.afridi.feature.voiceagent.VoiceManager
import com.afridi.ui.components.QuickActionButton
import com.afridi.ui.components.SettingsShortcut
import com.afridi.ui.components.VoiceActionButton

@Composable
fun DashboardScreen() {
    val context = LocalContentActivity.current ?: return

    var orbState by remember { mutableStateOf(OrbState.Idle) }
    var isListening by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Ready") }
    var recognizedText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var permissionGranted by remember { mutableStateOf(false) }
    var ttsInitialized by remember { mutableStateOf(false) }

    val voiceManager = remember { VoiceManager.init(context) }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        if (granted) {
            voiceManager.initializeTts { success ->
                ttsInitialized = success
                if (!success) {
                    errorMessage = "Text-to-speech initialization failed"
                }
            }
        } else {
            errorMessage = "Microphone permission is required for voice input"
        }
    }

    DisposableEffect(voiceManager) {
        voiceManager.setCallbacks(
            onResult = { text ->
                recognizedText = text
                orbState = OrbState.Thinking
                statusText = "Processing..."
            },
            onError = { error ->
                errorMessage = error
                orbState = OrbState.Error
                statusText = "Error"
            },
            onListeningChanged = { listening ->
                isListening = listening
                orbState = if (listening) OrbState.Listening else OrbState.Idle
                statusText = if (listening) "Listening..." else "Ready"
            },
            onSpeakingChanged = { speaking ->
                orbState = if (speaking) OrbState.Speaking else OrbState.Idle
                statusText = if (speaking) "Speaking..." else "Ready"
            }
        )

        if (!permissionGranted) {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }

        onDispose {
            voiceManager.stopListening()
            voiceManager.stopSpeaking()
        }
    }

    val onToggleListening = {
        if (!permissionGranted) {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return@remember
        }
        if (!voiceManager.isSpeechRecognitionAvailable()) {
            errorMessage = "Speech recognition is not available on this device"
            orbState = OrbState.Error
            statusText = "Not available"
            return@remember
        }
        if (isListening) {
            voiceManager.stopListening()
        } else {
            errorMessage = ""
            recognizedText = ""
            orbState = OrbState.Listening
            statusText = "Listening..."
            voiceManager.startListening("en-US")
        }
    }

    val onSpeak = { text: String ->
        if (ttsInitialized) {
            orbState = OrbState.Speaking
            statusText = "Speaking..."
            voiceManager.speak(text, "en-US")
        }
    }

    val recentItems = listOf(
        RecentItem("Voice recognition initialized", "Just now", OrbState.Success),
        RecentItem("Microphone permission requested", "Just now", if (permissionGranted) OrbState.Success else OrbState.Idle)
    )

    AfridiTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            TopBar()

            Spacer(modifier = Modifier.height(24.dp))

            PermissionSection(
                permissionGranted = permissionGranted,
                onRequestPermission = {
                    requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            OrbSection(
                state = orbState,
                statusText = statusText,
                onOrbClick = onToggleListening
            )

            Spacer(modifier = Modifier.height(16.dp))

            RecognizedTextSection(text = recognizedText)

            Spacer(modifier = Modifier.height(16.dp))

            ErrorSection(message = errorMessage)

            Spacer(modifier = Modifier.height(32.dp))

            VoiceActionButton(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                isListening = isListening,
                onClick = onToggleListening
            )

            Spacer(modifier = Modifier.height(32.dp))

            QuickActionsSection()

            Spacer(modifier = Modifier.height(24.dp))

            RecentActivitySection(recentItems = recentItems)

            Spacer(modifier = Modifier.height(24.dp))

            BottomShortcutsSection()
        }
    }
}

@Composable
fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "AFRIDI",
            style = com.afridi.core.design.AfridiTypography.HeadlineMedium,
            color = AfridiColors.ElectricBlue
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { }) {
                Icon(
                    imageVector = androidx.compose.material3.icons.default.Notifications,
                    contentDescription = "Notifications",
                    tint = AfridiColors.OnSurfaceVariant
                )
            }
            IconButton(onClick = { }) {
                Icon(
                    imageVector = androidx.compose.material3.icons.default.MoreVerts,
                    contentDescription = "More options",
                    tint = AfridiColors.OnSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun PermissionSection(
    permissionGranted: Boolean,
    onRequestPermission: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (permissionGranted) androidx.compose.material3.icons.default.CheckCircle else androidx.compose.material3.icons.default.NotificationImportant,
            contentDescription = "Microphone permission",
            tint = if (permissionGranted) AfridiColors.ElectricBlue else AfridiColors.OnSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = if (permissionGranted) "Microphone access granted" else "Microphone permission required",
                style = com.afridi.core.design.AfridiTypography.BodyMedium,
                color = if (permissionGranted) AfridiColors.ElectricBlue else AfridiColors.OnSurfaceVariant
            )
            if (!permissionGranted) {
                Text(
                    text = "AFRIDI needs microphone access to hear your voice commands.",
                    style = com.afridi.core.design.AfridiTypography.Caption,
                    color = AfridiColors.OnSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (!permissionGranted) {
            androidx.compose.material3.TextButton(onClick = onRequestPermission) {
                Text(
                    text = "Grant Access",
                    style = com.afridi.core.design.AfridiTypography.LabelLarge,
                    color = AfridiColors.ElectricBlue
                )
            }
        }
    }
}

@Composable
fun RecognizedTextSection(text: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (text.isNotEmpty()) {
            GlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "You said:",
                        style = com.afridi.core.design.AfridiTypography.Caption,
                        color = AfridiColors.OnSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = text,
                        style = com.afridi.core.design.AfridiTypography.BodyLarge,
                        color = AfridiColors.OnSurface
                    )
                }
            }
        }
    }
}

@Composable
fun ErrorSection(message: String) {
    if (message.isEmpty()) return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material3.icons.default.Error,
                    contentDescription = "Error",
                    tint = AfridiColors.Error,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = message,
                    style = com.afridi.core.design.AfridiTypography.BodyMedium,
                    color = AfridiColors.OnSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun OrbSection(
    state: OrbState,
    statusText: String,
    onOrbClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedAiOrb(
            modifier = Modifier.size(110.dp),
            state = state,
            onClick = onOrbClick
        )
        Spacer(modifier = Modifier.height(20.dp))
        StatusIndicator(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            state = state,
            label = statusText
        )
    }
}

@Composable
fun QuickActionsSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "Quick Actions",
            style = com.afridi.core.design.AfridiTypography.TitleLarge,
            color = AfridiColors.OnSurface,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionButton(
                icon = {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material3.icons.default.Mic,
                        contentDescription = "Voice AI",
                        tint = AfridiColors.ElectricBlue,
                        modifier = androidx.compose.ui.Modifier.size(24.dp)
                    )
                },
                label = "Voice AI",
                onClick = { }
            )
            QuickActionButton(
                icon = {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material3.icons.default.CameraAlt,
                        contentDescription = "Vision AI",
                        tint = AfridiColors.ElectricBlue,
                        modifier = androidx.compose.ui.Modifier.size(24.dp)
                    )
                },
                label = "Vision AI",
                onClick = { }
            )
            QuickActionButton(
                icon = {
                    androidx.compose.material3.Icon(
                        imageVector = androidx.compose.material3.icons.default.Smartphone,
                        contentDescription = "Phone Control",
                        tint = AfridiColors.ElectricBlue,
                        modifier = androidx.compose.ui.Modifier.size(24.dp)
                    )
                },
                label = "Phone Control",
                onClick = { }
            )
        }
    }
}

@Composable
fun RecentActivitySection(recentItems: List<RecentItem>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "Recent Activity",
            style = com.afridi.core.design.AfridiTypography.TitleLarge,
            color = AfridiColors.OnSurface,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
        ) {
            items(recentItems) { recentItem ->
                val itemState = recentItem.state
                GlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(bottom = 8.dp)
                        .clickable(enabled = true, onClick = { })
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(28.dp).clip(androidx.compose.foundation.shape.CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            when (itemState) {
                                OrbState.Success -> {
                                    androidx.compose.material3.Icon(
                                        imageVector = androidx.compose.material3.icons.default.CheckCircle,
                                        contentDescription = "Success",
                                        tint = AfridiColors.ElectricBlue,
                                        modifier = androidx.compose.ui.Modifier.size(18.dp)
                                    )
                                }
                                OrbState.Error -> {
                                    androidx.compose.material3.Icon(
                                        imageVector = androidx.compose.material3.icons.default.Error,
                                        contentDescription = "Error",
                                        tint = AfridiColors.Error,
                                        modifier = androidx.compose.ui.Modifier.size(18.dp)
                                    )
                                }
                                else -> {
                                    androidx.compose.material3.Icon(
                                        imageVector = androidx.compose.material3.icons.default.Info,
                                        contentDescription = "Info",
                                        tint = AfridiColors.OnSurfaceVariant,
                                        modifier = androidx.compose.ui.Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = androidx.compose.foundation.layout.width(12.dp))
                        Column {
                            Text(
                                text = recentItem.title,
                                style = com.afridi.core.design.AfridiTypography.BodyMedium,
                                color = AfridiColors.OnSurface
                            )
                            Text(
                                text = recentItem.timestamp,
                                style = com.afridi.core.design.AfridiTypography.Caption,
                                color = AfridiColors.OnSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomShortcutsSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Settings & Security",
            style = com.afridi.core.design.AfridiTypography.TitleLarge,
            color = AfridiColors.OnSurface,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        SettingsShortcut(
            icon = {
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material3.icons.default.Security,
                    contentDescription = "Security",
                    tint = AfridiColors.ElectricBlue,
                    modifier = androidx.compose.ui.Modifier.size(20.dp)
                )
            },
            label = "Security Settings",
            onClick = { }
        )
        Spacer(modifier = Modifier.height(12.dp))
        SettingsShortcut(
            icon = {
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material3.icons.default.PrivacyTip,
                    contentDescription = "Privacy",
                    tint = AfridiColors.ElectricBlue,
                    modifier = androidx.compose.ui.Modifier.size(20.dp)
                )
            },
            label = "Privacy Controls",
            onClick = { }
        )
    }
}

data class RecentItem(
    val title: String,
    val timestamp: String,
    val state: OrbState
)

@Preview(showBackground = true, name = "Dashboard - Idle")
@Composable
fun PreviewDashboardIdle() {
    AfridiTheme {
        DashboardPreview(orbState = OrbState.Idle, statusText = "Ready", recognizedText = "", errorMessage = "", permissionGranted = true)
    }
}

@Preview(showBackground = true, name = "Dashboard - Listening")
@Composable
fun PreviewDashboardListening() {
    AfridiTheme {
        DashboardPreview(orbState = OrbState.Listening, statusText = "Listening...", recognizedText = "Hello AFRIDI", errorMessage = "", permissionGranted = true)
    }
}

@Preview(showBackground = true, name = "Dashboard - Speaking")
@Composable
fun PreviewDashboardSpeaking() {
    AfridiTheme {
        DashboardPreview(orbState = OrbState.Speaking, statusText = "Speaking...", recognizedText = "How can I help you?", errorMessage = "", permissionGranted = true)
    }
}

@Preview(showBackground = true, name = "Dashboard - Error")
@Composable
fun PreviewDashboardError() {
    AfridiTheme {
        DashboardPreview(orbState = OrbState.Error, statusText = "Error", recognizedText = "", errorMessage = "Microphone permission required", permissionGranted = false)
    }
}

@Preview(showBackground = true, name = "AI Orb - Idle")
@Composable
fun PreviewOrbIdle() {
    AfridiTheme {
        AnimatedAiOrb(modifier = Modifier.size(110.dp), state = OrbState.Idle)
    }
}

@Preview(showBackground = true, name = "AI Orb - Listening")
@Composable
fun PreviewOrbListening() {
    AfridiTheme {
        AnimatedAiOrb(modifier = Modifier.size(110.dp), state = OrbState.Listening)
    }
}

@Preview(showBackground = true, name = "AI Orb - Speaking")
@Composable
fun PreviewOrbSpeaking() {
    AfridiTheme {
        AnimatedAiOrb(modifier = Modifier.size(110.dp), state = OrbState.Speaking)
    }
}

@Preview(showBackground = true, name = "AI Orb - Success")
@Composable
fun PreviewOrbSuccess() {
    AfridiTheme {
        AnimatedAiOrb(modifier = Modifier.size(110.dp), state = OrbState.Success)
    }
}

@Preview(showBackground = true, name = "AI Orb - Error")
@Composable
fun PreviewOrbError() {
    AfridiTheme {
        AnimatedAiOrb(modifier = Modifier.size(110.dp), state = OrbState.Error)
    }
}

@Preview(showBackground = true, name = "Quick Action Buttons")
@Composable
fun PreviewQuickActions() {
    AfridiTheme {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Quick Actions",
                style = AfridiTypography.TitleLarge,
                color = AfridiColors.OnSurface,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionButton(
                    icon = {
                        androidx.compose.material3.Icon(
                            imageVector = androidx.compose.material3.icons.default.Mic,
                            contentDescription = "Voice AI",
                            tint = AfridiColors.ElectricBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = "Voice AI",
                    onClick = { }
                )
                QuickActionButton(
                    icon = {
                        androidx.compose.material3.Icon(
                            imageVector = androidx.compose.material3.icons.default.CameraAlt,
                            contentDescription = "Vision AI",
                            tint = AfridiColors.ElectricBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = "Vision AI",
                    onClick = { }
                )
                QuickActionButton(
                    icon = {
                        androidx.compose.material3.Icon(
                            imageVector = androidx.compose.material3.icons.default.Smartphone,
                            contentDescription = "Phone Control",
                            tint = AfridiColors.ElectricBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = "Phone Control",
                    onClick = { }
                )
            }
        }
    }
}

@Composable
fun DashboardPreview(
    orbState: OrbState,
    statusText: String,
    recognizedText: String,
    errorMessage: String,
    permissionGranted: Boolean
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "AFRIDI",
                style = AfridiTypography.HeadlineMedium,
                color = AfridiColors.ElectricBlue
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        OrbSection(
            state = orbState,
            statusText = statusText,
            onOrbClick = { }
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (recognizedText.isNotEmpty()) {
            GlassSurface(
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "You said:",
                        style = AfridiTypography.Caption,
                        color = AfridiColors.OnSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = recognizedText,
                        style = AfridiTypography.BodyLarge,
                        color = AfridiColors.OnSurface
                    )
                }
            }
        }

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            GlassSurface(
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = androidx.compose.material3.icons.default.Error,
                        contentDescription = "Error",
                        tint = AfridiColors.Error,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = errorMessage,
                        style = AfridiTypography.BodyMedium,
                        color = AfridiColors.OnSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            VoiceActionButton(
                modifier = Modifier,
                isListening = orbState == OrbState.Listening,
                onClick = { }
            )
        }
    }
}
