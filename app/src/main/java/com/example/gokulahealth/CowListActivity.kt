package com.example.gokulahealth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CowListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CowAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cow_list)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        recyclerView = findViewById(R.id.recyclerViewCows)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        adapter = CowAdapter(emptyList()) { cow ->
            val intent = Intent(this, CowDetailsActivity::class.java).apply {
                putExtra("cowName", cow.name)
                putExtra("earTag", cow.earTag)
                putExtra("imageUri", cow.imageUri)
            }
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        loadCows()
    }

    private fun loadCows() {
        lifecycleScope.launch(Dispatchers.IO) {
            val cows = AppDatabase.getDatabase(this@CowListActivity)
                .cowDao()
                .getAllCowsList()

            withContext(Dispatchers.Main) {
                adapter.updateList(cows)
            }
        }
    }
}
