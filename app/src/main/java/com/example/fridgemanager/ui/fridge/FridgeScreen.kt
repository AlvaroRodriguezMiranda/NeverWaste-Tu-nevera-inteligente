package com.example.fridgemanager.ui.fridge

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fridgemanager.R
import com.example.fridgemanager.food.Food
import com.example.fridgemanager.food.foodsByExpiration
import com.example.fridgemanager.ui.theme.DeepGreen
import com.example.fridgemanager.ui.theme.ForestGreen
import com.example.fridgemanager.ui.theme.FridgeManagerTheme
import com.example.fridgemanager.ui.theme.MintGreen
import java.util.Calendar

@Composable
internal fun FridgeScreen(
    foods: List<Food>,
    today: Calendar,
    showSampleLabel: Boolean = false,
    statusMessage: Int? = null,
    onAdd: () -> Unit = {},
    onSignOut: (() -> Unit)? = null,
    onChangeQuantity: ((Food) -> Unit)? = null,
    onEnableReminders: (() -> Unit)? = null,
    onScan: (() -> Unit)? = null,
    barcodeScan: BarcodeScanState = BarcodeScanState()
) {
    val addLabel = stringResource(R.string.add_food)
    var onlyExpiringSoon by rememberSaveable { mutableStateOf(false) }
    val visibleFoods = remember(foods, today, onlyExpiringSoon) {
        foodsByExpiration(foods, today, onlyExpiringSoon)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        snackbarHost = {
            if (barcodeScan.isLookingUp || barcodeScan.message != null) {
                Surface(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    BarcodeFeedback(barcodeScan, Modifier.padding(12.dp))
                }
            }
        },
        floatingActionButton = {
            if (statusMessage == null) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (onScan != null) {
                        FilledTonalIconButton(
                            onClick = onScan,
                            enabled = !barcodeScan.busy,
                            modifier = Modifier.size(56.dp),
                            shape = MaterialTheme.shapes.large
                        ) {
                            Icon(painterResource(R.drawable.ic_barcode_scan), stringResource(R.string.barcode_scan))
                        }
                    }
                    ExtendedFloatingActionButton(
                        onClick = onAdd,
                        modifier = Modifier.semantics { contentDescription = addLabel },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        icon = {
                            Text(
                                "+",
                                modifier = Modifier.clearAndSetSemantics {},
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        text = { Text(addLabel, modifier = Modifier.clearAndSetSemantics {}) }
                    )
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
                FridgeHeader(foods.size.takeIf { statusMessage == null }, showSampleLabel, onSignOut)
            }
            if (onEnableReminders != null) {
                item {
                    OutlinedButton(onClick = onEnableReminders) {
                        Text(stringResource(R.string.reminder_enable))
                    }
                }
            }
            if (statusMessage != null) {
                item {
                    Surface(shape = MaterialTheme.shapes.large) {
                        Text(stringResource(statusMessage), Modifier.fillMaxWidth().padding(20.dp))
                    }
                }
            } else {
                if (foods.isEmpty()) {
                    item { EmptyFridge() }
                } else {
                    item {
                        FilterChip(
                            selected = onlyExpiringSoon,
                            onClick = { onlyExpiringSoon = !onlyExpiringSoon },
                            label = { Text(stringResource(R.string.fridge_filter_expiring)) }
                        )
                    }
                    if (visibleFoods.isEmpty()) {
                        item {
                            Text(
                                stringResource(R.string.fridge_filter_empty),
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(visibleFoods) { food ->
                            FoodCard(food, today, onChangeQuantity?.let { change -> { change(food) } })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FridgeHeader(foodCount: Int?, showSampleLabel: Boolean, onSignOut: (() -> Unit)?) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(ForestGreen, DeepGreen)))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                stringResource(R.string.fridge_brand),
                modifier = Modifier.weight(1f),
                color = MintGreen,
                style = MaterialTheme.typography.labelLarge
            )
            if (onSignOut != null) {
                SignOutButton(onClick = onSignOut)
            }
        }
        Text(
            stringResource(R.string.fridge_title),
            modifier = Modifier.semantics { heading() },
            color = Color.White,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold
        )
        if (foodCount != null) {
            Surface(shape = CircleShape, color = MintGreen, contentColor = DeepGreen) {
                Text(
                    pluralStringResource(R.plurals.fridge_food_count, foodCount, foodCount),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        if (showSampleLabel) {
            Text(
                stringResource(R.string.fridge_sample_data),
                color = MintGreen,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun SignOutButton(onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MintGreen.copy(alpha = 0.16f),
            contentColor = MintGreen
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_logout),
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.size(8.dp))
        Text(stringResource(R.string.auth_sign_out))
    }
}

@Composable
private fun EmptyFridge() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.fridge_empty_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.fridge_empty_body))
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FridgePreview() {
    val today = Calendar.getInstance()
    fun dateIn(days: Int): Calendar =
        (today.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, days) }

    val examples = listOf(
        Food("Espinacas", "Verduras", "1 bolsa", dateIn(0)),
        Food("Yogur natural", "Lácteos", "4 unidades", dateIn(2)),
        Food("Zanahorias", "Verduras", "500 g", dateIn(6)),
        Food("Arroz", "Cereales", "1 kg", dateIn(25))
    )
    FridgeManagerTheme { FridgeScreen(examples, today, showSampleLabel = true, onSignOut = {}) }
}

@Preview(showBackground = true)
@Composable
private fun EmptyFridgePreview() {
    FridgeManagerTheme { FridgeScreen(emptyList(), Calendar.getInstance()) }
}
