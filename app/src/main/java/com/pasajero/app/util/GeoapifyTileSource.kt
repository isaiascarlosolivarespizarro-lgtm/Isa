package com.pasajero.app.util

import com.pasajero.app.BuildConfig
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourcePolicy
import org.osmdroid.util.MapTileIndex

/**
 * osmdroid tile source backed by Geoapify raster tiles.
 * Light uses "osm-bright", dark uses "dark-matter" for the dark theme.
 */
object GeoapifyTileSource {

    private const val SIZE = 256

    fun create(dark: Boolean): OnlineTileSourceBase {
        val style = if (dark) "dark-matter" else "osm-bright"
        val name = "geoapify-$style"
        return object : OnlineTileSourceBase(
            name, 0, 20, SIZE, ".png",
            arrayOf("https://maps.geoapify.com/v1/tile/$style/"),
            "© Geoapify © OpenStreetMap contributors",
            TileSourcePolicy(
                2,
                TileSourcePolicy.FLAG_NO_BULK
                    or TileSourcePolicy.FLAG_NO_PREVENTIVE
                    or TileSourcePolicy.FLAG_USER_AGENT_MEANINGFUL
            )
        ) {
            override fun getTileURLString(pMapTileIndex: Long): String {
                val z = MapTileIndex.getZoom(pMapTileIndex)
                val x = MapTileIndex.getX(pMapTileIndex)
                val y = MapTileIndex.getY(pMapTileIndex)
                return "$baseUrl$z/$x/$y.png?apiKey=${BuildConfig.GEOAPIFY_API_KEY}"
            }
        }
    }
}
