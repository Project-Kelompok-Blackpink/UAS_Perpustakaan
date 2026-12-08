package com.blackpink.perpustakaan.api

import com.blackpink.perpustakaan.model.BukuDetailResponse
import com.blackpink.perpustakaan.model.BukuResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiInterface {

    // GET buku.php -> semua data
    @GET("buku.php")
    suspend fun getDaftarBuku(): Response<BukuResponse>

    // GET buku.php?search=keyword
    @GET("buku.php")
    suspend fun searchBuku(
        @Query("search") keyword: String
    ): Response<BukuResponse>

    // GET buku.php?id=1 -> data berupa object (model beda dari list)
    @GET("buku.php")
    suspend fun getDetailBuku(
        @Query("id") id: String
    ): Response<BukuDetailResponse>
}