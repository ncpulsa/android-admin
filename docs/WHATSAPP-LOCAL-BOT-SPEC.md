# Rancangan Bot WhatsApp NcPulsa Berbasis Android

Status: rancangan dan keputusan teknis awal; belum ada koneksi WhatsApp, pengiriman pesan, transaksi, OTP, atau perubahan backend yang diaktifkan.

## Tujuan pengguna

- Pengelolaan dari APK Admin NcPulsa native Android.
- Tidak memakai BSP/penyedia gateway WhatsApp pihak ketiga.
- Pengguna ingin HP host online = bot aktif; HP host offline = bot ikut offline.
- Admin memasukkan nomor WhatsApp dan memindai QR untuk memasangkan akun.
- Hanya nomor yang cocok dengan nomor HP member NcPulsa dan akun yang aktif yang boleh memakai transaksi.
- Pengalaman bot memakai daftar/tombol bertingkat, bukan mengharuskan pengguna mengetik nama operator.
- Riwayat pesan masuk/keluar dibersihkan setiap hari pukul 00:00 WIB.
- APK Member, Admin Panel web, API produksi, Worker, dan database produksi tidak boleh diubah tanpa persetujuan terpisah.

## Keputusan kompatibilitas WhatsApp

Persyaratan "bot WhatsApp resmi, berjalan sepenuhnya di HP, dipasangkan dengan QR, dan otomatis berhenti ketika HP offline" tidak dapat dipenuhi sekaligus melalui API resmi WhatsApp saat ini.

- WhatsApp Business Platform Cloud API adalah API resmi untuk otomasi pesan, termasuk interactive messages, tetapi infrastruktur API di-host oleh Meta; bukan proses bot yang berjalan di HP pengguna.
- WhatsApp On-Premises API lama telah dihentikan dan versi terakhirnya kedaluwarsa pada 23 Oktober 2025. Itu bukan opsi untuk membangun server mandiri baru.
- Otomasi dengan mengendalikan aplikasi WhatsApp/WhatsApp Web atau memakai protokol tidak resmi bukan jalur integrasi resmi; berisiko sesi terputus dan akun dibatasi. Jangan mengimplementasikan reverse engineering, scraping, atau otomasi UI WhatsApp sebagai transport produksi.
- Tidak memakai BSP pihak ketiga masih memungkinkan melalui integrasi langsung ke Meta Cloud API, tetapi itu tetap memakai infrastruktur Meta dan tidak akan ikut offline ketika HP host mati.

Karena itu, jangan mengklaim fitur QR, pairing, pesan masuk/keluar, tombol interaktif, atau bot lokal sudah tersedia sebelum metode transport yang sah dipilih dan diuji. Jangan menaruh token Meta atau kredensial lain di APK.

## Arsitektur aplikasi yang dituju setelah metode transport disetujui

APK Admin tetap menjadi aplikasi Android native. Pisahkan empat komponen agar mudah diaudit:

1. **WhatsApp connection/status** — menampilkan nomor, status, waktu koneksi terakhir, dan status metode transport. QR hanya ditampilkan bila metode resmi yang dipilih memang menyediakan proses pairing QR.
2. **Bot menu engine** — mengelola state percakapan, menu, navigasi Kembali/Menu Utama/Batal, batas waktu sesi, dan pencegahan perintah ganda.
3. **NcPulsa transaction adapter** — berkomunikasi dengan API NcPulsa yang sudah ada. API/server tetap menjadi sumber kebenaran harga, saldo, izin, dan hasil transaksi.
4. **Local message history** — SQLite lokal untuk riwayat operasional sementara, terpisah dari data transaksi dan sesi autentikasi.

Jika di masa depan dipilih transport lokal yang sah, proses latar Android perlu menggunakan Foreground Service dengan notifikasi permanen, deklarasi tipe service sesuai target Android, penanganan boot/reconnect yang sesuai izin, serta panduan pengecualian optimasi baterai. Android tetap dapat menghentikan proses; jangan menjanjikan uptime 100%.


## Persyaratan proses latar Android yang ringan

