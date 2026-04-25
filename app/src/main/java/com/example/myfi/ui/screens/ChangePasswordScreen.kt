package com.example.myfi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myfi.ui.AuthTextField
import com.example.myfi.ui.LinearProgressBar
import com.example.myfi.ui.MyFiCard
import com.example.myfi.ui.MyFiDetailTopBar
import com.example.myfi.ui.PrimaryButton
import com.example.myfi.ui.theme.*

@Composable
fun ChangePasswordScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onUpdate: () -> Unit = {},
    onCancel: () -> Unit = {},
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword     by remember { mutableStateOf("Pr3cisi0n!2024") }
    var confirmPassword by remember { mutableStateOf("Pr3cisi0n!2024") }

    // Simple strength: Strong if ≥12 chars + has number
    val strength = when {
        newPassword.length >= 12 && newPassword.any { it.isDigit() } && newPassword.any { !it.isLetterOrDigit() } -> "Strong"
        newPassword.length >= 8  -> "Medium"
        newPassword.isNotEmpty() -> "Weak"
        else -> ""
    }
    val strengthColor = when (strength) {
        "Strong" -> Green500
        "Medium" -> Amber500
        "Weak"   -> Red500
        else     -> Color.Transparent
    }
    val strengthProgress = when (strength) { "Strong" -> 1f; "Medium" -> 0.6f; "Weak" -> 0.3f; else -> 0f }

    val requirements = listOf(
        "At least 12 characters long"           to (newPassword.length >= 12),
        "Contains uppercase & lowercase letters" to (newPassword.any { it.isUpperCase() } && newPassword.any { it.isLowerCase() }),
        "Contains numbers or symbols"           to (newPassword.any { it.isDigit() } || newPassword.any { !it.isLetterOrDigit() }),
    )

    Scaffold(
        modifier = Modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(top = 0.dp, bottom = 0.dp),
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
        ) {
            MyFiDetailTopBar(title = "Change Password", onBack = onBack)

            Spacer(Modifier.height(20.dp))

            // Icon
            Box(
                modifier = Modifier.size(64.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.LockReset, null, tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp))
            }

            Spacer(Modifier.height(16.dp))

            Text("Change Password", style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("Update your credentials to maintain strict account security and data protection.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.extendedColors.textMeta,
                textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 32.dp),
                fontStyle = androidx.compose.ui.text.font.FontStyle.Normal)

            Spacer(Modifier.height(28.dp))

            // Form fields inside a card with top blue accent
            MyFiCard(TextPrimary, 2, modifier = Modifier.padding(horizontal = 16.dp)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Top blue accent line
                    Box(modifier = Modifier.fillMaxWidth().height(3.dp)
                        .clip(RoundedCornerShape(2.dp)).background(Blue700))

                    Spacer(Modifier.height(20.dp))

                    // Current password
                    AuthTextField(label = "Current Password", value = currentPassword,
                        onValueChange = { currentPassword = it },
                        placeholder = "Enter current password", isPassword = true)

                    Spacer(Modifier.height(16.dp))

                    // New password
                    AuthTextField(label = "New Password", value = newPassword,
                        onValueChange = { newPassword = it },
                        placeholder = "Enter new password", isPassword = true)

                    if (strength.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LinearProgressBar(progress = strengthProgress, color = strengthColor,
                                modifier = Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Strength: $strength", style = MaterialTheme.typography.bodySmall,
                            color = strengthColor, fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(Modifier.height(12.dp))

                    // Security requirements box
                    Box(modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Blue700.copy(alpha = 0.06f))
                        .padding(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("SECURITY REQUIREMENTS", style = MaterialTheme.extendedTypography.balanceCardLabel,
                                color = MaterialTheme.colorScheme.primary, letterSpacing = 1.sp)
                            Spacer(Modifier.height(2.dp))
                            requirements.forEach { (text, met) ->
                                Row(verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(if (met) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                        null, tint = if (met) Green500 else MaterialTheme.extendedColors.textMeta,
                                        modifier = Modifier.size(16.dp))
                                    Text(text, style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Confirm password
                    AuthTextField(label = "Confirm New Password", value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        placeholder = "Re-enter new password", isPassword = true)

                    Spacer(Modifier.height(20.dp))

                    PrimaryButton(label = "Update Password", showArrow = false, onClick = onUpdate)

                    Spacer(Modifier.height(10.dp))

                    TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                        Text("Cancel", style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Lock, null, tint = MaterialTheme.extendedColors.textMeta,
                    modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
                Text("Your connection is securely encrypted.", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.extendedColors.textMeta)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ChangePasswordScreenPreview() { MyFiTheme { ChangePasswordScreen() } }