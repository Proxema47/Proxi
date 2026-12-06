package com.example.data

import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

data class WaitReport(
  val id: String,
  val timestamp: String,
  val date: String,
  val weekday: String,
  val minutesSinceBell: Int,
  val waitMinutes: Int,
  val simulated: Boolean,
)

data class CrowdClockSettings(
  val bellHour: Int = 12,
  val bellMinute: Int = 30,
  val breakLengthMinutes: Int = 40,
  val minutesNeededToEat: Int = 15,
  val demoMode: Boolean = true,
  val demoMinutes: Int = 0,
  val includeSampleData: Boolean = true,
)

enum class WaitLevel {
  QUIET,
  MEDIUM,
  BUSY,
}

data class TimeWindow(val start: Int, val end: Int) {
  val label: String
    get() = "$start–$end"
}

data class WindowStat(
  val window: TimeWindow,
  val reportCount: Int,
  val avgWait: Double?,
  val eligible: Boolean,
)

enum class RecommendationStatus {
  GO_NOW,
  WAIT,
  PASSED,
  NO_DATA,
}

data class RecommendationResult(
  val status: RecommendationStatus,
  val recommendedWindow: WindowStat?,
  val atBellAvgWait: Double?,
  val waitMoreMinutes: Int?,
  val totalReports: Int,
  val breakCount: Int,
  val includesSampleData: Boolean,
)

sealed class TodaysWaitResult {
  data object Insufficient : TodaysWaitResult()

  data class Ready(
    val medianMinutes: Int,
    val reportCount: Int,
    val waitLevel: WaitLevel,
  ) : TodaysWaitResult()
}

sealed class ModelComparisonResult {
  data class Insufficient(
    val realReportCount: Int,
    val hasRepeatedWeekday: Boolean,
  ) : ModelComparisonResult()

  data class Ready(
    val baselineMae: Double?,
    val dayAwareMae: Double?,
    val baselineCount: Int,
    val dayAwareCount: Int,
  ) : ModelComparisonResult()
}

object CrowdClockLogic {
  const val COOLDOWN_MILLIS: Long = 10L * 60L * 1000L
  const val MIN_REPORTS_PER_WINDOW: Int = 3

  val REPORT_BUTTON_OPTIONS: List<Pair<String, Int>> =
    listOf(
      "0–2 min" to 1,
      "3–5" to 4,
      "6–10" to 8,
      "11–15" to 13,
      "15+" to 18,
    )

  val WEEKDAY_FILTERS: List<String> = listOf("All days", "Mon", "Tue", "Wed", "Thu", "Fri")

  fun waitLevelOf(waitMinutes: Double): WaitLevel =
    when {
      waitMinutes < 5.0 -> WaitLevel.QUIET
      waitMinutes < 10.0 -> WaitLevel.MEDIUM
      else -> WaitLevel.BUSY
    }

  fun buildWindows(breakLengthMinutes: Int): List<TimeWindow> {
    val safeBreak = breakLengthMinutes.coerceAtLeast(5)
    val windows = mutableListOf<TimeWindow>()
    var start = 0
    while (start < safeBreak) {
      val end = (start + 5).coerceAtMost(safeBreak)
      windows.add(TimeWindow(start = start, end = end))
      start += 5
    }
    return windows
  }

  fun windowStartFor(minutesSinceBell: Int, breakLengthMinutes: Int): Int? {
    if (minutesSinceBell < 0 || breakLengthMinutes <= 0) return null
    val clamped = minutesSinceBell.coerceAtMost(breakLengthMinutes - 1)
    return (clamped / 5) * 5
  }

  fun formatClockTime(bellHour: Int, bellMinute: Int, offsetMinutes: Int = 0): String {
    val total = ((bellHour * 60 + bellMinute + offsetMinutes) % (24 * 60) + (24 * 60)) % (24 * 60)
    val h = total / 60
    val m = total % 60
    return String.format(Locale.US, "%02d:%02d", h, m)
  }

  fun lunchStatusText(minutesSinceBell: Int, breakLengthMinutes: Int): String =
    when {
      minutesSinceBell < 0 -> "Lunch starts in ${-minutesSinceBell} min"
      minutesSinceBell < breakLengthMinutes -> "$minutesSinceBell min into lunch"
      else -> "Lunch is over, see you tomorrow"
    }

  fun isDuringLunch(minutesSinceBell: Int, breakLengthMinutes: Int): Boolean =
    minutesSinceBell in 0 until breakLengthMinutes

  fun activeDataPool(
    realReports: List<WaitReport>,
    includeSampleData: Boolean,
  ): List<WaitReport> =
    if (includeSampleData) realReports + SampleData.reports else realReports

