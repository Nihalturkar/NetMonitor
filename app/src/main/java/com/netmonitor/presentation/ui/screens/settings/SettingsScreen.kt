package com.netmonitor.presentation.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.netmonitor.presentation.viewmodel.SettingsViewModel
import com.netmonitor.util.PermissionUtil

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val serviceEnabled by viewModel.serviceEnabled.collectAsStateWithLifecycle()
    val globalLimit by viewModel.globalLimit.collectAsStateWithLifecycle()
    val allLimits by viewModel.allLimits.collectAsStateWithLifecycle()

    var showLimitDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ===== Speed Monitor Service =====
        SettingsCard(title = "Speed Monitor Service") {
            SettingsToggle(
                label = "Enable speed monitoring",
                description = "Persistent notification with live speed",
                checked = serviceEnabled,
                onCheckedChange = { viewModel.toggleService(it) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ===== Data Limit =====
        SettingsCard(title = "Daily Data Limit") {
            if (globalLimit != null) {
                Text(
                    "Current limit: ${globalLimit!!.limitFormatted}",
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            Button(onClick = { showLimitDialog = true }) {
                Text(if (globalLimit != null) "Change Limit" else "Set Limit")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ===== Permissions =====
        SettingsCard(title = "Permissions") {
            PermissionRow(
                label = "Usage Access",
                granted = PermissionUtil.hasUsageStatsPermission(context),
                onGrant = {
                    context.startActivity(PermissionUtil.usageStatsSettingsIntent())
                }
            )
            HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f))
            PermissionRow(
                label = "Notifications",
                granted = PermissionUtil.hasNotificationPermission(context),
                onGrant = { /* handled via runtime permission in MainActivity */ }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ===== App Limits List =====
        if (allLimits.isNotEmpty()) {
            SettingsCard(title = "Configured Limits") {
                allLimits.forEach { limit ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = limit.packageName ?: "Global",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                limit.limitFormatted,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(onClick = { viewModel.deleteLimit(limit.id) }) {
                                Text("Remove", color = Color.Red, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }

    if (showLimitDialog) {
        DataLimitDialog(
            onDismiss = { showLimitDialog = false },
            onConfirm = { gb ->
                val bytes = (gb * 1024 * 1024 * 1024).toLong()
                viewModel.setGlobalLimit(bytes)
                showLimitDialog = false
            }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun SettingsToggle(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = MaterialTheme.colorScheme.onSurface)
            Text(description, fontSize = 12.sp, color = Color.Gray)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun PermissionRow(
    label: String,
    granted: Boolean,
    onGrant: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, color = MaterialTheme.colorScheme.onSurface)
            Text(
                if (granted) "Granted" else "Not granted",
                fontSize = 12.sp,
                color = if (granted) Color(0xFF4CAF50) else Color(0xFFFF5722)
            )
        }
        if (!granted) {
            TextButton(onClick = onGrant) {
                Text("Grant")
            }
        }
    }
}

@Composable
private fun DataLimitDialog(
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var text by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Daily Data Limit") },
        text = {
            Column {
                Text("Enter limit in GB", fontSize = 14.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Limit (GB)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val gb = text.toDoubleOrNull()
                    if (gb != null && gb > 0) onConfirm(gb)
                }
            ) { Text("Set") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
