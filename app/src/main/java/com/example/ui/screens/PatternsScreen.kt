package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CrowdClockLogic
import com.example.data.ModelComparisonResult
import com.example.data.WindowStat
import com.example.ui.CrowdClockUiState
import com.example.ui.components.CrowdClockCard
import com.example.ui.components.CrowdClockHeader
import com.example.ui.components.waitLevelColor
import com.example.ui.theme.BusyCoral
import com.example.ui.theme.CreamSurfaceVariant
import com.example.ui.theme.MediumAmber
import com.example.ui.theme.MediumAmberBorder
import com.example.ui.theme.MediumAmberSoft
import com.example.ui.theme.MediumAmberText
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.NavyLightContainer
import com.example.ui.theme.NavyMuted
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.QuietGreen
import com.example.ui.theme.QuietGreenSoft
import com.example.ui.theme.WarmOutline
import java.util.Locale
import kotlin.math.abs

@Composable
fun PatternsScreen(
  state: CrowdClockUiState,
  onSelectWeekday: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val overallBestStart =
    CrowdClockLogic.computeRecommendation(
        realReports = state.realReports,
        settings = state.settings,
        minutesSinceBell = 0,
      )
      .recommendedWindow
      ?.window
      ?.start

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    CrowdClockHeader(demoMode = state.settings.demoMode)

    CrowdClockCard(modifier = Modifier.testTag("patterns_chart_card")) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Typical wait by time since the bell",
          style = MaterialTheme.typography.titleLarge,
          color = NavyPrimary,
          modifier = Modifier.weight(1f),
        )
        if (state.settings.includeSampleData) {
          Spacer(modifier = Modifier.width(8.dp))
          Surface(
            color = MediumAmberSoft,
            shape = CircleShape,
            border = BorderStroke(1.dp, MediumAmberBorder),
            modifier = Modifier.testTag("sample_data_label"),
          ) {
            Text(
              text = "Simulated sample data",
              style = MaterialTheme.typography.labelSmall,
              color = MediumAmberText,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      WeekdayFilterRow(
        selected = state.selectedWeekdayFilter,
        onSelect = onSelectWeekday,
      )

      Spacer(modifier = Modifier.height(14.dp))

      WaitBarChart(
        stats = state.chartStats,
        bestWindowStart = overallBestStart,
      )

      Spacer(modifier = Modifier.height(10.dp))

      WaitColorLegend()
    }

    CrowdClockCard {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.Info,
          contentDescription = null,
          tint = NavyPrimary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "How the suggestion works",
          style = MaterialTheme.typography.titleMedium,
          color = NavyPrimary,
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text =
          "We average past wait reports for each 5-minute window. We only suggest windows that still leave you enough time to eat, then pick the one with the shortest typical wait.",
        style = MaterialTheme.typography.bodyMedium,
        color = NavyMuted,
      )
    }

    AccuracyCheckCard(comparison = state.modelComparison)

    Spacer(modifier = Modifier.height(8.dp))
  }
}

