package com.example.healthcardnovascotia

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.Window
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity

class SplashScreenActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Hide the title bar
        requestWindowFeature(Window.FEATURE_NO_TITLE)

        // Set flags to make the splash screen full screen
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )

        // Set the layout for the splash screen
        setContentView(R.layout.splash_screen)

        // Create a handler to delay the navigation
        val timerHandler = Handler()
        timerHandler.postDelayed({
            // Create an intent to navigate to the LoginScreen
            val intent = Intent(this, LoginScreen::class.java)
            // Start the LoginScreen activity
            startActivity(intent)
            // Finish the current splash screen activity
            finish()
        }, 3000) // Delay for 3000 milliseconds (3 seconds)
    }
}
