package com.example.myfi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myfi.ui.AuthBrandHeader
import com.example.myfi.ui.MyFiCard
import com.example.myfi.ui.OtpInputRow
import com.example.myfi.ui.PrimaryButton
import com.example.myfi.ui.theme.Grey50
import com.example.myfi.ui.theme.MyFiTheme
import com.example.myfi.ui.theme.TextPrimary
import com.example.myfi.ui.theme.extendedColors

@Composable
fun VerifyEmailScreen(
    email: String = "professional@example.com",
    modifier: Modifier = Modifier,
    onVerify: () -> Unit = {},
    onResendCode: () -> Unit = {},
    onReturnToLogin: () -> Unit = {},
) {
    var otpCode by remember { mutableStateOf("") }

    Scaffold(
        modifier = Modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(top = 0.dp, bottom = 0.dp),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(40.dp))

            AuthBrandHeader(
                appName = "Surveying Expenses",
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )

            Spacer(Modifier.height(40.dp))

            // White card
            MyFiCard(TextPrimary, 2) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Icon circle
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.MarkEmailRead,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp),
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Text(
                        text = "Verify your identity",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = buildAnnotatedString {
                            append("We've sent a 6-digit security code\nto\n")
                            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface)) {
                                append(email)
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.extendedColors.textMeta,
                        textAlign = TextAlign.Center,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Normal,
                    )

                    Spacer(Modifier.height(24.dp))

                    OtpInputRow(code = otpCode)

                    Spacer(Modifier.height(24.dp))

                    PrimaryButton(label = "Verify Code", onClick = onVerify)

                    Spacer(Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.Center) {
                        Text(
                            text = buildAnnotatedString {
                                append("Didn't receive the code?  ")
                                withStyle(SpanStyle(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )) { append("Resend code") }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.extendedColors.textMeta,
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Return to login
            TextButton(onClick = onReturnToLogin) {
                Icon(Icons.Outlined.ArrowBack, null,
                    tint = MaterialTheme.extendedColors.textMeta, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Return to login",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.extendedColors.textMeta,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Normal)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun VerifyEmailScreenPreview() {
    MyFiTheme { VerifyEmailScreen() }
}