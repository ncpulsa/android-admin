# Audit Repository Android — WhatsApp Local Runtime

Tanggal audit: 2026-12-25
Branch yang diperiksa: `feature/whatsapp-local-bot-design`
Commit saat audit: `d2e005169298674e7298acabe5ae36f52fc3e672`

## Hasil audit konfigurasi saat ini

### Gradle / native toolchain

- Modul aplikasi memakai Android Gradle Plugin `8.7.3`, Kotlin `2.0.21`, compile SDK 35, min SDK 24, target SDK 35, Java/Kotlin target 17.
- `app/build.gradle.kts` belum memiliki blok `externalNativeBuild`, konfigurasi CMake, `ndkVersion`, atau `ndk { abiFilters ... }`.
- Belum ada `app/src/main/cpp`, `CMakeLists.txt`, JNI source, atau folder `jniLibs` pada tree branch yang diperiksa.
- Dependensi Gradle saat ini belum memuat bridge JNI atau library Android Node embedding.
- `settings.gradle.kts` hanya mendefinisikan repository Gradle dan modul `:app`.

Kesimpulan: repository belum siap mengompilasi atau memuat `libnode.so`. Jangan menambahkan deklarasi JNI setengah jadi sebelum archive runtime, header yang cocok, ABI dan toolchain diverifikasi.

### Android manifest / service

- Manifest saat ini hanya meminta `INTERNET` dan `POST_NOTIFICATIONS`.
- Belum ada permission foreground service, permission foreground service khusus tipe, maupun deklarasi service WhatsApp.
- `android:allowBackup="false"` sudah aktif; ini membantu mencegah data aplikasi masuk Android backup, tetapi belum menggantikan enkripsi session dengan Android Keystore.
- Service FCM yang ada terpisah dan harus tetap tidak berubah.
- Belum ada komponen service foreground lokal untuk Node runtime.

Kesimpulan: belum ada lifecycle service lokal. Penambahan service harus dirancang sesuai target SDK 35 dan aturan Android foreground service yang berlaku; jangan menyentuh service FCM yang sudah berjalan.

### Build workflow

- Workflow APK Admin berjalan manual saja, menolak ref selain `main`, dan memerlukan persetujuan eksplisit.
- Workflow memasang JDK 17 dan Android SDK platform/build-tools 35, tetapi belum memasang NDK atau CMake.
- Workflow menjalankan unit tests lalu signed Release APK. Tidak ada build APK otomatis pada push/PR.
- Perubahan ini belum boleh memicu build APK; aturan versioning dan persetujuan build tetap berlaku.

Kesimpulan: jika JNI diputuskan, toolchain NDK/CMake dan validasi checksum runtime harus ditambahkan dalam workflow terpisah/terkontrol terlebih dahulu. Jangan jalankan workflow build APK sebagai jalan pintas.

## Blocker yang wajib ditutup sebelum implementasi JNI

1. Unduh full archive upstream `nodejs-mobile-android-24.22.1-0.zip` dari URL yang dipatok.
2. Cocokkan hash hasil unduhan dengan GitHub asset digest dan isi file upstream `SHA256SUMS`; catat hasil independen.
3. Periksa struktur ZIP, ABI `arm64-v8a`, `libnode.so`, header `node.h`/V8, dan seluruh file pendukung.
4. Tentukan NDK/CMake version yang kompatibel dengan archive/toolchain; pin versinya. Jangan menebak.
5. Buat JNI bridge minimal di modul terisolasi dan uji hanya pemanggilan runtime/version tanpa Baileys atau pengiriman pesan.
6. Jalankan smoke test pada perangkat fisik arm64 sebelum menambah service/QR.
7. Baru setelah runtime boot stabil, uji Baileys ESM dan dependensi Rust/WASM pada runtime persis tersebut.
8. Lanjutkan ke foreground service dan QR pairing khusus akun uji; belum ada OTP yang dikirim.

## Perlindungan yang tidak boleh berubah

- WhatsApp OTP existing, Fonnte, HTTP fallback, endpoint, DTO, kredensial, konfigurasi, template, urutan failover dan verifikasi tidak disentuh.
- APK Member, API/backend, Worker, D1, dan deployment produksi tidak disentuh.
- Tidak ada bot transaksi.
- Tidak ada QR palsu, status online palsu, atau pengiriman OTP pada tahap runtime spike.
- Tidak ada merge atau build APK tanpa izin eksplisit.

## Status

Audit statis repository selesai. Ini bukan hasil kompilasi. Belum ada runtime archive yang diunduh dan di-hash secara independen, belum ada JNI, belum ada NDK/CMake, belum ada service WhatsApp, belum ada pairing QR, belum ada test perangkat fisik, belum merge dan belum build APK.