@Composable
private fun WeekdayFilterRow(
  selected: String,
  onSelect: (String) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    CrowdClockLogic.WEEKDAY_FILTERS.forEach { day ->
      val isSelected = day == selected
      Surface(
        color = if (isSelected) NavyPrimary else CreamSurfaceVariant,
        shape = CircleShape,
        border = BorderStroke(1.dp, if (isSelected) NavyPrimary else WarmOutline),
        modifier =
          Modifier.heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable { onSelect(day) }
            .testTag("filter_chip_$day"),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
          Text(
            text = day,
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) Color.White else NavyPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun WaitBarChart(
  stats: List<WindowStat>,
  bestWindowStart: Int?,
) {
  val maxAvg =
    (stats.mapNotNull { it.avgWait }.maxOrNull() ?: 15.0).coerceAtLeast(15.0)
  val chartBarAreaHeight = 132.dp

  Row(
    modifier = Modifier.fillMaxWidth().testTag("patterns_bar_chart"),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.Bottom,
  ) {
    stats.forEach { stat ->
      val isBest = bestWindowStart != null && stat.window.start == bestWindowStart
      val barColor =
        stat.avgWait?.let { waitLevelColor(CrowdClockLogic.waitLevelOf(it)) } ?: WarmOutline
      val heightFraction =
        if (stat.avgWait != null && stat.avgWait > 0.0) {
          (stat.avgWait / maxAvg).toFloat().coerceIn(0.06f, 1f)
        } else if (stat.avgWait == 0.0) {
          0.04f
        } else {
          0.03f
        }

      Column(
        modifier =
          Modifier.weight(1f)
            .then(
              if (isBest) {
                Modifier.border(
                    width = 2.dp,
                    color = NavyPrimary,
                    shape = RoundedCornerShape(10.dp),
                  )
                  .background(NavyLightContainer.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
              } else {
                Modifier
              }
            )
            .padding(vertical = 6.dp, horizontal = 2.dp)
            .testTag("chart_bar_${stat.window.start}"),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        if (isBest) {
          Surface(
            color = NavyPrimary,
            shape = CircleShape,
            modifier = Modifier.testTag("best_bar_tag"),
          ) {
            Text(
              text = "Best",
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
              color = Color.White,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
        } else {
          Spacer(modifier = Modifier.height(22.dp))
        }

        Box(
          modifier = Modifier.fillMaxWidth().height(chartBarAreaHeight),
          contentAlignment = Alignment.BottomCenter,
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
          ) {
            val valueLabel =
              if (stat.avgWait != null) {
                String.format(Locale.US, "%.1fm", stat.avgWait)
              } else {
                "—"
              }
            Text(
              text = valueLabel,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
              color = NavyPrimary,
              maxLines = 1,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
              modifier =
                Modifier.fillMaxWidth(0.72f)
                  .height((chartBarAreaHeight - 20.dp) * heightFraction)
                  .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                  .background(barColor)
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = stat.window.label,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
          color = if (isBest) NavyPrimary else NavyMuted,
          fontWeight = if (isBest) FontWeight.Bold else FontWeight.Medium,
          maxLines = 1,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
private fun WaitColorLegend() {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    LegendItem(color = QuietGreen, label = "0–4 min")
    LegendItem(color = MediumAmber, label = "5–9 min")
    LegendItem(color = BusyCoral, label = "10+ min")
  }
}

@Composable
private fun LegendItem(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MutedGrey,
    )
  }
}

@Composable
private fun AccuracyCheckCard(comparison: ModelComparisonResult) {
  CrowdClockCard(modifier = Modifier.testTag("accuracy_check_card")) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(
        imageVector = Icons.Rounded.AutoGraph,
        contentDescription = null,
        tint = NavyPrimary,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "Is a smarter model better?",
        style = MaterialTheme.typography.titleMedium,
        color = NavyPrimary,
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    when (comparison) {
      is ModelComparisonResult.Insufficient -> {
        Text(
          text =
            "Not enough real reports yet. Collect at least 20 real reports, including the same weekday on two different weeks, to test this.",
          style = MaterialTheme.typography.bodyMedium,
          color = NavyMuted,
          modifier = Modifier.testTag("accuracy_insufficient_text"),
        )
        Spacer(modifier = Modifier.height(8.dp))
        val suffix =
          if (comparison.realReportCount >= 20 && !comparison.hasRepeatedWeekday) {
            " · Also needs the same weekday on 2+ different dates"
          } else {
            ""
          }
        Text(
          text = "Real reports so far: ${comparison.realReportCount} / 20$suffix",
          style = MaterialTheme.typography.labelMedium,
          color = MutedGrey,
          modifier = Modifier.testTag("accuracy_progress_text"),
        )
      }
      is ModelComparisonResult.Ready -> {
        val base = comparison.baselineMae
        val day = comparison.dayAwareMae
        val baseText =
          if (base != null) {
            "Baseline is off by ${String.format(Locale.US, "%.1f", base)} min on average"
          } else {
            "Baseline has no cross-date predictions yet"
          }
        val dayText =
          if (day != null) {
            "Day-aware is off by ${String.format(Locale.US, "%.1f", day)} min on average"
          } else {
            "Day-aware has no cross-date predictions yet"
          }

        Text(text = baseText, style = MaterialTheme.typography.bodyMedium, color = NavyPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = dayText, style = MaterialTheme.typography.bodyMedium, color = NavyPrimary)

        if (base != null && day != null) {
          Spacer(modifier = Modifier.height(10.dp))
          val diff = abs(base - day)
          val verdict =
            when {
              diff < 0.05 -> "Both models perform about the same so far."
              day < base ->
                "Day-aware is better by ${String.format(Locale.US, "%.1f", diff)} min on average."
              else ->
                "Baseline is better by ${String.format(Locale.US, "%.1f", diff)} min on average."
            }
          Surface(
            color = if (day < base) QuietGreenSoft else NavyLightContainer,
            shape = RoundedCornerShape(10.dp),
          ) {
            Text(
              text = verdict,
              style = MaterialTheme.typography.labelLarge,
              color = if (day < base) QuietGreen else NavyPrimary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
          }
        }
      }
    }
  }
}
