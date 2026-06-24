package com.netmonitor.presentation.ui.screens.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.netmonitor.presentation.ui.components.AppUsageItem
import com.netmonitor.presentation.ui.components.GradientCard
import com.netmonitor.presentation.ui.components.SpeedGauge
import com.netmonitor.presentation.ui.components.UsagePieChart
import com.netmonitor.presentation.ui.theme.GradientEnd
import com.netmonitor.presentation.ui.theme.GradientGreen
import com.netmonitor.presentation.ui.theme.GradientGreenEnd
import com.netmonitor.presentation.ui.theme.GradientOrange
import com.netmonitor.presentation.ui.theme.GradientOrangeEnd
import com.netmonitor.presentation.ui.theme.GradientRed
import com.netmonitor.presentation.ui.theme.GradientRedEnd
import com.netmonitor.presentation.ui.theme.GradientStart
import com.netmonitor.presentation.viewmodel.DashboardViewModel
import com.netmonitor.util.NetworkUtil

@Composable
fun DashboardScreen(
    onAppClick: (String) -> Unit = {},
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val speed by viewModel.serviceSpeed.collectAsStateWithLifecycle()
    val todayUsage by viewModel.todayUsage.collectAsStateWithLifecycle()
    val topApps by viewModel.topApps.collectAsStateWithLifecycle()
    val globalLimit by viewModel.globalLimit.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Dashboard",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ===== Current Speed Card =====
        GradientCard(startColor = GradientStart, endColor = GradientEnd) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Current Speed",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                SpeedGauge(speedInfo = speed)
                Spacer(modifier = Modifier.height(8.dp))
                val networkLabel = when (speed.networkType) {
                    NetworkUtil.NetworkType.WIFI -> "Connected via WiFi"
                    NetworkUtil.NetworkType.MOBILE -> "Connected via Mobile Data"
                    NetworkUtil.NetworkType.NONE -> "No Network"
                }
                Text(networkLabel, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ===== Today's Usage Card =====
        GradientCard(startColor = GradientGreen, endColor = GradientGreenEnd) {
            Column {
                Text("Today's Usage", color = Color.White, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    todayUsage.totalFormatted,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("WiFi: ${todayUsage.wifiFormatted}", color = Color.White.copy(alpha = 0.8f))
                    Text("Mobile: ${todayUsage.mobileFormatted}", color = Color.White.copy(alpha = 0.8f))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ===== Remaining Data Card =====
        if (globalLimit != null) {
            val limit = globalLimit!!
            val remaining = (limit.limitBytes - todayUsage.totalBytes).coerceAtLeast(0)
            val usedPercent = if (limit.limitBytes > 0)
                (todayUsage.totalBytes * 100 / limit.limitBytes).toInt().coerceAtMost(100) else 0

            val (startC, endC) = if (usedPercent >= 80) GradientRed to GradientRedEnd
                else GradientOrange to GradientOrangeEnd

            GradientCard(startColor = startC, endColor = endC) {
                Column {
                    Text("Remaining Data", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        NetworkUtil.formatBytes(remaining),
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "$usedPercent% of ${limit.limitFormatted} used",
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // ===== WiFi vs Mobile Card =====
        GradientCard(
            startColor = MaterialTheme.colorScheme.surface,
            endColor = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column {
                Text(
                    "WiFi vs Mobile",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                UsagePieChart(
                    wifiBytes = todayUsage.totalWifi,
                    mobileBytes = todayUsage.totalMobile
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ===== Top Consuming Apps Card =====
        GradientCard(
            startColor = MaterialTheme.colorScheme.surface,
            endColor = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column {
                Text(
                    "Top Consuming Apps",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (topApps.isEmpty()) {
                    Text(
                        "No data yet. Grant Usage Access permission.",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 13.sp
                    )
                } else {
                    topApps.forEachIndexed { index, app ->
                        AppUsageItem(
                            app = app,
                            modifier = Modifier.clickable { onAppClick(app.packageName) }
                        )
                        if (index < topApps.lastIndex) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp)) // bottom nav padding
    }
}
