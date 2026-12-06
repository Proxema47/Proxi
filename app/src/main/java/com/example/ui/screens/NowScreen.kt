package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import com.example.data.CrowdClockLogic
import com.example.data.RecommendationStatus
import com.example.data.TodaysWaitResult
import com.example.data.WaitLevel
import com.example.ui.CrowdClockUiState
import com.example.ui.components.CrowdClockCard
import com.example.ui.components.CrowdClockHeader
import com.example.ui.components.waitLevelBorder
import com.example.ui.components.waitLevelColor
import com.example.ui.components.waitLevelSoftContainer
import com.example.ui.components.waitLevelTextColor
import com.example.ui.theme.CreamSurfaceVariant
import com.example.ui.theme.MediumAmberBorder
import com.example.ui.theme.MediumAmberSoft
import com.example.ui.theme.MediumAmberText
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.NavyMuted
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.QuietGreen
import com.example.ui.theme.QuietGreenBorder
import com.example.ui.theme.QuietGreenSoft
import kotlin.math.roundToInt

@Composable
fun NowScreen(
  state: CrowdClockUiState,
  onSubmitWaitReport: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    CrowdClockHeader(
      demoMode = state.settings.demoMode,
      statusText = state.statusText,
    )

    RecommendationHeroCard(state = state)

    TodaysWaitCard(todaysWait = state.todaysWait)

    OneTapReportCard(
      state = state,
      onSubmitWaitReport = onSubmitWaitReport,
    )

    Spacer(modifier = Modifier.height(8.dp))
  }
}

