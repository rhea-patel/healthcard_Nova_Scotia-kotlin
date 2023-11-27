package com.example.healthcardnovascotia

import android.os.Bundle
import android.util.Log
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
        super.onCreate(savedInstanceState)

        setContent {
            val userEmail = intent.getStringExtra("USER_EMAIL")
            Log.d("user email","User email: "+userEmail)
            val imageUrl = remember { mutableStateOf("") }

            if (!userEmail.isNullOrEmpty()) {
                // Fetch images only if userEmail is available
                FirebaseFirestore.getInstance().collection("images")
                    .whereEqualTo("emailId", userEmail)
                    .get()
                    .addOnSuccessListener { documents ->
                        for (document in documents) {
                            imageUrl.value = document.getString("imageUrl") ?: ""
                            break
                        }
                    }
            }

            HEALTHCARDNOVASCOTIATheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    UserImage(imageUrl.value)
                }
            }
        }

    }

}
@Composable
fun UserImage(imageUrl: String, modifier: Modifier = Modifier) {
    if (imageUrl.isNotEmpty()) {
        AsyncImage(
            model = imageUrl,
            contentDescription = "User Documents",
            modifier = modifier
        )
    } else {
        Text("No Document found", modifier = modifier)
    }
}


