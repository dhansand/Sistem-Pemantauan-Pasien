# Sistem Pemantauan Pasien (MedRemind)

Aplikasi Android berbasis **Jetpack Compose** dan **Material 3** yang dirancang khusus untuk memfasilitasi pemantauan kepatuhan minum obat pasien secara real-time antara **Dokter** dan **Pasien**. Dikembangkan sebagai bagian dari proyek sistem kesehatan digital (Universitas Islam Indonesia).

---

## 📱 Fitur Utama

### 1. 🩺 Peran Dokter (Doctor Flow)
- **Dashboard Dokter**: Ringkasan kepatuhan pasien aktif dan daftar pasien yang memerlukan perhatian khusus.
- **Daftar Pasien**: Pencarian pasien berdasarkan nama atau riwayat penyakit, lengkap dengan filter status kepatuhan (*Terkendali* / *Perlu Perhatian*).
- **Action Plan Pasien**: Memantau skor kepatuhan mingguan, biodata pasien, dan daftar obat aktif.
- **Input Obat & Resep**: Menambahkan resep obat baru, dosis, frekuensi, aturan khusus, stok awal, serta melampirkan foto resep dokter.
- **Kirim Pengingat**: Mengirimkan notifikasi dan instruksi pengingat kepada pasien (terintegrasi dengan *WhatsApp / Intent Sharing*).

### 2. 💊 Peran Pasien (Patient Flow)
- **Dashboard Pasien**: Menampilkan jadwal minum obat hari ini, status kepatuhan, serta peringatan otomatis jika stok obat menipis ($\le 3$ tablet).
- **Action Plan & Jadwal Harian**: Daftar obat yang harus dikonsumsi beserta jam dan aturan khusus.
- **Detail Resep & Foto Dokter**: Menampilkan foto resep digital dari dokter yang dapat ditunjukkan langsung ke apoteker saat menebus obat.
- **Konfirmasi Dosis**: Konfirmasi minum obat dengan mengambil foto bukti konsumsi menggunakan kamera (*CameraX / TakePicture*) atau menandai dosis sebagai terlewat.

---

## 🛠️ Teknologi & Arsitektur

- **UI Framework**: Jetpack Compose, Material 3
- **Navigation**: Jetpack Navigation Compose (dengan dukungan *back stack* & tombol kembali di *TopAppBar*)
- **Database**: Room Database (SQLite lokal untuk data Pasien, Obat, Resep, dan Log Konsumsi)
- **Asynchronous**: Kotlin Coroutines & Flow
- **Image Loading**: Coil Compose
- **Camera & Media**: Activity Result API (`TakePicture`, `GetContent`, `FileProvider`)

---

## 🚀 Memulai (Getting Started)

1. **Clone Repository**:
   ```bash
   git clone https://github.com/.../Sistem-Pemantauan-Pasien.git
   ```
2. **Buka Proyek di Android Studio** (Disarankan versi Ladybug / Koala atau newer).
3. **Sinkronisasi Gradle**: Pastikan JDK terkonfigurasi ke **Java 17** atau **Java 21**.
4. **Jalankan Aplikasi**: Pilih emulator atau perangkat fisik Android (Min SDK 26, Target SDK 35), lalu klik tombol **Run**.

---
📊 Diagram Sistem
1. Alur Aplikasi

Setelah aplikasi dibuka, pengguna memilih peran (Dokter atau Pasien). Setiap peran memiliki alur layar sendiri, dan keduanya menggunakan data yang sama pada Room Database lokal. Tombol Kirim Pengingat pada sisi dokter menyampaikan instruksi ke pasien.

Alur Aplikasi MedRemind



---

## 📂 Struktur Proyek

```text
com.medremind.app
├── data/
│   ├── local/            # Room Database, DAO, & Entities
│   └── repository/       # Repository pattern untuk akses data
├── domain/               # Domain models (Obat, Resep, Pasien, dll.)
├── notification/         # AlarmManager & BroadcastReceiver untuk pengingat
└── ui/
│   ├── components/       # Komponen UI reusable (Cards, Badges, Buttons)
│   ├── dokter/           # Layar khusus Dokter (Dashboard, Input Obat, dll.)
│   ├── pasien/           # Layar khusus Pasien (Dashboard, Konfirmasi Dosis, dll.)
│   ├── navigation/       # NavGraph & NavController setup
│   ├── theme/            # Color, Theme, & Typography (Material 3)
│   └── RoleSelectionScreen.kt # Layar pemilihan peran awal
└── MainActivity.kt       # Activity utama
```

---

## 📄 Lisensi
Proyek ini dikembangkan untuk keperluan akademik dan kesehatan digital di Universitas Islam Indonesia.
