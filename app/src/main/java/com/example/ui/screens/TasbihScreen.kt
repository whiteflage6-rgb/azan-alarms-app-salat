package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun triggerTasbihVibration(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            val vibrator = manager?.defaultVibrator
            vibrator?.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            @Suppress("DEPRECATION")
            vibrator?.vibrate(30)
        }
    } catch (_: Exception) {
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbihScreen(
    tasbihItems: List<String> = emptyList(),
    currentIndex: Int = 0,
    count: Int? = null,
    target: Int? = null,
    onSelectDhikr: (Int) -> Unit = {},
    onIncrement: () -> Unit = {},
    onReset: () -> Unit = {},
    onSetTarget: (Int) -> Unit = {}
) {
    val context = LocalContext.current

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

    val azkarList = remember(tasbihItems) {
        if (tasbihItems.isNotEmpty()) {
            tasbihItems
        } else {
            listOf(
                "سبحان الله",
                "الحمد لله",
                "الله أكبر",
                "لا إله إلا الله",
                "أستغفر الله"
            )
        }
    }
    val targetOptions = remember { listOf(33, 100, 500) }

    var localSelectedIndex by remember { mutableIntStateOf(0) }
    val activeIndex = if (tasbihItems.isNotEmpty()) {
        currentIndex.coerceIn(0, (azkarList.size - 1).coerceAtLeast(0))
    } else {
        localSelectedIndex.coerceIn(0, (azkarList.size - 1).coerceAtLeast(0))
    }
    val selectedDhikr = azkarList.getOrElse(activeIndex) { azkarList.first() }

    var localTargetCount by remember { mutableIntStateOf(33) }
    val activeTargetCount = target ?: localTargetCount

    var localCurrentCount by remember { mutableIntStateOf(0) }
    val activeCurrentCount = count ?: localCurrentCount

    var completedCycles by remember { mutableIntStateOf(0) }
    var totalTodayCount by remember { mutableIntStateOf(0) }
    var vibrationEnabled by remember { mutableStateOf(true) }

    val progressTarget = if (activeTargetCount > 0) {
        (activeCurrentCount.toFloat() / activeTargetCount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        label = "tasbih_progress"
    )

    fun incrementTasbih() {
        totalTodayCount += 1
        val nextCount = localCurrentCount + 1
        if (nextCount >= activeTargetCount) {
            localCurrentCount = 0
            completedCycles += 1
        } else {
            localCurrentCount = nextCount
        }
        if (vibrationEnabled) {
            triggerTasbihVibration(context)
        }
        onIncrement()
    }

    fun cycleTarget() {
        val currentIdx = targetOptions.indexOf(activeTargetCount)
        val nextIndex = if (currentIdx == -1) 0 else (currentIdx + 1) % targetOptions.size
        val nextTarget = targetOptions[nextIndex]
        localTargetCount = nextTarget
        if (localCurrentCount >= nextTarget) {
            localCurrentCount = 0
        }
        onSetTarget(nextTarget)
    }

    fun resetCounter() {
        localCurrentCount = 0
        completedCycles = 0
        onReset()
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
                                text = "السبحة الإلكترونية",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = "تسبيح وذكر • عداد رقمي",
                                style = MaterialTheme.typography.bodySmall,
                                color = textSecondary
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "اختر الذكر:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(azkarList) { index, dhikr ->
                            val isSelected = index == activeIndex
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    localSelectedIndex = index
                                    localCurrentCount = 0
                                    onSelectDhikr(index)
                                },
                                label = {
                                    Text(
                                        text = dhikr,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = cardSurface,
                                    labelColor = textPrimary,
                                    selectedContainerColor = accentGreen,
                                    selectedLabelColor = Color.White
                                ),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) accentGreen else borderLight
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(250.dp)
                        .clip(CircleShape)
                        .background(cardSurface)
                        .clickable { incrementTasbih() },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                        val strokeWidth = 14.dp.toPx()
                        drawArc(
                            color = softGreenTint,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = warmGold,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = selectedDhikr,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryGreen
                        )
                        Text(
                            text = activeCurrentCount.toString(),
                            fontSize = 48.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = warmGold
                        )
                        Text(
                            text = "الهدف: $activeTargetCount / الدورة: ${completedCycles + 1}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = textPrimary
                        )
                        Text(
                            text = "اضغط للتسبيح",
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { resetCounter() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = softGoldTint,
                            contentColor = warmGold
                        ),
                        border = BorderStroke(1.dp, warmGold.copy(alpha = 0.35f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(text = "إعادة ضبط", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { vibrationEnabled = !vibrationEnabled },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (vibrationEnabled) softGreenTint else cardSurface,
                            contentColor = if (vibrationEnabled) primaryGreen else textSecondary
                        ),
                        border = BorderStroke(1.dp, borderLight)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Vibration,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = if (vibrationEnabled) "الاهتزاز: مفعل" else "الاهتزاز: متوقف",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = { cycleTarget() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = softGreenTint,
                            contentColor = primaryGreen
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(text = "الهدف: $activeTargetCount", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardSurface),
                    border = BorderStroke(1.dp, borderLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "إحصائيات الجلسة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "إجمالي التسبيحات: $totalTodayCount",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = primaryGreen
                            )
                            Text(
                                text = "الدورات المكتملة: $completedCycles",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = warmGold
                            )
                        }
                    }
                }
            }
        }
    }
}
