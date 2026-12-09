package com.blackpink.perpustakaan

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.blackpink.perpustakaan.api.ApiConfig
import com.blackpink.perpustakaan.databinding.ActivityEditBukuBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Response
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import org.json.JSONObject

class EditBukuActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "EXTRA_ID"
        const val EXTRA_ISBN = "EXTRA_ISBN"
        const val EXTRA_JUDUL_BUKU = "EXTRA_JUDUL_BUKU"
        const val EXTRA_PENGARANG = "EXTRA_PENGARANG"
        const val EXTRA_TAHUN_TERBIT = "EXTRA_TAHUN_TERBIT"
    }

    private lateinit var binding: ActivityEditBukuBinding
    private var bukuId: String = ""

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val raw = response.errorBody()?.string()
            if (raw.isNullOrEmpty()) return response.message()
            JSONObject(raw).optString("message", response.message())
        } catch (e: Exception) {
            response.message()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditBukuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Edit Buku"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        bukuId = intent.getStringExtra(EXTRA_ID).orEmpty()

        binding.etIsbn.setText(
            intent.getStringExtra(EXTRA_ISBN).orEmpty()
        )
        binding.etJudulBuku.setText(
            intent.getStringExtra(EXTRA_JUDUL_BUKU).orEmpty()
        )
        binding.etPengarang.setText(
            intent.getStringExtra(EXTRA_PENGARANG).orEmpty()
        )
        binding.etTahunTerbit.setText(
            intent.getStringExtra(EXTRA_TAHUN_TERBIT).orEmpty()
        )

        if (bukuId.isEmpty()) {
            Toast.makeText(
                this,
                "ID buku tidak valid",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        binding.btnSimpan.setOnClickListener {
            update()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun update() {
        val isbn = binding.etIsbn.text.toString().trim()
        val judulBuku = binding.etJudulBuku.text.toString().trim()
        val pengarang = binding.etPengarang.text.toString().trim()
        val tahunTerbit = binding.etTahunTerbit.text.toString().trim()

        if (
            isbn.isEmpty() ||
            judulBuku.isEmpty() ||
            pengarang.isEmpty() ||
            tahunTerbit.isEmpty()
        ) {
            Toast.makeText(
                this,
                "Lengkapi semua data buku",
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

        binding.btnSimpan.isEnabled = false
        binding.btnSimpan.text = "Mengupdate..."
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
                    ApiConfig.getApiService().updateBuku(bukuId, body)
                }

                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(
                        this@EditBukuActivity,
                        "Buku berhasil diupdate",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK)
                    finish()
                } else {
                    val code = response.code()
                    val msg = if (response.body() != null) {
                        response.body()?.message ?: response.message()
                    } else {
                        parseErrorMessage(response)
                    }

                    Toast.makeText(
                        this@EditBukuActivity,
                        "Gagal ($code): $msg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: SocketTimeoutException) {
                Toast.makeText(
                    this@EditBukuActivity,
                    "Timeout — periksa IP dan port",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: IOException) {
                Toast.makeText(
                    this@EditBukuActivity,
                    "Gagal terhubung (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: HttpException) {
                Toast.makeText(
                    this@EditBukuActivity,
                    "Kesalahan HTTP (${e.code()})",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
                Toast.makeText(
                    this@EditBukuActivity,
                    "Terjadi kesalahan (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                binding.btnSimpan.isEnabled = true
                binding.btnSimpan.text = "UPDATE"
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}
