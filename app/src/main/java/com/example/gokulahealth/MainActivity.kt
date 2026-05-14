package com.example.gokulahealth

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.core.content.edit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var imgCow: ImageView
    private var imageUri: Uri? = null

    // 📸 Image Picker
    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                imageUri = it
                imgCow.setImageURI(it)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etCowName = findViewById<EditText>(R.id.etCowName)
        val etEarTag = findViewById<EditText>(R.id.etEarTag)
        val btnNext = findViewById<Button>(R.id.btnNext)
        val btnSelectImage = findViewById<Button>(R.id.btnSelectImage)
        imgCow = findViewById(R.id.imgCow)

        // 📸 Select Image
        btnSelectImage.setOnClickListener {
            imagePicker.launch("image/*")
        }

        // 👉 SAVE + NEXT
        btnNext.setOnClickListener {

            val cowName = etCowName.text.toString().trim()
            val earTag = etEarTag.text.toString().trim()

            if (cowName.isEmpty()) {
                Toast.makeText(this, "Enter Cow Name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ✅ Save selected cow (SharedPreferences CLEAN WAY)
            getSharedPreferences("GokulaHealth", Context.MODE_PRIVATE).edit {
                putString("cowName", cowName)
                putString("earTag", earTag)
            }

            // ✅ Save to Room DB (SAFE lifecycle)
            lifecycleScope.launch(Dispatchers.IO) {

                val db = AppDatabase.getDatabase(this@MainActivity)

                db.cowDao().insertCow(
                    Cow(
                        name = cowName,
                        earTag = earTag,
                        imageUri = imageUri?.toString()
                    )
                )

                withContext(Dispatchers.Main) {

                    Toast.makeText(
                        this@MainActivity,
                        "Cow Registered 🐄 Successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(this@MainActivity, CowDetailsActivity::class.java).apply {
                        putExtra("cowName", cowName)
                        putExtra("earTag", earTag)
                        putExtra("imageUri", imageUri?.toString())
                    }

                    startActivity(intent)

                    // ✅ prevents back crash / duplicate screens
                    finish()
                }
            }
        }
    }
}