package com.example.telegramkeyboard.ui

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.telegramkeyboard.common.AuthState
import com.example.telegramkeyboard.telegramengine.TdLibEngine

@Composable
fun SetupWizardScreen(
    tdLibEngine: TdLibEngine,
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    var currentStep by remember { mutableIntStateOf(1) }
    val authState by tdLibEngine.authState.collectAsState()

    var apiId by remember { mutableStateOf("2040000") }
    var apiHash by remember { mutableStateOf("b18441a1ed609e10b2a8d56a310c9d0d") }
    var phoneNumber by remember { mutableStateOf("+989120000000") }
    var loginCode by remember { mutableStateOf("") }
    var twoFactorPassword by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var testText by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Color(0xFF0F172A)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Progress Indicator
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Telegram AI Keyboard",
                        color = Color(0xFF38BDF8),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Step $currentStep / 5",
                        color = Color(0xFF94A3B8),
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { currentStep / 5f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(0xFF0284C7),
                    trackColor = Color(0xFF334155)
                )
            }

            // Step Content Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                when (currentStep) {
                    1 -> {
                        // Step 1: API ID & Hash
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VpnKey,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "Enter Telegram Credentials",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Obtain your API ID and API HASH from my.telegram.org. Default values are pre-filled for easy testing.",
                                color = Color(0xFF94A3B8),
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )

                            OutlinedTextField(
                                value = apiId,
                                onValueChange = { apiId = it },
                                label = { Text("API ID", color = Color(0xFF94A3B8)) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF0284C7),
                                    unfocusedBorderColor = Color(0xFF334155),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = apiHash,
                                onValueChange = { apiHash = it },
                                label = { Text("API HASH", color = Color(0xFF94A3B8)) },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF0284C7),
                                    unfocusedBorderColor = Color(0xFF334155),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    2 -> {
                        // Step 2: Phone & Verification Code / 2FA
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "Telegram Authentication",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )

                            if (authState != AuthState.WAITING_FOR_CODE && authState != AuthState.WAITING_FOR_PASSWORD) {
                                Text(
                                    text = "Enter your phone number (e.g. +98912... or +1...). Verification code will be sent to your Telegram app.",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                                OutlinedTextField(
                                    value = phoneNumber,
                                    onValueChange = { phoneNumber = it },
                                    label = { Text("Phone Number (+98... / +1...)", color = Color(0xFF94A3B8)) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF0284C7),
                                        unfocusedBorderColor = Color(0xFF334155),
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else if (authState == AuthState.WAITING_FOR_CODE) {
                                Text(
                                    text = "Enter the verification code sent to your Telegram app or SMS.",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                                OutlinedTextField(
                                    value = loginCode,
                                    onValueChange = { loginCode = it },
                                    label = { Text("Verification Code (e.g. 54321)", color = Color(0xFF94A3B8)) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF0284C7),
                                        unfocusedBorderColor = Color(0xFF334155),
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                TextButton(
                                    onClick = {
                                        isLoading = true
                                        tdLibEngine.resendCode { success, msg ->
                                            isLoading = false
                                            if (success) {
                                                statusMessage = "کد مجدداً ارسال شد."
                                            } else {
                                                errorMessage = msg
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF38BDF8))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Resend Code", color = Color(0xFF38BDF8))
                                }
                            } else if (authState == AuthState.WAITING_FOR_PASSWORD) {
                                Text(
                                    text = "Your account is protected by Telegram Two-Step Verification. Enter your Cloud Password.",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                                OutlinedTextField(
                                    value = twoFactorPassword,
                                    onValueChange = { twoFactorPassword = it },
                                    label = { Text("Cloud Password", color = Color(0xFF94A3B8)) },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF0284C7),
                                        unfocusedBorderColor = Color(0xFF334155),
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (isLoading) {
                                CircularProgressIndicator(color = Color(0xFF0284C7), modifier = Modifier.size(32.dp))
                            }

                            statusMessage?.let {
                                Text(text = it, color = Color(0xFF10B981), fontSize = 13.sp)
                            }

                            errorMessage?.let {
                                Text(text = it, color = Color(0xFFEF4444), fontSize = 13.sp, textAlign = TextAlign.Center)
                            }
                        }
                    }
                    3 -> {
                        // Step 3: Enable IME Keyboard
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Keyboard,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "Enable Keyboard",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Enable Telegram AI Keyboard in system settings and switch your active keyboard.",
                                color = Color(0xFF94A3B8),
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )

                            Button(
                                onClick = {
                                    context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("1. Enable in Settings")
                            }

                            Button(
                                onClick = {
                                    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                    imm?.showInputMethodPicker()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.TouchApp, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("2. Select Telegram AI Keyboard")
                            }
                        }
                    }
                    4 -> {
                        // Step 4: Enable Accessibility for Chat Detection
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "Chat Detection Service",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Grant Accessibility Service permission to automatically detect active Telegram conversations.",
                                color = Color(0xFF94A3B8),
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )

                            Button(
                                onClick = {
                                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.AccessibilityNew, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Grant Accessibility Access")
                            }
                        }
                    }
                    5 -> {
                        // Step 5: Test Field & Complete
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "Setup Complete!",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tap the input field below to test your Telegram AI Keyboard. Use the button to switch keyboards if needed.",
                                color = Color(0xFF94A3B8),
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )

                            OutlinedTextField(
                                value = testText,
                                onValueChange = { testText = it },
                                placeholder = { Text("Tap here to open active keyboard...", color = Color(0xFF64748B)) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF10B981),
                                    unfocusedBorderColor = Color(0xFF334155),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                                    imm?.showInputMethodPicker()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Keyboard, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Switch Input Method (IME Picker)")
                            }
                        }
                    }
                }
            }

            // Bottom Navigation Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (currentStep > 1) {
                    TextButton(onClick = {
                        errorMessage = null
                        statusMessage = null
                        currentStep--
                    }) {
                        Text("Back", color = Color(0xFF94A3B8))
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Button(
                    onClick = {
                        errorMessage = null
                        statusMessage = null
                        when (currentStep) {
                            1 -> {
                                if (apiId.isNotBlank() && apiHash.isNotBlank()) {
                                    tdLibEngine.setApiCredentials(apiId, apiHash)
                                    currentStep = 2
                                } else {
                                    errorMessage = "Please enter API ID and API Hash"
                                }
                            }
                            2 -> {
                                if (authState != AuthState.WAITING_FOR_CODE && authState != AuthState.WAITING_FOR_PASSWORD) {
                                    if (phoneNumber.isNotBlank()) {
                                        isLoading = true
                                        tdLibEngine.submitPhoneNumber(phoneNumber) { success, err ->
                                            isLoading = false
                                            if (success) {
                                                statusMessage = "کد تایید ارسال شد! لطفاً تلگرام خود را چک کنید."
                                            } else {
                                                errorMessage = err
                                            }
                                        }
                                    } else {
                                        errorMessage = "لطفاً شماره تلفن همراه را وارد کنید"
                                    }
                                } else if (authState == AuthState.WAITING_FOR_CODE) {
                                    if (loginCode.isNotBlank()) {
                                        isLoading = true
                                        tdLibEngine.verifyCode(loginCode) { success, err ->
                                            isLoading = false
                                            if (success) {
                                                currentStep = 3
                                            } else if (err == "PASSWORD_NEEDED") {
                                                statusMessage = "اکانت شما دارای رمز عبور است."
                                            } else {
                                                errorMessage = err ?: "کد تایید اشتباه است"
                                            }
                                        }
                                    } else {
                                        errorMessage = "لطفاً کد ۵ رقمی را وارد کنید"
                                    }
                                } else if (authState == AuthState.WAITING_FOR_PASSWORD) {
                                    if (twoFactorPassword.isNotBlank()) {
                                        isLoading = true
                                        tdLibEngine.verifyPassword(twoFactorPassword) { success, err ->
                                            isLoading = false
                                            if (success) {
                                                currentStep = 3
                                            } else {
                                                errorMessage = err ?: "رمز عبور نادرست است"
                                            }
                                        }
                                    }
                                }
                            }
                            3 -> currentStep = 4
                            4 -> currentStep = 5
                            5 -> onComplete()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                ) {
                    Text(if (currentStep == 5) "Finish" else "Continue")
                }
            }
        }
    }
}
