
### Layar status operasional tambahan

- **Setelan Chat** membaca `GET /api/support/ai-settings` untuk menampilkan status konfigurasi AI, model, dan status aktif tanpa membaca atau menampilkan API key. APK tidak mengubah konfigurasi dan tidak menjalankan tes koneksi.
- **Keamanan Identitas** membaca `GET /api/identity-security/status`. Hanya status dan sumber penyimpanan yang ditampilkan; nilai HMAC tidak pernah diambil. Dokumen KTP/selfie tetap di Google Drive.
- **Akun Demo Play Store** membaca `GET /api/users/demo-account`. Email dan nomor telepon disamarkan di UI. Pembuatan atau perubahan kata sandi akun demo tidak dilakukan.
- Ketiga layar memakai permintaan baca-saja; tidak ada perubahan Worker, D1, atau konfigurasi produksi.

# Arsitektur Kode NcPulsa Admin Android

Dokumen ini menjadi aturan struktur kode agar pengembangan berikutnya mudah dirawat dan diperbarui.

## Prinsip utama

- Aplikasi ini adalah APK Admin native Kotlin + Jetpack Compose, bukan WebView.
- Repository dan branch kerja: `ncpulsa/android-admin` / `feature/native-compose-ui-shell`.
- Tidak mengubah Admin Panel produksi, APK Member, Worker, D1, atau konfigurasi Cloudflare.
- UI pratinjau tidak boleh berpura-pura mengambil data atau menyimpan perubahan.
- Integrasi API dimulai dengan audit read-only dan persetujuan eksplisit.
- Rahasia tidak boleh ditulis ke source code, log, changelog, atau contoh UI.
- Dokumen KTP/selfie tetap menggunakan Google Drive; tidak dipindahkan ke R2.

## Peta source saat ini

Semua file Kotlin tetap menggunakan package `id.ncpulsa.admin`; direktori mengelompokkan tanggung jawab agar source tidak menumpuk.

