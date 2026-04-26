# 📱 News & Notes App - Tugas 8 PAM

**Nama:** Muhammad Fadhilah Akbar
**NIM:** 123140003
**Mata Kuliah:** IF25-22017 Pengembangan Aplikasi Mobile

---

## 📋 Deskripsi

News & Notes App adalah aplikasi gabungan **News Reader (Tugas 6)** dan **Notes App (Tugas 7)** berbasis **Kotlin Multiplatform (KMP)** dengan **Compose Multiplatform**. Tugas 8 berfokus pada implementasi **Platform-Specific Features** menggunakan **Koin Dependency Injection**, **expect/actual pattern** untuk DeviceInfo dan NetworkMonitor, serta akses **Platform APIs** seperti informasi perangkat, status jaringan, dan status baterai secara real-time.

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

### 1. Koin Dependency Injection (25%)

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

### 2. expect/actual Pattern (25%)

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

### 3. UI Integration (20%)

**Device Info di Settings Screen:**
- Nama perangkat (misal: `Xiaomi 23013RK75C`)
- Versi sistem operasi (misal: `Android 14 (API 34)`)
- Versi aplikasi (dari `PackageManager`)
- Tipe perangkat: Smartphone / Tablet

**Network Status Indicator di semua halaman utama:**
- Banner merah muncul otomatis saat offline
- Animasi `expandVertically` / `shrinkVertically`
- Menghilang otomatis saat koneksi kembali

**Battery Info di Settings Screen (BONUS):**
- Level baterai dengan `LinearProgressIndicator` berwarna
- Status: Mengisi Daya / Penuh / Tidak Mengisi Daya
- Icon baterai dinamis sesuai level
- **Auto-refresh setiap 3 detik** via `LaunchedEffect`
- **Tombol refresh manual** 🔄 untuk update instan

### 4. Architecture (20%)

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

### 5. Code Quality (10%)

- `expect/actual` terpisah rapi di folder `platform/`
- Koin module terpisah di folder `di/`
- Tidak ada platform code di `commonMain` selain deklarasi `expect`
- Komentar dokumentasi di setiap file
- Single Responsibility: setiap class hanya punya satu tanggung jawab

---

## 🌟 BONUS — BatteryInfo expect/actual (+10%)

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
| `screenshot_settings_device.png` | Settings — informasi perangkat dari DeviceInfo |
| `screenshot_settings_battery.png` | Settings — status baterai real-time BatteryInfo |
| `screenshot_network_offline.png` | Network indicator merah saat offline |
| `screenshot_network_online.png` | Network indicator hilang saat online |
| `screenshot_news.png` | Halaman berita dengan hamburger & network indicator |
| `screenshot_notes.png` | Halaman catatan dengan hamburger & network indicator |
| `screenshot_favorites.png` | Favorit gabungan News + Notes |
| `screenshot_darkmode.png` | Dark mode aktif semua halaman |

---

## 🎬 Video Demo

| Fitur | Link | Keterangan |
| :--- | :--- | :--- |
| **Video Demo** | [▶️ Tonton Video Demo (Google Drive)](https://drive.google.com/your-link-here) | `demo_week8.mp4` (≤ 45 detik) |

> Video menunjukkan: DI via Koin → Device Info di Settings → Network indicator (airplane mode ON/OFF) → Battery status real-time + tombol refresh manual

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

## 📦 Dependencies Tambahan (vs Tugas 7)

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

| Komponen | Bobot | Status | Implementasi |
|---|---|---|---|
| **Koin DI Setup** | 25% | ✅ | `MyApplication` + `platformModule` + semua dependencies injected via Koin |
| **expect/actual Pattern** | 25% | ✅ | `DeviceInfo` + `NetworkMonitor` expect/actual lengkap di commonMain & androidMain |
| **UI Integration** | 20% | ✅ | Device info di Settings, Network indicator animasi di semua halaman utama |
| **Architecture** | 20% | ✅ | Folder `platform/` & `di/` terpisah rapi, interface di common, impl di platform |
| **Code Quality** | 10% | ✅ | Komentar dokumentasi, Single Responsibility, tidak ada platform code di common |
| **Bonus BatteryInfo** | +10% | ✅ | BatteryInfo expect/actual + UI real-time + auto-refresh + manual refresh |

---

*© 2025 · IF25-22017 · Institut Teknologi Sumatera*
