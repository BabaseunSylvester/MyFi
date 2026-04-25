package com.example.myfi.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myfi.R
import com.example.myfi.ui.screens.*
import com.example.myfi.ui.viewmodels.ProfileViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale

enum class Screens {
    Home, Onboarding, VerifyEmail, AllSet, Allocations, Categories, ChangePassword,
    LivenessVerification, NewBudgetAllocation, NewLedger, RecentLedgers, LogIn,
    LivenessLogIn
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MyFiNavHost(
    modifier: Modifier = Modifier,
    profileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)
) {
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)
    val navController: NavHostController = rememberNavController()
    val currentLogin = profileViewModel.currentLoggedInProfile.collectAsState()
    
    val startDestination = remember {
        if (currentLogin.value != null) Screens.Home.name else Screens.LogIn.name
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier.fillMaxSize()
    ) {
        composable(Screens.LogIn.name) {
            LoginScreen(
                onLogIn = {
                    navController.navigate(Screens.LivenessLogIn.name)
                },
                onSignUp = { navController.navigate(Screens.Onboarding.name) }
            )
        }

        composable(Screens.Onboarding.name) {
            OnboardingScreen(
                onLogIn = { navController.popBackStack() },
                onSignUp = { navController.navigate(Screens.AllSet.name) }
            )
        }

        composable(Screens.VerifyEmail.name) {
            VerifyEmailScreen(
                onReturnToLogin = { navController.popBackStack() },
                onVerify = { navController.navigate(Screens.AllSet.name) }
            )
        }

        composable(Screens.AllSet.name) {
            AllSetScreen(
                onGoToDashboard = {
                    navController.navigate(Screens.Home.name) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screens.Home.name) {
            RootNav(
                onFabClick = {
                    navController.navigate(Screens.NewLedger.name)
                },
                onViewAllAllocations = {
                    navController.navigate(Screens.Allocations.name)
                },
                onViewAllLedgers = {
                    navController.navigate(Screens.RecentLedgers.name)
                },
                onAddCategory = {
                    navController.navigate(Screens.NewBudgetAllocation.name + "/false")
                },
                onViewAllCategories = {
                    navController.navigate(Screens.Categories.name)
                },
                onBiometrics = {
                    navController.navigate(Screens.LivenessVerification.name)
                },
                onChangePassword = {
                    navController.navigate(Screens.ChangePassword.name)
                },
                onSignOut = {
                    profileViewModel.logout()
                    navController.navigate(Screens.LogIn.name) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screens.Allocations.name) {
            AllocationsScreen(
                onBack = { navController.popBackStack() },
                onQuickAdd = { navController.navigate(Screens.NewBudgetAllocation.name + "/true") }
            )
        }

        composable(Screens.Categories.name) {
            CategoriesScreen(
                onBack = { navController.popBackStack() },
                onCreateNewCategory = {
                    navController.navigate(Screens.NewBudgetAllocation.name + "/false")
                }
            )
        }

        composable(Screens.ChangePassword.name) {
            ChangePasswordScreen(
                onBack = { navController.popBackStack() },
                onUpdate = {},
                onCancel = { navController.popBackStack() }
            )
        }

        composable(Screens.LivenessVerification.name) {
            LivenessVerificationWithPermission(
                cameraPermissionState = cameraPermissionState,
                onSuccess = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(Screens.LivenessLogIn.name) {
            LivenessVerificationWithPermission(
                cameraPermissionState = cameraPermissionState,
                onSuccess = { navController.navigate(Screens.AllSet.name) },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(Screens.NewBudgetAllocation.name + "/{isAllocation}") { backStackEntry ->
            val isAllocation = backStackEntry.arguments?.getString("isAllocation")?.toBoolean() ?: false
            NewBudgetAllocationScreen(
                onBack = { navController.popBackStack() },
                onSave = { navController.popBackStack() },
                isAllocation = isAllocation
            )
        }

        composable(Screens.NewLedger.name) {
            NewLedgerScreen(
                onBack = { navController.popBackStack() },
                onSave = { navController.popBackStack() }
            )
        }

        composable(Screens.RecentLedgers.name) {
            RecentLedgersScreen(
                onBack = { navController.popBackStack() },
                onQuickAdd = {
                    navController.navigate(Screens.NewLedger.name)
                }
            )
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun LivenessVerificationWithPermission(
    cameraPermissionState: com.google.accompanist.permissions.PermissionState,
    onSuccess: () -> Unit,
    onCancel: () -> Unit
) {
    if (cameraPermissionState.status.isGranted) {
        LivenessVerificationScreen(
            onStartVerification = onSuccess,
            onCancel = onCancel
        )
    } else {
        LaunchedEffect(Unit) {
            cameraPermissionState.launchPermissionRequest()
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Outlined.Videocam,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "Camera Access Required",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "We need camera access to perform identity verification. Please grant the permission to continue.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { cameraPermissionState.launchPermissionRequest() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Grant Permission")
                }
                TextButton(onClick = onCancel) {
                    Text("Cancel")
                }
            }
        }
    }
}

@Composable
fun RootNav(
    onFabClick: () -> Unit,
    onSignOut: () -> Unit,
    onBiometrics: () -> Unit,
    onChangePassword: () -> Unit,
    onViewAllAllocations: () -> Unit,
    onViewAllLedgers: () -> Unit,
    onAddCategory: () -> Unit,
    onViewAllCategories: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navDestinations = listOf(
        NavDestination(R.drawable.overview, R.drawable.overviewfilled, "Overview"),
        NavDestination(R.drawable.budgets, R.drawable.budgetsfilled, "Budgets"),
        NavDestination(R.drawable.insights, R.drawable.insightsfilled, "Insights"),
        NavDestination(R.drawable.settings, R.drawable.settingsfilled, "Settings"),
    )

    var selectedNavIndex by rememberSaveable { mutableIntStateOf(0) }
    var fabClicked by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (selectedNavIndex == 0) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (fabClicked) {
                        MyFiFabExtra(iconResource = R.drawable.manualinput, contentDescription = "Manual Input", onClick = {
                            onFabClick()
                            fabClicked = false
                        })
                        MyFiFabExtra(iconResource = R.drawable.scancapture, contentDescription = "Scan Input", onClick = {
                            onFabClick()
                            fabClicked = false
                        })
                        MyFiFabExtra(iconResource = R.drawable.uploadinput, contentDescription = "Upload Input", onClick = {
                            onFabClick()
                            fabClicked = false
                        })
                    }
                    MyFiFab(
                        iconResource = if (fabClicked) R.drawable.close else R.drawable.add,
                        onClick = { fabClicked = !fabClicked }
                    )
                }
            }
        },
        floatingActionButtonPosition = FabPosition.End,
        bottomBar = {
            MyFiBottomNavBar(
                destinations = navDestinations,
                selectedIndex = selectedNavIndex,
                onDestinationSelected = { index ->
                    selectedNavIndex = index
                },
            )
        },
    ) { innerPadding ->
        when (selectedNavIndex) {
            0 -> DashboardScreen(
                onViewAllAllocations = onViewAllAllocations,
                onViewAllLedger = onViewAllLedgers,
                modifier = Modifier.padding(innerPadding)
            )
            1 -> BudgetsScreen(
                onAddCategory = onAddCategory,
                onViewAllCategories = onViewAllCategories,
                modifier = Modifier.padding(innerPadding)
            )
            2 -> InsightsScreen(
                onViewAllAllocations = onViewAllAllocations,
                modifier = Modifier.padding(innerPadding)
            )
            3 -> SettingsScreen(
                onBiometrics = onBiometrics,
                onChangePassword = onChangePassword,
                onSignOut = onSignOut,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
