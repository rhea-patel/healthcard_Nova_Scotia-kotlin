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

    lateinit var profile: LinearLayout
    private lateinit var auth: FirebaseAuth
    private lateinit var ongViewAllTextView: TextView
    private lateinit var annViewAll: TextView


    private var userEmail: String? = null
    constructor(parcel: Parcel) : this() {

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        setContentView(R.layout.activity_home)
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        userEmail = intent.getStringExtra("USER_EMAIL")

        val fab: FloatingActionButton = findViewById(R.id.fab)
        fab.setOnClickListener {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                openCamera()
            } else {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.CAMERA),
                    REQUEST_CAMERA_PERMISSION
                )
            }
        }
        val drawer: DrawerLayout = findViewById(R.id.drawer_layout)
        val navigationView: NavigationView = findViewById(R.id.nav_view)
        val toggle = ActionBarDrawerToggle(
            this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close
        )
        drawer.addDrawerListener(toggle)
        toggle.syncState()
        navigationView.setNavigationItemSelectedListener(this)
        val header: View = navigationView.getHeaderView(0)
        profile = header.findViewById(R.id.profile)
        profile.setOnClickListener(this)

        // Find your TextView by its ID
        ongViewAllTextView = findViewById(R.id.ongviewall)

        // Set an OnClickListener to the TextView
        ongViewAllTextView.setOnClickListener {
            // When clicked, open the FAQ page
            val intent = Intent(this, OngoingEvents::class.java)
            startActivity(intent)
        }

        annViewAll = findViewById(R.id.viewAllAnnouncement)


        annViewAll.setOnClickListener {
            // When clicked, open the FAQ page
            val intent = Intent(this, Announcement::class.java)
            startActivity(intent)
        }
    }

    override fun onBackPressed() {
        val drawer: DrawerLayout = findViewById(R.id.drawer_layout)
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.home, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the com.example.healthcardnovascotia.Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        val id = item.itemId
        return super.onOptionsItemSelected(item)
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        // Handle navigation view item clicks here.
        val id = item.itemId
        if (id == R.id.nav_faq) {
            val intent = Intent(applicationContext, Faq::class.java)
            startActivity(intent)
        } else if (id == R.id.nav_my_documents) {
            val intentUserEmailDocument = Intent(this, MyDocuments::class.java).apply { putExtra("USER_EMAIL", userEmail)}
            startActivity(intentUserEmailDocument)

        } else if (id == R.id.nav_upload) {
            val intent = Intent(applicationContext, MainActivity::class.java)
            startActivity(intent)
        } else if (id == R.id.nav_share) {
            val intent = Intent(applicationContext, MainActivity::class.java)
            startActivity(intent)
        } else if (id == R.id.nav_maps) {
            val intent = Intent(applicationContext, Maps::class.java)
            startActivity(intent)
        } else if (id == R.id.nav_logout) {
            finish()
        }
        val drawer: DrawerLayout = findViewById(R.id.drawer_layout)
        drawer.closeDrawer(GravityCompat.START)
        return true
    }


    override fun onClick(view: View) {
        if (view.id == R.id.profile) {
            val intent = Intent(this, MyProfile::class.java)
            startActivity(intent)
        }
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {

    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<Home> {
        private const val TAG = "HomeActivity"
        private const val REQUEST_IMAGE_CAPTURE = 1
        private const val REQUEST_CAMERA_PERMISSION = 100

        override fun createFromParcel(parcel: Parcel): Home {
            return Home(parcel)
        }

        override fun newArray(size: Int): Array<Home?> {
            return arrayOfNulls(size)
        }
    }

    private fun openCamera() {
        val cameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intent.resolveActivity(packageManager) != null) {
            startActivityForResult(cameraIntent, REQUEST_IMAGE_CAPTURE)
        } else {
            Toast.makeText(this, "No camera app available", Toast.LENGTH_SHORT).show()
        }
    }



    @SuppressLint("SuspiciousIndentation")
    private fun uploadImageToFirebaseStorage(imageFile: File) {
        val userEmail = intent.getStringExtra("USER_EMAIL")
        Log.d("current user", "Current user is: $userEmail")
        if (userEmail.isNullOrEmpty()) {
            Toast.makeText(this, "Please sign in to upload images", Toast.LENGTH_LONG).show()
            return
        }
        val storageRef = FirebaseStorage.getInstance().reference
        val imageRef = storageRef.child("images/${imageFile.name}")
        val uploadTask = imageRef.putFile(Uri.fromFile(imageFile))

            uploadTask.addOnSuccessListener {
                imageRef.downloadUrl.addOnSuccessListener { uri ->
                    userEmail?.let { email ->
                        saveDataToFirestore(uri.toString(), email)
                    }
                }
            }.addOnFailureListener {
            // Handle unsuccessful uploads
            Toast.makeText(this, "Failed to upload image", Toast.LENGTH_LONG).show()
        }
    }

    private fun saveDataToFirestore(imageUrl: String, emailId: String) {
        val data = hashMapOf(
            "imageUrl" to imageUrl,
            "emailId" to emailId
        )
        val db = FirebaseFirestore.getInstance()
        db.collection("images")
            .add(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Image data saved", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error saving image data", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            val imageBitmap = data?.extras?.get("data") as? Bitmap
            val imageFile = imageBitmap?.let { saveImageToExternalStorage(it) }
            if (imageFile != null) {
                uploadImageToFirebaseStorage(imageFile)
                sendEmailWithImage(imageFile)
            }
        }
    }

    private fun saveImageToExternalStorage(bitmap: Bitmap): File {
        val timeStamp: String =
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "JPEG_" + timeStamp + "_"

        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val image = File.createTempFile(
            imageFileName,
            ".jpeg",
            storageDir
        )

        FileOutputStream(image).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
        }

        return image
    }

    private fun sendEmailWithImage(imageFile: File) {
        // First, get the Uri for the file using FileProvider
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
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                openCamera()
            } else {
                Toast.makeText(this, "Camera permission is required to use this feature", Toast.LENGTH_LONG).show()
            }
        }
    }
}
