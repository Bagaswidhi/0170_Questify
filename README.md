## Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan repositori **Front-End (Android) Questify** yang direkonstruksi secara riil berdasarkan riwayat git commit:

### 📅 Minggu 9 (13 November 2026 - 19 November 2026)

Analisis Kebutuhan & Perancangan Awal SRS ( dokumen-srs ): Studi kasus pembelajaran mata kuliah Implementasi Basis Data (IBD), identifikasi tiga peran pengguna (ADMIN / Tata Usaha, DOSEN, MAHASISWA), serta perumusan awal 33 spesifikasi kebutuhan fungsional (REQ-01 s.d. REQ-33).

### 📅 Minggu 10 (20 November 2026 - 26 November 2026)

* **Inisiasi Proyek & Perancangan SRS** (`2317153`): *Initial commit* struktur proyek Android (Jetpack Compose, Gradle Wrapper, `libs.versions.toml`, `AndroidManifest.xml`, tema awal Material 3, dan aset *launcher icon*) beserta perancangan *Software Requirements Specification* (SRS).

### 📅 Minggu 11 (27 November 2026 - 3 Desember 2026)

* Tidak ada aktivitas commit pada repositori front-end. Hanya ada aktivitas pada back-end

### 📅 Minggu 12 (4 Desember 2026 - 10 Desember 2026)

* Tidak ada aktivitas commit pada repositori front-end. Hanya ada aktivitas pada back-end

### 📅 Minggu 13 (11 Desember 2026 - 17 Desember 2026)

* Tidak ada aktivitas commit pada repositori front-end. Hanya ada aktivitas pada back-end

### 📅 Minggu 14 (18 Desember 2026 - 24 Desember 2026)

* **Kerangka Awal Arsitektur MVVM & Layer Data** (`627afd7`, `08e0adf`, `1e14fdb`, `a5186a1`, `141cf79`, `0f1e069`, `781ba88`, `5106ea0`): Pembuatan file kerangka awal untuk `modeldata`, `uicontroller/route`, `viewmodel`, `repositori`, `view`, `ServiceApiQuestify`, `PetaNavigasi`, dan `values/dimens.xml`.
* **Konfigurasi Dependensi & Manifest** (`783b363`, `cac442f`, `8689b1a`): Penambahan dependensi Retrofit, OkHttp, Kotlinx Serialization, DataStore, Navigation Compose, dan Lifecycle pada `libs.versions.toml` serta `app/build.gradle.kts`, ditambah izin internet, `cleartextTraffic`, dan konfigurasi `FileProvider` (`file_paths.xml`).
* **Implementasi Model Data & Serializer** (`38f26ab`, `0506a11`, `8cf297b`, `a6c3fb6`, `142fde5`, `4ed9d06`, `15e4cbe`, `dbf826d`, `7530d2b`, `df64a45`, `87f8a9f`, `e066b9c`, `7495177`, `10c6416`, `7f4e372`, `1a5ac33`, `c3d5e4b`, `5377666`): Implementasi penuh data class serializable untuk `DataAuth`, `DataUser`, `DataModul`, `DataChallenge`, `DataAnalitik`, dan `DataResponse` beserta `FlexibleDoubleSerializer` dan `FlexibleLongSerializer`.
* **Implementasi Repository & Manajemen Sesi** (`e1611d9`, `3003a81`, `c6c8ba5`, `b2dc4bd`, `efbb89f`, `f20642e`, `996792c`, `a074726`, `fd4821e`, `418bdba`): Pembuatan `TokenManager` (DataStore), `ContainerApp` (`DefaultContainerApp`, `TokenAuthenticator`, `QuestifyApplication`), serta antarmuka dan implementasi jaringan untuk `RepositoryAuth`, `RepositoryUser`, `RepositoryModul`, `RepositoryChallenge`, dan `RepositoryAnalitik`.
* **Resource Dasar Desain & Navigasi Berbasis Peran** (`7b1f9f0`, `6c89e9b`, `2ea59b1`, `c0521b1`, `0277d1d`, `e3e8fa4`, `de807b2`): Penambahan palet warna Questify (`colors.xml`), dimensi komponen (`dimens.xml`), string dasar (`strings.xml`), pembersihan stub rute generik, serta pembuatan `DestinasiNavigasi`, `DestinasiLogin`, dan rute *home* berbasis peran (`admin`, `dosen`, `mahasiswa`).
* **Autentikasi, Navigasi Utama & ViewModel Admin** (`3a5631f`, `87605df`, `74d677f`, `b7d0cd4`, `5899cc1`, `bd4e979`, `ab2ac10`, `1216063`, `f5a9ed1`, `505c7c8`, `fbe954f`, `240f040`, `7d26366`, `f3ab431`, `9e98c97`, `d746c27`, `2678b44`, `bfff85a`, `2aed762`, `9b33bfc`): Implementasi `SessionViewModel`, `LoginViewModel`, `HalamanLogin` (UI transparan & gradasi), `QuestifyTopAppBar`, `HalamanHomePlaceholder`, `PetaNavigasi` (`QuestifyApp`), pembaruan `MainActivity` dan `AndroidManifest.xml`, serta pembangunan `HomeAdminViewModel`, `KelolaUserViewModel`, `EntryUserViewModel`, `EditUserViewModel`, dan kerangka `DetailUserViewModel`.

### 📅 Minggu 15 (25 Desember 2026 - 31 Desember 2026)

