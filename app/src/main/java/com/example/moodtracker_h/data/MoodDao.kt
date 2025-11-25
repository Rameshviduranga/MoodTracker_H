package com.example.moodtracker_h.data



import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {
    @Query("SELECT * FROM mood_entries ORDER BY timestamp DESC")
    fun getAllEntries(): Flow<List<MoodEntry>>

    @Insert
    suspend fun insertEntry(entry: MoodEntry)

    @Update
    suspend fun updateEntry(entry: MoodEntry)

    @Delete
    suspend fun deleteEntry(entry: MoodEntry)

    @Query("SELECT * FROM mood_entries WHERE timestamp >= :startDate ORDER BY timestamp DESC")
    fun getEntriesFromLastWeek(startDate: String): Flow<List<MoodEntry>>
}