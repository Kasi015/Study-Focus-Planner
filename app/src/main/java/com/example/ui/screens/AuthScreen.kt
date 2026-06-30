package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.StudyViewModel

@Composable
fun SmartOpenedBook() {
    Box(
        modifier = Modifier
            .size(120.dp)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            
            // Left page of the book
            val leftPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.5f, h * 0.85f)
                cubicTo(w * 0.35f, h * 0.75f, w * 0.15f, h * 0.75f, w * 0.05f, h * 0.8f)
                lineTo(w * 0.05f, h * 0.25f)
                cubicTo(w * 0.15f, h * 0.2f, w * 0.35f, h * 0.2f, w * 0.5f, h * 0.3f)
                close()
            }
            
            // Right page of the book
            val rightPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.5f, h * 0.85f)
                cubicTo(w * 0.65f, h * 0.75f, w * 0.85f, h * 0.75f, w * 0.95f, h * 0.8f)
                lineTo(w * 0.95f, h * 0.25f)
                cubicTo(w * 0.85f, h * 0.2f, w * 0.65f, h * 0.2f, w * 0.5f, h * 0.3f)
                close()
            }
            
            // Draw book pages shadow
            drawPath(
                path = leftPath,
                color = Color.Black.copy(alpha = 0.15f),
                style = androidx.compose.ui.graphics.drawscope.Fill
            )
            drawPath(
                path = rightPath,
                color = Color.Black.copy(alpha = 0.15f),
                style = androidx.compose.ui.graphics.drawscope.Fill
            )
            
            // Main left and right page drawing
            drawPath(
                path = leftPath,
                color = Color(0xFFF1F5F9), // clean light grey/white paper
                style = androidx.compose.ui.graphics.drawscope.Fill
            )
            drawPath(
                path = rightPath,
                color = Color(0xFFE2E8F0), // slightly shaded right page
                style = androidx.compose.ui.graphics.drawscope.Fill
            )
            
            // Draw page borders/outline
            drawPath(
                path = leftPath,
                color = Color(0xFF334155),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
            )
            drawPath(
                path = rightPath,
                color = Color(0xFF334155),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
            )
            
            // Book Spine/Center line
            drawLine(
                color = Color(0xFF0F172A),
                start = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.3f),
                end = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.85f),
                strokeWidth = 4.dp.toPx()
            )
            
            // Draw some "smart lines" (text lines)
            // Left page lines
            drawLine(Color(0xFF94A3B8), Offset(w * 0.12f, h * 0.38f), Offset(w * 0.42f, h * 0.38f), strokeWidth = 2.dp.toPx())
            drawLine(Color(0xFF94A3B8), Offset(w * 0.12f, h * 0.48f), Offset(w * 0.42f, h * 0.48f), strokeWidth = 2.dp.toPx())
            drawLine(Color(0xFF94A3B8), Offset(w * 0.12f, h * 0.58f), Offset(w * 0.35f, h * 0.58f), strokeWidth = 2.dp.toPx())
            
            // Right page lines
            drawLine(Color(0xFF94A3B8), Offset(w * 0.58f, h * 0.38f), Offset(w * 0.88f, h * 0.38f), strokeWidth = 2.dp.toPx())
            drawLine(Color(0xFF94A3B8), Offset(w * 0.58f, h * 0.48f), Offset(w * 0.88f, h * 0.48f), strokeWidth = 2.dp.toPx())
            drawLine(Color(0xFF94A3B8), Offset(w * 0.58f, h * 0.58f), Offset(w * 0.80f, h * 0.58f), strokeWidth = 2.dp.toPx())
            
            // A smart glasses overlay to make it look "smart"!
            // Left glass circle
            drawCircle(
                color = Color(0xFF0EA5E9), // blue glasses
                radius = 12.dp.toPx(),
                center = Offset(w * 0.33f, h * 0.48f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
            )
            // Right glass circle
            drawCircle(
                color = Color(0xFF0EA5E9),
                radius = 12.dp.toPx(),
                center = Offset(w * 0.67f, h * 0.48f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
            )
            // Glasses bridge line
            drawLine(
                color = Color(0xFF0EA5E9),
                start = Offset(w * 0.33f + 12.dp.toPx(), h * 0.48f),
                end = Offset(w * 0.67f - 12.dp.toPx(), h * 0.48f),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    val userStats by viewModel.userStats.collectAsStateWithLifecycle()
    var enteredUsername by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current

    val containerColor = MaterialTheme.colorScheme.background

    // Check if there is already a registered user on this device
    val registeredUser = userStats?.registeredUsername ?: ""

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(containerColor)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Smart opened reading book illustration header
            SmartOpenedBook()

            Text(
                text = "Study Focus Hub",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )

            // Dynamic instructive text based on whether a user is already registered
            val instructionText = if (registeredUser.isBlank()) {
                "Choose a unique username to register your academic profile and begin tracking your study achievements."
            } else {
                "Welcome back! Enter your registered username to log back into your study dashboard."
            }

            Text(
                text = instructionText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Single username input field
            OutlinedTextField(
                value = enteredUsername,
                onValueChange = {
                    enteredUsername = it
                    errorMessage = null
                },
                label = { Text("Enter Username") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Username Icon") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                    }
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_username_input"),
                shape = RoundedCornerShape(12.dp)
            )

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                )
            }

            // Simple login submit button
            Button(
                onClick = {
                    val cleanUsername = enteredUsername.trim()
                    if (cleanUsername.isBlank()) {
                        errorMessage = "Please enter a valid username."
                    } else {
                        viewModel.loginWithUsername(cleanUsername) { error ->
                            errorMessage = error
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("auth_submit_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (registeredUser.isBlank()) "Register & Log In" else "Sign In",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Icon(Icons.Default.ArrowForward, contentDescription = "Submit Arrow")
                }
            }

            // Helpful footnote showing device registration status
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (registeredUser.isBlank()) Icons.Default.Info else Icons.Default.Lock,
                        contentDescription = "Status Icon",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (registeredUser.isBlank()) {
                            "Status: Device unregistered. Any unused name will register."
                        } else {
                            "Status: Locked to user '$registeredUser'"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
