# Server WhatsApp — OTP Cadangan NcPulsa

## Tujuan dan batas ruang lingkup

Fitur ini hanya disiapkan sebagai **provider cadangan untuk mengirim OTP**. Tidak ada bot transaksi, katalog, cek saldo, cek transaksi, menu member, atau eksekusi transaksi melalui WhatsApp.

Provider OTP utama yang sudah berjalan tetap menjadi jalur utama dan tidak boleh terganggu. Pada tahap awal, perpindahan ke provider cadangan harus dilakukan **secara manual oleh admin**. Otomatisasi failover hanya boleh dipertimbangkan setelah pengujian terpisah membuktikan tidak ada pengiriman ganda dan tidak ada perubahan perilaku OTP utama.

## Isolasi mutlak OTP existing

- Jangan mengubah file, class, repository, endpoint, DTO, konfigurasi provider, credential, template, atau alur yang dipakai OTP existing.
- Jangan mengubah Fonnte, HTTP fallback, urutan failover existing, format request/response, verifikasi OTP, atau penyimpanan konfigurasinya.
- Server WhatsApp cadangan memiliki konfigurasi, lifecycle, koneksi, session, token, dan status yang terpisah. Jangan berbagi state runtime dengan provider OTP existing.
- Jangan menonaktifkan atau mengambil alih toggle/provider OTP existing.
- OTP tidak boleh ditulis ke log atau riwayat pesan. Simpan hanya status pengiriman dan identitas penerima yang dimasking jika memang diperlukan.
- Terapkan rate limit, cooldown pengiriman ulang, masa berlaku singkat, batas percobaan, single-use, dan idempotency per permintaan.
- Jika integrasi membutuhkan perubahan pada jalur OTP existing, hentikan dan desain ulang. Migrasi OTP existing memerlukan permintaan dan persetujuan terpisah.

## Perilaku provider cadangan

1. Admin dapat melihat status provider cadangan: belum dikonfigurasi, siap, online, offline, atau error — hanya jika status tersebut benar-benar berasal dari transport.
2. Pada tahap awal, admin mengaktifkan provider cadangan secara manual setelah memastikan provider utama tidak digunakan untuk permintaan tersebut.
3. Satu permintaan OTP hanya boleh memiliki satu pengiriman yang berhasil dijadwalkan. Jangan mengirim ke provider kedua secara paralel atau mengulang pengiriman tanpa idempotency.
4. Jika perangkat Android mati, dihentikan paksa, atau kehilangan internet, provider cadangan harus dilaporkan tidak tersedia. Jangan menampilkan status online palsu.
5. Pairing QR, tombol koneksi, toggle aktif, dan pengiriman uji tidak boleh ditampilkan sebagai fungsi aktif sebelum adapter transport nyata, aman, dan kompatibel tersedia.
6. Jangan mengandalkan otomasi UI WhatsApp/Accessibility atau reverse engineering protokol privat sebagai transport produksi. Solusi tidak resmi berisiko memutus sesi atau membatasi akun.

## Transport yang disetujui untuk tahap pengembangan

- Library kandidat: `@whiskeysockets/baileys`, dipatok ke versi stabil yang ditinjau secara eksplisit. Pada saat keputusan ini dibuat, rilis npm terbaru yang ditemukan adalah 7.3.0. Jangan memakai rentang versi mengambang atau edge build.
- Baileys mensyaratkan Node.js 20.0.0 atau lebih baru. Jangan memasang Baileys pada runtime Node.js 18.
- Runtime Android yang disetujui untuk eksperimen: `fogtape/nodejs-mobile`, Node.js 24 LTS line, rilis mobile `v24.22.1-0` (prerelease). Persetujuan ini hanya untuk pengembangan dan pengujian, bukan persetujuan produksi.
- Pin tag runtime, URL artefak, ABI, dan SHA-256 secara eksplisit. Jangan mengunduh artefak tanpa verifikasi checksum `SHA256SUMS`. Jika checksum/artefak tidak tersedia atau tidak cocok, hentikan integrasi. Rilis ini memang berstatus prerelease walaupun memakai basis security release resmi Node.js.
- Mulai dari Android arm64-v8a yang sesuai perangkat uji; dukungan armeabi-v7a dan x86_64 harus dibuktikan terpisah sebelum dinyatakan tersedia.
- Gunakan runtime full, bukan lite, kecuali audit fitur membuktikan seluruh kebutuhan Baileys dan dependensinya tersedia pada lite. Node hanya boleh dijalankan satu instance per proses Android; jangan membuat child Node process.
- Baileys membawa core Rust/WASM. Uji pemuatan modul dan handshake nyata pada runtime tertanam; keberhasilan menjalankan `node --version` saja tidak cukup.
- Node runtime dan Baileys harus menjadi modul terisolasi. Tidak boleh membuka port jaringan ke LAN/public; komunikasi UI-native ke runtime dibatasi ke loopback/IPC yang diautentikasi.
- Tahap pertama hanya membuktikan runtime boot, dependency load, QR pairing dan reconnect. Pengiriman OTP belum boleh diaktifkan sampai kontrak integrasi, idempotency, penyimpanan sesi dan regression test OTP terpisah disetujui.
- Karena runtime masih prerelease dan transport tidak resmi, jangan tandai fitur sebagai siap produksi walaupun smoke test lolos.

## Android dan efisiensi

- Jalankan service latar hanya setelah transport resmi/kompatibel tersedia dan admin mengaktifkannya.
- Jika memakai foreground service, tampilkan notifikasi permanen yang jelas. Jangan menjanjikan uptime 100%; Android tetap dapat menghentikan proses.
- Hindari polling rapat, wakelock permanen, proses berat, penyimpanan media, dan sinkronisasi yang tidak diperlukan.
- Gunakan reconnect dengan exponential backoff dan jitter.
- Kredensial/session harus disimpan aman menggunakan Android Keystore atau mekanisme setara; jangan ditanam di APK atau dicatat ke log.

## Tampilan Admin

Menu **Server WhatsApp** berada terpisah dari menu **WhatsApp OTP**. Halaman hanya menampilkan status cadangan dan aturan penggunaannya sampai transport tersedia. Jangan menampilkan QR, nomor terhubung, atau status online palsu.

## Pengujian wajib sebelum integrasi

- Regression test untuk seluruh alur OTP existing: kirim, verifikasi, salah, kedaluwarsa, pemakaian ulang, batas percobaan, cooldown, dan kondisi bersamaan.
- Pastikan konfigurasi/provider existing tidak berubah.
- Uji permintaan yang sama agar tidak terkirim dua kali.
- Uji perangkat offline, jaringan putus, service dihentikan, reconnect, dan status error.
- Pastikan OTP dan kredensial tidak muncul di log.
- Uji provider cadangan secara terpisah sebelum ada perubahan backend atau aktivasi produksi.

## Batas perubahan PR ini

PR ini hanya mengubah tampilan status dan dokumentasi Server WhatsApp cadangan pada APK Admin. Tidak mengubah provider OTP existing, API/backend, Worker, D1, APK Member, atau deployment produksi. Tidak ada build APK dalam pekerjaan ini.
