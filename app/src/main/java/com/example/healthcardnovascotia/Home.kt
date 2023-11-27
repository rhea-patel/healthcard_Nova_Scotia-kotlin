package com.example.healthcardnovascotia

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.icu.text.SimpleDateFormat
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Parcel
import android.os.Parcelable
import android.provider.MediaStore
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.navigation.NavigationView
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.io.File
import java.io.FileOutputStream
import java.util.Date
import java.util.Locale


class Home() : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener,
    View.OnClickListener, Parcelable {

    // Declare necessary properties
    lateinit var profile: LinearLayout
    private lateinit var auth: FirebaseAuth
    private lateinit var ongViewAllTextView: TextView
    private lateinit var annViewAll: TextView

    // Initialize userEmail property
    private var userEmail: String? = null

    // Secondary constructor required for Parcelable implementation
    constructor(parcel: Parcel) : this() {

    }

    // Override the onCreate method to set up the activity
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Firebase
        FirebaseApp.initializeApp(this)

        // Set the content view from the layout resource file
        setContentView(R.layout.activity_home)

        // Get the toolbar from the layout
        val toolbar: Toolbar = findViewById(R.id.toolbar)

        // Set the toolbar as the action bar
        setSupportActionBar(toolbar)

        // Retrieve the user email from the intent
        userEmail = intent.getStringExtra("USER_EMAIL")

        // Set up the Floating Action Button (FAB) and its click listener
        val fab: FloatingActionButton = findViewById(R.id.fab)
        fab.setOnClickListener {
            // Check camera permission and open the camera if granted
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                openCamera()
            } else {
                // Request camera permission if not granted
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.CAMERA),
                    REQUEST_CAMERA_PERMISSION
                )
            }
        }

        // Set up the DrawerLayout, NavigationView, and ActionBarDrawerToggle
        val drawer: DrawerLayout = findViewById(R.id.drawer_layout)
        val navigationView: NavigationView = findViewById(R.id.nav_view)
        val toggle = ActionBarDrawerToggle(
            this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close
        )
        drawer.addDrawerListener(toggle)
        toggle.syncState()

        // Set the navigation item click listener
        navigationView.setNavigationItemSelectedListener(this)

        // Get the header view of the navigation drawer
        val header: View = navigationView.getHeaderView(0)

        // Find the profile LinearLayout in the header
        profile = header.findViewById(R.id.profile)

        // Set click listener for the profile
        profile.setOnClickListener(this)

        // Find TextView for ongoing events in the layout
        ongViewAllTextView = findViewById(R.id.ongviewall)

        // Set click listener for ongoing events TextView
        ongViewAllTextView.setOnClickListener {
            // Open the OngoingEvents activity when clicked
            val intent = Intent(this, OngoingEvents::class.java)
            startActivity(intent)
        }

        // Find TextView for announcements in the layout
        annViewAll = findViewById(R.id.viewAllAnnouncement)

        // Set click listener for announcements TextView
        annViewAll.setOnClickListener {
            // Open the Announcement activity when clicked
            val intent = Intent(this, Announcement::class.java)
            startActivity(intent)
        }
    }




    override fun onBackPressed() {
        // Handle the back button press
        val drawer: DrawerLayout = findViewById(R.id.drawer_layout)
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            // If the navigation drawer is open, close it
            drawer.closeDrawer(GravityCompat.START)
        } else {
            // If the navigation drawer is not open, proceed with the default behavior
            super.onBackPressed()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.home, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle action bar item clicks here.
        // The action bar will automatically handle clicks on the Home/Up button,
        // so long as you specify a parent activity in AndroidManifest.xml.
        val id = item.itemId
        return super.onOptionsItemSelected(item)
    }


    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        // Handle navigation view item clicks here.
        val id = item.itemId
        if (id == R.id.nav_faq) {
            // Open FAQ activity
            val intent = Intent(applicationContext, Faq::class.java)
            startActivity(intent)
        } else if (id == R.id.nav_my_documents) {
            // Open MyDocuments activity with user email as an extra
            val intentUserEmailDocument = Intent(this, MyDocuments::class.java).apply { putExtra("USER_EMAIL", userEmail)}
            startActivity(intentUserEmailDocument)
        } else if (id == R.id.nav_upload) {
            // Open MainActivity (or another appropriate activity) for upload
            val intent = Intent(applicationContext, MainActivity::class.java)
            startActivity(intent)
        } else if (id == R.id.nav_share) {
            // Open MainActivity (or another appropriate activity) for sharing
            val intent = Intent(applicationContext, MainActivity::class.java)
            startActivity(intent)
        } else if (id == R.id.nav_maps) {
            // Open Maps activity
            val intent = Intent(applicationContext, Maps::class.java)
            startActivity(intent)
        } else if (id == R.id.nav_logout) {
            // Finish the current activity to logout
            finish()
        }
        val drawer: DrawerLayout = findViewById(R.id.drawer_layout)
        drawer.closeDrawer(GravityCompat.START)
        return true
    }

    override fun onClick(view: View) {
        if (view.id == R.id.profile) {
            // Open MyProfile activity
            val intent = Intent(this, MyProfile::class.java)
            startActivity(intent)
        }
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        // Implementation for Parcelable interface, not specified in the provided code
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<Home> {
        // Constants for logging and request codes
        private const val TAG = "HomeActivity"
        private const val REQUEST_IMAGE_CAPTURE = 1
        private const val REQUEST_CAMERA_PERMISSION = 100

        // Parcelable interface methods for creating instances from a Parcel
        override fun createFromParcel(parcel: Parcel): Home {
            return Home(parcel)
        }

        override fun newArray(size: Int): Array<Home?> {
            return arrayOfNulls(size)
        }
    }

    // Function to open the device's camera
    private fun openCamera() {
        // Create an Intent for capturing an image
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

        // Check if there is a camera app available to handle the intent
        if (intent.resolveActivity(packageManager) != null) {
            // Start the camera activity with the specified request code
            startActivityForResult(cameraIntent, REQUEST_IMAGE_CAPTURE)
        } else {
            // Display a toast message if no camera app is available
            Toast.makeText(this, "No camera app available", Toast.LENGTH_SHORT).show()
        }
    }



    @SuppressLint("SuspiciousIndentation")
    private fun uploadImageToFirebaseStorage(imageFile: File) {
        // Get the user email from the intent
        val userEmail = intent.getStringExtra("USER_EMAIL")
        // Log the current user's email to the debug console
        Log.d("current user", "Current user is: $userEmail")

        // Check if user email is null or empty
        if (userEmail.isNullOrEmpty()) {
            // Display a toast message if user is not signed in
            Toast.makeText(this, "Please sign in to upload images", Toast.LENGTH_LONG).show()
            return
        }

        // Get a reference to the Firebase Storage
        val storageRef = FirebaseStorage.getInstance().reference
        // Create a reference to the image file in Firebase Storage
        val imageRef = storageRef.child("images/${imageFile.name}")

        // Upload the image file to Firebase Storage
        val uploadTask = imageRef.putFile(Uri.fromFile(imageFile))

        // Set up listeners for upload success and failure
        uploadTask.addOnSuccessListener {
            // On successful upload, get the download URL of the image
            imageRef.downloadUrl.addOnSuccessListener { uri ->
                // Pass the image URL and user email to saveDataToFirestore function
                userEmail?.let { email ->
                    saveDataToFirestore(uri.toString(), email)
                }
            }
        }.addOnFailureListener {
            // Handle unsuccessful uploads and display a toast message
            Toast.makeText(this, "Failed to upload image", Toast.LENGTH_LONG).show()
        }
    }


    private fun saveDataToFirestore(imageUrl: String, emailId: String) {
        // Create a HashMap to store image data
        val data = hashMapOf(
            "imageUrl" to imageUrl,
            "emailId" to emailId
        )
        // Get an instance of the Firestore database
        val db = FirebaseFirestore.getInstance()
        // Add image data to the "images" collection in Firestore
        db.collection("images")
            .add(data)
            .addOnSuccessListener {
                // Display a toast on success
                Toast.makeText(this, "Image data saved", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                // Display a toast on failure
                Toast.makeText(this, "Error saving image data", Toast.LENGTH_SHORT).show()
            }
    }



    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        // Check if the result is from capturing an image and if the result is successful
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            // Retrieve the captured image as a bitmap
            val imageBitmap = data?.extras?.get("data") as? Bitmap
            // Save the image to external storage and get the image file
            val imageFile = imageBitmap?.let { saveImageToExternalStorage(it) }
            // Check if the image file is not null
            if (imageFile != null) {
                // Upload the image to Firebase Storage
                uploadImageToFirebaseStorage(imageFile)
                // Send an email with the image as an attachment
                sendEmailWithImage(imageFile)
                // Call saveDataToFirestore function to save image data to Firestore
                saveDataToFirestore(imageFile.toString(), userEmail ?: "")
            }
        }
    }


    private fun saveImageToExternalStorage(bitmap: Bitmap): File {
        // Get the current timestamp to create a unique image file name
        val timeStamp: String =
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())

        // Create a unique image file name using the timestamp
        val imageFileName = "JPEG_" + timeStamp + "_"

        // Get the directory where the image will be saved
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)

        // Create a temporary image file with a unique name and specified extension (.jpeg)
        val image = File.createTempFile(
            imageFileName,
            ".jpeg",
            storageDir
        )

        // Write the Bitmap data to the file using FileOutputStream
        FileOutputStream(image).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
        }

        // Return the reference to the created image file
        return image
    }


    private fun sendEmailWithImage(imageFile: File) {
        // Get the Uri for the file using FileProvider
        val uri = FileProvider.getUriForFile(
            this@Home,
            "com.example.healthcardnovascotia.fileprovider",
            imageFile
        )

        // Create an Intent for sending the email
        val emailIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain" // Set the MIME type to plain text
            putExtra(Intent.EXTRA_EMAIL, arrayOf("healthcardsubmission@gmail.com")) // Recipient's email
            putExtra(Intent.EXTRA_SUBJECT, "Health Card Document") // Email subject
            putExtra(Intent.EXTRA_STREAM, uri) // Attach the image Uri
            putExtra(Intent.EXTRA_TEXT, "Attached is my document.") // Email body
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) // Grant temporary read permission
        }

        // Launch the email app
        if (emailIntent.resolveActivity(packageManager) != null) {
            startActivity(Intent.createChooser(emailIntent, "Send email..."))
        } else {
            Toast.makeText(this, "No email app available", Toast.LENGTH_SHORT).show()
        }
    }


    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        // Check if the result is for the camera permission request
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            // Check if the permission was granted
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                // If permission granted, open the camera
                openCamera()
            } else {
                // If permission not granted, show a toast message
                Toast.makeText(
                    this,
                    "Camera permission is required to use this feature",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
