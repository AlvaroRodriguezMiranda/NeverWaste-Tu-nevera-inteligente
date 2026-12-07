package com.example.fridgemanager.ui.shopping

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.fridgemanager.R
import com.example.fridgemanager.food.ShoppingItem
import com.example.fridgemanager.ui.theme.DeepGreen
import com.example.fridgemanager.ui.theme.ForestGreen
import com.example.fridgemanager.ui.theme.MintGreen

@Composable
internal fun ShoppingScreen(shopping: ShoppingViewModel, canMove: Boolean, onMove: (ShoppingItem) -> Unit) {
    val status = shopping.statusMessage
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(ForestGreen, DeepGreen))).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    stringResource(R.string.shopping_title),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                if (status == null) {
                    val count = shopping.items.size
                    Text(pluralStringResource(R.plurals.shopping_count, count, count), color = MintGreen)
                }
            }
        }
        if (status != null) {
            item {
                ShoppingPanel {
                    Text(stringResource(status))
                    if (status == R.string.shopping_load_error) {
                        TextButton(onClick = shopping::reload) { Text(stringResource(R.string.shopping_retry)) }
                    }
                }
            }
        } else {
            item {
                Button(onClick = shopping::openForm, enabled = !shopping.isSaving) {
                    Text(stringResource(R.string.shopping_add))
                }
            }
            if (shopping.saveError && !shopping.formOpen) {
                item { Text(stringResource(R.string.shopping_save_error), color = MaterialTheme.colorScheme.error) }
            }
            if (shopping.items.isEmpty()) {
                item { ShoppingPanel { Text(stringResource(R.string.shopping_empty)) } }
            }
            items(shopping.items, key = { it.id }) { item ->
                ShoppingPanel {
                    Text(item.name, style = MaterialTheme.typography.titleLarge)
                    if (item.quantity.isNotBlank()) {
                        Text(item.quantity, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = { onMove(item) }, enabled = canMove && !shopping.isSaving) {
                        Text(stringResource(R.string.shopping_move))
                    }
                    TextButton(onClick = { shopping.remove(item) }, enabled = !shopping.isSaving) {
                        Text(stringResource(R.string.shopping_remove))
                    }
                }
            }
        }
    }

    if (shopping.formOpen) {
        AddShoppingItemDialog(shopping.isSaving, shopping.saveError, shopping::closeForm, shopping::add)
    }
}

@Composable
private fun ShoppingPanel(content: @Composable () -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            content()
        }
    }
}

@Composable
private fun AddShoppingItemDialog(
    isSaving: Boolean,
    saveError: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var quantity by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.shopping_add)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    name, { name = it }, enabled = !isSaving, singleLine = true,
                    label = { Text(stringResource(R.string.food_name)) }
                )
                OutlinedTextField(
                    quantity, { quantity = it }, enabled = !isSaving, singleLine = true,
                    label = { Text(stringResource(R.string.shopping_optional_quantity)) }
                )
                if (saveError) {
                    Text(stringResource(R.string.shopping_save_error), color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(enabled = !isSaving && name.isNotBlank(), onClick = { onSave(name, quantity) }) {
                Text(stringResource(if (isSaving) R.string.food_saving else R.string.food_save))
            }
        },
        dismissButton = {
            TextButton(enabled = !isSaving, onClick = onDismiss) { Text(stringResource(R.string.food_cancel)) }
        }
    )
}
