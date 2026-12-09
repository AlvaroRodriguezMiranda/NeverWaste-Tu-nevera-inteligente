package com.example.fridgemanager.ui.fridge

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fridgemanager.R
import com.example.fridgemanager.food.ExpirationStatus
import com.example.fridgemanager.food.Food
import com.example.fridgemanager.food.expirationStatus
import java.text.DateFormat
import java.util.Calendar

@Composable
internal fun FoodCard(food: Food, today: Calendar, onChangeQuantity: (() -> Unit)? = null) {
    val status = expirationStatus(food.expirationDate, today)
    val borderColor = when (status) {
        ExpirationStatus.EXPIRED, ExpirationStatus.TODAY -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val date = DateFormat.getDateInstance(DateFormat.MEDIUM).apply {
        timeZone = food.expirationDate.timeZone
    }.format(food.expirationDate.time)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProductThumbnail(food.imageUrl, Modifier.size(56.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(food.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        stringResource(R.string.food_details, food.category, food.quantity),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                stringResource(R.string.food_expiration_date, date),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ExpirationBadge(status)
            food.barcode?.let { OpenFoodFactsCredit(it, R.string.barcode_catalog_link) }
            if (onChangeQuantity != null) {
                TextButton(onClick = onChangeQuantity) {
                    Text(stringResource(R.string.food_change_quantity))
                }
            }
        }
    }
}

@Composable
private fun ExpirationBadge(status: ExpirationStatus) {
    val label = when (status) {
        ExpirationStatus.EXPIRED -> R.string.expiration_expired
        ExpirationStatus.TODAY -> R.string.expiration_today
        ExpirationStatus.URGENT -> R.string.expiration_urgent
        ExpirationStatus.SOON -> R.string.expiration_soon
        ExpirationStatus.FRESH -> R.string.expiration_fresh
    }
    val background = when (status) {
        ExpirationStatus.EXPIRED, ExpirationStatus.TODAY -> Color(0xFFFFDAD6)
        ExpirationStatus.URGENT -> Color(0xFFFFD6B5)
        ExpirationStatus.SOON -> Color(0xFFFFEDAF)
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
