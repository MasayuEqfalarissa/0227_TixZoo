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

