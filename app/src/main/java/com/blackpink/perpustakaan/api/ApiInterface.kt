
package com.blackpink.perpustakaan.api

import com.blackpink.perpustakaan.model.BukuDetailResponse
import com.blackpink.perpustakaan.model.BukuResponse
import com.blackpink.perpustakaan.model.BukuPostResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiInterface {

    // GET buku.php -> semua data
    @GET("buku.php")
    suspend fun getDaftarBuku(): Response<BukuResponse>

    // GET buku.php?search=keyword
    @GET("buku.php")
    suspend fun searchBuku(
        @Query("search") keyword: String
    ): Response<BukuResponse>

    // GET buku.php?id=1 -> detail
    @GET("buku.php")
    suspend fun getDetailBuku(
        @Query("id") id: String
    ): Response<BukuDetailResponse>

    // POST buku.php -> tambah data
    @POST("buku.php")
    suspend fun addBuku(
        @Body body: Map<String, String>
    ): Response<BukuPostResponse>
}
