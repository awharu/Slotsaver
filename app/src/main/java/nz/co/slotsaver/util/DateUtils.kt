package nz.co.slotsaver.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Time helpers scoped to Pacific/Auckland. The whole app treats "today" as
 * the NZ local date — important because the user's gambling triggers
 * (Friday lunchtime pokies at Shooters) are timed in their local zone.
 */
object DateUtils {

    private val zone: ZoneId = ZoneId.of("Pacific/Auckland")
    private val dayFormatter = DateTimeFormatter.ofPattern("EEEE, d MMM", Locale("en", "NZ"))
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale("en", "NZ"))
    private val isoDayFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun todayIso(): String = LocalDate.now(zone).format(isoDayFormatter)

    fun toLocalDate(epochMs: Long): LocalDate =
        Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate()

    fun formatDay(epochMs: Long): String =
        toLocalDate(epochMs).format(dayFormatter)

    fun formatTime(epochMs: Long): String =
        Instant.ofEpochMilli(epochMs).atZone(zone).toLocalTime().format(timeFormatter)

    fun startOfDayMs(): Long =
        LocalDate.now(zone).atStartOfDay(zone).toInstant().toEpochMilli()

    fun startOfWeekMs(): Long {
        val monday = LocalDate.now(zone)
            .with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
        return monday.atStartOfDay(zone).toInstant().toEpochMilli()
    }
}
