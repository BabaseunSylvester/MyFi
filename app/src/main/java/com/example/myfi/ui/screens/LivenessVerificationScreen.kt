package com.example.myfi.ui.screens


import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.myfi.LivenessAnalyzer
import com.example.myfi.LivenessStep
import com.example.myfi.ui.PrimaryButton
import com.example.myfi.ui.theme.*
import java.util.concurrent.Executors

@Composable
fun LivenessVerificationScreen(
    modifier: Modifier = Modifier,
    onStartVerification: () -> Unit = {},
    onCancel: () -> Unit = {},
) {
    var currentInstruction by remember { mutableStateOf(LivenessStep.BLINK.instruction) }
    var isFinished by remember { mutableStateOf(false) }
    var detectionStarted by remember { mutableStateOf(false) }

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

            // Face icon circle
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Face, null, tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp))
            }

            Spacer(Modifier.height(24.dp))

            Text("Identity Verification", style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center)

            Spacer(Modifier.height(8.dp))

            Text("We need to perform a quick liveness check",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.extendedColors.textMeta, textAlign = TextAlign.Center)

            Spacer(Modifier.height(20.dp))

            // Info pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                if (detectionStarted) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Info, null,
                            tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text(currentInstruction,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // Camera viewfinder — large circle with blue border
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Blue700.copy(alpha = 0.08f),
                                MaterialTheme.colorScheme.surfaceVariant,
                            ),
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                // Outer ring
                Box(
                    modifier = Modifier
                        .size(260.dp)
                        .clip(CircleShape)
                        .background(Color.Transparent),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 6.dp.toPx()
                        drawCircle(
                            color = Blue700,
                            radius = size.minDimension / 2 - stroke / 2,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke),
                        )
                    }
                }
                // Inner content — camera icon placeholder or camera
                if (detectionStarted) {
                    CameraPreview(
                        onStepChange = {
                            currentInstruction = it.instruction
                            if (it == LivenessStep.SUCCESS) { isFinished = true }
                        }
                    )
                } else {
                    Icon(Icons.Outlined.Videocam, "Camera viewfinder",
                        tint = MaterialTheme.extendedColors.textMeta.copy(alpha = 0.4f),
                        modifier = Modifier.size(56.dp))
                }
            }

            Spacer(Modifier.height(24.dp))

            // Encrypted badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.Lock, null,
                        tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(14.dp))
                    Text("End-to-end encrypted", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface)
                }
            }

            Spacer(Modifier.weight(1f))

            PrimaryButton(
                label = if (detectionStarted) "Continue On" else "Start Verification",
                onClick = {
                    detectionStarted = true
                    if (currentInstruction == LivenessStep.SUCCESS.instruction) {
                        onStartVerification()
                    }
            })

            Spacer(Modifier.height(12.dp))

            TextButton(onClick = {
                    onCancel()
                    detectionStarted = false
                }, modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}



@Composable
fun CameraPreview(
    onStepChange: (LivenessStep) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    LaunchedEffect(Unit) {
        val cameraProvider = ProcessCameraProvider.getInstance(context).get()

        val preview = Preview.Builder().build().apply {
            surfaceProvider = previewView.surfaceProvider
        }

        val analysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build().apply {
                setAnalyzer(
                    Executors.newSingleThreadExecutor(),
                    LivenessAnalyzer(onStepChange)
                )
            }

        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analysis)
        } catch (e: Exception) {
            Log.e("CameraPreview", "Binding failed", e)
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}


//@Preview(showBackground = true, widthDp = 390, heightDp = 844)
//@Composable
//fun LivenessVerificationScreenPreview() { MyFiTheme { LivenessVerificationScreen() } }