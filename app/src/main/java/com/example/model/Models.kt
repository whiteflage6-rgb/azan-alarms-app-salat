package com.example.model

import java.util.Locale

data class PrayerInfo(
  val id: String,
  val nameArabic: String,
  val baseTime: String,
  val description: String,
  val iconName: String,
  var isNotificationEnabled: Boolean = true,
  var isCurrent: Boolean = false,
  var isNext: Boolean = false,
  var offsetMinutes: Int = 0
) {
  val time: String
    get() {
      return calculateAdjustedTime12h(baseTime, offsetMinutes)
    }

  val rawAlarmHourAndMinute: Pair<Int, Int>
    get() {
      try {
        val parts = baseTime.split(":")
        if (parts.size == 2) {
          var h = parts[0].toInt()
          var m = parts[1].toInt() + offsetMinutes
          while (m < 0) {
            m += 60
            h -= 1
          }
          while (m >= 60) {
            m -= 60
            h += 1
          }
          h = (h + 24) % 24
          return Pair(h, m)
        }
      } catch (e: Exception) {
        e.printStackTrace()
      }
      return Pair(5, 11)
    }
}

fun calculateAdjustedTime12h(time24h: String, offset: Int): String {
  try {
    val parts = time24h.split(":")
    if (parts.size == 2) {
      var h = parts[0].toInt()
      var m = parts[1].toInt() + offset
      while (m < 0) {
        m += 60
        h -= 1
      }
      while (m >= 60) {
        m -= 60
        h += 1
      }
      h = (h + 24) % 24
      val ampm = if (h >= 12) "م" else "ص"
      val h12 = if (h == 0) 12 else if (h > 12) h - 12 else h
      return String.format(Locale.getDefault(), "%02d:%02d %s", h12, m, ampm)
    }
  } catch (e: Exception) {
    e.printStackTrace()
  }
  return time24h
}

data class TasbihDhikr(
  val text: String,
  val defaultTarget: Int = 33
)

data class ReligiousReminder(
  val id: Int,
  val title: String,
  val time: String,
  val isEnabled: Boolean,
  val isSuggested: Boolean = false
)

data class ImsakRecord(
  val dayNumber: Int,
  val hijriDate: String,
  val imsakTime: String,
  val fajrTime: String,
  val iftarTime: String
)

data class FastingRecommendation(
  val title: String,
  val description: String,
  val benefit: String,
  val isSelected: Boolean = false
)
