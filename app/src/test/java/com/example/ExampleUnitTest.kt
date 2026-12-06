package com.example

import com.example.data.CrowdClockLogic
import com.example.data.CrowdClockSettings
import com.example.data.ModelComparisonResult
import com.example.data.RecommendationStatus
import com.example.data.SampleData
import com.example.data.TodaysWaitResult
import com.example.data.WaitLevel
import com.example.data.WaitReport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun sampleData_has120ReportsAnd15PerWindow() {
    assertEquals(120, SampleData.reports.size)
    assertTrue(SampleData.reports.all { it.simulated })
    val stats = CrowdClockLogic.computeWindowStats(SampleData.reports, CrowdClockSettings())
    assertEquals(8, stats.size)
    assertTrue(stats.all { it.reportCount == 15 })
  }

  @Test
  fun defaultRecommendation_picks10To15WindowAndWait10MinAtBell() {
    val settings = CrowdClockSettings()
    val recAt0 = CrowdClockLogic.computeRecommendation(emptyList(), settings, 0)
    assertEquals(RecommendationStatus.WAIT, recAt0.status)
    assertEquals("10–15", recAt0.recommendedWindow?.window?.label)
    assertEquals(10, recAt0.waitMoreMinutes)
    assertEquals(3.2, recAt0.recommendedWindow?.avgWait ?: 0.0, 0.01)
    assertEquals(13.0, recAt0.atBellAvgWait ?: 0.0, 0.01)
    assertEquals(120, recAt0.totalReports)
    assertEquals(5, recAt0.breakCount)
    assertTrue(recAt0.includesSampleData)

    val recAt12 = CrowdClockLogic.computeRecommendation(emptyList(), settings, 12)
    assertEquals(RecommendationStatus.GO_NOW, recAt12.status)
    assertEquals("10–15", recAt12.recommendedWindow?.window?.label)

    val recAt16 = CrowdClockLogic.computeRecommendation(emptyList(), settings, 16)
    assertEquals(RecommendationStatus.WAIT, recAt16.status)
    assertEquals("20–25", recAt16.recommendedWindow?.window?.label)

    val recAt28 = CrowdClockLogic.computeRecommendation(emptyList(), settings, 28)
    assertEquals(RecommendationStatus.PASSED, recAt28.status)
  }

  @Test
  fun todaysWait_requires3RealReportsAndComputesMedian() {
    val twoReports =
      listOf(
        WaitReport("1", "2026-12-06T12:31:00", "2026-12-06", "Sun", 1, 1, false),
        WaitReport("2", "2026-12-06T12:32:00", "2026-12-06", "Sun", 2, 4, false),
      )
    assertEquals(
      TodaysWaitResult.Insufficient,
      CrowdClockLogic.computeTodaysWait(twoReports, "2026-12-06", 3),
    )

    val threeReports =
      twoReports + WaitReport("3", "2026-12-06T12:33:00", "2026-12-06", "Sun", 3, 8, false)
    val result =
      CrowdClockLogic.computeTodaysWait(threeReports, "2026-12-06", 3) as TodaysWaitResult.Ready
    assertEquals(4, result.medianMinutes)
    assertEquals(3, result.reportCount)
    assertEquals(WaitLevel.QUIET, result.waitLevel)
  }

  @Test
  fun cooldown_blocksWithin10MinInRealModeOnly() {
    val now = 1_000_000L
    val fiveMinAgo = now - 5 * 60_000L
    assertEquals(5, CrowdClockLogic.cooldownRemainingMinutes(fiveMinAgo, now, demoMode = false))
    assertEquals(0, CrowdClockLogic.cooldownRemainingMinutes(fiveMinAgo, now, demoMode = true))
  }

  @Test
  fun modelComparison_gatesOn20ReportsAndRepeatedWeekday() {
    val sameDayReports =
      (1..20).map { i ->
        WaitReport("r$i", "2026-12-07T12:31:00", "2026-12-07", "Mon", 12, 3, false)
      }
    val insufficient = CrowdClockLogic.computeModelComparison(sameDayReports, true, 40)
    assertTrue(insufficient is ModelComparisonResult.Insufficient)

    val twoDatesReports =
      sameDayReports.dropLast(1) +
        WaitReport("r20", "2026-12-14T12:42:00", "2026-12-14", "Mon", 12, 4, false)
    val ready = CrowdClockLogic.computeModelComparison(twoDatesReports, true, 40)
    assertTrue(ready is ModelComparisonResult.Ready)
  }

  @Test
  fun buildCsv_includesHeaderAndColumns() {
    val r = WaitReport("1", "2026-12-07T12:41:00", "2026-12-07", "Mon", 11, 4, false)
    val csv = CrowdClockLogic.buildCsv(listOf(r))
    assertEquals(
      "date,weekday,minutes_since_bell,wait_minutes,simulated\n2026-12-07,Mon,11,4,false",
      csv,
    )
  }
}
