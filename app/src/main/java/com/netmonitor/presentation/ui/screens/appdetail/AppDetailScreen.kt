package com.netmonitor.presentation.ui.screens.appdetail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Android
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.netmonitor.presentation.ui.components.GradientCard
import com.netmonitor.presentation.ui.components.UsagePieChart
import com.netmonitor.presentation.ui.theme.GradientEnd
import com.netmonitor.presentation.ui.theme.GradientStart
import com.netmonitor.presentation.ui.theme.MobileColor
import com.netmonitor.presentation.ui.theme.WiFiColor
import com.netmonitor.presentation.viewmodel.AppDayUsage
import com.netmonitor.presentation.viewmodel.AppDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDetailScreen(
    onBack: () -> Unit,
    viewModel: AppDetailViewModel = hiltViewModel()
) {
    val appName by viewModel.appName.collectAsStateWithLifecycle()
    val appIcon by viewModel.appIcon.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val totalAllTime by viewModel.totalAllTime.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {

        TopAppBar(
            title = { Text(appName.ifEmpty { "App Detail" }) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                titleContentColor = MaterialTheme.colorScheme.onBackground
            )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {

            // ===== App Header =====
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                        val drawable = appIcon
                        if (drawable != null) {
                            val bitmap = remember(drawable) {
                                drawable.toBitmap(width = 128, height = 128).asImageBitmap()
                            }
                            Image(bitmap = bitmap, contentDescription = appName, modifier = Modifier.size(56.dp))
                        } else {
                            Icon(Icons.Default.Android, contentDescription = appName, modifier = Modifier.size(56.dp), tint = Color.Gray)
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(appName, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text(viewModel.packageName, fontSize = 12.sp, color = Color.Gray)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // ===== Total Usage Summary =====
            item {
                GradientCard(startColor = GradientStart, endColor = GradientEnd) {
                    Column {
                        Text("Total Usage (All Time)", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(totalAllTime, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)

                        // Today's pie chart if available
                        val today = history.firstOrNull()
                        if (today != null && today.totalBytes > 0) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Today: WiFi vs Mobile", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            UsagePieChart(wifiBytes = today.totalWifi, mobileBytes = today.totalMobile)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // ===== Daily History Header =====
            item {
                Text(
                    "Daily History",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (history.isEmpty()) {
                item {
                    Text("No usage history recorded yet.", color = Color.Gray, modifier = Modifier.padding(top = 16.dp))
                }
            }

            // ===== Day-by-day rows =====
            items(history, key = { it.date }) { day ->
                DayUsageRow(day)
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun DayUsageRow(day: AppDayUsage) {
    val maxBar = day.totalBytes.coerceAtLeast(1)
    val wifiFraction = day.totalWifi.toFloat() / maxBar
    val mobileFraction = day.totalMobile.toFloat() / maxBar

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(day.date, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text(day.totalFormatted, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Stacked bar: WiFi + Mobile
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            ) {
                val barHeight = size.height
                val radius = CornerRadius(4f)

                // WiFi portion
                drawRoundRect(
                    color = WiFiColor,
                    size = size.copy(width = size.width * wifiFraction),
                    cornerRadius = radius
                )
                // Mobile portion (drawn after WiFi)
                if (mobileFraction > 0f) {
                    drawRoundRect(
                        color = MobileColor,
                        topLeft = androidx.compose.ui.geometry.Offset(size.width * wifiFraction, 0f),
                        size = size.copy(width = size.width * mobileFraction),
                        cornerRadius = radius
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("WiFi: ${day.wifiFormatted}", fontSize = 12.sp, color = WiFiColor)
                if (day.foregroundTimeMs > 0) {
                    Text("⏱ ${day.foregroundTimeFormatted}", fontSize = 12.sp, color = Color(0xFF90CAF9))
                }
                Text("Mobile: ${day.mobileFormatted}", fontSize = 12.sp, color = MobileColor)
            }
        }
    }
}
