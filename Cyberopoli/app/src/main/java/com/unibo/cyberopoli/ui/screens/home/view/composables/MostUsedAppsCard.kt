package com.unibo.cyberopoli.ui.screens.home.view.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.unibo.cyberopoli.R
import com.unibo.cyberopoli.ui.components.CyberOutlinedButton
import com.unibo.cyberopoli.ui.components.Section

@Composable
fun MostUsedAppsCard(
    appsUsage: List<Pair<String, Double>>,
    modifier: Modifier = Modifier,
    onRequestPermission: () -> Unit = {},
) {
    Section(modifier, title = stringResource(R.string.most_used_apps_week)) {
        if (appsUsage.isEmpty()) {
            Text(
                stringResource(R.string.usage_access_stats),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            CyberOutlinedButton(onClick = onRequestPermission, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.open_settings))
            }
        } else {
            val maxHours = appsUsage.maxOf { it.second }
            appsUsage.forEach { (app, hours) ->
                AppUsageRow(app, hours, fraction = if (maxHours > 0) (hours / maxHours).toFloat().coerceIn(0f, 1f) else 0f)
            }
        }
    }
}

@Composable
private fun AppUsageRow(
    app: String,
    hours: Double,
    fraction: Float,
) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(app, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Text(
                stringResource(R.string.hours_value, hours),
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = colors.onSurfaceVariant,
            )
        }
        // The bar repeats the hours as a length, so it stays out of the semantics.
        Box(Modifier.fillMaxWidth().height(14.dp).background(colors.surfaceContainerHighest, CircleShape)) {
            Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(colors.secondary, CircleShape))
        }
    }
}
