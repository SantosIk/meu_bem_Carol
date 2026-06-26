package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CoupleProfile
import com.example.data.CoupleRepository
import com.example.data.DriveScraper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CoupleRepository
    val profile: StateFlow<CoupleProfile?>

    private val _images = MutableStateFlow<List<Any>>(emptyList())
    val images: StateFlow<List<Any>> = _images.asStateFlow()

    private val _isLoadingImages = MutableStateFlow(false)
    val isLoadingImages: StateFlow<Boolean> = _isLoadingImages.asStateFlow()

    private val _portoTime = MutableStateFlow("")
    val portoTime: StateFlow<String> = _portoTime.asStateFlow()

    private val _daysCount = MutableStateFlow(0L)
    val daysCount: StateFlow<Long> = _daysCount.asStateFlow()

    private val defaultFolderUrl = "https://drive.google.com/drive/folders/1-HMSW4noiL9s4juikvwbxBMBfJqBkU-u"

    init {
        val database = AppDatabase.getDatabase(application)
        repository = CoupleRepository(database.coupleDao())
        
        profile = repository.profile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CoupleProfile() // Default initial value
        )

        // Listen for profile changes to recalculate the days counter
        viewModelScope.launch {
            profile.collect { currentProfile ->
                val prof = currentProfile ?: CoupleProfile()
                if (currentProfile != null) {
                    var needsUpdate = false
                    var updated = currentProfile
                    if (currentProfile.herName == "Meu Amor" || currentProfile.herName.trim().equals("Meu Amor", ignoreCase = true)) {
                        updated = updated.copy(herName = "Caroline")
                        needsUpdate = true
                    }
                    if (currentProfile.firstMeetingYear == 2024 || currentProfile.firstMeetingYear == 2026) {
                        updated = updated.copy(firstMeetingYear = 2025, firstMeetingMonth = 11, firstMeetingDay = 12)
                        needsUpdate = true
                    }
                    if (needsUpdate) {
                        repository.saveProfile(updated)
                    }
                }
                calculateDaysCount(prof)
            }
        }

        // Ticker for Porto Time (Europe/Lisbon)
        viewModelScope.launch(Dispatchers.Default) {
            val tz = TimeZone.getTimeZone("Europe/Lisbon")
            val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).apply {
                timeZone = tz
            }
            while (true) {
                _portoTime.value = sdf.format(Date())
                delay(1000)
            }
        }

        // Fetch Google Drive Images
        refreshImages()
    }

    fun refreshImages() {
        viewModelScope.launch {
            _isLoadingImages.value = true
            
            val localMemories = listOf(
                com.example.R.drawable.img_memory_chat1,
                com.example.R.drawable.img_memory_videocall1,
                com.example.R.drawable.img_memory_family,
                com.example.R.drawable.img_memory_collage,
                com.example.R.drawable.img_memory_chat2,
                com.example.R.drawable.img_memory_videocall2
            )

            _images.value = localMemories
            _isLoadingImages.value = false
        }
    }

    fun saveProfile(myName: String, herName: String, year: Int, month: Int, day: Int) {
        viewModelScope.launch {
            val updated = CoupleProfile(
                id = 1,
                myName = myName.trim(),
                herName = herName.trim(),
                firstMeetingYear = year,
                firstMeetingMonth = month,
                firstMeetingDay = day
            )
            repository.saveProfile(updated)
            calculateDaysCount(updated)
        }
    }

    private fun calculateDaysCount(prof: CoupleProfile) {
        try {
            val calendarMeeting = Calendar.getInstance().apply {
                set(Calendar.YEAR, prof.firstMeetingYear)
                set(Calendar.MONTH, prof.firstMeetingMonth - 1) // 0-indexed in Calendar
                set(Calendar.DAY_OF_MONTH, prof.firstMeetingDay)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val today = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val diffInMillis = today.timeInMillis - calendarMeeting.timeInMillis
            val diffInDays = diffInMillis / (1000 * 60 * 60 * 24)
            _daysCount.value = if (diffInDays < 0) 0 else diffInDays
        } catch (e: Exception) {
            _daysCount.value = 0
        }
    }
}