| File | Tanggung jawab |
| --- | --- |
| `MainActivity.kt` | Entry point Android saja; memanggil composable root. |
| `appstate/NcPulsaAdminApp.kt` | Root composable, tema, pemulihan sesi, dan pemilihan login atau shell Admin. |
| `appstate/AdminAppState.kt` | State navigasi menu lokal; tidak menyimpan sesi atau data bisnis. |
| `ui/theme/DesignColors.kt` | Token warna bersama aplikasi. |
| `data/auth/AdminSessionStore.kt` | Penyimpanan cookie sesi terenkripsi melalui Android Keystore AES-GCM. |
| `data/auth/AdminAuthRepository.kt` | Login, pemulihan sesi, logout, dan registrasi FCM. |
| `data/network/AdminApiClient.kt` | HTTP client untuk API NcPulsa, cookie admin, dashboard, dan token push. |
| `ui/login/AdminLoginScreen.kt` | Formulir login native ke endpoint autentikasi Admin. |
| `ui/navigation/AdminShell.kt` | Scaffold, top bar, bottom navigation, dan menu sheet. |
| `navigation/AdminMenuGroups.kt` | Definisi grup dan item menu navigasi. |
| `DashboardScreen.kt` | Orkestrasi susunan komponen dashboard. |
| `DashboardHeader.kt` | Header sambutan administrator. |
| `DashboardSummaryCards.kt` | Kartu ringkasan pengguna, transaksi, deposit, dan keuntungan. |
| `DashboardDigiflazzCard.kt` | Kartu saldo Digiflazz dan tombol refresh pratinjau. |
| `DashboardQuickActions.kt` | Akses cepat ke modul Pengguna, Deposit, dan Chat. |
| `DashboardActivityCard.kt` | Ringkasan aktivitas terbaru dan navigasi Audit Log. |
| `data/dashboard/AdminDashboardRepository.kt` | Memuat ringkasan dashboard dan aktivitas admin melalui endpoint terautentikasi. |\n| `data/dashboard/AdminDashboardData.kt` | Model respons dashboard dan aktivitas admin. |\n| `data/users/AdminUsersRepository.kt` | Mengambil daftar pengguna secara terpaginasikan dari API admin. |\n| `data/users/AdminUserData.kt` | Model data pengguna untuk tampilan admin. |
| `data/transactions/AdminTransactionsRepository.kt` | Mengambil transaksi read-only dengan filter status dan paginasi server. |
| `data/transactions/AdminTransactionData.kt` | Model data transaksi dan metadata halaman. |
| `features/transactions/TransactionsScreen.kt` | Daftar transaksi, filter status, pencarian halaman aktif, dan paginasi; tanpa tindakan perubahan. |
| `data/chat/AdminChatRepository.kt` | Membaca inbox/riwayat chat dan mengirim balasan melalui endpoint yang sudah ada setelah admin menekan Kirim. |
| `data/chat/AdminChatData.kt` | Model percakapan dan pesan Live Chat. |
| `features/chat/ChatScreen.kt` | Inbox dan ruang percakapan bergaya WhatsApp Messenger dengan bubble, filter, pencarian, dan composer. |\n| `features/users/UsersScreen.kt` | Daftar pengguna read-only, pencarian pada halaman aktif, dan navigasi halaman. |\n| `features/modules/ModulePreviewScreen.kt` | Orkestrasi layar modul, pencarian/filter lokal, dan navigasi ke detail/formulir. |
| `features/modules/content/ModuleSummaryStrip.kt` | Kartu ringkasan placeholder untuk tiap kelompok modul. |
| `features/modules/content/ModuleSpecificContent.kt` | Dispatcher ringan ke konten domain. |
| `features/modules/content/UserIdentityContent.kt` | Pratinjau Pengguna dan Verifikasi Identitas. |
| `features/modules/content/DepositTransactionContent.kt` | Pratinjau Deposit dan Transaksi. |
| `features/modules/content/ChatContent.kt` | Pratinjau Chat dan alur status percakapan. |
| `features/modules/content/ProviderSettingsContent.kt` | Pratinjau katalog, provider, WhatsApp, email, Drive, dan metode pembayaran. |
| `features/modules/content/SecurityAdminContent.kt` | Pratinjau laporan, audit, admin, penghapusan akun, identitas, promo, dan akun demo. |
| `features/modules/detail/ModuleDetailPreviewScreen.kt` | Tampilan detail contoh dengan nilai placeholder. |
| `features/configuration/ConfigurationFormPreview.kt` | Formulir konfigurasi lokal yang tidak menyimpan atau mengirim data. |
| `ui/components/PreviewComponents.kt` | Komponen presentasi bersama: section, record, hint, bubble chat, dan notice. |

## Aturan pemisahan berikutnya

1. Komponen UI umum lintas fitur ditempatkan di `ui/components/`; komponen preview lintas layar berada di `ui/components/PreviewComponents.kt`.
2. Domain modul dikelompokkan di `features/`; layar, konten, detail, dan konfigurasi dipisah berdasarkan tanggung jawab. Domain spesifik (`users`, `deposits`, `transactions`, `chat`, `providers`, `settings`, `security`) dapat dipecah lebih lanjut saat implementasi tiap fitur dimulai.
3. Model data tidak dicampur dengan composable layar.
4. Akses API nantinya ditempatkan pada lapisan `data/` (service, DTO, repository); composable tidak memanggil endpoint langsung.
5. State layar dikelola melalui ViewModel setelah integrasi nyata dimulai; jangan menambahkan dependency atau arsitektur setengah jadi hanya untuk preview.
6. Aksi sensitif harus memakai satu alur konfirmasi yang jelas, memeriksa izin, dan menampilkan hasil server yang sebenarnya.
7. Jangan menyalin kredensial, token, NIK, nomor rekening, atau dokumen identitas ke state persisten tanpa rancangan keamanan dan persetujuan.

## Aturan kualitas

