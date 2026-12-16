# Laporan Riwayat Perubahan
**Proyek:** TixZoo  

---

## SRS Revision History
Riwayat revisi dokumen **Software Requirements Specification (SRS)** proyek **TixZoo**:

| Date | Version | Description | Author(s) |
| :--- | :--- | :--- | :--- |
| 16/11/2026 | 0.1 | Draft Version Inisialisasi Dokumen SRS proyek TixZoo | Masayu Eqfalarissa |
| 17/11/2026 | 0.2 | Penambahan Bab 1 (Introduction) dan Bab 2 (Overall Description) secara lengkap (produk, karakteristik pengguna, batasan, serta asumsi & ketergantungan) | Masayu Eqfalarissa |
| 18/11/2026 | 0.3 | Penyesuaian urutan penomoran Bab 3 (System Features) sesuai template serta penambahan spesifikasi lengkap Subbab 3.1 (Autentikasi & Manajemen Akun / RBAC) dan Subbab 3.2 (Manajemen Zona & Area Satwa) hingga 3.2.3 | Masayu Eqfalarissa |
| 20/11/2026 | 0.4 | Penambahan diagram Use Case pada Bab 2, penyelesaian Bab 3 pada fitur 3, 4, dan 5, serta penambahan diagram Flowchart dan Activity pada semua fitur di Bab 3 | Masayu Eqfalarissa |
| 22/11/2026 | 0.5 | Penyusunan Bab 4 (External Interface Requirements), Bab 5 (Other Nonfunctional Requirements), serta Bab 6 Subbab 6.1 (Database Requirements & Relasi Antar Tabel / RAT) | Masayu Eqfalarissa |
| 05/12/2026 | 0.6 | Revisi Use Case Diagram (relasi include/extend), Activity Diagram (dipisah per fitur dan per aksi CRUDS), ERD dan RAT (Booking dan Feedback sebagai relasi, penambahan entitas Satwa dan tabel Booking_Detail), serta penambahan Kamus Data (Subbab 6.3) | Masayu Eqfalarissa |

---

##  Minggu 1
### Ringkasan Week 9 (mulai 12-11-2026)

Di Week 9 ini fokusnya masih ngerancang pondasi awal proyek **TixZoo**:
- Nentuin tema, judul, dan konsep aplikasi pemesanan tiket serta informasi zona kebun binatang berbasis Android (**Jetpack Compose**) dengan arsitektur **MVVM**, **REST API**, dan **Cloud Database** (tanpa *Room Database*).
- Menetapkan entitas utama sistem (**User**, **Zone**, **Ticket**, **Booking**, dan **Feedback**) beserta aturan *RBAC* (pengunjung *register* pakai nama, email, no. telepon, dan password lalu *login* pakai email & password; admin langsung *login* pakai email & password).
- Menyusun 5 kelompok fitur utama dan menyiapkan struktur repository GitHub.

---

##  Minggu 2
### Ringkasan Week 10 (mulai 16-11-2026 - 22-11-2026)

Masuk Week 10, mulai bikin *draft vision* dan nyicil dokumen SRS **TixZoo**:
- Mulai dari *draft vision*, lanjut bikin Bab 1 dan Bab 2 , lalu ngerjain Bab 3 (Subbab 3.1 dan 3.2 sampai 3.2.3).
- Penambahan diagram Use Case pada Bab 2, penyelesaian Bab 3 pada fitur 3, 4, dan 5, serta penambahan diagram Flowchart dan Activity pada semua fitur di Bab 3.
- penyelesaian Bab 4 (External Interface Requirements), Bab 5 (Other Nonfunctional Requirements), dan Bab 6 Subbab 6.1 (Database Requirements & Relasi Antar Tabel / RAT).
- **Rencana berikutnya:** menyusun Subbab 6.2 (Entity Relationship Diagram / ERD) dan melengkapi Appendix A: Glossary.

## Minggu 4 
### Ringkasan Week 12 (04-12-2026 - 05-12-2026)

