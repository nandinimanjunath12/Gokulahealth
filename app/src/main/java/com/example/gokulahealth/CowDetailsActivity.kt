package com.example.gokulahealth

import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class CowDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cow_details)

        // ✅ TOOLBAR SETUP (BACK ARROW)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        toolbar.setNavigationOnClickListener {
            finish()
        }

        val tvDetails = findViewById<TextView>(R.id.tvDetails)
        val imgCow = findViewById<ImageView>(R.id.imgCowDetail)

        val cowName = intent.getStringExtra("cowName") ?: "Not Found"
        val earTag = intent.getStringExtra("earTag") ?: "Not Found"
        val imageUri = intent.getStringExtra("imageUri")

        tvDetails.text = "🐄 Name: $cowName\n🏷 Ear Tag: $earTag"

        if (!imageUri.isNullOrEmpty()) {
            imgCow.setImageURI(Uri.parse(imageUri))
        }
    }
}