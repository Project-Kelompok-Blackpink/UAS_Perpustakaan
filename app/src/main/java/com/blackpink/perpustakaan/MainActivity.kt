package com.blackpink.perpustakaan

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.blackpink.perpustakaan.databinding.ActivityMainBinding
import com.blackpink.perpustakaan.api.ApiConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Cek koneksi jika btnTest diklik
        binding.btnTestConnection.setOnClickListener {
            cekKoneksiApi()
        }
    }

    private fun cekKoneksiApi() {
        // 1. Tampilkan indikator loading dan status awal
        binding.progressBar.visibility = View.VISIBLE
        binding.btnTestConnection.isEnabled = false
        updateStatus(
            "Status: Menghubungkan ke server...",
            Color.DKGRAY
        )

        // 2. Jalankan request jaringan menggunakan Coroutine
        lifecycleScope.launch {
            try {
                // Eksekusi panggilan Retrofit di thread IO
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().getDaftarBuku()
                }

                // 3. Penanganan HTTP Response
                if (response.isSuccessful) {
                    val body = response.body()
                    val jumlahData = body?.data?.size ?: 0

                    updateStatus(
                        "Status: Terhubung (HTTP ${response.code()})\n" +
                                "Pesan: ${body?.message ?: "OK"} " +
                                "($jumlahData data ditemukan)",
                        Color.parseColor("#2E7D32")
                    )
                } else {
                    // Server merespons, tetapi mengembalikan kode error
                    updateStatus(
                        "Status: Gagal merespons " +
                                "(HTTP ${response.code()} - ${response.message()})",
                        Color.parseColor("#C62828")
                    )
                }

            } catch (e: SocketTimeoutException) {
                // 4. Penanganan waktu koneksi habis
                updateStatus(
                    "Status: Timeout — Server terlalu lama merespons. " +
                            "Periksa IP dan port server.",
                    Color.parseColor("#C62828")
                )

            } catch (e: IOException) {
                // Penanganan masalah jaringan atau server
                updateStatus(
                    "Status: Gagal terhubung ke jaringan " +
                            "(${e.localizedMessage})",
                    Color.parseColor("#C62828")
                )

            } catch (e: HttpException) {
                // Penanganan kesalahan HTTP
                updateStatus(
                    "Status: Kesalahan HTTP (${e.code()})",
                    Color.parseColor("#C62828")
                )

            } catch (e: Exception) {
                // Penanganan kesalahan lainnya
                updateStatus(
                    "Status: Terjadi kesalahan " +
                            "(${e.localizedMessage})",
                    Color.parseColor("#C62828")
                )

            } finally {
                // 5. Sembunyikan loading dan aktifkan kembali tombol
                binding.progressBar.visibility = View.GONE
                binding.btnTestConnection.isEnabled = true
            }
        }
    }

    // Fungsi pembaruan status koneksi pada UI
    private fun updateStatus(pesan: String, warna: Int) {
        binding.tvConnectionStatus.text = pesan
        binding.tvConnectionStatus.setTextColor(warna)
    }
}