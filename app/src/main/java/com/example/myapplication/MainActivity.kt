package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

//import pertemuan4
import android.provider.MediaStore //untuk membuka kamera
import android.graphics.Bitmap //untuk mengambil gambar dari kamera
import android.widget.ImageView //untuk menampilkan gambar
import androidx.activity.result.contract.ActivityResultContracts //untuk mengambil gambar dari galeri

// import pertemuan5 map
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.tileprovider.tilesource.TileSourceFactory

// import pertemuan5 lokasi
import org.osmdroid.views.overlay.Marker
import android.location.Location
import android.location.LocationManager
import android.content.Context
import androidx.core.app.ActivityCompat
import android.content.pm.PackageManager
import android.Manifest

class MainActivity : AppCompatActivity() {

    // PERTEMUAN 4 API KAMERA
    private val ambilFoto = registerForActivityResult(contract = ActivityResultContracts.StartActivityForResult()) {
            result ->
        if (result.resultCode == RESULT_OK) {
            val imageBitmap = result.data?.extras?.get("data") as Bitmap
            val ivFoto = findViewById<ImageView>(R.id.ivFoto)
            ivFoto.setImageBitmap(imageBitmap)

            // PERTEMUAN 5 - ambil lokasi setelah foto diambil
            val mapView = findViewById<MapView>(R.id.mapView)
            ambilLokasiGps(mapView)
        }
    }
    // PERTEMUAN 4 API KAMERA

    // PERTEMUAN 5
    // P5 Fungsi mendapatkan lokasi GPS realtime
    private fun ambilLokasiGps(mapView: MapView) {
        val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        // P6 SQLITE
        val sharedPref = getSharedPreferences("DataUser",Context.MODE_PRIVATE)
        val dbHelper = DatabaseHelper(context = this) // Panggil helper database
        // P6 SQLITE

        if (ActivityCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),100)
            return
        }

        // Coba ambil lokasi dari GPS, kalau gagal coba dari Network (Wifi/BTS)
        val location: Location? = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

        location?.let {
            val userLocation = GeoPoint(it.latitude,it.longitude)

            val markerBaru = Marker(mapView)
            markerBaru.position = userLocation
            markerBaru.title = "Lokasi Foto"
            markerBaru.setAnchor(Marker.ANCHOR_CENTER,Marker.ANCHOR_BOTTOM)

            mapView.overlays.add(markerBaru)

            mapView.controller.animateTo(userLocation)
            mapView.controller.setZoom(18.0)
            mapView.invalidate()

            //P6 Menyimpan data ke database
            val namaUser = sharedPref.getString("KEY_NAMA","Anonim") ?: "Anonim"
            val lat = it.latitude.toString()
            val lon = it.longitude.toString()

            val hasilSimpan = dbHelper.simpanRiwayat(namaUser, lat, lon)

            if (hasilSimpan != -1L) {
                android.widget.Toast.makeText(this,  "Data tersimpan ke Database!",android.widget.Toast.LENGTH_SHORT).show()
            }
            //P6 Menyimpan data ke database

            android.widget.Toast.makeText(this,"Lokasi Terdeteksi!",android.widget.Toast.LENGTH_SHORT).show()
        } ?: run {
            android.widget.Toast.makeText(this,"GPS belum siap",android.widget.Toast.LENGTH_LONG).show()
        }
    }
    // P5 Fungsi mendapatkan lokasi GPS realtime
    // PERTEMUAN 5

    override fun onCreate(savedInstanceState: Bundle?) {
        // PERTEMUAN 5
        // Penting: Inisialisasi konfigurasi OSM sebelum setContentView
        Configuration.getInstance().load(this,getSharedPreferences("osmdroid", MODE_PRIVATE))
        // PERTEMUAN 5

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // P6 SQLITE
        val dbHelper = DatabaseHelper(context = this)
        // P6 SQLITE

        // 1. Inisialisasi View berdasarkan ID yang ada di XML (Pastikan ID-nya sesuai)
        val inputNama = findViewById<EditText>(R.id.inputNama)
        val btnNext = findViewById<Button>(R.id.btnNext)

        // PERTEMUAN 5 API MAP
        val mapView = findViewById<MapView>(R.id.mapView)
        mapView.setTileSource(TileSourceFactory.MAPNIK) // Mengatur jenis peta
        mapView.setBuiltInZoomControls(true) // Tombol zoom
        mapView.setMultiTouchControls(true) // Bisa zoom pakai dua jari

        // Mengarahkan peta ke titik tertentu (Contoh: Denpasar, Bali)
        val mapController = mapView.controller
        mapController.setZoom(15.0)
        val startPoint = GeoPoint(-8.6705,115.2126) // Koordinat Denpasar
        mapController.setCenter(startPoint)
        // PERTEMUAN 5 API MAP

        // PERTEMUAN 6
        // SHAREDPREFERENCES
        // 1. Inisialisasi SharedPreferences dengan nama file "DataUser"
        val sharedPref = getSharedPreferences("DataUser",Context.MODE_PRIVATE)

        // 2. Cek apakah ada nama yang pernah disimpan sebelumnya
        val namaTersimpan = sharedPref.getString("KEY_NAMA","")
        if (!namaTersimpan.isNullOrEmpty()) {
            inputNama.setText(namaTersimpan) // Otomatis mengisi kotak input
        }

        // 3. Modifikasi logika tombol btnNext agar ikut menyimpan nama
        btnNext.setOnClickListener {
            val nama = inputNama.text.toString()

            // P6 SIMPAN KE SHAREDPREFERENCES
            val editor = sharedPref.edit()
            editor.putString("KEY_NAMA", nama)
            editor.apply() // Proses penyimpanan di background

            // P3 Pindah ke DetailActivity seperti biasa
            val intent = Intent(this,DetailActivity::class.java)
            intent.putExtra("EXTRA_NAMA",nama)
            startActivity(intent)
        }
        // SHAREDPREFERENCES
        // PERTEMUAN 6

        // PERTEMUAN 4 API KAMERA
        val btnKamera = findViewById<Button>(R.id.btnKamera)
        btnKamera.setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            ambilFoto.launch(input = intent)
        }
        // PERTEMUAN 4 API KAMERA

        // PERTEMUAN 7 - Tombol Lihat Data Riwayat
        val btnLihatData = findViewById<Button>(R.id.btnLihatData)
        btnLihatData.setOnClickListener {
            val intent = Intent(this,RiwayatActivity::class.java)
            startActivity(intent)
        }
        // PERTEMUAN 7
    }
}