Keputusan operasional tambahan:
- Layanan WhatsApp harus tetap berjalan ketika Activity/layar APK Admin ditutup atau aplikasi diminimalkan; proses tidak boleh bergantung pada composable atau layar yang sedang terlihat.
- Gunakan Android Foreground Service yang terpisah dari UI, dengan notifikasi permanen yang jelas (misalnya "NcPulsa WhatsApp Server — Aktif"). Pengguna dapat menghentikannya secara eksplisit dari APK Admin/notifikasi.
- Jangan menjalankan loop polling rapat. Utamakan koneksi event-driven/push dari transport yang dipilih, reconnect dengan exponential backoff + jitter, dan batas percobaan agar hemat baterai/data.
- Jangan memuat katalog penuh, riwayat, atau media ke memori. Ambil data seperlunya, gunakan pagination, batasi cache, dan jangan menyimpan media.
- Layanan hanya aktif ketika pengguna menyalakan toggle Server WhatsApp. Toggle Bot Transaksi dan OTP menjadi kontrol terpisah; mematikan bot tidak harus memutus pairing jika pengguna memilih mempertahankan koneksi.
- Saat tidak ada pesan, CPU harus idle; hindari wakelock permanen. Gunakan wakelock hanya untuk operasi singkat yang benar-benar diperlukan.
- Tangani network callback, reconnect, dan state koneksi tanpa polling. Terapkan retry bertahap ketika HP offline dan hentikan retry agresif.
- Simpan status konfigurasi minimum di storage lokal privat; rahasia sesi hanya di Android Keystore/encrypted storage yang sesuai. Jangan log token, OTP, isi pesan sensitif, atau kredensial.
- Layanan harus menangani reboot sesuai batasan Android dan izin yang berlaku; jangan menjanjikan auto-start jika sistem/versi Android melarangnya. Tampilkan status "Perlu dibuka ulang" bila service tidak dapat dipulihkan.
- Minta pengecualian optimasi baterai secara edukatif/opsional, bukan memaksa. Jelaskan bahwa vendor Android dapat tetap membatasi proses.
- Foreground Service meningkatkan keberlangsungan proses, bukan jaminan uptime. Android dapat menghentikan proses karena force-stop, pembatasan sistem, baterai habis, atau pengguna menekan Stop.
- Uji pada Oppo Reno 5 (Android 13) dan Redmi 12 dengan skenario layar mati, aplikasi ditutup dari recent apps, Doze, jaringan putus/sambung, reboot, dan penghentian paksa.
- Tetap jangan mengimplementasikan transport WhatsApp tidak resmi/reverse engineering. Kebutuhan berjalan di latar belakang tidak mengubah keputusan keamanan transport di bagian sebelumnya.

## Aturan otorisasi member

Pada setiap awal percakapan dan setiap tindakan yang berpengaruh pada saldo/transaksi:

- Normalisasi nomor telepon ke format kanonis E.164 (nomor Indonesia menjadi +62; jangan sekadar membandingkan teks mentah).
- Cocokkan nomor pengirim dengan nomor HP akun NcPulsa melalui endpoint API yang diautentikasi/dirancang khusus.
- Tolak nomor yang tidak terdaftar, akun nonaktif, atau akun diblokir.
- Jangan percaya nama profil WhatsApp atau nomor yang diketik pengguna sebagai bukti identitas.
- Jangan mengembalikan saldo, data akun, atau status transaksi sebelum otorisasi berhasil.
- Validasi saldo, harga, produk aktif, batas transaksi, dan izin di sisi server pada saat konfirmasi; jangan hanya mengandalkan hasil katalog yang pernah dikirim.
- Gunakan idempotency key untuk mencegah transaksi ganda ketika pesan diulang atau status jaringan tidak pasti.
- Simpan kode OTP hanya selama kebutuhan verifikasi; jangan pernah menulis kode OTP ke log pesan.

Endpoint baru atau perubahan API tidak termasuk pekerjaan dokumen ini dan harus diaudit serta disetujui tersendiri.

## Struktur menu percakapan

Pesan masuk apa pun dari nomor yang sudah terdaftar dan aktif dapat membuka menu utama (dengan rate limit agar tidak membanjiri pengguna):

- Pulsa
- Paket Data
- Token PLN
- E-Wallet
- Voucher Game
- Cek Transaksi
- Cek Saldo

Contoh alur:

1. Menu utama → Pulsa.
2. Pulsa → pilih operator dari tombol/list: Telkomsel, by.U, XL, AXIS, Indosat, Tri, Smartfren.
3. Operator → daftar produk/nominal aktif yang diambil dari katalog API NcPulsa.
4. Produk → minta nomor tujuan.
5. Bot menampilkan ringkasan tujuan, produk, dan harga terbaru.
6. Member menekan Konfirmasi atau Batal.
7. Server NcPulsa memvalidasi ulang saldo/harga/akun dan memproses transaksi melalui alur transaksi yang sudah ada.
8. Bot mengirim hasil final dari status server, bukan mengasumsikan transaksi sukses hanya karena permintaan diterima.

Navigasi yang selalu tersedia: Kembali (satu tingkat), Menu Utama, dan Batal. Untuk daftar panjang, paginasi/kelompokkan pilihan sesuai batas interaktif resmi WhatsApp. Label dan ID tombol harus pendek dan stabil; jangan mengandalkan teks bebas sebagai otorisasi.

