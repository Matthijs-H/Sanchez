package com.hilgers.data.episode

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import org.koin.core.annotation.Single

@Single
class StringToDateMapper {
    fun map(value: String?): LocalDate? {
        if (value == null) return null

        return try {
            LocalDate.parse(value, AIR_DATE_FORMAT)
        } catch (_: DateTimeParseException) {
            null
        }
    }

    private companion object {
        val AIR_DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM d, uuuu", Locale.ENGLISH)
    }
}
