## 2026-12-23 — penyegaran dashboard Admin mengikuti gaya APK Member

- Header Ringkasan diganti dengan sapaan admin, identitas NcPulsa, tombol notifikasi riwayat login, dan tombol muat ulang.
- Kartu saldo Digiflazz tetap memakai data provider dan aksi refresh yang sudah ada.
- Lengkungan header teal dibuat lebih landai dan simetris, dengan titik tengah tepat di bawah bagian tengah kartu saldo.
- Judul Menu Utama memakai teks gelap dan aksen teal; kartu menu diperbesar dengan ikon yang lebih jelas.
- Seluruh daftar menu, izin akses, navigasi, ringkasan bisnis, aktivitas, API, dan bottom navigation dipertahankan.
- Perubahan berada di branch fitur; belum build, belum menjalankan test, dan belum membuat APK.

## 2026-12-22 — aturan versi unik untuk setiap build APK

- Baseline Gradle dinaikkan dari `0.1.0-design (1)` menjadi `0.1.1-design (2)`.
- Workflow `workflow_dispatch` kini membuat `versionName` dan `versionCode` berbeda untuk setiap run serta rerun attempt; versi diinjeksi ke Gradle dan nama artifact.
- Build tetap manual; tidak ada workflow yang dijalankan dan tidak ada APK yang dibuat.
- Aturan versi dan prosedur build diperjelas pada `docs/VERSIONING-AND-UPDATE-RULES.md`.

## 2026-12-22 — validasi identitas dan pipeline test-first

- Parser login dan endpoint profil admin sekarang mensyaratkan ID serta username non-kosong sebelum identitas diterima.
- Notifikasi native memiliki aksi ketuk untuk membuka aplikasi; isi tetap generik.
- Manifest menolak cleartext HTTP.
- Workflow manual menjalankan `testDebugUnitTest` sebelum `assembleDebug`, dan tetap tidak terpicu otomatis.
- README dan checklist build diperbarui sesuai jalur workflow manual.
- Workflow belum dijalankan; tidak ada APK atau hasil compile yang diklaim.

## 2026-12-22 — hardening API, identitas, dan notifikasi

- Pesan error HTTP yang ditampilkan aplikasi kini dipetakan ke pesan aman berdasarkan status; body error mentah dari server tidak ditampilkan.
- Login dan pemulihan sesi meneruskan pembatalan coroutine dengan benar.
- Parser identitas menolak respons tanpa ID dan username admin.
- Token FCM divalidasi sebelum disimpan ke penyimpanan lokal.
- Notifikasi membuka aplikasi ketika diketuk dan tetap memakai isi generik tanpa data transaksi/identitas.
- Manifest secara eksplisit menonaktifkan cleartext HTTP.
- Tidak ada build, uji perangkat, panggilan API produksi, atau perubahan backend.

## 2026-12-22 — pengujian unit dasar

- Menambahkan JUnit 4.13.2 sebagai dependency pengujian lokal.
- Menambahkan pengujian untuk masking email/nomor telepon serta aturan visibilitas menu berdasarkan permission dan role Super Admin.
- Test source sudah ditambahkan, tetapi belum dijalankan karena build/test masih menunggu persetujuan eksplisit.
- Tidak mengubah API, backend, Worker, database, atau aplikasi produksi.

## 2026-12-22 — validasi respons login sebelum simpan sesi

- Memastikan body respons login berhasil diparse sebagai identitas admin sebelum cookie sesi disimpan ke Android Keystore.
- Respons login yang malformed tidak lagi meninggalkan cookie lokal yang tidak dapat dipakai.
- Pemeriksaan source saja; tidak ada login ke API produksi, build, atau uji perangkat.

## 2026-12-22 — persiapan jalur build manual

- Workflow APK tetap manual melalui `workflow_dispatch`; tidak berjalan otomatis saat push atau pembaruan PR.
- Menambahkan setup Android SDK serta instalasi platform/build-tools 35 secara eksplisit sebelum Gradle 8.9 menjalankan build.
- Workflow tidak dijalankan. Build APK dan uji perangkat tetap menunggu persetujuan pengguna.
- Gradle Wrapper belum tersedia untuk jalur build lokal; status dan langkah lanjut dicatat di `docs/BUILD-READINESS.md`.

## 2026-12-22 — penguatan logout dan registrasi FCM

