package com.example.myapplication

import android.os.Bundle
import android.widget.TextView // Tambahkan ini
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class DetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Ambil data string yang dikirim dari MainActivity menggunakan kunci "EXTRA_NAMA"
        val namaDiterima = intent.getStringExtra("EXTRA_NAMA")

        // 2. Hubungkan dengan TextView yang ada di activity_detail.xml (Pastikan ID-nya tvHasil)
        val viewNama = findViewById<TextView>(R.id.viewNama)

        // 3. Tampilkan datanya ke layar
        if (namaDiterima != null) {
            viewNama.text = "Selamat Datang, $namaDiterima!"
        } else {
            viewNama.text = "Data tidak ditemukan"
        }
    }
}