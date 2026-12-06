package com.example.data

object SampleData {
  private data class DaySchedule(
    val date: String,
    val weekday: String,
    val windowWaits: List<Int>,
  )

  // Five lunch breaks, Mon-Fri of the week starting 2026-11-02, 40-minute break.
  // Windows: 0-5, 5-10, 10-15, 15-20, 20-25, 25-30, 30-35, 35-40.
  private val schedules =
    listOf(
      DaySchedule("2026-11-02", "Mon", listOf(12, 8, 3, 6, 4, 3, 2, 1)),
      DaySchedule("2026-11-03", "Tue", listOf(14, 9, 4, 7, 5, 3, 2, 1)),
      DaySchedule("2026-11-04", "Wed", listOf(11, 7, 2, 5, 4, 2, 1, 1)),
      DaySchedule("2026-11-05", "Thu", listOf(13, 10, 4, 6, 5, 3, 2, 0)),
      DaySchedule("2026-11-06", "Fri", listOf(15, 9, 3, 8, 6, 4, 2, 1)),
    )

  private val minuteOffsets = listOf(1, 2, 4)
  private val waitDeltas = listOf(-1, 0, 1)

  val reports: List<WaitReport> by lazy {
    buildList {
      for (day in schedules) {
        day.windowWaits.forEachIndexed { windowIndex, baseWait ->
          val windowStart = windowIndex * 5
          for (i in 0 until 3) {
            val minutesSinceBell = windowStart + minuteOffsets[i]
            val waitMinutes = (baseWait + waitDeltas[i]).coerceAtLeast(0)
            val totalMinutes = 12 * 60 + 30 + minutesSinceBell
            val hour = totalMinutes / 60
            val minute = totalMinutes % 60
            val timestamp =
              "${day.date}T${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}:00"
            add(
              WaitReport(
                id = "sim-${day.date}-$windowStart-$i",
                timestamp = timestamp,
                date = day.date,
                weekday = day.weekday,
                minutesSinceBell = minutesSinceBell,
                waitMinutes = waitMinutes,
                simulated = true,
              )
            )
          }
        }
      }
    }
  }
}
