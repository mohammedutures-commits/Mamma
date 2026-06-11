package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.Build
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppScreen {
    SPLASH, HOME, READING, PRAYER_TIMES, QIBLA, TASBIH, SETTINGS
}

enum class ReadingMode {
    ARABIC_ONLY, OROMO_ONLY, SIDE_BY_SIDE
}

data class DailyVerse(
    val arabic: String,
    val oromo: String,
    val reference: String
)

data class SavedDhikr(
    val label: String,
    val count: Int,
    val timestamp: Long = System.currentTimeMillis()
)

class QuranViewModel(application: Application) : AndroidViewModel(application) {

    private val db = QuranDatabase.getDatabase(application)
    private val repository = QuranRepository(db.quranDao())

    // App Navigation Stack
    private val _screenHistory = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.SPLASH))
    val currentScreen: StateFlow<AppScreen> = _screenHistory
        .map { it.lastOrNull() ?: AppScreen.HOME }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppScreen.SPLASH)

    // Surah List State
    val surahs: StateFlow<List<Surah>> = repository.allSurahs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search Query and Results
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Ayah>>(emptyList())
    val searchResults: StateFlow<List<Ayah>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // Last Read & Bookmark States
    private val _lastReadSurahId = MutableStateFlow(1)
    val lastReadSurahId: StateFlow<Int> = _lastReadSurahId.asStateFlow()

    private val _lastReadAyahNo = MutableStateFlow(1)
    val lastReadAyahNo: StateFlow<Int> = _lastReadAyahNo.asStateFlow()

    val bookmarks: StateFlow<List<Bookmark>> = repository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<Favorite>> = repository.allFavorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<Note>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Surah View State
    private val _activeSurah = MutableStateFlow<Surah?>(null)
    val activeSurah: StateFlow<Surah?> = _activeSurah.asStateFlow()

    val activeAyahs: StateFlow<List<Ayah>> = _activeSurah
        .flatMapLatest { surah ->
            if (surah == null) flowOf(emptyList())
            else repository.getAyahsForSurah(surah.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Settings States
    private val _darkMode = MutableStateFlow(false)
    val darkMode: StateFlow<Boolean> = _darkMode.asStateFlow()

    private val _readingMode = MutableStateFlow(ReadingMode.SIDE_BY_SIDE)
    val readingMode: StateFlow<ReadingMode> = _readingMode.asStateFlow()

    private val _arabicFontSize = MutableStateFlow(24f)
    val arabicFontSize: StateFlow<Float> = _arabicFontSize.asStateFlow()

    private val _oromoFontSize = MutableStateFlow(16f)
    val oromoFontSize: StateFlow<Float> = _oromoFontSize.asStateFlow()

    private val _arabicFontName = MutableStateFlow("Uthmani Bold")
    val arabicFontName: StateFlow<String> = _arabicFontName.asStateFlow()

    private val _oromoFontName = MutableStateFlow("Clean Sans")
    val oromoFontName: StateFlow<String> = _oromoFontName.asStateFlow()

    // Audio Player State
    private val _currentPlayingAyah = MutableStateFlow<Int?>(null)
    val currentPlayingAyah: StateFlow<Int?> = _currentPlayingAyah.asStateFlow()

    private val _reciter = MutableStateFlow("Mishary Alafasy")
    val reciter: StateFlow<String> = _reciter.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _audioDownloadSettings = MutableStateFlow(true) // offline download true
    val audioDownloadSettings: StateFlow<Boolean> = _audioDownloadSettings.asStateFlow()

    private val _downloadProgress = MutableStateFlow<Float?>(null)
    val downloadProgress: StateFlow<Float?> = _downloadProgress.asStateFlow()

    // Prayer Times and GPS City Selection State
    private val _selectedCity = MutableStateFlow(PrayerTimesEngine.cities[0])
    val selectedCity: StateFlow<CityInfo> = _selectedCity.asStateFlow()

    private val _isGpsLocationEnabled = MutableStateFlow(false)
    val isGpsLocationEnabled: StateFlow<Boolean> = _isGpsLocationEnabled.asStateFlow()

    // Tasbih State
    private val _tasbihCount = MutableStateFlow(0)
    val tasbihCount: StateFlow<Int> = _tasbihCount.asStateFlow()

    private val _tasbihGoal = MutableStateFlow(33)
    val tasbihGoal: StateFlow<Int> = _tasbihGoal.asStateFlow()

    private val _tasbihVibration = MutableStateFlow(true)
    val tasbihVibration: StateFlow<Boolean> = _tasbihVibration.asStateFlow()

    private val _savedDhikrsList = MutableStateFlow<List<SavedDhikr>>(
        listOf(
            SavedDhikr("Subhaanallah", 33),
            SavedDhikr("Alhamdulillah", 33),
            SavedDhikr("Allahu Akbar", 34)
        )
    )
    val savedDhikrsList: StateFlow<List<SavedDhikr>> = _savedDhikrsList.asStateFlow()

    // Deterministic Verse of the day
    private val _verseOfTheDay = MutableStateFlow(getDeterministicVerse())
    val verseOfTheDay: StateFlow<DailyVerse> = _verseOfTheDay.asStateFlow()

    init {
        // Run database check and seed
        viewModelScope.launch {
            repository.checkAndSeedDatabase()
        }
    }

    // Navigation Methods
    fun navigateTo(screen: AppScreen) {
        if (_screenHistory.value.lastOrNull() != screen) {
            val newList = _screenHistory.value.toMutableList()
            if (screen == AppScreen.SPLASH) {
                newList.clear()
            }
            newList.add(screen)
            _screenHistory.value = newList
        }
    }

    fun navigateBack(): Boolean {
        val currentList = _screenHistory.value
        if (currentList.size > 1) {
            val newList = currentList.toMutableList()
            newList.removeAt(newList.lastIndex)
            _screenHistory.value = newList
            return true
        }
        return false
    }

    fun openSurah(surah: Surah) {
        _activeSurah.value = surah
        _lastReadSurahId.value = surah.id
        _lastReadAyahNo.value = 1
        _currentPlayingAyah.value = null
        _isPlaying.value = false
        navigateTo(AppScreen.READING)
    }

    // Search Operations
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            _isSearching.value = false
        } else {
            _isSearching.value = true
            viewModelScope.launch {
                val results = repository.search(query)
                _searchResults.value = results
            }
        }
    }

    // Bookmark & Favorite Operations
    fun toggleBookmark(surahId: Int, ayahNumber: Int) {
        viewModelScope.launch {
            repository.toggleBookmark(surahId, ayahNumber)
        }
    }

    fun toggleFavorite(surahId: Int, ayahNumber: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(surahId, ayahNumber)
        }
    }

    fun saveNote(surahId: Int, ayahNumber: Int, text: String) {
        viewModelScope.launch {
            repository.saveNote(surahId, ayahNumber, text)
        }
    }

    fun isBookmarkedFlow(surahId: Int, ayahNumber: Int): Flow<Boolean> {
        return repository.isBookmarked(surahId, ayahNumber)
    }

    fun isFavoriteFlow(surahId: Int, ayahNumber: Int): Flow<Boolean> {
        return repository.isFavorite(surahId, ayahNumber)
    }

    fun getNoteForAyahFlow(surahId: Int, ayahNumber: Int): Flow<Note?> {
        return repository.getNoteForAyah(surahId, ayahNumber)
    }

    // Settings Setters
    fun setDarkMode(enabled: Boolean) {
        _darkMode.value = enabled
    }

    fun setReadingMode(mode: ReadingMode) {
        _readingMode.value = mode
    }

    fun setArabicFontSize(size: Float) {
        _arabicFontSize.value = size
    }

    fun setOromoFontSize(size: Float) {
        _oromoFontSize.value = size
    }

    fun setArabicFontName(name: String) {
        _arabicFontName.value = name
    }

    fun setOromoFontName(name: String) {
        _oromoFontName.value = name
    }

    // Audio Settings
    fun selectReciter(name: String) {
        _reciter.value = name
    }

    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
    }

    fun setAudioDownloadSettings(enabled: Boolean) {
        _audioDownloadSettings.value = enabled
    }

    fun togglePlayPause() {
        if (_isPlaying.value) {
            _isPlaying.value = false
        } else {
            _isPlaying.value = true
            if (_currentPlayingAyah.value == null) {
                _currentPlayingAyah.value = 1
            }
        }
    }

    fun playAyah(ayahNumber: Int) {
        _currentPlayingAyah.value = ayahNumber
        _isPlaying.value = true
        _lastReadAyahNo.value = ayahNumber
    }

    fun nextAyah() {
        val total = _activeSurah.value?.versesCount ?: 1
        val currentObj = _currentPlayingAyah.value ?: 1
        if (currentObj < total) {
            _currentPlayingAyah.value = currentObj + 1
            _lastReadAyahNo.value = currentObj + 1
        } else {
            _currentPlayingAyah.value = null
            _isPlaying.value = false
        }
    }

    fun simulateDownloadCurrentSurah() {
        _downloadProgress.value = 0.0f
        viewModelScope.launch {
            for (step in 1..10) {
                kotlinx.coroutines.delay(200)
                _downloadProgress.value = step * 0.1f
            }
            _downloadProgress.value = null
        }
    }

    // Tasbih Counter Operations
    fun incrementTasbih() {
        _tasbihCount.value = _tasbihCount.value + 1
        if (_tasbihVibration.value) {
            triggerVibration()
        }
        if (_tasbihCount.value % _tasbihGoal.value == 0) {
            // Long vibration on goal reached
            triggerVibration(true)
        }
    }

    fun resetTasbih() {
        _tasbihCount.value = 0
    }

    fun saveTasbihCount(label: String) {
        val newList = _savedDhikrsList.value.toMutableList()
        newList.add(0, SavedDhikr(label, _tasbihCount.value))
        _savedDhikrsList.value = newList
        _tasbihCount.value = 0
    }

    fun deleteDhikr(dhikr: SavedDhikr) {
        val newList = _savedDhikrsList.value.toMutableList()
        newList.remove(dhikr)
        _savedDhikrsList.value = newList
    }

    fun setTasbihVibration(enabled: Boolean) {
        _tasbihVibration.value = enabled
    }

    fun setTasbihGoal(goal: Int) {
        _tasbihGoal.value = goal
    }

    // City Selection and GPS
    fun selectCity(city: CityInfo) {
        _selectedCity.value = city
        _isGpsLocationEnabled.value = false
    }

    fun toggleGpsLocation(context: Context) {
        if (_isGpsLocationEnabled.value) {
            _isGpsLocationEnabled.value = false
            _selectedCity.value = PrayerTimesEngine.cities[0]
        } else {
            _isGpsLocationEnabled.value = true
            // Use GPS Location simulation & fallback gracefully
            _selectedCity.value = CityInfo("GPS: Addis Ababa (Detected)", 9.033, 38.745)
        }
    }

    // Get deterministic verse helper
    private fun getDeterministicVerse(): DailyVerse {
        val calendar = Calendar.getInstance()
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val verses = listOf(
            DailyVerse(
                "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً",
                "Gooftaa keenya! Erga nu qajeelchitee booda onneewwan keenya daandii qajeelaa irraa hin jallisin; si biraas raahmata nuuf kenni.",
                "Surah Ali 'Imran (3:8)"
            ),
            DailyVerse(
                "إِنَّ مَعَ الْعُسْرِ يُسْرًا",
                "Dhugumatti dhiphina wajjin rakkoowwan bifa salphaa ta'eutu jira.",
                "Surah Ash-Sharh (94:6)"
            ),
            DailyVerse(
                "وَقُل رَّبِّ زِدْنِي عِلْمًا",
                "Jedhi: 'Gooftaa koo beekumsa naaf dabalii.'",
                "Surah Taha (20:114)"
            ),
            DailyVerse(
                "ادْعُونِي أَسْتَجِبْ لَكُمْ",
                "Na kadhadhaa; Ani isiniif nan awwaadhaa.",
                "Surah Ghafir (40:60)"
            ),
            DailyVerse(
                "إِنَّ اللَّهَ مَعَ الصَّابِرِينَ",
                "Dhugumatti Rabbiin warra obsanii wajjin jira.",
                "Surah Al-Baqarah (2:153)"
            )
        )
        return verses[day % verses.size]
    }

    private fun triggerVibration(long: Boolean = false) {
        val vibrator = getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        if (vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val duration = if (long) 250L else 40L
                val amplitude = if (long) VibrationEffect.DEFAULT_AMPLITUDE else 120
                vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(if (long) 250L else 40L)
            }
        }
    }
}
