# 0142_TCGDeckTracker

Aplikasi mobile Android berbasis **Jetpack Compose** dan arsitektur **MVVM** untuk manajemen katalog kartu Pokémon TCG, perakitan deck, ekspor decklist ke berkas gambar PNG lokal, serta pencatatan riwayat pertandingan turnamen.

- **Nama:** M. Ridho Akbar
- **NIM:** 20240140142
- **Kelas:** C
- **Mata Kuliah:** Pengembangan Aplikasi Mobile (TI502)
- **Repositori API & Database:** [0142_API_TCGDeckTracker](https://github.com/Akbarbtg445/0142_API_TCGDeckTracker)

---

## 1. Status Implementasi Fitur
- [ ] **Autentikasi & Otorisasi (JWT):** Register, Login, Auto-Refresh Token, Role-Based UI (`Admin` & `Player`)
- [ ] **Entitas 1 — Users (CRUDS):** Lihat profil, ubah username, cari pemain, hapus akun
- [ ] **Entitas 2 — Cards (CRUDS):** Manajemen katalog kartu Pokémon TCG oleh Admin & pencarian/filter oleh Player
- [ ] **Entitas 3 — Decks (CRUDS + Photo Picker):** Perakitan deck (maks. 60 kartu, maks. 4 salinan) & cover galeri lokal
- [ ] **Entitas 4 — Match_History (CRUDS):** Pencatatan hasil pertandingan turnamen & kalkulasi Win Rate
- [ ] **Local File Storage (CRUDS PNG):** Render decklist ke PNG via `MediaStore`, preview, rename, hapus, dan Share Sheet

---

## 2. Progress Mingguan (Pertemuan 9 – 16)

Linimasa pengembangan proyek berdasarkan tahapan perancangan dan riwayat `git commit`:

### 📅 Pertemuan 9 – 10 (Fase Analisis & Perancangan Sistem)
- **Perancangan Spesifikasi & Arsitektur:** Penyusunan dokumen *Software Requirement Specification* (SRS) TCG DeckTracker v1.0, perancangan ERD 4 entitas relasional (`Users`, `Cards`, `Decks`, `Match_History`), serta penetapan arsitektur MVVM dan kebijakan *Role-Based UI*.

### 📅 Pertemuan 11 (Setup Database Supabase & Koneksi Android Studio)
- **Inisialisasi Proyek & Koneksi Supabase (`<hash_commit>`):** Pembuatan repositori `0142_TCGDeckTracker` dan `0142_API_TCGDeckTracker`, konfigurasi `AndroidManifest.xml`, dependensi Gradle, serta integrasi `SUPABASE_URL` dan *publishable key* pada `BuildConfig`.
- **Perancangan & Eksekusi Skema Database Supabase:** Pembuatan tabel relasional `users`, `cards`, `decks`, dan `match_history` di PostgreSQL beserta *trigger* autentikasi, aturan *Row Level Security* (RLS), dan *seed data* kartu awal.
- **Penyimpanan Token & Model Data (`<hash_commit>`):** Implementasi `TokenManager` berbasis `EncryptedSharedPreferences` dan definisi DTO untuk 4 entitas utama.
- **Konfigurasi REST API & JWT Interceptor (`<hash_commit>`):** Pembuatan `RetrofitClient`, `SupabaseHeaderInterceptor`, dan `TokenAuthenticator` untuk pembaruan otomatis `access_token` menggunakan `refresh_token`.

### 📅 Pertemuan 12 (Modul Autentikasi & Role-Based Navigation)
- *(Target: `AuthRepository`, `AuthViewModel`, `LoginScreen`, `RegisterScreen`, serta `AppNavGraph` untuk peran `Admin` dan `Player`)*

### 📅 Pertemuan 13 (Fitur CRUDS Profil `Users` & Katalog Kartu `Cards`)
- *(Target: `ProfileScreen`, `CardCatalogScreen`, `CardFormScreen` khusus Admin, serta filter kategori & tipe energi)*

### 📅 Pertemuan 14 (Fitur CRUDS Perakitan `Decks` & Android Photo Picker)
- *(Target: `DeckListScreen`, `DeckEditorScreen` dengan validasi maksimal 60 kartu, dan integrasi System Photo Picker untuk cover deck)*

### 📅 Pertemuan 15 (Local File Storage PNG & Fitur CRUDS `Match_History`)
- *(Target: Ekspor decklist ke PNG via `MediaStore`, manajemen file lokal, serta pencatatan skor turnamen & statistik Win Rate)*

### 📅 Pertemuan 16 (Pengujian End-to-End & Finalisasi)
- *(Target: Pengujian seluruh alur CRUDS dan auto-refresh token, penanganan error jaringan, serta penyelarasan akhir dengan dokumen SRS)*