- Memperbaiki request logout agar membawa cookie sesi admin; sebelumnya request dikirim tanpa autentikasi sehingga server tidak dapat mengaitkannya dengan sesi yang sedang aktif.
- Pembersihan token FCM lokal dipindahkan ke blok `finally`, sehingga tetap dilakukan walaupun proses logout mengalami kegagalan.
- Registrasi token FCM tetap best-effort, tetapi sekarang meneruskan `CancellationException` agar pembatalan coroutine tidak tertelan.
- Tidak ada pemanggilan API produksi, perubahan backend/Worker/D1, atau build APK pada pemeriksaan ini.

## 2026-12-22 — audit batas Testing Live

- Memastikan layar Testing Live hanya memanggil endpoint options dan preview.
- Endpoint submit yang memotong saldo dan membuat transaksi tidak dipanggil atau dihubungkan ke UI APK.
- Menambahkan batasan tersebut ke dokumentasi arsitektur.

## 2026-12-22 — transparansi efek samping endpoint

- Menjelaskan pada layar Deposit bahwa backend otomatis mengubah deposit kedaluwarsa menjadi expired saat daftar dimuat.
- Mengubah keterangan Google Drive agar jelas bahwa pemeriksaan status menghubungi Google.
- Mendokumentasikan bahwa pemeriksaan Drive dapat memperbarui refresh token terenkripsi ketika token diperbarui oleh Google.
- Audit dilakukan melalui source code; tidak ada pemanggilan API produksi.


## 2026-12-22 — layar status operasional

- Menyambungkan menu Setelan Chat ke status konfigurasi AI Live Chat (read-only).
- Menyambungkan Keamanan Identitas ke status kunci HMAC tanpa mengambil nilai rahasia.
- Menyambungkan Akun Demo Play Store ke pemeriksaan akun demo; email dan telepon disamarkan.
- Tidak menambahkan aksi ubah konfigurasi, tes AI, buat akun, atau reset kata sandi.

## 2026-12-22 — privasi pratinjau notifikasi

- Notifikasi yang dirender oleh callback aplikasi menggunakan teks generik per kategori, bukan title/body dari payload server.
- Notifikasi ditandai private untuk pratinjau layar kunci.
- Mendokumentasikan batasan FCM notification payload otomatis saat aplikasi background; server perlu memastikan payload generik atau memakai data-only.
- Tidak mengubah backend atau layanan produksi.

## 2026-12-22 — penguatan penyimpanan sesi

- Validasi format dan panjang cookie sesi bertanda tangan sebelum disimpan ke Android Keystore.
- Hapus token FCM lokal setelah proses logout perangkat.
- Dokumentasikan keterbatasan pencabutan sesi stateless di backend; tidak ada perubahan backend.
- Build APK, kompilasi, pengujian perangkat, dan workflow Actions tidak dijalankan.

## 2026-12-22 — kontrol menu berdasarkan hak akses server

- Memperluas model identitas admin agar menyimpan permission yang dikembalikan oleh GET /api/auth/me.
- Setelah login, aplikasi mengambil profil autentikasi terbaru untuk mendapatkan permission aktual dari server.
- Menu samping, navigasi bawah, dan pintasan dashboard hanya menampilkan tujuan yang diizinkan oleh role/permission.
- Menu pengaturan sensitif yang belum memiliki pemetaan permission terverifikasi dibatasi ke Super Admin pada UI; otorisasi server tetap menjadi kontrol utama.
- Mencatat keterbatasan sesi: endpoint logout saat ini hanya menghapus cookie di respons; belum ada pencabutan sesi admin individual di server.
- Tidak mengubah backend, Worker, D1, APK Member, Admin Panel produksi, atau konfigurasi Cloudflare. Build APK dan workflow Actions tidak dijalankan.

## 2026-12-22 — Deposit read-only dan Live Chat teks

- Menambahkan layar Deposit native yang mengambil data dari GET /api/deposits.
- Menambahkan ringkasan status, filter, pencarian halaman, pagination, nominal, waktu WIB, catatan, dan indikator bukti tersedia.
- Deposit masih baca-saja; tidak ada persetujuan/penolakan, perubahan saldo, atau pembukaan bukti transfer.
- Menegaskan Live Chat hanya teks; menghapus pemetaan metadata lampiran dan indikator lampiran dari model/tampilan.
- Tidak mengubah Worker, D1, Admin Panel produksi, APK Member, atau konfigurasi penyimpanan. Tidak menjalankan build APK.

## [0.1.0-design] - 2026-12-22 — ruang lingkup Live Chat teks saja

- Menetapkan Live Chat APK Admin sebagai percakapan teks saja.
- Menghapus pemetaan metadata lampiran dan indikator lampiran dari model serta tampilan.
- Tidak menambahkan upload, foto, unduhan, atau integrasi penyimpanan.
- Tidak mengubah backend, Worker, D1, Google Drive, R2, Admin Panel produksi, atau APK Member.

