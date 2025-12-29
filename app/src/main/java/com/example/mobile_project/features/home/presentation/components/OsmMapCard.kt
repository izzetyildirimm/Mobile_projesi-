package com.example.mobile_project.features.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

private val DefaultTurkeyCenter = GeoPoint(39.0, 35.0)

@Composable
fun OsmMapCard(
    reportLocations: List<Pair<String, GeoPoint>>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var userLocation by remember { mutableStateOf<GeoPoint?>(null) }
    val mapView = remember { MapView(context) }

    // OSMDroid configuration
    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
    }

    // Location overlay - wrapped in try-catch for safety
    val locationOverlay = remember {
        try {
            MyLocationNewOverlay(GpsMyLocationProvider(context), mapView).apply {
                enableMyLocation()
                enableFollowLocation()
            }
        } catch (e: Exception) {
            // If location provider fails, create without location tracking
            MyLocationNewOverlay(GpsMyLocationProvider(context), mapView)
        }
    }

    LaunchedEffect(mapView) {
        try {
            mapView.setTileSource(TileSourceFactory.MAPNIK)
            mapView.setMultiTouchControls(true)
            mapView.controller.setZoom(6.5)
            mapView.controller.setCenter(DefaultTurkeyCenter)

            if (!mapView.overlays.contains(locationOverlay)) {
                mapView.overlays.add(locationOverlay)
            }

            locationOverlay.runOnFirstFix {
                try {
                    userLocation = locationOverlay.myLocation
                    // Center map on user location when first available
                    userLocation?.let { point ->
                        mapView.controller.animateTo(point, 15.0, 750L)
                    }
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
    }

    // Update markers when reports change
    LaunchedEffect(reportLocations) {
        mapView.overlays.removeAll { it is Marker }
        reportLocations.forEach { (title, location) ->
            mapView.overlays.add(markerFor(mapView, title, location))
        }

        zoomToData(
            mapView = mapView,
            points = reportLocations.map { it.second }
        )
        mapView.invalidate()
    }

    DisposableEffect(Unit) {
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(320.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Harita",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (reportLocations.isEmpty()) "Konum bekleniyor" else "${reportLocations.size} rapor konumu",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = {
                    zoomToData(mapView, reportLocations.map { it.second })
                }) {
                    Text("Yakınlaştır")
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CardDefaults.shape)
            ) {
                AndroidView(
                    factory = { mapView },
                    modifier = Modifier.fillMaxSize()
                )


            }
        }
    }
}

private fun markerFor(mapView: MapView, title: String, point: GeoPoint): Marker {
    return Marker(mapView).apply {
        position = point
        this.title = title
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
    }
}

private fun zoomToData(mapView: MapView, points: List<GeoPoint>, animate: Boolean = true) {
    if (points.isEmpty()) {
        mapView.controller.setZoom(6.5)
        mapView.controller.setCenter(DefaultTurkeyCenter)
        return
    }

    val boundingBox = BoundingBox.fromGeoPoints(points)
    val padded = boundingBox.increaseByScale(1.1f)
    mapView.zoomToBoundingBox(padded, animate, 64)
}
