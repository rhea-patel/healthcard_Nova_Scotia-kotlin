package com.example.healthcardnovascotia


import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.ComponentActivity

class share : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_share)

        val sharePrintButton: Button = findViewById(R.id.buttonSharePrint)
        sharePrintButton.setOnClickListener {
            shareProfileViaBluetooth()
        }
    }

    private fun shareProfileViaBluetooth() {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, createProfileText())
            // Optional: You can also add a subject or other extras if needed
        }

        val bluetoothIntent = Intent.createChooser(shareIntent, "Share Profile")
        bluetoothIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(bluetoothIntent)
    }

    private fun createProfileText(): String {
        // Create the text representing the profile to be shared
        // This is where you format the profile information to text
        return "Name: Anita Jean Walker\nCard Number: 1234 - 5678 - 890 - XX"
    }
}
