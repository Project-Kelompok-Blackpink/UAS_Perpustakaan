package com.blackpink.perpustakaan

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.blackpink.perpustakaan.api.ApiConfig
import com.blackpink.perpustakaan.databinding.ActivityTambahBukuBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class TambahBukuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahBukuBinding

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val raw = response.errorBody()?.string()
            if (raw.isNullOrEmpty()) return response.message()
            JSONObject(raw).optString("message", response.message())
        } catch (_: Exception) {
            response.message()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahBukuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Tambah Buku"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnSimpan.setOnClickListener {
            simpan()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun simpan() {
        val isbn = binding.etIsbn.text.toString().trim()
        val judulBuku = binding.etJudulBuku.text.toString().trim()
        val pengarang = binding.etPengarang.text.toString().trim()
        val tahunTerbit = binding.etTahunTerbit.text.toString().trim()

        // 1. Validasi client-side (sebelum request)
        if (isbn.isEmpty() || judulBuku.isEmpty() ||
            pengarang.isEmpty() || tahunTerbit.isEmpty()) {
            Toast.makeText(
                this,
                "Lengkapi ISBN, Judul Buku, Pengarang, dan Tahun Terbit",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (isbn.length < 13) {
            binding.etIsbn.error = "ISBN minimal 13 karakter"
            return
        }

        if (tahunTerbit.isEmpty() || tahunTerbit.toInt() < 2000 || tahunTerbit.toInt() > 2026) {
            binding.etTahunTerbit.error = "Tahun terbit harus antara 2000-2026"
            return

        }

        // Kunci tombol agar tidak double-click
        binding.btnSimpan.isEnabled = false
        binding.btnSimpan.text = "Menyimpan..."
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val body = mapOf(
                    "isbn" to isbn,
                    "judul_buku" to judulBuku,
                    "pengarang" to pengarang,
                    "tahun_terbit" to tahunTerbit
                )

                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().addBuku(body)
                }

                // Kalau sukses
                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(
                        this@TambahBukuActivity,
                        "Tersimpan",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK)
                    finish()

                } else {
                    // Gagal, kembalikan code dan pesan dari server
                    val code = response.code()
                    val msg = if (response.body() != null) {
                        response.body()?.message ?: response.message()
                    } else {
                        parseErrorMessage(response)
                    }

                    Toast.makeText(
                        this@TambahBukuActivity,
                        "Gagal ($code): $msg",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: SocketTimeoutException) {
                Toast.makeText(
                    this@TambahBukuActivity,
                    "Timeout — periksa IP & port server",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: IOException) {
                Toast.makeText(
                    this@TambahBukuActivity,
                    "Gagal terhubung (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: HttpException) {
                Toast.makeText(
                    this@TambahBukuActivity,
                    "Kesalahan HTTP (${e.code()})",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    this@TambahBukuActivity,
                    "Terjadi kesalahan (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()

            } finally {
                binding.btnSimpan.isEnabled = true
                binding.btnSimpan.text = "SIMPAN"
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}