## [0.1.0-design] - 2026-12-22 — audit metadata lampiran Live Chat

- Mengonfirmasi endpoint riwayat admin mengirim field attachment_key, tetapi endpoint balasan admin yang diaudit hanya menerima teks.
- Model pesan APK kini memetakan attachment_key; bubble menampilkan indikator jika metadata lampiran tersedia tanpa membocorkan nilai key.
- Tidak membuat upload, URL unduhan, atau akses file karena kontrak endpoint dan otorisasi lampiran belum tersedia/terverifikasi.
- Menambahkan hasil audit ke docs/ARCHITECTURE.md.
- Tidak mengubah backend, Worker, D1, Google Drive, R2, Admin Panel produksi, atau APK Member. Tidak menjalankan build APK.

## [0.1.0-design] - 2026-12-22 — detail kontak Live Chat

- Menambahkan tombol informasi pada header percakapan untuk membuka detail kontak member.
- Dialog menampilkan nama, username, nomor HP, user ID, ID percakapan, subjek, dan status dari data tiket yang tersedia.
- Lampiran belum ditambahkan karena endpoint upload dan aturan penyimpanan belum diaudit; tidak ada upload file yang dilakukan.
- Pemeriksaan source statis dilakukan; build/kompilasi APK dan uji perangkat tetap belum dijalankan.
- Tidak mengubah backend produksi, Admin Panel, APK Member, Worker, D1, atau Cloudflare.

## [0.1.0-design] - 2026-12-22 — desain dan integrasi Live Chat bergaya WhatsApp Messenger

- Mengubah menu Chat dari pratinjau generik menjadi inbox percakapan native dengan avatar inisial, cuplikan pesan, waktu, status, pencarian, dan filter.
- Menambahkan ruang percakapan dengan bubble berbeda untuk pesan member dan admin, latar chat lembut, header kontak, dan kolom penulisan di bawah.
- Menghubungkan daftar dan riwayat pesan ke endpoint support yang sudah ada; tombol Kirim memakai endpoint reply yang sudah ada.
- Balasan dinonaktifkan pada chat resolved/closed mengikuti aturan server. Pesan hanya dikirim ketika admin menekan tombol Kirim.
- Tidak mengubah Worker, D1, APK Member, atau Admin Panel produksi. Tidak mengirim pesan selama implementasi.
- Tidak menjalankan build/compile APK atau workflow Actions; belum diuji pada perangkat.

## [0.1.0-design] - 2026-12-22 — integrasi transaksi read-only

- Menghubungkan menu Transaksi ke endpoint `GET /api/transactions` yang telah diaudit; query daftar dan total hanya SELECT.
- Menambahkan filter status server (semua, menunggu, sukses, gagal), pencarian lokal per halaman, paginasi berdasarkan total, dan status loading/error.
- Menampilkan detail transaksi dasar, nominal, profit, status, serial number, pesan provider, dan waktu WIB.
- Tidak menyediakan cek ulang Digiflazz, keputusan manual, perubahan status, atau tindakan finansial.
- Tidak menjalankan build/compile APK atau workflow Actions; belum diuji pada perangkat.
- Tidak mengubah Admin Panel produksi, APK Member, Worker, D1, atau Cloudflare.

## [0.1.0-design] - 2026-12-22 — integrasi daftar pengguna read-only

- Menghubungkan menu Pengguna ke `GET /api/users` dengan autentikasi sesi Admin.
- Menambahkan model dan repository pengguna terpisah, paginasi 50 akun per halaman, pencarian lokal pada halaman aktif, dan status pemuatan/error.
- Menampilkan data akun dasar, level, status, saldo, serta penanda akun demo; layar belum menyediakan perubahan data atau tindakan finansial.
- Endpoint daftar pengguna tidak menyediakan pencarian server-side maupun total hasil; pencarian dibatasi pada halaman yang sedang dimuat.
- Tidak menjalankan build/kompilasi APK atau workflow Actions; belum diuji pada perangkat.
- Tidak mengubah Admin Panel produksi, APK Member, Worker, D1, atau Cloudflare.

## [0.1.0-design] - 2026-12-22 — integrasi dashboard read-only

