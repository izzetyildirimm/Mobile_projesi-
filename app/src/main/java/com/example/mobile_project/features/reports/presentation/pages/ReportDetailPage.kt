package com.example.mobile_project.features.reports.presentation.pages

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.width
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.mobile_project.features.auth.presentation.viewmodel.AuthViewModel
import com.example.mobile_project.features.auth.domain.entities.User
import com.example.mobile_project.features.auth.domain.entities.UserRole
import com.example.mobile_project.features.reports.domain.entities.Report
import com.example.mobile_project.features.reports.presentation.viewmodel.ReportViewModel
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.media3.common.MediaItem
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.DisposableEffect
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
fun ReportDetailPage(
    reportId: String,
    onNavigateBack: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
    reportViewModel: ReportViewModel = hiltViewModel()
) {
    val authState by authViewModel.authState.collectAsState()
    val reportState by reportViewModel.reportState.collectAsState()
    val report = reportState.selectedReport
    val user = authState.currentUser
    
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showStatusDialog by remember { mutableStateOf(false) }
    
    LaunchedEffect(reportId) {
        reportViewModel.loadReport(reportId)
        Log.d("ReportDetail", "Loading report: $reportId")
    }

    LaunchedEffect(report) {
        if (report != null) {
            Log.d("ReportDetail", "Report loaded - Photos: ${report.photoUrls.size}, Video: ${report.videoUrl != null}")
            report.photoUrls.forEachIndexed { idx, url ->
                Log.d("ReportDetail", "Photo $idx: $url")
            }
        }
    }

    val gradient = Brush.verticalGradient(
        listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
            MaterialTheme.colorScheme.background
        )
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Rapor Detayı", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Geri") }
                },
                actions = {
                    if (user?.role == UserRole.ADMIN) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        if (reportState.isLoading || report == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gradient)
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gradient)
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(onClick = { if (user?.role == UserRole.ADMIN) showStatusDialog = true }, label = { Text(statusLabel(report.status)) }, leadingIcon = { Icon(Icons.Default.Circle, null) })
                            AssistChip(onClick = {}, label = { Text("Tür: ${report.type}") }, leadingIcon = { Icon(Icons.Default.Category, null) })
                        }
                        Text(report.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text(report.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Konum Detayları", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        
                        // Adres
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.height(18.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Adres", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(report.address, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        
                        Divider()
                        
                        // Koordinatlar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Enlem", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(String.format("%.6f", report.location?.latitude ?: 0.0), style = MaterialTheme.typography.bodyMedium, fontSize = MaterialTheme.typography.bodySmall.fontSize)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Boylam", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(String.format("%.6f", report.location?.longitude ?: 0.0), style = MaterialTheme.typography.bodyMedium, fontSize = MaterialTheme.typography.bodySmall.fontSize)
                            }
                        }
                        
                        Divider()
                        
                        // Harita Ön İzleme
                        Text("Konum Haritası", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            AndroidView(
                                factory = { ctx ->
                                    MapView(ctx).apply {
                                        setTileSource(TileSourceFactory.MAPNIK)
                                        setMultiTouchControls(true)
                                        controller.setZoom(16.0)
                                        val geoPoint = report.location?.let { 
                                            OsmGeoPoint(it.latitude, it.longitude) 
                                        } ?: OsmGeoPoint(39.0, 35.0)
                                        controller.setCenter(geoPoint)
                                        
                                        val marker = Marker(this).apply {
                                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                            position = geoPoint
                                        }
                                        overlays.add(marker)
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoRow(label = "Oluşturulma", value = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(report.createdAt.toDate()))
                        Divider()
                        InfoRow(label = "Güncellenme", value = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(report.updatedAt.toDate()))
                    }
                }

                if (report.photoUrls.isNotEmpty() || report.videoUrl != null) {
                    Log.d("ReportDetail", "Photos count: ${report.photoUrls.size}, Video: ${report.videoUrl != null}")
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Ekler", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            
                            if (report.photoUrls.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("${report.photoUrls.size} Fotoğraf", style = MaterialTheme.typography.bodyMedium)
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(report.photoUrls) { photoUrl ->
                                            Card(
                                                modifier = Modifier
                                                    .height(150.dp)
                                                    .width(150.dp),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                                            ) {
                                                AsyncImage(
                                                    model = photoUrl,
                                                    contentDescription = "Fotoğraf",
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            
                            report.videoUrl?.let { videoUrl ->
                                var showVideoPlayer by remember { mutableStateOf(false) }
                                
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("1 Video", style = MaterialTheme.typography.bodyMedium)
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp)
                                            .clickable { showVideoPlayer = true },
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = "Video oynat",
                                                modifier = Modifier.fillMaxSize(0.3f),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                                
                                if (showVideoPlayer) {
                                    VideoPlayerDialog(
                                        videoUrl = videoUrl,
                                        onDismiss = { showVideoPlayer = false }
                                    )
                                }
                            }
                        }
                    }
                }

                // Takip Et butonu (tüm kullanıcılar için)
                user?.let { currentUser ->
                    val isFollowing = report.followers.contains(currentUser.id)
                    Button(
                        onClick = {
                            if (isFollowing) {
                                reportViewModel.unfollowReport(report.id, currentUser.id)
                            } else {
                                reportViewModel.followReport(report.id, currentUser.id)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = if (isFollowing) {
                            ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        } else {
                            ButtonDefaults.buttonColors()
                        }
                    ) {
                        Icon(
                            imageVector = if (isFollowing) Icons.Default.Check else Icons.Default.Add,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(if (isFollowing) "Takip ediliyor (${report.followers.size})" else "Takip et")
                    }
                }

                if (user?.role == UserRole.ADMIN) {
                    Button(onClick = { showStatusDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Durumu değiştir")
                    }
                }
            }
        }

        if (showStatusDialog) {
            val statuses = listOf("open", "reviewing", "resolved")
            AlertDialog(
                onDismissRequest = { showStatusDialog = false },
                title = { Text("Durum değiştir") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        statuses.forEach { status ->
                            TextButton(onClick = {
                                report?.let { currentReport ->
                                    val updatedReport = currentReport.copy(status = status)
                                    reportViewModel.updateReport(updatedReport) { showStatusDialog = false }
                                }
                            }) { Text(statusLabel(status)) }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = { TextButton(onClick = { showStatusDialog = false }) { Text("İptal") } }
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Raporu sil") },
                text = { Text("Bu raporu silmek istediğinizden emin misiniz?") },
                confirmButton = {
                    Button(
                        onClick = {
                            reportViewModel.deleteReport(reportId) { onNavigateBack() }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) { Text("Sil") }
                },
                dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("İptal") } }
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun statusLabel(status: String): String = when (status) {
    "open" -> "Açık"
    "reviewing" -> "İncelemede"
    "resolved" -> "Çözüldü"
    else -> status
}

@Composable
private fun VideoPlayerDialog(
    videoUrl: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Video") },
        text = {
            Box(modifier = Modifier.fillMaxWidth()) {
                val exoPlayer = remember {
                    ExoPlayer.Builder(context).build().apply {
                        setMediaItem(MediaItem.fromUri(videoUrl))
                        prepare()
                        play()
                    }
                }
                
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                )
                
                DisposableEffect(Unit) {
                    onDispose {
                        exoPlayer.release()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Kapat")
            }
        }
    )
}
