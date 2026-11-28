# KampusCare — UTS Pemrograman Mobile

Aplikasi Android Kotlin + XML Views untuk mencatat temuan fasilitas kampus. Mengacu pada PDF UTS PM: Room, SharedPreferences, Repository/ViewModel, Fragment, Activity/Intent, RecyclerView, validasi, dan pengujian.

## Prasyarat

- Android Studio (versi yang mendukung Android Gradle Plugin 8.7.3)
- JDK 17
- Android SDK Platform 35
- Koneksi internet pertama kali untuk mengunduh dependensi Gradle

## Cara membuka

1. Ekstrak ZIP.
2. Android Studio → Open → pilih folder `KampusCare`.
3. Tunggu Gradle Sync selesai.
4. Jalankan emulator atau perangkat Android (minimum Android 7/API 24).

> Gradle Wrapper JAR tidak disertakan pada paket ini. Jika Android Studio tidak menjalankan build melalui tombol Run, gunakan Gradle lokal atau pasang wrapper dari Android Studio/Gradle. Build belum diverifikasi pada mesin ini karena Gradle/SDK Android tidak tersedia di lingkungan pembuat ZIP.

## Fitur

- CRUD catatan temuan fasilitas kampus.
- Kategori: Penerangan, Kebersihan, Perabot, Jaringan, Lainnya.
- Validasi judul 5–100 karakter, lokasi 3–80, deskripsi 20–500.
- Database lokal Room/SQLite dengan ID dan waktu dibuat yang tetap saat edit.
- SharedPreferences untuk urutan terbaru/terlama serta identitas.
- Beranda, Daftar, Rincian, Pengaturan, dan FormActivity.
- Konfirmasi hapus, empty state, feedback toast, dan navigasi.

## Struktur

`data/`: Entity, DAO, database, repository, preferences.
`ui/`: ViewModel, fragments, RecyclerView adapter.
`MainActivity`: navigasi tab Fragment.
`FormActivity`: tambah/edit via explicit Intent.

## Catatan demonstrasi

Buat minimal 5 catatan melalui formulir (bukan seed data) dan gunakan minimal 3 kategori. Uji force-stop lalu buka kembali tanpa clear storage/uninstall.

## Identitas

Nama: Ahmad Sanusi
NIM: 240104040134
Kelas: TI24A
