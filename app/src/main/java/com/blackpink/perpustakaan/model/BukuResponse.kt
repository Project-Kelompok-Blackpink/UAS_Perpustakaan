package com.blackpink.perpustakaan.model

import com.google.gson.annotations.SerializedName

// Response LIST: "data" berupa ARRAY
data class BukuResponse(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: List<Buku>? = null
)

// Response DETAIL: "data" berupa OBJECT
data class BukuDetailResponse(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: Buku? = null
)

// Satu data buku. Nama di @SerializedName HARUS sama dengan key JSON dari PHP.
data class Buku(
    @SerializedName("id")
    val id: String,

    @SerializedName("isbn")
    val isbn: String? = null,

    @SerializedName("judul_buku")
    val judulBuku: String? = null,

    @SerializedName("pengarang")
    val pengarang: String? = null,

    @SerializedName("tahun_terbit")
    val tahunTerbit: String? = null
)