package com.kashish.world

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

@Entity(tableName = "cached_site_config")
data class CachedSiteConfigEntity(
    @PrimaryKey val configKey: String,
    val jsonPayload: String,
    val updatedAtMs: Long
)

@Entity(tableName = "favorite_tracks")
data class FavoriteTrackEntity(
    @PrimaryKey val videoId: String,
    val title: String,
    val artist: String,
    val thumbnail: String,
    val durationText: String,
    val addedAtMs: Long
)

@Entity(tableName = "recent_tracks")
data class RecentTrackEntity(
    @PrimaryKey val videoId: String,
    val title: String,
    val artist: String,
    val thumbnail: String,
    val durationText: String,
    val playedAtMs: Long
)

@Dao
interface NativeAppDao {
    @Query("SELECT * FROM cached_site_config WHERE configKey = :key LIMIT 1")
    suspend fun getConfig(key: String): CachedSiteConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(entity: CachedSiteConfigEntity)

    @Query("SELECT * FROM favorite_tracks ORDER BY addedAtMs DESC")
    fun observeFavorites(): Flow<List<FavoriteTrackEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_tracks WHERE videoId = :videoId)")
    suspend fun isFavorite(videoId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(track: FavoriteTrackEntity)

    @Query("DELETE FROM favorite_tracks WHERE videoId = :videoId")
    suspend fun deleteFavorite(videoId: String)

    @Query("SELECT * FROM recent_tracks ORDER BY playedAtMs DESC LIMIT 30")
    fun observeRecentTracks(): Flow<List<RecentTrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentTrack(track: RecentTrackEntity)
}

@Database(
    entities = [
        CachedSiteConfigEntity::class,
        FavoriteTrackEntity::class,
        RecentTrackEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NativeAppDatabase : RoomDatabase() {
    abstract fun dao(): NativeAppDao

    companion object {
        @Volatile
        private var instance: NativeAppDatabase? = null

        fun getInstance(context: Context): NativeAppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    NativeAppDatabase::class.java,
                    "kashish_native_room.db"
                ).fallbackToDestructiveMigration().build().also { instance = it }
            }
        }
    }
}
