# Bale Hong Stay — Aplikasi Android

Aplikasi Android untuk **Bale Hong Stay & Kost Eksklusif** (Banguntapan, Bantul). Calon penghuni dan wisatawan dapat melihat katalog kamar, harga per periode sewa, fasilitas, peraturan, dan ulasan penghuni, lalu mengajukan reservasi langsung ke WhatsApp pengelola.

Dikembangkan oleh **Kelompok 8** sebagai proyek akhir mata kuliah Pemrograman Perangkat Bergerak (Sekolah Vokasi UGM).

Aplikasi mengambil seluruh datanya dari backend Laravel REST API yang sudah dipublikasikan dengan HTTPS, sehingga **APK dapat langsung dipasang dan dipakai** tanpa menjalankan backend sendiri. Lihat [Unduh APK](#unduh-apk).

## Daftar Isi
- [Fitur](#fitur)
- [Tangkapan Layar](#tangkapan-layar)
- [Teknologi](#teknologi)
- [Arsitektur](#arsitektur)
- [Struktur Project](#struktur-project)
- [Endpoint API](#endpoint-api)
- [Unduh APK](#unduh-apk)
- [Menjalankan Aplikasi dari Kode](#menjalankan-aplikasi-dari-kode)
- [Menjalankan Backend Lokal (opsional)](#menjalankan-backend-lokal-opsional)
- [Pengujian](#pengujian)
- [Keterbatasan](#keterbatasan)
- [Tim](#tim)

## Fitur

| Fitur | Keterangan |
|---|---|
| **Beranda** | Sambutan, shortcut menu, pratinjau kamar, fasilitas bersama, dan peraturan penghuni dari server. |
| **Katalog kamar** | Daftar kamar beserta foto, tipe kasur, dan kapasitas. |
| **Detail kamar** | Harga harian, mingguan, dan bulanan, fasilitas kamar, serta status ketersediaan. |
| **Kamar favorit** | Simpan kamar yang disukai. Tetap tersimpan di perangkat setelah aplikasi ditutup. |
| **Ulasan** | Lihat ulasan penghuni, rating rata-rata, dan jumlah ulasan. Pengguna dapat menulis ulasan baru. |
| **Reservasi via WhatsApp** | Formulir nama, tipe kamar, tanggal check-in/check-out, dan pertanyaan tambahan. Pesan tersusun otomatis dan dikirim ke nomor pengelola. |
| **Penanganan error** | Tampilan loading dan pesan error dengan tombol "Coba lagi" saat server atau koneksi bermasalah. |

Aplikasi tidak memerlukan login dan tidak ada transaksi online; reservasi diselesaikan melalui WhatsApp.

## Tangkapan Layar

| Beranda | Daftar Kamar | Detail Kamar |
|---|---|---|
| ![Beranda](docs/screenshots/home.png) | ![Daftar Kamar](docs/screenshots/rooms.png) | ![Detail Kamar](docs/screenshots/detail.png) |

| Favorit | Ulasan | Reservasi |
|---|---|---|
| ![Favorit](docs/screenshots/favorite.png) | ![Ulasan](docs/screenshots/review.png) | ![Reservasi](docs/screenshots/book.png) |

## Teknologi

| Bagian | Teknologi |
|---|---|
| Bahasa | Kotlin |
| UI | XML layout, View Binding, Material Components, RecyclerView |
| Arsitektur | Multi-Activity (7 Activity) dengan Fragment, Repository, ViewModel + StateFlow |
| Jaringan | Retrofit 2, OkHttp, Gson |
| Asynchronous | Kotlin Coroutines |
| Gambar | Coil |
| Penyimpanan lokal | SharedPreferences (kamar favorit) |
| Backend | Laravel 13 REST API (PHP 8.4, MySQL), dipublikasikan dengan HTTPS |
| SDK | minSdk 24, targetSdk dan compileSdk 37 |

## Arsitektur

```
Activity ─► Fragment ─► ViewModel ─► Repository ─► Retrofit ─► Laravel API (HTTPS)
                │                        │
                │                        └─► FavoriteStore (SharedPreferences)
                └─ merender UiState: Loading | Success | Error
```

- **Fragment** hanya menampilkan data dan meneruskan aksi pengguna.
- **ViewModel** menyimpan state dalam `StateFlow<UiState<T>>`.
- **Repository** menjadi satu-satunya pintu data dan mengubah JSON (DTO) menjadi model UI.
- **Navigator** menyatukan seluruh perpindahan antar-Activity.

### Daftar Activity

| Activity | Isi |
|---|---|
| `MainActivity` | Beranda (launcher) |
| `RoomsActivity` | Daftar kamar |
| `RoomDetailActivity` | Detail kamar |
| `ReviewActivity` | Daftar ulasan |
| `AddReviewActivity` | Form tambah ulasan |
| `BookActivity` | Formulir reservasi |
| `FavoriteActivity` | Kamar favorit |

## Struktur Project

```
app/src/main/java/com/example/balehong/
├── MainActivity.kt
├── adapter/            ReviewAdapter
├── data/
│   ├── remote/         ApiConfig, ApiModels (DTO), BaleHongApi, RetrofitClient
│   ├── ApiErrors.kt    penerjemah error jaringan
│   ├── BaleHongRepository.kt
│   ├── FavoriteStore.kt
│   ├── Mappers.kt
│   └── Room.kt, Review.kt
└── ui/
    ├── base/           BaseActivity (kerangka + bottom navigation)
    ├── navigation/     Navigator
    ├── common/         UiState, StatusView, FacilityUi, RoomCardBinder
    ├── home/ rooms/ detail/ favorite/ review/ book/
    └── CatalogViewModel.kt
```

## Endpoint API

Alamat server produksi: `https://mitha-balehong-api.trpl25.com/api/`. Seluruh endpoint di bawah bersifat publik dan dipanggil dari aplikasi.

| Method | Endpoint | Dipakai oleh |
|---|---|---|
| GET | `/rooms` | Beranda, Daftar Kamar, Favorit, Reservasi |
| GET | `/rooms/{id}` | Detail Kamar |
| GET | `/reviews` | Ulasan |
| POST | `/reviews` | Tambah Ulasan |
| GET | `/peraturan` | Beranda |
| GET | `/fasilitas` | Beranda (kategori "Umum") |
| GET | `/profil-brand` | Reservasi (nomor WhatsApp pengelola) |

Format respons: `{ "status": "success", "data": ... }`. Endpoint pengelolaan data (kamar, fasilitas, peraturan, dan lainnya) hanya untuk admin dan tidak dipakai aplikasi.

## Unduh APK

APK siap pasang tersedia di halaman **[Releases](../../releases/latest)** repositori ini.

1. Unduh `BaleHong-v1.0.0.apk` dari bagian **Assets** pada rilis terbaru.
2. Di perangkat Android, izinkan pemasangan dari sumber ini ketika diminta.
3. Buka berkas APK dan pasang, lalu buka aplikasi dengan koneksi internet aktif.

> APK ini adalah build debug untuk keperluan perkuliahan, sehingga sebagian perangkat menampilkan peringatan Play Protect saat memasang. Seluruh data diambil dari server produksi, jadi aplikasi memerlukan koneksi internet.

## Menjalankan Aplikasi dari Kode

1. Buka folder proyek dengan **Android Studio**, lalu tunggu Gradle sync selesai.
2. Nyalakan emulator (atau sambungkan perangkat).
3. Jalankan aplikasi (**Run ▶**). Alamat server di `data/remote/ApiConfig.kt` secara bawaan menunjuk ke server produksi, jadi aplikasi langsung dapat memuat data.

Untuk memakai backend lokal, ubah `BASE_URL` di `data/remote/ApiConfig.kt`:

| Cara koneksi | `BASE_URL` |
|---|---|
| Server produksi (bawaan) | `https://mitha-balehong-api.trpl25.com/api/` |
| Emulator dengan `adb reverse tcp:8000 tcp:8000` | `http://localhost:8000/api/` |
| Emulator tanpa `adb reverse` | `http://10.0.2.2:8000/api/` |
| HP fisik, satu Wi-Fi dengan laptop | `http://<IP-laptop>:8000/api/` (tambahkan IP di `res/xml/network_security_config.xml`) |

`adb reverse` perlu diulang setiap emulator dinyalakan ulang. HTTP polos hanya diizinkan untuk alamat development melalui `network_security_config.xml`; server produksi memakai HTTPS.

## Menjalankan Backend Lokal (opsional)

Bagian ini hanya diperlukan bila ingin mengembangkan dengan backend sendiri. Backend berada di repositori terpisah milik Back-End Developer: **<https://github.com/hafidhdzaki/balehong-backend>** (repositori ini dapat memerlukan akses kolaborator). Prasyarat: Docker Desktop.

Di folder backend, buat `compose.dev.yaml`:

```yaml
services:
  composer:
    image: composer:2
    working_dir: /app
    volumes:
      - .:/app

  api:
    image: php:8.4-cli
    working_dir: /app
    volumes:
      - .:/app
    ports:
      - "8000:8000"
    command: php artisan serve --host=0.0.0.0 --port=8000
```

Lalu jalankan:

```bash
# 1. Pasang dependency (sekali)
docker compose -f compose.dev.yaml run --rm composer install

# 2. Siapkan environment
cp .env.example .env

# 3. Setup database SQLite (sekali; jangan diulang karena --seed menambah data lagi)
docker compose -f compose.dev.yaml run --rm api sh -c "touch database/database.sqlite && php artisan key:generate && php artisan migrate --seed --force && php artisan storage:link"

# 4. Jalankan server
docker compose -f compose.dev.yaml up api
```

Pastikan `http://localhost:8000/api/rooms` mengembalikan JSON. Data awal dari seeder hanya berisi satu kamar contoh; tambahkan kamar, fasilitas, dan peraturan lewat endpoint admin.

## Pengujian

Unit test untuk parsing JSON dan pemetaan data tersedia di `app/src/test`:

```bash
./gradlew test
```

Pengujian manual mencakup navigasi seluruh Activity dan bottom navigation, pemuatan data dari API, favorit yang tetap tersimpan setelah aplikasi ditutup, pengiriman ulasan, reservasi ke WhatsApp, dan tampilan error saat server tidak terjangkau.

## Keterbatasan

- Kamar favorit disimpan dengan SharedPreferences (hanya ID kamar); data kamar tetap diambil dari API.
- Ketersediaan kamar mengikuti status kamar di backend; belum ada pengecekan ketersediaan per tanggal.
- Tidak ada login dan transaksi online; konfirmasi reservasi dilakukan pemilik lewat WhatsApp.
- Data kamar dan foto dikelola melalui API admin backend.
- Server produksi berjalan pada hosting bersama untuk keperluan perkuliahan, sehingga ketersediaannya tidak dijamin setelah masa penilaian.

## Tim

| Peran | Nama |
|---|---|
| Project Manager | Alyssa Intan Widowati |
| UI/UX Designer | Putri Mutiara Bintang |
| Front-End Developer (Android) | Gracia Elshallomitha |
| Back-End Developer | Hafidh Dzaki Fardiansyah |

Kelompok 8 — Sekolah Vokasi, Universitas Gadjah Mada.
