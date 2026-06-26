package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "couple_profile")
data class CoupleProfile(
    @PrimaryKey val id: Int = 1,
    val myName: String = "Paulo",
    val herName: String = "Caroline",
    val firstMeetingYear: Int = 2025,
    val firstMeetingMonth: Int = 11,
    val firstMeetingDay: Int = 12
)

@Dao
interface CoupleDao {
    @Query("SELECT * FROM couple_profile WHERE id = 1 LIMIT 1")
    fun getProfile(): Flow<CoupleProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: CoupleProfile)
}

@Database(entities = [CoupleProfile::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun coupleDao(): CoupleDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "love_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class CoupleRepository(private val coupleDao: CoupleDao) {
    val profile: Flow<CoupleProfile?> = coupleDao.getProfile()

    suspend fun saveProfile(profile: CoupleProfile) {
        coupleDao.saveProfile(profile)
    }
}
