package com.example.fridgemanager.ui.fridge

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.example.fridgemanager.R

@Composable
internal fun BarcodeFeedback(scan: BarcodeScanState, modifier: Modifier = Modifier) {
    val label = if (scan.isLookingUp) R.string.barcode_lookup_loading else scan.message ?: return
    Row(
        modifier.semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (scan.isLookingUp) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
        }
        Text(stringResource(label), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun OpenFoodFactsCredit(barcode: String, @StringRes label: Int) {
    val text = stringResource(label)
    val color = MaterialTheme.colorScheme.primary
    Text(
        buildAnnotatedString {
            withLink(
                LinkAnnotation.Url(
                    "https://world.openfoodfacts.org/product/$barcode",
                    styles = TextLinkStyles(style = SpanStyle(color = color, textDecoration = TextDecoration.Underline))
                )
            ) {
                append(text)
            }
        },
        style = MaterialTheme.typography.labelMedium
    )
}
