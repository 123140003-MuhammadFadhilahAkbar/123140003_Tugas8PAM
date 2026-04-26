# 📱 News & Notes App - Tugas 8 PAM

**Nama:** Muhammad Fadhilah Akbar

**NIM:** 123140003

**Mata Kuliah:** IF25-22017 Pengembangan Aplikasi Mobile

---

## 📋 Deskripsi

News & Notes App adalah aplikasi gabungan News Reader (Tugas 6) dan Notes App (Tugas 7) berbasis Kotlin Multiplatform (KMP) dengan Compose Multiplatform. Tugas 8 berfokus pada implementasi Platform-Specific Features menggunakan Koin Dependency Injection, expect/actual pattern untuk DeviceInfo dan NetworkMonitor, serta akses Platform APIs seperti informasi perangkat, status jaringan, dan status baterai secara real-time.

---

## 🗂️ Struktur Folder

```
composeApp/src/
├── commonMain/kotlin/org/example/project/
│   ├── App.kt                              # Entry point Composable
│   ├── AppDependencies.kt                  # expect fun provideDataSource/Settings
│   ├── model/
│   │   ├── Note.kt                         # Data class Note + enum NoteColor
│   │   ├── Article.kt                      # @Serializable data class berita
│   │   └── UiState.kt                      # Sealed class UI states
│   ├── db/
│   │   └── DatabaseDriverFactory.kt        # expect class DatabaseDriverFactory
│   ├── data/
│   │   ├── NoteLocalDataSource.kt          # Repository SQLDelight
│   │   ├── OfflineFirstNoteRepository.kt   # Offline-first + sync Supabase
│   │   └── SettingsManager.kt              # DataStore preferences
│   ├── network/
│   │   ├── HttpClientFactory.kt            # Ktor client untuk NewsAPI
│   │   ├── NewsApi.kt                      # Endpoint NewsAPI
│   │   ├── NewsApiConfig.kt                # API key & base URL
│   │   ├── NoteRemoteDataSource.kt         # HTTP CRUD ke Supabase
│   │   ├── NoteRemoteDto.kt                # DTO + mapper domain ↔ remote
│   │   ├── SupabaseConfig.kt               # URL & API key Supabase
│   │   └── SupabaseHttpClient.kt           # Ktor client untuk Supabase
│   ├── platform/                           # ← BARU Tugas 8
│   │   ├── DeviceInfo.kt                   # expect class DeviceInfo
│   │   ├── NetworkMonitor.kt               # expect class NetworkMonitor
│   │   └── BatteryInfo.kt                  # expect class BatteryInfo (BONUS)
│   ├── di/                                 # ← BARU Tugas 8
│   │   └── AppModule.kt                    # Koin common module
│   ├── repository/
│   │   └── NewsRepository.kt               # Repository pattern News
│   ├── viewmodel/
│   │   ├── NoteViewModel.kt                # StateFlow, search, sync
│   │   ├── NewsViewModel.kt                # StateFlow, debounced search
│   │   ├── SettingsViewModel.kt            # Toggle dark mode, sort order
│   │   └── ProfileViewModel.kt             # Edit profil mahasiswa
│   ├── components/
│   │   ├── AppDrawer.kt                    # Hamburger drawer navigasi
│   │   └── SharedComponents.kt             # Reusable composables berita
│   ├── screens/
│   │   ├── NoteListScreen.kt               # Daftar catatan + search + UI states
│   │   ├── NewsListScreen.kt               # Daftar berita + filter kategori
│   │   ├── CombinedFavoritesScreen.kt      # Favorit gabungan notes + news
│   │   ├── FavoritesScreen.kt              # Favorit catatan
│   │   ├── SettingsScreen.kt               # Pengaturan + DeviceInfo + Battery
│   │   ├── NetworkStatusIndicator.kt       # ← BARU Tugas 8: indikator koneksi
│   │   ├── NoteDetailScreen.kt             # Detail catatan
│   │   ├── ArticleDetailScreen.kt          # Detail berita + buka browser
│   │   ├── NoteFormScreens.kt              # Form tambah & edit catatan
│   │   └── ProfileScreenWrapper.kt         # Profil mahasiswa
│   └── navigation/
│       ├── Screen.kt                       # Sealed class semua routes
│       └── AppNavigation.kt                # NavHost + Koin inject
│
├── commonMain/sqldelight/org/example/project/db/
│   └── Note.sq                             # SQL schema + queries
│
└── androidMain/kotlin/org/example/project/
    ├── MyApplication.kt                    # ← BARU Tugas 8: Koin init
    ├── AppDependencies.android.kt          # actual fun provide*
    ├── platform/                           # ← BARU Tugas 8
    │   ├── DeviceInfo.android.kt           # actual: Build.MODEL, VERSION
    │   ├── NetworkMonitor.android.kt       # actual: ConnectivityManager
    │   └── BatteryInfo.android.kt          # actual: BatteryManager (BONUS)
    ├── di/                                 # ← BARU Tugas 8
    │   └── AppModule.android.kt            # Koin platform module + appModules
    └── db/
        └── DatabaseDriverFactory.android.kt # actual: AndroidSqliteDriver
```

