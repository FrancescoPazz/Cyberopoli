package com.unibo.cyberopoli

import com.unibo.cyberopoli.util.formatServerTimestamp
import com.unibo.cyberopoli.util.parseServerTimestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class ServerTimestampTest {
    private val expected = Instant.parse("2026-12-03T10:15:30.123456Z")

    @Test
    fun parsesTimestampWithoutTimeZoneAsUtc() {
        assertEquals(expected, parseServerTimestamp("2026-12-03T10:15:30.123456"))
    }

    @Test
    fun parsesTimestampWithOffset() {
        assertEquals(expected, parseServerTimestamp("2026-12-03T10:15:30.123456+00:00"))
        assertEquals(expected, parseServerTimestamp("2026-12-03T11:15:30.123456+01:00"))
    }

    @Test
    fun parsesTimestampWrittenByTheApp() {
        assertEquals(expected, parseServerTimestamp("2026-12-03T10:15:30.123456Z"))
    }

    @Test
    fun returnsNullForInvalidInput() {
        assertNull(parseServerTimestamp("not a date"))
        assertNull(parseServerTimestamp(""))
    }

    @Test
    fun formatsInTheGivenTimeZone() {
        assertEquals("03/12/2026 11:15", formatServerTimestamp("2026-12-03T10:15:30", ZoneId.of("Europe/Rome")))
    }

    @Test
    fun formatFallsBackToTheRawValue() {
        assertEquals("not a date", formatServerTimestamp("not a date", ZoneId.of("Europe/Rome")))
    }
}
