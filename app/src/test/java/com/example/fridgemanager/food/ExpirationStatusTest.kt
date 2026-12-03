package com.example.fridgemanager.food

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone

class ExpirationStatusTest {
    @Test
    fun classifiesCalendarDaysAcrossNewYear() {
        val today = GregorianCalendar(2026, Calendar.DECEMBER, 30, 18, 0)

        assertEquals(ExpirationStatus.EXPIRED, expirationStatus(
            GregorianCalendar(2026, Calendar.DECEMBER, 29), today
        ))
        assertEquals(ExpirationStatus.TODAY, expirationStatus(
            GregorianCalendar(2026, Calendar.DECEMBER, 30), today
        ))
        assertEquals(ExpirationStatus.URGENT, expirationStatus(
            GregorianCalendar(2026, Calendar.DECEMBER, 31), today
        ))
        assertEquals(ExpirationStatus.URGENT, expirationStatus(
            GregorianCalendar(2027, Calendar.JANUARY, 2), today
        ))
        assertEquals(ExpirationStatus.SOON, expirationStatus(
            GregorianCalendar(2027, Calendar.JANUARY, 3), today
        ))
        assertEquals(ExpirationStatus.SOON, expirationStatus(
            GregorianCalendar(2027, Calendar.JANUARY, 9), today
        ))
        assertEquals(ExpirationStatus.FRESH, expirationStatus(
            GregorianCalendar(2027, Calendar.JANUARY, 10), today
        ))
    }

    @Test
    fun includesLeapDayInTheThreeDayWindow() {
        val today = GregorianCalendar(2028, Calendar.FEBRUARY, 27)
        val thirdDay = GregorianCalendar(2028, Calendar.MARCH, 1)

        assertEquals(ExpirationStatus.URGENT, expirationStatus(thirdDay, today))
    }

    @Test
    fun ordersCalendarDatesAndFiltersOnlyUpcomingExpirations() {
        val today = GregorianCalendar(2027, Calendar.JANUARY, 2, 23, 0)
        fun food(day: Int) = Food("Alimento del día $day", "Despensa", "1 unidad",
            GregorianCalendar(2027, Calendar.JANUARY, day))

        val expired = food(1)
        val expiresToday = food(2)
        val urgent = food(5)
        val soon = food(12)
        val fresh = food(13)
        val unordered = listOf(fresh, urgent, soon, expired, expiresToday)

        assertEquals(listOf(expired, expiresToday, urgent, soon, fresh),
            foodsByExpiration(unordered, today, onlyExpiringSoon = false))
        assertEquals(listOf(expiresToday, urgent, soon),
            foodsByExpiration(unordered, today, onlyExpiringSoon = true))
        assertEquals(emptyList<Food>(),
            foodsByExpiration(listOf(expired, fresh), today, onlyExpiringSoon = true))
    }

    @Test
    fun storesTheSameCalendarDayInUtc() {
        val localExpiration = GregorianCalendar(TimeZone.getTimeZone("Pacific/Auckland")).apply {
            clear()
            set(2028, Calendar.MARCH, 1, 1, 30)
        }
        val expected = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2028, Calendar.MARCH, 1)
        }

        assertEquals(expected.time, localExpiration.toUtcDate())
    }
}
