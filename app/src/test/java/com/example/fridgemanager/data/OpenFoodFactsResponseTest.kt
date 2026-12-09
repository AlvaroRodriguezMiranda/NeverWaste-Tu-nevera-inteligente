package com.example.fridgemanager.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OpenFoodFactsResponseTest {
    private val barcode = "0034000470693"
    private val image = "https://images.openfoodfacts.org/images/products/003/400/047/0693/front_es.1.200.jpg"

    @Test
    fun prefersSpanishNameAndKeepsScannedLeadingZeros() {
        val found = decodeProductResponse(
            barcode, 200,
            """
            {"status":"success","product":{"code":"034000470693","product_name_es":"Chocolate",
              "product_name":"Chocolate bar","categories_tags":["en:sweet-snacks"],
              "image_front_small_url":"$image"}}
            """.trimIndent()
        ) as ProductLookup.Found

        assertEquals(CatalogProduct(barcode, "Chocolate", listOf("en:sweet-snacks"), image), found.product)
    }

    @Test
    fun missingFieldsDoNotPreventManualCompletion() {
        val found = decodeProductResponse(
            barcode, 200,
            """{"status":"success_with_warnings","product":{"product_name_es":null,"product_name":"Chocolate bar"}}"""
        ) as ProductLookup.Found
        assertEquals(CatalogProduct(barcode, "Chocolate bar"), found.product)

        val blank = decodeProductResponse(barcode, 200, """{"status":"success","product":{}}""") as ProductLookup.Found
        assertEquals(CatalogProduct(barcode), blank.product)
    }

    @Test
    fun productNotFoundAndHttpErrorsAreDifferentOutcomes() {
        assertEquals(ProductLookup.NotFound, decodeProductResponse(barcode, 404, null))
        assertEquals(ProductLookup.Error.RATE_LIMIT, decodeProductResponse(barcode, 429, null))
        assertEquals(ProductLookup.Error.SERVICE, decodeProductResponse(barcode, 503, null))
    }

    @Test
    fun rejectsMalformedResponsesAndResponsesForAnotherProduct() {
        assertEquals(ProductLookup.Error.INVALID_RESPONSE, decodeProductResponse(barcode, 200, "<html>"))
        assertEquals(
            ProductLookup.Error.INVALID_RESPONSE,
            decodeProductResponse(barcode, 200, """{"status":"success","product":{"code":"3274080005003"}}""")
        )
    }

    @Test
    fun rejectsHttpAndUntrustedImageHosts() {
        val found = decodeProductResponse(
            barcode, 200,
            """
            {"status":"success","product":{"image_front_small_url":"http://images.openfoodfacts.org/images/products/12/a.jpg",
              "image_front_url":"https://images.openfoodfacts.org.invalid/images/products/12/a.jpg"}}
            """.trimIndent()
        ) as ProductLookup.Found
        assertNull(found.product.imageUrl)
    }
}
