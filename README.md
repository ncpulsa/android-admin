# NcPulsa Admin Android

Aplikasi Admin NcPulsa native Android yang terpisah dari Admin Panel web dan APK Member. Dibangun dengan Kotlin dan Jetpack Compose.

## Status saat ini

- Branch pengembangan: `feature/native-compose-ui-shell`.
- Package: `id.ncpulsa.admin`.
- Aplikasi menggunakan API Admin NcPulsa melalui client/repository terpisah.
- Live Chat berbasis teks; tidak ada upload foto, file, atau lampiran.
- Fitur FCM native sudah memiliki integrasi sisi APK, tetapi registrasi token dan event push operasional memerlukan Worker PR #128 / mirror #258 serta migration D1 terkait. Belum aktif di produksi.
- Perubahan Worker untuk transisi status dan penghapusan Live Chat juga masih berada di PR terpisah; jangan menganggapnya aktif di backend produksi.
- KTP/selfie tetap dikelola melalui Google Drive; tidak ada migrasi ke R2.

## Toolchain

- JDK 17
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- Android SDK 35
- Gradle 8.9 pada workflow GitHub Actions
- minSdk 24, targetSdk 35

## Build status

Source belum dinyatakan lolos kompilasi atau pengujian perangkat. Workflow manual `.github/workflows/build-admin-apk.yml` memasang Gradle 8.9, menjalankan `testDebugUnitTest`, lalu `assembleDebug`. Workflow tersebut belum dijalankan.

Repository belum memiliki Gradle Wrapper. Hal ini berarti build lokal standar melalui `./gradlew` belum tersedia, tetapi bukan penghalang workflow GitHub Actions saat ini karena workflow memasang Gradle 8.9 secara eksplisit. Untuk build lokal yang reproducible, wrapper resmi masih perlu ditambahkan dan diverifikasi.

PR #1 masih draft dan belum digabungkan. Jangan menganggap review statis sebagai bukti compile, test, integrasi backend, atau kelayakan rilis.

## Batas keamanan dan produksi

- Jangan menambahkan kredensial server/service-account atau data identitas asli ke repository.
- Jangan menjalankan tindakan finansial Production saat build/test otomatis.
- Jangan mengubah backend, Worker, D1, Admin Panel produksi, atau APK Member sebagai bagian dari build aplikasi ini tanpa persetujuan terpisah.
- Pertahankan perubahan yang fokus dan additive; jangan menghapus atau menurunkan fitur yang sudah disetujui.