## Retensi riwayat pesan

- Simpan pesan masuk/keluar hanya di database lokal aplikasi.
- Hapus seluruh baris riwayat pesan dan log operasional bot setiap hari pada pukul 00:00 zona waktu `Asia/Jakarta` (WIB), bukan memakai UTC atau zona perangkat yang tidak diverifikasi.
- Pembersihan menghapus isi pesan, nomor pengirim/tujuan, metadata pesan, dan log error operasional yang terkait.
- Pembersihan TIDAK menghapus sesi pairing/otentikasi yang sah, pengaturan, konfigurasi bot, token yang disimpan aman, data member, saldo, transaksi, ledger, atau catatan audit server.
- Gunakan WorkManager untuk pekerjaan pembersihan terjadwal yang tahan proses mati/reboot, lalu lakukan pemeriksaan pembersihan saat aplikasi/layanan dimulai kembali. WorkManager bersifat eksekusi tertunda dan bukan jaminan tepat detik 00:00; jika tepat pada tengah malam wajib, perlu mekanisme alarm yang sesuai izin Android dan tetap fallback saat aplikasi dibuka kembali.
- Jangan menyimpan media, foto, video, atau lampiran.
- Riwayat OTP tidak boleh menyimpan kode OTP; cukup status, tujuan yang disamarkan, dan waktu jika kebijakan log mengizinkan.

## Layar APK Admin yang direncanakan

Menu baru **Server WhatsApp** dengan bagian:
- Nomor WhatsApp / status transport.
- Hubungkan / putuskan koneksi (hanya bila metode resmi mendukung).
- Status layanan dan waktu koneksi terakhir.
- Bot Transaksi ON/OFF.
- OTP WhatsApp ON/OFF.
- Pratinjau pohon menu dan pengaturan teks sambutan.
- Riwayat pesan 24 jam (akan dibersihkan pukul 00:00 WIB).
- Tombol uji hanya untuk environment non-production; tidak ada transaksi finansial uji di produksi.

Layar ini harus native Compose dan mengikuti tema teal NcPulsa. Jangan mengubah atau menghilangkan menu yang sudah ada.

## Tahapan implementasi aman

1. Selesaikan keputusan transport WhatsApp yang sah dan sesuai kebutuhan offline.
2. Audit API member, katalog, harga, saldo, transaksi, dan OTP secara read-only.
3. Buat UI status/kontrol lokal tanpa berpura-pura terhubung.
4. Implementasikan menu engine dan pengujian unit memakai fake transport.
5. Implementasikan adapter transport hanya setelah persetujuan eksplisit dan kontrak API jelas.
6. Uji nomor tidak terdaftar, akun nonaktif, tombol Kembali/Batal, harga berubah, saldo kurang, pesan duplikat, timeout, reconnect, dan pembersihan tengah malam.
7. Tidak ada merge PR, build APK, perubahan Worker/D1/produksi, atau tindakan finansial tanpa persetujuan yang sesuai.


## Audit awal APK Admin (read-only)

Diperiksa dari branch `main` sebelum implementasi:

- Aplikasi memakai Kotlin + Jetpack Compose.
- `minSdk = 24`, `compileSdk = 35`, `targetSdk = 35`, Java 17.
- Manifest saat ini sudah meminta `INTERNET` dan `POST_NOTIFICATIONS`, tetapi belum mendeklarasikan izin Foreground Service atau service WhatsApp.
- `MainActivity` membuat kanal notifikasi NcPulsa yang sudah ada; jangan mengganti kanal FCM.
- Menu **WhatsApp OTP** saat ini mengelola provider OTP melalui backend; menu **WhatsApp CS** hanya mengelola nomor kontak CS dan menyatakan gateway WhatsApp lama dihentikan.
- Kedua menu lama harus tetap dipertahankan. Fitur **Server WhatsApp** harus menjadi menu terpisah dan tidak boleh mengambil alih provider OTP yang sedang berjalan.
- Repository Admin API saat ini adalah klien aplikasi untuk backend NcPulsa; belum ditemukan kontrak transport WhatsApp lokal yang dapat dipakai tanpa integrasi baru.
- Karena belum ada transport lokal yang nyata dan teruji, service yang tampak "Online" tanpa benar-benar dapat menerima pesan akan menyesatkan. Jangan menampilkan status Online palsu.

## Batas tahap implementasi berikutnya

Yang dapat disiapkan secara aman sebelum adapter transport tersedia:
- Menu native **Server WhatsApp** dengan status eksplisit "Belum dikonfigurasi" / "Transport belum tersedia".
- Model status dan pengaturan lokal (toggle tidak boleh mengklaim bot berjalan).
- Menu engine percakapan murni dan unit test dengan fake transport.
- Pembersihan SQLite lokal pukul 00:00 Asia/Jakarta dan pengujian retensi.
- Foreground Service hanya boleh diaktifkan setelah adapter transport nyata tersedia, sehingga notifikasi permanen selalu mencerminkan pekerjaan nyata, bukan service kosong.

