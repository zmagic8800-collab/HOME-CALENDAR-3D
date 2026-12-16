package com.homecalendar3d

import android.content.Context
import org.json.JSONArray
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class CalendarEvents(
    val festival: String = "",
    val jayanti: String = "",
    val day: String = "",
    val tithi: String = ""
)

object CalendarData {
    private val dateFormat = DateTimeFormatter.ofPattern("dd-MM", Locale.ENGLISH)
    fun todayEvents(context: Context): CalendarEvents = readEvents(context, LocalDate.now())
    fun upcoming(context: Context): String {
        val today = LocalDate.now()
        val rows = load(context)
        val next = (1..365).mapNotNull { offset ->
            val date = today.plusDays(offset)
            rows.firstOrNull { it.optString("date") == date.format(dateFormat) }?.let {
                "${date.format(DateTimeFormatter.ofPattern("dd MMM"))} • ${it.optString("name")}"
            }
        }.take(4)
        return if (next.isEmpty()) "आने वाले विशेष दिनों का डेटा जोड़ें" else next.joinToString("\n")
    }
    private fun readEvents(context: Context, date: LocalDate): CalendarEvents {
        val row = load(context).firstOrNull { it.optString("date") == date.format(dateFormat) }
            ?: return CalendarEvents()
        return CalendarEvents(
            festival = row.optString("festival"),
            jayanti = row.optString("jayanti"),
            day = row.optString("day"),
            tithi = row.optString("tithi")
        )
    }
    private fun load(context: Context): List<org.json.JSONObject> = try {
        val raw = context.assets.open("events.json").bufferedReader().use { it.readText() }
        val array = JSONArray(raw)
        (0 until array.length()).map { array.getJSONObject(it) }
    } catch (_: Exception) { emptyList() }
}
