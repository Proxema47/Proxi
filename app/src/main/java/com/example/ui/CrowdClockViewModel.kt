package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CrowdClockLogic
import com.example.data.CrowdClockSettings
import com.example.data.CrowdClockStorage
import com.example.data.ModelComparisonResult
import com.example.data.RecommendationResult
import com.example.data.TodaysWaitResult
import com.example.data.WaitReport
import com.example.data.WindowStat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
  NOW("Now"),
  PATTERNS("Patterns"),
  ABOUT("About"),
}

data class PendingUndo(
  val reportId: String,
  val previousLastReportEpochMs: Long?,
)

data class CrowdClockUiState(
  val selectedTab: AppTab = AppTab.NOW,
  val settings: CrowdClockSettings = CrowdClockSettings(),
  val realReports: List<WaitReport> = emptyList(),
  val minutesSinceBell: Int = 0,
  val statusText: String = "0 min into lunch",
  val recommendation: RecommendationResult =
    CrowdClockLogic.computeRecommendation(emptyList(), CrowdClockSettings(), 0),
  val todaysWait: TodaysWaitResult = TodaysWaitResult.Insufficient,
  val canReport: Boolean = true,
  val cooldownRemainingMinutes: Int = 0,
  val isDuringLunch: Boolean = true,
  val pendingUndo: PendingUndo? = null,
  val selectedWeekdayFilter: String = "All days",
  val chartStats: List<WindowStat> = emptyList(),
  val modelComparison: ModelComparisonResult =
    ModelComparisonResult.Insufficient(realReportCount = 0, hasRepeatedWeekday = false),
  val statusFeedbackMessage: String? = null,
)

class CrowdClockViewModel(application: Application) : AndroidViewModel(application) {
  private val storage = CrowdClockStorage(application.applicationContext)

  private val selectedTab = MutableStateFlow(AppTab.NOW)
  private val settingsFlow = MutableStateFlow(storage.loadSettings())
  private val realReportsFlow = MutableStateFlow(storage.loadRealReports())
  private val lastReportEpochFlow = MutableStateFlow(storage.loadLastReportEpochMs())
  private val nowEpochFlow = MutableStateFlow(System.currentTimeMillis())
  private val pendingUndoFlow = MutableStateFlow<PendingUndo?>(null)
  private val weekdayFilterFlow = MutableStateFlow("All days")
  private val feedbackMessageFlow = MutableStateFlow<String?>(null)

  private var undoTimerJob: Job? = null
  private var feedbackTimerJob: Job? = null

