package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.models.*
import com.example.data.repository.StudyRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// Data classes for study rooms
data class StudyRoom(
    val id: String,
    val name: String,
    val description: String,
    val subject: String,
    val participantCount: Int,
    val isCallActive: Boolean = false,
    val isScreenSharing: Boolean = false,
    val screenShareAuthor: String? = null
)

data class ChatMessage(
    val id: String,
    val author: String,
    val content: String,
    val timestamp: String,
    val isSystem: Boolean = false,
    val fileAttachmentName: String? = null,
    val fileAttachmentSize: String? = null
)

class StudyViewModel(private val repository: StudyRepository) : ViewModel() {

    // Main Flows from DB
    val todoItems: StateFlow<List<TodoItem>> = repository.todoItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val plannerBlocks: StateFlow<List<PlannerBlock>> = repository.plannerBlocks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val goals: StateFlow<List<Goal>> = repository.goals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val communityMaterials: StateFlow<List<CommunityMaterial>> = repository.communityMaterials
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studySessions: StateFlow<List<StudySession>> = repository.studySessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userStats: StateFlow<UserStats?> = repository.userStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val achievements: StateFlow<List<Achievement>> = repository.achievements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Feedback Banner (XP popups, level-up celebration)
    private val _uiEvent = MutableSharedFlow<String>()
    val uiEvent = _uiEvent.asSharedFlow()

    // Notification request SharedFlow to decouple Context from ViewModel
    private val _notificationRequest = MutableSharedFlow<Pair<String, String>>()
    val notificationRequest = _notificationRequest.asSharedFlow()

    fun triggerNotification(title: String, message: String) {
        viewModelScope.launch {
            _notificationRequest.emit(Pair(title, message))
        }
    }

    // Screen navigation state
    private val _currentScreen = MutableStateFlow("timer") // timer, planner, todos, goals, community, profile
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    fun navigateTo(screen: String) {
        _currentScreen.value = screen
    }

    // --- APP-WIDE THEME STATE ---
    private val _isDarkMode = MutableStateFlow(true) // Start with Dark Mode by default
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    // --- AUTHENTICATION STATE & LOGIC ---
    fun loginWithGmail(email: String, username: String) {
        viewModelScope.launch {
            val currentStats = repository.getUserStatsDirect() ?: UserStats()
            val updated = currentStats.copy(
                isLoggedIn = true,
                email = email,
                username = username
            )
            repository.saveUserStats(updated)
            _uiEvent.emit("Successfully logged in with Google as $username!")
            triggerNotification("Google Sign-in Success", "Logged in as $username ($email)")
        }
    }

    fun signup(email: String, username: String) {
        if (email.isBlank() || username.isBlank()) return
        viewModelScope.launch {
            val currentStats = repository.getUserStatsDirect() ?: UserStats()
            val updated = currentStats.copy(
                isLoggedIn = true,
                email = email,
                username = username
            )
            repository.saveUserStats(updated)
            _uiEvent.emit("Welcome, $username! Your account has been created.")
            triggerNotification("Account Created", "Welcome to Study Focus & Planner, $username!")
        }
    }

    fun loginWithUsername(enteredUsername: String, onError: (String) -> Unit) {
        if (enteredUsername.isBlank()) {
            onError("Username cannot be empty.")
            return
        }
        viewModelScope.launch {
            val currentStats = repository.getUserStatsDirect() ?: UserStats()
            val registered = currentStats.registeredUsername
            if (registered.isBlank()) {
                // First-time login: register this unused username!
                val updated = currentStats.copy(
                    isLoggedIn = true,
                    username = enteredUsername,
                    registeredUsername = enteredUsername,
                    email = "$enteredUsername@studyhub.com"
                )
                repository.saveUserStats(updated)
                _uiEvent.emit("Welcome, $enteredUsername! Your account has been registered.")
                triggerNotification("Registration Successful", "Registered and logged in as $enteredUsername")
            } else {
                // Subsequent logins: must match the registered username!
                if (enteredUsername.trim().equals(registered.trim(), ignoreCase = true)) {
                    val updated = currentStats.copy(
                        isLoggedIn = true
                    )
                    repository.saveUserStats(updated)
                    _uiEvent.emit("Welcome back, $registered!")
                    triggerNotification("Login Successful", "Logged in as $registered")
                } else {
                    onError("Only the registered user '$registered' can log in on this device.")
                }
            }
        }
    }