---

## ✅ Fitur yang Diimplementasikan

### 1. Koin Dependency Injection

Setup Koin sebagai DI framework untuk seluruh app:

- **`MyApplication.kt`** — inisialisasi Koin dengan `startKoin { }` saat app pertama kali dibuka
- **`platformModule`** — mendefinisikan semua dependencies: Database, Settings, Platform Services, ViewModels
- Semua ViewModel di-inject via `koinInject()` di `AppNavigation.kt`
- Platform services (`DeviceInfo`, `NetworkMonitor`, `BatteryInfo`) di-inject via `androidContext()`
- Tidak ada lagi inisialisasi manual di `MainActivity` — semua lewat Koin

```kotlin
// AppNavigation.kt — inject via Koin
val noteViewModel     : NoteViewModel     = koinInject()
val newsViewModel     : NewsViewModel     = koinInject()
val settingsViewModel : SettingsViewModel = koinInject()
val networkMonitor    : NetworkMonitor    = koinInject()

// SettingsScreen.kt — inject platform service
val deviceInfo  : DeviceInfo  = koinInject()
val batteryInfo : BatteryInfo = koinInject()
```

### 2. expect/actual Pattern

Implementasi `DeviceInfo` dan `NetworkMonitor` dengan expect/actual:

**DeviceInfo:**

| Fungsi | Android |
|---|---|
| `getDeviceName()` | `Build.MANUFACTURER + Build.MODEL` |
| `getOsVersion()` | `Android X.X (API XX)` |
| `getAppVersion()` | `PackageManager.versionName` |
| `isTablet()` | Kalkulasi diagonal layar ≥ 7 inch |

**NetworkMonitor:**

| Fungsi | Android |
|---|---|
| `isConnected()` | `ConnectivityManager.activeNetwork` |
| `observeConnectivity()` | `Flow<Boolean>` via `NetworkCallback` |

### 3. UI Integration

**Device Info di Settings Screen:**
- Nama perangkat (misal: `Xiaomi 23013RK75C`)
- Versi sistem operasi (misal: `Android 14 (API 34)`)
- Versi aplikasi (dari `PackageManager`)
- Tipe perangkat: Smartphone / Tablet

**Network Status Indicator di semua halaman utama:**
- Banner merah muncul otomatis saat offline
- Animasi `expandVertically` / `shrinkVertically`
- Menghilang otomatis saat koneksi kembali

**Battery Info di Settings Screen :**
- Level baterai dengan `LinearProgressIndicator` berwarna
- Status: Mengisi Daya / Penuh / Tidak Mengisi Daya
- Icon baterai dinamis sesuai level
- Auto-refresh setiap 1 detik via `LaunchedEffect`

### 4. Architecture

```
commonMain
  expect class DeviceInfo          → deklarasi API
  expect class NetworkMonitor      → deklarasi API
  expect class BatteryInfo         → deklarasi API (BONUS)

androidMain
  actual class DeviceInfo(context) → Build.MODEL, VERSION
  actual class NetworkMonitor(ctx) → ConnectivityManager + Flow
  actual class BatteryInfo(ctx)    → BatteryManager

Koin DI Graph:
  platformModule
    ├── NotesDatabase (SQLDelight)
    ├── NoteLocalDataSource
    ├── SettingsManager (DataStore)
    ├── NoteRemoteDataSource (Supabase)
    ├── OfflineFirstNoteRepository
    ├── HttpClientFactory (News)
    ├── NewsRepository
    ├── DeviceInfo ← androidContext()
    ├── NetworkMonitor ← androidContext()
    ├── BatteryInfo ← androidContext()
    ├── NoteViewModel
    ├── NewsViewModel
    ├── SettingsViewModel
    └── ProfileViewModel
```

### 5. Code Quality

- `expect/actual` terpisah rapi di folder `platform/`
- Koin module terpisah di folder `di/`
- Tidak ada platform code di `commonMain` selain deklarasi `expect`
- Komentar dokumentasi di setiap file
- Single Responsibility: setiap class hanya punya satu tanggung jawab

---

## 🌟 BONUS — BatteryInfo expect/actual

Implementasi `BatteryInfo` dengan expect/actual:

```kotlin
// commonMain — expect
expect class BatteryInfo {
    fun getBatteryLevel(): Int       // 0-100
    fun isCharging(): Boolean
    fun getBatteryStatus(): String
}

// androidMain — actual
actual class BatteryInfo(context: Context) {
    actual fun getBatteryLevel()  → BatteryManager.BATTERY_PROPERTY_CAPACITY
    actual fun isCharging()       → BATTERY_STATUS_CHARGING / FULL
    actual fun getBatteryStatus() → "Mengisi Daya" / "Penuh" / "Tidak Mengisi Daya"
}
```

**Fitur di UI:**
- Progress bar berwarna: 🟢 ≥60% / 🟡 ≥20% / 🔴 <20%
- Icon baterai dinamis (BatteryFull, Battery5Bar, dll)
- Auto-refresh setiap 3 detik tanpa pindah halaman
- Tombol refresh manual untuk update instan

