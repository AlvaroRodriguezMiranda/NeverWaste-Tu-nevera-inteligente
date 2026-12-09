package com.example.fridgemanager.ui.fridge

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.fridgemanager.R
import com.example.fridgemanager.food.Food
import com.example.fridgemanager.food.ShoppingItem
import com.example.fridgemanager.food.foodFromForm
import com.example.fridgemanager.ui.theme.LocalDarkTheme
import java.text.DateFormat
import java.util.Calendar
import java.util.TimeZone

@Composable
internal fun AddFoodDialog(
    isSaving: Boolean,
    saveError: Boolean,
    onDismiss: () -> Unit,
    onSave: (Food) -> Unit,
    purchase: ShoppingItem? = null
) {
    var name by rememberSaveable(purchase?.id) { mutableStateOf(purchase?.name.orEmpty()) }
    var category by rememberSaveable(purchase?.id) { mutableStateOf(purchase?.category.orEmpty()) }
    var quantity by rememberSaveable(purchase?.id) { mutableStateOf(purchase?.quantity.orEmpty()) }
    var expirationMillis by rememberSaveable { mutableStateOf<Long?>(null) }
    val expiration = expirationMillis?.let { millis ->
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = millis }
    }
    val context = LocalContext.current
    val datePickerTheme = if (LocalDarkTheme.current) R.style.Theme_FridgeManager_DatePicker_Dark else 0
    val draft = foodFromForm(name, category, quantity, expiration)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (purchase == null) R.string.add_food else R.string.shopping_move)) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    enabled = !isSaving,
                    singleLine = true,
                    label = { Text(stringResource(R.string.food_name)) }
                )
                FoodCategoryDropdown(
                    selectedCategory = category,
                    onCategorySelected = { category = it },
                    enabled = !isSaving
                )
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    enabled = !isSaving,
                    singleLine = true,
                    label = { Text(stringResource(R.string.food_quantity)) }
                )
                TextButton(
                    enabled = !isSaving,
                    onClick = {
                        val initial = expiration ?: Calendar.getInstance()
                        DatePickerDialog(
                            context,
                            datePickerTheme,
                            { _, year, month, day ->
                                expirationMillis = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                    clear()
                                    set(year, month, day)
                                }.timeInMillis
                            },
                            initial.get(Calendar.YEAR),
                            initial.get(Calendar.MONTH),
                            initial.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }
                ) {
                    Text(
                        if (expiration == null) stringResource(R.string.choose_expiration_date)
                        else stringResource(
                            R.string.food_expiration_date,
                            DateFormat.getDateInstance(DateFormat.MEDIUM).apply {
                                timeZone = expiration.timeZone
                            }.format(expiration.time)
                        )
                    )
                }
                if (saveError) {
                    Text(stringResource(R.string.food_save_error), color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving && draft != null,
                onClick = { draft?.let(onSave) }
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
