package com.example.fridgemanager.food

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProductBarcodeTest {
    @Test
    fun keepsLeadingZerosInEanCodes() {
        assertEquals("0034000470693", normalizeProductBarcode("0034000470693", ProductBarcodeFormat.EAN_13))
        assertEquals("01234565", normalizeProductBarcode("01234565", ProductBarcodeFormat.EAN_8))
    }

    @Test
    fun normalizesUpcAAndExpandsUpcE() {
        assertEquals("0034000470693", normalizeProductBarcode("034000470693", ProductBarcodeFormat.UPC_A))
        assertEquals("0012345000058", normalizeProductBarcode("01234558", ProductBarcodeFormat.UPC_E))
        assertEquals("0001234000057", normalizeProductBarcode("00123457", ProductBarcodeFormat.UPC_E))
    }

    @Test
    fun rejectsInvalidLengthDigitsAndChecksum() {
        assertNull(normalizeProductBarcode("123", ProductBarcodeFormat.EAN_8))
        assertNull(normalizeProductBarcode("1234567X", ProductBarcodeFormat.EAN_8))
        assertNull(normalizeProductBarcode("01234564", ProductBarcodeFormat.EAN_8))
        assertNull(normalizeProductBarcode("21234558", ProductBarcodeFormat.UPC_E))
    }
}
