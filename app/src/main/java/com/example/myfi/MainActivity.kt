package com.example.myfi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import com.example.myfi.ui.MyFiNavHost
import com.example.myfi.ui.RootNav
import com.example.myfi.ui.screens.DashboardScreen
import com.example.myfi.ui.screens.OnboardingScreen
import com.example.myfi.ui.screens.VerifyEmailScreen
import com.example.myfi.ui.theme.MyFiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyFiTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MyFiNavHost(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}