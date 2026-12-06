package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppTab
import com.example.ui.CrowdClockUiState
import com.example.ui.CrowdClockViewModel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.NowScreen
import com.example.ui.screens.PatternsScreen
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CrowdClockTheme
import com.example.ui.theme.NavyLightContainer
import com.example.ui.theme.NavyMuted
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.QuietGreenSoft

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      CrowdClockTheme {
        CrowdClockApp()
      }
    }
  }
}

@Composable
fun CrowdClockApp(viewModel: CrowdClockViewModel = viewModel()) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  val csvSaverLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
      if (uri != null) {
        try {
          val csv = viewModel.buildCsvPayload()
          context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(csv.toByteArray(Charsets.UTF_8))
          }
          viewModel.showFeedback("CSV exported!")
        } catch (_: Exception) {
          viewModel.showFeedback("Could not export CSV.")
        }
      }
    }

  if (state.selectedTab != AppTab.NOW) {
    BackHandler { viewModel.selectTab(AppTab.NOW) }
  }

  Scaffold(
    containerColor = CreamBackground,
    contentWindowInsets = WindowInsets.safeDrawing,
    bottomBar = {
      NavigationBar(
        containerColor = CardWhite,
        tonalElevation = 4.dp,
        modifier = Modifier.testTag("bottom_nav_bar"),
      ) {
        AppTab.entries.forEach { tab ->
          val selected = state.selectedTab == tab
          val icon =
            when (tab) {
              AppTab.NOW -> if (selected) Icons.Rounded.Schedule else Icons.Outlined.Schedule
              AppTab.PATTERNS -> if (selected) Icons.Rounded.BarChart else Icons.Outlined.BarChart
              AppTab.ABOUT -> if (selected) Icons.Rounded.Info else Icons.Outlined.Info
            }
          NavigationBarItem(
            selected = selected,
            onClick = { viewModel.selectTab(tab) },
            icon = { Icon(imageVector = icon, contentDescription = tab.label) },
            label = { Text(text = tab.label, style = MaterialTheme.typography.labelMedium) },
            colors =
              NavigationBarItemDefaults.colors(
                selectedIconColor = NavyPrimary,
                selectedTextColor = NavyPrimary,
                indicatorColor = NavyLightContainer,
                unselectedIconColor = NavyMuted,
                unselectedTextColor = NavyMuted,
              ),
            modifier = Modifier.testTag("tab_${tab.name.lowercase()}"),
          )
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(CreamBackground)
          .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier.fillMaxSize().widthIn(max = 480.dp),
      ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
          when (state.selectedTab) {
            AppTab.NOW ->
              NowScreen(
                state = state,
                onSubmitWaitReport = viewModel::submitWaitReport,
              )
            AppTab.PATTERNS ->
              PatternsScreen(
                state = state,
                onSelectWeekday = viewModel::selectWeekdayFilter,
              )
            AppTab.ABOUT ->
              AboutScreen(
                state = state,
                onBellTimeChanged = viewModel::updateBellTime,
                onBreakLengthChanged = viewModel::updateBreakLength,
                onMinutesNeededToEatChanged = viewModel::updateMinutesNeededToEat,
                onDemoModeChanged = viewModel::setDemoMode,
                onDemoMinutesChanged = viewModel::setDemoMinutes,
                onIncludeSampleDataChanged = viewModel::setIncludeSampleData,
                onDownloadCsvClick = { csvSaverLauncher.launch("crowdclock_reports.csv") },
                onClearReportsConfirmed = viewModel::clearRealReports,
              )
          }
        }
      }

      UndoAndFeedbackOverlay(
        state = state,
        onUndo = viewModel::undoLastReport,
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .widthIn(max = 480.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
      )
    }
  }
}

@Composable
private fun UndoAndFeedbackOverlay(
  state: CrowdClockUiState,
  onUndo: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    AnimatedVisibility(
      visible = state.pendingUndo != null,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Surface(
        color = NavyPrimary,
        shape = RoundedCornerShape(14.dp),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth().testTag("undo_toast"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Thanks! Your report helps everyone.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            modifier = Modifier.weight(1f),
          )
          TextButton(
            onClick = onUndo,
            modifier = Modifier.testTag("undo_button"),
          ) {
            Text(
              text = "Undo",
              style = MaterialTheme.typography.labelLarge,
              color = QuietGreenSoft,
            )
          }
        }
      }
    }

    AnimatedVisibility(
      visible = state.statusFeedbackMessage != null && state.pendingUndo == null,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Surface(
        color = NavyPrimary,
        shape = RoundedCornerShape(14.dp),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = state.statusFeedbackMessage.orEmpty(),
          style = MaterialTheme.typography.bodyMedium,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
      }
    }
  }
}
