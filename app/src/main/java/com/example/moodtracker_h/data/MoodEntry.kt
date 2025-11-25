package com.example.moodtracker_h.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mood_entries")
data class MoodEntry(
    @PrimaryKey
    val id: Long = System.currentTimeMillis(),
    val mood: String,
    val timestamp: String = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a").format(java.util.Date()),
    val note: String = ""
)