Di Week 12 saya yaitu revisi dan finalisasi dokumen SRS **TixZoo** 
- Melengkapi **Use Case Diagram** dengan relasi *include* dan *extend*.
- Memecah **Activity Diagram** per fitur dan per aksi (*create, read, update, delete, search*) untuk setiap role.
- Memperbaiki **ERD**: *Booking* dan *Feedback* dijadikan relasi (bukan entitas), serta menambahkan entitas **Satwa** sehingga terdapat 4 entitas utama (**User**, **Zone**, **Satwa**, **Ticket**).
- Memperbarui **RAT** menjadi 7 tabel (penambahan tabel **Satwa** dan **Booking_Detail**) dan menambahkan **Kamus Data** (Subbab 6.3).

## Minggu 5
### Ringkasan Week 13 (11-12-2026 - 16-11-2026)
Di Week 13 saya mulai mengerjakan **backend (REST API)** TixZoo menggunakan **Node.js**, **Express**, **Sequelize**, dan **MySQL**. Semua endpoint sudah saya uji pakai **Postman**. 

- Setup awal project: membuat repository API dan `.gitignore` (f2f4ce7), lalu setup struktur folder `src`, koneksi database, dan server Express (69937d2).
- Membuat **7 tabel database** sesuai RAT dan Kamus Data di SRS: tabel **user** (c0672d8), **zone** dan **satwa** (13741b0), **ticket** (39a7d64), **booking** dan **booking_detail** (f40d27d), serta **feedback** (0263b5e).
- Membuat **seeder** data awal berisi akun admin, tiket Anak dan Dewasa, zona, dan satwa (46a70d5).
- Fitur **Autentikasi & Manajemen Akun**: register pengunjung (8a1476e), login dengan *access token* dan *refresh token* (316357d), refresh token (383d127), logout (a0e73d0), serta middleware token & role dan ubah profil (3af0487).
- Fitur **Manajemen Zona & Area Satwa**: lihat, cari, dan detail zona (b625904), serta tambah, ubah, dan hapus zona oleh admin (c56b5cc).
- Fitur **Manajemen Jenis Tiket**: lihat tiket dan cek ketersediaan per tanggal hari ini sampai H+10 (de244d7), serta tambah, ubah, dan hapus tiket oleh admin (23ff3f0).
- Fitur **Pemesanan Tiket**: pesan tiket dan simulasi pembayaran dengan e-ticket QR Code (35a178a), riwayat dan detail pesanan (4fca38c), reschedule dan batalkan pesanan (c0cabbc), serta pantau transaksi oleh admin dengan filter tanggal dan status (68b843c).
- Fitur **Ulasan & Rating**: kirim dan baca ulasan, admin hanya bisa membaca (258ac2f).
- Membuat **README API** dan `.env.example` (7dcfddd).
- Membuat project Android **TixZoo**, menambahkan library, dan izin internet.
- Membuat struktur folder MVVM (af95d95) dan file halaman Kontak, Panduan, dan Ulasan admin (87cd70e).
- Membuat rancangan desain UI semua halaman.
- Menambahkan resource string (963a62f), dimens (a2063d1), warna dan tema (bbe9bdc), serta gambar zona (a7f4fa5).
- Membuat model data ApiResponse (c0ee834), autentikasi (1879d28), zona dan satwa (1c8a947), tiket (0b7c999), pemesanan (bae3dfb), dan ulasan (0b5dffc).
- Membuat penyimpanan sesi login dengan **DataStore** (f626679).
- Membuat **ApiService** (e466907), **AuthInterceptor** (5a8d3ed), **RetrofitClient** (580e4c8), dan base URL di BuildConfig (9e2767a).
- Membuat penyimpanan file QR Code e-ticket (af9c9fd).
- Membuat fungsi pembaca pesan error backend (e46702d), **AuthRepository** (9413ec9), dan **ZoneRepository** (8562774).

