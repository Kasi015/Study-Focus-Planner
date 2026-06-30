package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.data.database.AppDatabase
import com.example.data.repository.StudyRepository
import com.example.ui.StudyViewModel
import com.example.ui.screens.StudyApp
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.notification.NotificationHelper

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Notification Channel
        NotificationHelper.createNotificationChannel(applicationContext)

        // Initialize Room DB and Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = StudyRepository(database.studyDao())

        // Instantiate ViewModel with simple constructor factory injection
        val viewModel: StudyViewModel by viewModels {
            StudyViewModel.Factory(repository)
        }

        // Collect notification requests from ViewModel and display them as system notifications
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.notificationRequest.collect { (title, message) ->
                    NotificationHelper.postNotification(applicationContext, title, message)
                }
            }
        }

        setContent {
            val isDark by viewModel.isDarkMode.collectAsStateWithLifecycle()
            MyApplicationTheme(darkTheme = isDark) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    StudyApp(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
