package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CreatorDao {
    @Query("SELECT * FROM creator_profile WHERE id = 1 LIMIT 1")
    fun getProfileFlow(): Flow<CreatorProfile?>

    @Query("SELECT * FROM creator_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfile(): CreatorProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: CreatorProfile)
}

@Dao
interface IdeaDao {
    @Query("SELECT * FROM ideas ORDER BY createdAt DESC")
    fun getAllIdeasFlow(): Flow<List<Idea>>

    @Query("SELECT * FROM ideas WHERE id = :id LIMIT 1")
    fun getIdeaByIdFlow(id: Int): Flow<Idea?>

    @Query("SELECT * FROM ideas WHERE id = :id LIMIT 1")
    suspend fun getIdeaById(id: Int): Idea?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIdea(idea: Idea): Long

    @Update
    suspend fun updateIdea(idea: Idea)

    @Delete
    suspend fun deleteIdea(idea: Idea)

    @Query("DELETE FROM ideas WHERE id = :id")
    suspend fun deleteIdeaById(id: Int)
}

@Dao
interface MediaAssetDao {
    @Query("SELECT * FROM media_assets ORDER BY createdAt DESC")
    fun getAllMediaAssetsFlow(): Flow<List<MediaAsset>>

    @Query("SELECT * FROM media_assets WHERE id = :id LIMIT 1")
    suspend fun getMediaAssetById(id: Int): MediaAsset?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMediaAsset(asset: MediaAsset): Long

    @Query("DELETE FROM media_assets WHERE id = :id")
    suspend fun deleteMediaAssetById(id: Int)
}

@Database(entities = [CreatorProfile::class, Idea::class, MediaAsset::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun creatorDao(): CreatorDao
    abstract fun ideaDao(): IdeaDao
    abstract fun mediaAssetDao(): MediaAssetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "creatormind_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
