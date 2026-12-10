package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.ui.screens.*
import com.example.ui.theme.IslamicGreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: MainViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        MainScreen(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun MainScreen(viewModel: MainViewModel) {
  val selectedTab by viewModel.selectedTab.collectAsState()
  val prayerList by viewModel.prayerList.collectAsState()
  val isMasterAlarmEnabled by viewModel.isMasterAlarmEnabled.collectAsState()
  val selectedAzanSound by viewModel.selectedAzanSound.collectAsState()
  val tasbihCount by viewModel.tasbihCount.collectAsState()
  val tasbihTarget by viewModel.tasbihTarget.collectAsState()
  val currentDhikrIndex by viewModel.currentDhikrIndex.collectAsState()
  val qiblaAngle by viewModel.qiblaAngle.collectAsState()
  val qiblaMode by viewModel.qiblaMode.collectAsState()
  val remindersList by viewModel.remindersList.collectAsState()
  val fastingList by viewModel.fastingRecommendations.collectAsState()
  val imsakList by viewModel.imsakiyyahList.collectAsState()

  var showSettingsDialog by remember { mutableStateOf(false) }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    bottomBar = {
      NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary
      ) {
        NavigationBarItem(
          selected = selectedTab == 0,
          onClick = { viewModel.setTab(0) },
          icon = { Icon(Icons.Default.Home, contentDescription = "أوقات الصلاة") },
          label = { Text("أوقات الصلاة") },
          colors = NavigationBarItemDefaults.colors(selectedIconColor = IslamicGreen)
        )
        NavigationBarItem(
          selected = selectedTab == 1,
          onClick = { viewModel.setTab(1) },
          icon = { Icon(Icons.Default.Repeat, contentDescription = "التسبيح") },
          label = { Text("التسبيح") },
          colors = NavigationBarItemDefaults.colors(selectedIconColor = IslamicGreen)
        )
        NavigationBarItem(
          selected = selectedTab == 2,
          onClick = { viewModel.setTab(2) },
          icon = { Icon(Icons.Default.Explore, contentDescription = "القبلة") },
          label = { Text("القبلة") },
          colors = NavigationBarItemDefaults.colors(selectedIconColor = IslamicGreen)
        )
        NavigationBarItem(
          selected = selectedTab == 3,
          onClick = { viewModel.setTab(3) },
          icon = { Icon(Icons.Default.Notifications, contentDescription = "منبهات دينية") },
          label = { Text("منبهات دينية") },
          colors = NavigationBarItemDefaults.colors(selectedIconColor = IslamicGreen)
        )
        NavigationBarItem(
          selected = selectedTab == 4,
          onClick = { viewModel.setTab(4) },
          icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "الصيام") },
          label = { Text("الصيام والإمساكية") },
          colors = NavigationBarItemDefaults.colors(selectedIconColor = IslamicGreen)
        )
      }
    }
  ) { innerPadding ->
    androidx.compose.foundation.layout.Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      when (selectedTab) {
        0 -> PrayerTimesScreen(
          prayerList = prayerList,
          isMasterAlarmEnabled = isMasterAlarmEnabled,
          onToggleMasterAlarm = { viewModel.toggleMasterAlarm() },
          onTogglePrayerAlarm = { viewModel.togglePrayerNotification(it) },
          onAdjustOffset = { prayerId, delta -> viewModel.adjustPrayerOffset(prayerId, delta) },
          onSyncInternet = { viewModel.syncPrayerTimesWithInternet() },
          onOpenSettings = { showSettingsDialog = true }
        )
        1 -> TasbihScreen(
          tasbihList = viewModel.tasbihList,
          currentIndex = currentDhikrIndex,
          count = tasbihCount,
          target = tasbihTarget,
          onSelectDhikr = { viewModel.selectDhikr(it) },
          onIncrement = { viewModel.incrementTasbih() },
          onReset = { viewModel.resetTasbih() },
          onSetTarget = { viewModel.setTasbihTarget(it) }
        )
        2 -> QiblaScreen(
          qiblaAngle = qiblaAngle,
          qiblaMode = qiblaMode,
          onSetMode = { viewModel.setQiblaMode(it) }
        )
        3 -> RemindersScreen(
          remindersList = remindersList,
          onToggleReminder = { viewModel.toggleReminder(it) },
          onAddReminder = { title, time -> viewModel.addCustomReminder(title, time) }
        )
        4 -> FastingScreen(
          fastingList = fastingList,
          imsakList = imsakList
        )
      }
    }
  }

  if (showSettingsDialog) {
    SettingsDialog(
      currentSound = selectedAzanSound,
      onSelectSound = { viewModel.setAzanSound(it) },
      onDismiss = { showSettingsDialog = false }
    )
  }
}
