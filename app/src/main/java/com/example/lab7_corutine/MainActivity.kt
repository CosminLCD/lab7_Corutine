package com.example.lab7_corutine

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.*

class MainActivity : AppCompatActivity() {

    // Lista cu ID-urile imaginilor din res/drawable (img0 ... img8)
    // Asigură-te că ai pus imaginile în folderul drawable!
    private val imageResIds = listOf(
        R.drawable.img0, R.drawable.img1, R.drawable.img2,
        R.drawable.img3, R.drawable.img4, R.drawable.img5,
        R.drawable.img6, R.drawable.img7, R.drawable.img8,
        R.drawable.img9, R.drawable.joker
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)

        // Configurăm Grila: 3 coloane
        recyclerView.layoutManager = GridLayoutManager(this, 3)

        // --- AICI ÎNCEPE CORUTINA ---
        CoroutineScope(Dispatchers.Main).launch {
            // Arătăm un mesaj că am început
            Toast.makeText(this@MainActivity, "Procesez imaginile...", Toast.LENGTH_SHORT).show()

            // 1. Facem treaba grea (decodarea) pe un alt fir (Default/IO), ca să nu blocăm ecranul
            val images = loadImagesBackground()

            // 2. Când sunt gata, revenim pe Main Thread și le afișăm
            recyclerView.adapter = ImageAdapter(images)
            Toast.makeText(this@MainActivity, "Gata!", Toast.LENGTH_SHORT).show()
        }
    }

    // Funcție suspendată care procesează imaginile în PARALEL
    private suspend fun loadImagesBackground(): List<Bitmap> = coroutineScope {
        // Lansăm câte un task 'async' pentru fiecare imagine
        val tasks = imageResIds.map { resId ->
            async(Dispatchers.Default) {
                // Simulăm o muncă grea (așteptăm puțin și decodăm)
                delay(2000)
                decodeBitmapFromResource(resId)
            }
        }
        // Așteptăm să termine toate cele 9 task-uri
        tasks.awaitAll()
    }

    // Funcția care transformă ID-ul (int) în Poză (Bitmap)
    private fun decodeBitmapFromResource(resId: Int): Bitmap {
        return BitmapFactory.decodeResource(resources, resId)
    }
}