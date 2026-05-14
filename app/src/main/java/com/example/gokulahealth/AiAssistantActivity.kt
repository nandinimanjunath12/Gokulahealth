package com.example.gokulahealth

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AiAssistantActivity : AppCompatActivity() {

    private lateinit var chatContainer: LinearLayout
    private lateinit var chatScrollView: ScrollView
    private lateinit var etQuestion: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ai_assistant)

        chatContainer = findViewById(R.id.chatContainer)
        chatScrollView = findViewById(R.id.chatScrollView)
        etQuestion = findViewById(R.id.etQuestion)
        val btnAsk = findViewById<ImageButton>(R.id.btnAsk)
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)

        toolbar.setNavigationOnClickListener { finish() }

        btnAsk.setOnClickListener {
            val question = etQuestion.text.toString().trim()
            if (question.isNotEmpty()) {
                addUserMessage(question)
                etQuestion.text.clear()
                processAiResponse(question.lowercase())
            }
        }
    }

    private fun processAiResponse(q: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            val db = AppDatabase.getDatabase(this@AiAssistantActivity)
            val cows = db.cowDao().getAllCowsList()
            val cowCount = cows.size
            
            val response = when {
                // --- REAL-TIME PROJECT STATS ---
                "how many cow" in q || "total cow" in q || "count" in q -> 
                    "You have $cowCount cows in your Gokula Health profile. To add more, use the 'Add Cow' feature!"
                
                "name" in q && ("cow" in q || "list" in q) -> 
                    if (cows.isEmpty()) "Your cattle list is empty. Start by registering your first cow!" 
                    else "Registered cows: " + cows.joinToString { it.name }

                // --- FEATURE GUIDANCE ---
                "register" in q || "add cow" in q || "new cow" in q -> 
                    "Go to Home -> Add Cow. You'll need her name, Ear Tag ID, and you can even upload a photo to identify her easily."
                
                "milk" in q && ("entry" in q || "record" in q) -> 
                    "To log milk, tap 'Milk Entry' on the dashboard. You can record morning and evening yield in Liters for each cow."
                
                "history" in q || "records" in q || "past" in q -> 
                    "Check 'Milk History' to see a full list of all previous milk entries. It's great for tracking daily performance."

                "graph" in q || "analytics" in q || "chart" in q || "trend" in q -> 
                    "The 'Analytics' section shows a Bar Chart of your milk production. It helps you see which days your yield was highest!"

                "vaccination" in q || "health" in q || "tracker" in q -> 
                    "Use the 'Health' section to log vaccines like FMD, HS, or Brucellosis. I'll help you track status like 'Overdue' or 'Up to Date'."

                // --- CATTLE HEALTH & NUTRITION ---
                "increase milk" in q || "yield" in q || "low milk" in q -> 
                    "To boost yield: \n1. Feed high-quality Green Fodder. \n2. Provide 24/7 clean water. \n3. Add 50g Mineral Mixture daily. \n4. Keep the shed cool and fly-free."
                
                "fever" in q || "temp" in q || "sick" in q -> 
                    "Normal cow temp is 101.5°F. If her ears feel hot or she isn't eating, she might have a fever. Isolate her and call a vet immediately."
                
                "mastitis" in q || "udder" in q || "swelling" in q -> 
                    "Mastitis is an udder infection. Ensure strict hygiene during milking. If milk is clotted or udder is swollen, consult a vet for treatment."
                
                "fmd" in q || "mouth" in q || "foot" in q -> 
                    "Foot & Mouth Disease causes blisters. It spreads fast! Ensure bi-annual FMD vaccination for your whole herd."

                "diet" in q || "feed" in q || "fodder" in q -> 
                    "A balanced diet is 60% Green grass, 25% Dry straw, and 15% Concentrates (bran/cake). Fresh water is the most important part!"

                // --- GENERAL ---
                "hello" in q || "hi" in q || "namaste" in q -> 
                    "Namaste! 🙏 I am your Gokula AI. I can guide you through the app features or answer cattle health questions. How can I help today?"
                
                "help" in q || "what can you do" in q -> 
                    "I can help with: \n• Navigating app features \n• Checking your cow count \n• Cattle disease identification \n• Milk yield improvement tips"

                else -> "I'm not 100% sure about that, but I'm an expert in cattle health and using the Gokula app! Try asking 'How do I record milk?' or 'What is FMD?'"
            }

            withContext(Dispatchers.Main) {
                addAiMessage(response)
            }
        }
    }

    private fun addUserMessage(message: String) {
        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                gravity = Gravity.END
                setMargins(100, 0, 0, 24)
            }
            radius = 40f
            setCardBackgroundColor(ContextCompat.getColor(context, R.color.nature_green_primary))
        }
        val textView = TextView(this).apply {
            text = message
            setTextColor(Color.WHITE)
            setPadding(40, 30, 40, 30)
            textSize = 16f
        }
        card.addView(textView)
        chatContainer.addView(card)
        scrollToBottom()
    }

    private fun addAiMessage(message: String) {
        val card = MaterialCardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                gravity = Gravity.START
                setMargins(0, 0, 100, 24)
            }
            radius = 40f
            setCardBackgroundColor(ContextCompat.getColor(context, R.color.nature_card_bg))
        }
        val textView = TextView(this).apply {
            text = message
            setTextColor(ContextCompat.getColor(context, R.color.nature_green_dark))
            setPadding(40, 30, 40, 30)
            textSize = 16f
        }
        card.addView(textView)
        chatContainer.addView(card)
        scrollToBottom()
    }

    private fun scrollToBottom() {
        chatScrollView.post { chatScrollView.fullScroll(ScrollView.FOCUS_DOWN) }
    }
}
