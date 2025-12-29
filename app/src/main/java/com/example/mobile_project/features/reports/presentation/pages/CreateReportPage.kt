package com.example.mobile_project.features.reports.presentation.pages

import android.annotation.SuppressLint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.Alignment
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.mobile_project.core.permissions.RequestLocationPermission
import com.example.mobile_project.features.auth.presentation.viewmodel.AuthViewModel
import com.example.mobile_project.features.auth.presentation.widgets.CustomButton
import com.example.mobile_project.features.auth.presentation.widgets.CustomTextField
import com.example.mobile_project.features.reports.domain.entities.Report
import com.example.mobile_project.features.reports.presentation.viewmodel.ReportViewModel
import com.google.android.gms.location.LocationServices
import com.google.firebase.Timestamp
import com.google.firebase.firestore.GeoPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint as OsmGeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import android.util.Log

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReportPage(
    onNavigateBack: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
    reportViewModel: ReportViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope() // Only for location picker
    // Türkiye merkezi - sabit konum, state değil
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("security") }
    var expandedType by remember { mutableStateOf(false) }
    var selectedLocation by remember { mutableStateOf<GeoPoint?>(null) }
    var selectedImageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var selectedVideoUri by remember { mutableStateOf<android.net.Uri?>(null) }
    
    val authState by authViewModel.authState.collectAsState()
    val reportState by reportViewModel.reportState.collectAsState()
    val user = authState.currentUser
    
    // Firestore rules: type in ['health','security','environment','lostFound','technical']
    val reportTypes = listOf("health", "security", "environment", "lostFound", "technical")
    // areaTag kaldırıldı: varsayılan 'campus' gönderilecek

    val gradient = Brush.verticalGradient(
        listOf(
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
            MaterialTheme.colorScheme.background
        )
    )

    // Define media pickers at top level to prevent recreation
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> selectedImageUri = uri }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> selectedVideoUri = uri }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Yeni Rapor") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Geri") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Rapor bilgileri", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    CustomTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = "Başlık",
                        leadingIcon = { Icon(Icons.Default.Title, contentDescription = null) },
                        enabled = !reportState.isLoading
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Açıklama") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
                        enabled = !reportState.isLoading,
                        maxLines = 6
                    )

                    ExposedDropdownMenuBox(expanded = expandedType, onExpandedChange = { expandedType = !expandedType }) {
                        OutlinedTextField(
                            value = selectedType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tür") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedType) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        ExposedDropdownMenu(expanded = expandedType, onDismissRequest = { expandedType = false }) {
                            reportTypes.forEach { type ->
                                DropdownMenuItem(text = { Text(type) }, onClick = { selectedType = type; expandedType = false })
                            }
                        }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Konum seç", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }

                    LaunchedEffect(Unit) { Configuration.getInstance().userAgentValue = context.packageName }
                    RequestLocationPermission(
                        onPermissionGranted = { /* Permission granted, no auto-focus */ }
                    )

                    val mapViewRef = remember { mutableStateOf<MapView?>(null) }

                    AndroidView(
                        factory = { ctx ->
                            MapView(ctx).apply {
                                setTileSource(TileSourceFactory.MAPNIK)
                                setMultiTouchControls(true)
                                // Tüm Türkiye görünsün - düşük zoom
                                controller.setZoom(6.5)
                                // Türkiye merkezi - Kırşehir yakını
                                controller.setCenter(OsmGeoPoint(39.0, 35.0))

                                val marker = Marker(this).apply { setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM) }
                                overlays.add(marker)

                                val receiver = object : MapEventsReceiver {
                                    override fun singleTapConfirmedHelper(p: OsmGeoPoint?): Boolean {
                                        if (p != null) {
                                            val mk = mapViewRef.value?.overlays?.firstOrNull { it is Marker } as? Marker
                                            mk?.position = p
                                            selectedLocation = GeoPoint(p.latitude, p.longitude)
                                            mapViewRef.value?.invalidate()
                                        }
                                        return true
                                    }
                                    override fun longPressHelper(p: OsmGeoPoint?): Boolean = false
                                }
                                overlays.add(MapEventsOverlay(receiver))

                                // MapView referansını sakla
                                mapViewRef.value = this
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        onRelease = {
                            mapViewRef.value?.onPause()
                            mapViewRef.value = null
                        }
                    )

                    selectedLocation?.let {
                        val coord = java.lang.String.format(java.util.Locale.getDefault(), "%.5f, %.5f", it.latitude, it.longitude)
                        Text(text = "Seçilen konum: $coord", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    ElevatedButton(
                        onClick = {
                            scope.launch {
                                try {
                                    val location = getLastKnownLocation(context)
                                    if (location != null) {
                                        selectedLocation = GeoPoint(location.first, location.second)
                                        // Haritayı konuma zoom et
                                        mapViewRef.value?.controller?.setZoom(17.0)
                                        mapViewRef.value?.controller?.setCenter(OsmGeoPoint(location.first, location.second))
                                    }
                                } catch (e: SecurityException) {
                                    // Location permission denied
                                } catch (_: Exception) {}
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Konumumu Kullan")
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Medya", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) { Text("Resim seç") }
                        OutlinedButton(onClick = { videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) }) { Text("Video seç") }
                    }

                    // Image preview
                    if (selectedImageUri != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            AsyncImage(
                                model = selectedImageUri,
                                contentDescription = "Seçilen resim",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = { selectedImageUri = null },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Clear,
                                    contentDescription = "Resmi kaldır",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(Color.Black.copy(alpha = 0.6f), shape = CircleShape)
                                        .padding(4.dp)
                                )
                            }
                        }
                    }

                    // Video preview
                    if (selectedVideoUri != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            AsyncImage(
                                model = selectedVideoUri,
                                contentDescription = "Video thumbnail",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Icon(
                                Icons.Default.PlayCircle,
                                contentDescription = "Video",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(48.dp)
                                    .align(Alignment.Center)
                                    .background(Color.Black.copy(alpha = 0.5f), shape = CircleShape)
                            )
                            IconButton(
                                onClick = { selectedVideoUri = null },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Clear,
                                    contentDescription = "Videoyu kaldır",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(Color.Black.copy(alpha = 0.6f), shape = CircleShape)
                                        .padding(4.dp)
                                )
                            }
                        }
                    }

                    // Status text
                    if (selectedImageUri != null || selectedVideoUri != null) {
                        Text(
                            text = listOfNotNull(
                                selectedImageUri?.let { "✓ Fotoğraf seçildi" },
                                selectedVideoUri?.let { "✓ Video seçildi" }
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            CustomButton(
                text = "Raporu oluştur",
                onClick = {
                    user?.let {
                        // Create report object without media URLs initially
                        val report = Report(
                            title = title,
                            description = description,
                            creatorUid = it.id,
                            type = selectedType,
                            status = "open",
                            areaTag = "campus",
                            address = "",
                            location = selectedLocation ?: GeoPoint(39.0, 35.0),
                            photoUrls = emptyList(), // Will be filled by ViewModel
                            videoUrl = null, // Will be filled by ViewModel
                            createdAt = Timestamp.now(),
                            updatedAt = Timestamp.now(),
                            userId = it.id,
                            userEmail = it.email
                        )
                        
                        // Use ViewModel scope for upload (survives navigation)
                        reportViewModel.createReportWithMedia(
                            report = report,
                            imageUri = selectedImageUri,
                            videoUri = selectedVideoUri,
                            onSuccess = { onNavigateBack() }
                        )
                    }
                },
                isLoading = reportState.isLoading,
                enabled = title.isNotBlank() && description.isNotBlank() && selectedLocation != null
            )

            reportState.error?.let {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Text(text = it, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp))
                }
            }
        }
    }
}

@SuppressLint("MissingPermission")
private suspend fun getLastKnownLocation(context: android.content.Context): Pair<Double, Double>? {
    return try {
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val loc = fusedClient.lastLocation.await()
        if (loc != null) {
            Pair(loc.latitude, loc.longitude)
        } else {
            null
        }
    } catch (e: Exception) {
        null
    }
}
