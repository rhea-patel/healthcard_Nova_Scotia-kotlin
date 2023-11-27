package com.example.healthcardnovascotia

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

// Declare the class Announcement which inherits from AppCompatActivity
class Announcement : AppCompatActivity() {

    // Override the onCreate method, called when the activity is first created
    override fun onCreate(savedInstanceState: Bundle?) {
        // Call the superclass onCreate method
        super.onCreate(savedInstanceState)

        // Set the content view of the activity to the layout defined in activity_announcement.xml
        setContentView(R.layout.activity_announcement)

        // Enable the "Up" button in the action bar for navigation
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    // Override the onSupportNavigateUp method, called when the "Up" button in the action bar is pressed
    override fun onSupportNavigateUp(): Boolean {
        // Finish the current activity and navigate up (back)
        finish()
        return true
    }
}