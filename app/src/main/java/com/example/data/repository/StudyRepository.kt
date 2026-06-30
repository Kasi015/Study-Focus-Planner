package com.example.data.repository

import com.example.data.database.StudyDao
import com.example.data.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class StudyRepository(private val studyDao: StudyDao) {

    // Todo Items
    val todoItems: Flow<List<TodoItem>> = studyDao.getAllTodoItems()
    suspend fun insertTodoItem(item: TodoItem) = studyDao.insertTodoItem(item)
    suspend fun updateTodoItem(item: TodoItem) = studyDao.updateTodoItem(item)
    suspend fun deleteTodoItem(item: TodoItem) = studyDao.deleteTodoItem(item)

    // Planner Blocks
    val plannerBlocks: Flow<List<PlannerBlock>> = studyDao.getAllPlannerBlocks()
    suspend fun insertPlannerBlock(block: PlannerBlock) = studyDao.insertPlannerBlock(block)
    suspend fun updatePlannerBlock(block: PlannerBlock) = studyDao.updatePlannerBlock(block)
    suspend fun deletePlannerBlock(block: PlannerBlock) = studyDao.deletePlannerBlock(block)

    // Goals
    val goals: Flow<List<Goal>> = studyDao.getAllGoals()
    suspend fun insertGoal(goal: Goal) = studyDao.insertGoal(goal)
    suspend fun updateGoal(goal: Goal) = studyDao.updateGoal(goal)
    suspend fun deleteGoal(goal: Goal) = studyDao.deleteGoal(goal)

    // Community Materials
    val communityMaterials: Flow<List<CommunityMaterial>> = studyDao.getAllCommunityMaterials()
    suspend fun insertCommunityMaterial(material: CommunityMaterial) = studyDao.insertCommunityMaterial(material)
    suspend fun updateCommunityMaterial(material: CommunityMaterial) = studyDao.updateCommunityMaterial(material)
    suspend fun deleteCommunityMaterial(material: CommunityMaterial) = studyDao.deleteCommunityMaterial(material)

    // Study Sessions
    val studySessions: Flow<List<StudySession>> = studyDao.getAllStudySessions()
    suspend fun insertStudySession(session: StudySession) = studyDao.insertStudySession(session)

    // User Stats
    val userStats: Flow<UserStats?> = studyDao.getUserStatsFlow()
    suspend fun getUserStatsDirect(): UserStats? = studyDao.getUserStats()
    suspend fun saveUserStats(stats: UserStats) = studyDao.insertOrUpdateUserStats(stats)

    // Achievements
    val achievements: Flow<List<Achievement>> = studyDao.getAllAchievements()
    suspend fun updateAchievement(achievement: Achievement) = studyDao.updateAchievement(achievement)

    // Check & initialize basic setup
    suspend fun initializeDatabaseIfEmpty() {
        // Initialize stats if they don't exist
        val stats = studyDao.getUserStats()
        if (stats == null) {
            studyDao.insertOrUpdateUserStats(UserStats())
        }

        // Initialize achievements if they don't exist
        val currentAchievements = studyDao.getAllAchievements().firstOrNull() ?: emptyList()
        if (currentAchievements.isEmpty()) {
            val defaultAchievements = listOf(
                Achievement(
                    id = "first_task",
                    title = "Initiate Growth",
                    description = "Complete your first task in the To-Do list",
                    iconName = "CheckCircle",
                    xpReward = 100
                ),
                Achievement(
                    id = "study_25_min",
                    title = "Deep Focus Master",
                    description = "Complete a 25-minute Pomodoro session",
                    iconName = "Timer",
                    xpReward = 150
                ),
                Achievement(
                    id = "study_1_hour",
                    title = "Academic Athlete",
                    description = "Accrue 1 hour of total study time",
                    iconName = "School",
                    xpReward = 300,
                    maxProgress = 3600 // Track seconds
                ),
                Achievement(
                    id = "create_planner",
                    title = "Master Architect",
                    description = "Create a custom planner schedule block",
                    iconName = "CalendarToday",
                    xpReward = 100
                ),
                Achievement(
                    id = "first_goal",
                    title = "Visionary",
                    description = "Create your first long-term academic goal",
                    iconName = "TrendingUp",
                    xpReward = 120
                ),
                Achievement(
                    id = "community_contributor",
                    title = "Scholar Peer",
                    description = "Share study material or tip with the community",
                    iconName = "Group",
                    xpReward = 200
                )
            )
            studyDao.insertAchievements(defaultAchievements)
        }

        // Pre-populate high quality community materials
        val currentMaterials = studyDao.getAllCommunityMaterials().firstOrNull() ?: emptyList()
        if (currentMaterials.isEmpty()) {
            val sampleMaterials = listOf(
                CommunityMaterial(
                    author = "Alex R. (MIT)",
                    title = "The Feynman Technique for Fast Learning",
                    subject = "Study Techniques",
                    content = "1. Choose a concept you want to learn.\n2. Explain it to a 12-year-old child using simple language.\n3. Identify gaps in your explanation, go back to literature to fill them.\n4. Simplify and use analogies. This is incredibly effective!",
                    likesCount = 42,
                    isLiked = false,
                    isDownloaded = false
                ),
                CommunityMaterial(
                    author = "Sophia Chen",
                    title = "Calculus II - Integration Cheat Sheet",
                    subject = "Mathematics",
                    content = "Summary of Integration by Parts: u*v - integral(v*du). Trig Substitutions: For sqrt(a^2 - x^2), let x = a*sin(theta). For sqrt(a^2 + x^2), let x = a*tan(theta). Remember to always add constant + C for indefinite integrals!",
                    likesCount = 28,
                    isLiked = false,
                    isDownloaded = true
                ),
                CommunityMaterial(
                    author = "Dr. James Miller",
                    title = "Cognitive Load and Spaced Repetition Intervals",
                    subject = "Psychology",
                    content = "To optimize memory retention, use intervals of 1 day, 3 days, 7 days, 16 days, and 35 days. Reviewing right before you are about to forget strengthens the neural connections most effectively.",
                    likesCount = 56,
                    isLiked = false,
                    isDownloaded = false
                )
            )
            for (material in sampleMaterials) {
                studyDao.insertCommunityMaterial(material)
            }
        }
    }
}
