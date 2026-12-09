package com.blackpink.perpustakaan.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.blackpink.perpustakaan.databinding.ItemBukuBinding
import com.blackpink.perpustakaan.model.Buku

class BukuAdapter(
    private var items: List<Buku> = emptyList(),
    private val onItemClick: (Buku) -> Unit = {},
    private val onEdit: (Buku) -> Unit = {},
    private val onHapus: (Buku) -> Unit = {}
) : RecyclerView.Adapter<BukuAdapter.ViewHolder>() {

    inner class ViewHolder(
        private val binding: ItemBukuBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(b: Buku) {
            binding.tvJudulBuku.text = b.judulBuku ?: "-"
            binding.tvIsbn.text = "ISBN: ${b.isbn ?: "-"}"
            binding.tvPengarang.text = "Pengarang: ${b.pengarang ?: "-"}"
            binding.tvTahun.text = "Tahun terbit: ${b.tahunTerbit ?: "-"}"
            binding.root.setOnClickListener { onItemClick(b) }
            binding.btnEdit.setOnClickListener { onEdit(b) }
            binding.btnHapus.setOnClickListener { onHapus(b) }
        }
    }

    // Membuat tampilan satu baris dari item_buku.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBukuBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    // Mengisi data ke baris sesuai posisi
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    // Dipanggil setelah data baru datang dari server
    fun updateData(newData: List<Buku>) {
        items = newData
        notifyDataSetChanged()
    }
}