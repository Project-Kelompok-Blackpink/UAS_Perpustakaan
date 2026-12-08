package com.blackpink.perpustakaan.model

data class BukuResponse(
    val status: Boolean,
    val message: String,
    val data: List<Buku>
)

data class Buku(
    val id: String,
    val isbn: String,
    val judul_buku: String,
    val pengarang: String,
    val tahun_terbit: String
)