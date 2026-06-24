package com.netmonitor.presentation.ui.screens.analytics

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.netmonitor.presentation.ui.components.GradientCard
import com.netmonitor.presentation.ui.components.UsagePieChart
import com.netmonitor.presentation.ui.theme.GradientEnd
import com.netmonitor.presentation.ui.theme.GradientGreen
import com.netmonitor.presentation.ui.theme.GradientGreenEnd
import com.netmonitor.presentation.ui.theme.GradientStart
import com.netmonitor.presentation.viewmodel.AnalyticsViewModel
import com.netmonitor.util.NetworkUtil

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val today by viewModel.todayUsage.collectAsStateWithLifecycle()
    val weekly by viewModel.weeklyUsage.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Analytics",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ===== Today WiFi vs Mobile Pie Chart =====
        GradientCard(startColor = GradientStart, endColor = GradientEnd) {
            Column {
                Text("Today: WiFi vs Mobile", color = Color.White, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(12.dp))
                UsagePieChart(
                    wifiBytes = today.totalWifi,
                    mobileBytes = today.totalMobile
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Total: ${today.totalFormatted}",
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ===== Weekly Usage Summary =====
        GradientCard(startColor = GradientGreen, endColor = GradientGreenEnd) {
            Column {
                Text("Last 7 Days", color = Color.White, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(12.dp))

                if (weekly.isEmpty()) {
                    Text(
                        "No historical data yet.",
                        color = Color.White.copy(alpha = 0.5f)
                    )
                } else {
                    // Simple bar-style list
                    val maxBytes = weekly.maxOfOrNull { it.totalBytes } ?: 1L
                    weekly.forEach { day ->
                        DayUsageBar(
                            date = day.date,
                            totalBytes = day.totalBytes,
                            maxBytes = maxBytes
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    val weekTotal = weekly.sumOf { it.totalBytes }
                    Text(
                        "Week Total: ${NetworkUtil.formatBytes(weekTotal)}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ===== Breakdown details =====
        GradientCard(
            startColor = MaterialTheme.colorScheme.surface,
            endColor = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column {
                Text("Today Breakdown", color = Color.White, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                DetailRow("Download (WiFi)", NetworkUtil.formatBytes(today.wifiRxBytes))
                DetailRow("Upload (WiFi)", NetworkUtil.formatBytes(today.wifiTxBytes))
                DetailRow("Download (Mobile)", NetworkUtil.formatBytes(today.mobileRxBytes))
                DetailRow("Upload (Mobile)", NetworkUtil.formatBytes(today.mobileTxBytes))
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun DayUsageBar(date: String, totalBytes: Long, maxBytes: Long) {
    val fraction = if (maxBytes > 0) totalBytes.toFloat() / maxBytes else 0f

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$date — ${NetworkUtil.formatBytes(totalBytes)}",
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.9f)
        )
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .padding(top = 2.dp)
        ) {
            // Background
            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            ) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.15f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.8f),
                    size = size.copy(width = size.width * fraction),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f)
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
        Text(value, fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Medium)
    }
}
