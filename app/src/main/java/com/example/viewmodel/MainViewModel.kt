package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.lifecycle.AndroidViewModel
import com.example.model.FastingRecommendation
import com.example.model.ImsakRecord
import com.example.model.PrayerInfo
import com.example.model.ReligiousReminder
import com.example.model.TasbihDhikr
import com.example.service.PrayerAlarmReceiver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainViewModel(application: Application) : AndroidViewModel(application) {

  private val _selectedTab = MutableStateFlow(0)
  val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

  private val _isMasterAlarmEnabled = MutableStateFlow(true)
  val isMasterAlarmEnabled: StateFlow<Boolean> = _isMasterAlarmEnabled.asStateFlow()

  private val _selectedAzanSound = MutableStateFlow("عبد الباسط عبد الصمد")
  val selectedAzanSound: StateFlow<String> = _selectedAzanSound.asStateFlow()

  private val _isSyncing = MutableStateFlow(false)
  val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

  private val _prayerList = MutableStateFlow(
    listOf(
      PrayerInfo("fajr", "الفجر", "05:11", "بداية اليوم المبارك", "ic_fajr", false, false, true, 0),
      PrayerInfo("sunrise", "الشروق (الضحى)", "06:39", "وقت إشراق الشمس", "ic_sunrise", false, false, false, 0),
      PrayerInfo("dhuhr", "الظهر", "11:47", "صلاة المنتصف", "ic_dhuhr", true, false, false, 0),
      PrayerInfo("asr", "العصر", "14:37", "الصلاة الوسطى", "ic_asr", true, false, false, 0),
      PrayerInfo("maghrib", "المغرب", "16:55", "وقت الإفطار", "ic_maghrib", true, false, false, 0),
      PrayerInfo("isha", "العشاء", "18:15", "صلاة الليل", "ic_isha", true, false, false, 0)
    )
  )
  val prayerList: StateFlow<List<PrayerInfo>> = _prayerList.asStateFlow()

  private val _tasbihList = listOf(
    TasbihDhikr("سبحان الله", 33),
    TasbihDhikr("الحمد لله", 33),
    TasbihDhikr("الله أكبر", 33),
    TasbihDhikr("استغفر الله العظيم", 100),
    TasbihDhikr("لا إله إلا الله وحدها لا شريك له", 100)
  )
  val tasbihList: List<TasbihDhikr> = _tasbihList

  private val _currentDhikrIndex = MutableStateFlow(0)
  val currentDhikrIndex: StateFlow<Int> = _currentDhikrIndex.asStateFlow()

  private val _tasbihCount = MutableStateFlow(0)
  val tasbihCount: StateFlow<Int> = _tasbihCount.asStateFlow()

  private val _tasbihTarget = MutableStateFlow(33)
  val tasbihTarget: StateFlow<Int> = _tasbihTarget.asStateFlow()

  private val _qiblaAngle = MutableStateFlow(136.5f)
  val qiblaAngle: StateFlow<Float> = _qiblaAngle.asStateFlow()

  private val _qiblaMode = MutableStateFlow("auto")
  val qiblaMode: StateFlow<String> = _qiblaMode.asStateFlow()

  private val _remindersList = MutableStateFlow<List<ReligiousReminder>>(
    listOf(
      ReligiousReminder(1, "أذكار الصباح", "06:00", false, true),
      ReligiousReminder(2, "أذكار المساء", "17:00", false, true),
      ReligiousReminder(3, "قراءة سورة الملك", "21:00", false, true),
      ReligiousReminder(4, "قيام الليل", "03:00", false, true),
      ReligiousReminder(5, "الاستغفار والتهجد", "04:30", false, true)
    )
  )
  val remindersList: StateFlow<List<ReligiousReminder>> = _remindersList.asStateFlow()

  private val _fastingRecommendations = MutableStateFlow(
    listOf(
      FastingRecommendation("يوم عرفة", "صيام يوم عرفة لغير الحاج", "يكفر السنة الماضية والسنة الباقية", false),
      FastingRecommendation("صيام ست من شوال", "إتباع صيام رمضان بست من شوال", "كصيام الدهر", false),
      FastingRecommendation("صيام الاثنين والخميس", "سنة عن النبي صلى الله عليه وسلم", "تُعرض الأعمال على الله عز وجل", false),
      FastingRecommendation("الأيام البيض", "صيام أيام 13، 14، 15 من كل شهر هجري", "كصيام الدهر كله", false),
      FastingRecommendation("يوم عاشوراء", "صيام اليوم العاشر من محرم", "يكفر السنة الماضية", false)
    )
  )
  val fastingRecommendations: StateFlow<List<FastingRecommendation>> = _fastingRecommendations.asStateFlow()

  private val _imsakiyyahList = MutableStateFlow(
    listOf(
      ImsakRecord(21, "21 جمادى الآخرة", "04:56", "05:11", "16:54"),
      ImsakRecord(22, "22 جمادى الآخرة", "04:57", "05:12", "16:54"),
      ImsakRecord(23, "23 جمادى الآخرة", "04:57", "05:12", "16:54"),
      ImsakRecord(24, "24 جمادى الآخرة", "04:58", "05:13", "16:54"),
      ImsakRecord(25, "25 جمادى الآخرة", "04:59", "05:14", "16:55"),
      ImsakRecord(26, "26 جمادى الآخرة", "05:00", "05:15", "16:55"),
      ImsakRecord(27, "27 جمادى الآخرة", "05:00", "05:15", "16:55"),
      ImsakRecord(28, "28 جمادى الآخرة", "05:01", "05:16", "16:55"),
      ImsakRecord(29, "29 جمادى الآخرة", "05:01", "05:16", "16:55"),
      ImsakRecord(30, "1 رجب", "05:02", "05:17", "16:55")
    )
  )
  val imsakiyyahList: StateFlow<List<ImsakRecord>> = _imsakiyyahList.asStateFlow()

  fun setTab(index: Int) {
    _selectedTab.value = index
  }

  fun toggleMasterAlarm() {
    _isMasterAlarmEnabled.value = !_isMasterAlarmEnabled.value
  }

  fun setAzanSound(sound: String) {
    _selectedAzanSound.value = sound
  }

  fun togglePrayerNotification(prayerId: String) {
    _prayerList.update { list ->
      list.map { prayer ->
        if (prayer.id == prayerId) {
          val updated = prayer.copy(isNotificationEnabled = !prayer.isNotificationEnabled)
          if (updated.isNotificationEnabled) {
            schedulePrayerAlarm(updated)
          }
          updated
        } else prayer
      }
    }
  }

  fun adjustPrayerOffset(prayerId: String, delta: Int) {
    _prayerList.update { list ->
      list.map { prayer ->
        if (prayer.id == prayerId) {
          val newOffset = prayer.offsetMinutes + delta
          val updated = prayer.copy(offsetMinutes = newOffset)
          if (updated.isNotificationEnabled) {
            schedulePrayerAlarm(updated)
          }
          updated
        } else prayer
      }
    }
  }

  fun syncPrayerTimesWithInternet() {
    _isSyncing.value = true
    try {
      _prayerList.update { list ->
        list.map { prayer ->
          prayer.copy()
        }
      }
    } finally {
      _isSyncing.value = false
    }
  }

  private fun schedulePrayerAlarm(prayer: PrayerInfo) {
    try {
      val parts = prayer.time24h.split(":")
      val hour = parts.getOrNull(0)?.trim()?.toIntOrNull() ?: 5
      val minute = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: 0
      PrayerAlarmReceiver.scheduleAlarm(getApplication(), prayer.nameArabic, hour, minute)
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }

  fun incrementTasbih() {
    _tasbihCount.update { current ->
      val next = current + 1
      if (next >= _tasbihTarget.value) {
        vibratePhone()
      }
      next
    }
  }

  fun resetTasbih() {
    _tasbihCount.value = 0
  }

  fun selectDhikr(index: Int) {
    if (index !in _tasbihList.indices) return
    _currentDhikrIndex.value = index
    _tasbihTarget.value = _tasbihList[index].defaultTarget
    _tasbihCount.value = 0
  }

  fun setTasbihTarget(target: Int) {
    _tasbihTarget.value = target
  }

  private fun vibratePhone() {
    try {
      val vibrator = getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator?.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
      } else {
        @Suppress("DEPRECATION")
        vibrator?.vibrate(200)
      }
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }

  fun setQiblaMode(mode: String) {
    _qiblaMode.value = mode
  }

  fun addCustomReminder(title: String, time: String) {
    val newReminder = ReligiousReminder(
      id = (_remindersList.value.size + 1),
      title = title,
      time = time,
      isEnabled = true,
      isSuggested = false
    )
    _remindersList.update { it + newReminder }
  }

  fun toggleReminder(id: Int) {
    _remindersList.update { list ->
      list.map { if (it.id == id) it.copy(isEnabled = !it.isEnabled) else it }
    }
  }
}
