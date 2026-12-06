package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Schedule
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
import com.example.data.WaitLevel
import com.example.ui.theme.BusyCoral
import com.example.ui.theme.BusyCoralBorder
import com.example.ui.theme.BusyCoralSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.MediumAmber
import com.example.ui.theme.MediumAmberBorder
import com.example.ui.theme.MediumAmberSoft
import com.example.ui.theme.MediumAmberText
import com.example.ui.theme.NavyLightContainer
import com.example.ui.theme.NavyMuted
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.QuietGreen
import com.example.ui.theme.QuietGreenBorder
import com.example.ui.theme.QuietGreenSoft
import com.example.ui.theme.WarmOutline

fun waitLevelColor(level: WaitLevel): Color =
  when (level) {
    WaitLevel.QUIET -> QuietGreen
    WaitLevel.MEDIUM -> MediumAmber
    WaitLevel.BUSY -> BusyCoral
  }

fun waitLevelTextColor(level: WaitLevel): Color =
  when (level) {
    WaitLevel.QUIET -> QuietGreen
    WaitLevel.MEDIUM -> MediumAmberText
    WaitLevel.BUSY -> BusyCoral
  }

fun waitLevelSoftContainer(level: WaitLevel): Color =
  when (level) {
    WaitLevel.QUIET -> QuietGreenSoft
    WaitLevel.MEDIUM -> MediumAmberSoft
    WaitLevel.BUSY -> BusyCoralSoft
  }

fun waitLevelBorder(level: WaitLevel): Color =
  when (level) {
    WaitLevel.QUIET -> QuietGreenBorder
    WaitLevel.MEDIUM -> MediumAmberBorder
    WaitLevel.BUSY -> BusyCoralBorder
  }

@Composable
fun CrowdClockHeader(
  demoMode: Boolean,
  statusText: String? = null,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier =
            Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(NavyPrimary),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = "CrowdClock icon",
            tint = Color.White,
            modifier = Modifier.size(20.dp),
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = "CrowdClock",
          style = MaterialTheme.typography.headlineMedium,
          color = NavyPrimary,
        )
      }

      if (demoMode) {
        Surface(
          color = MediumAmberSoft,
          shape = CircleShape,
          border = BorderStroke(1.dp, MediumAmberBorder),
          modifier = Modifier.testTag("demo_mode_pill"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(MediumAmber))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Demo mode",
              style = MaterialTheme.typography.labelMedium,
              color = MediumAmberText,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
    }

    if (statusText != null) {
      Spacer(modifier = Modifier.padding(top = 6.dp))
      Surface(
        color = NavyLightContainer.copy(alpha = 0.65f),
        shape = RoundedCornerShape(10.dp),
      ) {
        Text(
          text = statusText,
          style = MaterialTheme.typography.labelLarge,
          color = NavyPrimary,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp).testTag("lunch_status_line"),
        )
      }
    } else {
      Text(
        text = "Know when to go, not just how long the line is.",
        style = MaterialTheme.typography.bodySmall,
        color = NavyMuted,
        modifier = Modifier.padding(top = 4.dp),
      )
    }
  }
}

@Composable
fun CrowdClockCard(
  modifier: Modifier = Modifier,
  borderColor: Color = WarmOutline,
  content: @Composable ColumnScope.() -> Unit,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = CardWhite,
    shadowElevation = 2.dp,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      content = content,
    )
  }
}
