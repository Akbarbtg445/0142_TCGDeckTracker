# 0142_TCGDeckTracker

Aplikasi mobile Android berbasis Jetpack Compose dan arsitektur MVVM untuk manajemen katalog kartu Pokémon TCG, perakitan deck, ekspor decklist ke berkas gambar PNG lokal, serta pencatatan riwayat pertandingan turnamen.

* **Nama:** M. Ridho Akbar
* **NIM:** 20240140142
* **Kelas:** C
* **Mata Kuliah:** Pengembangan Aplikasi Mobile (TI502)
* **Repositori API & Database:** `0142_API_TCGDeckTracker`

## 1. Status Implementasi Fitur

- [x] **Autentikasi & Otorisasi (JWT):** Register, Login, Auto-Refresh Token, Role-Based UI (Admin & Player)
- [x] **Entitas 1 — Users (CRUDS):** Lihat profil, ubah username, cari pemain, hapus akun
- [x] **Entitas 2 — Cards (CRUDS):** Manajemen katalog kartu Pokémon TCG oleh Admin & pencarian/filter oleh Player
- [x] **Entitas 3 — Decks (CRUDS + Photo Picker):** Perakitan deck (maks. 60 kartu, maks. 4 salinan) & cover galeri lokal
- [x] **Entitas 4 — Match_History (CRUDS):** Pencatatan hasil pertandingan turnamen & kalkulasi otomatis Win Rate
- [x] **Local File Storage (CRUDS PNG):** Render decklist ke PNG via `MediaStore`, preview, rename, hapus, dan Share Sheet

## 2. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **TCG DeckTracker** yang direkonstruksi secara riil berdasarkan riwayat git commit (total **47 commit**, termasuk 3 merge commit `e52050f`, `02d9464`, dan `fc39669`):

### 📅 Minggu 1 (28 – 29 November 2026)
* **Inisialisasi & Setup Lingkungan** ( `9a1ebdf`, `445c46b`, `b4545a6`, `9823a01` ): Konfigurasi izin internet di `AndroidManifest.xml`, pembaruan nama aplikasi, penambahan dependensi dan konfigurasi database Supabase, serta inisialisasi `README.md` proyek.

### 📅 Minggu 2 (6 Desember 2026)
* **Penyimpanan Token & Struktur Proyek** ( `9e29d6a`, `b691ba3` ): Implementasi `TokenManager` terenkripsi berbasis `EncryptedSharedPreferences` untuk penyimpanan sesi JWT dan penyusunan struktur file proyek.
* **Model Data (DTO) 4 Entitas Utama** ( `7d31741`, `00162db`, `bf660b4`, `0575580` ): Pembuatan DTO serializable untuk autentikasi dan entitas `Users`, master kartu `Cards`, rakitan deck `Decks`, serta riwayat pertandingan `Match_History`.
* **Konfigurasi REST API & Auto-Refresh JWT** ( `a39eba9`, `45fce0a`, `e3c3206` ): Pembuatan interface endpoint autentikasi Supabase Auth, interface endpoint REST CRUDS untuk 4 entitas utama, serta konfigurasi `RetrofitClient` dan interceptor auto-refresh JWT.
* **Repository Layer** ( `7fac854`, `5d6d06a`, `c173e96`, `7881555` ): Implementasi `AuthRepository` (login, register, CRUDS profil), `CardRepository` (CRUDS katalog kartu), `DeckRepository` (CRUDS rakitan deck), dan `MatchRepository` (CRUDS riwayat turnamen).
* **Dependency Injection & ViewModel Autentikasi** ( `2ca0f8d`, `2457200`, `b62255a` ): Pembuatan `AppContainer` sebagai penyedia dependensi, `AuthViewModel` untuk manajemen state autentikasi dan profil, serta pembaruan penyesuaian proyek.

### 📅 Minggu 3 (17 Desember 2026)
* **Antarmuka Autentikasi & Manajemen Profil** ( `f4d4f75`, `eaf82ee`, `66ced4f` ): Pembuatan halaman `Login` dengan validasi email/kata sandi, halaman `Register` pengguna baru, serta halaman profil (ubah username, cari pemain, dan hapus akun).
* **Navigasi Berbasis Peran & Entry Point** ( `7149d92`, `44518bd`, `8ab6180` ): Integrasi rute halaman CRUDS dan peran pengguna di `AppNavGraph`, inisialisasi ViewModel pada `MainActivity`, serta pembaruan proyek.

### 📅 Minggu 4 (27 Desember 2026)
* **Modul Katalog Kartu (`Cards`)** ( `fd163d0`, `c669212`, `acc0706`, `188b9ff`, `1b27d27` ): Implementasi `CardViewModel` (pencarian dan filter), halaman katalog dengan kontrol akses Admin dan Player, form tambah/ubah kartu khusus Admin, halaman detail kartu Pokémon TCG, serta integrasi ke navigasi utama.
* **Modul Perakitan Deck (`Decks` + Photo Picker)** ( `23e6634`, `4730629`, `52e51f7` ): Implementasi `DeckViewModel` dengan validasi maksimal 60 kartu dan 4 salinan, halaman daftar deck dengan fitur pencarian dan pemicu ekspor PNG, serta halaman perakitan deck dengan Android Photo Picker.
* **Penyimpanan Lokal PNG Decklist (`MediaStore`)** ( `eeb760c`, `8c89edd`, `58f6f21`, `f56db67` ): Implementasi `LocalDecklistStorage` untuk ekspor dan kelola PNG via `MediaStore`, `ExportViewModel` untuk manajemen CRUDS berkas PNG lokal, serta halaman daftar decklist lokal dengan fitur Share Sheet.
* **Modul Riwayat Turnamen (`Match_History`)** ( `8b55468`, `6cf4a14`, `f20bebb` ): Implementasi `MatchViewModel` dengan kalkulasi otomatis Win Rate, halaman riwayat pertandingan dan ringkasan Win Rate, serta form tambah/ubah catatan pertandingan.
* **Integrasi Akhir DI, Navigasi & MainActivity** ( `5a2c9ae`, `a4f507e`, `cddba95` ): Pendaftaran seluruh repository dan local storage di `AppContainer`, penyambungan penuh seluruh halaman CRUDS dan peran pengguna di `AppNavGraph`, serta inisialisasi seluruh ViewModel pada `MainActivity`.
