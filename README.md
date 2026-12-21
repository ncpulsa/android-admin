# NcPulsa Admin Android

Aplikasi Admin NcPulsa native Android yang terpisah dari Admin Panel web dan APK Member. Dibangun dengan Kotlin dan Jetpack Compose.

## Status saat ini

- Branch pengembangan: `feature/native-compose-ui-shell`.
- Package: `id.ncpulsa.admin`.
- Integrasi login/sesi Admin dan sejumlah modul baca-saja sudah ditulis melalui API client dan repository terpisah.
- Live Chat mendukung membaca dan membalas teks; tidak ada upload foto, file, atau lampiran.
- Modul yang berisiko finansial/administratif tetap dibatasi baca-saja atau preview sesuai audit; Testing Live tidak memanggil endpoint submit.
- Notifikasi native memakai kategori dan teks generik. Registrasi token FCM memerlukan endpoint admin pada backend yang belum diimplementasikan/diaktifkan.
- Tidak ada perubahan pada Admin Panel produksi, APK Member, Worker, D1, Google Drive, atau konfigurasi Cloudflare dalam repository aplikasi ini.

## Toolchain yang dituju

- JDK 17
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- Android SDK 35
- minSdk 24, targetSdk 35

## Build status

Source belum dinyatakan lolos kompilasi. Repository saat ini belum memiliki Gradle Wrapper (`gradlew`, `gradlew.bat`, dan `gradle/wrapper/gradle-wrapper.properties`/JAR). Wrapper harus dilengkapi sebelum build standar yang reproducible.

Jangan menjalankan build APK, workflow GitHub Actions, merge PR, atau deployment sampai pengguna memberi persetujuan eksplisit. Pemeriksaan statis dan review source tidak menggantikan compile/test.

## Batas keamanan dan produksi

- Jangan menambahkan kredensial server/service-account atau data identitas asli ke repository.
- Dokumen KTP/selfie tetap dikelola melalui Google Drive; jangan dipindahkan ke R2.
- Jangan mengubah backend, Worker, D1, Admin Panel produksi, atau APK Member sebagai bagian dari build aplikasi ini tanpa persetujuan terpisah.
- Pertahankan perubahan yang fokus dan additive; jangan menghapus fitur yang sudah disetujui.
