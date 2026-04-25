package com.example.myfi.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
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
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory),
    onSignUp: () -> Unit = {},
    onLogIn: () -> Unit = {},
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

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
                        text = "Login to your Account",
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
                        label = "Login",
                        onClick = {
                            viewModel.login(
                                email = email,
                                password = password,
                                onSuccess = onLogIn,
                                onError = { error ->
                                    Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                                }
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
                                append("Don't have an account yet?  ")
                                withStyle(SpanStyle(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )) { append("Sign Up") }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.extendedColors.textMeta,
                            modifier = Modifier.clickable(onClick = onSignUp)
                        )
                    }
                }
            }
        }
    }
}
