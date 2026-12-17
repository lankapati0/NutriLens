package com.akhilav.nutrilens.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import android.location.Location
import android.graphics.Color

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView

import androidx.lifecycle.compose.LocalLifecycleOwner
import com.akhilav.nutrilens.ui.theme.BrandOceanTeal

import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style

import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory.*

import org.maplibre.android.style.sources.GeoJsonSource

import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

private const val ROUTE_SOURCE_ID = "running-route-source"
private const val RUNNER_SOURCE_ID = "running-runner-source"
private const val ROUTE_GLOW_LAYER = "running-route-glow"
private const val ROUTE_LINE_LAYER = "running-route-line"
private const val RUNNER_GLOW_LAYER = "running-runner-glow"
private const val RUNNER_MARKER_LAYER = "running-runner-marker"


private const val RUNNING_MAP_STYLE = """
{
  "version": 8,
  "sources": {
    "esri-satellite": {
      "type": "raster",
      "tiles": [
        "https://services.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"
      ],
      "tileSize": 256,
      "attribution": "Imagery © Esri and its data providers"
    }
  },
  "layers": [
    {
      "id": "satellite-layer",
      "type": "raster",
      "source": "esri-satellite"
    }
  ]
}
"""


@Composable
fun RunningMapLibre(
    modifier: Modifier = Modifier,
    locations: List<Location>,
    isPaused: Boolean
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapState = remember {
        mutableStateOf<MapLibreMap?>(null)
    }

    val styleReady = remember {
        mutableStateOf(false)
    }

    val routeColor = BrandOceanTeal.toArgb()

    val mapView = remember {
        MapLibre.getInstance(context)

        MapView(context).apply {
            onCreate(null)
            getMapAsync { map ->
                map.setStyle(Style.Builder().fromJson(RUNNING_MAP_STYLE)) { style ->
                    val emptyCollection =
                        FeatureCollection.fromFeatures(emptyArray<Feature>())

                    // Route source
                    style.addSource(
                        GeoJsonSource(
                            ROUTE_SOURCE_ID,
                            emptyCollection
                        )
                    )

                    // Current runner source
                    style.addSource(
                        GeoJsonSource(
                            RUNNER_SOURCE_ID,
                            emptyCollection
                        )
                    )

                    // Outer glowing route
                    style.addLayer(
                        LineLayer(
                            ROUTE_GLOW_LAYER,
                            ROUTE_SOURCE_ID
                        ).withProperties(
                            lineColor(routeColor),
                            lineWidth(14f),
                            lineOpacity(0.30f),
                            lineBlur(5f),
                            lineCap(Property.LINE_CAP_ROUND),
                            lineJoin(Property.LINE_JOIN_ROUND)
                        )
                    )

                    // Main teal route
                    style.addLayer(
                        LineLayer(
                            ROUTE_LINE_LAYER,
                            ROUTE_SOURCE_ID
                        ).withProperties(
                            lineColor(routeColor),
                            lineWidth(5.5f),
                            lineOpacity(1f),
                            lineCap(Property.LINE_CAP_ROUND),
                            lineJoin(Property.LINE_JOIN_ROUND)
                        )
                    )

                    // Runner outer glow
                    style.addLayer(
                        CircleLayer(
                            RUNNER_GLOW_LAYER,
                            RUNNER_SOURCE_ID
                        ).withProperties(
                            circleRadius(14f),
                            circleColor(routeColor),
                            circleOpacity(0.30f),
                            circleBlur(0.7f)
                        )
                    )

                    // Runner center marker
                    style.addLayer(
                        CircleLayer(
                            RUNNER_MARKER_LAYER,
                            RUNNER_SOURCE_ID
                        ).withProperties(
                            circleRadius(7f),
                            circleColor(routeColor),
                            circleStrokeColor(Color.WHITE),
                            circleStrokeWidth(2.5f)
                        )
                    )

                    mapState.value = map
                    styleReady.value = true
                }

                map.cameraPosition =
                    CameraPosition.Builder()
                        .target(LatLng(20.0, 0.0))
                        .zoom(2.0)
                        .build()
            }
        }
    }

    // Update route and runner position
    val latestLocation = locations.lastOrNull()

    LaunchedEffect(
        locations.size,
        latestLocation?.latitude,
        latestLocation?.longitude,
        isPaused,
        styleReady.value
    ) {
        val map = mapState.value ?: return@LaunchedEffect

        if (!styleReady.value) return@LaunchedEffect

        val style = map.style ?: return@LaunchedEffect

        val routeSource =
            style.getSourceAs<GeoJsonSource>(ROUTE_SOURCE_ID)
                ?: return@LaunchedEffect

        val runnerSource =
            style.getSourceAs<GeoJsonSource>(RUNNER_SOURCE_ID)
                ?: return@LaunchedEffect

        val routePoints = locations.map {
            Point.fromLngLat(
                it.longitude,
                it.latitude
            )
        }

        // Update route line
        if (routePoints.size >= 2) {

            val route = LineString.fromLngLats(routePoints)

            routeSource.setGeoJson(
                Feature.fromGeometry(route)
            )

        } else {

            routeSource.setGeoJson(
                FeatureCollection.fromFeatures(
                    emptyArray<Feature>()
                )
            )
        }

        // Update runner marker
        latestLocation?.let { location ->

            val runnerPoint = Point.fromLngLat(
                location.longitude,
                location.latitude
            )

            runnerSource.setGeoJson(
                Feature.fromGeometry(runnerPoint)
            )

            // Follow runner only when running
            if (!isPaused) {

                map.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        LatLng(
                            location.latitude,
                            location.longitude
                        ),
                        17.0
                    ),
                    700
                )
            }
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier
    )

    // Map lifecycle
    DisposableEffect(mapView, lifecycleOwner) {

        val observer = LifecycleEventObserver { _, event ->

            when (event) {

                Lifecycle.Event.ON_START ->
                    mapView.onStart()

                Lifecycle.Event.ON_RESUME ->
                    mapView.onResume()

                Lifecycle.Event.ON_PAUSE ->
                    mapView.onPause()

                Lifecycle.Event.ON_STOP ->
                    mapView.onStop()

                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        if (
            lifecycleOwner.lifecycle.currentState.isAtLeast(
                Lifecycle.State.STARTED
            )
        ) {
            mapView.onStart()
        }

        if (
            lifecycleOwner.lifecycle.currentState.isAtLeast(
                Lifecycle.State.RESUMED
            )
        ) {
            mapView.onResume()
        }

        onDispose {

            lifecycleOwner.lifecycle.removeObserver(observer)

            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }
}