- Nama file dan fungsi harus menggambarkan tanggung jawabnya.
- Hindari duplikasi komponen, warna, format waktu, dan aturan masking.
- Jangan membuat satu file raksasa; pecah berdasarkan fitur/tanggung jawab.
- Setiap perubahan harus memperbarui changelog dan dokumentasi bila kontrak/arsitektur berubah.
- Periksa perubahan source dan referensi fungsi setelah refactor.
- Build/compile dan uji perangkat baru dilakukan setelah pengguna memberi izin build.
- Jangan menaikkan versionCode atau versionName desain tanpa keputusan rilis yang disetujui.

## Status saat ini

Refactor memisahkan entry point Android, root app, state, login preview, shell navigasi, definisi menu, token warna, dashboard, lalu memecah layar modul menjadi file-file kecil berdasarkan satu tanggung jawab. `ModuleScreens.kt` yang sebelumnya menampung banyak layar telah dihapus setelah seluruh bagiannya dipindahkan. Ini adalah pemisahan struktur source; kompilasi belum diverifikasi karena build APK tidak dijalankan.


## Firebase Cloud Messaging (FCM)
- Firebase Android configuration is stored at `app/google-services.json` and matches application ID `id.ncpulsa.admin`.
- Google Services Gradle plugin and Firebase Messaging SDK use Kotlin DSL.
- `notifications/AdminNotificationChannels.kt` routes deposit, transaction, chat, identity-verification, security, and general events to separate Android channels.
- `notifications/NcPulsaMessagingService.kt` receives FCM messages and displays Android notifications.
- `notifications/FcmTokenStore.kt` stores the current device registration token in private app storage only; it is not logged or uploaded.
- `POST_NOTIFICATIONS` is declared; a user-facing runtime permission flow is still required for Android 13+.
- FCM token registration is implemented in the native client through the dedicated Admin endpoint after login/session restore; logout attempts to revoke the token.
- Never commit Firebase service-account private keys to this repository.


## Pengaturan notifikasi aplikasi
- Ikon notifikasi pada top bar membuka dialog pengaturan.
- Dialog meminta izin runtime `POST_NOTIFICATIONS` pada Android 13+.
- Dialog menyediakan pintasan ke halaman pengaturan notifikasi aplikasi Android agar pengguna dapat mengatur kanal dan prioritas.
- Kanal dibuat saat aplikasi mulai dan saat pengaturan dibuka.
- Notifikasi operasional tetap membutuhkan pesan FCM dari server; dialog ini tidak membuat data deposit, transaksi, atau chat sendiri.


## Audit integrasi FCM server
- Hasil audit source read-only dan rancangan API admin dicatat di `docs/FCM_SERVER_AUDIT.md`.
- Endpoint push token saat ini hanya tersedia untuk member dan tabelnya berelasi ke `users`; jangan digunakan oleh APK Admin.
- Admin menggunakan cookie sesi HttpOnly `np_session`; native client harus mempertahankan isolasi audience admin/member.
- Implementasi server memerlukan tabel token admin, route dengan autentikasi admin, helper pengiriman terpisah, dan persetujuan eksplisit sebelum perubahan backend/D1.


## Integrasi sesi Admin dan token FCM

- Login native menggunakan `POST /api/auth/login` dengan username/email dan password admin.
- Cookie `np_session` dari respons disimpan terenkripsi dengan AES-GCM dan Android Keystore; cookie tidak ditulis ke log atau penyimpanan teks biasa.
- Pemulihan sesi memakai `GET /api/auth/me`. Logout melepas token perangkat dari `DELETE /api/admin/push-token`, memanggil endpoint logout, lalu menghapus sesi lokal.
- Setelah login/pemulihan sesi, APK mengambil FCM registration token dan mendaftarkannya ke `POST /api/admin/push-token`. Refresh token dari Firebase juga memicu registrasi ulang bila sesi admin aktif.
- Kegagalan registrasi push tidak menggagalkan login. API client memakai endpoint Worker yang sudah ada; tidak membuat endpoint member baru.
- Header `Origin` dikirim sebagai domain Admin Panel resmi agar memenuhi pemeriksaan origin Worker.
- Channel Android dirutekan berdasarkan field `event` yang dikirim Worker: `deposit_pending`, `support_new_ticket`, `support_new_message`, `identity_verification_pending`, dan `admin_login_rate_limited`.
- Implementasi APK sudah ditulis di branch source, tetapi belum diuji kompilasi/perangkat. Backend branch notifikasi belum merge/deploy sehingga registrasi token belum aktif pada Worker produksi.
- Jangan menganggap push sudah aktif sampai backend branch direview, migration diterapkan, Worker dideploy, dan alur login/token diuji pada environment yang disetujui.


