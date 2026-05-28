package com.example.data.database

import androidx.room.*
import com.example.data.model.PlannerTask
import com.example.data.model.SavedNote
import com.example.data.model.UserVaultItem
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedNoteDao {
    @Query("SELECT * FROM saved_notes ORDER BY id DESC")
    fun getAllNotes(): Flow<List<SavedNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: SavedNote)

    @Delete
    suspend fun delete(note: SavedNote)

    @Query("DELETE FROM saved_notes")
    suspend fun deleteAll()
}

@Dao
interface PlannerTaskDao {
    @Query("SELECT * FROM planner_tasks ORDER BY id ASC")
    fun getAllTasks(): Flow<List<PlannerTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: PlannerTask)

    @Update
    suspend fun update(task: PlannerTask)

    @Delete
    suspend fun delete(task: PlannerTask)
}

@Dao
interface UserVaultItemDao {
    @Query("SELECT * FROM user_vault_items ORDER BY id DESC")
    fun getAllVaultItems(): Flow<List<UserVaultItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: UserVaultItem)

    @Delete
    suspend fun delete(item: UserVaultItem)

    @Query("DELETE FROM user_vault_items")
    suspend fun deleteAll()
}

@Database(entities = [SavedNote::class, PlannerTask::class, UserVaultItem::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedNoteDao(): SavedNoteDao
    abstract fun plannerTaskDao(): PlannerTaskDao
    abstract fun userVaultItemDao(): UserVaultItemDao
}

