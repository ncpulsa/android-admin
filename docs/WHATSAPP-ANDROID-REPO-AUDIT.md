# Audit Repository Android — WhatsApp Local Runtime

Tanggal audit: 2026-12-25
Branch yang diperiksa: `feature/whatsapp-local-bot-design`
Commit aplikasi saat audit awal: `d2e005169298674e7298acabe5ae36f52fc3e672`
Commit audit dokumen: `78fe88c12027b06898e2bda21a27e6f07c45dd27`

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

## Verifikasi sumber runtime lanjutan

- Halaman rilis upstream `fogtape/nodejs-mobile` untuk tag `v24.22.1-0` berhasil dibuka.
- Rilis menandainya sebagai prerelease dan menyatakan basisnya adalah security release resmi Node.js `v24.22.1`, dengan tujuh perbaikan CVE pada lini tersebut.
- Rilis menyatakan ABI Android arm64-v8a, armeabi-v7a dan x86_64 tersedia, serta menyebut full/lite archive dengan headers dan file `SHA256SUMS`.
- Release page juga menjelaskan bahwa Android mempertahankan JIT dan native WebAssembly; hal ini relevan untuk uji dependency Baileys.
- GitHub UI pada halaman rilis gagal memuat daftar asset ketika diperiksa melalui browser. Konektor GitHub dapat membaca metadata asset, tetapi endpoint fetch yang tersedia menolak transfer bytes biner. Karena itu ZIP dan `SHA256SUMS` belum diunduh ke workspace.
- Digest dari metadata asset GitHub yang dicatat di dokumen rencana adalah `d6fd9f610fe5d81fede8f0d400c5a62723247725a19831835f15abf4f0604250`. Ini belum diverifikasi secara independen dari arsip atau dibandingkan dengan isi manifest SHA256SUMS. Jangan menyebut checksum arsip sudah lolos.
- Dokumentasi upstream yang ditemukan menyebut penggunaan NDK r24 pada proyek nodejs-mobile generasi sebelumnya. Itu bukan bukti bahwa r24 adalah toolchain yang tepat untuk tag `v24.22.1-0`; versi NDK/CMake untuk rilis ini harus diambil dari recipe/build workflow yang tepat setelah sumber build diverifikasi.

Sumber:
- `https://github.com/fogtape/nodejs-mobile/releases/tag/v24.22.1-0`
- `https://github.com/fogtape/nodejs-mobile/blob/recipe/docs/EMBEDDING.md`
- `https://developer.android.com/ndk/guides/cmake`

## Status Pull Request saat audit lanjutan

- PR #45 masih Open dan Draft.
- GitHub melaporkan `mergeable=false` pada pemeriksaan terakhir. Penyebab konflik belum berhasil dipastikan dari endpoint yang tersedia; jangan merge atau menganggap branch siap merge.
- Head PR pada pemeriksaan terakhir: `c2fc8d66d7f0a6aaf5bb3818afe40069b8075c13`.
- Compare terhadap base PR menunjukkan 30 commit ahead dan 0 commit behind. Namun endpoint PR tetap melaporkan `mergeable=false`; status mergeability belum dianggap beres sampai GitHub mengonfirmasi ulang.
- Tidak ada workflow run pada commit dokumentasi audit terbaru.
- Tidak ada merge, APK build, deployment, atau perubahan pada OTP existing.


## Review statis UI dan navigasi (pemeriksaan lanjutan)

- Menu Server WhatsApp berada di Pengaturan dan dibatasi untuk Super Admin melalui `superAdminOnly`.
- Halaman hanya menyatakan provider cadangan belum dikonfigurasi/tidak terhubung; tidak ada tombol kirim, pairing QR, atau status online palsu.
- Routing `AdminShell` memetakan menu Server WhatsApp ke layar terpisah. Perubahan import/routing tidak mengubah layar `WhatsAppOtpScreen`.
- Compare PR terhadap base menunjukkan hanya 8 file: 5 file UI/navigation dan 3 dokumen. Tidak ada file provider/repository OTP, endpoint, API, Worker, D1, atau APK Member dalam diff.
- Pemeriksaan ini statis saja; belum membuktikan kompilasi, permission enforcement server, atau runtime.

## Verifikasi build recipe upstream (pemeriksaan lanjutan)

Dokumentasi recipe branch upstream berhasil dibaca langsung dari repository:

- `docs/BUILDING.md` menetapkan Android build pada host Linux, bukan macOS.
- Versi NDK yang dipatok recipe saat ini adalah **r27d / 27.3.13750724**; contoh perintah memakai Android SDK minimum 24 dan helper `tools/android_build.sh`.
- Output ABI yang diharapkan adalah `armeabi-v7a`, `arm64-v8a`, dan `x86_64`.
- `docs/TESTING.md` juga mengonfirmasi NDK r27d, JDK 17 dan Linux untuk pengujian Android. CI upstream memakai emulator x86_64 untuk curated test; physical-device smoke upstream hanya tersedia pada jalur rilis dan memakai perangkat Android arm64 melalui BrowserStack. Itu bukan bukti pengujian di Oppo Reno 5 milik pengguna.
- `docs/EMBEDDING.md` menetapkan `TMPDIR=getCacheDir()`, data persisten/device-bound di `getNoBackupFilesDir()`, dan HOME di direktori aplikasi yang sesuai. `getFilesDir()` tidak cocok untuk session device-bound karena dapat ikut auto-backup.
- FAQ upstream menyatakan hanya satu instance Node yang didukung dalam satu proses. Ini mendukung keputusan satu runtime Node per proses Android; jangan membuat beberapa instance atau restart runtime di proses yang sama.
- Recipe build Android memakai NDK r27d. Dokumentasi lama yang menyebut NDK r24 berasal dari project nodejs-mobile generasi sebelumnya dan **tidak boleh dipakai** untuk menetapkan toolchain rilis ini.

Rujukan upstream yang dibaca:
- `https://github.com/fogtape/nodejs-mobile/blob/recipe/docs/BUILDING.md`
- `https://github.com/fogtape/nodejs-mobile/blob/recipe/docs/TESTING.md`
- `https://github.com/fogtape/nodejs-mobile/blob/recipe/docs/EMBEDDING.md`
- `https://github.com/fogtape/nodejs-mobile/blob/recipe/docs/FAQ.md`

Catatan: ini menetapkan versi NDK recipe upstream, bukan berarti konfigurasi JNI NcPulsa sudah dibuat atau diuji. ZIP runtime tetap belum diunduh dan belum diverifikasi hash-nya.

## Blocker yang wajib ditutup sebelum implementasi JNI

1. Dapatkan full archive upstream `nodejs-mobile-android-24.22.1-0.zip` melalui jalur unduh yang benar-benar mengembalikan bytes.
2. Cocokkan hash hasil unduhan dengan GitHub asset digest dan isi file upstream `SHA256SUMS`; catat hasil independen.
3. Periksa struktur ZIP, ABI `arm64-v8a`, `libnode.so`, header `node.h`/V8, dan seluruh file pendukung.
4. Baca recipe/build workflow untuk menentukan NDK/CMake yang benar-benar dipakai menghasilkan rilis tersebut; jangan menebak dari dokumentasi versi lama.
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