- Menghubungkan ringkasan dashboard ke endpoint admin terautentikasi `GET /api/dashboard` melalui `AdminDashboardRepository` dan model data terpisah.
- Menampilkan jumlah pengguna, transaksi hari ini, deposit pending (mengikuti filter expired dari API), dan keuntungan bersih hari ini.
- Menampilkan aktivitas admin terbaru dengan waktu zona `Asia/Jakarta` serta tombol muat ulang manual.
- Mempertahankan kartu saldo Digiflazz, tetapi menonaktifkan tombol refresh sampai endpoint saldo provider diaudit dan diintegrasikan.
- Tidak mengaktifkan transaksi atau aksi finansial. Modul lain masih berupa pratinjau.
- Tidak menjalankan kompilasi/build APK atau workflow Actions; belum diuji pada perangkat.
- Tidak mengubah Admin Panel produksi, APK Member, Worker, D1, atau Cloudflare.

## [0.1.0-design] - 2026-12-22 — integrasi sesi Admin dan registrasi token FCM
- Mengganti tombol pratinjau login menjadi login native melalui `/api/auth/login` dengan username/email dan password Admin.
- Menambahkan pemulihan sesi melalui `/api/auth/me` serta logout yang melepas token push sebelum membersihkan sesi.
- Menyimpan cookie sesi Admin terenkripsi AES-GCM menggunakan Android Keystore; tidak menyimpan cookie sebagai teks biasa dan tidak mencatat token/sesi ke log.
- Menambahkan API client modular berbasis OkHttp dan repository autentikasi/FCM berbasis coroutine.
- Mendaftarkan FCM token ke endpoint khusus Admin setelah login/pemulihan sesi dan saat token Firebase diperbarui. Kegagalan push tidak menggagalkan login.
- Menambahkan izin INTERNET dan memetakan kode event backend ke kanal notifikasi Android yang sesuai.
- Integrasi mengarah ke Worker produksi yang sudah ada, tetapi endpoint khusus Admin belum tersedia di Worker produksi sampai branch backend direview, migration diterapkan, dan deployment disetujui.
- Tidak menjalankan build/compile APK atau workflow Actions. Tidak mengubah APK Member maupun Admin Panel produksi.

## [0.1.0-design] - 2026-12-22 — audit integrasi FCM server
- Melakukan audit read-only source Worker untuk alur Firebase, registrasi token member, autentikasi admin, dan event deposit/chat.
- Menemukan bahwa registrasi token yang ada khusus member; APK Admin memerlukan tabel dan endpoint terpisah.
- Mencatat rancangan endpoint admin, helper pengiriman FCM, kontrol permission, dan pengujian pada `docs/FCM_SERVER_AUDIT.md`.
- Tidak mengubah source Worker, migration, D1, Cloudflare, atau konfigurasi produksi.
- Tidak menjalankan build APK maupun workflow Actions.

## [0.1.0-design] - 2026-12-22 — pengaturan izin dan preferensi notifikasi
- Menghubungkan ikon notifikasi pada top bar ke dialog pengaturan.
- Menambahkan permintaan izin runtime `POST_NOTIFICATIONS` untuk Android 13+.
- Menambahkan pintasan ke pengaturan notifikasi Android untuk mengelola kanal dan prioritas.
- Menampilkan kategori deposit, transaksi, chat, verifikasi identitas, dan keamanan.
- Tidak menambahkan koneksi API/server dan tidak membuat notifikasi operasional palsu.
- Build/compile APK tidak dijalankan; kompilasi dan uji perangkat belum diverifikasi.
- Tidak mengubah Admin Panel produksi, APK Member, Worker, D1, atau Cloudflare.

## [0.1.0-design] - 2026-12-22 — fondasi Firebase Cloud Messaging
- Menambahkan Google Services Gradle plugin (Kotlin DSL) dan Firebase BoM sesuai panduan Firebase proyek.
- Menambahkan Firebase Messaging SDK dan konfigurasi Android untuk paket `id.ncpulsa.admin`.
- Menambahkan penerima FCM, penyimpanan token perangkat di private app storage (tanpa log/upload), dan kanal notifikasi terpisah untuk deposit, transaksi, chat, verifikasi identitas, keamanan, serta notifikasi umum.
- Menambahkan deklarasi izin notifikasi Android 13+; permintaan izin runtime dan pengaturan preferensi masih perlu dibuat.
- Token FCM tidak dikirim ke API dan tidak dicatat ke log. Integrasi server menunggu audit read-only dan persetujuan eksplisit.
- Tidak mengubah Admin Panel produksi, APK Member, Worker, D1, atau konfigurasi Cloudflare. Build/compile APK tidak dijalankan.

## [0.1.0-design] - 2026-12-22 — pengelompokan source berdasarkan fitur

