package com.example.healthcardnovascotia

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class OngoingEvents : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_events)
        // Set up the action bar to display the "Up" button for navigation
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onSupportNavigateUp(): Boolean {
        // Handle the "Up" button press
        finish()
        return true
    }
}
