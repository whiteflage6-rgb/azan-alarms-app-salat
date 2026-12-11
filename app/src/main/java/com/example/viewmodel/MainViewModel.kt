package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.example.ui.screens.FastingScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.TasbihScreen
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

  val lightBackground = Color(0xFFF6F9F7)
  val navBarSurface = Color(0xFFFFFFFF)
  val softGreenTint = Color(0xFFE8F5E9)
  val textSecondary = Color(0xFF56685D)

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = lightBackground,
      bottomBar = {
        NavigationBar(
          containerColor = navBarSurface,
          contentColor = MaterialTheme.colorScheme.primary
        ) {
          NavigationBarItem(
            selected = selectedTab == 0,
            onClick = { viewModel.setTab(0) },
            icon = { Icon(Icons.Default.Home, contentDescription = "أوقات الصلاة") },
            label = {
              Text(
                text = "أوقات الصلاة",
                fontSize = 11.sp,
                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
              )
            },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = IslamicGreen,
              selectedTextColor = IslamicGreen,
              indicatorColor = softGreenTint,
              unselectedIconColor = textSecondary,
              unselectedTextColor = textSecondary
            )
          )
          NavigationBarItem(
            selected = selectedTab == 1,
            onClick = { viewModel.setTab(1) },
            icon = { Icon(Icons.Default.Repeat, contentDescription = "التسبيح") },
            label = {
              Text(
                text = "التسبيح",
                fontSize = 11.sp,
                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
              )
            },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = IslamicGreen,
              selectedTextColor = IslamicGreen,
              indicatorColor = softGreenTint,
              unselectedIconColor = textSecondary,
              unselectedTextColor = textSecondary
            )
          )
          NavigationBarItem(
            selected = selectedTab == 2,
            onClick = { viewModel.setTab(2) },
            icon = { Icon(Icons.Default.Explore, contentDescription = "القبلة") },
            label = {
              Text(
                text = "القبلة",
                fontSize = 11.sp,
                fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
              )
            },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = IslamicGreen,
              selectedTextColor = IslamicGreen,
              indicatorColor = softGreenTint,
              unselectedIconColor = textSecondary,
              unselectedTextColor = textSecondary
            )
          )
          NavigationBarItem(
            selected = selectedTab == 3,
            onClick = { viewModel.setTab(3) },
            icon = { Icon(Icons.Default.Notifications, contentDescription = "منبهات دينية") },
            label = {
              Text(
                text = "منبهات دينية",
                fontSize = 11.sp,
                fontWeight = if (selectedTab == 3) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
              )
            },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = IslamicGreen,
              selectedTextColor = IslamicGreen,
              indicatorColor = softGreenTint,
              unselectedIconColor = textSecondary,
              unselectedTextColor = textSecondary
            )
          )
          NavigationBarItem(
            selected = selectedTab == 4,
            onClick = { viewModel.setTab(4) },
            icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "الصيام") },
            label = {
              Text(
                text = "الصيام والإمساكية",
                fontSize = 11.sp,
                fontWeight = if (selectedTab == 4) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
              )
            },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = IslamicGreen,
              selectedTextColor = IslamicGreen,
              indicatorColor = softGreenTint,
              unselectedIconColor = textSecondary,
              unselectedTextColor = textSecondary
            )
          )
        }
      }
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
      ) {
        when (selectedTab) {
          0 -> PrayerTimesScreen(
            cityName = "القاهرة، مصر",
            hijriDateText = if (isMasterAlarmEnabled) {
              "29 جمادى الآخرة 1448 هـ • المنبه الرئيسي مفعّل"
            } else {
              "29 جمادى الآخرة 1448 هـ • المنبه الرئيسي متوقف"
            },
            selectedSoundName = selectedAzanSound,
            onSelectSound = { viewModel.setAzanSound(it) },
            onRefreshTimes = { viewModel.syncPrayerTimesWithInternet() }
          )
          1 -> TasbihScreen(
            tasbihItems = viewModel.tasbihList.map { it.toString() },
            currentIndex = currentDhikrIndex,
            count = tasbihCount,
            target = tasbihTarget,
            onSelectDhikr = { viewModel.selectDhikr(it) },
            onIncrement = { viewModel.incrementTasbih() },
            onReset = { viewModel.resetTasbih() },
            onSetTarget = { viewModel.setTasbihTarget(it) }
          )
          2 -> QiblaScreen(
            cityName = "القاهرة، مصر",
            latitude = 30.0444,
            longitude = 31.2357,
            qiblaAngle = qiblaAngle,
            qiblaMode = qiblaMode,
            onSetMode = { viewModel.setQiblaMode(it) },
            onRefreshLocation = { viewModel.setQiblaMode(qiblaMode) }
          )
          3 -> RemindersScreen(
            hijriDateText = "29 جمادى الآخرة 1448 هـ",
            externalReminders = remindersList.map { reminder ->
              ReminderItem(
                id = reminder.id.toString(),
                title = reminder.title,
                time = reminder.time,
                frequency = if (reminder.isSuggested) "مقترح • يومي" else "مخصص • يومي",
                isEnabled = reminder.isEnabled
              )
            },
            onToggleExternalReminder = { idStr ->
              idStr.toIntOrNull()?.let { viewModel.toggleReminder(it) }
            },
            onAddReminderClick = {
              viewModel.addCustomReminder("ورد يومي مخصص", "20:00")
            }
          )
          4 -> FastingScreen(
            hijriDateText = "29 جمادى الآخرة 1448 هـ",
            imsakTime12h = imsakList.firstOrNull()?.imsakTime ?: "05:11 ص",
            iftarTime12h = imsakList.firstOrNull()?.iftarTime ?: "04:55 م",
            externalRecommendations = fastingList.mapIndexed { idx, rec ->
              FastingDayItem(
                id = "rec_$idx",
                title = rec.toString(),
                hijriLabel = "أيام الصيام المستحبة",
                tag = "سنة",
                isFasted = false,
                isHighlighted = idx == 0
              )
            }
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
}