* **Penyelesaian ViewModel Admin & Sinkronisasi API/Model** (`f19a48d`, `bdd3764`, `c98aee2`, `8d39183`, `141d85a`, `a3f8713`, `b33bf1b`, `1bb0936`, `2b321fa`, `98f23a4`, `dc5f8b9`, `c09c2e8`): Penyelesaian `DetailUserViewModel`, pembaruan `TokenManager` dan rotasi *refresh token* di `ContainerApp`, implementasi penuh `ServiceApiQuestify`, normalisasi `DataAuth`/`DataUser`/`DataModul`/`DataChallenge`/`DataAnalitik`, penyempurnaan validasi form user, serta sinkronisasi `RepositoryModul`, `RepositoryAnalitik`, dan `RepositoryChallenge`.
* **Implementasi ViewModel Modul, Challenge & Analitik** (`f8e5858`, `6959d8b`, `a7d5a8f`, `7609d08`, `8600d92`, `77a08ca`, `890ba78`, `9cdb9df`, `f4ce7ed`, `0062125`, `821a957`, `a4dda91`, `c929be0`): Pembuatan `ModulMahasiswaViewModel`, `KelolaModulViewModel`, `EntryModulViewModel`, `EditModulViewModel`, `DetailModulViewModel`, `ChallengeMahasiswaViewModel`, `HasilChallengeViewModel`, `KelolaChallengeViewModel`, `AnalitikDosenViewModel`, dan `AnalitikAdminViewModel` beserta registrasinya di `PenyediaViewModel`.
* **Definisi Rute Fitur Lengkap & Resource UI** (`f0db11b`, `ae47f3f`, `abc776c`, `2868136`, `7f5a94e`, `7a94064`, `1bca77f`, `bc97def`, `a031a3b`, `9bba924`, `0411dcc`, `6dc3f93`, `b296ba1`, `5988a49`, `637b7e0`, `a14ebc0`, `bc58074`, `cb2ee3f`): Pembuatan seluruh objek destinasi modul, pengguna, challenge, dan analitik; penambahan `colors.xml`, `dimens.xml`, dan `strings.xml` untuk seluruh fitur; serta pembaruan `BASE_URL` di `app/build.gradle.kts`.
* **Layar Antarmuka (Admin, Dosen & Mahasiswa)** (`fbb88d8`, `11e3bfb`, `c791f02`, `3b3ca6e`, `63c00b4`, `e82c6e4`, `e9e7916`, `d3556a6`, `7abed95`, `26c053a`, `4b6c0eb`, `b41c2e2`, `d63d318`, `2faaadd`, `f17de5a`, `d9c0158`, `4bb2928`, `2bbe8c5`): Implementasi seluruh layar Compose utama (`HalamanHomeAdmin`, `HalamanKelolaUser`, `HalamanEntryUser`, `HalamanEditUser`, `HalamanDetailUser`, `HalamanAnalitikAdmin`, `HalamanHomeDosen`, `HalamanKelolaModul`, `HalamanEntryModul`, `HalamanEditModul`, `HalamanKelolaChallenge`, `HalamanAnalitikDosen`, `HalamanHomeMahasiswa`, `HalamanModulMahasiswa`, `HalamanDetailModul`, `HalamanChallengeMahasiswa`, `HalamanHasilChallenge`) dan penyempurnaan *layout* `HalamanHomeMahasiswa`.
* **Fitur Import CSV, Navigasi Penuh & Pratinjau PDF Luring** (`1541cbe`, `34c1dde`, `68b5c29`, `460783e`, `2509571`, `43c90a9`, `3580c08`, `1e8dbdb`, `b5434fc`): Integrasi fitur impor CSV untuk pengguna dan *challenge* (endpoint, repository, model, ViewModel, dialog UI), penyelesaian *navigation graph* berbasis peran di `PetaNavigasi.kt`, pemetaan rentang nilai predikat (A–E) beserta `DialogDaftarPredikatChallenge`, dan dukungan *download/delete* pratinjau PDF sementara di `RepositoryModul`.

### 📅 Minggu 16 (1 Januari 2027 - 7 Januari 2027)

* **Pratinjau PDF In-App & Pembatasan Pengulangan Challenge** (`f38d122`, `aa70a24`, `2a4d039`, `aebf180`, `c044bda`): Penambahan `DialogPratinjauPdf` di `HalamanDetailModul` dan dukungan pratinjau di `DetailModulViewModel`, perapihan *badge* menu di beranda Dosen/Mahasiswa, serta penerapan logika pembatasan pengulangan *challenge* berdasarkan predikat di `DataChallenge`, `ChallengeMahasiswaViewModel`, `HalamanChallengeMahasiswa`, dan `HalamanHasilChallenge`.
* **Finalisasi Sistem Desain Questify & Lokalisasi Resource** (`2c482bd`, `0d9d5cb`, `cff964d`, `67c90b0`, `29886ec`): Penerapan tema *dark glassmorphism* menyeluruh (`Color.kt`, `Theme.kt`, `Type.kt`, `themes.xml`), sinkronisasi `strings.xml` dan `colors.xml`, serta pembaruan UI dan `collectAsStateWithLifecycle` pada seluruh layar Admin dan Modul (termasuk pencegahan *re-fetch* ganda saat *resume* awal).
* **Hardening Layer Core & Refactoring Repository** (`d25db1f`, `0b834cc`, `be888ec`): Penambahan *in-memory token caching* di `TokenManager`, helper `safeApiCall` dan perbaikan logika `TokenAuthenticator` di `ContainerApp`, serta refactoring seluruh repository (`RepositoryAuth`, `RepositoryUser`, `RepositoryModul`, `RepositoryChallenge`, `RepositoryAnalitik`) agar seragam menggunakan `safeApiCall` dan helper unduhan PDF terpadu.
* **Pembersihan File & Resource Legacy** (`5d29aba`): Penghapusan `HalamanHomePlaceholder.kt`, `DestinasiAnalitikMahasiswa.kt`, dan entri string yang sudah tidak terpakai di `values/strings.xml`.
