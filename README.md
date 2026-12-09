# APP PERPUSTAKAAN

## 1. Identitas Kelompok

**Nama Tema:** App Perpustakaan  
**Nama Kelompok:** Kelompok Blackpink

**Anggota Kelompok dan Pembagian Tugas:**

1. Redia Yuana Dinandika Tjandring (2511500027) — Tema, ERD, database, endpoint API, BASE_URL, dan demo koneksi.
2. Maharani Indah Saputri (2511500082) — Fitur GET (list, search, detail), Adapter, dan RecyclerView.
3. Monica Trie Hapsari (2511500079) — Form POST, validasi input, dan demo HTTP 201/409/404.
4. Chelsea Clarisa (2511500065) — Fitur PUT/DELETE, refresh data, README.md, screenshot, dan kesimpulan.

## 2. Link Repository REST API dan Endpoint

**Link Repository REST API:**  
https://github.com/Project-Kelompok-Blackpink/uts_perpustakaan

**Endpoint utama yang digunakan:** `api/buku.php`

## 3. Mapping Field

| No | Nama Field | Tipe Data | Keterangan |
|---|---|---|---|
| 1 | id_buku | Integer | ID buku |
| 2 | judul | String | Judul buku |
| 3 | penulis | String | Nama penulis |
| 4 | penerbit | String | Nama penerbit |
| 5 | tahun_terbit | Integer | Tahun terbit |

## 4. BASE_URL dan Perangkat

**BASE_URL yang digunakan:**

```kotlin
BASE_URL = "http://192.168.100.15/uts_perpustakaan/api/"
```

- **Perangkat:** Emulator Android Studio
- **Server:** Laragon pada laptop
- **Alamat IP laptop:** 192.168.100.15

BASE_URL menggunakan alamat IP laptop agar emulator dapat mengakses REST API yang berjalan melalui server Laragon. Jika alamat IP laptop berubah, BASE_URL harus disesuaikan kembali.

## 5. Cara Menjalankan Aplikasi

1. Buka aplikasi Laragon pada laptop.
2. Klik tombol **Start All** untuk menjalankan Apache dan MySQL.
3. Pastikan Apache dan MySQL sudah berjalan.
4. Buka browser dan akses phpMyAdmin untuk memastikan database `uts_perpustakaan` sudah tersedia.
5. Pastikan folder REST API berada di dalam folder `www` Laragon.
6. Buka project App Perpustakaan melalui Android Studio.
7. Jalankan emulator Android melalui Device Manager.
8. Klik tombol **Run** untuk menjalankan aplikasi.
9. Lakukan pengujian untuk memastikan data buku berhasil ditampilkan dari REST API.

## 6. Daftar Screenshot

- **01-koneksi.png** — Aplikasi berhasil terhubung ke server API.
- **02-list.png** — Menampilkan daftar buku yang diambil dari API.
- **03-search.png** — Menampilkan hasil pencarian buku berdasarkan judul.
- **04-form-tambah.png** — Menampilkan form untuk menambah data buku baru.
- **05a-post-201.png** — Berhasil menambah data buku dengan kode respons 201.
- **05b-toast-201.png** — Menampilkan notifikasi bahwa buku berhasil ditambahkan.
- **05c-list-setelah-refresh.png** — Daftar buku sudah diperbarui setelah data baru ditambahkan.
- **06a-form-edit.png** — Menampilkan form untuk mengubah data buku.
- **06b-put-200.png** — Berhasil mengubah data buku dengan kode respons 200.
- **06c-Toast-Berhasil-diupdate.png** — Menampilkan notifikasi bahwa buku berhasil diupdate.
- **07a-dialog-konfirmasi-delete.png** — Menampilkan dialog konfirmasi sebelum menghapus buku.
- **07b-delete-200.png** — Berhasil menghapus data buku dengan kode respons 200.
- **07c-list-setelah-dihapus.png** — Daftar buku sudah diperbarui setelah data dihapus.
- **08-gagal.png** — Kasus gagal: Gagal menambah buku karena ISBN sudah terdaftar sehingga server mengembalikan kode 409.
