package com.example.fridgemanager.food

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar
import java.util.GregorianCalendar

class FoodFormTest {
    private val expiration = GregorianCalendar(2027, Calendar.JANUARY, 2)

    @Test
    fun requiresAllFieldsAndAnExpirationDate() {
        assertNull(foodFromForm(" ", "Fruta", "2 unidades", expiration))
        assertNull(foodFromForm("Manzana", "", "2 unidades", expiration))
        assertNull(foodFromForm("Manzana", "Fruta", " ", expiration))
        assertNull(foodFromForm("Manzana", "Fruta", "2 unidades", null))
    }

    @Test
    fun createsAnUnsavedFoodWithCleanText() {
        val food = foodFromForm(" Manzana ", " Fruta ", " 2 unidades ", expiration)

        assertEquals(Food("Manzana", "Fruta", "2 unidades", expiration), food)
    }
}
