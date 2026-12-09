package com.example.fridgemanager.food

import com.example.fridgemanager.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.GregorianCalendar

class BarcodeFoodFormTest {
    private val expiration = GregorianCalendar(2027, 0, 3)
    private val imageUrl = "https://images.openfoodfacts.org/images/products/012/345/65/front_es.1.200.jpg"

    @Test
    fun matchesOnlyClearExistingCategories() {
        assertEquals(R.string.category_legumes, matchProductCategory(listOf("en:legumes", "en:pulses")))
        assertEquals(R.string.category_dairy, matchProductCategory(listOf("en:dairies", "en:yogurts")))
        assertNull(matchProductCategory(listOf("en:plant-based-foods", "en:unknown")))
        assertNull(matchProductCategory(listOf("en:vegetables", "en:meals")))
    }

    @Test
    fun existingConstructorAndManualFormStillWorkWithoutMetadata() {
        val food = Food("Manzana", "Frutas", "2 unidades", expiration)
        assertNull(food.barcode)
        assertNull(food.imageUrl)
        assertEquals(food, foodFromForm(" Manzana ", " Frutas ", " 2 unidades ", expiration))
    }

    @Test
    fun confirmationStillRequiresAllManualFields() {
        assertNull(foodFromForm("", "Frutas", "1", expiration, "01234565", imageUrl))
        assertNull(foodFromForm("Manzana", "", "1", expiration, "01234565", imageUrl))
        assertNull(foodFromForm("Manzana", "Frutas", "", expiration, "01234565", imageUrl))
        assertNull(foodFromForm("Manzana", "Frutas", "1", null, "01234565", imageUrl))
        val food = requireNotNull(foodFromForm("Manzana", "Frutas", "1", expiration, "01234565", imageUrl))
        assertEquals("01234565", food.barcode)
        assertEquals(imageUrl, food.copy(quantity = "2").imageUrl)
    }

    @Test
    fun ignoresUnsafeOptionalMetadataWithoutBlockingManualSave() {
        val food = requireNotNull(foodFromForm("Manzana", "Frutas", "1", expiration, "01234564", "http://example.org/a.jpg"))
        assertNull(food.barcode)
        assertNull(food.imageUrl)
    }
}
