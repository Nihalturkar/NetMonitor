package com.netmonitor.presentation.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.netmonitor.domain.model.AppUsageInfo
import com.netmonitor.presentation.ui.theme.MobileColor
import com.netmonitor.presentation.ui.theme.WiFiColor

@Composable
fun AppUsageItem(
    app: AppUsageInfo,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // App icon — convert Drawable to Bitmap for Compose
        Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
            val drawable = app.icon
            if (drawable != null) {
                val bitmap = remember(drawable) {
                    drawable.toBitmap(width = 96, height = 96).asImageBitmap()
                }
                Image(
                    bitmap = bitmap,
                    contentDescription = app.appName,
                    modifier = Modifier.size(40.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Android,
                    contentDescription = app.appName,
                    tint = Color.Gray,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.appName,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
            Row {
                Text("W: ${app.wifiFormatted}", fontSize = 12.sp, color = WiFiColor)
                Spacer(modifier = Modifier.width(8.dp))
                Text("M: ${app.mobileFormatted}", fontSize = 12.sp, color = MobileColor)
            }
            Row {
                if (app.foregroundTimeMs > 0) {
                    Text("⏱ ${app.foregroundTimeFormatted}", fontSize = 11.sp, color = Color(0xFF90CAF9))
                }
                if (app.date.isNotEmpty()) {
                    if (app.foregroundTimeMs > 0) Spacer(modifier = Modifier.width(8.dp))
                    Text(app.date, fontSize = 11.sp, color = Color.Gray)
                }
            }
        }

        Text(
            text = app.totalFormatted,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
    }
}
