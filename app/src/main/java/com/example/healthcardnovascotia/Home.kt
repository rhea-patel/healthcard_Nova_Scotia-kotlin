package com.example.healthcardnovascotia

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.MediaStore
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.navigation.NavigationView
import android.Manifest
import android.graphics.Bitmap
import java.text.SimpleDateFormat
import android.os.Environment
import android.os.Parcel
import android.os.Parcelable
import android.util.Log
import android.widget.ImageView
import android.widget.Toast
import androidx.core.content.FileProvider
import com.google.firebase.auth.FirebaseAuth
import java.io.File
import java.io.FileOutputStream
import java.util.Date
import java.util.Locale


class Home() : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener,
    View.OnClickListener, Parcelable {

    lateinit var profile: LinearLayout
    private lateinit var auth: FirebaseAuth


    constructor(parcel: Parcel) : this() {

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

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
        getMenuInflater().inflate(R.menu.home, menu)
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
        if (id == R.id.nav_courses) {
            val intent = Intent(getApplicationContext(), MainActivity::class.java)
            startActivity(intent)
        } else if (id == R.id.nav_events) {
            val intent = Intent(getApplicationContext(), MainActivity::class.java)
            startActivity(intent)
        } else if (id == R.id.nav_lectures) {
            val intent = Intent(getApplicationContext(), MainActivity::class.java)
            startActivity(intent)
        } else if (id == R.id.nav_announcements) {
            val intent = Intent(getApplicationContext(), MainActivity::class.java)
            startActivity(intent)
        } else if (id == R.id.nav_settings) {
            val intent = Intent(getApplicationContext(), MainActivity::class.java)
            startActivity(intent)
        } else if (id == R.id.nav_logout) {
            finish()
        } else if (id == R.id.nav_share) {
        } else if (id == R.id.nav_rate) {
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


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            val imageBitmap = data?.extras?.get("data") as? Bitmap
            val imageFile = imageBitmap?.let { saveImageToExternalStorage(it) }
            if (imageFile != null) {
                Log.d("image","image not null")
                val finalImage = saveImageToExternalStorage(imageBitmap)
                sendEmailWithImage(finalImage)
            }
        }
    }



    private fun saveImageToExternalStorage(bitmap: Bitmap): File {
        val timeStamp: String =
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFileName = "JPEG_" + timeStamp + "_"

        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val image = File.createTempFile(
            imageFileName, /* prefix */
            ".jpg", /* suffix */
            storageDir /* directory */
        )

        FileOutputStream(image).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
        }

        return image
    }

    private fun sendEmailWithImage(imageFile: File) {
        val emailIntent = Intent(Intent.ACTION_SEND)
        emailIntent.type = "text/plain" // Set the MIME type to plain text

        // Add the email address you want to send the email to
        emailIntent.putExtra(Intent.EXTRA_EMAIL, arrayOf("healthcardsubmission@gmail.com"))

        // Set the subject of the email
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Health Card Document")

        // Attach the image file to the email
        val uri = FileProvider.getUriForFile(
            this,
            "com.example.healthcardnovascotia.fileprovider",
            imageFile
        )
        emailIntent.putExtra(Intent.EXTRA_STREAM, uri)

        // Add text content to the email
        emailIntent.putExtra(Intent.EXTRA_TEXT, "Attached is my document.")

        // Check if there's an email app available to handle the intent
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
