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
        assertEquals(ExpirationStatus.SOON, expirationStatus(
            GregorianCalendar(2026, Calendar.DECEMBER, 31), today
        ))
        assertEquals(ExpirationStatus.SOON, expirationStatus(
            GregorianCalendar(2027, Calendar.JANUARY, 2), today
        ))
        assertEquals(ExpirationStatus.FRESH, expirationStatus(
            GregorianCalendar(2027, Calendar.JANUARY, 3), today
        ))
    }

    @Test
    fun includesLeapDayInTheThreeDayWindow() {
        val today = GregorianCalendar(2028, Calendar.FEBRUARY, 27)
        val thirdDay = GregorianCalendar(2028, Calendar.MARCH, 1)

        assertEquals(ExpirationStatus.SOON, expirationStatus(thirdDay, today))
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
