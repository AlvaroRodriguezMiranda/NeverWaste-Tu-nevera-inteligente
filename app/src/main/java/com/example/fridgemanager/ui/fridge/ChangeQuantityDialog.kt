package com.example.fridgemanager.ui.fridge

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.fridgemanager.R
import com.example.fridgemanager.food.Food
import com.example.fridgemanager.food.FoodOutcome
import com.example.fridgemanager.food.isZeroQuantity

@Composable
internal fun ChangeQuantityDialog(
    food: Food,
    isSaving: Boolean,
    saveError: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
    onRecordOutcome: (FoodOutcome) -> Unit,
    onRestock: ((FoodOutcome) -> Unit)? = null
) {
    var quantity by rememberSaveable(food.id) { mutableStateOf(food.quantity) }
    var confirming by rememberSaveable(food.id) { mutableStateOf(false) }
    var restock by rememberSaveable(food.id) { mutableStateOf(false) }
    val trimmed = quantity.trim()
    val isEmptyQuantity = isZeroQuantity(trimmed)
    val recordOutcome = if (restock) onRestock ?: onRecordOutcome else onRecordOutcome

    if (confirming) {
        AlertDialog(
            onDismissRequest = { if (!isSaving) confirming = false },
            title = { Text(stringResource(R.string.food_retire_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.food_retire_explanation, food.name))
                    if (onRestock != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth().toggleable(
                                value = restock, enabled = !isSaving,
                                role = Role.Checkbox, onValueChange = { restock = it }
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = restock, onCheckedChange = null, enabled = !isSaving)
                            Text(stringResource(R.string.shopping_restock))
                        }
                    }
                    if (saveError) {
                        Text(stringResource(R.string.food_save_error), color = MaterialTheme.colorScheme.error)
                    }
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSaving,
                        onClick = { recordOutcome(FoodOutcome.CONSUMED) }
                    ) { Text(stringResource(R.string.food_consumed)) }
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSaving,
                        onClick = { recordOutcome(FoodOutcome.DISCARDED) }
                    ) { Text(stringResource(R.string.food_discarded)) }
                }
            },
            confirmButton = {
                TextButton(enabled = !isSaving, onClick = { confirming = false }) {
                    Text(stringResource(R.string.food_cancel))
                }
            }
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.food_change_quantity)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(food.name)
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSaving,
                    label = { Text(stringResource(R.string.food_quantity)) },
                    singleLine = true
                )
                if (saveError) {
                    Text(stringResource(R.string.food_save_error), color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving && trimmed.isNotEmpty() && (isEmptyQuantity || trimmed != food.quantity),
                onClick = { if (isEmptyQuantity) confirming = true else onSave(trimmed) }
            ) {
                Text(stringResource(if (isSaving) R.string.food_saving else R.string.food_save))
            }
        },
        dismissButton = {
            TextButton(enabled = !isSaving, onClick = onDismiss) {
                Text(stringResource(R.string.food_cancel))
            }
        }
    )
}
