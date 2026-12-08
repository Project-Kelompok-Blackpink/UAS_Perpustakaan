package com.blackpink.perpustakaan.api

import com.blackpink.perpustakaan.model.BukuResponse
import retrofit2.Response
import retrofit2.http.GET

interface ApiInterface {
    @GET("buku.php")
    suspend fun getDaftarBuku(): Response<BukuResponse>
}