  fun computeWindowStats(
    reports: List<WaitReport>,
    settings: CrowdClockSettings,
    weekdayFilter: String = "All days",
  ): List<WindowStat> {
    val windows = buildWindows(settings.breakLengthMinutes)
    val filtered =
      if (weekdayFilter == "All days") reports else reports.filter { it.weekday == weekdayFilter }
    val grouped =
      filtered.groupBy { report ->
        val clamped =
          report.minutesSinceBell.coerceIn(0, (settings.breakLengthMinutes - 1).coerceAtLeast(0))
        (clamped / 5) * 5
      }
    val latestFinish = settings.breakLengthMinutes - settings.minutesNeededToEat
    return windows.map { window ->
      val bucket = grouped[window.start].orEmpty()
      val avg = if (bucket.size >= MIN_REPORTS_PER_WINDOW) bucket.map { it.waitMinutes }.average() else null
      val eligible = avg != null && (window.start + avg <= latestFinish.toDouble())
      WindowStat(
        window = window,
        reportCount = bucket.size,
        avgWait = avg,
        eligible = eligible,
      )
    }
  }

  fun computeChartStats(
    reports: List<WaitReport>,
    settings: CrowdClockSettings,
    weekdayFilter: String,
  ): List<WindowStat> {
    val windows = buildWindows(settings.breakLengthMinutes)
    val filtered =
      if (weekdayFilter == "All days") reports else reports.filter { it.weekday == weekdayFilter }
    val grouped =
      filtered.groupBy { report ->
        val clamped =
          report.minutesSinceBell.coerceIn(0, (settings.breakLengthMinutes - 1).coerceAtLeast(0))
        (clamped / 5) * 5
      }
    val latestFinish = settings.breakLengthMinutes - settings.minutesNeededToEat
    return windows.map { window ->
      val bucket = grouped[window.start].orEmpty()
      val avg = if (bucket.isNotEmpty()) bucket.map { it.waitMinutes }.average() else null
      val eligible =
        bucket.size >= MIN_REPORTS_PER_WINDOW &&
          avg != null &&
          (window.start + avg <= latestFinish.toDouble())
      WindowStat(
        window = window,
        reportCount = bucket.size,
        avgWait = avg,
        eligible = eligible,
      )
    }
  }

  fun computeRecommendation(
    realReports: List<WaitReport>,
    settings: CrowdClockSettings,
    minutesSinceBell: Int,
  ): RecommendationResult {
    val pool = activeDataPool(realReports, settings.includeSampleData)
    val stats = computeWindowStats(pool, settings)
    val atBellAvg = stats.firstOrNull { it.window.start == 0 }?.avgWait
    val eligibleWindows = stats.filter { it.eligible && it.avgWait != null }

    val totalReports = pool.size
    val breakCount = pool.map { it.date }.distinct().size
    val includesSample = settings.includeSampleData && pool.any { it.simulated }

    if (eligibleWindows.isEmpty()) {
      return RecommendationResult(
        status = RecommendationStatus.NO_DATA,
        recommendedWindow = null,
        atBellAvgWait = atBellAvg,
        waitMoreMinutes = null,
        totalReports = totalReports,
        breakCount = breakCount,
        includesSampleData = includesSample,
      )
    }

    val bestOverall =
      eligibleWindows.minWithOrNull(
        compareBy<WindowStat> { it.avgWait!! }.thenBy { it.window.start }
      )!!

    val targetWindow =
      if (minutesSinceBell < bestOverall.window.end) {
        bestOverall
      } else {
        eligibleWindows
          .filter { it.window.end > minutesSinceBell }
          .minWithOrNull(compareBy<WindowStat> { it.avgWait!! }.thenBy { it.window.start })
      }

    if (targetWindow == null) {
      return RecommendationResult(
        status = RecommendationStatus.PASSED,
        recommendedWindow = null,
        atBellAvgWait = atBellAvg,
        waitMoreMinutes = null,
        totalReports = totalReports,
        breakCount = breakCount,
        includesSampleData = includesSample,
      )
    }

    return if (minutesSinceBell >= targetWindow.window.start && minutesSinceBell < targetWindow.window.end) {
      RecommendationResult(
        status = RecommendationStatus.GO_NOW,
        recommendedWindow = targetWindow,
        atBellAvgWait = atBellAvg,
        waitMoreMinutes = 0,
        totalReports = totalReports,
        breakCount = breakCount,
        includesSampleData = includesSample,
      )
    } else {
      RecommendationResult(
        status = RecommendationStatus.WAIT,
        recommendedWindow = targetWindow,
        atBellAvgWait = atBellAvg,
        waitMoreMinutes = (targetWindow.window.start - minutesSinceBell).coerceAtLeast(1),
        totalReports = totalReports,
        breakCount = breakCount,
        includesSampleData = includesSample,
      )
    }
  }

