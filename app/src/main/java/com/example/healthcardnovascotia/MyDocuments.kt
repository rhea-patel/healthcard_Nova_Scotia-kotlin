package com.example.healthcardnovascotia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import coil.compose.AsyncImage
import com.example.healthcardnovascotia.ui.theme.HEALTHCARDNOVASCOTIATheme
import com.google.firebase.firestore.FirebaseFirestore


class MyDocuments : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Call the superclass onCreate method
        super.onCreate(savedInstanceState)

        // Set the content view using Jetpack Compose
        setContent {
            // Retrieve user email from the intent
            val userEmail = intent.getStringExtra("USER_EMAIL")

            // Create a mutable state to hold the image URL
            val imageUrl = remember { mutableStateOf("") }

            // Fetch images only if userEmail is available
            if (!userEmail.isNullOrEmpty()) {
                // Query Firestore for images based on the user's email
                FirebaseFirestore.getInstance().collection("images")
                    .whereEqualTo("emailId", userEmail)
                    .get()
                    .addOnSuccessListener { documents ->
                        for (document in documents) {
                            // Get the image URL from Firestore
                            imageUrl.value = document.getString("imageUrl") ?: ""
                            break // Display the first image found
                        }
                    }
            }

            // Set up the Compose UI using the HEALTHCARDNOVASCOTIATheme
            HEALTHCARDNOVASCOTIATheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Display the user's image using the UserImage composable
                    UserImage(imageUrl.value)
                }
            }
        }
    }
}

// Composable function to display the user's image or a message if no document is found
@Composable
fun UserImage(imageUrl: String, modifier: Modifier = Modifier) {
    // Check if the image URL is not empty
    if (imageUrl.isNotEmpty()) {
        // Display the image using the AsyncImage composable
        AsyncImage(
            model = imageUrl,
            contentDescription = "User Documents",
            modifier = modifier
        )
    } else {
        // Display a message if no document is found
        Text("No Document found", modifier = modifier)
    }
}


