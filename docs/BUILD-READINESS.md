# Pemeriksaan Kesiapan Build APK Admin

Tanggal pemeriksaan: 22 Desember 2026 (WIB)

## Ringkasan

Status: **belum siap dinyatakan build-ready**. Source dan konfigurasi aplikasi telah ditinjau secara statis, tetapi ada prasyarat proyek yang belum lengkap dan kompilasi belum diverifikasi.

## Sudah diperiksa

- Konfigurasi Gradle Kotlin DSL menggunakan Android Gradle Plugin 8.7.3 dan Kotlin 2.0.21.
- Target toolchain: JDK 17 dan Android SDK 35; `minSdk 24`, `targetSdk 35`.
- `google-services.json` valid sebagai JSON dan package Android yang terdaftar cocok dengan `id.ncpulsa.admin`. Nilai API key tidak disalin ke dokumentasi.
- Manifest memiliki izin internet/notifikasi dan deklarasi service FCM.
- API client memakai HTTPS, batas timeout, cookie sesi terenkripsi pada Android Keystore, dan menutup response HTTP.
- Logout mengirim cookie sesi; token FCM lokal dibersihkan melalui `finally`.
- Kegagalan registrasi FCM tidak memblokir login, dan pembatalan coroutine diteruskan.
- Notifikasi native memakai teks generik; payload notification otomatis dari Firebase saat background tetap harus dipastikan generik di sisi server.
- Live Chat teks saja; tidak ada upload atau lampiran.
- Testing Live memang memiliki endpoint submit Production nyata: setelah konfirmasi, server dapat memotong saldo member dan mengirim order ke Digiflazz. Fitur ini berisiko finansial dan wajib diuji hanya dengan izin, akun uji, serta nomor tujuan yang benar; jangan jalankan saat audit.
- Batas isolasi produksi dipertahankan.

## Penghalang sebelum build standar

1. Gradle Wrapper belum ada: `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.properties`, dan `gradle-wrapper.jar` belum tersedia. Ini menghalangi build lokal standar melalui wrapper, tetapi bukan penghalang workflow GitHub Actions saat ini karena workflow memasang Gradle 8.9 secara eksplisit. Wrapper resmi tetap diperlukan untuk build lokal yang reproducible.
2. Belum ada hasil compile/debug APK maupun unit test. Pemeriksaan source statis tidak dapat membuktikan bahwa semua Kotlin/Compose source berhasil dikompilasi.
3. Endpoint registrasi/pencabutan token FCM Admin dan pengiriman notifikasi operasional sudah disiapkan di Worker PR #128 dan mirror Ro0TN3T PR #258. Belum aktif di produksi karena PR belum digabungkan dan migration `0044_admin_push_tokens.sql` belum diterapkan ke D1. Pengujian end-to-end di perangkat tetap diperlukan.
4. Penghapusan permanen Live Chat kini memiliki pemeriksaan server-side `status === closed` pada Worker PR #128 dan mirror Ro0TN3T PR #258. Guard ini belum aktif di produksi karena PR belum digabungkan.
5. Sesi admin backend bersifat stateless dan logout server belum menyediakan pencabutan sesi individual. Penghapusan cookie lokal tidak membatalkan token yang sudah dicuri sebelum kedaluwarsa.

## Jalur build manual dan checklist

- Workflow `.github/workflows/build-admin-apk.yml` hanya menggunakan `workflow_dispatch` (manual), tidak berjalan otomatis saat push atau update PR.
- Workflow memasang JDK 17, Android SDK platform/build-tools 35, dan Gradle 8.9 secara eksplisit. Workflow menjalankan `testDebugUnitTest` sebelum `assembleDebug`. Workflow belum dijalankan.
- [ ] Lengkapi dan verifikasi Gradle Wrapper resmi jika build lokal melalui Android Studio/Termux diperlukan; workflow GitHub Actions dapat memakai Gradle 8.9 yang dipasang pada job.
- [ ] Setelah seluruh gate dan persetujuan build terpenuhi, jalankan workflow manual; jangan menganggap workflow selesai sebelum hasil job diperiksa.
- [ ] Pastikan workflow Admin APK lulus unit test dan kompilasi; workflow Android Member Build yang berjalan dari PR Worker bukan bukti compile/build untuk repo Admin APK.
- [ ] Perbaiki seluruh error compile tanpa menghapus atau menurunkan fitur.
- [x] Menambahkan unit test awal untuk formatter privasi dan permission policy.
- [ ] Jalankan unit test Admin APK; perluasan test session store/API error handling dan model parser masih diperlukan.
- [ ] Uji login, restore sesi, logout, navigasi permission, pagination, chat teks, dan tampilan pada perangkat Android.
- [ ] Uji APK pada Oppo Reno 5 dan Redmi 12 sebelum menyetujui rilis.
- [ ] Periksa ukuran APK, manifest final, permission, serta tidak ada secret server di artefak.
- [ ] Baru setelah hasil uji diterima, siapkan signing/release build dan versionCode/versionName final.

