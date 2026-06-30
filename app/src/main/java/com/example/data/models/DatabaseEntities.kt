package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todo_items")
data class TodoItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val isCompleted: Boolean = false,
    val priority: Int = 1, // 0 = Low, 1 = Medium, 2 = High
    val dueDate: Long = 0L
)

@Entity(tableName = "planner_blocks")
data class PlannerBlock(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val startTime: String, // e.g., "09:00"
    val endTime: String,   // e.g., "10:30"
    val dayOfWeek: Int,    // 0 = Sunday, 1 = Monday, ..., 6 = Saturday
    val isCompleted: Boolean = false
)

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetHours: Int,
    val completedHours: Float = 0f,
    val notes: String = "",
    val dateCreated: Long = System.currentTimeMillis()
)

@Entity(tableName = "community_materials")
data class CommunityMaterial(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val author: String,
    val title: String,
    val subject: String,
    val content: String,
    val url: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val isLiked: Boolean = false,
    val isDownloaded: Boolean = false
)

@Entity(tableName = "study_sessions")
data class StudySession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val durationSeconds: Long,
    val date: Long = System.currentTimeMillis(),
    val type: String, // "Pomodoro", "Stopwatch"
    val goalId: Long? = null
)

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1, // Single row
    val xp: Int = 0,
    val level: Int = 1,
    val currentStreak: Int = 0,
    val lastStudyDate: Long = 0L,
    val totalStudySeconds: Long = 0L,
    val isLoggedIn: Boolean = false,
    val email: String = "",
    val username: String = "Scholar",
    val registeredUsername: String = "",
    val weeklyStreak: Int = 0,
    val monthlyStreak: Int = 0,
    val yearlyStreak: Int = 0
)

@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey val id: String, // e.g., "first_task", "study_1_hour", "community_post"
    val title: String,
    val description: String,
    val iconName: String,
    val xpReward: Int,
    val isUnlocked: Boolean = false,
    val progress: Int = 0,
    val maxProgress: Int = 1
)
