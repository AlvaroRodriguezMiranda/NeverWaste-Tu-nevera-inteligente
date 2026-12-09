package com.example.fridgemanager.ui.fridge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import com.example.fridgemanager.R
import com.example.fridgemanager.food.productImageUrl

@Composable
internal fun ProductThumbnail(imageUrl: String?, modifier: Modifier = Modifier) {
    val url = remember(imageUrl) { productImageUrl(imageUrl) }
    var loaded by remember(url) { mutableStateOf(false) }
    Box(
        modifier.clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center
    ) {
        if (!loaded) {
            Icon(
                painterResource(R.drawable.ic_product_placeholder),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = if (loaded) stringResource(R.string.food_product_photo) else null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                onState = { loaded = it is AsyncImagePainter.State.Success }
            )
        }
    }
}
