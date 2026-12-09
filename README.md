# 📚 APP PERPUSTAKAAN
### Kelompok Blackpink

<p align="center">
  <b>Aplikasi Pengelolaan Data Buku Berbasis Android dan REST API</b>
</p>

---

## 📖 Deskripsi Aplikasi

App Perpustakaan merupakan aplikasi Android yang digunakan untuk mengelola data buku melalui REST API. Aplikasi ini memiliki fitur menampilkan, mencari, menambahkan, mengubah, dan menghapus data buku.

**Teknologi yang Digunakan:**
- Android Studio
- Kotlin
- Retrofit
- PHP
- MySQL
- Laragon

---

## 1. Identitas Kelompok

**Nama Tema:** App Perpustakaan

**Nama Kelompok:** Kelompok Blackpink

### Anggota Kelompok dan Pembagian Tugas

| No | Nama Anggota | NIM | Pembagian Tugas |
|:---:|---|:---:|---|
| 1 | Redia Yuana Dinandika Tjandring | 2511500027 | Tema, ERD, database, endpoint API, BASE_URL, demo koneksi |
| 2 | Monica Trie Hapsari | 2511500079 | GET (list, search, detail), Adapter, RecyclerView |
| 3 | Maharani Indah Saputri | 2511500082 | Form POST, validasi input, demo HTTP 201/409/404 |
| 4 | Chelsea Clarisa | 2511500065 | PUT/DELETE, refresh data, README.md, screenshot, kesimpulan |

---

## 2. Repository REST API dan Endpoint

**Link Repository REST API:**

https://github.com/Project-Kelompok-Blackpink/uts_perpustakaan

**Endpoint Utama:**

```text
api/buku.php
```

### Metode HTTP

| No | Method | Fungsi |
|:---:|:---:|---|
| 1 | GET | Mengambil dan menampilkan data buku |
| 2 | POST | Menambahkan data buku baru |
| 3 | PUT | Mengubah data buku |
| 4 | DELETE | Menghapus data buku |

---

## 3. Mapping Field

Berikut merupakan mapping field yang digunakan pada tabel buku.

| No | Nama Field | Tipe Data | Keterangan |
|:---:|---|:---:|---|
| 1 | id_buku | Integer | ID buku |
| 2 | judul | String | Judul buku |
| 3 | penulis | String | Nama penulis |
| 4 | penerbit | String | Nama penerbit |
| 5 | tahun_terbit | Integer | Tahun terbit |

---

## 4. BASE_URL dan Perangkat

### BASE_URL

```kotlin
BASE_URL = "http://192.168.100.15/uts_perpustakaan/api/"
```

### Informasi Perangkat

| Keterangan | Detail |
|---|---|
| Perangkat | Emulator Android Studio |
| Server | Laragon pada laptop |
| Alamat IP Laptop | 192.168.100.15 |
| Database | uts_perpustakaan |
| Endpoint | api/buku.php |

**Keterangan:**

BASE_URL menggunakan alamat IP laptop agar emulator Android dapat mengakses REST API yang berjalan melalui server Laragon. Jika alamat IP laptop berubah, BASE_URL harus disesuaikan kembali.

---

## 5. Cara Menjalankan Aplikasi

Berikut langkah-langkah menjalankan aplikasi App Perpustakaan:

1. Buka aplikasi Laragon pada laptop.
2. Klik tombol **Start All** untuk menjalankan Apache dan MySQL.
3. Pastikan Apache dan MySQL sudah berjalan.
4. Buka browser dan akses phpMyAdmin.
5. Pastikan database `uts_perpustakaan` sudah tersedia.
6. Pastikan folder REST API berada di dalam folder `www` Laragon.
7. Buka project App Perpustakaan melalui Android Studio.
8. Pastikan BASE_URL sudah menggunakan alamat IP laptop yang benar.
9. Jalankan emulator Android melalui Device Manager.
10. Klik tombol **Run** pada Android Studio.
11. Tunggu hingga aplikasi berhasil dijalankan.
12. Lakukan pengujian untuk memastikan data buku berhasil ditampilkan dari REST API.

### Diagram Alur Menjalankan Aplikasi

```mermaid
flowchart TD
    A([Mulai]) --> B[Buka Laragon]
    B --> C[Klik Start All]
    C --> D[Apache dan MySQL Aktif]
    D --> E[Buka phpMyAdmin]
    E --> F[Periksa Database]
    F --> G[Buka Android Studio]
    G --> H[Periksa BASE_URL]
    H --> I[Jalankan Emulator]
    I --> J[Klik Run]
    J --> K[Hubungkan ke REST API]
    K --> L{Koneksi Berhasil?}
    L -->|Ya| M[Tampilkan Data Buku]
    L -->|Tidak| N[Periksa IP dan Server]
    N --> K
    M --> O([Selesai])
```

---

## 6. Alur Fitur Aplikasi (CRUD)

Aplikasi Perpustakaan memiliki empat metode HTTP utama untuk mengelola data buku.

| Method | Proses | Keterangan |
|:---:|---|---|
| GET | Read | Menampilkan, mencari, dan melihat detail buku |
| POST | Create | Menambahkan data buku baru |
| PUT | Update | Mengubah informasi buku |
| DELETE | Delete | Menghapus data buku |

