package com.example.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Point
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.ActiveRouteInfo
import com.example.data.model.MapSearchPlace
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Overlay
import org.osmdroid.views.overlay.Polyline

@Composable
fun EmbeddedCockpitMap(
    carLatitude: Double?,
    carLongitude: Double?,
    searchPlaces: List<MapSearchPlace>,
    selectedPlace: MapSearchPlace?,
    activeRoute: ActiveRouteInfo?,
    darkTheme: Boolean,
    onPlaceSelected: (MapSearchPlace) -> Unit,
    onClearRoute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Gentle night-dimming brightness filter (keeps natural default street map colors without inverting)
    val nightSoftFilter = remember {
        val matrix = ColorMatrix(
            floatArrayOf(
                0.86f, 0f, 0f, 0f, 0f,
                0f, 0.87f, 0f, 0f, 0f,
                0f, 0f, 0.90f, 0f, 4f,
                0f, 0f, 0f, 1.0f, 0f
            )
        )
        ColorMatrixColorFilter(matrix)
    }

    val vehiclePuckOverlay = remember { VehicleLocationPuckOverlay() }
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var hasCenteredInitialGps by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, mapViewRef) {
        val mapView = mapViewRef
        if (mapView == null) {
            onDispose { }
        } else {
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> mapView.onResume()
                    Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                    else -> Unit
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }
    }

    LaunchedEffect(darkTheme, mapViewRef) {
        val mapView = mapViewRef ?: return@LaunchedEffect
        mapView.overlayManager.tilesOverlay.setColorFilter(
            if (darkTheme) nightSoftFilter else null
        )
        mapView.invalidate()
    }

    // Update route & place pins cleanly in simple Google-Maps-style presentation
    LaunchedEffect(searchPlaces, selectedPlace, activeRoute, mapViewRef) {
        val mapView = mapViewRef ?: return@LaunchedEffect
        mapView.overlays.clear()

        if (activeRoute != null && activeRoute.polyline.isNotEmpty()) {
            val points = activeRoute.polyline.map { GeoPoint(it.lat, it.lon) }
            val routeCasing = Polyline(mapView).apply {
                setPoints(points)
                outlinePaint.color = Color.parseColor("#1557B0")
                outlinePaint.strokeWidth = 16f
                outlinePaint.strokeCap = Paint.Cap.ROUND
                outlinePaint.strokeJoin = Paint.Join.ROUND
                outlinePaint.isAntiAlias = true
            }
            val routeCore = Polyline(mapView).apply {
                setPoints(points)
                outlinePaint.color = Color.parseColor("#4285F4")
                outlinePaint.strokeWidth = 10f
                outlinePaint.strokeCap = Paint.Cap.ROUND
                outlinePaint.strokeJoin = Paint.Join.ROUND
                outlinePaint.isAntiAlias = true
            }
            mapView.overlays.add(routeCasing)
            mapView.overlays.add(routeCore)
        }

        searchPlaces.forEach { place ->
            val marker = Marker(mapView).apply {
                position = GeoPoint(place.lat, place.lon)
                title = place.name
                snippet = place.address
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                setOnMarkerClickListener { _, _ ->
                    onPlaceSelected(place)
                    true
                }
            }
            mapView.overlays.add(marker)
        }

        if (selectedPlace != null && searchPlaces.none { it.id == selectedPlace.id }) {
            val marker = Marker(mapView).apply {
                position = GeoPoint(selectedPlace.lat, selectedPlace.lon)
                title = selectedPlace.name
                snippet = selectedPlace.address
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            mapView.overlays.add(marker)
        }

        if (carLatitude != null && carLongitude != null) {
            vehiclePuckOverlay.updatePosition(carLatitude, carLongitude)
            mapView.overlays.add(vehiclePuckOverlay)
        }

        when {
            activeRoute != null && activeRoute.polyline.size >= 2 -> {
                val points = activeRoute.polyline.map { GeoPoint(it.lat, it.lon) }
                try {
                    val box = BoundingBox.fromGeoPoints(points)
                    mapView.zoomToBoundingBox(box, true, 80)
                } catch (_: Exception) {
                    mapView.controller.animateTo(GeoPoint(activeRoute.destLat, activeRoute.destLon))
                }
            }
            selectedPlace != null -> {
                mapView.controller.animateTo(GeoPoint(selectedPlace.lat, selectedPlace.lon))
                if (mapView.zoomLevelDouble < 14.5) {
                    mapView.controller.setZoom(15.0)
                }
            }
            searchPlaces.isNotEmpty() -> {
                val first = searchPlaces.first()
                mapView.controller.animateTo(GeoPoint(first.lat, first.lon))
                mapView.controller.setZoom(14.0)
            }
        }
        mapView.invalidate()
    }

    // Update vehicle blue dot smoothly on GPS updates without rebuilding overlays
    LaunchedEffect(carLatitude, carLongitude, mapViewRef) {
        val mapView = mapViewRef ?: return@LaunchedEffect
        if (carLatitude != null && carLongitude != null) {
            vehiclePuckOverlay.updatePosition(carLatitude, carLongitude)
            if (!mapView.overlays.contains(vehiclePuckOverlay)) {
                mapView.overlays.add(vehiclePuckOverlay)
            }
            if (!hasCenteredInitialGps && activeRoute == null && selectedPlace == null && searchPlaces.isEmpty()) {
                mapView.controller.animateTo(GeoPoint(carLatitude, carLongitude))
                hasCenteredInitialGps = true
            }
            mapView.invalidate()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
    ) {
        AndroidView(
            factory = { ctx ->
                Configuration.getInstance().load(
                    ctx.applicationContext,
                    ctx.applicationContext.getSharedPreferences("osmdroid_prefs", Context.MODE_PRIVATE)
                )
                Configuration.getInstance().userAgentValue = ctx.packageName
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                    controller.setZoom(14.8)
                    val initLat = carLatitude ?: 6.9271
                    val initLon = carLongitude ?: 79.8612
                    controller.setCenter(GeoPoint(initLat, initLon))
                    overlayManager.tilesOverlay.setColorFilter(
                        if (darkTheme) nightSoftFilter else null
                    )
                    mapViewRef = this
                }
            },
            onRelease = { view ->
                if (mapViewRef === view) {
                    mapViewRef = null
                }
                view.onDetach()
            },
            modifier = Modifier
                .fillMaxSize()
                .testTag("embedded_cockpit_map")
        )

        // Minimal top-left map status pill
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Text(
                text = if (carLatitude != null && carLongitude != null) "Map • GPS Active"
                else "Map • Colombo",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        // Right-side simple Google-Maps-style Controls (Zoom +, Zoom -, Recenter, Clear Route)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MapOverlayControlButton(
                onClick = { mapViewRef?.controller?.zoomIn() },
                icon = { Icon(Icons.Rounded.Add, contentDescription = "Zoom In") }
            )
            MapOverlayControlButton(
                onClick = { mapViewRef?.controller?.zoomOut() },
                icon = { Icon(Icons.Rounded.Remove, contentDescription = "Zoom Out") }
            )
            MapOverlayControlButton(
                onClick = {
                    val lat = carLatitude ?: selectedPlace?.lat ?: 6.9271
                    val lon = carLongitude ?: selectedPlace?.lon ?: 79.8612
                    mapViewRef?.controller?.animateTo(GeoPoint(lat, lon))
                    mapViewRef?.controller?.setZoom(15.2)
                },
                icon = {
                    Icon(
                        Icons.Rounded.MyLocation,
                        contentDescription = "Center on Vehicle",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            )
            if (activeRoute != null) {
                MapOverlayControlButton(
                    onClick = onClearRoute,
                    icon = {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Clear Route",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun MapOverlayControlButton(
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        shape = CircleShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        shadowElevation = 4.dp
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(48.dp)
        ) {
            icon()
        }
    }
}

/**
 * Simple Google-Maps-style blue location puck with translucent accuracy halo.
 */
private class VehicleLocationPuckOverlay : Overlay() {
    private val geoPoint = GeoPoint(0.0, 0.0)
    private val screenPoint = Point()
    private var hasLocation = false

    private val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(46, 26, 115, 232)
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }
    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.rgb(26, 115, 232)
    }

    fun updatePosition(lat: Double, lon: Double) {
        geoPoint.setCoords(lat, lon)
        hasLocation = true
    }

    override fun draw(canvas: Canvas, mapView: MapView, shadow: Boolean) {
        if (shadow || !hasLocation) return
        val proj = mapView.projection ?: return
        proj.toPixels(geoPoint, screenPoint)
        val cx = screenPoint.x.toFloat()
        val cy = screenPoint.y.toFloat()
        if (cx < -60f || cx > mapView.width + 60f || cy < -60f || cy > mapView.height + 60f) return

        canvas.drawCircle(cx, cy, 26f, haloPaint)
        canvas.drawCircle(cx, cy, 13f, borderPaint)
        canvas.drawCircle(cx, cy, 9.5f, corePaint)
    }
}