## Integrasi dashboard
- Dashboard menggunakan `GET /api/dashboard` melalui `AdminApiClient` dan `AdminDashboardRepository`.
- Kartu ringkasan membaca jumlah pengguna, transaksi hari ini, deposit pending (API mengecualikan deposit expired), dan keuntungan bersih hari ini.
- Aktivitas terbaru membaca `recent_activity` dan menampilkan waktu dalam zona `Asia/Jakarta`.
- Tombol muat ulang memanggil endpoint dashboard kembali; data tidak diperbarui otomatis.
- Kartu saldo Digiflazz tetap ditampilkan, tetapi tombol refresh dinonaktifkan sampai endpoint saldo provider diaudit dan diintegrasikan.
- Modul selain dashboard masih berupa pratinjau dan belum boleh dianggap terhubung ke API.


## Integrasi Live Chat bergaya Messenger

- Menu Chat memakai layar native Jetpack Compose dengan inbox percakapan dan tampilan detail dua tahap.
- Inbox menampilkan avatar inisial, nama member, cuplikan pesan terakhir, waktu WIB, status percakapan, pencarian, dan filter Baru/Diproses/Selesai/Ditutup.
- Header percakapan menyediakan dialog detail kontak berisi nama, username, nomor HP, user ID, ID percakapan, subjek, dan status; dialog hanya menampilkan data yang sudah dikirim API.
- Lampiran gambar/file belum diaktifkan. Integrasi lampiran menunggu audit endpoint upload dan aturan penyimpanan yang resmi; aplikasi tidak mengarang URL atau mengunggah file ke layanan lain.
- Riwayat pesan menggunakan gelembung masuk/keluar yang dibedakan warna dan posisi; composer berada di bagian bawah seperti aplikasi messenger.
- Daftar dan riwayat membaca `GET /api/support/tickets` serta `GET /api/support/tickets/:id/messages`; keduanya diaudit sebagai SELECT.
- Tombol kirim memanggil endpoint reply yang sudah tersedia. Server menolak balasan pada percakapan resolved/closed, lalu mengubah status percakapan aktif menjadi processing dan mengirim notifikasi kepada member.
- Tidak mengubah endpoint/backend atau database. Tidak ada pesan yang dikirim selama implementasi dan audit.

## Integrasi daftar transaksi

- Menu Transaksi menggunakan `GET /api/transactions?limit=50&offset=...` dengan sesi Admin dan permission `transactions.manage`.
- Endpoint yang diaudit menjalankan SELECT untuk daftar dan total transaksi; filter status yang didukung adalah pending, success, dan failed.
- Layar menampilkan pengguna, produk, tujuan, nominal jual, profit, status, serial number, pesan provider, dan waktu WIB.
- Pencarian lokal hanya berlaku pada halaman aktif. Paginasi mengikuti total hasil server.
- Integrasi ini read-only: tidak memanggil endpoint recheck atau decision, tidak mengubah status, dan tidak mengirim permintaan ke provider.
- Tidak ada pemanggilan API produksi saat audit atau implementasi.

