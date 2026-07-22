package com.audionode.mobile.ui.home

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.audionode.mobile.core.model.ConnectionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                viewModel.startStreaming()
            }
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AudioNode Mobile", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatusCard(
                title = "Connection Status",
                content = uiState.connectionState.toStatusString(),
                color = uiState.connectionState.toColor()
            )

            StatusCard(
                title = "Server Endpoint",
                content = if (uiState.serverIp.isNotEmpty()) "${uiState.serverIp}:${uiState.port}" else "Not configured"
            )

            DeviceInfoCard()

            Spacer(modifier = Modifier.weight(1f))

            ControlSection(
                connectionState = uiState.connectionState,
                onStart = {
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                onStop = { viewModel.stopStreaming() }
            )
        }
    }
}

@Composable
fun StatusCard(
    title: String,
    content: String,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(text = content, style = MaterialTheme.typography.titleLarge, color = color)
        }
    }
}

@Composable
fun DeviceInfoCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = "Device Information", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Model: ${Build.MODEL}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun ControlSection(
    connectionState: ConnectionState,
    onStart: () -> Unit,
    onStop: () -> Unit
) {
    val isStreaming = connectionState != ConnectionState.Disconnected
    
    Button(
        onClick = if (isStreaming) onStop else onStart,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = if (isStreaming) {
            ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        } else {
            ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        }
    ) {
        Text(
            text = if (isStreaming) "Stop Streaming" else "Start Streaming",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun ConnectionState.toStatusString(): String = when (this) {
    ConnectionState.Disconnected -> "Ready to stream"
    ConnectionState.Connecting -> "Connecting..."
    ConnectionState.Connected -> "Streaming Live"
    is ConnectionState.Error -> "Error: $message"
}

@Composable
private fun ConnectionState.toColor(): Color = when (this) {
    ConnectionState.Disconnected -> MaterialTheme.colorScheme.onSurface
    ConnectionState.Connecting -> MaterialTheme.colorScheme.secondary
    ConnectionState.Connected -> Color(0xFF4CAF50)
    is ConnectionState.Error -> MaterialTheme.colorScheme.error
}
