package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

data class PrayerTimeItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val baseHour24: Int,
    val baseMinute: Int,
    val offsetMinutes: Int = 0,
    val alarmEnabled: Boolean = true,
    val isNext: Boolean = false
)

private fun formatMinutesTo12Hour(totalMinutesInput: Int): String {
    val minutesInDay = 24 * 60
    val normalized = ((totalMinutesInput % minutesInDay) + minutesInDay) % minutesInDay
    val hour24 = normalized / 60
    val minute = normalized % 60
    val period = if (hour24 < 12) "ص" else "م"
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return String.format(Locale.getDefault(), "%02d:%02d %s", hour12, minute, period)
}

private fun formatOffsetLabel(offsetMinutes: Int): String {
    return when {
        offsetMinutes > 0 -> "+$offsetMinutes د"
        offsetMinutes < 0 -> "$offsetMinutes د"
        else -> "0 د"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(
    cityName: String = "القاهرة، مصر",
    hijriDateText: String = "مواقيت اليوم • نظام 12 ساعة",
    selectedSoundName: String = "عبد الباسط عبد الصمد",
    onSelectSound: (String) -> Unit = {},
    onRefreshTimes: () -> Unit = {}
) {
    val lightBackground = Color(0xFFF6F9F7)
    val cardSurface = Color(0xFFFFFFFF)
    val primaryGreen = Color(0xFF1B5E20)
    val accentGreen = Color(0xFF2E7D32)
    val softGreenTint = Color(0xFFE8F5E9)
    val warmGold = Color(0xFFB26A00)
    val softGoldTint = Color(0xFFFFF8E1)
    val textPrimary = Color(0xFF132218)
    val textSecondary = Color(0xFF56685D)
    val borderLight = Color(0xFFDDE8E1)

    var currentSound by remember(selectedSoundName) { mutableStateOf(selectedSoundName) }
    var showSoundSettings by remember { mutableStateOf(false) }
    var isSyncing by remember { mutableStateOf(false) }

    val prayers = remember {
        mutableStateListOf(
            PrayerTimeItem("fajr", "الفجر", "بداية اليوم المبارك", 5, 11, 0, alarmEnabled = true, isNext = true),
            PrayerTimeItem("sunrise", "الشروق (الضحى)", "وقت إشراق الشمس", 6, 39, 0, alarmEnabled = false),
            PrayerTimeItem("dhuhr", "الظهر", "صلاة المنتصف", 11, 47, 0, alarmEnabled = true),
            PrayerTimeItem("asr", "العصر", "الصلاة الوسطى", 14, 37, 0, alarmEnabled = true),
            PrayerTimeItem("maghrib", "المغرب", "وقت الإفطار", 16, 55, 0, alarmEnabled = true),
            PrayerTimeItem("isha", "العشاء", "صلاة الليل", 18, 15, 0, alarmEnabled = true)
        )
    }

    val nextPrayer = prayers.firstOrNull { it.isNext } ?: prayers.first()
    val nextPrayerTotalMinutes = nextPrayer.baseHour24 * 60 + nextPrayer.baseMinute + nextPrayer.offsetMinutes

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = lightBackground,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = lightBackground,
                        titleContentColor = textPrimary
                    ),
                    title = {
                        Column {
                            Text(
                                text = "أوقات الصلاة الشامل",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = hijriDateText,
                                style = MaterialTheme.typography.bodySmall,
                                color = textSecondary
                            )
                        }
                    },
                    actions = {
                        Surface(
                            shape = CircleShape,
                            color = softGreenTint,
                            border = BorderStroke(1.dp, borderLight)
                        ) {
                            IconButton(
                                onClick = {
                                    isSyncing = !isSyncing
                                    onRefreshTimes()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "تحديث المواقيت",
                                    tint = primaryGreen
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = CircleShape,
                            color = softGreenTint,
                            border = BorderStroke(1.dp, borderLight)
                        ) {
                            IconButton(onClick = { showSoundSettings = true }) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "إعدادات صوت الأذان",
                                    tint = primaryGreen
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(primaryGreen, accentGreen)
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50.dp),
                                        color = Color.White.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = "الصلاة القادمة",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = Color(0xFFFFE082),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "$cityName (${if (isSyncing) "محدث" else "متزامن"})",
                                            color = Color.White.copy(alpha = 0.92f),
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        Text(
                                            text = nextPrayer.name,
                                            color = Color.White,
                                            fontSize = 30.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Schedule,
                                                contentDescription = null,
                                                tint = Color(0xFFC8E6C9),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "المؤذن: $currentSound",
                                                color = Color(0xFFE8F5E9),
                                                fontSize = 13.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = Color.White.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = formatMinutesTo12Hour(nextPrayerTotalMinutes),
                                            color = Color(0xFFFFE082),
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        Text(
                            text = "مواقيت الصلاة وتعديل الدقائق",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "يمكنك إضافة أو إنقاص دقائق لكل صلاة حسب رغبتك",
                            style = MaterialTheme.typography.bodySmall,
                            color = textSecondary
                        )
                    }
                }

                itemsIndexed(prayers, key = { _, item -> item.id }) { index, item ->
                    val adjustedTotalMinutes = item.baseHour24 * 60 + item.baseMinute + item.offsetMinutes

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = cardSurface),
                        border = BorderStroke(
                            width = if (item.isNext) 1.5.dp else 1.dp,
                            color = if (item.isNext) accentGreen else borderLight
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (item.alarmEnabled) softGreenTint else Color(0xFFF1F4F2),
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                prayers[index] = item.copy(alarmEnabled = !item.alarmEnabled)
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (item.alarmEnabled) {
                                                    Icons.Default.Notifications
                                                } else {
                                                    Icons.Default.NotificationsOff
                                                },
                                                contentDescription = "تبديل تنبيه ${item.name}",
                                                tint = if (item.alarmEnabled) primaryGreen else textSecondary
                                            )
                                        }
                                    }

                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = item.name,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = textPrimary
                                            )
                                            if (item.isNext) {
                                                Surface(
                                                    shape = RoundedCornerShape(50.dp),
                                                    color = softGoldTint
                                                ) {
                                                    Text(
                                                        text = "القادمة",
                                                        color = warmGold,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = item.subtitle,
                                            fontSize = 12.sp,
                                            color = textSecondary
                                        )
                                    }
                                }

                                Text(
                                    text = formatMinutesTo12Hour(adjustedTotalMinutes),
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (item.isNext) primaryGreen else textPrimary
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(lightBackground, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ضبط الدقائق",
                                    fontSize = 12.sp,
                                    color = textSecondary,
                                    fontWeight = FontWeight.Medium
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = cardSurface,
                                        border = BorderStroke(1.dp, borderLight),
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                prayers[index] = item.copy(offsetMinutes = item.offsetMinutes - 1)
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Remove,
                                                contentDescription = "إنقاص دقيقة",
                                                tint = primaryGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = formatOffsetLabel(item.offsetMinutes),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.offsetMinutes == 0) textSecondary else warmGold
                                    )

                                    Surface(
                                        shape = CircleShape,
                                        color = cardSurface,
                                        border = BorderStroke(1.dp, borderLight),
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                prayers[index] = item.copy(offsetMinutes = item.offsetMinutes + 1)
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "إضافة دقيقة",
                                                tint = primaryGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showSoundSettings) {
            SettingsDialog(
                currentSound = currentSound,
                onSelectSound = { chosen ->
                    currentSound = chosen
                    onSelectSound(chosen)
                },
                onDismiss = { showSoundSettings = false }
            )
        }
    }
}