- Memindahkan orkestrasi modul ke `features/modules/`, konten modul ke `features/modules/content/`, detail ke `features/modules/detail/`, serta formulir konfigurasi ke `features/configuration/`.
- Memindahkan komponen presentasi bersama ke `ui/components/`.
- Package Kotlin tetap `id.ncpulsa.admin`, sehingga pemindahan direktori tidak mengubah nama package atau kontrak composable.
- Dokumentasi arsitektur diperbarui. Tidak mengubah isi fitur, navigasi, API, atau perilaku server.
- Pemeriksaan kompilasi/build APK belum dilakukan; belum ada pengujian perangkat.
- Tidak mengubah Admin Panel produksi, APK Member, Worker, D1, atau konfigurasi Cloudflare.

## [0.1.0-design] - 2026-12-22 — pemecahan komponen dashboard

- Memecah dashboard menjadi file terpisah untuk header, kartu ringkasan, saldo Digiflazz, akses cepat, dan aktivitas terbaru.
- Menjadikan `DashboardScreen.kt` sebagai pengatur susunan komponen saja agar lebih mudah dibaca dan dirawat.
- Tampilan, teks placeholder, dan navigasi lokal dipertahankan; tidak menambahkan koneksi API atau aksi server.
- Pemeriksaan kompilasi/build APK belum dilakukan sesuai batasan; tidak mengklaim lolos build.
- Tidak mengubah Admin Panel produksi, APK Member, Worker, D1, atau konfigurasi Cloudflare.

## [0.1.0-design] - 2026-12-22 — aturan kontribusi dan struktur modular

- Menambahkan `docs/CONTRIBUTING.md` sebagai pedoman wajib pemisahan file, struktur direktori, keamanan, pemeriksaan, build, merge, dan batas produksi.
- Menegaskan bahwa tidak ada batas jumlah file; pemisahan mengikuti tanggung jawab agar kode tidak menumpuk.
- Pemeriksaan tekstual terakhir mencakup 14 file Kotlin: package sesuai dan blok kurawal seimbang; tidak ada kandidat import tidak terpakai selain operator delegated state yang memang digunakan.
- Build/kompilasi dan uji perangkat belum dijalankan.
- Tidak mengubah Admin Panel produksi, APK Member, Worker, D1, atau konfigurasi Cloudflare.

## [0.1.0-design] - 2026-12-22 — pemisahan entry point, state, login, dan navigasi

- Menyederhanakan `MainActivity.kt` menjadi entry point Android saja.
- Memindahkan root composable dan tema ke `appstate/NcPulsaAdminApp.kt`.
- Memisahkan state pratinjau lokal ke `appstate/AdminAppState.kt`.
- Memindahkan login pratinjau ke `ui/login/LoginPreviewScreen.kt`.
- Memisahkan shell navigasi dan menu sheet ke `ui/navigation/AdminShell.kt` serta definisi grup menu ke `navigation/AdminMenuGroups.kt`.
- Memindahkan token warna bersama ke `ui/theme/DesignColors.kt`.
- Tidak mengubah fitur atau integrasi server; login masih pratinjau lokal.
- Pemeriksaan struktur source saja; build APK dan kompilasi belum dijalankan.
- Admin Panel produksi, APK Member, Worker, D1, dan konfigurasi Cloudflare tidak disentuh.

## [0.1.0-design] - 2026-12-22 — pemecahan file modul menjadi tanggung jawab kecil

- Menghapus file monolitik `ModuleScreens.kt` setelah memindahkan seluruh fungsi ke file khusus: `ModulePreviewScreen.kt`, `ConfigurationFormPreview.kt`, `ModuleDetailPreviewScreen.kt`, `ModuleSummaryStrip.kt`, `ModuleSpecificContent.kt`, dan `PreviewComponents.kt`.
- Memisahkan orkestrasi layar, formulir, detail, ringkasan, konten spesifik, serta komponen presentasi bersama.
- Mengatur visibilitas composable lintas-file secara eksplisit agar referensi antarlayar tetap dapat digunakan.
- Tidak menambahkan dependency baru dan tidak mengubah alur API/server.
- Pemeriksaan dilakukan pada struktur source dan referensi; kompilasi/build APK belum dijalankan.
- Admin Panel produksi, APK Member, Worker, D1, dan konfigurasi Cloudflare tidak diubah.

## [0.1.0-design] - 2026-12-22 — refactor struktur source agar mudah dirawat

