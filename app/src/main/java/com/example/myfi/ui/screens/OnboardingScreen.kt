package com.example.myfi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfi.ui.AuthBrandHeader
import com.example.myfi.ui.AuthTextField
import com.example.myfi.ui.PrimaryButton
import com.example.myfi.ui.theme.extendedColors
import com.example.myfi.ui.viewmodels.ProfileViewModel

@Composable
fun OnboardingScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory),
    onSignUp: () -> Unit = {},
    onLogIn: () -> Unit = {},
) {
    var fullName by remember { mutableStateOf("") }
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Scaffold(
        modifier = Modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(top = 0.dp, bottom = 0.dp),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            AuthBrandHeader(
                appName = "Surveying Expenses",
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
            )

            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(20.dp),
                    )
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(20.dp),
            ) {
                Column {
                    Text(
                        text = "Create an Account",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Secure your financial data today.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.extendedColors.textMeta,
                    )

                    Spacer(Modifier.height(24.dp))

                    AuthTextField(
                        label = "Full Name",
                        value = fullName,
                        onValueChange = { fullName = it },
                        placeholder = "John Doe",
                        leadingIcon = Icons.Outlined.Person,
                    )

                    Spacer(Modifier.height(16.dp))

                    AuthTextField(
                        label = "Email Address",
                        value = email,
                        onValueChange = { email = it },
                        placeholder = "john@company.com",
                        leadingIcon = Icons.Outlined.Email,
                    )

                    Spacer(Modifier.height(16.dp))

                    AuthTextField(
                        label = "Password",
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "••••••••",
                        leadingIcon = Icons.Outlined.Lock,
                        isPassword = true,
                    )

                    Spacer(Modifier.height(24.dp))

                    PrimaryButton(
                        label = "Sign Up",
                        onClick = {
                            viewModel.signUp(
                                name = fullName,
                                email = email,
                                password = password,
                                onSuccess = onSignUp
                            )
                        }
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                append("Already have an account?  ")
                                withStyle(SpanStyle(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )) { append("Log In") }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.extendedColors.textMeta,
                            modifier = Modifier.clickable(onClick = onLogIn)
                        )
                    }
                }
            }
        }
    }
}
