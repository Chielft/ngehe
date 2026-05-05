package com.example.myapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Toast

class RiwayatActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_riwayat)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val lvRiwayat = findViewById<ListView>(R.id.lvRiwayat)
        val btnKosongkan = findViewById<Button>(R.id.btnKosongkan)
        val dbHelper = DatabaseHelper(context = this)

        // 2. Fungsi untuk mengambil data dan menampilkannya
        fun muatDataKeLayar() {
            val cursor = dbHelper.bacaSemuaData()
            val listData = mutableListOf<String>()
            if (cursor.moveToFirst()) {
                do {
                    val nama = cursor.getString(cursor.getColumnIndexOrThrow("nama"))
                    val lat = cursor.getString(cursor.getColumnIndexOrThrow("lat"))
                    val lon = cursor.getString(cursor.getColumnIndexOrThrow("lon"))
                    listData.add("📍 Nama: $nama\n📌 Lokasi: $lat, $lon")
                } while (cursor.moveToNext())
            }
            cursor.close()
            val adapter = ArrayAdapter(this,android.R.layout.simple_list_item_1, listData)
            lvRiwayat.adapter = adapter
        }

        muatDataKeLayar()

        btnKosongkan.setOnClickListener {
            dbHelper.hapusSemuaData()
            muatDataKeLayar() // Refresh supaya list-nya kosong
            Toast.makeText(this,"Semua riwayat dihapus!",Toast.LENGTH_SHORT).show()
        }
    }
}