- Memisahkan entry point, state aplikasi, shell, dan navigasi ke `MainActivity.kt`.
- Memindahkan dashboard dan komponen dashboard ke `DashboardScreen.kt`.
- Memindahkan layar modul, detail, formulir konfigurasi, dan komponen preview modul ke `ModuleScreens.kt`.
- Menambahkan `docs/ARCHITECTURE.md` sebagai peta file dan aturan pemisahan tanggung jawab, integrasi API, keamanan rahasia, serta kualitas perubahan.
- Semua layar tetap dalam package yang sama agar perpindahan file tidak mengubah alur navigasi atau kontrak UI.
- Tidak ada perubahan API, database, deployment, atau aksi operasional.
- Build APK tidak dijalankan; kompilasi dan pengujian perangkat belum diverifikasi.

## [0.1.0-design] - 2026-12-22 — formulir konfigurasi pratinjau lokal

- Menambahkan formulir lokal untuk Provider, WhatsApp OTP, WhatsApp CS, Email SMTP, Google Drive, Setelan Chat, Rekening Bank, Wallet, Keamanan Identitas, dan Akun Demo Play Store.
- Field dapat diedit untuk meninjau tata letak; token dan password memakai tampilan tersamarkan.
- Tombol tinjau hanya membuka dialog penjelasan. Tidak ada penyimpanan lokal permanen, request API, pengiriman pesan, atau perubahan konfigurasi server.
- Tidak menggunakan kredensial atau data operasional nyata.
- Build APK tidak dijalankan; kompilasi dan pengujian perangkat belum diverifikasi.
- Admin Panel produksi, APK Member, Worker, D1, dan konfigurasi Cloudflare tidak diubah.

# Changelog NcPulsa Admin APK

Semua waktu menggunakan WIB (Asia/Jakarta). Versi dan status harus sesuai hasil build yang benar-benar diverifikasi.

## [0.1.0-design] - 2026-12-22

- Status: **Dalam tahap desain**; belum menjadi rilis APK.
- versionCode: `1` tetap dipertahankan karena belum ada APK baru yang dibagikan.
- Acuan visual: konsep NcPulsa Admin Console teal-putih yang disetujui pengguna.
- Penyempurnaan login: tombol diberi label pratinjau agar tidak disalahartikan sebagai autentikasi server.
- Penyempurnaan dashboard: header sambutan teal, ringkasan bisnis, saldo Digiflazz dengan tombol refresh, akses cepat, dan aktivitas terbaru.
- Penyempurnaan modul: halaman pratinjau memiliki judul, deskripsi, kolom pencarian, filter status, dan area daftar kosong yang menandai data belum terhubung.
- Batasan: login, data dashboard, refresh saldo, pencarian, filter, dan seluruh aksi masih sebatas desain/prototipe; belum terhubung ke API.
- Pengujian: tidak menjalankan build APK sesuai instruksi penghematan limit. Pemeriksaan tampilan melalui kode saja; belum diuji di perangkat.

## [0.1.0-design] - 2026-12-22 — navigasi akses cepat lokal

- Tombol akses cepat Dashboard kini membuka modul Pengguna, Deposit, dan Chat di dalam aplikasi.
- Tautan “Lihat semua” pada Aktivitas Terbaru membuka Audit Log.
- Navigasi ini hanya berpindah layar lokal; tidak mengambil data, mengirim transaksi, atau mengubah server.
- Pengujian kompilasi/perangkat belum dilakukan; build APK tetap tidak dijalankan.
- Admin Panel produksi, APK Member, Worker, D1, dan konfigurasi Cloudflare tidak diubah.

## [0.1.0-design] - 2026-12-22 — halaman detail pratinjau lokal

- Menambahkan tombol “Lihat contoh detail” pada modul Pengguna, Verifikasi Identitas, Chat, Transaksi, Deposit, Produk, Kategori, Harga, Promo, Manajemen Admin, dan Permintaan Hapus Akun.
- Menambahkan halaman detail lokal dengan tombol kembali dan informasi contoh yang disamarkan sesuai jenis modul.
- Semua nilai tetap placeholder; tidak ada data nyata yang diambil dan tidak ada aksi persetujuan, pengiriman, perubahan, atau penghapusan yang dijalankan.
- Build APK dan pengujian perangkat tidak dijalankan; kompilasi belum diverifikasi.
- Admin Panel produksi, APK Member, Worker, D1, dan konfigurasi Cloudflare tidak diubah.

## Aturan pencatatan update berikutnya

Tambahkan entri baru di atas entri lama. Jangan mengubah atau menghapus riwayat rilis sebelumnya. Catat versi, versionCode, tanggal WIB, commit, perubahan, cakupan uji, hasil build, dan risiko.

## [0.1.0-design] - 2026-12-22 — lanjutan spesifikasi modul

