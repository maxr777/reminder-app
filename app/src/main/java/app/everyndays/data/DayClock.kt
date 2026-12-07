package app.everyndays.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * The user's "day". With the day ending at, say, 4:00, everything between midnight and 4:00
 * still counts as the previous day: that's what "today" means in the list, which day a "done"
 * is recorded on, and reminders set for 0:00–3:59 go off in the night after their date.
 */
object DayClock {
    private const val PREFS = "settings"
    private const val KEY_DAY_END = "dayEndHour"

    val choices = listOf(0, 1, 2, 3, 4, 5, 6)

    private var loaded = false
    private val _dayEndHour = MutableStateFlow(0)
    val dayEndHour: StateFlow<Int> = _dayEndHour.asStateFlow()

    @Synchronized
    fun init(context: Context) {
        if (loaded) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _dayEndHour.value = prefs.getInt(KEY_DAY_END, 0).coerceIn(0, 6)
        loaded = true
    }

    fun setDayEndHour(context: Context, hour: Int) {
        val h = hour.coerceIn(0, 6)
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putInt(KEY_DAY_END, h).apply()
        _dayEndHour.value = h
    }

    /** The user's current day. */
    fun today(now: LocalDateTime = LocalDateTime.now()): LocalDate = logicalDate(now, _dayEndHour.value)

    fun logicalDate(t: LocalDateTime, dayEndHour: Int): LocalDate = t.minusHours(dayEndHour.toLong()).toLocalDate()

    /** The real moment a reminder for [date] at [time] goes off. */
    fun at(date: LocalDate, time: LocalTime, dayEndHour: Int = _dayEndHour.value): LocalDateTime =
        if (time.hour < dayEndHour) date.plusDays(1).atTime(time) else date.atTime(time)

    /** The real moment the user's day [day] ends. */
    fun endOf(day: LocalDate, dayEndHour: Int = _dayEndHour.value): LocalDateTime =
        day.plusDays(1).atTime(dayEndHour, 0)
}