    fun loginWithEmail(email: String) {
        if (email.isBlank()) return
        val extractedUser = email.substringBefore("@")
        viewModelScope.launch {
            val currentStats = repository.getUserStatsDirect() ?: UserStats()
            val updated = currentStats.copy(
                isLoggedIn = true,
                email = email,
                username = extractedUser
            )
            repository.saveUserStats(updated)
            _uiEvent.emit("Welcome back, $extractedUser!")
            triggerNotification("Login Successful", "Signed in as $extractedUser")
        }
    }

    fun updateUsername(newUsername: String) {
        if (newUsername.isBlank()) return
        viewModelScope.launch {
            val currentStats = repository.getUserStatsDirect() ?: UserStats()
            val updated = currentStats.copy(username = newUsername)
            repository.saveUserStats(updated)
            _uiEvent.emit("Username updated to '$newUsername' successfully!")
            triggerNotification("Profile Updated", "Your username was changed to $newUsername.")
        }
    }

    fun logout() {
        viewModelScope.launch {
            val currentStats = repository.getUserStatsDirect() ?: UserStats()
            val updated = currentStats.copy(isLoggedIn = false)
            repository.saveUserStats(updated)
            _uiEvent.emit("Logged out successfully.")
            triggerNotification("Signed Out", "You have signed out of your account.")
        }
    }

    // --- STUDY ROOMS & GROUP CALLS STATE ---
    private val _studyRooms = MutableStateFlow<List<StudyRoom>>(
        listOf(
            StudyRoom("room_kotlin", "Kotlin Mastery Group", "Preparing for Android certificates", "Kotlin", 5),
            StudyRoom("room_chem", "Organic Chem prep", "Ace the midterms tomorrow!", "Chemistry", 3),
            StudyRoom("room_pomodoro", "Silent Pomodoro Room", "Study silently using double timers", "General", 12)
        )
    )
    val studyRooms: StateFlow<List<StudyRoom>> = _studyRooms.asStateFlow()

    private val _activeRoomId = MutableStateFlow<String?>(null)
    val activeRoomId: StateFlow<String?> = _activeRoomId.asStateFlow()

    private val _roomChats = MutableStateFlow<Map<String, List<ChatMessage>>>(
        mapOf(
            "room_kotlin" to listOf(
                ChatMessage("msg1", "Jane", "Welcome everyone! What is everyone working on?", "05:10 PM"),
                ChatMessage("msg2", "John", "Solving some Room Database concurrency problems.", "05:12 PM"),
                ChatMessage("msg3", "Alice", "Writing unit tests using Robolectric. It is very fast!", "05:15 PM")
            ),
            "room_chem" to listOf(
                ChatMessage("msg4", "Bob", "Anyone knows the resonance structures of benzene?", "04:30 PM"),
                ChatMessage("msg5", "Emma", "I can share a quick notes PDF of resonance structures!", "04:35 PM")
            ),
            "room_pomodoro" to listOf(
                ChatMessage("msg6", "System", "Room created. Focus interval started.", "05:00 PM", isSystem = true)
            )
        )
    )
    val roomChats: StateFlow<Map<String, List<ChatMessage>>> = _roomChats.asStateFlow()

    private val _isJoinedCall = MutableStateFlow(false)
    val isJoinedCall: StateFlow<Boolean> = _isJoinedCall.asStateFlow()

    private val _isMyScreenShared = MutableStateFlow(false)
    val isMyScreenShared: StateFlow<Boolean> = _isMyScreenShared.asStateFlow()

    fun createStudyRoom(name: String, description: String, subject: String) {
        if (name.isBlank()) return
        val id = "room_${System.currentTimeMillis()}"
        val newRoom = StudyRoom(id, name, description, subject, 1)
        _studyRooms.value = _studyRooms.value + newRoom
        _roomChats.value = _roomChats.value + (id to listOf(
            ChatMessage("sys_init", "System", "Welcome to $name! Invite peers and start calls/screenshare.", "Just now", isSystem = true)
        ))
        viewModelScope.launch {
            awardXp(30, "Created Study Room: $name")
            _uiEvent.emit("Study Room '$name' created successfully!")
        }
    }

    fun enterRoom(roomId: String?) {
        _activeRoomId.value = roomId
        if (roomId == null) {
            _isJoinedCall.value = false
            _isMyScreenShared.value = false
        }
    }

