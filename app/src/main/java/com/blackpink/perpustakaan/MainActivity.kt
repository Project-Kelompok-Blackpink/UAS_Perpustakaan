package com.blackpink.perpustakaan

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.blackpink.perpustakaan.adapter.BukuAdapter
import com.blackpink.perpustakaan.api.ApiConfig
import com.blackpink.perpustakaan.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: BukuAdapter

    // Launcher untuk membuka halaman Tambah Buku
    private val tambahLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            loadData()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupActions()
        loadData()
    }

    // Menyiapkan list: klik item -> tampilkan detail
    private fun setupRecyclerView() {
        adapter = BukuAdapter(
            onItemClick = { b -> showDetail(b.id) }
        )
        binding.rvBuku.layoutManager = LinearLayoutManager(this)
        binding.rvBuku.adapter = adapter
    }

    // Tombol Tambah, Cari dan Reset
    private fun setupActions() {

        binding.btnTambah.setOnClickListener {
            tambahLauncher.launch(
                Intent(this, TambahBukuActivity::class.java)
            )
        }

        binding.btnCari.setOnClickListener {
            val keyword = binding.etSearch.text.toString().trim()
            loadData(keyword.ifEmpty { null })
        }

        binding.btnReset.setOnClickListener {
            binding.etSearch.text?.clear()
            loadData()
        }
    }

    // GET list (atau search kalau keyword diisi)
    private fun loadData(keyword: String? = null) {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    if (keyword.isNullOrEmpty()) {
                        ApiConfig.getApiService().getDaftarBuku()
                    } else {
                        ApiConfig.getApiService().searchBuku(keyword)
                    }
                }

                if (response.isSuccessful) {
                    val list = response.body()?.data.orEmpty()
                    adapter.updateData(list)
                    binding.tvJudul.text = "Data Buku (${list.size})"

                    if (list.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.tvEmpty.text =
                            if (keyword.isNullOrEmpty()) "Belum ada data"
                            else "Tidak ditemukan untuk \"$keyword\""
                    }
                } else {
                    adapter.updateData(emptyList())
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.tvEmpty.text =
                        "Gagal memuat (HTTP ${response.code()})"
                }

            } catch (e: SocketTimeoutException) {
                tampilError("Timeout — periksa IP & server.")

            } catch (e: IOException) {
                tampilError("Gagal terhubung (${e.localizedMessage})")

            } catch (e: HttpException) {
                tampilError("Kesalahan HTTP (${e.code()})")

            } catch (e: Exception) {
                tampilError("Terjadi kesalahan (${e.localizedMessage})")

            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun tampilError(pesan: String) {
        adapter.updateData(emptyList())
        binding.tvEmpty.visibility = View.VISIBLE
        binding.tvEmpty.text = pesan
    }

    // GET detail: dipanggil saat item diklik
    private fun showDetail(id: String) {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().getDetailBuku(id)
                }

                if (response.isSuccessful) {
                    val b = response.body()?.data

                    if (b != null) {
                        AlertDialog.Builder(this@MainActivity)
                            .setTitle("Detail Buku")
                            .setMessage(
                                "ID: ${b.id}\n" +
                                        "ISBN: ${b.isbn ?: "-"}\n" +
                                        "Judul Buku: ${b.judulBuku ?: "-"}\n" +
                                        "Pengarang: ${b.pengarang ?: "-"}\n" +
                                        "Tahun Terbit: ${b.tahunTerbit ?: "-"}"
                            )
                            .setPositiveButton("Tutup", null)
                            .show()
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "Data tidak ditemukan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Detail gagal (HTTP ${response.code()})",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Gagal memuat detail (${e.localizedMessage})",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