### Diagram Alur CRUD

```mermaid
flowchart TD
    A([Mulai]) --> B[Menampilkan Daftar Buku]
    B --> C{Pilih Fitur}

    C --> D[GET]
    C --> E[POST]
    C --> F[PUT]
    C --> G[DELETE]

    D --> D1[List Buku]
    D1 --> D2[Search]
    D2 --> D3[Detail Buku]

    E --> E1[Isi Form Buku]
    E1 --> E2[Validasi Input]
    E2 --> E3[Kirim Data]

    F --> F1[Pilih Buku]
    F1 --> F2[Edit Data]
    F2 --> F3[Simpan Perubahan]

    G --> G1[Pilih Buku]
    G1 --> G2[Konfirmasi Hapus]
    G2 --> G3[Hapus Data]

    D3 --> H[Refresh Data]
    E3 --> H
    F3 --> H
    G3 --> H

    H --> I[Daftar Buku Diperbarui]
    I --> J([Selesai])
```

---

## 7. Pengujian Response HTTP

Berikut merupakan kode response HTTP yang digunakan dalam pengujian aplikasi.

| No | HTTP Status | Keterangan |
|:---:|:---:|---|
| 1 | 200 | Permintaan berhasil |
| 2 | 201 | Data buku berhasil ditambahkan |
| 3 | 404 | Data atau endpoint tidak ditemukan |
| 4 | 409 | Terjadi konflik karena ISBN sudah terdaftar |

### Diagram Pengujian HTTP

```mermaid
flowchart TD
    A([Pengujian API]) --> B[Kirim Request HTTP]
    B --> C{Response Server}

    C -->|200| D[Request Berhasil]
    C -->|201| E[Data Berhasil Ditambahkan]
    C -->|404| F[Data atau Endpoint Tidak Ditemukan]
    C -->|409| G[ISBN Sudah Terdaftar]

    D --> H([Selesai])
    E --> H
    F --> H
    G --> H
```

---

## 8. Dokumentasi Screenshot

Berikut merupakan daftar dokumentasi hasil pengujian aplikasi App Perpustakaan.

### A. Koneksi dan GET

| No | Nama File | Keterangan |
|:---:|---|---|
| 1 | 01-koneksi.png | Aplikasi berhasil terhubung ke server API |
| 2 | 02-list.png | Menampilkan daftar buku dari API |
| 3 | 03-search.png | Menampilkan hasil pencarian buku berdasarkan judul |

### B. POST (Tambah Data)

| No | Nama File | Keterangan |
|:---:|---|---|
| 4 | 04-form-tambah.png | Form untuk menambah data buku baru |
| 5 | 05a-post-201.png | Berhasil menambah buku dengan HTTP 201 |
| 6 | 05b-toast-201.png | Notifikasi buku berhasil ditambahkan |
| 7 | 05c-list-setelah-refresh.png | Daftar buku diperbarui setelah penambahan |

### C. PUT (Ubah Data)

| No | Nama File | Keterangan |
|:---:|---|---|
| 8 | 06a-form-edit.png | Form untuk mengubah data buku |
| 9 | 06b-put-200.png | Berhasil mengubah buku dengan HTTP 200 |
| 10 | 06c-Toast-Berhasil-diupdate.png | Notifikasi buku berhasil diupdate |

### D. DELETE (Hapus Data)

| No | Nama File | Keterangan |
|:---:|---|---|
| 11 | 07a-dialog-konfirmasi-delete.png | Dialog konfirmasi sebelum menghapus buku |
| 12 | 07b-delete-200.png | Berhasil menghapus buku dengan HTTP 200 |
| 13 | 07c-list-setelah-dihapus.png | Daftar buku diperbarui setelah penghapusan |

### E. Pengujian Gagal

| No | Nama File | Keterangan |
|:---:|---|---|
| 14 | 08-gagal.png | Gagal menambah buku karena ISBN sudah terdaftar (HTTP 409) |

### Menampilkan Screenshot di README

Gunakan format berikut jika ingin gambar langsung tampil di halaman GitHub.

```markdown
![Koneksi API](screenshot/01-koneksi.png)

![Daftar Buku](screenshot/02-list.png)

![Pencarian Buku](screenshot/03-search.png)
```

---

## 9. Kesimpulan

Aplikasi Perpustakaan merupakan aplikasi Android yang dibuat untuk mengelola data buku menggunakan REST API. Aplikasi ini memiliki fitur GET untuk menampilkan dan mencari data buku, POST untuk menambahkan data, PUT untuk mengubah data, serta DELETE untuk menghapus data.

Aplikasi menggunakan Retrofit sebagai penghubung antara Android dan REST API yang berjalan melalui server Laragon. Melalui pembuatan aplikasi ini, mahasiswa dapat memahami penerapan REST API, penggunaan metode HTTP, serta komunikasi antara aplikasi Android dengan database.

---

<p align="center">
  **KELOMPOK BLACKPINK**
  <br>
  Universitas Atma Luhur
</p>