  val uiState: StateFlow<CrowdClockUiState> =
    combine(
        selectedTab,
        settingsFlow,
        realReportsFlow,
        lastReportEpochFlow,
        nowEpochFlow,
        pendingUndoFlow,
        weekdayFilterFlow,
        feedbackMessageFlow,
      ) { values ->
        val tab = values[0] as AppTab
        val settings = values[1] as CrowdClockSettings
        @Suppress("UNCHECKED_CAST") val realReports = values[2] as List<WaitReport>
        val lastReportEpoch = values[3] as Long?
        val nowEpoch = values[4] as Long
        val pendingUndo = values[5] as PendingUndo?
        val weekdayFilter = values[6] as String
        val feedbackMessage = values[7] as String?

        val cal = Calendar.getInstance().apply { timeInMillis = nowEpoch }
        val todayDate = formatDate(cal)
        val minutesSinceBell =
          if (settings.demoMode) {
            settings.demoMinutes.coerceIn(0, settings.breakLengthMinutes)
          } else {
            val nowTotalMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
            val bellTotalMin = settings.bellHour * 60 + settings.bellMinute
            nowTotalMin - bellTotalMin
          }

        val statusText =
          CrowdClockLogic.lunchStatusText(minutesSinceBell, settings.breakLengthMinutes)
        val isDuringLunch =
          CrowdClockLogic.isDuringLunch(minutesSinceBell, settings.breakLengthMinutes)
        val cooldown =
          CrowdClockLogic.cooldownRemainingMinutes(lastReportEpoch, nowEpoch, settings.demoMode)
        val canReport = (settings.demoMode || isDuringLunch) && cooldown == 0

        val recommendation =
          CrowdClockLogic.computeRecommendation(realReports, settings, minutesSinceBell)
        val todaysWait =
          CrowdClockLogic.computeTodaysWait(realReports, todayDate, minutesSinceBell)
        val pool = CrowdClockLogic.activeDataPool(realReports, settings.includeSampleData)
        val chartStats = CrowdClockLogic.computeChartStats(pool, settings, weekdayFilter)
        val modelComparison =
          CrowdClockLogic.computeModelComparison(
            realReports = realReports,
            includeSampleData = settings.includeSampleData,
            breakLengthMinutes = settings.breakLengthMinutes,
          )

        CrowdClockUiState(
          selectedTab = tab,
          settings = settings,
          realReports = realReports,
          minutesSinceBell = minutesSinceBell,
          statusText = statusText,
          recommendation = recommendation,
          todaysWait = todaysWait,
          canReport = canReport,
          cooldownRemainingMinutes = cooldown,
          isDuringLunch = isDuringLunch,
          pendingUndo = pendingUndo,
          selectedWeekdayFilter = weekdayFilter,
          chartStats = chartStats,
          modelComparison = modelComparison,
          statusFeedbackMessage = feedbackMessage,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CrowdClockUiState(),
      )

  init {
    viewModelScope.launch {
      while (true) {
        delay(10_000L)
        nowEpochFlow.value = System.currentTimeMillis()
      }
    }
  }

  fun selectTab(tab: AppTab) {
    selectedTab.value = tab
  }

  fun selectWeekdayFilter(filter: String) {
    weekdayFilterFlow.value = filter
  }

  fun submitWaitReport(waitMinutes: Int) {
    val current = uiState.value
    if (!current.canReport) return

    val nowMs = System.currentTimeMillis()
    nowEpochFlow.value = nowMs
    val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
    val date = formatDate(cal)
    val weekday = formatWeekday(cal)
    val timestamp = formatIsoTimestamp(cal)
    val reportId = UUID.randomUUID().toString()

    val report =
      WaitReport(
        id = reportId,
        timestamp = timestamp,
        date = date,
        weekday = weekday,
        minutesSinceBell = current.minutesSinceBell.coerceAtLeast(0),
        waitMinutes = waitMinutes,
        simulated = false,
      )

    val prevCooldown = lastReportEpochFlow.value
    val updatedReports = realReportsFlow.value + report
    realReportsFlow.value = updatedReports
    storage.saveRealReports(updatedReports)

    if (!current.settings.demoMode) {
      lastReportEpochFlow.value = nowMs
      storage.saveLastReportEpochMs(nowMs)
    }

    pendingUndoFlow.value = PendingUndo(reportId = reportId, previousLastReportEpochMs = prevCooldown)
    undoTimerJob?.cancel()
    undoTimerJob =
      viewModelScope.launch {
        delay(5_000L)
        pendingUndoFlow.value = null
      }
  }

  fun undoLastReport() {
    val pending = pendingUndoFlow.value ?: return
    undoTimerJob?.cancel()
    pendingUndoFlow.value = null

    val updatedReports = realReportsFlow.value.filterNot { it.id == pending.reportId }
    realReportsFlow.value = updatedReports
    storage.saveRealReports(updatedReports)

    lastReportEpochFlow.value = pending.previousLastReportEpochMs
    storage.saveLastReportEpochMs(pending.previousLastReportEpochMs)
  }

  fun updateBellTime(hour: Int, minute: Int) {
    updateSettings { it.copy(bellHour = hour, bellMinute = minute) }
  }

  fun updateBreakLength(newLength: Int) {
    val clampedBreak = newLength.coerceIn(20, 60)
    updateSettings { s ->
      val clampedEat = s.minutesNeededToEat.coerceIn(5, (clampedBreak - 5).coerceAtLeast(5))
      val clampedDemo = s.demoMinutes.coerceIn(0, clampedBreak)
      s.copy(
        breakLengthMinutes = clampedBreak,
        minutesNeededToEat = clampedEat,
        demoMinutes = clampedDemo,
      )
    }
  }

  fun updateMinutesNeededToEat(newEat: Int) {
    updateSettings { s ->
      val maxEat = (s.breakLengthMinutes - 5).coerceAtLeast(5)
      s.copy(minutesNeededToEat = newEat.coerceIn(5, maxEat))
    }
  }

  fun setDemoMode(enabled: Boolean) {
    nowEpochFlow.value = System.currentTimeMillis()
    updateSettings { it.copy(demoMode = enabled) }
  }

  fun setDemoMinutes(minutes: Int) {
    updateSettings { s ->
      s.copy(demoMinutes = minutes.coerceIn(0, s.breakLengthMinutes))
    }
  }

  fun setIncludeSampleData(include: Boolean) {
    updateSettings { it.copy(includeSampleData = include) }
  }

  fun clearRealReports() {
    undoTimerJob?.cancel()
    pendingUndoFlow.value = null
    realReportsFlow.value = emptyList()
    storage.saveRealReports(emptyList())
    lastReportEpochFlow.value = null
    storage.saveLastReportEpochMs(null)
    showFeedback("Your reports have been cleared.")
  }

  fun buildCsvPayload(): String {
    val state = uiState.value
    val pool = CrowdClockLogic.activeDataPool(state.realReports, state.settings.includeSampleData)
    return CrowdClockLogic.buildCsv(pool)
  }

  fun showFeedback(message: String) {
    feedbackMessageFlow.value = message
    feedbackTimerJob?.cancel()
    feedbackTimerJob =
      viewModelScope.launch {
        delay(3_500L)
        feedbackMessageFlow.value = null
      }
  }

  private fun updateSettings(transform: (CrowdClockSettings) -> CrowdClockSettings) {
    val updated = transform(settingsFlow.value)
    settingsFlow.value = updated
    storage.saveSettings(updated)
  }

  private fun formatDate(cal: Calendar): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)

  private fun formatIsoTimestamp(cal: Calendar): String =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(cal.time)

  private fun formatWeekday(cal: Calendar): String =
    when (cal.get(Calendar.DAY_OF_WEEK)) {
      Calendar.MONDAY -> "Mon"
      Calendar.TUESDAY -> "Tue"
      Calendar.WEDNESDAY -> "Wed"
      Calendar.THURSDAY -> "Thu"
      Calendar.FRIDAY -> "Fri"
      Calendar.SATURDAY -> "Sat"
      else -> "Sun"
    }
}
