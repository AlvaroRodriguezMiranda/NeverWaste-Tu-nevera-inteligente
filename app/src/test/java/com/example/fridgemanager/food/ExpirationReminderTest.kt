package com.example.fridgemanager.food

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone

class ExpirationReminderTest {
    private val today = GregorianCalendar(TimeZone.getTimeZone("America/Los_Angeles")).apply {
        clear()
        set(2026, Calendar.DECEMBER, 31, 22, 0)
    }

    @Test
    fun notifiesOnlyOnTheThreeRequestedCalendarDays() {
        assertEquals(ExpirationReminder.TODAY, expirationReminder(food(0), today))
        assertEquals(ExpirationReminder.TOMORROW, expirationReminder(food(1), today))
        assertEquals(ExpirationReminder.IN_THREE_DAYS, expirationReminder(food(3), today))
        listOf(-1, 2, 4).forEach { assertNull(expirationReminder(food(it), today)) }
    }

    @Test
    fun skipsConsumedAndDiscardedFoods() {
        for (outcome in FoodOutcome.entries) {
            assertNull(expirationReminder(food(0).copy(outcome = outcome), today))
        }
    }

    private fun food(days: Int): Food {
        val date = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.DECEMBER, 31)
            add(Calendar.DAY_OF_MONTH, days)
        }
        return Food("Lechuga", "Verduras", "1 unidad", date)
    }
}
