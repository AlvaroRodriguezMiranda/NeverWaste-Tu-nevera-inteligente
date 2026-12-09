package com.example.fridgemanager.ui.fridge

import com.example.fridgemanager.data.CatalogProduct

internal data class BarcodePrefill(val revision: Int, val product: CatalogProduct, val fromCatalog: Boolean)

internal data class BarcodeScanState(
    val isScanning: Boolean = false,
    val isLookingUp: Boolean = false,
    val message: Int? = null,
    val prefill: BarcodePrefill? = null
) {
    val busy: Boolean get() = isScanning || isLookingUp
}