---

## 📱 Screenshots

| Screen | Deskripsi |
|--------|-----------|
| Nama File & Preview | Deskripsi |
| <details><summary><code>screenshot_settings_device.png</code></summary><br><img width="300" height="600" alt="Image" src="https://github.com/user-attachments/assets/a5282dcc-ce99-445a-940e-e85a1a47c82d" /></details> | Settings - informasi perangkat dari DeviceInfo |
| <details><summary><code>screenshot_settings_battery.png</code></summary><br><img width="300" height="600" alt="Image" src="https://github.com/user-attachments/assets/acafc915-febd-498d-8317-b9c9ee15c857" /></details> | Settings - status baterai real-time BatteryInfo |
| <details><summary><code>screenshot_network_offline.png</code></summary><br><img width="300" height="600" alt="Image" src="https://github.com/user-attachments/assets/2cb2617a-a8d2-4023-a199-452dcc5a5c1d" /></details> | Network indicator merah saat offline |
| <details><summary><code>screenshot_network_online.png</code></summary><br><img width="300" height="600" alt="Image" src="https://github.com/user-attachments/assets/8ea6e0de-9e07-494b-9fdb-dde144eaf9cc" /></details> | Network indicator hilang saat online |
| <details><summary><code>screenshot_news.png</code></summary><br><img width="300" height="600" alt="Image" src="https://github.com/user-attachments/assets/34c0302a-34ef-442e-9b67-30096293f666" /></details> | Halaman berita dengan hamburger & network indicator |
| <details><summary><code>screenshot_notes.png</code></summary><br><img width="300" height="600" alt="Image" src="https://github.com/user-attachments/assets/8059b9af-556f-4083-ae38-fc95089337b4" /></details> | Halaman catatan dengan hamburger & network indicator |
| <details><summary><code>screenshot_favorites.png</code></summary><br><img width="300" height="600" alt="Image" src="https://github.com/user-attachments/assets/ad6df280-5389-4cbe-9dbe-b192be0b6311" /></details> | Favorit gabungan News + Notes |
| <details><summary><code>screenshot_darkmode.png</code></summary><br><img width="300" height="600" alt="Image" src="https://github.com/user-attachments/assets/0b0b38b6-d57d-42f8-8180-6f4cea2b1704" /></details> | Dark mode aktif semua halaman |

---

## 🎬 Video Demo

| Fitur | Link | Keterangan |
| :--- | :--- | :--- |
| **Video Demo** | [▶️ Tonton Video Demo (Google Drive)](https://drive.google.com/file/d/1vZo8ZnzA6DzdE7TY9bV-P1QVlMzX_qkz/view?usp=drivesdk) | `demo_week8.mp4` (≤ 45 detik) |

---

## 🛠️ Tech Stack

| Komponen | Teknologi |
|----------|-----------|
| Language | Kotlin Multiplatform 2.3.20 |
| UI | Compose Multiplatform 1.10.3 |
| Dependency Injection | Koin 3.5.3 |
| Local Database | SQLDelight 2.0.1 (SQLite) |
| Remote Database | Supabase (PostgreSQL + REST API) |
| HTTP Client | Ktor Client 3.1.3 |
| Preferences | multiplatform-settings 1.1.1 |
| DateTime | kotlinx-datetime 0.5.0 |
| Navigation | AndroidX Navigation Compose 2.9.0 |
| Platform APIs | Build, ConnectivityManager, BatteryManager |
| Architecture | KMP + expect/actual + Koin DI + MVVM + Offline-First |

---

## 📦 Dependencies Tambahan

```kotlin
// build.gradle.kts — TAMBAHAN untuk Tugas 8

// commonMain.dependencies
implementation("io.insert-koin:koin-core:3.5.3")
implementation("io.insert-koin:koin-compose:1.1.2")

// androidMain.dependencies
implementation("io.insert-koin:koin-android:3.5.3")
implementation("io.insert-koin:koin-androidx-compose:3.5.3")
```

```xml
<!-- AndroidManifest.xml -->
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.INTERNET" />

<application android:name=".MyApplication" ...>
```

---

## 📊 Pemenuhan Rubrik Penilaian

| Komponen | Implementasi |
|---|---|
| **Koin DI Setup** | `MyApplication` + `platformModule` + semua dependencies injected via Koin |
| **expect/actual Pattern** | `DeviceInfo` + `NetworkMonitor` expect/actual lengkap di commonMain & androidMain |
| **UI Integration** | Device info di Settings, Network indicator animasi di semua halaman utama |
| **Architecture** |  Folder `platform/` & `di/` terpisah rapi, interface di common, impl di platform |
| **Code Quality** |  Komentar dokumentasi, Single Responsibility, tidak ada platform code di common |
| **Bonus BatteryInfo** |  BatteryInfo expect/actual + UI real-time + auto-refresh + manual refresh |

---

*© 2025 · IF25-22017 · Institut Teknologi Sumatera*
