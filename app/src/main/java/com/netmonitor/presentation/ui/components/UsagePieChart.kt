package com.netmonitor.presentation.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.netmonitor.presentation.ui.theme.MobileColor
import com.netmonitor.presentation.ui.theme.WiFiColor

/**
 * Donut-style pie chart showing WiFi vs Mobile split.
 */
@Composable
fun UsagePieChart(
    wifiBytes: Long,
    mobileBytes: Long,
    modifier: Modifier = Modifier
) {
    val total = (wifiBytes + mobileBytes).coerceAtLeast(1)
    val wifiAngle = (wifiBytes.toFloat() / total) * 360f
    val mobileAngle = (mobileBytes.toFloat() / total) * 360f

    val animWifi by animateFloatAsState(wifiAngle, tween(800), label = "wifi")
    val animMobile by animateFloatAsState(mobileAngle, tween(800), label = "mobile")

    val wifiPercent = (wifiBytes * 100f / total).toInt()
    val mobilePercent = 100 - wifiPercent

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(120.dp)) {
                val strokeWidth = 20.dp.toPx()

                // WiFi arc
                drawArc(
                    color = WiFiColor,
                    startAngle = -90f,
                    sweepAngle = animWifi,
                    useCenter = false,
                    style = Stroke(strokeWidth, cap = StrokeCap.Round)
                )

                // Mobile arc
                drawArc(
                    color = MobileColor,
                    startAngle = -90f + animWifi,
                    sweepAngle = animMobile,
                    useCenter = false,
                    style = Stroke(strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Spacer(modifier = Modifier.width(24.dp))

        Column {
            LegendItem(color = WiFiColor, label = "WiFi", percent = wifiPercent)
            LegendItem(color = MobileColor, label = "Mobile", percent = mobilePercent)
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String, percent: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(modifier = Modifier.size(12.dp)) {
            drawCircle(color = color)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$label ($percent%)",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}
