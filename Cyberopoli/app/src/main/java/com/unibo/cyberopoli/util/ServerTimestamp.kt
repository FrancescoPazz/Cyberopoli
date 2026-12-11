package com.unibo.cyberopoli.util

import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

private val DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

/**
 * Parses a timestamp coming from Supabase. Columns with a time zone arrive with an offset
 * ("...+00:00" or "...Z"); `TIMESTAMP` columns arrive without one and hold UTC wall time.
 */
fun parseServerTimestamp(value: String): Instant? =
    try {
        OffsetDateTime.parse(value).toInstant()
    } catch (_: DateTimeParseException) {
        try {
            LocalDateTime.parse(value).toInstant(ZoneOffset.UTC)
        } catch (_: DateTimeParseException) {
            null
        }
    }

fun formatServerTimestamp(
    value: String,
    zone: ZoneId = ZoneId.systemDefault(),
): String = parseServerTimestamp(value)?.atZone(zone)?.format(DISPLAY_FORMAT) ?: value