## Integrasi daftar pengguna
- Menu Pengguna memakai `GET /api/users?limit=50&offset=...` dengan sesi admin dan permission `users.manage`.
- Repository memetakan hanya kolom yang diperlukan layar: identitas akun dasar, level, status, saldo, dan penanda akun demo.
- Pencarian dilakukan lokal pada halaman yang sudah dimuat karena endpoint daftar pengguna saat ini tidak menyediakan parameter pencarian maupun total hasil.
- Navigasi halaman menggunakan `limit` dan `offset` dari respons API; layar ini read-only dan tidak menjalankan perubahan akun/saldo.


## Audit lampiran Live Chat (22 Desember 2026)

- Endpoint riwayat admin GET /api/support/tickets/:id/messages mengembalikan kolom attachment_key bersama isi dan waktu pesan.
- Endpoint member untuk membaca riwayat juga memilih kolom attachment_key; ini membuktikan adanya metadata/kunci lampiran pada model pesan, bukan membuktikan tersedianya mekanisme upload atau pengambilan file.
- Endpoint balasan admin yang diaudit hanya menerima teks message (1–5000 karakter). Belum ditemukan endpoint upload lampiran atau endpoint untuk memperoleh URL unduhan/pratinjau yang aman.
- APK Admin hanya mendeteksi keberadaan attachment_key dan menampilkan indikator netral. Nilai key tidak ditampilkan, tidak diperlakukan sebagai URL, dan tidak dikirim ulang ke layanan penyimpanan.
- Fitur pilih gambar, upload, unduh, dan pratinjau tetap belum diaktifkan sampai kontrak endpoint, otorisasi file, batas ukuran/tipe, dan kebijakan penyimpanan diverifikasi.
- Tidak ada perubahan Worker, D1, Google Drive, R2, Admin Panel produksi, atau APK Member selama audit ini.


## Keputusan ruang lingkup Live Chat

Live Chat APK Admin NcPulsa ditetapkan sebagai fitur percakapan teks saja: admin membaca pesan dan membalas dengan teks. Tidak perlu tombol upload, kirim foto, pratinjau gambar, atau indikator lampiran. Field metadata lampiran pada API lama diabaikan oleh aplikasi.


## Batas fitur Live Chat

- Live Chat pada APK Admin NcPulsa menggunakan percakapan teks saja.
- Tidak menyediakan pemilihan foto, upload, unduh, atau pratinjau lampiran.
- Riwayat pesan dan balasan teks memakai endpoint support yang sudah tersedia.
- Tidak ada perubahan pada penyimpanan file atau backend untuk fitur chat.
 
## Modul Deposit APK Admin

- Menu Deposit menggunakan GET /api/deposits dengan filter status dan pagination yang tersedia pada Worker.
- Menampilkan ringkasan jumlah seluruh status, data anggota, nominal, waktu, masa berlaku, catatan admin, dan indikator ketersediaan bukti transfer.
- Tampilan bersifat baca-saja. Persetujuan/penolakan deposit dan pembukaan bukti belum diaktifkan di APK.
- Status pending yang kedaluwarsa ditandai oleh perilaku endpoint server yang sudah ada; ringkasan pending server juga memperhitungkan expiry.


## Modul Verifikasi Identitas APK Admin

- Daftar pengajuan memakai GET /api/verification/list dengan filter status.
- Daftar hanya memetakan nama akun, username, kontak, empat digit terakhir NIK, status OCR, waktu pengajuan, dan catatan pemeriksaan.
- Nilai NIK lengkap dan nama KTP hasil dekripsi sengaja tidak dipetakan ke model UI.
- Tidak ada tampilan dokumen, unduh file, persetujuan, atau penolakan pada tahap baca-saja ini.
- Dokumen identitas tetap dikelola melalui alur Google Drive yang sudah ada; tidak dipindahkan ke R2.


## Modul Wallet APK Admin

- Daftar saldo anggota memakai GET /api/wallets dengan parameter search, limit, dan offset.
- Tampilan memuat identitas akun, level, status, kontak, dan saldo.
- Modul bersifat baca-saja; POST /api/wallet/adjust dan endpoint ledger tidak dipanggil.
- Perubahan saldo tidak tersedia pada APK sampai ada audit alur otorisasi dan persetujuan terpisah.