- Menambahkan `docs/MODULE-SCREEN-SPEC.md` sebagai rancangan layar untuk seluruh kelompok fitur Admin: pengguna, verifikasi identitas, komisi, chat, produk, transaksi, deposit, keuangan, promo, audit, provider, pengaturan, admin, dan permintaan hapus akun.
- Menegaskan batas isolasi: Admin Panel produksi, APK Member, Worker, D1, dan konfigurasi Cloudflare tidak diubah.
- Menetapkan aturan UI untuk status, konfirmasi aksi berisiko, masking data sensitif, pagination 10 data, waktu WIB, serta tidak ada auto-refresh.
- Dokumen KTP/selfie tetap melalui Google Drive; tidak dipindahkan ke R2.
- Tidak menjalankan build APK dan tidak melakukan deployment.
## [0.1.0-design] - 2026-12-22 — spesifikasi interaksi dan komponen

- Menambahkan `docs/INTERACTION-AND-COMPONENT-SPEC.md` berisi pola komponen bersama dan rincian interaksi untuk seluruh modul.
- Merinci desain Pengguna, Verifikasi Identitas, Deposit, Live Chat, Produk/Harga, Transaksi/Testing Live, Rekening/Wallet, Provider, komunikasi, Admin, Audit Log, Hapus Akun, Promo, Laporan, dan Akun Demo.
- Menegaskan bahwa navigasi pratinjau boleh berfungsi lokal, tetapi tidak boleh ada notifikasi sukses palsu, data operasional rekaan, atau aksi tulis yang tampak aktif tanpa API.
- Integrasi harus dimulai dengan audit API read-only dan integrasi baca; aksi tulis menunggu persetujuan eksplisit.
- Tidak mengubah Admin Panel produksi, APK Member, Worker, D1, maupun konfigurasi Cloudflare. Tidak menjalankan build APK.
## [0.1.0-design] - 2026-12-22 — layar pratinjau per modul

- Memperbarui `MainActivity.kt` agar layar modul memiliki konten pratinjau khusus, bukan satu kartu kosong generik.
- Menambahkan rancangan informasi dan ringkasan untuk Pengguna, Verifikasi Identitas, Komisi, Chat, Deposit, Transaksi, katalog, provider, pengaturan komunikasi, rekening/wallet, laporan, audit, admin, promo, dan permintaan hapus akun.
- Menambahkan pratinjau bubble chat anggota/admin/AI dengan pembedaan visual; rincian status chat dan deposit expired; masking data sensitif; serta penjelasan penggunaan Google Drive untuk dokumen identitas.
- Aksi persetujuan, penolakan, uji provider, penghapusan, dan perubahan konfigurasi tetap nonaktif karena belum terhubung ke API.
- Tidak menjalankan build APK; perubahan belum diverifikasi melalui kompilasi atau perangkat.
- Tidak mengubah Admin Panel produksi, APK Member, Worker, D1, atau konfigurasi Cloudflare.


### Refactor konten modul berdasarkan domain
- Memecah konten pratinjau modul menjadi file Pengguna/Identitas, Deposit/Transaksi, Chat, Provider/Pengaturan, dan Keamanan/Admin.
- Menjadikan `ModuleSpecificContent.kt` sebagai dispatcher ringkas.
- Mempertahankan seluruh teks dan kontrol pratinjau yang ada; belum menambahkan koneksi API atau aksi server.
- Menambahkan import `Composable` secara eksplisit pada file hasil pemisahan.
- Tidak menjalankan kompilasi atau build APK.


## 2026-12-22 — Verifikasi Identitas read-only

- Menambahkan daftar pengajuan verifikasi identitas dengan filter status.
- Membatasi tampilan ke data ringkas; NIK lengkap dan nama KTP hasil dekripsi tidak dimasukkan ke model UI.
- Belum mengaktifkan akses dokumen atau keputusan persetujuan/penolakan.
- Tidak mengubah backend, database, Google Drive, R2, Admin Panel produksi, atau APK Member.


## 2026-12-22 — Wallet dan Komisi read-only

- Menambahkan daftar wallet anggota dengan pencarian server dan pagination.
- Menambahkan ringkasan dan tampilan riwayat komisi, penukaran, jaringan referral, serta nominal per level.
- Tidak menambahkan tindakan penyesuaian saldo, perubahan nominal komisi, atau pembayaran/penukaran.
- Tidak mengubah Worker, D1, Admin Panel produksi, APK Member, atau penyimpanan identitas.
- Belum menjalankan build APK atau kompilasi Kotlin.


## 2026-12-22 — Laporan dan Audit Log read-only

