# 0142_TCGDeckTracker

Aplikasi mobile Android berbasis **Jetpack Compose** dan arsitektur **MVVM** untuk manajemen katalog kartu Pokémon TCG, perakitan deck, ekspor decklist ke berkas gambar PNG lokal, serta pencatatan riwayat pertandingan turnamen.

- **Nama:** M. Ridho Akbar
- **NIM:** 20240140142
- **Kelas:** C
- **Mata Kuliah:** Pengembangan Aplikasi Mobile (TI502)
- **Repositori API & Database:** [0142_API_TCGDeckTracker](https://github.com/Akbarbtg445/0142_API_TCGDeckTracker)

---

## 1. Status Implementasi Fitur
- [x] **Autentikasi & Otorisasi (JWT):** Register, Login, Auto-Refresh Token, Role-Based UI (`Admin` & `Player`)
- [x] **Entitas 1 — Users (CRUDS):** Lihat profil, ubah username, cari pemain, hapus akun
- [ ] **Entitas 2 — Cards (CRUDS):** Manajemen katalog kartu Pokémon TCG oleh Admin & pencarian/filter oleh Player *(Model & endpoint REST siap; tampilan masih placeholder)*
- [ ] **Entitas 3 — Decks (CRUDS + Photo Picker):** Perakitan deck (maks. 60 kartu, maks. 4 salinan) & cover galeri lokal *(Model & endpoint REST siap; tampilan masih placeholder)*
- [ ] **Entitas 4 — Match_History (CRUDS):** Pencatatan hasil pertandingan turnamen & kalkulasi Win Rate *(Model & endpoint REST siap; tampilan masih placeholder)*
- [ ] **Local File Storage (CRUDS PNG):** Render decklist ke PNG via `MediaStore`, preview, rename, hapus, dan Share Sheet *(Direncanakan)*

---

## 2. Progress Mingguan (Pertemuan 9 – 16)

Linimasa pengembangan proyek berdasarkan tahapan perancangan dan riwayat `git commit`:

### 📅 Pertemuan 9 – 10 (Fase Analisis & Perancangan Sistem)
- **Perancangan Spesifikasi & Arsitektur:** Penyusunan dokumen *Software Requirement Specification* (SRS) TCG DeckTracker v1.0, perancangan ERD 4 entitas relasional (`Users`, `Cards`, `Decks`, `Match_History`), serta penetapan arsitektur MVVM dan kebijakan *Role-Based UI*.

### 📅 Pertemuan 11 — 28 November 2026 (Inisialisasi Proyek, Database Supabase & Fondasi Jaringan)
- **Tahap 1 — Setup Repositori & Lingkungan Proyek (`<hash_commit>`):** Pembuatan repositori `0142_TCGDeckTracker` dan `0142_API_TCGDeckTracker`, konfigurasi `AndroidManifest.xml`, dependensi Gradle, serta integrasi `SUPABASE_URL` dan *publishable key* pada `BuildConfig`.
- **Perancangan & Eksekusi Skema Database Supabase:** Pembuatan tabel relasional `users`, `cards`, `decks`, dan `match_history` di PostgreSQL beserta *trigger* autentikasi, aturan *Row Level Security* (RLS), dan *seed data* kartu awal.
- **Tahap 2 — Penyimpanan Token Terenkripsi (`<hash_commit>`):** Implementasi `TokenManager` berbasis `EncryptedSharedPreferences` untuk menyimpan `access_token`, `refresh_token`, `user_id`, dan `role`.
- **Tahap 3 — Model Data 4 Entitas Utama (`<hash_commit>`):** Definisi DTO serializable (`AuthModels`, `CardDto`, `DeckDto`, dan `MatchHistoryDto`).
- **Tahap 4 — Konfigurasi REST API & JWT Interceptor (`<hash_commit>`):** Pembuatan `SupabaseAuthApi`, `SupabaseRestApi`, `RetrofitClient`, `SupabaseHeaderInterceptor`, dan `TokenAuthenticator` untuk pembaruan otomatis `access_token` menggunakan `refresh_token`.

### 📅 Pertemuan 12 — 6 Desember 2026 (Logika Autentikasi & Manajemen Profil)
- **Tahap 5 — Repository, DI Container & ViewModel Autentikasi (`<hash_commit>`):** Implementasi `AuthRepository`, `AppContainer`, dan `AuthViewModel` untuk proses login, registrasi, validasi email/kata sandi, serta operasi CRUDS entitas `Users` (lihat profil, ubah username, cari sesama pemain, dan hapus akun).

### 📅 Pertemuan 13 — 17 Desember 2026 (Antarmuka Autentikasi, Profil & Role-Based Navigation)
- **Tahap 6 — Halaman Autentikasi & Profil (`<hash_commit>`):** Pembuatan `LoginScreen`, `RegisterScreen`, dan `ProfileScreen` dengan validasi form input serta fitur penuh CRUDS entitas `Users` (lihat profil, ubah username, cari trainer terdaftar, logout, dan hapus akun).
- **Tahap 7 — Navigasi Berbasis Peran & Entry Point (`<hash_commit>`):** Implementasi `AppNavGraph` menggunakan Navigation Compose yang memisahkan menu `Admin` (2 tab) dan `Player` (5 tab) dengan halaman *placeholder* untuk fitur lanjutan, serta inisialisasi `AuthViewModel` di `MainActivity`.

### 📅 Pertemuan 14 (Target: CRUDS Katalog Kartu `Cards` & Perakitan `Decks`)
- *(Target: Implementasi `CardRepository`, `CardViewModel`, `CardCatalogScreen`, `CardFormScreen` khusus Admin, `CardDetailScreen`, dilanjutkan `DeckRepository`, `DeckViewModel`, `DeckListScreen`, dan `DeckEditorScreen` dengan Android System Photo Picker)*

### 📅 Pertemuan 15 (Target: Local File Storage PNG & CRUDS `Match_History`)
- *(Target: Implementasi `LocalDecklistStorage` via `MediaStore`, `ExportViewModel`, `SavedDecklistsScreen`, serta `MatchRepository`, `MatchViewModel`, `MatchHistoryScreen`, dan `MatchFormScreen`)*

### 📅 Pertemuan 16 (Target: Pengujian End-to-End & Finalisasi — Deadline 29 Desember 2026)
- *(Target: Pengujian seluruh alur CRUDS dan auto-refresh token, perbaikan bug saat demo, verifikasi minimal 30 commit bertahap, serta penyelarasan akhir dengan dokumen SRS)*
