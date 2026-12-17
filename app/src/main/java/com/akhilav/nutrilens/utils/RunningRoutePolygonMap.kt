package com.akhilav.nutrilens.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import org.maplibre.geojson.Polygon


@Composable
fun RunningRoutePolygonMap(
    modifier: Modifier = Modifier,
    routePoints: List<LatLng>
) {
    val context = LocalContext.current

    val mapView = remember {
        MapLibre.getInstance(context)

        MapView(context).apply {
            onCreate(null)
        }
    }

    // Reload the style only when the route data changes.
    val routeKey = remember(routePoints) {
        routePoints.hashCode()
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { view ->

            if (view.tag != routeKey) {
                view.tag = routeKey

                view.getMapAsync { map ->

                    val satelliteStyle = """
                        {
                          "version": 8,
                          "sources": {
                            "esri-satellite": {
                              "type": "raster",
                              "tiles": [
                                "https://services.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"
                              ],
                              "tileSize": 256,
                              "attribution": "Imagery © Esri, Maxar, Earthstar Geographics, and the GIS User Community"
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
                    """.trimIndent()

                    map.setStyle(
                        Style.Builder().fromJson(satelliteStyle)
                    ) { style ->

                        // Need at least 3 points to create a polygon.
                        if (routePoints.size < 3) return@setStyle

                        val polygonPoints = routePoints.toMutableList()

                        // Close the polygon.
                        if (polygonPoints.first() != polygonPoints.last()) {
                            polygonPoints.add(polygonPoints.first())
                        }

                        val polygon = Polygon.fromLngLats(
                            listOf(
                                polygonPoints.map { point ->
                                    Point.fromLngLat(
                                        point.longitude,
                                        point.latitude
                                    )
                                }
                            )
                        )

                        val feature = Feature.fromGeometry(polygon)

                        style.addSource(
                            GeoJsonSource(
                                "running-route-polygon",
                                FeatureCollection.fromFeature(feature)
                            )
                        )

                        // Translucent teal polygon.
                        style.addLayer(
                            FillLayer(
                                "running-route-fill",
                                "running-route-polygon"
                            ).withProperties(
                                PropertyFactory.fillColor("#00BFA5"),
                                PropertyFactory.fillOpacity(0.30f)
                            )
                        )

                        // Teal polygon border.
                        style.addLayer(
                            LineLayer(
                                "running-route-border",
                                "running-route-polygon"
                            ).withProperties(
                                PropertyFactory.lineColor("#00E5C3"),
                                PropertyFactory.lineWidth(3f),
                                PropertyFactory.lineOpacity(1f)
                            )
                        )

                        // Fit the camera around the saved route.
                        val bounds = LatLngBounds.Builder()

                        routePoints.forEach { point ->
                            bounds.include(point)
                        }
                        map.uiSettings.apply {
                            isScrollGesturesEnabled = false
                            isZoomGesturesEnabled = false
                            isRotateGesturesEnabled = false
                            isTiltGesturesEnabled = false
                            isDoubleTapGesturesEnabled = false
                            isQuickZoomGesturesEnabled = false
                        }

                        map.animateCamera(
                            CameraUpdateFactory.newLatLngBounds(
                                bounds.build(),
                                45
                            )
                        )
                    }
                }
            }
        }
    )
}
