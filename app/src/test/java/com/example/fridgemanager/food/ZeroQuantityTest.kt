package com.example.fridgemanager.food

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ZeroQuantityTest {
    @Test
    fun recognizesZeroWithOrWithoutUnits() {
        listOf("0", "0 unidades", " 0,0 kg ", "0.00g").forEach {
            assertTrue(it, isZeroQuantity(it))
        }
    }

    @Test
    fun preservesNonZeroAndFreeTextQuantities() {
        listOf("", "1 unidad", "0,5 kg", "0.25l", "media bolsa").forEach {
            assertFalse(it, isZeroQuantity(it))
        }
    }
}
