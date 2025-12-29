package com.example.mobile_project.core.permissions

import android.Manifest
import android.os.Build
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.google.accompanist.permissions.*

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RequestLocationPermission(
    onPermissionGranted: () -> Unit,
    onPermissionDenied: () -> Unit = {}
) {
    val locationPermissions = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )
    
    LaunchedEffect(locationPermissions.allPermissionsGranted) {
        if (locationPermissions.allPermissionsGranted) {
            onPermissionGranted()
        }
    }
    
    if (!locationPermissions.allPermissionsGranted) {
        AlertDialog(
            onDismissRequest = onPermissionDenied,
            title = { Text("Konum İzni Gerekli") },
            text = { 
                Text("Haritada konumları göstermek için konum iznine ihtiyacımız var.")
            },
            confirmButton = {
                Button(onClick = { locationPermissions.launchMultiplePermissionRequest() }) {
                    Text("İzin Ver")
                }
            },
            dismissButton = {
                TextButton(onClick = onPermissionDenied) {
                    Text("İptal")
                }
            }
        )
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RequestStoragePermission(
    onPermissionGranted: () -> Unit,
    onPermissionDenied: () -> Unit = {}
) {
    val storagePermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberMultiplePermissionsState(
            permissions = listOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.CAMERA
            )
        )
    } else {
        rememberMultiplePermissionsState(
            permissions = listOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.CAMERA
            )
        )
    }
    
    LaunchedEffect(storagePermissions.allPermissionsGranted) {
        if (storagePermissions.allPermissionsGranted) {
            onPermissionGranted()
        }
    }
    
    if (!storagePermissions.allPermissionsGranted) {
        AlertDialog(
            onDismissRequest = onPermissionDenied,
            title = { Text("Dosya Erişim İzni") },
            text = { 
                Text("Fotoğraf yüklemek için galeri ve kamera iznine ihtiyacımız var.")
            },
            confirmButton = {
                Button(onClick = { storagePermissions.launchMultiplePermissionRequest() }) {
                    Text("İzin Ver")
                }
            },
            dismissButton = {
                TextButton(onClick = onPermissionDenied) {
                    Text("İptal")
                }
            }
        )
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RequestNotificationPermission(
    onPermissionGranted: () -> Unit = {},
    onPermissionDenied: () -> Unit = {}
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val notificationPermission = rememberPermissionState(
            permission = Manifest.permission.POST_NOTIFICATIONS
        )
        
        LaunchedEffect(notificationPermission.status.isGranted) {
            if (notificationPermission.status.isGranted) {
                onPermissionGranted()
            }
        }
        
        if (!notificationPermission.status.isGranted) {
            AlertDialog(
                onDismissRequest = onPermissionDenied,
                title = { Text("Bildirim İzni") },
                text = { 
                    Text("Önemli güncellemeler için bildirim gönderebilmemiz lazım.")
                },
                confirmButton = {
                    Button(onClick = { notificationPermission.launchPermissionRequest() }) {
                        Text("İzin Ver")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onPermissionDenied) {
                        Text("İptal")
                    }
                }
            )
        }
    } else {
        // Android 12 ve altında bildirim izni otomatik
        LaunchedEffect(Unit) {
            onPermissionGranted()
        }
    }
}
