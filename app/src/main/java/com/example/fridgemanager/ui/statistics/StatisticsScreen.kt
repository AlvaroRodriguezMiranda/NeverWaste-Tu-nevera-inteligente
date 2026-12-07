package com.example.fridgemanager.ui.statistics

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fridgemanager.R
import com.example.fridgemanager.food.Food
import com.example.fridgemanager.food.InventoryStatistics
import com.example.fridgemanager.food.inventoryStatistics
import com.example.fridgemanager.ui.theme.DeepGreen
import com.example.fridgemanager.ui.theme.ForestGreen
import com.example.fridgemanager.ui.theme.FridgeManagerTheme
import java.util.Calendar

@Composable
internal fun StatisticsScreen(
    foods: List<Food>,
    today: Calendar,
    statusMessage: Int?,
    discardedCount: Int = 0,
    onAdd: () -> Unit
) {
    val statistics = remember(foods, today) { inventoryStatistics(foods, today) }
    val colors = MaterialTheme.colorScheme
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { StatisticsHeader() }
        when {
            statusMessage != null -> item {
                Surface(shape = MaterialTheme.shapes.large) {
                    Text(stringResource(statusMessage), Modifier.fillMaxWidth().padding(20.dp))
                }
            }
            statistics.total == 0 -> item {
                Surface(shape = MaterialTheme.shapes.large, color = colors.surface) {
                    Column(
                        Modifier.fillMaxWidth().padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(stringResource(R.string.statistics_empty_title), style = MaterialTheme.typography.titleLarge)
                        Text(stringResource(R.string.statistics_empty_body), color = colors.onSurfaceVariant)
                        Button(onClick = onAdd) { Text(stringResource(R.string.add_food)) }
                    }
                }
            }
            else -> {
                item {
                    ChartCard(stringResource(R.string.statistics_expiration)) {
                        ExpirationChart(statistics)
                        Text(
                            stringResource(R.string.statistics_expiration_note),
                            color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                item {
                    ChartCard(stringResource(R.string.statistics_categories)) {
                        statistics.categories.forEach { category ->
                            ChartBar(category.name, category.count, statistics.total, colors.primary)
                        }
                    }
                }
            }
        }
        if (statusMessage == null) {
            item {
                ChartCard(stringResource(R.string.statistics_waste_title)) {
                    Text(pluralStringResource(R.plurals.statistics_discarded_count, discardedCount, discardedCount))
                }
            }
        }
    }
}

@Composable
private fun StatisticsHeader() {
    Text(
        stringResource(R.string.statistics_title),
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(ForestGreen, DeepGreen)))
            .padding(24.dp)
            .semantics { heading() },
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White
    )
}

private data class ExpirationSlice(val label: String, val count: Int, val color: Color)

@Composable
private fun ExpirationChart(statistics: InventoryStatistics) {
    val colors = MaterialTheme.colorScheme
    val slices = listOf(
        ExpirationSlice(stringResource(R.string.statistics_expired), statistics.expired, colors.error),
        ExpirationSlice(stringResource(R.string.statistics_expiring_soon), statistics.expiringSoon, colors.tertiary),
        ExpirationSlice(stringResource(R.string.statistics_more_than_ten_days), statistics.moreThanTenDays, colors.primary)
    )
    Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(176.dp)) {
            val thickness = size.minDimension * 0.13f
            val diameter = size.minDimension - thickness
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            var startAngle = -90f
            for (slice in slices) {
                if (slice.count == 0) continue
                val angle = 360f * slice.count / statistics.total
                drawArc(
                    color = slice.color,
                    startAngle = startAngle,
                    sweepAngle = angle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = thickness)
                )
                startAngle += angle
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.semantics(mergeDescendants = true) {}
        ) {
            Text(
                statistics.total.toString(),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                pluralStringResource(R.plurals.statistics_total, statistics.total),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }
    }
    slices.forEach { slice ->
        Row(
            modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Spacer(Modifier.size(10.dp).background(slice.color, CircleShape))
            Text(slice.label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(slice.count.toString(), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ChartCard(title: String, content: @Composable () -> Unit) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                title,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            content()
        }
    }
}

@Composable
private fun ChartBar(label: String, count: Int, total: Int, color: Color) {
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(count.toString(), style = MaterialTheme.typography.labelLarge)
        }
        LinearProgressIndicator(
            progress = { count.toFloat() / total },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).clearAndSetSemantics {},
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun StatisticsPreview() {
    val today = Calendar.getInstance()
    fun day(offset: Int) = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, offset) }
    val samples = listOf(
        Food("Yogur", "Lácteos", "2 unidades", day(-1)),
        Food("Leche", "Lácteos", "1 litro", day(1)),
        Food("Espinacas", "Verduras", "1 bolsa", day(3)),
        Food("Arroz", "Despensa", "500 g", day(30))
    )
    FridgeManagerTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            StatisticsScreen(samples, today, statusMessage = null, onAdd = {})
        }
    }
}