Tidak boleh:
- Mengendalikan aplikasi WhatsApp konsumen melalui Accessibility/UI automation.
- Reverse engineer, menyalin, atau mengimplementasikan protokol privat WhatsApp Web.
- Menyimpan token/OTP dalam source code atau log.
- Menampilkan QR palsu atau status koneksi palsu.
- Mengubah provider OTP Fonnte/HTTP yang ada, kecuali ada keputusan migrasi terpisah.


## Standar kerapian UI dan efisiensi (wajib)

### Tampilan
- Gunakan satu halaman ringkas dengan hierarki jelas: status server di bagian atas, kontrol utama di bawahnya, lalu pengaturan dan riwayat.
- Prioritaskan kartu sederhana, jarak konsisten, teks singkat, ikon yang sudah tersedia di proyek, dan warna teal/putih NcPulsa. Hindari gradien berat, animasi dekoratif, grafik, serta elemen berulang.
- Tampilkan status dengan teks yang jelas: **Aktif**, **Terhenti**, **Menghubungkan**, **Perlu tindakan**, atau **Transport belum tersedia**. Warna tidak boleh menjadi satu-satunya pembeda.
- Tombol utama hanya satu aksi paling penting sesuai keadaan. Aksi berisiko seperti Putuskan Server harus meminta konfirmasi; jangan menumpuk tombol yang jarang dipakai di halaman utama.
- Gunakan komponen Compose yang sudah ada dan pola popup/alert NcPulsa. Jangan menambahkan library UI baru hanya untuk tampilan.
- Layout harus responsif pada layar kecil; tidak boleh ada teks terpotong, tombol bertumpuk, atau halaman yang memerlukan scroll horizontal.
- Aksesibilitas: ukuran sentuh memadai, contentDescription untuk ikon, kontras teks terbaca, dan dukungan font scale Android.

### Efisiensi aplikasi dan layanan
- Hindari dependency baru kecuali benar-benar diperlukan dan disetujui setelah audit.
- Tidak ada polling berkala untuk status atau pesan. Gunakan callback/event transport; retry hanya saat diperlukan dengan exponential backoff dan jitter.
- Jangan menjalankan pekerjaan jaringan, parsing katalog, atau query riwayat pada main thread.
- Batasi riwayat yang ditampilkan (misalnya 20 item terbaru per halaman); baca dari database secara paginated.
- Jangan memuat seluruh katalog/percakapan ke memori. Cache hanya data kecil yang masih berlaku dan batasi ukurannya.
- Hindari animasi tak perlu, timer UI yang terus memperbarui layar, service ganda, wakelock permanen, serta proses yang hidup ketika server OFF.
- Saat Server OFF, tidak boleh ada foreground service, koneksi jaringan bot, atau pekerjaan retry bot yang terus berjalan.
- Saat tidak ada pesan, layanan harus idle tanpa loop aktif; notifikasi status diperbarui hanya saat state berubah, bukan setiap detik.
- Database riwayat lokal memakai indeks seperlunya dan retensi 24 jam; jangan menyimpan media atau payload besar.
- Pisahkan lifecycle UI dari lifecycle service agar membuka/menutup halaman tidak membuat koneksi ulang.

### Kriteria penerimaan sebelum rilis
- UI diuji pada lebar layar sekitar 360 dp dan font scale besar.
- Tidak ada crash saat membuka/menutup halaman, menyalakan/mematikan server, kehilangan jaringan, atau logout admin.
- Ketika OFF, tidak ada service atau retry bot aktif.
- Ketika idle, tidak ada loop polling dan penggunaan CPU harus mendekati idle normal aplikasi.
- Uji penggunaan RAM, baterai, dan jaringan pada Oppo Reno 5 Android 13 serta Redmi 12; bandingkan kondisi server OFF, server ON idle, dan saat menerima pesan.
- Semua menu/fitur lama tetap tersedia dan berfungsi; tidak boleh ada regresi WhatsApp OTP, WhatsApp CS, FCM, login, atau navigasi.
- Build APK Admin hanya Release dan hanya setelah izin build eksplisit. APK Member tidak disentuh.

## Referensi

- Meta, Cloud API vs. On-Premises API: https://developers.facebook.com/docs/whatsapp/cloud-vs-onprem/
- Meta, On-Premises API sunset: https://developers.facebook.com/docs/whatsapp/on-premises/sunset
- WhatsApp Terms of Service: https://www.whatsapp.com/legal/terms-of-service