    fun sendChatMessage(roomId: String, content: String, fileAttachmentName: String? = null, fileAttachmentSize: String? = null) {
        if (content.isBlank() && fileAttachmentName == null) return
        val currentMessages = _roomChats.value[roomId] ?: emptyList()
        val newMessage = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            author = "You (Scholar)",
            content = content,
            timestamp = "Just now",
            fileAttachmentName = fileAttachmentName,
            fileAttachmentSize = fileAttachmentSize
        )
        _roomChats.value = _roomChats.value + (roomId to (currentMessages + newMessage))
        
        if (fileAttachmentName != null) {
            viewModelScope.launch {
                delay(1500)
                val peerMsg = ChatMessage(
                    id = "msg_peer_${System.currentTimeMillis()}",
                    author = "Jane",
                    content = "Thanks for sharing '$fileAttachmentName'! Reviewing it right now.",
                    timestamp = "Just now"
                )
                val updatedMessages = _roomChats.value[roomId] ?: emptyList()
                _roomChats.value = _roomChats.value + (roomId to (updatedMessages + peerMsg))
            }
        }
    }

    fun toggleJoinCall() {
        val current = _isJoinedCall.value
        _isJoinedCall.value = !current
        if (current) {
            _isMyScreenShared.value = false
        }
        val roomId = _activeRoomId.value ?: return
        _studyRooms.value = _studyRooms.value.map { room ->
            if (room.id == roomId) {
                room.copy(
                    participantCount = if (!current) room.participantCount + 1 else Math.max(1, room.participantCount - 1),
                    isCallActive = !current
                )
            } else room
        }
    }

    fun toggleScreenshare() {
        if (!_isJoinedCall.value) return
        val current = _isMyScreenShared.value
        _isMyScreenShared.value = !current
        
        val roomId = _activeRoomId.value ?: return
        _studyRooms.value = _studyRooms.value.map { room ->
            if (room.id == roomId) {
                room.copy(
                    isScreenSharing = !current,
                    screenShareAuthor = if (!current) "You (Scholar)" else null
                )
            } else room
        }
        
        viewModelScope.launch {
            if (!current) {
                _uiEvent.emit("You started screensharing in the group call.")
            } else {
                _uiEvent.emit("Screensharing stopped.")
            }
        }
    }

    // --- TIMER & CUSTOM FOCUS TIMER LOCAL STATE ---
    private var timerJob: Job? = null
    private var focusTimerJob: Job? = null

    // Focus Timer (Pomodoro) States
    private val _timerDurationSeconds = MutableStateFlow(25 * 60L) // Default 25 min
    val timerDurationSeconds = _timerDurationSeconds.asStateFlow()

    private val _timerTimeLeft = MutableStateFlow(25 * 60L)
    val timerTimeLeft = _timerTimeLeft.asStateFlow()

    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning = _isTimerRunning.asStateFlow()

    private val _timerMode = MutableStateFlow("Study") // "Study", "Break"
    val timerMode = _timerMode.asStateFlow()

    // Focus Timer (Custom Focus Timer Countdown) States
    private val _focusTimerDurationSeconds = MutableStateFlow(10 * 60L) // Default 10 min
    val focusTimerDurationSeconds = _focusTimerDurationSeconds.asStateFlow()

    private val _focusTimerTimeLeft = MutableStateFlow(10 * 60L)
    val focusTimerTimeLeft = _focusTimerTimeLeft.asStateFlow()

    private val _isFocusTimerRunning = MutableStateFlow(false)
    val isFocusTimerRunning = _isFocusTimerRunning.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initializeDatabaseIfEmpty()
        }
    }

    // --- TIMERS LOGIC ---

    fun setTimerDuration(minutes: Int) {
        stopTimer()
        _timerDurationSeconds.value = minutes * 60L
        _timerTimeLeft.value = minutes * 60L
    }

    fun startTimer() {
        if (_isTimerRunning.value) return
        pauseFocusTimer() // Pause Focus Timer if running

        _isTimerRunning.value = true
        timerJob = viewModelScope.launch {
            while (_timerTimeLeft.value > 0) {
                delay(1000)
                _timerTimeLeft.value -= 1
            }
            onTimerComplete()
        }
    }

    fun pauseTimer() {
        _isTimerRunning.value = false
        timerJob?.cancel()
    }

    fun stopTimer() {
        pauseTimer()
        _timerTimeLeft.value = _timerDurationSeconds.value
    }

    private suspend fun onTimerComplete() {
        _isTimerRunning.value = false
        val completedDuration = _timerDurationSeconds.value
        val mode = _timerMode.value

        if (mode == "Study") {
            // Log study session
            repository.insertStudySession(
                StudySession(
                    durationSeconds = completedDuration,
                    type = "Pomodoro"
                )
            )

            // Award XP
            val xpEarned = (completedDuration / 60) * 10 // 10 XP per minute
            awardXp(xpEarned.toInt(), "Completed a $mode session!")

            // Update stats
            updateStudyTimeStats(completedDuration)

            // Check achievements
            if (completedDuration >= 25 * 60) {
                unlockAchievement("study_25_min")
            }

            // Toggle to Break Mode automatically
            _timerMode.value = "Break"
            _timerDurationSeconds.value = 5 * 60L // 5 min break
            _timerTimeLeft.value = 5 * 60L
            _uiEvent.emit("Study session complete! Time for a short break.")
            triggerNotification("Pomodoro Complete ⏰", "Excellent job! Time for a well-deserved 5-minute break.")
        } else {
            // Break completed
            _timerMode.value = "Study"
            _timerDurationSeconds.value = 25 * 60L
            _timerTimeLeft.value = 25 * 60L
            _uiEvent.emit("Break over! Let's focus again.")
            triggerNotification("Break Finished ⚡", "Ready to focus? Let's begin the next Pomodoro session.")
        }
    }

    // Custom Focus Timer Logic
    fun setFocusTimerDuration(minutes: Int) {
        stopFocusTimer()
        _focusTimerDurationSeconds.value = minutes * 60L
        _focusTimerTimeLeft.value = minutes * 60L
    }

    fun startFocusTimer() {
        if (_isFocusTimerRunning.value) return
        pauseTimer() // Pause Pomodoro Timer if running

        _isFocusTimerRunning.value = true
        focusTimerJob = viewModelScope.launch {
            while (_focusTimerTimeLeft.value > 0) {
                delay(1000)
                _focusTimerTimeLeft.value -= 1
            }
            onFocusTimerComplete()
        }
    }

    fun pauseFocusTimer() {
        _isFocusTimerRunning.value = false
        focusTimerJob?.cancel()
    }

    fun stopFocusTimer() {
        pauseFocusTimer()
        _focusTimerTimeLeft.value = _focusTimerDurationSeconds.value
    }

    private suspend fun onFocusTimerComplete() {
        _isFocusTimerRunning.value = false
        val completedDuration = _focusTimerDurationSeconds.value
        
        repository.insertStudySession(
            StudySession(
                durationSeconds = completedDuration,
                type = "Custom Focus Timer"
            )
        )

        val xpEarned = (completedDuration / 60) * 5 // 5 XP per minute
        awardXp(xpEarned.toInt(), "Focused for ${completedDuration / 60} min!")
        updateStudyTimeStats(completedDuration)
        _uiEvent.emit("Custom focus countdown complete! Great job!")
        triggerNotification("Focus Session Complete 🎯", "Successfully focused for ${completedDuration / 60} minutes! Rewards awarded.")
        _focusTimerTimeLeft.value = _focusTimerDurationSeconds.value
    }


    // --- TO-DO LIST LOGIC ---

    fun addTodoItem(title: String, priority: Int) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.insertTodoItem(
                TodoItem(
                    title = title,
                    priority = priority,
                    dueDate = System.currentTimeMillis()
                )
            )
            _uiEvent.emit("Task created successfully.")
            triggerNotification("Task Reminder Set", "Don't forget to complete: $title")
        }
    }

    fun toggleTodoCompleted(item: TodoItem) {
        viewModelScope.launch {
            val updated = item.copy(isCompleted = !item.isCompleted)
            repository.updateTodoItem(updated)

            if (updated.isCompleted) {
                awardXp(25, "Completed Task: ${item.title}")
                unlockAchievement("first_task")
                triggerNotification("Task Completed 🎉", "Outstanding! You finished: ${item.title}")
            }
        }
    }

    fun deleteTodoItem(item: TodoItem) {
        viewModelScope.launch {
            repository.deleteTodoItem(item)
        }
    }


    // --- SCHEDULE PLANNER LOGIC ---

    fun addPlannerBlock(title: String, startTime: String, endTime: String, dayOfWeek: Int) {
        if (title.isBlank() || startTime.isBlank() || endTime.isBlank()) return
        viewModelScope.launch {
            repository.insertPlannerBlock(
                PlannerBlock(
                    title = title,
                    startTime = startTime,
                    endTime = endTime,
                    dayOfWeek = dayOfWeek
                )
            )
            awardXp(20, "Schedule Block Planned!")
            unlockAchievement("create_planner")
            _uiEvent.emit("Planner block scheduled!")
        }
    }

    fun togglePlannerBlockCompleted(block: PlannerBlock) {
        viewModelScope.launch {
            val updated = block.copy(isCompleted = !block.isCompleted)
            repository.updatePlannerBlock(updated)
            if (updated.isCompleted) {
                awardXp(30, "Completed schedule block: ${block.title}")
            }
        }
    }

    fun deletePlannerBlock(block: PlannerBlock) {
        viewModelScope.launch {
            repository.deletePlannerBlock(block)
        }
    }


    // --- LONG-TERM GOALS LOGIC ---

    fun addGoal(title: String, targetHours: Int, notes: String) {
        if (title.isBlank() || targetHours <= 0) return
        viewModelScope.launch {
            repository.insertGoal(
                Goal(
                    title = title,
                    targetHours = targetHours,
                    notes = notes
                )
            )
            awardXp(50, "Long-term Goal Envisioned!")
            unlockAchievement("first_goal")
            _uiEvent.emit("Goal set: Focus on $title!")
        }
    }

    fun incrementGoalProgress(goal: Goal, hours: Float) {
        viewModelScope.launch {
            val newProgress = Math.min(goal.targetHours.toFloat(), goal.completedHours + hours)
            val updated = goal.copy(completedHours = newProgress)
            repository.updateGoal(updated)

            val xpGranted = (hours * 20).toInt()
            awardXp(xpGranted, "Logged study hours to Goal!")

            if (newProgress >= goal.targetHours) {
                awardXp(200, "Goal Fully Achieved: ${goal.title}!")
                _uiEvent.emit("🎉 Congratulations! Goal Achieved: ${goal.title}")
            }
        }
    }

    fun deleteGoal(goal: Goal) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }


    // --- SOCIAL COMMUNITY LOGIC (STUDY ROOM / SHARED MATERIALS) ---

    fun uploadCommunityMaterial(title: String, subject: String, content: String) {
        if (title.isBlank() || subject.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            repository.insertCommunityMaterial(
                CommunityMaterial(
                    author = "You (Scholar)",
                    title = title,
                    subject = subject,
                    content = content
                )
            )
            awardXp(60, "Shared learning resource with community!")
            unlockAchievement("community_contributor")
            _uiEvent.emit("Material uploaded to Scholar Peer hub!")
        }
    }

    fun toggleLikeMaterial(material: CommunityMaterial) {
        viewModelScope.launch {
            val liked = !material.isLiked
            val countChange = if (liked) 1 else -1
            val updated = material.copy(
                isLiked = liked,
                likesCount = material.likesCount + countChange
            )
            repository.updateCommunityMaterial(updated)
            if (liked) {
                _uiEvent.emit("Liked: ${material.title}")
            }
        }
    }

    fun downloadMaterial(material: CommunityMaterial) {
        viewModelScope.launch {
            val updated = material.copy(isDownloaded = true)
            repository.updateCommunityMaterial(updated)
            _uiEvent.emit("Downloaded resource locally: ${material.title}")
        }
    }


    // --- GAMIFICATION / USER PROGRESS LOGIC ---

    private suspend fun awardXp(amount: Int, reason: String) {
        val currentStats = repository.getUserStatsDirect() ?: UserStats()
        val newXp = currentStats.xp + amount

        // Calculate Level: 500 XP per level
        val currentLevel = currentStats.level
        val newLevel = (newXp / 500) + 1

        val updatedStats = currentStats.copy(
            xp = newXp,
            level = newLevel
        )
        repository.saveUserStats(updatedStats)

        // Trigger Event
        if (newLevel > currentLevel) {
            _uiEvent.emit("🎉 LEVEL UP! You reached Level $newLevel! +$amount XP ($reason)")
        } else {
            _uiEvent.emit("+$amount XP: $reason")
        }
    }

    private suspend fun updateStudyTimeStats(seconds: Long) {
        val currentStats = repository.getUserStatsDirect() ?: UserStats()
        val newTotalSeconds = currentStats.totalStudySeconds + seconds

        val now = System.currentTimeMillis()
        val lastStudy = currentStats.lastStudyDate

        val calNow = java.util.Calendar.getInstance().apply { timeInMillis = now }
        val calLast = java.util.Calendar.getInstance().apply { timeInMillis = lastStudy }

        // Daily streak
        var daily = currentStats.currentStreak
        if (lastStudy == 0L) {
            daily = 1
        } else {
            val diffMs = now - lastStudy
            val diffDays = diffMs / (1000 * 60 * 60 * 24)
            if (diffDays == 1L) {
                daily += 1
            } else if (diffDays > 1L) {
                daily = 1
            }
        }

        // Weekly streak
        var weekly = currentStats.weeklyStreak
        if (lastStudy == 0L) {
            weekly = 1
        } else {
            val weekNow = calNow.get(java.util.Calendar.WEEK_OF_YEAR)
            val weekLast = calLast.get(java.util.Calendar.WEEK_OF_YEAR)
            val yearNow = calNow.get(java.util.Calendar.YEAR)
            val yearLast = calLast.get(java.util.Calendar.YEAR)
            
            val diffWeeks = (yearNow - yearLast) * 52 + (weekNow - weekLast)
            if (diffWeeks == 1) {
                weekly += 1
            } else if (diffWeeks > 1) {
                weekly = 1
            } else if (diffWeeks < 0) {
                weekly = 1
            }
        }

        // Monthly streak
        var monthly = currentStats.monthlyStreak
        if (lastStudy == 0L) {
            monthly = 1
        } else {
            val monthNow = calNow.get(java.util.Calendar.MONTH)
            val monthLast = calLast.get(java.util.Calendar.MONTH)
            val yearNow = calNow.get(java.util.Calendar.YEAR)
            val yearLast = calLast.get(java.util.Calendar.YEAR)
            
            val diffMonths = (yearNow - yearLast) * 12 + (monthNow - monthLast)
            if (diffMonths == 1) {
                monthly += 1
            } else if (diffMonths > 1) {
                monthly = 1
            } else if (diffMonths < 0) {
                monthly = 1
            }
        }

        // Yearly streak
        var yearly = currentStats.yearlyStreak
        if (lastStudy == 0L) {
            yearly = 1
        } else {
            val yearNow = calNow.get(java.util.Calendar.YEAR)
            val yearLast = calLast.get(java.util.Calendar.YEAR)
            
            val diffYears = yearNow - yearLast
            if (diffYears == 1) {
                yearly += 1
            } else if (diffYears > 1) {
                yearly = 1
            } else if (diffYears < 0) {
                yearly = 1
            }
        }

        val updatedStats = currentStats.copy(
            totalStudySeconds = newTotalSeconds,
            lastStudyDate = now,
            currentStreak = daily,
            weeklyStreak = weekly,
            monthlyStreak = monthly,
            yearlyStreak = yearly
        )
        repository.saveUserStats(updatedStats)

        // Check hour-tracker achievement
        updateAchievementProgress("study_1_hour", newTotalSeconds.toInt())
    }

    private suspend fun unlockAchievement(id: String) {
        val list = achievements.value
        val ach = list.find { it.id == id }
        if (ach != null && !ach.isUnlocked) {
            val updated = ach.copy(isUnlocked = true, progress = ach.maxProgress)
            repository.updateAchievement(updated)
            awardXp(ach.xpReward, "Unlocked Achievement: ${ach.title}")
        }
    }

    private suspend fun updateAchievementProgress(id: String, progress: Int) {
        val list = achievements.value
        val ach = list.find { it.id == id }
        if (ach != null && !ach.isUnlocked) {
            val newProgress = Math.min(ach.maxProgress, progress)
            var isUnlockedNow = false
            if (newProgress >= ach.maxProgress) {
                isUnlockedNow = true
            }

            val updated = ach.copy(progress = newProgress, isUnlocked = isUnlockedNow)
            repository.updateAchievement(updated)

            if (isUnlockedNow) {
                awardXp(ach.xpReward, "Unlocked Achievement: ${ach.title}")
            }
        }
    }


    // --- VIEWMODEL FACTORY ---

    class Factory(private val repository: StudyRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(StudyViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return StudyViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
