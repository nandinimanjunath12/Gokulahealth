package com.example.gokulahealth

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Feature cards
        val btnRegisterCow = findViewById<MaterialCardView>(R.id.btnRegisterCow)
        val btnCattleList = findViewById<MaterialCardView>(R.id.btnCattleList)
        val btnMilkDiary = findViewById<MaterialCardView>(R.id.btnMilkDiary)
        val btnMilkHistory = findViewById<MaterialCardView>(R.id.btnMilkHistory)
        val btnGraph = findViewById<MaterialCardView>(R.id.btnGraph)
        val btnVaccination = findViewById<MaterialCardView>(R.id.btnVaccination)

        // AI Button
        val btnAI = findViewById<Button>(R.id.btnAI)

        // 1. Add Cow
        btnRegisterCow.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        // 2. Cattle List
        btnCattleList.setOnClickListener {
            startActivity(Intent(this, CowListActivity::class.java))
        }

        // 3. Milk Entry
        btnMilkDiary.setOnClickListener {
            startActivity(Intent(this, MilkEntryActivity::class.java))
        }

        // 4. Milk History
        btnMilkHistory.setOnClickListener {
            startActivity(Intent(this, MilkHistoryActivity::class.java))
        }

        // 5. Analytics (Graph)
        btnGraph.setOnClickListener {
            startActivity(Intent(this, MilkGraphActivity::class.java))
        }

        // 6. Health (Vaccination)
        btnVaccination.setOnClickListener {
            startActivity(Intent(this, VaccinationActivity::class.java))
        }

        // 🤖 AI Assistant
        btnAI.setOnClickListener {
            startActivity(Intent(this, AiAssistantActivity::class.java))
        }
    }
}