## Modul Komisi APK Admin

- Data komisi memakai GET /api/commissions.
- Menampilkan ringkasan total, nominal disetujui/menunggu, riwayat komisi, penukaran yang tercatat, jaringan referral, dan nominal tetap per level.
- Modul tidak memanggil PUT /api/commissions/settings dan tidak memproses penukaran atau pembayaran.
- Kedua modul memerlukan izin wallet.manage dari server.


## Modul Laporan APK Admin

- Menggunakan GET /api/reports/summary dengan rentang tanggal YYYY-MM-DD.
- Menampilkan agregat transaksi, deposit, komisi, jumlah pengguna per level, dan produk terlaris.
- CSV export belum diaktifkan pada aplikasi; tidak ada unduhan otomatis.
- Modul baca-saja dan memerlukan izin reports.read.

## Modul Audit Log APK Admin

- Menggunakan GET /api/audit dengan batas 100 catatan terbaru.
- Menampilkan aksi, admin, entitas, ID entitas, dan waktu.
- IP dan kolom details sengaja tidak dipetakan ke model UI.
- Modul baca-saja dan memerlukan izin reports.read.


## Modul Produk, Kategori, dan Harga APK Admin

- Produk memakai GET /api/products dengan limit dan offset; daftar menampilkan harga modal, harga jual, harga efektif, margin, status provider, ketersediaan, dan persyaratan verifikasi identitas.
- Kategori memakai GET /api/categories dengan pagination.
- Aturan harga memakai GET /api/pricing/rules; tampilan hanya menunjukkan scope, target, jenis markup, dan nominal.
- Semua modul katalog baca-saja. Endpoint POST/PATCH/DELETE produk/kategori dan endpoint POST/PUT/DELETE pricing tidak dipanggil.
- Modul membutuhkan izin products.manage sesuai middleware server.
- Data daftar produk difilter secara lokal pada halaman yang sedang dimuat karena endpoint GET /api/products belum menyediakan parameter pencarian atau total count.


## Integrasi Provider Digiflazz (read-only)

- Layar Provider membaca GET /api/provider/digiflazz/status, /control, /credentials, /callback/status, dan /logs.
- Layar Katalog Provider membaca GET /api/provider/catalog/credentials dan /logs.
- Status provider menampilkan gerbang Production, kesiapan relay, konfigurasi webhook, dan metadata riwayat tanpa menampilkan secret maupun response body mentah.
- Tidak ada pemanggilan endpoint untuk menyimpan kredensial, mengubah gerbang Production, mengirim ping webhook, mengambil saldo live, atau sinkronisasi katalog.
- Sinkronisasi katalog secara backend dapat mengubah cost, harga jual otomatis, kategori, dan status provider. Aksi tersebut sengaja tidak tersedia pada APK tahap ini.


## Pengaturan WhatsApp OTP, WhatsApp CS, dan Email

- WhatsApp OTP membaca GET /api/whatsapp-otp/providers. API mengembalikan metadata provider dan konfigurasi template aman, bukan token terenkripsi. APK hanya menampilkan nama, tipe, endpoint, metode, status aktif, prioritas, dan indikator token tersimpan.
- WhatsApp Gateway membaca GET /api/whatsapp/config. Secret tidak pernah diminta atau ditampilkan.
- Nomor CS membaca GET /api/customer-service/number. Nomor CS terpisah dari provider OTP.
- Email membaca GET /api/email/status. SMTP memakai mail bridge hosting; SMTP password berada di file privat hosting dan tidak diambil ke APK.
- Ketiga layar hanya baca. APK tidak menambah/mengubah/menghapus provider, tidak mengirim tes OTP/email, tidak membuat QR Fonnte, tidak menghubungkan/memutus gateway, dan tidak mengubah nomor CS atau konfigurasi SMTP.
- Semua endpoint ini dibatasi Super Admin pada backend.


## Google Drive, Manajemen Admin, dan Permintaan Hapus Akun

