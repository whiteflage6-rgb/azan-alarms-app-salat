package com.example.ui.screens

import android.media.MediaPlayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.salatshamil.R
import com.example.ui.theme.IslamicGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
  currentSound: String,
  onSelectSound: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val azanOptions = linkedMapOf(
    "عبد الباسط عبد الصمد" to R.raw.abed_el_baset,
    "أذان الحرم المكي" to R.raw.harm_maky,
    "أحمد نعينع" to R.raw.ahmed_ne3ena3,
    "مشاري راشد العفاسي" to R.raw.mashary,
    "محمد إسماعيل" to R.raw.mustafa_ismail
  )

  var selectedOption by remember {
    mutableStateOf(
      azanOptions.keys.find { it.contains(currentSound) || currentSound.contains(it) } ?: azanOptions.keys.first()
    )
  }
  var isPlayingPreview by remember { mutableStateOf(false) }
  var mediaPlayerInstance by remember { mutableStateOf<MediaPlayer?>(null) }
  var expanded by remember { mutableStateOf(false) }

  val stopPreview: () -> Unit = {
    try {
      mediaPlayerInstance?.stop()
      mediaPlayerInstance?.release()
    } catch (e: Exception) {
      e.printStackTrace()
    } finally {
      mediaPlayerInstance = null
      isPlayingPreview = false
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      stopPreview()
    }
  }

  val playPreview: () -> Unit = {
    stopPreview()
    try {
      val rawResId = azanOptions[selectedOption] ?: R.raw.abed_el_baset
      val mp = MediaPlayer.create(context, rawResId)?.apply {
        setOnCompletionListener { player ->
          try {
            player.release()
          } catch (e: Exception) {
            e.printStackTrace()
          }
          mediaPlayerInstance = null
          isPlayingPreview = false
        }
        start()
      }
      mediaPlayerInstance = mp
      isPlayingPreview = mp != null
    } catch (e: Exception) {
      e.printStackTrace()
      stopPreview()
    }
  }

  AlertDialog(
    onDismissRequest = {
      stopPreview()
      onDismiss()
    },
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "إعدادات أصوات الأذان",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
        )
        IconButton(onClick = { stopPreview(); onDismiss() }) {
          Icon(Icons.Default.Close, contentDescription = "إغلاق")
        }
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        Text(
          text = "اختر صوت المؤذن المفضّل من القائمة (تعمل بدون إنترنت):",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )

        ExposedDropdownMenuBox(
          expanded = expanded,
          onExpandedChange = { expanded = !expanded }
        ) {
          OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
              .fillMaxWidth()
              .menuAnchor(),
            shape = RoundedCornerShape(12.dp)
          )
          ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
          ) {
            azanOptions.keys.forEach { option ->
              DropdownMenuItem(
                text = { Text(option, fontWeight = FontWeight.SemiBold) },
                onClick = {
                  stopPreview()
                  selectedOption = option
                  expanded = false
                }
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedButton(
            onClick = playPreview,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = IslamicGreen),
            shape = RoundedCornerShape(12.dp)
          ) {
            Icon(Icons.Default.VolumeUp, contentDescription = null)
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (isPlayingPreview) "جاري تشغيل المعاينة..." else "سماع صوت المؤذن")
          }

          if (isPlayingPreview) {
            OutlinedButton(
              onClick = stopPreview,
              colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.Default.Stop, contentDescription = null)
              Spacer(modifier = Modifier.width(4.dp))
              Text("إيقاف")
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          stopPreview()
          onSelectSound(selectedOption)
          onDismiss()
        },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = IslamicGreen),
        shape = RoundedCornerShape(12.dp)
      ) {
        Text("حفظ التغييرات", fontWeight = FontWeight.Bold)
      }
    }
  )
}
