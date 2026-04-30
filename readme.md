# ELERA — Sistem Informasi Geografis Fasilitas Umum Kota Medan
## Aplikasi Android (Kotlin + Jetpack Compose)

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square)
![Language](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=flat-square)
![Min SDK](https://img.shields.io/badge/Min%20SDK-API%2026-brightgreen?style=flat-square)
![Target SDK](https://img.shields.io/badge/Target%20SDK-API%2036-brightgreen?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-lightgrey?style=flat-square)

Repositori ini berisi kode aplikasi Android untuk sistem ELERA — aplikasi pemetaan fasilitas umum di Kota Medan. Aplikasi dibangun menggunakan Kotlin, Jetpack Compose, dan pola arsitektur MVVM. Berkomunikasi dengan backend melalui REST API menggunakan Retrofit.

Repositori backend dan web terpisah: [ELERA Backend](../sig-backend/)

---

## Daftar Isi

- [Fitur](#fitur)
- [Arsitektur](#arsitektur)
- [Tech Stack](#tech-stack)
- [Struktur Proyek](#struktur-proyek)
- [Prasyarat](#prasyarat)
- [Instalasi](#instalasi)
- [Konfigurasi](#konfigurasi)
- [Penggunaan](#penggunaan)
- [Permission Android](#permission-android)
- [Troubleshooting](#troubleshooting)
- [Lisensi](#lisensi)

---

## Fitur

**Autentikasi**
- Login dengan username dan password
- Role-based navigation: Admin Screen untuk role admin, User Screen untuk role user
- UI glassmorphism dark mode dengan hint akun default

**Admin Screen**
- Tab daftar fasilitas — menampilkan seluruh data dari API
- Tab tambah fasilitas — form input dengan validasi
- Tombol ambil GPS untuk mengisi koordinat secara otomatis dari posisi perangkat
- Feedback sukses/gagal setelah submit data

**User Screen**
- Banner status GPS dengan animasi pulse saat GPS belum aktif
- Tombol aktifkan GPS untuk meminta izin dan mengambil koordinat
- Kalkulasi jarak dari posisi pengguna ke setiap fasilitas menggunakan formula Haversine
- Tampilan jarak dalam satuan meter atau kilometer per kartu fasilitas
- Daftar fasilitas diurutkan otomatis dari yang terdekat
- Kartu fasilitas menampilkan nama, jenis, alamat, koordinat, dan jarak
- Tombol refresh GPS untuk memperbarui posisi

**Navigasi Rute**
- Tekan kartu fasilitas untuk membuka peta navigasi full-screen
- WebView memuat halaman `navigate.php` dari server backend
- Peta dirender menggunakan canvas HTML5 dengan tile dari tile proxy server
- Rute dihitung menggunakan OSRM, fallback garis lurus jika tidak tersedia
- Tombol kembali ke daftar fasilitas
- Info bar menampilkan nama tujuan dan estimasi jarak/waktu tempuh

---

## Arsitektur

Aplikasi mengikuti pola MVVM (Model-View-ViewModel) dengan pemisahan layer yang jelas.

```
View (Jetpack Compose)
    |  observes StateFlow
    v
ViewModel (MainViewModel)
    |  calls
    v
Repository (FasilitasRepository)
    |  calls
    v
API Service (FasilitasApiService via Retrofit)
    |  HTTP request
    v
Backend REST API (CodeIgniter 4)
    |
    v
PostgreSQL Database
```

**State management** menggunakan `StateFlow` dari Kotlin Coroutines. Tiga state utama:
- `authState` — status login dan data user yang sedang aktif
- `uiState` — daftar fasilitas, status loading, dan pesan error
- `locationState` — koordinat GPS, status loading GPS, dan pesan error lokasi

---

## Tech Stack

| Komponen | Library | Versi |
|----------|---------|-------|
| Bahasa | Kotlin | — |
| UI toolkit | Jetpack Compose + Material3 | — |
| Arsitektur | MVVM + StateFlow | — |
| HTTP client | Retrofit 2 | 2.11.0 |
| HTTP interceptor | OkHttp + Logging Interceptor | 4.12.0 |
| Lokasi | Google Play Services Location | 21.3.0 |
| Asinkronus | Kotlin Coroutines | 1.8.1 |
| Peta (WebView) | Leaflet.js + canvas HTML5 | via backend |
| Routing | OSRM (via server backend) | — |
| Min SDK | Android API | 26 (Android 8.0) |
| Target SDK | Android API | 36 |

---

## Struktur Proyek

```
app/src/main/java/com/example/sigfasilitas/
├── MainActivity.kt                     # Entry point, LoginScreen, AdminScreen, SigTheme
├── ui/
│   ├── screen/
│   │   └── UserScreen.kt              # GPS banner, daftar fasilitas, jarak, navigasi
│   └── viewmodel/
│       └── MainViewModel.kt           # MVVM state: authState, uiState, locationState
├── data/
│   ├── model/
│   │   └── Models.kt                  # Data class: Fasilitas, User, LoginRequest,
│   │                                  #   LoginResponse, FasilitasRequest, FasilitasResponse
│   ├── remote/
│   │   ├── FasilitasApiService.kt     # Retrofit interface: login, getFasilitas, createFasilitas
│   │   └── RetrofitClient.kt          # Singleton Retrofit dengan OkHttp logging
│   └── repository/
│       └── FasilitasRepository.kt     # ApiResult sealed class, error handling, suspend functions
└── util/
    └── LocationHelper.kt              # Fused Location Provider sebagai suspend function

app/src/main/
├── AndroidManifest.xml                # Permission: INTERNET, ACCESS_FINE_LOCATION,
│                                      #   ACCESS_COARSE_LOCATION
└── res/
    └── values/
        └── strings.xml
```

---

## Prasyarat

- Android Studio Giraffe (2022.3.1) ke atas
- JDK 11
- Android SDK dengan API level 26 hingga 36 terinstal
- Google Play Services tersedia di device atau emulator
- Backend ELERA berjalan di komputer yang sama (Laragon)

---

## Instalasi

### 1. Clone repositori

```bash
git clone <url-repositori> SigFasilitas
```

### 2. Buka di Android Studio

File > Open > pilih folder `SigFasilitas/`

Tunggu Gradle sync selesai.

### 3. Sesuaikan BASE_URL

Buka `app/build.gradle.kts`, sesuaikan `BASE_URL` dengan konfigurasi backend:

```kotlin
android {
    defaultConfig {
        // Untuk emulator Android Studio
        buildConfigField("String", "BASE_URL", "\"http://10.0.2.2/sig-backend/public/\"")

        // Untuk device fisik (ganti dengan IP komputer di jaringan yang sama)
        // buildConfigField("String", "BASE_URL", "\"http://192.168.1.x/sig-backend/public/\"")
    }
}
```

### 4. Build dan run

Klik **Run** atau tekan `Shift+F10`. Pilih device atau emulator yang tersedia.

---

## Konfigurasi

### Build config

File `app/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.sigfasilitas"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.sigfasilitas"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "BASE_URL", "\"http://10.0.2.2/sig-backend/public/\"")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    jvmToolchain(11)
}
```

### Dependensi utama

```kotlin
dependencies {
    // Retrofit + OkHttp
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Google Play Services Location
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // Lifecycle ViewModel Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    // Material Icons Extended
    implementation("androidx.compose.material:material-icons-extended")
}
```

### AndroidManifest.xml

Permission yang dibutuhkan:

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

Konfigurasi `usesCleartextTraffic` untuk HTTP ke server lokal:

```xml
<application
    android:usesCleartextTraffic="true"
    ...>
```

---

## Penggunaan

### Setup GPS di emulator

Sebelum menggunakan fitur jarak dan navigasi, set lokasi GPS emulator:

1. Jalankan emulator
2. Klik ikon titik tiga `...` di panel kontrol emulator
3. Pilih **Location**
4. Isi koordinat Kota Medan:
    - Latitude: `3.5952`
    - Longitude: `98.6722`
5. Klik **Set Location**

### Login

Akun default yang tersedia setelah seeder dijalankan di backend:

| Username | Password | Tampilan setelah login |
|----------|----------|------------------------|
| admin | admin123 | Admin Screen |
| user1 | user123 | User Screen |

### Alur Admin

1. Login dengan akun admin
2. Tab pertama menampilkan seluruh daftar fasilitas dari API
3. Pindah ke tab kedua untuk menambah fasilitas baru
4. Isi nama, pilih jenis, isi alamat
5. Tekan **Ambil GPS** untuk mengisi koordinat dari posisi perangkat saat ini
6. Tekan **Simpan Fasilitas** — data dikirim via POST ke API

### Alur User

1. Login dengan akun user
2. Tekan **Aktifkan GPS** pada banner di bagian atas
3. Izinkan akses lokasi saat dialog permission muncul
4. Setelah GPS aktif, jarak ke setiap fasilitas muncul di kartu
5. Daftar otomatis diurutkan dari fasilitas terdekat
6. Tekan **Lihat Rute** pada kartu fasilitas untuk membuka peta navigasi
7. Tekan **Kembali** untuk kembali ke daftar

---

## Permission Android

| Permission | Kegunaan | Diminta saat |
|------------|----------|--------------|
| `INTERNET` | Akses REST API dan tile proxy | Otomatis (tidak perlu dialog) |
| `ACCESS_FINE_LOCATION` | Koordinat GPS akurat | Pengguna tekan tombol Aktifkan GPS atau Ambil GPS |
| `ACCESS_COARSE_LOCATION` | Koordinat jaringan sebagai fallback | Bersamaan dengan FINE_LOCATION |

Jika pengguna menolak permission lokasi, aplikasi menampilkan pesan error dan GPS tidak aktif. Fitur jarak dan navigasi tidak tersedia sampai permission diberikan.

---

## Troubleshooting

| Error | Penyebab | Solusi |
|-------|----------|--------|
| `Connection refused` atau `Failed to connect` | BASE_URL salah atau backend tidak berjalan | Pastikan Laragon berjalan dan BASE_URL menggunakan `10.0.2.2` untuk emulator |
| Peta navigasi blank (putih atau gelap) | `tile-proxy.php` tidak bisa diakses atau belum ada | Pastikan file `tile-proxy.php` ada di folder `public/` backend dan dapat diakses dari browser |
| GPS tidak mengambil koordinat | Permission ditolak atau GPS emulator tidak diset | Set lokasi di Extended Controls emulator, pastikan permission diberikan |
| `@Composable invocations can only happen from the context of a @Composable function` | `remember {}` dipanggil di dalam `LazyListScope` | Pindahkan `remember {}` atau `derivedStateOf` ke level fungsi `@Composable` |
| `Plugin not found` saat Gradle sync | Versi plugin tidak sesuai dengan `settings.gradle` | Pastikan `pluginManagement` block di `settings.gradle` sudah benar |
| `ExposedDropdownMenuBox` error eksperimental | Komponen Material3 eksperimental tanpa anotasi | Tambahkan `@OptIn(ExperimentalMaterial3Api::class)` pada fungsi Composable yang bersangkutan |
| Tile peta hilang saat zoom berubah | Tile hanya di-load untuk zoom awal | Gunakan versi `navigate.php` dengan dynamic tile fetching per zoom level |
| Login berhasil tapi data fasilitas kosong | Seeder belum dijalankan di backend | Jalankan `php spark db:seed FasilitasSeeder` di terminal backend |
| Build gagal dengan error `kotlinOptions` | Sintaks deprecated di Gradle versi baru | Ganti `kotlinOptions { jvmTarget = "11" }` dengan `kotlin { jvmToolchain(11) }` |

---

## Catatan Pengembangan

**Koneksi emulator ke server lokal**

Emulator Android tidak bisa menggunakan `localhost` untuk mengakses server di komputer host. Gunakan alamat IP khusus `10.0.2.2` yang secara otomatis diarahkan ke komputer host oleh Android emulator.

**WebView dan tile peta**

Halaman `navigate.php` menggunakan pendekatan hybrid: PHP server mengambil tile dari OpenStreetMap saat halaman pertama dimuat (zoom awal), kemudian untuk perubahan zoom atau pan, tile diambil secara dinamis melalui `tile-proxy.php` menggunakan `fetch()` dari JavaScript dan disimpan di cache objek JavaScript. Pendekatan ini menghindari keterbatasan emulator yang tidak bisa mengakses tile server publik langsung dari WebView.

**Mixed content di WebView**

Karena backend berjalan di HTTP (bukan HTTPS) dan halaman navigate mengandung resource dari HTTP, WebView harus dikonfigurasi dengan `MIXED_CONTENT_ALWAYS_ALLOW` dan custom user agent agar tile bisa dimuat tanpa diblokir kebijakan keamanan browser.

---

## Lisensi

MIT License. Lihat file [LICENSE](LICENSE) untuk detail.