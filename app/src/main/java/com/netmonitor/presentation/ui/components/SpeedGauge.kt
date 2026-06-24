package com.netmonitor.presentation.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.netmonitor.domain.model.SpeedInfo
import com.netmonitor.presentation.ui.theme.DownloadColor
import com.netmonitor.presentation.ui.theme.UploadColor

/**
 * Animated arc gauge that shows download + upload speed.
 */
@Composable
fun SpeedGauge(
    speedInfo: SpeedInfo,
    modifier: Modifier = Modifier
) {
    // Normalize to 0..1 range (cap at 100 MB/s)
    val maxSpeed = 100 * 1024 * 1024L
    val dlRatio = (speedInfo.downloadBytesPerSec.toFloat() / maxSpeed).coerceIn(0f, 1f)
    val ulRatio = (speedInfo.uploadBytesPerSec.toFloat() / maxSpeed).coerceIn(0f, 1f)

    val animatedDl by animateFloatAsState(dlRatio, tween(500), label = "dl")
    val animatedUl by animateFloatAsState(ulRatio, tween(500), label = "ul")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(160.dp)) {
                val strokeWidth = 12.dp.toPx()
                val arcSize = size.width - strokeWidth
                val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

                // Background arc
                drawArc(
                    color = Color.White.copy(alpha = 0.1f),
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(arcSize, arcSize),
                    style = Stroke(strokeWidth, cap = StrokeCap.Round)
                )

                // Download arc (outer)
                drawArc(
                    color = DownloadColor,
                    startAngle = 135f,
                    sweepAngle = 270f * animatedDl,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(arcSize, arcSize),
                    style = Stroke(strokeWidth, cap = StrokeCap.Round)
                )

                // Upload arc (inner, smaller)
                val innerStroke = 8.dp.toPx()
                val innerPad = strokeWidth + 8.dp.toPx()
                val innerSize = size.width - innerPad * 2
                drawArc(
                    color = UploadColor,
                    startAngle = 135f,
                    sweepAngle = 270f * animatedUl,
                    useCenter = false,
                    topLeft = Offset(innerPad, innerPad),
                    size = Size(innerSize, innerSize),
                    style = Stroke(innerStroke, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = speedInfo.downloadFormatted,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Download",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("↓ ${speedInfo.downloadFormatted}", color = DownloadColor, fontWeight = FontWeight.SemiBold)
                Text("Download", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("↑ ${speedInfo.uploadFormatted}", color = UploadColor, fontWeight = FontWeight.SemiBold)
                Text("Upload", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
            }
        }
    }
}
