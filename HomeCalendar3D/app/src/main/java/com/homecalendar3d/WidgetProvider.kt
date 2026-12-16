package com.homecalendar3d

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

abstract class CalendarWidgetProvider : AppWidgetProvider() {
    abstract val mode: String
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id -> render(context, manager, id, mode) }
    }
    companion object {
        fun render(context: Context, manager: AppWidgetManager, id: Int, mode: String) {
            val prefs = context.getSharedPreferences("design", Context.MODE_PRIVATE)
            val views = RemoteViews(context.packageName, R.layout.calendar_widget)
            val now = LocalDateTime.now()
            val date = now.format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH))
            val time = now.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH))
            val events = CalendarData.todayEvents(context)
            val names = listOf(
                events.festival.takeIf { it.isNotBlank() }?.let { "त्योहार: $it" },
                events.jayanti.takeIf { it.isNotBlank() }?.let { "जयंती: $it" },
                events.day.takeIf { it.isNotBlank() }?.let { "दिवस: $it" }
            ).filterNotNull()
            val noDay = if (names.isEmpty()) "NO SPECIAL DAY" else names.joinToString(" • ")
            val color = prefs.getInt("textColor", 0xFFFFE27A.toInt())
            val size = prefs.getInt("textSize", 18).toFloat()
            val title = when (mode) {
                "upcoming" -> "आने वाले विशेष दिन"
                "clock" -> "DATE & TIME"
                "month" -> "MONTH CALENDAR"
                "week" -> "WEEK VIEW"
                else -> "आज का विशेष दिन"
            }
            val main = when (mode) {
                "upcoming" -> CalendarData.upcoming(context)
                "clock" -> time
                "month" -> now.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH))
                "week" -> now.format(DateTimeFormatter.ofPattern("EEEE • dd MMM", Locale.ENGLISH))
                else -> noDay
            }
            val sub = when (mode) {
                "clock" -> date
                "month" -> "वाराणसी, उत्तर प्रदेश"
                "week" -> "सप्ताह: " + now.format(DateTimeFormatter.ofPattern("'Week' w", Locale.ENGLISH))
                else -> "तिथि: " + (events.tithi.ifBlank { "तिथि डेटा उपलब्ध नहीं" })
            }
            views.setTextViewText(R.id.widgetTitle, title)
            views.setTextViewText(R.id.widgetDate, date)
            views.setTextViewText(R.id.widgetMain, main)
            views.setTextViewText(R.id.widgetSub, sub)
            views.setTextColor(R.id.widgetMain, color)
            views.setTextViewTextSize(R.id.widgetMain, android.util.TypedValue.COMPLEX_UNIT_SP, size)
            val fontStyle = prefs.getInt("fontStyle", 0)
            val styleRes = when (fontStyle) {
                1 -> R.style.WidgetMainSerif
                2 -> R.style.WidgetMainMono
                else -> R.style.WidgetMainSans
            }
            views.setInt(R.id.widgetMain, "setTextAppearance", styleRes)
            val bg = prefs.getInt("backgroundColor", 0xFF075044.toInt())
            views.setInt(R.id.widgetRoot, "setBackgroundColor", bg)
            manager.updateAppWidget(id, views)
        }
        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val providers = listOf(
                FestivalWidgetProvider::class.java, UpcomingWidgetProvider::class.java,
                ClockWidgetProvider::class.java, MonthWidgetProvider::class.java,
                WeekWidgetProvider::class.java
            )
            providers.forEach { cls ->
                val ids = manager.getAppWidgetIds(android.content.ComponentName(context, cls))
                ids.forEach { render(context, manager, it, when(cls) {
                    UpcomingWidgetProvider::class.java -> "upcoming"
                    ClockWidgetProvider::class.java -> "clock"
                    MonthWidgetProvider::class.java -> "month"
                    WeekWidgetProvider::class.java -> "week"
                    else -> "festival"
                }) }
            }
        }
    }
    override fun onReceive(context: Context, intent: android.content.Intent) {
        super.onReceive(context, intent)
        if (intent.action == android.content.Intent.ACTION_DATE_CHANGED ||
            intent.action == android.content.Intent.ACTION_TIME_CHANGED ||
            intent.action == android.content.Intent.ACTION_TIMEZONE_CHANGED) refreshAll(context)
    }
}
class FestivalWidgetProvider : CalendarWidgetProvider() { override val mode = "festival" }
class UpcomingWidgetProvider : CalendarWidgetProvider() { override val mode = "upcoming" }
class ClockWidgetProvider : CalendarWidgetProvider() { override val mode = "clock" }
class MonthWidgetProvider : CalendarWidgetProvider() { override val mode = "month" }
class WeekWidgetProvider : CalendarWidgetProvider() { override val mode = "week" }
