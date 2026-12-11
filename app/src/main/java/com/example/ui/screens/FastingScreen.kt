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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.WbTwilight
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import java.util.Locale

data class FastingDayItem(
    val id: String,
    val title: String,
    val hijriLabel: String,
    val tag: String,
    val isFasted: Boolean = false,
    val isHighlighted: Boolean = false
)

data class MonthlyFastingEntry(
    val dayNumber: Int,
    val dayName: String,
    val dateLabel: String,
    val imsakTime12h: String,
    val iftarTime12h: String,
    val isToday: Boolean = false,
    val isFasted: Boolean = false
)

private fun buildCurrentMonthImsakia(
    baseImsak12h: String,
    baseIftar12h: String
): List<MonthlyFastingEntry> {
    val calendar = Calendar.getInstance()
    val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val monthNumber = calendar.get(Calendar.MONTH) + 1
    val yearNumber = calendar.get(Calendar.YEAR)

    val dayCursor = Calendar.getInstance().apply {
        set(Calendar.YEAR, yearNumber)
        set(Calendar.MONTH, calendar.get(Calendar.MONTH))
        set(Calendar.DAY_OF_MONTH, 1)
    }

    val arabicDays = listOf(
        "الأحد",
        "الإثنين",
        "الثلاثاء",
        "الأربعاء",
        "الخميس",
        "الجمعة",
        "السبت"
    )

    return (1..daysInMonth).map { day ->
        dayCursor.set(Calendar.DAY_OF_MONTH, day)
        val dayOfWeekIndex = (dayCursor.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
        val dayName = arabicDays[dayOfWeekIndex]
        val dateLabel = String.format(
            Locale.getDefault(),
            "%02d/%02d/%d",
            day,
            monthNumber,
            yearNumber
        )

        MonthlyFastingEntry(
            dayNumber = day,
            dayName = dayName,
            dateLabel = dateLabel,
            imsakTime12h = baseImsak12h,
            iftarTime12h = baseIftar12h,
            isToday = day == currentDay,
            isFasted = false
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FastingScreen(
    hijriDateText: String = "29 جمادى الآخرة 1448 هـ",
    imsakTime12h: String = "05:11 ص",
    iftarTime12h: String = "04:55 م",
    externalRecommendations: List<FastingDayItem> = emptyList()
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

    val defaultFastingDays = remember {
        listOf(
            FastingDayItem(
                id = "day_1",
                title = "صيام الإثنين القادم",
                hijriLabel = "2 رجب 1448 هـ",
                tag = "سنة الإثنين",
                isFasted = false,
                isHighlighted = true
            ),
            FastingDayItem(
                id = "day_2",
                title = "صيام الخميس القادم",
                hijriLabel = "5 رجب 1448 هـ",
                tag = "سنة الخميس",
                isFasted = false
            ),
            FastingDayItem(
                id = "day_3",
                title = "اليوم الثالث عشر (الأيام البيض)",
                hijriLabel = "13 رجب 1448 هـ",
                tag = "الأيام البيض",
                isFasted = false
            ),
            FastingDayItem(
                id = "day_4",
                title = "اليوم الرابع عشر (الأيام البيض)",
                hijriLabel = "14 رجب 1448 هـ",
                tag = "الأيام البيض",
                isFasted = false
            ),
            FastingDayItem(
                id = "day_5",
                title = "اليوم الخامس عشر (الأيام البيض)",
                hijriLabel = "15 رجب 1448 هـ",
                tag = "الأيام البيض",
                isFasted = false
            )
        )
    }

    val fastingDays = remember { mutableStateListOf<FastingDayItem>() }

    LaunchedEffect(externalRecommendations) {
        fastingDays.clear()
        if (externalRecommendations.isNotEmpty()) {
            fastingDays.addAll(externalRecommendations)
        } else {
            fastingDays.addAll(defaultFastingDays)
        }
    }

    val monthlySchedule = remember(imsakTime12h, iftarTime12h) {
        mutableStateListOf<MonthlyFastingEntry>().apply {
            addAll(buildCurrentMonthImsakia(imsakTime12h, iftarTime12h))
        }
    }

    val fastedCount = fastingDays.count { it.isFasted } + monthlySchedule.count { it.isFasted }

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
                                text = "الصيام والإمساكية",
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
                            color = softGoldTint,
                            border = BorderStroke(1.dp, warmGold.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = warmGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "المسجل: $fastedCount",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = warmGold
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
                                .padding(18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "إمساكية اليوم",
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50.dp),
                                        color = Color.White.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "نظام 12 ساعة",
                                            color = Color(0xFFFFE082),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color.White.copy(alpha = 0.14f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Bedtime,
                                                    contentDescription = null,
                                                    tint = Color(0xFFFFE082),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "الإمساك (الفجر)",
                                                    color = Color(0xFFE8F5E9),
                                                    fontSize = 12.sp
                                                )
                                            }
                                            Text(
                                                text = imsakTime12h,
                                                color = Color.White,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color.White.copy(alpha = 0.14f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.WbTwilight,
                                                    contentDescription = null,
                                                    tint = Color(0xFFFFE082),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "الإفطار (المغرب)",
                                                    color = Color(0xFFE8F5E9),
                                                    fontSize = 12.sp
                                                )
                                            }
                                            Text(
                                                text = iftarTime12h,
                                                color = Color(0xFFFFE082),
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Column(modifier = Modifier.padding(top = 4.dp)) {
                        Text(
                            text = "أيام الصيام المستحبة والقادمة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "اضغط على أيقونة الاختيار لتسجيل أو إلغاء صيام اليوم",
                            style = MaterialTheme.typography.bodySmall,
                            color = textSecondary
                        )
                    }
                }

                itemsIndexed(fastingDays, key = { idx, item -> "${item.id}_$idx" }) { index, item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = cardSurface),
                        border = BorderStroke(
                            width = if (item.isHighlighted) 1.5.dp else 1.dp,
                            color = if (item.isHighlighted) accentGreen else borderLight
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = item.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textPrimary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50.dp),
                                        color = if (item.isFasted) softGreenTint else softGoldTint
                                    ) {
                                        Text(
                                            text = if (item.isFasted) "تم الصيام" else item.tag,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (item.isFasted) primaryGreen else warmGold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = item.hijriLabel,
                                    fontSize = 12.sp,
                                    color = textSecondary
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                shape = CircleShape,
                                color = if (item.isFasted) softGreenTint else Color(0xFFF3F6F4),
                                modifier = Modifier.size(40.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (index in fastingDays.indices) {
                                            fastingDays[index] = item.copy(isFasted = !item.isFasted)
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (item.isFasted) {
                                            Icons.Default.CheckCircle
                                        } else {
                                            Icons.Default.RadioButtonUnchecked
                                        },
                                        contentDescription = "تبديل حالة الصيام",
                                        tint = if (item.isFasted) accentGreen else textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Column(modifier = Modifier.padding(top = 6.dp)) {
                        Text(
                            text = "إمساكية الشهر الحالي",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(
                            text = "مواعيد الإمساك والإفطار لجميع أيام الشهر الحالي بنظام 12 ساعة",
                            style = MaterialTheme.typography.bodySmall,
                            color = textSecondary
                        )
                    }
                }

                itemsIndexed(
                    monthlySchedule,
                    key = { _, entry -> "month_day_${entry.dayNumber}" }
                ) { index, entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (entry.isToday) softGreenTint else cardSurface
                        ),
                        border = BorderStroke(
                            width = if (entry.isToday) 1.5.dp else 1.dp,
                            color = if (entry.isToday) accentGreen else borderLight
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${entry.dayName} • ${entry.dateLabel}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textPrimary
                                    )
                                    if (entry.isToday) {
                                        Surface(
                                            shape = RoundedCornerShape(50.dp),
                                            color = accentGreen
                                        ) {
                                            Text(
                                                text = "اليوم",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "الإمساك: ${entry.imsakTime12h}  |  الإفطار: ${entry.iftarTime12h}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (entry.isToday) primaryGreen else textSecondary
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                shape = CircleShape,
                                color = if (entry.isFasted) softGreenTint else Color(0xFFF3F6F4),
                                modifier = Modifier.size(38.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (index in monthlySchedule.indices) {
                                            monthlySchedule[index] = entry.copy(isFasted = !entry.isFasted)
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (entry.isFasted) {
                                            Icons.Default.CheckCircle
                                        } else {
                                            Icons.Default.RadioButtonUnchecked
                                        },
                                        contentDescription = "تسجيل صيام اليوم",
                                        tint = if (entry.isFasted) accentGreen else textSecondary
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
