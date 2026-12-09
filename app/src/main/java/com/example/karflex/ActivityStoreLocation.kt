package com.example.karflex

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.karflex.databinding.ActivityStoreLocationBinding
import com.example.karflex.util.InsetsUtil
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import java.io.File

class ActivityStoreLocation : AppCompatActivity() {

    companion object {
        private const val STORE_LATITUDE = -6.201733
        private const val STORE_LONGITUDE = 106.781592
        private const val DEFAULT_ZOOM = 17.0
    }

    private lateinit var binding: ActivityStoreLocationBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        configureOsmdroid()
        InsetsUtil.setupEdgeToEdge(this, darkStatusIcons = false)
        binding = ActivityStoreLocationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        InsetsUtil.applySystemBarsPadding(binding.appBarLocation, bottom = false, sides = false)
        InsetsUtil.applySystemBarsPadding(binding.rootStoreLocation, top = false)   // tombol zoom tidak tertutup nav bar

        binding.toolbarLocation.setNavigationOnClickListener { finish() }

        setupMap()
    }

    private fun configureOsmdroid() {
        val config = Configuration.getInstance()
        config.load(this, getSharedPreferences("osmdroid_prefs", MODE_PRIVATE))


        config.userAgentValue = "KarFlexStudentApp/1.0 (mobile technology course project; contact: oppojokerf111@gmail.com)"

        val basePath = File(cacheDir, "osmdroid")
        config.osmdroidBasePath = basePath
        config.osmdroidTileCache = File(basePath, "tiles")
    }

    private fun setupMap() {
        val storeLocation = GeoPoint(STORE_LATITUDE, STORE_LONGITUDE)

        binding.mapView.apply {
            setTileSource(TileSourceFactory.OpenTopo)
            setMultiTouchControls(true)
            controller.setZoom(DEFAULT_ZOOM)
            controller.setCenter(storeLocation)
        }


        val marker = Marker(binding.mapView).apply {
            position = storeLocation
            title = getString(R.string.map_marker_name)
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        }
        binding.mapView.overlays.add(marker)
        marker.showInfoWindow()


        binding.mapView.overlays.add(CopyrightOverlay(this))
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.mapView.onDetach()
    }
}