  fun computeTodaysWait(
    realReports: List<WaitReport>,
    todayDate: String,
    minutesSinceBell: Int,
  ): TodaysWaitResult {
    val recent =
      realReports.filter { report ->
        !report.simulated &&
          report.date == todayDate &&
          report.minutesSinceBell in (minutesSinceBell - 10)..minutesSinceBell
      }
    if (recent.size < 3) {
      return TodaysWaitResult.Insufficient
    }
    val sorted = recent.map { it.waitMinutes }.sorted()
    val mid = sorted.size / 2
    val median =
      if (sorted.size % 2 == 1) {
        sorted[mid].toDouble()
      } else {
        (sorted[mid - 1] + sorted[mid]) / 2.0
      }
    val rounded = median.roundToInt()
    return TodaysWaitResult.Ready(
      medianMinutes = rounded,
      reportCount = recent.size,
      waitLevel = waitLevelOf(rounded.toDouble()),
    )
  }

  fun cooldownRemainingMinutes(
    lastReportEpochMs: Long?,
    nowEpochMs: Long,
    demoMode: Boolean,
  ): Int {
    if (demoMode || lastReportEpochMs == null) return 0
    val elapsed = nowEpochMs - lastReportEpochMs
    if (elapsed >= COOLDOWN_MILLIS || elapsed < 0) return 0
    val remainingMs = COOLDOWN_MILLIS - elapsed
    return ceil(remainingMs / 60_000.0).toInt().coerceAtLeast(1)
  }

  fun computeModelComparison(
    realReports: List<WaitReport>,
    includeSampleData: Boolean,
    breakLengthMinutes: Int,
  ): ModelComparisonResult {
    val real = realReports.filter { !it.simulated }
    val hasRepeatedWeekday =
      real.groupBy { it.weekday }.values.any { list -> list.map { it.date }.distinct().size >= 2 }
    if (real.size < 20 || !hasRepeatedWeekday) {
      return ModelComparisonResult.Insufficient(
        realReportCount = real.size,
        hasRepeatedWeekday = hasRepeatedWeekday,
      )
    }

    val trainingPool = if (includeSampleData) real + SampleData.reports else real
    val baselineErrors = mutableListOf<Double>()
    val dayAwareErrors = mutableListOf<Double>()
    val maxMinute = (breakLengthMinutes - 1).coerceAtLeast(0)

    for (report in real) {
      val reportWindowStart = (report.minutesSinceBell.coerceIn(0, maxMinute) / 5) * 5
      val otherDates = trainingPool.filter { it.date != report.date }

      val baselinePeers =
        otherDates.filter { ((it.minutesSinceBell.coerceIn(0, maxMinute) / 5) * 5) == reportWindowStart }
      if (baselinePeers.isNotEmpty()) {
        val pred = baselinePeers.map { it.waitMinutes }.average()
        baselineErrors.add(abs(report.waitMinutes - pred))
      }

      val dayAwarePeers =
        otherDates.filter {
          ((it.minutesSinceBell.coerceIn(0, maxMinute) / 5) * 5) == reportWindowStart &&
            it.weekday == report.weekday
        }
      if (dayAwarePeers.isNotEmpty()) {
        val pred = dayAwarePeers.map { it.waitMinutes }.average()
        dayAwareErrors.add(abs(report.waitMinutes - pred))
      }
    }

    return ModelComparisonResult.Ready(
      baselineMae = if (baselineErrors.isNotEmpty()) baselineErrors.average() else null,
      dayAwareMae = if (dayAwareErrors.isNotEmpty()) dayAwareErrors.average() else null,
      baselineCount = baselineErrors.size,
      dayAwareCount = dayAwareErrors.size,
    )
  }

  fun buildCsv(reports: List<WaitReport>): String {
    val header = "date,weekday,minutes_since_bell,wait_minutes,simulated"
    val sorted =
      reports.sortedWith(compareBy<WaitReport> { it.date }.thenBy { it.minutesSinceBell }.thenBy { it.timestamp })
    val rows =
      sorted.map { r ->
        "${r.date},${r.weekday},${r.minutesSinceBell},${r.waitMinutes},${r.simulated}"
      }
    return (listOf(header) + rows).joinToString(separator = "\n")
  }
}
