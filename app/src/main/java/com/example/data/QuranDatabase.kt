package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "surahs")
data class Surah(
    @PrimaryKey val id: Int,
    val arabicName: String,
    val englishName: String,
    val oromoName: String,
    val versesCount: Int,
    val revelationType: String // "Makki" or "Madani"
)

@Entity(tableName = "ayahs")
data class Ayah(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val surahId: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val oromoTranslation: String
)

@Entity(tableName = "bookmarks")
data class Bookmark(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val surahId: Int,
    val ayahNumber: Int,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val surahId: Int,
    val ayahNumber: Int,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey val id: String, // format: "surah_ayah"
    val surahId: Int,
    val ayahNumber: Int,
    val noteText: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface QuranDao {
    @Query("SELECT * FROM surahs ORDER BY id ASC")
    fun getAllSurahs(): Flow<List<Surah>>

    @Query("SELECT * FROM surahs WHERE id = :id LIMIT 1")
    suspend fun getSurahById(id: Int): Surah?

    @Query("SELECT * FROM ayahs WHERE surahId = :surahId ORDER BY ayahNumber ASC")
    fun getAyahsForSurah(surahId: Int): Flow<List<Ayah>>

    @Query("SELECT * FROM ayahs WHERE arabicText LIKE :query OR oromoTranslation LIKE :query")
    suspend fun searchAyahs(query: String): List<Ayah>

    // Bookmarks
    @Query("SELECT * FROM bookmarks")
    fun getAllBookmarks(): Flow<List<Bookmark>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: Bookmark)

    @Query("DELETE FROM bookmarks WHERE surahId = :surahId AND ayahNumber = :ayahNumber")
    suspend fun deleteBookmark(surahId: Int, ayahNumber: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE surahId = :surahId AND ayahNumber = :ayahNumber LIMIT 1)")
    fun isBookmarked(surahId: Int, ayahNumber: Int): Flow<Boolean>

    // Favorites
    @Query("SELECT * FROM favorites")
    fun getAllFavorites(): Flow<List<Favorite>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: Favorite)

    @Query("DELETE FROM favorites WHERE surahId = :surahId AND ayahNumber = :ayahNumber")
    suspend fun deleteFavorite(surahId: Int, ayahNumber: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE surahId = :surahId AND ayahNumber = :ayahNumber LIMIT 1)")
    fun isFavorite(surahId: Int, ayahNumber: Int): Flow<Boolean>

    // Notes
    @Query("SELECT * FROM notes")
    fun getAllNotes(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE surahId = :surahId AND ayahNumber = :ayahNumber LIMIT 1")
    fun getNoteForAyah(surahId: Int, ayahNumber: Int): Flow<Note?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveNote(note: Note)

    @Query("DELETE FROM notes WHERE surahId = :surahId AND ayahNumber = :ayahNumber")
    suspend fun deleteNote(surahId: Int, ayahNumber: Int)

    // Setup seeds
    @Query("SELECT COUNT(*) FROM surahs")
    suspend fun getSurahCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurahs(surahs: List<Surah>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<Ayah>)
}

@Database(entities = [Surah::class, Ayah::class, Bookmark::class, Favorite::class, Note::class], version = 1, exportSchema = false)
abstract class QuranDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao

    companion object {
        @Volatile
        private var INSTANCE: QuranDatabase? = null

        fun getDatabase(context: Context): QuranDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    QuranDatabase::class.java,
                    "quran_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
