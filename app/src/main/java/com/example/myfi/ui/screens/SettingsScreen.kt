package com.example.myfi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myfi.R
import com.example.myfi.ui.MyFiCard
import com.example.myfi.ui.MyFiTopBar
import com.example.myfi.ui.theme.*
import com.example.myfi.ui.viewmodels.ProfileViewModel

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory),
    onSignOut: () -> Unit = {},
    onBiometrics: () -> Unit = {},
    onChangePassword: () -> Unit = {},
) {
    val currentProfile by viewModel.currentLoggedInProfile.collectAsState()
    var biometricsEnabled by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 60.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        MyFiTopBar(title = "Sovereign Ledger")

        // Profile card
        MyFiCard(TextPrimary, 2, modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2D6A5A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Person,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column {
                        Text(
                            currentProfile?.name ?: "Guest",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        if (currentProfile?.proMember == true) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Green500.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    "PRO MEMBER",
                                    style = MaterialTheme.extendedTypography.badgeText,
                                    color = Green500
                                )
                            }
                        }
                    }
                }
                Icon(
                    Icons.Outlined.ChevronRight,
                    null,
                    tint = MaterialTheme.extendedColors.textMeta
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Quick tiles
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MyFiCard(Grey50, 0, modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painterResource(R.drawable.budgets),
                            null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(
                        "Default Ledger",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.extendedColors.textMeta,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Text(
                        "Main Savings",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Blue700)
                    .padding(14.dp)
            ) {
                Column {
                    Icon(
                        Icons.Outlined.AutoAwesome,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Upgrade to Sovereign Executive",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Security & Access
        SettingsSectionLabel("SECURITY & ACCESS")
        SettingsGroupCard {
            SettingsToggleRow(
                iconResource = R.drawable.biometrics, title = "Biometrics",
                subtitle = "FaceID or TouchID Enabled",
                checked = biometricsEnabled, onToggle = {
                    biometricsEnabled = it
                    if (biometricsEnabled) {
                        onBiometrics()
                    }
                })
            SettingsDivider()
            SettingsNavRow(
                iconResource = R.drawable.userpassword, title = "User Password",
                subtitle = "Last updated 5 days ago", onClick = onChangePassword
            )
        }

        Spacer(Modifier.height(20.dp))

        // Preferences
        SettingsSectionLabel("PREFERENCES")
        SettingsGroupCard {
            SettingsNavRow(
                iconResource = R.drawable.currency,
                title = "Currency",
                subtitle = "USD (\$)"
            )
            SettingsDivider()
            SettingsNavRow(
                iconResource = R.drawable.language,
                title = "Language",
                subtitle = "English (US)"
            )
            SettingsDivider()
            SettingsNavRow(
                iconResource = R.drawable.helpcenter,
                title = "Help Center",
                subtitle = "FAQs and direct support"
            )
        }

        Spacer(Modifier.height(24.dp))

        // Sign out
        OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Red500.copy(alpha = 0.08f), contentColor = Red500
            ),
            border = BorderStroke(1.dp, Red500.copy(alpha = 0.3f)),
        ) {
            Icon(Icons.Outlined.Logout, null, tint = Red500, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Sign Out", style = MaterialTheme.typography.labelLarge, color = Red500)
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "SOVEREIGN LEDGER V2.4.0", style = MaterialTheme.extendedTypography.balanceCardLabel,
            color = MaterialTheme.extendedColors.textMeta, letterSpacing = 1.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp), textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SettingsSectionLabel(label: String) {
    Text(
        text = label, style = MaterialTheme.extendedTypography.balanceCardLabel,
        color = MaterialTheme.extendedColors.textMeta, letterSpacing = 1.5.sp,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

@Composable
private fun SettingsGroupCard(content: @Composable ColumnScope.() -> Unit) {
    MyFiCard(Grey50, 0, modifier = Modifier.padding(horizontal = 16.dp)) { Column { content() } }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.5.dp
    )
}

@Composable
private fun SettingsToggleRow(
    iconResource: Int, title: String, subtitle: String,
    checked: Boolean, onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SettingsIcon(iconResource)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.extendedColors.textMeta
            )
        }
        Switch(
            checked = checked, onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Green500,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = MaterialTheme.extendedColors.progressTrack
            )
        )
    }
}

@Composable
private fun SettingsNavRow(
    iconResource: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SettingsIcon(iconResource)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.extendedColors.textMeta
            )
        }
        Icon(
            Icons.Outlined.ChevronRight,
            null,
            tint = MaterialTheme.extendedColors.textMeta,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsIcon(iconResource: Int) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(TextPrimary), contentAlignment = Alignment.Center
    ) {
        Icon(
            painterResource(iconResource),
            null,
            tint = MaterialTheme.extendedColors.ledgerIconTint,
            modifier = Modifier.size(18.dp)
        )
    }
}
