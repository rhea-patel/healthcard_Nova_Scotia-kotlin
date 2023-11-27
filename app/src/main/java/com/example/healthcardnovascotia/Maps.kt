package com.example.healthcardnovascotia

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions

class Maps : AppCompatActivity(), OnMapReadyCallback {

    private var mMap: GoogleMap? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        val mapFragment: SupportMapFragment =
            supportFragmentManager.findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        // Add a marker for the destination
        val destination = LatLng(44.689146, -63.566595)
        mMap?.addMarker(
            MarkerOptions().position(destination)
                .title("Destination: MSI Cards Office")
        )

        // Add a marker for Dalhousie University
        val dalhousieUniversity = LatLng(44.6368, -63.5912)
        mMap?.addMarker(
            MarkerOptions().position(dalhousieUniversity)
                .title("Dalhousie University, Halifax")
        )

        // Draw a red line (polyline) from the destination to Dalhousie University
        val polylineOptions = PolylineOptions()
            .add(destination, dalhousieUniversity)
            .width(5f)
            .color(Color.RED)

        mMap?.addPolyline(polylineOptions)

        // Move the camera to the destination location
        mMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(destination, 15.0f))
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
