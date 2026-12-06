# 0142_TCGDeckTracker

Aplikasi mobile Android berbasis **Jetpack Compose** dan arsitektur **MVVM** untuk manajemen katalog kartu Pokémon TCG, perakitan deck, ekspor decklist ke berkas gambar PNG lokal, serta pencatatan riwayat pertandingan turnamen.

- **Nama:** M. Ridho Akbar
- **NIM:** 20240140142
- **Kelas:** C
- **Mata Kuliah:** Pengembangan Aplikasi Mobile (TI502)
- **Repositori API & Database:** [0142_API_TCGDeckTracker](https://github.com/Akbarbtg445/0142_API_TCGDeckTracker)

---

## 1. Status Implementasi Fitur
- [ ] **Autentikasi & Otorisasi (JWT):** Register, Login, Auto-Refresh Token, Role-Based UI (`Admin` & `Player`) *(Layer Repository & ViewModel selesai; antarmuka UI tahap berikutnya)*
- [ ] **Entitas 1 — Users (CRUDS):** Lihat profil, ubah username, cari pemain, hapus akun *(Layer Repository & ViewModel selesai)*
- [ ] **Entitas 2 — Cards (CRUDS):** Manajemen katalog kartu Pokémon TCG oleh Admin & pencarian/filter oleh Player *(Model & Endpoint REST siap)*
- [ ] **Entitas 3 — Decks (CRUDS + Photo Picker):** Perakitan deck (maks. 60 kartu, maks. 4 salinan) & cover galeri lokal *(Model & Endpoint REST siap)*
- [ ] **Entitas 4 — Match_History (CRUDS):** Pencatatan hasil pertandingan turnamen & kalkulasi Win Rate *(Model & Endpoint REST siap)*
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

### 📅 Pertemuan 12 — 6 Desember 2026 (Logika Autentikasi, Manajemen Profil & Persiapan UI)
- **Tahap 5 — Repository, DI Container & ViewModel Autentikasi (`<hash_commit>`):** Implementasi `AuthRepository`, `AppContainer`, dan `AuthViewModel` untuk proses login, registrasi, validasi email/kata sandi, serta operasi CRUDS entitas `Users` (lihat profil, ubah username, cari sesama pemain, dan hapus akun).
- *(Target lanjutan Pertemuan 12 — Tahap 6 & 7: Pembuatan `LoginScreen`, `RegisterScreen`, `ProfileScreen`, serta navigasi berbasis peran di `AppNavGraph` dan `MainActivity`)*

### 📅 Pertemuan 13 (Fitur CRUDS Katalog Kartu `Cards` — Admin & Player)
- *(Target: Implementasi `CardRepository`, `CardViewModel`, `CardCatalogScreen`, `CardFormScreen` khusus Admin, dan `CardDetailScreen`)*

### 📅 Pertemuan 14 (Fitur CRUDS Perakitan `Decks` & Android Photo Picker)
- *(Target: Implementasi `DeckRepository`, `DeckViewModel`, `DeckListScreen`, dan `DeckEditorScreen` dengan validasi maksimal 60 kartu serta Android System Photo Picker)*

### 📅 Pertemuan 15 (Local File Storage PNG & Fitur CRUDS `Match_History`)
- *(Target: Implementasi `LocalDecklistStorage` via `MediaStore`, `SavedDecklistsScreen`, `MatchRepository`, `MatchViewModel`, `MatchHistoryScreen`, dan `MatchFormScreen`)*

### 📅 Pertemuan 16 (Pengujian End-to-End & Finalisasi)
- *(Target: Pengujian seluruh alur CRUDS dan auto-refresh token, penanganan error jaringan, serta penyelarasan akhir dengan dokumen SRS sebelum batas pengumpulan 29 Desember 2026)*
