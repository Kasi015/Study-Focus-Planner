package com.example.data.database

import androidx.room.*
import com.example.data.models.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {
    // Todo Items
    @Query("SELECT * FROM todo_items ORDER BY priority DESC, id DESC")
    fun getAllTodoItems(): Flow<List<TodoItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodoItem(item: TodoItem): Long

    @Update
    suspend fun updateTodoItem(item: TodoItem)

    @Delete
    suspend fun deleteTodoItem(item: TodoItem)

    // Planner Blocks
    @Query("SELECT * FROM planner_blocks ORDER BY startTime ASC")
    fun getAllPlannerBlocks(): Flow<List<PlannerBlock>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlannerBlock(block: PlannerBlock): Long

    @Update
    suspend fun updatePlannerBlock(block: PlannerBlock)

    @Delete
    suspend fun deletePlannerBlock(block: PlannerBlock)

    // Goals
    @Query("SELECT * FROM goals ORDER BY id DESC")
    fun getAllGoals(): Flow<List<Goal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: Goal): Long

    @Update
    suspend fun updateGoal(goal: Goal)

    @Delete
    suspend fun deleteGoal(goal: Goal)

    // Community Materials
    @Query("SELECT * FROM community_materials ORDER BY timestamp DESC")
    fun getAllCommunityMaterials(): Flow<List<CommunityMaterial>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityMaterial(material: CommunityMaterial): Long

    @Update
    suspend fun updateCommunityMaterial(material: CommunityMaterial)

    @Delete
    suspend fun deleteCommunityMaterial(material: CommunityMaterial)

    // Study Sessions
    @Query("SELECT * FROM study_sessions ORDER BY date DESC")
    fun getAllStudySessions(): Flow<List<StudySession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudySession(session: StudySession): Long

    // User Stats
    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    fun getUserStatsFlow(): Flow<UserStats?>

    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    suspend fun getUserStats(): UserStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUserStats(stats: UserStats)

    // Achievements
    @Query("SELECT * FROM achievements ORDER BY id ASC")
    fun getAllAchievements(): Flow<List<Achievement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<Achievement>)

    @Update
    suspend fun updateAchievement(achievement: Achievement)
}

@Database(
    entities = [
        TodoItem::class,
        PlannerBlock::class,
        Goal::class,
        CommunityMaterial::class,
        StudySession::class,
        UserStats::class,
        Achievement::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studyDao(): StudyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: android.content.Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "study_focus_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