- Google Drive memakai GET /api/drive/config dan GET /api/drive/status. Status endpoint melakukan pemeriksaan akses Google Drive, tetapi APK tidak mengubah kredensial, memulai OAuth, atau memutus koneksi. Dokumen KTP/selfie tetap berada di Google Drive; tidak dipindahkan ke R2.
- Manajemen Admin membaca GET /api/admin-management yang hanya tersedia untuk Super Admin. APK menampilkan daftar admin dan role. Pembuatan admin serta perubahan role/status belum diaktifkan.
- Permintaan Hapus Akun membaca GET /api/account-deletion-requests/?status=... yang hanya tersedia untuk Super Admin. APK menampilkan status, identitas akun, alasan, catatan, saldo wallet, dan saldo komisi. Tidak ada aksi persetujuan, penolakan, atau penyelesaian penghapusan.
- Backend mengunci akun ketika permintaan disetujui dan menyelesaikan penghapusan dengan menghapus dokumen identitas Drive serta menganonimkan profil. Karena itu, aksi tersebut tetap dinonaktifkan di APK tahap ini.


## Rekening Bank, Promo, dan Testing Live

- Rekening Bank membaca GET /api/bank-accounts. APK hanya menampilkan rekening tujuan deposit dan status aktif/nonaktif; tidak menambah, mengubah, atau menghapus rekening.
- Promo membaca GET /api/promotions. Endpoint ini adalah riwayat push broadcast dari notifications, bukan pengelolaan voucher/kode promo. APK hanya menampilkan judul, isi pesan, channel, status, dan waktu; tidak mengirim atau menghapus broadcast.
- Testing Live membaca GET /api/admin/test-transactions/options untuk pilihan member/produk dan POST /api/admin/test-transactions/preview untuk menghitung harga serta saldo. Preview tidak memotong wallet dan tidak menghubungi Digiflazz.
- Endpoint POST /api/admin/test-transactions/submit sengaja tidak diimplementasikan. Backend route tersebut dapat mendebit wallet member dan mengirim order ke Digiflazz Production ketika production gate aktif. Tidak ada tombol eksekusi transaksi Live.
- Tidak ada perubahan pada Worker, D1, Admin Panel produksi, atau APK Member.

## Audit sesi dan hak akses APK Admin (22 Desember 2026)

- GET /api/auth/me mengembalikan identitas admin, role, dan daftar permission dari middleware autentikasi.
- Respons login hanya mengembalikan identitas dasar dan role; setelah login native, client mengambil ulang /api/auth/me untuk memperoleh permission aktual dari server.
- Navigasi native menyaring menu dan pintasan berdasarkan permission yang dikembalikan server. Super Admin mengikuti bypass permission yang sudah diterapkan API.
- Menu pengaturan sensitif yang belum memiliki pemetaan permission terverifikasi dibatasi ke Super Admin pada tampilan. Pemeriksaan server tetap menjadi otoritas akhir.
- Logout client membersihkan token FCM perangkat dan cookie lokal serta memanggil endpoint logout yang hanya menghapus cookie respons; server belum menyediakan pencabutan sesi admin individual.
- Tidak mengubah Worker, D1, endpoint, role, permission, maupun data produksi. Build/compile APK dan workflow Actions tidak dijalankan.

### Pemeriksaan penyimpanan sesi dan notifikasi perangkat

- Cookie sesi yang diterima saat login divalidasi sebagai token bertanda tangan dua bagian base64url dengan panjang terbatas sebelum disimpan ke Android Keystore AES-GCM.
- Penyimpanan sesi menggunakan `MODE_PRIVATE`, Android Keystore, AES-GCM, dan tidak mengaktifkan Android backup.
- Logout mencoba mencabut registrasi FCM perangkat, menghapus cookie sesi lokal, lalu menghapus salinan token FCM lokal.
- Token sesi admin di backend bersifat stateless dan belum memiliki daftar pencabutan individual. Jika token dicuri, penghapusan cookie pada perangkat saja tidak membatalkan token tersebut sebelum kedaluwarsa. Ini tetap menjadi risiko backend yang belum ditangani.
- Tidak ada secret service account Firebase di repository. File `google-services.json` hanya konfigurasi aplikasi Android dan bukan kredensial server FCM HTTP v1.

