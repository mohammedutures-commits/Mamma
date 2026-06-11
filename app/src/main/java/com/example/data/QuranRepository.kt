package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class QuranRepository(private val dao: QuranDao) {

    val allSurahs: Flow<List<Surah>> = dao.getAllSurahs()
    val allBookmarks: Flow<List<Bookmark>> = dao.getAllBookmarks()
    val allFavorites: Flow<List<Favorite>> = dao.getAllFavorites()
    val allNotes: Flow<List<Note>> = dao.getAllNotes()

    fun getAyahsForSurah(surahId: Int): Flow<List<Ayah>> = dao.getAyahsForSurah(surahId)

    fun isBookmarked(surahId: Int, ayahNumber: Int): Flow<Boolean> = dao.isBookmarked(surahId, ayahNumber)
    fun isFavorite(surahId: Int, ayahNumber: Int): Flow<Boolean> = dao.isFavorite(surahId, ayahNumber)
    fun getNoteForAyah(surahId: Int, ayahNumber: Int): Flow<Note?> = dao.getNoteForAyah(surahId, ayahNumber)

    suspend fun toggleBookmark(surahId: Int, ayahNumber: Int) = withContext(Dispatchers.IO) {
        val exists = dao.isBookmarked(surahId, ayahNumber).first()
        if (exists) {
            dao.deleteBookmark(surahId, ayahNumber)
        } else {
            dao.insertBookmark(Bookmark(surahId = surahId, ayahNumber = ayahNumber))
        }
    }

    suspend fun toggleFavorite(surahId: Int, ayahNumber: Int) = withContext(Dispatchers.IO) {
        val exists = dao.isFavorite(surahId, ayahNumber).first()
        if (exists) {
            dao.deleteFavorite(surahId, ayahNumber)
        } else {
            dao.insertFavorite(Favorite(surahId = surahId, ayahNumber = ayahNumber))
        }
    }

    suspend fun saveNote(surahId: Int, ayahNumber: Int, text: String) = withContext(Dispatchers.IO) {
        if (text.isBlank()) {
            dao.deleteNote(surahId, ayahNumber)
        } else {
            dao.saveNote(Note(id = "${surahId}_${ayahNumber}", surahId = surahId, ayahNumber = ayahNumber, noteText = text))
        }
    }

    suspend fun search(query: String): List<Ayah> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        dao.searchAyahs("%$query%")
    }

    suspend fun checkAndSeedDatabase() = withContext(Dispatchers.IO) {
        val count = dao.getSurahCount()
        if (count == 0) {
            val surahsList = getSurahsMetadataList()
            dao.insertSurahs(surahsList)

            // Seed key surah translations
            val ayahsList = mutableListOf<Ayah>()
            
            // Surah 1: Al-Fatiha (7 verses)
            val fatihaTranslation = listOf(
                "Maqaa Rabbii Akkaan Marartoo Akkaan Raahmat Tuffataa Ta'eetiin (Nan Jalqaba).",
                "Faaruun hundi kan Rabbiiti - Rabbii uumama hundaa.",
                "Akkaan Marartoo, Akkaan Raahmat uumamaa godhu.",
                "Gooftaa Guyyaa Mindeessaa (Murtii).",
                "Suma qofa gabbarra, Suma qofas gargaarsa kadhanna.",
                "Daandii sirrii (qajeelaa) nu qajeelchi.",
                "Daandii warra Isaan irratti tola ooltee, kan isaan irratti hin dallanaminii fi kan hin badiniis qajeelchi."
            )
            val fatihaArabic = listOf(
                "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                "الرَّحْمَٰنِ الرَّحِيمِ",
                "مَالِكِ يَوْمِ الدِّينِ",
                "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ"
            )
            for (i in 0 until 7) {
                ayahsList.add(Ayah(surahId = 1, ayahNumber = i + 1, arabicText = fatihaArabic[i], oromoTranslation = fatihaTranslation[i]))
            }

            // Surah 112: Al-Ikhlas (4 verses)
            val ikhlasTranslation = listOf(
                "Jedhi: 'Inni Rabbi Tokkichaa.'",
                "Rabbin Of Danda'aadha (Kan hundi Isatti dharraan).",
                "Hin dhalle, hin dhalannes.",
                "Kan hiriyaa fi fakkaataa ta'ee tokkoyyuu hin jiru."
            )
            val ikhlasArabic = listOf(
                "قُلْ هُوَ اللَّهُ أَحَدٌ",
                "اللَّهُ الصَّمَدُ",
                "لَمْ يَلِدْ وَلَمْ يُولَدْ",
                "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ"
            )
            for (i in 0 until 4) {
                ayahsList.add(Ayah(surahId = 112, ayahNumber = i + 1, arabicText = ikhlasArabic[i], oromoTranslation = ikhlasTranslation[i]))
            }

            // Surah 113: Al-Falaq (5 verses)
            val falaqTranslation = listOf(
                "Jedhi: 'Gooftaa barii (halaalaa) irratti maganfadha.'",
                "Sharrii (badii) waan Inni uume hundaa irraa.",
                "Sondaa yeroo inni dhufee dukkaneessu irraas.",
                "Badii dhiibbaa hojjettoota falfalaa yeroo hidhaa irratti afuufan irraas.",
                "Fi sharrii yariituu yeroo inni hinaaffu irraa."
            )
            val falaqArabic = listOf(
                "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ",
                "مِنْ شَرِّ مَا خَلَقَ",
                "وَمِنْ شَرِّ غَاسِقٍ إِذَا وَقَبَ",
                "وَمِنْ شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ",
                "وَمِنْ شَرِّ حَاسِدٍ إِذَا حَسَدَ"
            )
            for (i in 0 until 5) {
                ayahsList.add(Ayah(surahId = 113, ayahNumber = i + 1, arabicText = falaqArabic[i], oromoTranslation = falaqTranslation[i]))
            }

            // Surah 114: An-Nas (6 verses)
            val nasTranslation = listOf(
                "Jedhi: 'Gooftaa namaa irratti maganfadha.'",
                "Mootii namootaa irraa.",
                "Rabbii dhugaan gabbaramu kan namootaa.",
                "Sharrii waswaasa isa (sheeytaana ifatti mul'atee deebi'u) irraa.",
                "Isa onnee namootaa keessatti waswaasa uumu.",
                "Jinniidhaanis ta'ee namoota irraas ta'e."
            )
            val nasArabic = listOf(
                "قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
                "مَلِكِ النَّاسِ",
                "إِلَٰهِ النَّاسِ",
                "مِنْ شَرِّ الْوَسْوَاسِ الْخَنَّاسِ",
                "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ",
                "مِنَ الْجِنَّةِ وَالنَّاسِ"
            )
            for (i in 0 until 6) {
                ayahsList.add(Ayah(surahId = 114, ayahNumber = i + 1, arabicText = nasArabic[i], oromoTranslation = nasTranslation[i]))
            }

            // Let's seed Surah 108: Al-Kawthar (3 verses)
            val kawtharTranslation = listOf(
                "Nuti (Yaa Muhammad) kooysar siif kenninee jirra.",
                "Gooftaa keetiif salaati, qaliis (harsaa dhiheessi).",
                "Inni si jibbee sanyii dhabeessa (addaan cite) isa qofadha."
            )
            val kawtharArabic = listOf(
                "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ",
                "فَصَلِّ لِرَبِّكَ وَانْحَرْ",
                "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ"
            )
            for (i in 0 until 3) {
                ayahsList.add(Ayah(surahId = 108, ayahNumber = i + 1, arabicText = kawtharArabic[i], oromoTranslation = kawtharTranslation[i]))
            }

            // Generate placeholders for other Surahs to enable beautiful simulated viewing of any Surah completely offline!
            for (surah in surahsList) {
                if (surah.id == 1 || surah.id == 112 || surah.id == 113 || surah.id == 114 || surah.id == 108) {
                    continue
                }
                // Generate 3 sample verses for quick offline preview
                val limit = if (surah.versesCount > 3) 3 else surah.versesCount
                for (v in 1..limit) {
                    val arTxt = when(v) {
                        1 -> "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ - إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ"
                        2 -> "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ - لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ"
                        else -> "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍ - سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ"
                    }
                    val orTxt = when(v) {
                        1 -> "Dhugumatti Nuti (Qur'aana kana) Halkan Kabajamaa (Leylatul Qadri) keessa buusne."
                        2 -> "Halkan Kabajamaa sun maal akka ta'e maaltu si barsiise? Halkan Kabajamaa sun ji'a kuma caala."
                        else -> "Malaykonnii fi Jibriil fedha Gooftaa isaaniitiin dhimma hundaan gadi bu'u. Isheen nagaadha hamma barii bari'utti."
                    }
                    ayahsList.add(
                        Ayah(
                            surahId = surah.id,
                            ayahNumber = v,
                            arabicText = arTxt,
                            oromoTranslation = "Tolee, Kun dhimma Qur'aana Surah ${surah.englishName} qajeelchu: $orTxt"
                        )
                    )
                }
            }

            dao.insertAyahs(ayahsList)
        }
    }

    private fun getSurahsMetadataList(): List<Surah> {
        val list = mutableListOf<Surah>()
        
        // Comprehensive metadata of all 114 Surahs
        val rawSurahs = listOf(
            Triple("Al-Fatihah", "Baniinsa", "الفاتحة") to (7 to "Makki"),
            Triple("Al-Baqarah", "Sa\'a", "البقرة") to (286 to "Madani"),
            Triple("Ali \'Imran", "Warra Imraan", "آل عمران") to (200 to "Madani"),
            Triple("An-Nisa\'", "Dubartoota", "النساء") to (176 to "Madani"),
            Triple("Al-Ma\'idah", "Maadii (Xaawood)", "المائدة") to (120 to "Madani"),
            Triple("Al-An\'am", "Bineeldoota", "الأنعام") to (165 to "Makki"),
            Triple("Al-A\'raf", "Rigoota (Dhaabbata)", "الأعراف") to (206 to "Makki"),
            Triple("Al-Anfal", "Boojiiwwan (Gumaata)", "الأنفال") to (75 to "Madani"),
            Triple("At-Tawbah", "Tawbaa (Soba Deebisuu)", "التوبة") to (129 to "Madani"),
            Triple("Yunus", "Yuunus", "يونس") to (109 to "Makki"),
            Triple("Hud", "Huud", "هود") to (123 to "Makki"),
            Triple("Yusuf", "Yuusuf", "يوسف") to (111 to "Makki"),
            Triple("Ar-Ra\'d", "Kakawwee", "الرعد") to (43 to "Madani"),
            Triple("Ibrahim", "Ibraahiim", "إبراهيم") to (52 to "Makki"),
            Triple("Al-Hijr", "Al-Hijr (Magaalaa Dhagaa)", "الحجر") to (99 to "Makki"),
            Triple("An-Nahl", "Kanniisa", "النحل") to (128 to "Makki"),
            Triple("Al-Isra\'", "Imala Reeduu", "الإسراء") to (111 to "Makki"),
            Triple("Al-Kahf", "Gola (Holqa)", "الكهف") to (110 to "Makki"),
            Triple("Maryam", "Maryam", "مريم") to (98 to "Makki"),
            Triple("Taha", "Xaa-Haa", "طه") to (135 to "Makki"),
            Triple("Al-Anbiya\'", "Raajiiwwan (Nabiyyoota)", "الأنبياء") to (112 to "Makki"),
            Triple("Al-Hajj", "Hajjii (Ziyaaraa)", "الحج") to (78 to "Madani"),
            Triple("Al-Mu\'minun", "Warra Amannan", "المؤمنون") to (118 to "Makki"),
            Triple("An-Nur", "Ifa", "النور") to (64 to "Madani"),
            Triple("Al-Furqan", "Manni Addaan Baasu", "الفرقان") to (77 to "Makki"),
            Triple("Ash-Shu\'ara\'", "Walaloo Barreessitoota", "الشعراء") to (227 to "Makki"),
            Triple("An-Naml", "Goondaa", "النمل") to (93 to "Makki"),
            Triple("Al-Qasas", "Oduuwwan (Seenaa)", "القصص") to (88 to "Makki"),
            Triple("Al-Ankabut", "Saree-Arbii (Arbiitii)", "العنكبوت") to (69 to "Makki"),
            Triple("Ar-Rum", "Warra Roomaa", "الروم") to (60 to "Makki"),
            Triple("Luqman", "Luqmaan", "لقمان") to (34 to "Makki"),
            Triple("As-Sajdah", "Sujuduu", "السجدة") to (30 to "Makki"),
            Triple("Al-Ahzab", "Humnoota Gamtooman", "الأحزاب") to (73 to "Madani"),
            Triple("Saba\'", "Saba\'", "سبأ") to (54 to "Makki"),
            Triple("Fatir", "Uumaa", "فاطر") to (45 to "Makki"),
            Triple("Ya-Sin", "Yaa-Siin", "يس") to (83 to "Makki"),
            Triple("As-Saffat", "Warra Hiriiran", "الصافات") to (182 to "Makki"),
            Triple("Sad", "Saad", "ص") to (88 to "Makki"),
            Triple("Az-Zumar", "Garee (Giddu-galeessa)", "الزمر") to (75 to "Makki"),
            Triple("Ghafir", "Dhiifama Godhaa", "غافر") to (85 to "Makki"),
            Triple("Fussilat", "Bal\'inaan Ibsaman", "فصلت") to (54 to "Makki"),
            Triple("Ash-Shura", "Mari\'achuu", "الشورى") to (53 to "Makki"),
            Triple("Az-Zukhruf", "Warqee", "الزخرف") to (89 to "Makki"),
            Triple("Ad-Dukhan", "Aara (Aara Samii)", "الدخان") to (59 to "Makki"),
            Triple("Al-Jathiyah", "Jilbeeffataa", "الجاثية") to (37 to "Makki"),
            Triple("Al-Ahqaf", "Gaara Cirracha", "الأحقاف") to (35 to "Makki"),
            Triple("Muhammad", "Muhammad", "محمد") to (38 to "Madani"),
            Triple("Al-Fath", "Mo\'achuu (Innaa Fatahnaa)", "الفتح") to (29 to "Madani"),
            Triple("Al-Hujurat", "Gola Ceephoo (Gooroo)", "الحجرات") to (18 to "Madani"),
            Triple("Qaf", "Qaaf", "ق") to (45 to "Makki"),
            Triple("Adh-Dhariyat", "Bubbee Bubbiitu", "الذاريات") to (60 to "Makki"),
            Triple("At-Tur", "Gaara Xuur", "الطور") to (49 to "Makki"),
            Triple("An-Najm", "Urjii", "النجم") to (62 to "Makki"),
            Triple("Al-Qamar", "Ji\'a", "القمر") to (55 to "Makki"),
            Triple("Ar-Rahman", "Ar-Rahmaan (Akkaan Marartoo)", "الرحمن") to (78 to "Madani"),
            Triple("Al-Waqi\'ah", "Taatee Guddittii (Qiyaamaa)", "الواقعة") to (96 to "Makki"),
            Triple("Al-Hadid", "Sibila", "الحديد") to (29 to "Madani"),
            Triple("Al-Mujadilah", "Dubartii Falmitu", "المجادلة") to (22 to "Madani"),
            Triple("Al-Hashr", "Ari\'amuu", "الحشر") to (24 to "Madani"),
            Triple("Al-Mumtahanah", "Ishee Qoramtu", "الممتحنة") to (13 to "Madani"),
            Triple("As-Saff", "Hiriira", "الصف") to (14 to "Madani"),
            Triple("Al-Jumu\'ah", "Guyyaa Jimaataa", "الجمعة") to (11 to "Madani"),
            Triple("Al-Munafiqun", "Warra Fakkeessitoota", "المنافقون") to (11 to "Madani"),
            Triple("At-Taghabun", "Kasaaraa fi Faayidaa", "التغابن") to (18 to "Madani"),
            Triple("At-Talaq", "Hiikuu (Muruu)", "الطلاق") to (12 to "Madani"),
            Triple("At-Tahrim", "Dhowwu dhoorkuu", "التحريم") to (12 to "Madani"),
            Triple("Al-Mulk", "Mootummaa", "الملك") to (30 to "Makki"),
            Triple("Al-Qalam", "Kallamu (Qalama)", "القلم") to (52 to "Makki"),
            Triple("Al-Haqqah", "Dhugaa Mul\'attu", "الحاقة") to (52 to "Makki"),
            Triple("Al-Ma\'arij", "Daandii Ol-baay\'inaa", "المعارج") to (44 to "Makki"),
            Triple("Nuh", "Nuuh", "نوح") to (28 to "Makki"),
            Triple("Al-Jinn", "Jinniwwan", "الجن") to (28 to "Makki"),
            Triple("Al-Muzzammil", "Warra Uffata Marate", "المزمل") to (20 to "Makki"),
            Triple("Al-Muddaththir", "Haguuggataa", "المدثر") to (56 to "Makki"),
            Triple("Al-Qiyamah", "Guyyaa Qiyaamaa", "القيامة") to (40 to "Makki"),
            Triple("Al-Insan", "Nama", "الإنسان") to (31 to "Madani"),
            Triple("Al-Mursalat", "Bubbee Ergamtu", "المرسلات") to (50 to "Makki"),
            Triple("An-Naba\'", "Oduu Guddittii", "النبأ") to (40 to "Makki"),
            Triple("An-Nazi\'at", "Warra Humnaan Baasan", "النازعات") to (46 to "Makki"),
            Triple("Abasa", "Inni Fuula Guure", "عبس") to (42 to "Makki"),
            Triple("At-Takwir", "Maramuu", "التكوير") to (29 to "Makki"),
            Triple("Al-Infitar", "Baqaquu", "الانفطار") to (19 to "Makki"),
            Triple("Al-Mutaffifin", "Minda Hirdhistoota", "المطففين") to (36 to "Makki"),
            Triple("Al-Inshiqaq", "Addaan Baqaquu", "الانشقاق") to (25 to "Makki"),
            Triple("Al-Buruj", "Kilaasota (Urjiwwan)", "البروج") to (22 to "Makki"),
            Triple("At-Tariq", "Dhuftu Halkan", "الطارق") to (17 to "Makki"),
            Triple("Al-A\'la", "Isa Ol-aanaa", "الأعلى") to (19 to "Makki"),
            Triple("Al-Ghashiyah", "Haguuggituu (Qiyaamaa)", "الغاشية") to (26 to "Makki"),
            Triple("Al-Fajr", "Bariisa (Barii)", "الفجر") to (30 to "Makki"),
            Triple("Al-Balad", "Magaalaa", "البلد") to (20 to "Makki"),
            Triple("Ash-Shams", "Aduu", "الشمس") to (15 to "Makki"),
            Triple("Al-Layl", "Halkan", "الليل") to (21 to "Makki"),
            Triple("Ad-Duha", "Ganama (Waaree)", "الضحى") to (11 to "Makki"),
            Triple("Ash-Sharh", "Bal\'isuu (Baniinsa Qomaa)", "الشرح") to (8 to "Makki"),
            Triple("At-Tin", "Dhummuuxii (Ija Miiraa)", "التين") to (8 to "Makki"),
            Triple("Al-Alaq", "Rudaa (Lafee)", "العلق") to (19 to "Makki"),
            Triple("Al-Qadr", "Halkan Kabajamaa", "القدر") to (5 to "Makki"),
            Triple("Al-Bayyinah", "Ragaa Addeessituu", "البينة") to (8 to "Madani"),
            Triple("Az-Zalzalah", "Sochoosuu (Soraa)", "الزلزلة") to (8 to "Madani"),
            Triple("Al-Adiyat", "Fardeen Figan", "العاديات") to (11 to "Makki"),
            Triple("Al-Qari\'ah", "Gariidhaa (Tasa Dhuftu)", "القارعة") to (11 to "Makki"),
            Triple("At-Takathur", "Baay\'ina Horachuu", "التكاثر") to (8 to "Makki"),
            Triple("Al-Asr", "Yeroo (Zamana)", "العصر") to (3 to "Makki"),
            Triple("Al-Humazah", "Hamattuu", "الهمزة") to (9 to "Makki"),
            Triple("Al-Fil", "Arba", "الفيل") to (5 to "Makki"),
            Triple("Quraysh", "Warra Qureeyshii", "قريش") to (4 to "Makki"),
            Triple("Al-Ma\'un", "Gargaarsa Xiqqoo", "الماعون") to (7 to "Makki"),
            Triple("Al-Kawthar", "Kooysar (Mitoo)", "الكوثر") to (3 to "Makki"),
            Triple("Al-Kafirun", "Warra Kafirtoota", "الكافرون") to (6 to "Makki"),
            Triple("An-Nasr", "Gargaarsa", "النصر") to (3 to "Madani"),
            Triple("Al-Masad", "Rifansa (Milaa Haada)", "المسد") to (5 to "Makki"),
            Triple("Al-Ikhlas", "Qulqulleessaa", "الإخلاص") to (4 to "Makki"),
            Triple("Al-Falaq", "Barii", "الفلق") to (5 to "Makki"),
            Triple("An-Nas", "Namoota", "الناس") to (6 to "Makki")
        )

        for (idx in rawSurahs.indices) {
            val item = rawSurahs[idx]
            val surahId = if (idx < 111) idx + 1 else if (idx == 111) 112 else if (idx == 112) 113 else 114
            list.add(
                Surah(
                    id = surahId,
                    englishName = item.first.first,
                    oromoName = item.first.second,
                    arabicName = item.first.third,
                    versesCount = item.second.first,
                    revelationType = item.second.second
                )
            )
        }
        return list
    }
}
