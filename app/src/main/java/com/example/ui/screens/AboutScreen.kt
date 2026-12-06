package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CrowdClockLogic
import com.example.ui.CrowdClockUiState
import com.example.ui.components.CrowdClockCard
import com.example.ui.components.CrowdClockHeader
import com.example.ui.theme.BusyCoral
import com.example.ui.theme.BusyCoralBorder
import com.example.ui.theme.BusyCoralSoft
import com.example.ui.theme.CreamSurfaceVariant
import com.example.ui.theme.MediumAmber
import com.example.ui.theme.NavyMuted
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.QuietGreen
import com.example.ui.theme.WarmOutline

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
  state: CrowdClockUiState,
  onBellTimeChanged: (Int, Int) -> Unit,
  onBreakLengthChanged: (Int) -> Unit,
  onMinutesNeededToEatChanged: (Int) -> Unit,
  onDemoModeChanged: (Boolean) -> Unit,
  onDemoMinutesChanged: (Int) -> Unit,
  onIncludeSampleDataChanged: (Boolean) -> Unit,
  onDownloadCsvClick: () -> Unit,
  onClearReportsConfirmed: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showBellTimeDialog by remember { mutableStateOf(false) }
  var showClearConfirmDialog by remember { mutableStateOf(false) }
  val settings = state.settings

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    CrowdClockHeader(demoMode = settings.demoMode)

    CrowdClockCard {
      Text(
        text = "What CrowdClock is",
        style = MaterialTheme.typography.titleMedium,
        color = NavyPrimary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text =
          "When the lunch bell rings, everyone gets the same signal: go now. That's how a short break turns into a long queue. CrowdClock learns from students' one-tap wait reports and suggests a quieter time to visit the canteen.",
        style = MaterialTheme.typography.bodyMedium,
        color = NavyPrimary,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text =
          "Know when to go, not just how long the line is. Reports are grouped into 5-minute windows so you can pick the shortest line that still leaves time to eat.",
        style = MaterialTheme.typography.bodySmall,
        color = NavyMuted,
      )
    }

    CrowdClockCard {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.Lock,
          contentDescription = null,
          tint = QuietGreen,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Privacy",
          style = MaterialTheme.typography.titleMedium,
          color = NavyPrimary,
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text =
          "No names, no accounts, no GPS, no cameras. Reports are anonymous and stored on this device.",
        style = MaterialTheme.typography.bodyMedium,
        color = NavyMuted,
      )
    }

    CrowdClockCard(modifier = Modifier.testTag("settings_card")) {
      Text(
        text = "Settings",
        style = MaterialTheme.typography.titleMedium,
        color = NavyPrimary,
      )
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { showBellTimeDialog = true }
            .padding(vertical = 6.dp)
            .testTag("bell_time_row"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "Lunch bell time",
            style = MaterialTheme.typography.bodyLarge,
            color = NavyPrimary,
          )
          Text(
            text = "Tap to adjust when your break starts",
            style = MaterialTheme.typography.bodySmall,
            color = NavyMuted,
          )
        }
        Surface(
          color = CreamSurfaceVariant,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, WarmOutline),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Schedule,
              contentDescription = null,
              tint = NavyPrimary,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = CrowdClockLogic.formatClockTime(settings.bellHour, settings.bellMinute),
              style = MaterialTheme.typography.labelLarge,
              color = NavyPrimary,
            )
          }
        }
      }

      HorizontalDivider(color = WarmOutline, modifier = Modifier.padding(vertical = 8.dp))

      StepperSettingRow(
        title = "Break length",
        valueText = "${settings.breakLengthMinutes} min",
        canDecrease = settings.breakLengthMinutes > 20,
        canIncrease = settings.breakLengthMinutes < 60,
        onDecrease = { onBreakLengthChanged(settings.breakLengthMinutes - 5) },
        onIncrease = { onBreakLengthChanged(settings.breakLengthMinutes + 5) },
        testTagPrefix = "break_length",
      )

      HorizontalDivider(color = WarmOutline, modifier = Modifier.padding(vertical = 8.dp))

      StepperSettingRow(
        title = "Minutes I need to eat",
        valueText = "${settings.minutesNeededToEat} min",
        canDecrease = settings.minutesNeededToEat > 5,
        canIncrease = settings.minutesNeededToEat < settings.breakLengthMinutes - 5,
        onDecrease = { onMinutesNeededToEatChanged(settings.minutesNeededToEat - 5) },
        onIncrease = { onMinutesNeededToEatChanged(settings.minutesNeededToEat + 5) },
        testTagPrefix = "eat_minutes",
      )

      HorizontalDivider(color = WarmOutline, modifier = Modifier.padding(vertical = 8.dp))

      Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Demo mode",
            style = MaterialTheme.typography.bodyLarge,
            color = NavyPrimary,
          )
          Text(
            text = "Simulate any minute of the lunch break",
            style = MaterialTheme.typography.bodySmall,
            color = NavyMuted,
          )
        }
        Switch(
          checked = settings.demoMode,
          onCheckedChange = onDemoModeChanged,
          colors =
            SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = MediumAmber,
            ),
          modifier = Modifier.testTag("demo_mode_switch"),
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = "Pretend it's ${settings.demoMinutes} minutes into lunch",
        style = MaterialTheme.typography.labelLarge,
        color = if (settings.demoMode) NavyPrimary else NavyMuted,
      )
      Slider(
        value = settings.demoMinutes.toFloat(),
        onValueChange = { onDemoMinutesChanged(it.toInt()) },
        enabled = settings.demoMode,
        valueRange = 0f..settings.breakLengthMinutes.toFloat(),
        steps = (settings.breakLengthMinutes - 1).coerceAtLeast(0),
        colors =
          SliderDefaults.colors(
            thumbColor = NavyPrimary,
            activeTrackColor = NavyPrimary,
            inactiveTrackColor = WarmOutline,
          ),
        modifier = Modifier.fillMaxWidth().testTag("demo_minutes_slider"),
      )
    }

    CrowdClockCard(modifier = Modifier.testTag("data_card")) {
      Text(
        text = "Data",
        style = MaterialTheme.typography.titleMedium,
        color = NavyPrimary,
      )
      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Include simulated sample data",
            style = MaterialTheme.typography.bodyLarge,
            color = NavyPrimary,
          )
          Text(
            text = "5 sample lunch breaks (120 reports)",
            style = MaterialTheme.typography.bodySmall,
            color = NavyMuted,
          )
        }
        Switch(
          checked = settings.includeSampleData,
          onCheckedChange = onIncludeSampleDataChanged,
          colors =
            SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = NavyPrimary,
            ),
          modifier = Modifier.testTag("sample_data_switch"),
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Button(
        onClick = onDownloadCsvClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("download_csv_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Download,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "Download my data as CSV", style = MaterialTheme.typography.labelLarge)
      }

      Spacer(modifier = Modifier.height(8.dp))

      OutlinedButton(
        onClick = { showClearConfirmDialog = true },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BusyCoralBorder),
        colors =
          ButtonDefaults.outlinedButtonColors(
            containerColor = BusyCoralSoft.copy(alpha = 0.5f),
            contentColor = BusyCoral,
          ),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("clear_reports_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.DeleteOutline,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "Clear my reports", style = MaterialTheme.typography.labelLarge)
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
  }

  if (showBellTimeDialog) {
    val pickerState =
      rememberTimePickerState(
        initialHour = settings.bellHour,
        initialMinute = settings.bellMinute,
        is24Hour = true,
      )
    AlertDialog(
      onDismissRequest = { showBellTimeDialog = false },
      title = { Text("Lunch bell time", color = NavyPrimary) },
      text = { TimePicker(state = pickerState) },
      confirmButton = {
        TextButton(
          onClick = {
            onBellTimeChanged(pickerState.hour, pickerState.minute)
            showBellTimeDialog = false
          }
        ) {
          Text("Save", color = NavyPrimary)
        }
      },
      dismissButton = {
        TextButton(onClick = { showBellTimeDialog = false }) { Text("Cancel", color = NavyMuted) }
      },
    )
  }

  if (showClearConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showClearConfirmDialog = false },
      title = { Text("Clear your reports?", color = NavyPrimary) },
      text = {
        Text(
          "This removes all real reports saved on this device. Simulated sample data will be kept.",
          color = NavyMuted,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            onClearReportsConfirmed()
            showClearConfirmDialog = false
          },
          modifier = Modifier.testTag("confirm_clear_reports_button"),
        ) {
          Text("Clear reports", color = BusyCoral)
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearConfirmDialog = false }) { Text("Cancel", color = NavyMuted) }
      },
    )
  }
}

@Composable
private fun StepperSettingRow(
  title: String,
  valueText: String,
  canDecrease: Boolean,
  canIncrease: Boolean,
  onDecrease: () -> Unit,
  onIncrease: () -> Unit,
  testTagPrefix: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.bodyLarge,
      color = NavyPrimary,
      modifier = Modifier.weight(1f),
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(
        onClick = onDecrease,
        enabled = canDecrease,
        modifier = Modifier.size(48.dp).testTag("${testTagPrefix}_decrease"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Remove,
          contentDescription = "Decrease $title",
          tint = if (canDecrease) NavyPrimary else NavyMuted.copy(alpha = 0.4f),
        )
      }
      Text(
        text = valueText,
        style = MaterialTheme.typography.titleSmall,
        color = NavyPrimary,
        modifier = Modifier.padding(horizontal = 4.dp),
      )
      IconButton(
        onClick = onIncrease,
        enabled = canIncrease,
        modifier = Modifier.size(48.dp).testTag("${testTagPrefix}_increase"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = "Increase $title",
          tint = if (canIncrease) NavyPrimary else NavyMuted.copy(alpha = 0.4f),
        )
      }
    }
  }
}
