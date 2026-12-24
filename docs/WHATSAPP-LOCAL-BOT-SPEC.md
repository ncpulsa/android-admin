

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
