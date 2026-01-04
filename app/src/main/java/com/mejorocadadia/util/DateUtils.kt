package com.mejorocadadia.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Utilidades para manejo de fechas.
 * 
 * Usa ISO 8601 como formato estándar para interoperabilidad.
 */
object DateUtils {

    val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    val DATETIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    /**
     * Obtiene la fecha de hoy en formato ISO.
     */
    fun todayAsString(): String = LocalDate.now().format(DATE_FORMATTER)

    /**
     * Obtiene el timestamp actual en formato ISO.
     */
    fun nowAsString(): String = LocalDateTime.now().format(DATETIME_FORMATTER)

    /**
     * Parsea una fecha en formato ISO.
     */
    fun parseDate(dateString: String): LocalDate = LocalDate.parse(dateString, DATE_FORMATTER)

    /**
     * Parsea un timestamp en formato ISO.
     */
    fun parseDateTime(dateTimeString: String): LocalDateTime = 
        LocalDateTime.parse(dateTimeString, DATETIME_FORMATTER)

    /**
     * Formatea una fecha a formato ISO.
     */
    fun formatDate(date: LocalDate): String = date.format(DATE_FORMATTER)

    /**
     * Formatea un timestamp a formato ISO.
     */
    fun formatDateTime(dateTime: LocalDateTime): String = dateTime.format(DATETIME_FORMATTER)

    /**
     * Obtiene el primer día del año.
     */
    fun startOfYear(year: Int = LocalDate.now().year): LocalDate = 
        LocalDate.of(year, 1, 1)

    /**
     * Obtiene el último día del año.
     */
    fun endOfYear(year: Int = LocalDate.now().year): LocalDate = 
        LocalDate.of(year, 12, 31)

    /**
     * Verifica si una fecha está entre dos fechas (inclusive).
     */
    fun isDateInRange(date: LocalDate, start: LocalDate, end: LocalDate): Boolean =
        !date.isBefore(start) && !date.isAfter(end)
}

