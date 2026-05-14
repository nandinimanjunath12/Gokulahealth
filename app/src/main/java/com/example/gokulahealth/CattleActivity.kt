package com.example.gokulahealth   // keep your package name if different

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CattleActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_cattle)

        val etName = findViewById<EditText>(R.id.etName)
        val etTag = findViewById<EditText>(R.id.etTag)
        val btnSave = findViewById<Button>(R.id.btnSave)

        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val tag = etTag.text.toString()

            Toast.makeText(this, "Saved: $name ($tag)", Toast.LENGTH_SHORT).show()
        }
    }
}