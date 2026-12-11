package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private const val KAABA_LAT = 21.422487
private const val KAABA_LON = 39.826206

private fun calculateQiblaBearing(lat: Double, lon: Double): Float {
    val lat1 = Math.toRadians(lat)
    val lon1 = Math.toRadians(lon)
    val lat2 = Math.toRadians(KAABA_LAT)
    val lon2 = Math.toRadians(KAABA_LON)
    val dLon = lon2 - lon1

    val y = sin(dLon) * cos(lat2)
    val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
    val bearing = Math.toDegrees(atan2(y, x))
    return ((bearing % 360.0 + 360.0) % 360.0).toFloat()
}

private fun calculateDistanceKm(lat: Double, lon: Double): Int {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(KAABA_LAT - lat)
    val dLon = Math.toRadians(KAABA_LON - lon)
    val rLat1 = Math.toRadians(lat)
    val rLat2 = Math.toRadians(KAABA_LAT)

    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(rLat1) * cos(rLat2) * sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return (earthRadiusKm * c).toInt()
}

private fun bearingToCardinalArabic(bearing: Float): String {
    val deg = ((bearing % 360f) + 360f) % 360f
    return when {
        deg >= 337.5 || deg < 22.5 -> "شمال"
        deg < 67.5 -> "شمال شرق"
        deg < 112.5 -> "شرق"
        deg < 157.5 -> "جنوب شرق"
        deg < 202.5 -> "جنوب"
        deg < 247.5 -> "جنوب غرب"
        deg < 292.5 -> "غرب"
        else -> "شمال غرب"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaScreen(
    cityName: String = "القاهرة، مصر",
    latitude: Double = 30.0444,
    longitude: Double = 31.2357,
    qiblaAngle: Float? = null,
    qiblaMode: String = "auto",
    onSetMode: (String) -> Unit = {},
    onRefreshLocation: () -> Unit = {}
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

    val qiblaBearing = remember(latitude, longitude, qiblaAngle) {
        qiblaAngle ?: calculateQiblaBearing(latitude, longitude)
    }
    val distanceKm = remember(latitude, longitude) {
        calculateDistanceKm(latitude, longitude)
    }
    val cardinalDirection = remember(qiblaBearing) {
        bearingToCardinalArabic(qiblaBearing)
    }

    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }

    DisposableEffect(context, qiblaMode) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ORIENTATION)

        if (sensorManager == null || rotationSensor == null) {
            sensorAvailable = false
            onDispose { }
        } else {
            val rotationMatrix = FloatArray(9)
            val orientationAngles = FloatArray(3)

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    if (event == null) return
                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                            SensorManager.getOrientation(rotationMatrix, orientationAngles)
                            val azimuthDeg = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                            deviceAzimuth = ((azimuthDeg % 360f) + 360f) % 360f
                        }
                        Sensor.TYPE_ORIENTATION -> {
                            deviceAzimuth = ((event.values[0] % 360f) + 360f) % 360f
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                    sensorAvailable = accuracy != SensorManager.SENSOR_STATUS_UNRELIABLE
                }
            }

            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    val pointerAngle = ((qiblaBearing - deviceAzimuth) % 360f + 360f) % 360f
    val animatedPointerAngle by animateFloatAsState(
        targetValue = pointerAngle,
        label = "qibla_pointer_angle"
    )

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
                                text = "اتجاه القبلة",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = "تحديد اتجاه الكعبة المشرفة • بوصلة رقمية",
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
                                    onSetMode(qiblaMode)
                                    onRefreshLocation()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "تحديث الموقع",
                                    tint = primaryGreen
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = softGreenTint),
                    border = BorderStroke(1.dp, borderLight)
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
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = primaryGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "الموقع الحالي: $cityName • ${if (sensorAvailable) "دقة نشطة" else "وضع تقريبي"}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "أنت على بعد ${String.format(Locale.getDefault(), "%,d", distanceKm)} كم من مكة المكرمة",
                                fontSize = 12.sp,
                                color = textSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "زاوية القبلة:",
                                fontSize = 11.sp,
                                color = textSecondary
                            )
                            Text(
                                text = "${String.format(Locale.getDefault(), "%.1f°", qiblaBearing)}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = primaryGreen
                            )
                            Text(
                                text = cardinalDirection,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = warmGold
                            )
                        }
                    }
                }

                Text(
                    text = "شمال",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = warmGold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "غرب",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textSecondary,
                        modifier = Modifier.padding(end = 8.dp)
                    )

                    Box(
                        modifier = Modifier
                            .size(250.dp)
                            .clip(CircleShape)
                            .background(cardSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val radius = size.minDimension / 2f

                            drawCircle(
                                color = borderLight,
                                radius = radius,
                                center = center,
                                style = Stroke(width = 3.dp.toPx())
                            )
                            drawCircle(
                                color = softGreenTint,
                                radius = radius * 0.84f,
                                center = center,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )

                            for (deg in 0 until 360 step 15) {
                                rotate(degrees = deg.toFloat(), pivot = center) {
                                    val isMajor = deg % 90 == 0
                                    val tickLength = if (isMajor) 12.dp.toPx() else 6.dp.toPx()
                                    drawLine(
                                        color = if (isMajor) warmGold else textSecondary.copy(alpha = 0.45f),
                                        start = Offset(center.x, center.y - radius + 4.dp.toPx()),
                                        end = Offset(center.x, center.y - radius + 4.dp.toPx() + tickLength),
                                        strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.2.dp.toPx()
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .rotate(animatedPointerAngle),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .size(44.dp)
                                    .padding(top = 8.dp)
                            ) {
                                val arrowPath = Path().apply {
                                    moveTo(size.width / 2f, 0f)
                                    lineTo(size.width * 0.85f, size.height * 0.85f)
                                    lineTo(size.width / 2f, size.height * 0.62f)
                                    lineTo(size.width * 0.15f, size.height * 0.85f)
                                    close()
                                }
                                drawPath(path = arrowPath, color = accentGreen)
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Explore,
                                contentDescription = null,
                                tint = warmGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = String.format(Locale.getDefault(), "%.1f°", qiblaBearing),
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = primaryGreen
                            )
                            Text(
                                text = "اتجاه الكعبة المشرفة",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Text(
                                text = "قم بتوجيه الهاتف نحو السهم",
                                fontSize = 11.sp,
                                color = textSecondary
                            )
                        }
                    }

                    Text(
                        text = "شرق",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = warmGold,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Text(
                    text = "جنوب",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textSecondary
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = softGoldTint),
                    border = BorderStroke(1.dp, warmGold.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = warmGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "نصيحة للمعايرة:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                        }
                        Text(
                            text = "يرجى وضع الهاتف بشكل مسطح وتحريكه على شكل رقم (8) لضبط دقة البوصلة، وتأكد من الابتعاد عن الأجسام المغناطيسية.",
                            fontSize = 12.sp,
                            color = textSecondary,
                            lineHeight = 18.sp
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardSurface),
                    border = BorderStroke(1.dp, borderLight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "المدينة: $cityName",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textPrimary
                        )
                        Text(
                            text = "الانحراف: ${String.format(Locale.getDefault(), "%.1f°", qiblaBearing)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryGreen
                        )
                        Text(
                            text = "القبلة: $cardinalDirection",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = warmGold
                        )
                    }
                }
            }
        }
    }
}
