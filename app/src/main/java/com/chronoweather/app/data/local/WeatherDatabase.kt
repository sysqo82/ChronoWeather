package com.chronoweather.app.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    @Query("SELECT * FROM forecast_meta WHERE id = 0")
    fun observeMeta(): Flow<ForecastMetaEntity?>

    @Query("SELECT * FROM forecast_meta WHERE id = 0")
    suspend fun getMeta(): ForecastMetaEntity?

    @Query("SELECT * FROM hourly ORDER BY time")
    fun observeHourly(): Flow<List<HourlyEntity>>

    @Query("SELECT * FROM hourly WHERE time >= :from ORDER BY time LIMIT :limit")
    suspend fun getHourlyFrom(from: Long, limit: Int): List<HourlyEntity>

    @Query("SELECT * FROM daily ORDER BY date")
    fun observeDaily(): Flow<List<DailyEntity>>

    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insertMeta(meta: ForecastMetaEntity)

    @Insert
    suspend fun insertHourly(items: List<HourlyEntity>)

    @Insert
    suspend fun insertDaily(items: List<DailyEntity>)

    @Query("DELETE FROM hourly")
    suspend fun clearHourly()

    @Query("DELETE FROM daily")
    suspend fun clearDaily()

    @Transaction
    suspend fun replaceAll(meta: ForecastMetaEntity, hourly: List<HourlyEntity>, daily: List<DailyEntity>) {
        clearHourly()
        clearDaily()
        insertMeta(meta)
        insertHourly(hourly)
        insertDaily(daily)
    }
}

@Database(
    entities = [ForecastMetaEntity::class, HourlyEntity::class, DailyEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class WeatherDatabase : RoomDatabase() {
    abstract fun dao(): WeatherDao

    companion object {
        fun create(context: Context): WeatherDatabase =
            Room.databaseBuilder(context, WeatherDatabase::class.java, "chronoweather.db").build()
    }
}
