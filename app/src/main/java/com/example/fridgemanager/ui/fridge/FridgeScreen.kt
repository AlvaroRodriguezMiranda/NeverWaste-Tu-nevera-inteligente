package com.example.fridgemanager.ui.fridge

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fridgemanager.R
import com.example.fridgemanager.food.ExpirationStatus
import com.example.fridgemanager.food.Food
import com.example.fridgemanager.food.expirationStatus
import com.example.fridgemanager.ui.theme.FridgeManagerTheme
import java.text.DateFormat
import java.util.Calendar

@Composable
internal fun FridgeScreen(
    foods: List<Food>,
    today: Calendar,
    showSampleLabel: Boolean = false,
    statusMessage: Int? = null,
    onAdd: () -> Unit = {}
) {
    val addLabel = stringResource(R.string.add_food)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            if (statusMessage == null) {
                FloatingActionButton(
                    onClick = onAdd,
                    modifier = Modifier.semantics { contentDescription = addLabel }
                ) {
                    Text("+", style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    stringResource(R.string.fridge_title),
                    style = MaterialTheme.typography.displaySmall
                )
            }
            if (statusMessage != null) {
                item { Text(stringResource(statusMessage)) }
            } else {
                item { FridgeSummary(foods.size, showSampleLabel) }
                if (foods.isEmpty()) {
                    item { EmptyFridge() }
                } else {
                    items(foods) { food -> FoodCard(food, today) }
                }
            }
        }
    }
}

@Composable
private fun FridgeSummary(foodCount: Int, showSampleLabel: Boolean) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text(
                pluralStringResource(R.plurals.fridge_food_count, foodCount, foodCount),
                style = MaterialTheme.typography.titleLarge
            )
            if (showSampleLabel) Text(stringResource(R.string.fridge_sample_data))
        }
    }
}

@Composable
private fun FoodCard(food: Food, today: Calendar) {
    val date = DateFormat.getDateInstance(DateFormat.MEDIUM).apply {
        timeZone = food.expirationDate.timeZone
    }.format(food.expirationDate.time)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(food.name, style = MaterialTheme.typography.titleLarge)
            Text(food.quantity)
            Text(stringResource(R.string.food_expiration_date, date))
            ExpirationBadge(expirationStatus(food.expirationDate, today))
        }
    }
}

@Composable
private fun ExpirationBadge(status: ExpirationStatus) {
    val label = when (status) {
        ExpirationStatus.EXPIRED -> R.string.expiration_expired
        ExpirationStatus.TODAY -> R.string.expiration_today
        ExpirationStatus.SOON -> R.string.expiration_soon
        ExpirationStatus.FRESH -> R.string.expiration_fresh
    }
    val background = when (status) {
        ExpirationStatus.EXPIRED, ExpirationStatus.TODAY -> Color(0xFFFFDAD6)
        ExpirationStatus.SOON -> Color(0xFFFFE2A9)
        ExpirationStatus.FRESH -> Color(0xFFC9EBCF)
    }
    Surface(shape = CircleShape, color = background, contentColor = Color(0xFF202520)) {
        Text(
            stringResource(label),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun EmptyFridge() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.fridge_empty_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.fridge_empty_body))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FridgePreview() {
    val today = Calendar.getInstance()
    fun dateIn(days: Int): Calendar =
        (today.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, days) }

    val examples = listOf(
        Food("Espinacas", "Verduras", "1 bolsa", dateIn(0)),
        Food("Yogur natural", "Lácteos", "4 unidades", dateIn(2)),
        Food("Zanahorias", "Verduras", "500 g", dateIn(6))
    )
    FridgeManagerTheme { FridgeScreen(examples, today, showSampleLabel = true) }
}

@Preview(showBackground = true)
@Composable
private fun EmptyFridgePreview() {
    FridgeManagerTheme { FridgeScreen(emptyList(), Calendar.getInstance()) }
}