@Composable
private fun RecommendationHeroCard(state: CrowdClockUiState) {
  val rec = state.recommendation
  val borderColor =
    if (rec.status == RecommendationStatus.GO_NOW) QuietGreenBorder else NavyPrimary.copy(alpha = 0.16f)

  CrowdClockCard(
    borderColor = borderColor,
    modifier = Modifier.testTag("recommendation_hero_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.Restaurant,
          contentDescription = null,
          tint = NavyPrimary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Best time to go",
          style = MaterialTheme.typography.titleMedium,
          color = NavyMuted,
        )
      }

      when (rec.status) {
        RecommendationStatus.GO_NOW -> {
          Surface(
            color = QuietGreen,
            shape = CircleShape,
            modifier = Modifier.testTag("go_now_badge"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = "Go now",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
        RecommendationStatus.WAIT -> {
          val waitMore = rec.waitMoreMinutes ?: 0
          Surface(
            color = MediumAmberSoft,
            shape = CircleShape,
            border = BorderStroke(1.dp, MediumAmberBorder),
            modifier = Modifier.testTag("wait_badge"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.HourglassTop,
                contentDescription = null,
                tint = MediumAmberText,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Wait about $waitMore more min",
                style = MaterialTheme.typography.labelMedium,
                color = MediumAmberText,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
        else -> Unit
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    when (rec.status) {
      RecommendationStatus.GO_NOW,
      RecommendationStatus.WAIT -> {
        val window = rec.recommendedWindow!!
        val startClock =
          CrowdClockLogic.formatClockTime(
            state.settings.bellHour,
            state.settings.bellMinute,
            window.window.start,
          )
        val endClock =
          CrowdClockLogic.formatClockTime(
            state.settings.bellHour,
            state.settings.bellMinute,
            window.window.end,
          )

        Text(
          text = "${window.window.label} min into lunch ($startClock–$endClock)",
          style = MaterialTheme.typography.headlineMedium,
          color = NavyPrimary,
          modifier = Modifier.testTag("recommendation_main_text"),
        )

        Spacer(modifier = Modifier.height(8.dp))

        val recAvg = (window.avgWait ?: 0.0).roundToInt()
        val atBellAvg = rec.atBellAvgWait?.roundToInt()
        val subText =
          if (atBellAvg != null) {
            "Usually about $recAvg min wait, vs about $atBellAvg min right at the bell."
          } else {
            "Usually about $recAvg min wait."
          }
        Text(
          text = subText,
          style = MaterialTheme.typography.bodyLarge,
          color = NavyMuted,
          modifier = Modifier.testTag("recommendation_sub_text"),
        )
      }
      RecommendationStatus.PASSED -> {
        Text(
          text = "Today's quiet window has passed.",
          style = MaterialTheme.typography.headlineSmall,
          color = NavyPrimary,
          modifier = Modifier.testTag("recommendation_main_text"),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "No remaining 5-minute windows leave enough time to finish eating before the break ends.",
          style = MaterialTheme.typography.bodyMedium,
          color = NavyMuted,
        )
      }
      RecommendationStatus.NO_DATA -> {
        Text(
          text = "Not enough data yet",
          style = MaterialTheme.typography.headlineSmall,
          color = NavyPrimary,
          modifier = Modifier.testTag("recommendation_main_text"),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Collect at least 3 wait reports in an eligible window, or turn sample data back on in About.",
          style = MaterialTheme.typography.bodyMedium,
          color = NavyMuted,
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    val breakWord = if (rec.breakCount == 1) "break" else "breaks"
    val footnote =
      buildString {
        append("Based on ${rec.totalReports} reports from ${rec.breakCount} lunch $breakWord.")
        if (rec.includesSampleData) {
          append(" Includes simulated sample data.")
        }
      }
    Text(
      text = footnote,
      style = MaterialTheme.typography.bodySmall,
      color = MutedGrey,
      modifier = Modifier.testTag("recommendation_footnote"),
    )
  }
}

@Composable
private fun TodaysWaitCard(todaysWait: TodaysWaitResult) {
  when (todaysWait) {
    is TodaysWaitResult.Insufficient -> {
      CrowdClockCard(modifier = Modifier.testTag("todays_wait_card")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.AccessTime,
            contentDescription = null,
            tint = NavyMuted,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Today's wait",
            style = MaterialTheme.typography.titleMedium,
            color = NavyPrimary,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Not enough reports yet to estimate today's wait.",
          style = MaterialTheme.typography.bodyMedium,
          color = NavyMuted,
          modifier = Modifier.testTag("todays_wait_text"),
        )
      }
    }
    is TodaysWaitResult.Ready -> {
      val accent = waitLevelColor(todaysWait.waitLevel)
      val textAccent = waitLevelTextColor(todaysWait.waitLevel)
      val softBg = waitLevelSoftContainer(todaysWait.waitLevel)
      val border = waitLevelBorder(todaysWait.waitLevel)
      CrowdClockCard(
        borderColor = border,
        modifier = Modifier.testTag("todays_wait_card"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(accent))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Today's wait",
              style = MaterialTheme.typography.titleMedium,
              color = NavyPrimary,
            )
          }
          Surface(color = softBg, shape = CircleShape) {
            Text(
              text =
                when (todaysWait.waitLevel) {
                  WaitLevel.QUIET -> "Quiet"
                  WaitLevel.MEDIUM -> "Medium"
                  WaitLevel.BUSY -> "Busy"
                },
              style = MaterialTheme.typography.labelMedium,
              color = textAccent,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Right now: about ${todaysWait.medianMinutes} min wait (from ${todaysWait.reportCount} reports)",
          style = MaterialTheme.typography.titleMedium,
          color = textAccent,
          modifier = Modifier.testTag("todays_wait_text"),
        )
      }
    }
  }
}

@Composable
private fun OneTapReportCard(
  state: CrowdClockUiState,
  onSubmitWaitReport: (Int) -> Unit,
) {
  val options = CrowdClockLogic.REPORT_BUTTON_OPTIONS
  val firstRow = options.take(3)
  val secondRow = options.drop(3)

  CrowdClockCard(modifier = Modifier.testTag("report_card")) {
    Text(
      text = "Just got your food? How long did you wait?",
      style = MaterialTheme.typography.titleMedium,
      color = NavyPrimary,
    )

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      firstRow.forEach { (label, minutes) ->
        WaitOptionButton(
          label = label,
          waitMinutes = minutes,
          enabled = state.canReport,
          onClick = { onSubmitWaitReport(minutes) },
          modifier = Modifier.weight(1f),
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      secondRow.forEach { (label, minutes) ->
        WaitOptionButton(
          label = label,
          waitMinutes = minutes,
          enabled = state.canReport,
          onClick = { onSubmitWaitReport(minutes) },
          modifier = Modifier.weight(1f),
        )
      }
    }

    if (!state.canReport) {
      Spacer(modifier = Modifier.height(10.dp))
      val blockedMessage =
        if (!state.settings.demoMode && !state.isDuringLunch) {
          "Reporting opens when the lunch bell rings."
        } else {
          "You can report again in ${state.cooldownRemainingMinutes} min."
        }
      Surface(
        color = CreamSurfaceVariant,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = blockedMessage,
          style = MaterialTheme.typography.bodySmall,
          color = NavyMuted,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp).testTag("report_blocked_note"),
        )
      }
    }
  }
}

@Composable
private fun WaitOptionButton(
  label: String,
  waitMinutes: Int,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dotColor = waitLevelColor(CrowdClockLogic.waitLevelOf(waitMinutes.toDouble()))
  Button(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(12.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = NavyPrimary,
        contentColor = Color.White,
        disabledContainerColor = NavyPrimary.copy(alpha = 0.25f),
        disabledContentColor = Color.White.copy(alpha = 0.75f),
      ),
    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
    modifier = modifier.heightIn(min = 52.dp).testTag("report_btn_$waitMinutes"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Box(
        modifier =
          Modifier.size(8.dp)
            .clip(CircleShape)
            .background(if (enabled) dotColor else dotColor.copy(alpha = 0.4f))
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
      )
    }
  }
}