### Privasi pratinjau notifikasi FCM

- Aplikasi native tidak lagi menampilkan title/body mentah dari payload FCM saat callback `onMessageReceived`; teks notifikasi dibuat generik berdasarkan kategori.
- Notifikasi disetel `VISIBILITY_PRIVATE` agar pratinjau layar kunci mengikuti kebijakan privasi Android.
- Catatan penting: Android/Firebase dapat menampilkan otomatis payload tipe `notification` ketika aplikasi berada di background, tanpa memanggil `onMessageReceived`. Backend harus mengirim data-only payload untuk alur ini, atau memastikan title/body notification payload selalu generik dan tidak memuat NIK, nomor telepon, saldo, isi chat, maupun data transaksi.
- Tidak ada perubahan backend untuk memaksa data-only payload; hal ini perlu audit dan persetujuan terpisah.

### Catatan efek samping pada endpoint status/list

- `GET /api/deposits` menjalankan pembaruan status otomatis: deposit `pending` yang melewati masa berlaku diubah menjadi `expired` dan catatan admin ditambahkan. Ini perilaku backend produksi yang sudah ada; layar APK menjelaskannya secara eksplisit. APK tidak memanggil endpoint keputusan deposit dan tidak mengubah saldo.
- `GET /api/drive/status` melakukan pemeriksaan langsung ke Google Drive. Proses memperoleh access token dapat memperbarui refresh token terenkripsi di database ketika Google mengeluarkan token baru. Karena itu layar menyebut pemeriksaan koneksi, bukan operasi yang sepenuhnya tanpa efek samping. Tidak ada perubahan konfigurasi Drive atau penghapusan file.
- Pemeriksaan ini dilakukan dengan membaca source backend. Tidak ada endpoint yang dipanggil ke produksi selama audit.

- Menu **Testing Live** pada APK hanya mengambil `GET /api/admin/test-transactions/options` dan memanggil `POST /api/admin/test-transactions/preview` untuk menghitung simulasi. Endpoint backend `POST /submit` adalah jalur berbeda yang memotong saldo dan membuat transaksi; endpoint itu tidak dipanggil atau dihubungkan ke tombol APK. Tetap perlakukan preview sebagai request server, bukan operasi lokal murni.

## Privacy display audit — 22 December 2026
- Wallet and commission list screens mask member email and phone values before display. Search still runs against server-side values; only presentation is masked.
- The wallet endpoint supports `search`, `limit`, and `offset`; commission list supports `limit` and returns `items`, `exchanges`, `resellers`, `summary`, `commission_settings`, and minimum thresholds.
- Menu review: all declared menu labels have either a dedicated screen route or an intentional preview fallback. Permission policy covers each item; privileged configuration/administration entries are Super Admin only. Server authorization remains authoritative.
- No production API request, build, or device test was performed during this audit.

## Session lifecycle audit — 22 December 2026
- Session restoration distinguishes an absent/expired session from a temporary API/network failure. A 401 clears the invalid local session; other failures preserve it and show a retry action rather than incorrectly presenting the login screen.
- FCM registration remains best-effort and does not block login/session restoration.
- Logout always exits the authenticated UI and resets navigation after local cleanup, even if remote logout/revocation cannot complete. Server-side session expiry remains the fallback.
- No production API request, build, or device test was performed during this source audit.

## API and local-session hardening — 22 December 2026
- Encrypted session reads now remove corrupted ciphertext and an invalidated Keystore key, returning the app to a clean unauthenticated state rather than retrying a permanently broken blob.
- Chat ticket identifiers are restricted to a bounded URL-safe character set before being inserted into API path segments.
- Chat contact details mask the member phone number; the wallet and commission screens use the same shared masking helpers.
- These are client-source changes only. No backend, production data, or live API was changed or called.
