package com.lakshya.myapplication.ui.screens

import android.util.Log
import android.util.Size
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.lakshya.myapplication.data.User
import com.lakshya.myapplication.viewmodel.MainViewModel

@OptIn(ExperimentalGetImage::class)
@Composable
fun ScannerScreen(viewModel: MainViewModel, navController: NavController) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    
    var scannedContent by remember { mutableStateOf<String?>(null) }
    var scannedUser by remember { mutableStateOf<User?>(null) }
    var offlineText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(scannedContent) {
        val content = scannedContent ?: return@LaunchedEffect
        if (content.startsWith("MEDLINK_v1")) {
            offlineText = content.replace("MEDLINK_v1\n", "")
        } else {
            // Assume it's a UID if not the special format
            scannedUser = viewModel.fetchUserById(content)
            if (scannedUser == null) {
                offlineText = "Unknown QR format or User not found.\nContent: $content"
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val executor = ContextCompat.getMainExecutor(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val scanner = BarcodeScanning.getClient()
                    val imageAnalysis = ImageAnalysis.Builder()
                        .setTargetResolution(Size(1280, 720))
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()

                    imageAnalysis.setAnalyzer(executor) { imageProxy ->
                        val mediaImage = imageProxy.image
                        if (mediaImage != null) {
                            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                            scanner.process(image)
                                .addOnSuccessListener { barcodes ->
                                    for (barcode in barcodes) {
                                        barcode.rawValue?.let { content ->
                                            if (scannedContent == null) {
                                                scannedContent = content
                                            }
                                        }
                                    }
                                }
                                .addOnCompleteListener {
                                    imageProxy.close()
                                }
                        }
                    }

                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageAnalysis)
                    } catch (e: Exception) {
                        Log.e("Scanner", "Camera binding failed", e)
                    }
                }, executor)
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // Overlay instructions
        Text(
            text = "Align Medical QR Code inside the frame",
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 64.dp),
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.bodyLarge
        )

        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp)
        ) {
            Text("Back")
        }

        // Result Dialog
        if (scannedUser != null || offlineText != null) {
            Dialog(onDismissRequest = { scannedUser = null; offlineText = null; scannedContent = null }) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            "Scanned Medical Data",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        if (scannedUser != null) {
                            val user = scannedUser!!
                            Text("Name: ${user.name}", style = MaterialTheme.typography.titleMedium)
                            Text("Blood: ${user.bloodGroup}", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                            Text("DOB: ${user.dob}")
                            Text("Conditions: ${user.medicalHistory}")
                            if (user.otherConditions.isNotEmpty()) {
                                Text("Other: ${user.otherConditions}")
                            }
                            Text("Emergency Contact: ${user.emergencyContactName}")
                            Text("Contact Phone: ${user.emergencyContactPhone}")
                            if (user.medicalFiles.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Medical Links:", fontWeight = FontWeight.Bold)
                                Text(user.medicalFiles, style = MaterialTheme.typography.bodySmall)
                            }
                        } else {
                            Text(offlineText ?: "", style = MaterialTheme.typography.bodyLarge)
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { scannedUser = null; offlineText = null; scannedContent = null },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Dismiss")
                        }
                    }
                }
            }
        }
    }
}