- Menambahkan filter rentang tanggal untuk ringkasan transaksi, deposit, komisi, pengguna per level, dan produk terlaris.
- Menambahkan daftar aktivitas audit admin terbaru.
- Kolom IP dan detail mentah audit tidak ditampilkan.
- Tidak mengubah Worker, D1, Admin Panel produksi, APK Member, atau file identitas.
- Belum menjalankan build APK atau kompilasi Kotlin.


## 2026-12-22 — Produk, Kategori, dan Harga read-only

- Menambahkan daftar produk dengan harga efektif, margin, SKU, provider, ketersediaan, dan penanda verifikasi identitas.
- Menambahkan daftar kategori dengan status, slug, ikon, dan urutan.
- Menambahkan tampilan aturan markup harga berdasarkan scope.
- Semua layar hanya membaca API; tidak ada aksi tambah, edit, hapus, atau perubahan harga.
- Tidak mengubah Worker, D1, Admin Panel produksi, APK Member, atau penyimpanan dokumen identitas.
- Belum menjalankan build APK atau kompilasi Kotlin.


## 2026-12-22 — Status Provider Digiflazz read-only

- Menambahkan status koneksi Buyer API, pemeriksaan relay, gerbang Production, status webhook, dan riwayat permintaan.
- Menambahkan status kredensial API Katalog (tanpa membuka API Key) dan riwayat sinkronisasi.
- Tidak menampilkan response body mentah atau secret.
- Tidak menjalankan ping, cek saldo live, sinkronisasi katalog, perubahan kredensial, maupun toggle Production.
- Tidak mengubah Worker, D1, Admin Panel produksi, atau APK Member.
- Build/compile belum dijalankan.


## 2026-12-22 — WhatsApp OTP, WhatsApp CS, dan Email SMTP read-only

- Menambahkan daftar provider OTP multi-provider beserta prioritas failover dan indikator token tersimpan.
- Menambahkan status konfigurasi WhatsApp Gateway dan nomor Customer Service.
- Menambahkan status mail bridge serta informasi host, port, SSL, dan sumber konfigurasi SMTP.
- Tidak menampilkan token, secret, atau password SMTP.
- Tidak menjalankan tes kirim, scan QR, connect/disconnect, atau menyimpan perubahan konfigurasi.
- Tidak mengubah backend Worker, D1, Admin Panel produksi, atau APK Member.
- Build dan kompilasi belum dijalankan.


## 2026-12-22 — Google Drive, Manajemen Admin, dan Permintaan Hapus Akun

- Menambahkan layar status Google Drive dan koneksi akun tanpa menampilkan secret.
- Menegaskan dokumen verifikasi identitas tetap disimpan di Google Drive, bukan R2.
- Menambahkan daftar akun admin dan role secara baca-saja.
- Menambahkan daftar permintaan penghapusan akun dengan filter status serta ringkasan saldo wallet/komisi.
- Tidak membuat admin, mengubah role/status, memutus Drive, memutuskan permintaan, atau menghapus/menganonimkan akun.
- Tidak mengubah Worker, D1, Admin Panel produksi, maupun APK Member.
- Build dan kompilasi belum dijalankan.


## 2026-12-22 — Rekening Bank, Promo, dan Testing Live

- Menambahkan daftar rekening bank tujuan deposit secara baca-saja.
- Menambahkan riwayat broadcast push; label menjelaskan bahwa endpoint saat ini bukan pengelolaan voucher.
- Menambahkan pilihan member/produk dan kalkulasi preview untuk Testing Live.
- Menonaktifkan pengiriman transaksi Live di APK karena endpoint backend dapat memotong saldo member dan mengirim order Production.
- Tidak ada pengiriman promo, penghapusan riwayat, perubahan rekening, atau transaksi sungguhan.
- Build dan kompilasi belum dijalankan.

## 22 December 2026 — Privacy and navigation audit
- Added shared email/phone masking helpers and applied them to Wallet and Commission list displays.
- Confirmed Wallet search parameters and Commission response structure against the current backend source.
- Reviewed menu route coverage and permission mapping; no missing menu-to-permission entry was found.

## 22 December 2026 — Session recovery
- Added retry UI for temporary session restoration failures without discarding a potentially valid local session.
- Confirmed expired sessions are cleared on HTTP 401 and FCM token registration remains best-effort.
- Made local logout UI cleanup unconditional.

## 22 December 2026 — API and session hardening
- Added recovery for corrupted encrypted session storage and invalidated Android Keystore keys.
- Validated chat ticket IDs before API path construction.
- Masked phone numbers in chat contact details.
