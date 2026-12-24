

## Isolasi mutlak WhatsApp OTP (aturan implementasi)

Fitur WhatsApp OTP yang sudah berjalan adalah sistem existing dan tidak termasuk ruang lingkup bot transaksi. Aturan ini mengikat seluruh implementasi dan review:

- Jangan mengubah file, class, repository, endpoint, DTO, konfigurasi provider, credential, maupun alur yang dipakai menu WhatsApp OTP.
- Jangan mengubah Fonnte, HTTP fallback, urutan failover, format request/response, template pesan, mekanisme verifikasi, maupun penyimpanan konfigurasi OTP.
- Server WhatsApp bot transaksi tidak boleh membaca, menulis, menginisialisasi ulang, atau mematikan konfigurasi/provider OTP.
- Jangan berbagi lifecycle service, koneksi, session, token, database table, atau state runtime antara bot transaksi dan OTP. Integrasi bersama hanya boleh berupa komponen platform yang memang sudah umum dan terbukti tidak mengubah perilaku OTP.
- Toggle Bot Transaksi hanya mengendalikan bot transaksi. Toggle/konfigurasi OTP yang ada tetap pada tempat dan perilaku saat ini; jangan menambahkan toggle baru yang mengambil alih OTP.
- Perubahan bot harus memiliki test terpisah. Sebelum PR bot dinyatakan siap, jalankan regression test yang sudah tersedia untuk OTP dan verifikasi secara read-only bahwa konfigurasi/provider OTP tidak berubah.
- Jika suatu implementasi membutuhkan perubahan pada jalur OTP, hentikan perubahan tersebut dan desain ulang bot agar terisolasi. Migrasi OTP memerlukan permintaan dan persetujuan terpisah dari pengguna.

**Kriteria lulus:** bot transaksi dapat dinyalakan/dimatikan dan diuji tanpa perubahan atau ketergantungan pada WhatsApp OTP. Jika hal ini belum dapat dibuktikan, pekerjaan tidak boleh digabungkan.

## Audit kontrak API untuk integrasi transaksi (read-only)

Audit terhadap `ncpulsa/ncpulsa-admin-panel` branch `main` menemukan:
- Endpoint member `/api/member/auth/me`, `/api/member/products`, `/api/member/transactions`, dan `/api/member/transactions` memakai autentikasi sesi member melalui `Authorization: Bearer`.
- Middleware autentikasi memeriksa sesi dan hanya menerima akun member dengan status `active`.
- Katalog member menghitung harga jual efektif berdasarkan user price dan aturan harga akun; bot tidak boleh menggunakan harga publik atau menghitung harga sendiri untuk transaksi.
- Pembuatan transaksi prabayar pada `POST /api/member/transactions` membutuhkan `product_id`, `destination`, `idempotency_key`, dan PIN transaksi. Server juga memeriksa production gate, saldo, harga, lalu menyimpan transaksi dan ledger secara atomik.
- Cek transaksi member hanya mengembalikan transaksi milik member yang terautentikasi.

Konsekuensi desain:
- Nomor WhatsApp yang terlihat pada pesan masuk bukan pengganti sesi member Bearer dan tidak cukup untuk memanggil endpoint member yang ada.
- Jangan menyimpan, meminta, atau menebak password/PIN/OTP member di bot. Jangan menggunakan sesi member lain atau kredensial admin.
- Sebelum integrasi produksi, diperlukan rancangan autentikasi khusus WhatsApp yang memverifikasi identitas pengirim dari transport dan mengikatnya secara aman ke akun member aktif. Rancangan ini harus memiliki rate limit, pencegahan takeover/replay, audit, dan revocation.
- Jika perlu endpoint khusus, perubahan backend harus dikerjakan terpisah, diuji, dan disinkronkan ke repository mirror sesuai aturan proyek. Tidak ada endpoint backend yang diubah pada PR ini.

