package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.MyApplicationTheme
import com.example.data.*
import com.example.viewmodel.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QuranAppUi(viewModel: QuranViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.darkMode.collectAsStateWithLifecycle()

    MyApplicationTheme(darkTheme = isDarkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        // Draw subtle Islamic geometric background lines
                        val color = if (isDarkTheme) Color(0x06FFD700) else Color(0x33D4AF37)
                        val sizeMultiplier = 80.dp.toPx()
                        for (i in -10..20) {
                            drawLine(
                                color = color,
                                start = Offset(i * sizeMultiplier, -1000f),
                                end = Offset(i * sizeMultiplier + 2000f, 3000f),
                                strokeWidth = 1f
                            )
                            drawLine(
                                color = color,
                                start = Offset(i * sizeMultiplier, 3000f),
                                end = Offset(i * sizeMultiplier + 2000f, -1000f),
                                strokeWidth = 1f
                            )
                        }
                    }
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "ScreenTransition"
                ) { screen ->
                    when (screen) {
                        AppScreen.SPLASH -> SplashScreen(viewModel)
                        AppScreen.HOME -> HomeScreen(viewModel)
                        AppScreen.READING -> ReadingScreen(viewModel)
                        AppScreen.PRAYER_TIMES -> PrayerTimesScreen(viewModel)
                        AppScreen.QIBLA -> QiblaScreen(viewModel)
                        AppScreen.TASBIH -> TasbihScreen(viewModel)
                        AppScreen.SETTINGS -> SettingsScreen(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen(viewModel: QuranViewModel) {
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2800)
        viewModel.navigateTo(AppScreen.HOME)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0F5132),
                        Color(0xFF0C3D26)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // App Icon with gold ring
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .drawBehind {
                        drawCircle(
                            color = Color(0xFFD4AF37),
                            style = Stroke(width = 3.dp.toPx())
                        )
                        // Outer decorative ring
                        drawCircle(
                            color = Color(0x33D4AF37),
                            style = Stroke(width = 8.dp.toPx())
                        )
                    }
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.quran_icon_1781076859014),
                    contentDescription = "Quran Logo",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Qur'aana Afaan Oromo",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD4AF37),
                    fontFamily = FontFamily.Serif,
                    letterSpacing = 1.sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Arabic & Oromo Translation",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color(0xFFECE0BC).copy(alpha = 0.8f),
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 2.sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            CircularProgressIndicator(
                color = Color(0xFFD4AF37),
                strokeWidth = 3.dp,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))
            
            TextButton(
                onClick = { viewModel.navigateTo(AppScreen.HOME) },
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD4AF37))
            ) {
                Text("Ceephii (Skip)")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: QuranViewModel) {
    val surahList by viewModel.surahs.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val lastReadSurahId by viewModel.lastReadSurahId.collectAsStateWithLifecycle()
    val clipManager = LocalClipboardManager.current
    val context = LocalContext.current

    val finalSurahList = if (searchQuery.isNotBlank() && !isSearching) {
        surahList.filter {
            it.englishName.contains(searchQuery, ignoreCase = true) ||
                    it.oromoName.contains(searchQuery, ignoreCase = true) ||
                    it.id.toString() == searchQuery.trim()
        }
    } else {
        surahList
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Assalaamu Alaikum",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Text(
                            text = "Qur'aana Afaan Oromo",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.PRAYER_TIMES) }) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Prayer Times",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.QIBLA) }) {
                        Icon(
                            imageVector = Icons.Default.CompassCalibration,
                            contentDescription = "Qibla Compass",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.TASBIH) }) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Tasbih counter",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.SETTINGS) }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = { Text("Barbaadi Surah ykn hiika Oromoo...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("search_bar")
                )
            }

            // Search results area
            if (searchQuery.isNotBlank() && isSearching) {
                item {
                    Text(
                        text = "Firiwwan Barbaacha Verses (${searchResults.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(searchResults) { ayah ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val sur = surahList.firstOrNull { it.id == ayah.surahId }
                                if (sur != null) viewModel.openSurah(sur)
                            },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Surah ${ayah.surahId}:${ayah.ayahNumber}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = ayah.arabicText,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    textDirection = androidx.compose.ui.text.style.TextDirection.Rtl
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = ayah.oromoTranslation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // Continue Reading Quick access
                item {
                    val lastReadSurah = surahList.firstOrNull { it.id == lastReadSurahId }
                    if (lastReadSurah != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("continue_reading_card"),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Book,
                                            contentDescription = "Read logo",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Itti fufii Dubbisi",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "${lastReadSurah.id}. ${lastReadSurah.englishName}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Hiika: ${lastReadSurah.oromoName}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                                Button(
                                    onClick = { viewModel.openSurah(lastReadSurah) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Dubbisi", color = Color.White)
                                }
                            }
                        }
                    }
                }

                // Daily Verse
                item {
                    val dailyVerse by viewModel.verseOfTheDay.collectAsStateWithLifecycle()
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Star",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Keeyyata Guyyaa (Daily Ayah)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = {
                                    clipManager.setText(
                                        AnnotatedString(
                                            "${dailyVerse.arabic}\n\n${dailyVerse.oromo}\n\n— ${dailyVerse.reference}"
                                        )
                                    )
                                    // simple trigger toast or indication
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Share",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = dailyVerse.arabic,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    lineHeight = 32.sp
                                ),
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = dailyVerse.oromo,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = dailyVerse.reference,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Surah Header
                item {
                    Text(
                        text = "Kitaaba Qur'aanaa (114 Surahs)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // 114 Surahs List
                items(finalSurahList) { surah ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.openSurah(surah) }
                            .testTag("surah_item_${surah.id}"),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Number circle design
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .drawBehind {
                                        drawCircle(
                                            color = Color(0xFFD4AF37),
                                            style = Stroke(width = 1.5.dp.toPx())
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = surah.id.toString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // Names info
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = surah.englishName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Hiika: ${surah.oromoName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = surah.revelationType,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${surah.versesCount} Ayahs",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Arabic scripture name on the right
                            Text(
                                text = surah.arabicName,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(end = 6.dp)
                            )

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Open",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingScreen(viewModel: QuranViewModel) {
    val activeSurah by viewModel.activeSurah.collectAsStateWithLifecycle()
    val activeAyahs by viewModel.activeAyahs.collectAsStateWithLifecycle()
    val readingMode by viewModel.readingMode.collectAsStateWithLifecycle()
    val arSize by viewModel.arabicFontSize.collectAsStateWithLifecycle()
    val orSize by viewModel.oromoFontSize.collectAsStateWithLifecycle()
    val arabicFont by viewModel.arabicFontName.collectAsStateWithLifecycle()
    val oromoFont by viewModel.oromoFontName.collectAsStateWithLifecycle()
    
    // Audio Player states
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val playingAyahNo by viewModel.currentPlayingAyah.collectAsStateWithLifecycle()
    val speed by viewModel.playbackSpeed.collectAsStateWithLifecycle()
    val reciter by viewModel.reciter.collectAsStateWithLifecycle()
    val downloadProg by viewModel.downloadProgress.collectAsStateWithLifecycle()

    val clipManager = LocalClipboardManager.current
    var editingNoteAyah by remember { mutableStateOf<Int?>(null) }
    var currentNoteText by remember { mutableStateOf("") }
    var showPlayerOptions by remember { mutableStateOf(false) }

    if (activeSurah == null) return

    val totalVerses = activeSurah?.versesCount ?: 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = activeSurah?.englishName ?: "",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Hiika: ${activeSurah?.oromoName ?: ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showPlayerOptions = !showPlayerOptions }) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Audio Config",
                            tint = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("quran_reading_screen")
        ) {
            // Options bar (Reading mode & Font sliders)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Segmented Reading mode controller
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            ReadingMode.ARABIC_ONLY to "Arabic",
                            ReadingMode.OROMO_ONLY to "Oromo",
                            ReadingMode.SIDE_BY_SIDE to "Dual"
                        ).forEach { (mode, name) ->
                            val isSelected = readingMode == mode
                            Button(
                                onClick = { viewModel.setReadingMode(mode) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 4.dp, horizontal = 2.dp)
                            ) {
                                Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Collapsible Audio and Player panel
                    AnimatedVisibility(visible = showPlayerOptions) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Reciter & Audio settings",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            // Reciter Select Menu
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("Mishary Alafasy", "Abdul Basit", "Sudais").forEach { choice ->
                                    val isChoiceSelected = reciter == choice
                                    FilterChip(
                                        selected = isChoiceSelected,
                                        onClick = { viewModel.selectReciter(choice) },
                                        label = { Text(choice) }
                                    )
                                }
                            }
                            
                            // Font sliders
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Afaan Oromo Font: ${orSize.toInt()}sp", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                Slider(
                                    value = orSize,
                                    onValueChange = { viewModel.setOromoFontSize(it) },
                                    valueRange = 12f..30f,
                                    modifier = Modifier.width(160.dp)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Arabic Font: ${arSize.toInt()}sp", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                Slider(
                                    value = arSize,
                                    onValueChange = { viewModel.setArabicFontSize(it) },
                                    valueRange = 18f..40f,
                                    modifier = Modifier.width(160.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { viewModel.simulateDownloadCurrentSurah() },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = "Download")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Download Surah")
                                }
                                if (downloadProg != null) {
                                    Text("Downloaded: ${(downloadProg!! * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }

            // Central Ayahs Lazy Column
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Outer Title and Basmala
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = activeSurah?.arabicName ?: "",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (activeSurah?.id != 1 && activeSurah?.id != 9) {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                items(activeAyahs) { ayah ->
                    val isAyahPlaying = playingAyahNo == ayah.ayahNumber
                    val isBookmarked by viewModel.isBookmarkedFlow(ayah.surahId, ayah.ayahNumber).collectAsStateWithLifecycle(false)
                    val isFavorite by viewModel.isFavoriteFlow(ayah.surahId, ayah.ayahNumber).collectAsStateWithLifecycle(false)
                    val currentNote by viewModel.getNoteForAyahFlow(ayah.surahId, ayah.ayahNumber).collectAsStateWithLifecycle(null)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isAyahPlaying) 2.dp else 0.dp,
                                color = if (isAyahPlaying) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isAyahPlaying) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) 
                                             else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Ayah label and buttons actions
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Verse index circle
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .drawBehind {
                                            drawCircle(color = Color(0xFFD4AF37), style = Stroke(width = 1.dp.toPx()))
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ayah.ayahNumber.toString(),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                // Interactive utility bar
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    // Audio Play individual verse
                                    IconButton(onClick = { viewModel.playAyah(ayah.ayahNumber) }) {
                                        Icon(
                                            imageVector = if (isAyahPlaying && isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                            contentDescription = "Listen",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    
                                    // Bookmark button
                                    IconButton(onClick = { viewModel.toggleBookmark(ayah.surahId, ayah.ayahNumber) }) {
                                        Icon(
                                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            contentDescription = "Bookmark",
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }

                                    // Favorite button
                                    IconButton(onClick = { viewModel.toggleFavorite(ayah.surahId, ayah.ayahNumber) }) {
                                        Icon(
                                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Favorite",
                                            tint = Color.Red
                                        )
                                    }

                                    // Notes button
                                    IconButton(onClick = { 
                                        editingNoteAyah = ayah.ayahNumber 
                                        currentNoteText = currentNote?.noteText ?: ""
                                    }) {
                                        Icon(
                                            imageVector = if (currentNote != null) Icons.Default.EditNote else Icons.Outlined.EditNote,
                                            contentDescription = "Notes",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    // Clipboard Copy button
                                    IconButton(onClick = {
                                        clipManager.setText(AnnotatedString("${ayah.arabicText}\n\n${ayah.oromoTranslation}"))
                                    }) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy text",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Displays depending on selection mode
                            if (readingMode == ReadingMode.ARABIC_ONLY || readingMode == ReadingMode.SIDE_BY_SIDE) {
                                Text(
                                    text = ayah.arabicText,
                                    style = androidx.compose.ui.text.TextStyle(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = arSize.sp,
                                        lineHeight = (arSize * 1.5).sp,
                                        textAlign = TextAlign.Right,
                                        textDirection = androidx.compose.ui.text.style.TextDirection.Rtl
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            if (readingMode == ReadingMode.OROMO_ONLY || readingMode == ReadingMode.SIDE_BY_SIDE) {
                                Text(
                                    text = ayah.oromoTranslation,
                                    style = androidx.compose.ui.text.TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontSize = orSize.sp,
                                        lineHeight = (orSize * 1.45).sp,
                                        textAlign = TextAlign.Left
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                            }

                            // Personal Reflection Notes display if existing
                            if (currentNote != null) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .padding(top = 8.dp)
                                        .fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.EditNote,
                                                contentDescription = "Note logo",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                "Yaadannoo koo:",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = currentNote!!.noteText,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontStyle = FontStyle.Italic,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Player controls bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { viewModel.setPlaybackSpeed(if (speed == 1.0f) 1.5f else if (speed == 1.5f) 2.0f else 1.0f) }) {
                        Text("${speed}x", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (playingAyahNo != null) "Ayah $playingAyahNo" else "Qara'i",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        FloatingActionButton(
                            onClick = { viewModel.togglePlayPause() },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = "Play"
                            )
                        }

                        IconButton(onClick = { viewModel.nextAyah() }) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Text(
                        text = reciter.split(" ").last(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    // Custom Note Editor Dialog
    if (editingNoteAyah != null) {
        val ayahNo = editingNoteAyah!!
        AlertDialog(
            onDismissRequest = { editingNoteAyah = null },
            title = { Text("Yaadannoo Keeyyata $ayahNo") },
            text = {
                OutlinedTextField(
                    value = currentNoteText,
                    onValueChange = { currentNoteText = it },
                    placeholder = { Text("Yaada qorannoo ykn yaadannoo barreessi...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveNote(activeSurah!!.id, ayahNo, currentNoteText)
                    editingNoteAyah = null
                }) {
                    Text("Olkaayi (Save)")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNoteAyah = null }) {
                    Text("Dhiisi (Dismiss)")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(viewModel: QuranViewModel) {
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val isGpsActive by viewModel.isGpsLocationEnabled.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val prayerTimes = remember(selectedCity) {
        PrayerTimesEngine.getPrayerTimesForDate(selectedCity)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Yeroo Salaataa (Prayer Times)") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // City selecting drop down or selector
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Magaalaa filadhu (Select Ethiopian City)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Horizontally scrollable list of Ethiopian Cities
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PrayerTimesEngine.cities.forEach { city ->
                            val isSelected = selectedCity.name == city.name && !isGpsActive
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.selectCity(city) },
                                label = { Text(city.name) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GPS fayyadami (Dynamic Location)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Switch(
                            checked = isGpsActive,
                            onCheckedChange = { viewModel.toggleGpsLocation(context) }
                        )
                    }
                    if (isGpsActive) {
                        Text(
                            "Mock GPS detection active: Addis Ababa Lat/Long utilized.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Next Prayer Countdown simulation
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SALAATA ITTI ANU (Next Prayer)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Dhuhr",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "itti hafe: ~02h 45m",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // List of prayers
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    prayerTimes.forEachIndexed { idx, p ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = when(idx) {
                                        0 -> Icons.Default.WbSunny
                                        1 -> Icons.Default.WbCloudy
                                        2 -> Icons.Default.FilterDrama
                                        3 -> Icons.Default.NightsStay
                                        else -> Icons.Default.Brightness3
                                    },
                                    contentDescription = p.name,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = p.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = p.time,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (idx < prayerTimes.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaScreen(viewModel: QuranViewModel) {
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    var manualDialAngle by remember { mutableStateOf(0f) }

    val qiblaAngle = remember(selectedCity) {
        PrayerTimesEngine.calculateQiblaDirection(selectedCity)
    }
    val distanceToMakkah = remember(selectedCity) {
        PrayerTimesEngine.calculateDistanceToMakkah(selectedCity)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Filannoo Qiblaa (Qibla)") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = selectedCity.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Qibla Angle: ${String.format("%.1f", qiblaAngle)}° North-East",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Fageenya Kaabaa (Distance): $distanceToMakkah km",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Interactive Compass Dial Canvas
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(4.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            // Rotate compass manually for fun/interactivity if sensor not present
                            manualDialAngle = (manualDialAngle + dragAmount.x / 2f + 360f) % 360f
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                // Background compass markings drawn statically
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2
                    val center = Offset(size.width / 2, size.height / 2)
                    
                    // Draw outer gold ring
                    drawCircle(
                        color = Color(0xFFD4AF37),
                        radius = radius - 10.dp.toPx(),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    
                    // Marks every 30 degrees
                    for (degree in 0 until 360 step 30) {
                        val angleRad = degree * PI / 180f
                        val startPoint = Offset(
                            (center.x + (radius - 20.dp.toPx()) * sin(angleRad)).toFloat(),
                            (center.y - (radius - 20.dp.toPx()) * cos(angleRad)).toFloat()
                        )
                        val endPoint = Offset(
                            (center.x + (radius - 12.dp.toPx()) * sin(angleRad)).toFloat(),
                            (center.y - (radius - 12.dp.toPx()) * cos(angleRad)).toFloat()
                        )
                        drawLine(
                            color = Color(0xFFD4AF37).copy(alpha = 0.6f),
                            start = startPoint,
                            end = endPoint,
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                }

                // Interactive Rotated Dial Box
                val totalRotationAngle = (qiblaAngle - manualDialAngle + 360.0) % 360.0
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(totalRotationAngle.toFloat()),
                    contentAlignment = Alignment.Center
                ) {
                    // Kaaba drawing indicator at top pointing
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // The Pointer arrow
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = "pointer",
                            tint = Color(0xFFD4AF37),
                            modifier = Modifier
                                .size(48.dp)
                                .padding(top = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                    }
                    
                    // Middle Mecca symbol & Text
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "🕋",
                            fontSize = 32.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "MECCA",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Fayyadama: Dial qubaan qajeelchi ykn kompaasii bilbila keetiin argadhu.",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbihScreen(viewModel: QuranViewModel) {
    val count by viewModel.tasbihCount.collectAsStateWithLifecycle()
    val goal by viewModel.tasbihGoal.collectAsStateWithLifecycle()
    val vibrationEnabled by viewModel.tasbihVibration.collectAsStateWithLifecycle()
    val savedDhikrs by viewModel.savedDhikrsList.collectAsStateWithLifecycle()

    var showSaveDialog by remember { mutableStateOf(false) }
    var dhikrTitle by remember { mutableStateOf("Subhaanallah") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kallattii Tasbiiha (Tasbih Counter)") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Selecting goal chips
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Filannoo Galma (Choose Goal)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(33, 99, 100, 1000).forEach { item ->
                            FilterChip(
                                selected = goal == item,
                                onClick = { viewModel.setTasbihGoal(item) },
                                label = { Text(if (item == 1000) "Unlimited" else "$item") }
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Vibration feedback", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = vibrationEnabled, onCheckedChange = { viewModel.setTasbihVibration(it) })
                    }
                }
            }

            // Big Counter Display circle
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    )
                    .clickable { viewModel.incrementTasbih() }
                    .drawBehind {
                        // Progress ring
                        val fraction = (count.toFloat() / goal.toFloat()).coerceAtMost(1f)
                        drawArc(
                            color = Color(0xFFD4AF37),
                            startAngle = -90f,
                            sweepAngle = fraction * 360f,
                            useCenter = false,
                            style = Stroke(width = 6.dp.toPx())
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = count.toString(),
                        fontSize = 58.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Goal: ${if (goal == 1000) "∞" else goal.toString()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFD4AF37)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "TAP TO COUNT",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f),
                        letterSpacing = 1.sp
                    )
                }
            }

            // Buttons controls
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = { viewModel.resetTasbih() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hiriiri (Reset)")
                }

                Button(
                    onClick = { showSaveDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Save")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Olkaayi (Save)")
                }
            }

            // Saved Dhikrs history
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Dhikriwwan Olkaayaman (History)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    if (savedDhikrs.isEmpty()) {
                        Text("Dhikriin olkaayame hin jiru.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        savedDhikrs.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(item.label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text("Counted: ${item.count} times", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { viewModel.deleteDhikr(item) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                }
                            }
                            if (idx < savedDhikrs.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Tasbiiha Olkaayi") },
            text = {
                OutlinedTextField(
                    value = dhikrTitle,
                    onValueChange = { dhikrTitle = it },
                    label = { Text("Ibsee (Dhikr title)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveTasbihCount(dhikrTitle)
                    showSaveDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: QuranViewModel) {
    val isDarkTheme by viewModel.darkMode.collectAsStateWithLifecycle()
    val arSize by viewModel.arabicFontSize.collectAsStateWithLifecycle()
    val orSize by viewModel.oromoFontSize.collectAsStateWithLifecycle()
    val downloadOffline by viewModel.audioDownloadSettings.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Qindaa'ina (Settings)") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Muxannoo UI (App preferences)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dark Mode (Dukkana/Ifa)", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = isDarkTheme, onCheckedChange = { viewModel.setDarkMode(it) })
                    }
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Pre-download surah audio", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = downloadOffline, onCheckedChange = { viewModel.setAudioDownloadSettings(it) })
                    }
                }
            }

            // Specs and info card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Clean Architecture Doc", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Qur'aana Afaan Oromo is developed with elite Android Clean Architecture guidelines:\n\n" +
                                "- Data: Built-in local Room database with pre-populated Arabic scriptures & Oromo translations.\n" +
                                "- Repository Pattern: Unifies DAO access and seeds triggers.\n" +
                                "- UI / Presentation: Built with Jetpack Compose & M3 material rules.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Version 1.0.0 (Gold Slate Edition)",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}