## Batas tindakan

Tidak ada build, workflow GitHub Actions, permintaan API produksi, perubahan backend/Worker/D1, deployment, atau merge PR dalam pemeriksaan ini. Jangan menganggap fitur FCM end-to-end aktif sebelum endpoint backend admin disediakan dan diuji melalui persetujuan terpisah.


## Live Chat status workflow (22 December 2026)

- APK Admin now exposes explicit transitions: Baru → Diproses → Selesai → Ditutup. Admin replies also move a new ticket to Diproses on the Worker, and the APK updates its selected-ticket state after the reply.
- Worker PR #128 and Ro0TN3T mirror PR #258 add authenticated, permission-protected `POST /api/support/tickets/:id/process` and `POST /api/support/tickets/:id/close` routes. Processing is allowed only from `new`; resolving is allowed only from `processing`; closing is allowed only from `resolved`. Each transition uses conditional SQL writes and audit events.
- Permanent deletion remains Super Admin only and is allowed only after status `closed`. The APK now hides the delete action from non-Super Admin accounts.
- These Worker changes remain in draft PRs and are not active in production. Do not expect the new APK status actions to work against production until the Worker PR is merged and deployed.


## API contract review (22 December 2026)

- Reviewed the Admin APK API client calls against the current Worker route declarations and mounted route groups. The identity verification endpoints are served by the mounted `/api/verification` router; bank accounts, Google Drive, WhatsApp, email, provider catalog, Digiflazz and account-deletion routes are mounted under their expected prefixes.
- Corrected the Admin APK Digiflazz balance request to use `GET /api/provider/digiflazz/balance`, matching the Worker route. The previous POST would have returned 404/405 against the current backend.
- Read-only list endpoints remain server-backed; no production API was called during this source review.
- This is a static contract review, not an integration test. A full API/device test still requires a built APK and a test environment.


## Native navigation and operational-screen review (22 December 2026)

- Compared every menu entry in `AdminMenuGroups` with `AdminScreenContent`: all declared menu items have an explicit native screen mapping. No declared menu entry falls through to the generic preview screen.
- Static inspection of core operational screens (admin management, identity verification, wallet, commissions, provider, product catalog, reports, audit log, account deletion, chat settings, WhatsApp OTP/CS, email, Google Drive, bank accounts and promotions) found no empty `onClick = {}` handlers or explicit TODO/NotImplemented placeholders in those files.
- This check does not prove compilation or successful server-side operations. Each workflow still requires integration and device testing after a build.


## Branch alignment (22 December 2026)

- Incorporated the two latest `main` commits into `feature/native-compose-ui-shell` using a non-force merge commit. The resulting branch is 0 commits behind `main` and GitHub reports the pull request merge state as `clean`.
- The manual workflow still generates a unique `versionCode` and `versionName` for each build attempt; that logic was preserved during branch alignment.
- The pull request remains draft and unmerged. This alignment does not certify Kotlin compilation, unit tests, device behavior, or backend integration.


## Koreksi dokumentasi build (22 Desember 2026)

- README sebelumnya menyebut Gradle Wrapper sebagai prasyarat mutlak sebelum build apa pun. Pernyataan itu dikoreksi: workflow GitHub Actions memasang Gradle 8.9 secara eksplisit sehingga tidak membutuhkan wrapper; wrapper tetap dibutuhkan untuk build lokal standar melalui `./gradlew`.
- Konfigurasi workflow telah dibaca ulang. Urutannya adalah JDK 17, Android SDK 35, Gradle 8.9, unit test, kemudian build debug APK dan upload artifact. Workflow masih manual dan belum dijalankan.
- Status tetap **belum build-ready** sampai compile/unit test lulus dan pengujian perangkat dilakukan. Tidak ada workflow yang dijalankan dalam pemeriksaan ini.

## Kebijakan versi setiap build (22 Desember 2026)

- Setiap workflow build menghasilkan versionCode dan versionName baru. versionCode bertambah setidaknya 1000 untuk setiap workflow run baru; setiap rerun attempt dalam run yang sama menaikkan satu angka. Workflow menyediakan 999 slot attempt per run dan menolak nomor attempt di luar rentang tersebut. versionName mencantumkan nomor run dan attempt.
- Workflow memeriksa nomor run terbaru melalui GitHub Actions API dan menolak rerun dari run lama apabila ada run yang lebih baru. Jika build perlu diulang setelah ada build lain, jalankan Run workflow baru; jangan rerun run lama.
- Versi dihasilkan sebelum unit test dan kompilasi, sehingga percobaan yang gagal tetap memakai nomor versi tersendiri. Jangan mengulang versi yang pernah dialokasikan.
- Local baseline versionCode/versionName hanya fallback; build resmi melalui workflow wajib menggunakan environment version yang dihasilkan oleh langkah tersebut.
