package com.example.myfi

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions

enum class LivenessStep(val instruction: String) {
    BLINK("Blink your eyes"),
    SMILE("Please smile!"),
    TURN_LEFT("Turn your head slowly to the left"),
    RAISE_HEAD("Raise your head slowly"),
    SUCCESS("Verification complete!")
}


private val options = FaceDetectorOptions.Builder()
    .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
    .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
    .build()

private val detector = FaceDetection.getClient(options)


class LivenessAnalyzer(private val onStepCompleted: (LivenessStep) -> Unit) : ImageAnalysis.Analyzer {
    private var currentStep = LivenessStep.BLINK

    private fun updateStep(nextStep: LivenessStep) {
        currentStep = nextStep
        onStepCompleted(nextStep)
    }

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage =imageProxy.image ?: return
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        detector.process(image).addOnSuccessListener { faces ->
            val face = faces.firstOrNull() ?: return@addOnSuccessListener
            val leftEye = face.leftEyeOpenProbability ?: 1f
            val rightEye = face.rightEyeOpenProbability ?: 1f
            val smile = face.smilingProbability ?: 0f
            val leftTurn = face.headEulerAngleY
            val raiseHead = face.headEulerAngleX

            when(currentStep) {
                LivenessStep.BLINK -> if (leftEye < 0.2f && rightEye < 0.2f) { updateStep(LivenessStep.SMILE) }
                LivenessStep.SMILE -> if (smile > 0.8f) { updateStep(LivenessStep.TURN_LEFT) }
                LivenessStep.TURN_LEFT -> if (leftTurn > 25f) { updateStep(LivenessStep.RAISE_HEAD) }
                LivenessStep.RAISE_HEAD -> if (raiseHead > 25f) { updateStep(LivenessStep.SUCCESS) }
                LivenessStep.SUCCESS -> {  }
            }
        }.addOnCompleteListener { imageProxy.close() }
    }
}