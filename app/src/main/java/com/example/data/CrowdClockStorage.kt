package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class CrowdClockStorage(context: Context) {
  private val prefs: SharedPreferences =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun loadSettings(): CrowdClockSettings =
    CrowdClockSettings(
      bellHour = prefs.getInt(KEY_BELL_HOUR, 12),
      bellMinute = prefs.getInt(KEY_BELL_MINUTE, 30),
      breakLengthMinutes = prefs.getInt(KEY_BREAK_LENGTH, 40),
      minutesNeededToEat = prefs.getInt(KEY_EAT_MINUTES, 15),
      demoMode = prefs.getBoolean(KEY_DEMO_MODE, true),
      demoMinutes = prefs.getInt(KEY_DEMO_MINUTES, 0),
      includeSampleData = prefs.getBoolean(KEY_INCLUDE_SAMPLE, true),
    )

  fun saveSettings(settings: CrowdClockSettings) {
    prefs
      .edit()
      .putInt(KEY_BELL_HOUR, settings.bellHour)
      .putInt(KEY_BELL_MINUTE, settings.bellMinute)
      .putInt(KEY_BREAK_LENGTH, settings.breakLengthMinutes)
      .putInt(KEY_EAT_MINUTES, settings.minutesNeededToEat)
      .putBoolean(KEY_DEMO_MODE, settings.demoMode)
      .putInt(KEY_DEMO_MINUTES, settings.demoMinutes)
      .putBoolean(KEY_INCLUDE_SAMPLE, settings.includeSampleData)
      .apply()
  }

  fun loadRealReports(): List<WaitReport> {
    val raw = prefs.getString(KEY_REPORTS_JSON, null) ?: return emptyList()
    return try {
      val array = JSONArray(raw)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.getJSONObject(i)
          add(
            WaitReport(
              id = obj.getString("id"),
              timestamp = obj.getString("timestamp"),
              date = obj.getString("date"),
              weekday = obj.getString("weekday"),
              minutesSinceBell = obj.getInt("minutesSinceBell"),
              waitMinutes = obj.getInt("waitMinutes"),
              simulated = obj.optBoolean("simulated", false),
            )
          )
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun saveRealReports(reports: List<WaitReport>) {
    val array = JSONArray()
    for (report in reports) {
      val obj =
        JSONObject()
          .put("id", report.id)
          .put("timestamp", report.timestamp)
          .put("date", report.date)
          .put("weekday", report.weekday)
          .put("minutesSinceBell", report.minutesSinceBell)
          .put("waitMinutes", report.waitMinutes)
          .put("simulated", report.simulated)
      array.put(obj)
    }
    prefs.edit().putString(KEY_REPORTS_JSON, array.toString()).apply()
  }

  fun loadLastReportEpochMs(): Long? =
    if (prefs.contains(KEY_LAST_REPORT_MS)) prefs.getLong(KEY_LAST_REPORT_MS, 0L) else null

  fun saveLastReportEpochMs(epochMs: Long?) {
    val editor = prefs.edit()
    if (epochMs == null) {
      editor.remove(KEY_LAST_REPORT_MS)
    } else {
      editor.putLong(KEY_LAST_REPORT_MS, epochMs)
    }
    editor.apply()
  }

  companion object {
    private const val PREFS_NAME = "crowdclock_local_storage"
    private const val KEY_BELL_HOUR = "bell_hour"
    private const val KEY_BELL_MINUTE = "bell_minute"
    private const val KEY_BREAK_LENGTH = "break_length_minutes"
    private const val KEY_EAT_MINUTES = "minutes_needed_to_eat"
    private const val KEY_DEMO_MODE = "demo_mode"
    private const val KEY_DEMO_MINUTES = "demo_minutes"
    private const val KEY_INCLUDE_SAMPLE = "include_sample_data"
    private const val KEY_REPORTS_JSON = "real_reports_json"
    private const val KEY_LAST_REPORT_MS = "last_report_epoch_ms"
  }
}
