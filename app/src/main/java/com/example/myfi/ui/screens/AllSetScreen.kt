package com.example.myfi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myfi.ui.LinearProgressBar
import com.example.myfi.ui.MyFiCard
import com.example.myfi.ui.PrimaryButton
import com.example.myfi.ui.theme.Blue700
import com.example.myfi.ui.theme.MyFiTheme
import com.example.myfi.ui.theme.TextPrimary
import com.example.myfi.ui.theme.extendedColors
@Composable
fun AllSetScreen(
    modifier: Modifier = Modifier,
    onGoToDashboard: () -> Unit = {},
) {
    Scaffold(
        modifier = Modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(top = 0.dp, bottom = 0.dp),
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // White card
                MyFiCard(TextPrimary, 2) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Top accent bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Blue700),
                        )

                        Spacer(Modifier.height(28.dp))

                        // Checkmark circle
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onBackground),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }

                        Spacer(Modifier.height(24.dp))

                        Text(
                            text = "Verification\nSuccessful",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = "Connecting to your account\nsecurely...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.extendedColors.textMeta,
                            textAlign = TextAlign.Center,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Normal,
                        )

                        Spacer(Modifier.height(16.dp))

                        // Connecting progress bar (~60% filled)
                        LinearProgressBar(
                            progress = 0.6f,
                            color = Blue700,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )

                        Spacer(Modifier.height(28.dp))

                        PrimaryButton(label = "Go to Dashboard", onClick = onGoToDashboard)
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Security note
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.extendedColors.textMeta,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Secured by Enterprise Grade Encryption",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.extendedColors.textMeta,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun AllSetScreenPreview() {
    MyFiTheme { AllSetScreen() }
}