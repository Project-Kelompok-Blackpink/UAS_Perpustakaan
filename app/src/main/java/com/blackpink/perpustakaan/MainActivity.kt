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
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: BukuAdapter

    private val tambahLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) loadData()
    }

    // P12: launcher edit, pola sama seperti tambah
    private val editLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) loadData()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupActions()
        loadData()
    }

    private fun setupRecyclerView() {
        adapter = BukuAdapter(
            onItemClick = { buku -> showDetail(buku.id) },
            onEdit = { buku -> bukaEdit(buku) },
            onHapus = { buku -> konfirmasiHapus(buku) }
        )

        binding.rvBuku.layoutManager = LinearLayoutManager(this)
        binding.rvBuku.adapter = adapter
    }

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

    // P12: kirim data awal ke EditBukuActivity
    private fun bukaEdit(b: com.blackpink.perpustakaan.model.Buku) {
        val intent = Intent(
            this,
            EditBukuActivity::class.java
        ).apply {
            putExtra(EditBukuActivity.EXTRA_ID, b.id.toString())
            putExtra(EditBukuActivity.EXTRA_ISBN, b.isbn)
            putExtra(EditBukuActivity.EXTRA_JUDUL_BUKU, b.judulBuku)
            putExtra(EditBukuActivity.EXTRA_PENGARANG, b.pengarang)
            putExtra(EditBukuActivity.EXTRA_TAHUN_TERBIT, b.tahunTerbit)
        }

        editLauncher.launch(intent)
    }

    // P12: DELETE dengan konfirmasi
    private fun konfirmasiHapus(b: com.blackpink.perpustakaan.model.Buku) {
        AlertDialog.Builder(this)
            .setTitle("Hapus?")
            .setMessage(
                "Yakin hapus buku ${b.judulBuku} (${b.isbn})? " +
                        "Tindakan ini tidak bisa dibatalkan."
            )
            .setPositiveButton("Hapus") { _, _ ->
                hapus(b.id.toString())
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapus(id: String) {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().deleteBuku(id)
                }

                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(
                        this@MainActivity,
                        "Buku berhasil dihapus",
                        Toast.LENGTH_SHORT
                    ).show()

                    loadData()
                } else {
                    val code = response.code()
                    val msg = if (response.body() != null) {
                        response.body()?.message ?: response.message()
                    } else {
                        parseErrorMessage(response)
                    }

                    Toast.makeText(
                        this@MainActivity,
                        "Gagal hapus ($code): $msg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "Gagal hapus (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val raw = response.errorBody()?.string()
            if (raw.isNullOrEmpty()) return response.message()
            JSONObject(raw).optString("message", response.message())
        } catch (_: Exception) {
            response.message()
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
