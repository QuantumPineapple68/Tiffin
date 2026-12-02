package com.nachiket.tiffin

import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class MembershipRulesTest {
    @Test fun automaticOfferIsExclusiveToUnpaidThirdStart() {
        (1..5).forEach { start ->
            assertEquals(start == 3, showOnLaunch(start, null))
            assertFalse(showOnLaunch(start, 1234L))
        }
    }

    @Test fun chargeUsesElapsedHoursAcrossSpringForward() {
        val zone = TimeZone.getTimeZone("America/New_York")
        val start = Calendar.getInstance(zone).apply {
            clear()
            set(2026, Calendar.MARCH, 7, 23, 30)
        }.timeInMillis
        assertEquals(86_400_000L, renewalAt(start) - start)
        assertEquals("Monday, 9 March 2026", chargeDate(start, zone))
    }

    @Test fun chargeDateUsesDeviceZoneAtMonthBoundary() {
        val utc = TimeZone.getTimeZone("UTC")
        val start = Calendar.getInstance(utc).apply {
            clear()
            set(2026, Calendar.JANUARY, 31, 20, 0)
        }.timeInMillis
        assertEquals("Sunday, 1 February 2026", chargeDate(start, utc))
        assertEquals("Monday, 2 February 2026", chargeDate(start, TimeZone.getTimeZone("Asia/Kolkata")))
    }
}
