package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ReminderItem(
    val id: String,
    val title: String,
    val time: String,
    val frequency: String = "يومي",
    val isEnabled: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    hijriDateText: String = "29 جمادى الآخرة 1448 هـ",
    externalReminders: List<ReminderItem> = emptyList(),
    onToggleExternalReminder: (String) -> Unit = {},
    onAddReminderClick: () -> Unit = {}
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

    val defaultReminders = remember {
        listOf(
            ReminderItem("morning_azkar", "أذكار الصباح", "06:00", isEnabled = true),
            ReminderItem("evening_azkar", "أذكار المساء", "17:00", isEnabled = true),
            ReminderItem("surah_mulk", "قراءة سورة الملك", "21:00", isEnabled = false),
            ReminderItem("qiyam_layl", "قيام الليل", "03:00", isEnabled = false),
            ReminderItem("istighfar_tahajjud", "الاستغفار والتهجد", "04:30", isEnabled = false)
        )
    }

    val reminders = remember { mutableStateListOf<ReminderItem>() }

    LaunchedEffect(externalReminders) {
        reminders.clear()
        if (externalReminders.isNotEmpty()) {
            reminders.addAll(externalReminders)
        } else {
            reminders.addAll(defaultReminders)
        }
    }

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
                            shape = RoundedCornerShape(50.dp),
                            color = softGreenTint,
                            border = BorderStroke(1.dp, borderLight)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Stars,
                                    contentDescription = null,
                                    tint = accentGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "الوضع العادي",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryGreen
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = CircleShape,
                            color = softGreenTint,
                            border = BorderStroke(1.dp, borderLight)
                        ) {
                            IconButton(onClick = {}) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "الإعدادات",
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "المنبهات والأذكار المقترحة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )

                        Button(
                            onClick = onAddReminderClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "إضافة منبه",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = softGoldTint),
                        border = BorderStroke(1.dp, warmGold.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = warmGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "منبهات مقترحة غير مفعلة افتراضياً. يمكنك تفعيل ما تحب أو إضافة منبهات مخصصة لوردك اليومي.",
                                fontSize = 12.sp,
                                color = textSecondary,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                itemsIndexed(reminders, key = { _, item -> item.id }) { index, item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = cardSurface),
                        border = BorderStroke(1.dp, if (item.isEnabled) accentGreen.copy(alpha = 0.3f) else borderLight),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (item.isEnabled) softGreenTint else Color(0xFFF1F4F2),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (index in reminders.indices) {
                                                reminders.removeAt(index)
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "حذف المنبه",
                                            tint = if (item.isEnabled) primaryGreen else textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Switch(
                                    checked = item.isEnabled,
                                    onCheckedChange = { isChecked ->
                                        if (index in reminders.indices) {
                                            reminders[index] = item.copy(isEnabled = isChecked)
                                        }
                                        onToggleExternalReminder(item.id)
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = accentGreen,
                                        uncheckedThumbColor = Color(0xFFB0BEC5),
                                        uncheckedTrackColor = Color(0xFFECEFF1)
                                    )
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = item.title,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textPrimary
                                    )
                                    Text(
                                        text = "${item.time} • ${item.frequency}",
                                        fontSize = 12.sp,
                                        color = textSecondary
                                    )
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = if (item.isEnabled) softGoldTint else Color(0xFFF5F7F6),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (item.isEnabled) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                            contentDescription = null,
                                            tint = if (item.isEnabled) warmGold else textSecondary.copy(alpha = 0.6f),
                                            modifier = Modifier.size(22.dp)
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
}
