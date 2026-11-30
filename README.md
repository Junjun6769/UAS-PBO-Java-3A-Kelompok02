# JunDid Sports - Sistem Manajemen Booking Lapangan

Tugas Ujian Akhir Semester **Pemrograman Berorientasi Objek (SYS61516)**, Program Studi S1 Sistem Informasi.
Dosen pengampu: Taufik Ridwan.

## Identitas Kelompok
Kelompok **02** - Kelas **3A**

| No | Nama | NIM |
|----|------|-----|
| 1 | Hadid Kurnia Fadillah | 2510631250010 |
| 2 | Junaedi Adi Prasetyo | 2510631250064 |

## Tema
Booking Lapangan Olahraga.

## Deskripsi Singkat
Aplikasi desktop (Java Swing + MySQL) untuk mengelola pemesanan lapangan futsal dan badminton:
- Booking dengan slot jam, kunci otomatis untuk slot yang sudah terpesan.
- Tarif otomatis (Futsal Rp 120.000/jam, Badminton Rp 50.000/jam, Sabtu-Minggu x1,2), pembayaran Full atau DP 50%, serta pelunasan.
- Dashboard (ringkasan dan grafik pendapatan 7 hari), Riwayat (cari, filter, ekspor CSV).
- Struk: pratinjau, cetak, dan simpan PDF.

Empat pilar OOP: abstraksi dan pewarisan (`SlotWaktu` -> `WeekdaySlot`/`WeekendSlot`), polimorfisme (`hitungTarif`), enkapsulasi (atribut private + getter).

## Kebutuhan Sistem
- JDK 17 atau lebih baru
- MySQL 8.x atau MariaDB 10.x (mis. lewat XAMPP), berjalan di `localhost:3306`
- MySQL Connector/J (`mysql-connector-j`)

## Struktur Repositori
```
src/        kode sumber (paket model, database, util, view)
database/   schema.sql (struktur tabel + data contoh)
docs/       Laporan_UAS_PBO.pdf (+ .docx), class-diagram.png / .svg
release/    JunDidSports.jar dan lib/ (driver JDBC)
manifest.txt
```

## Cara Menjalankan
1. Jalankan MySQL/MariaDB. Pengguna default aplikasi: `root` tanpa kata sandi (ubah di `src/database/DatabaseHelper.java` bila berbeda).
2. Impor `database/schema.sql` (phpMyAdmin tab Import, atau `mysql -u root < database/schema.sql`).
3. Taruh `mysql-connector-j.jar` di folder `release/lib/` dengan nama persis itu.
4. Jalankan:
   ```
   cd release
   java -jar JunDidSports.jar
   ```

## Build dari Sumber
```
javac -d out $(find src -name "*.java")
jar cfm release/JunDidSports.jar manifest.txt -C out .
```
(Windows: `build.bat`.)

## Keterbatasan
Fitur hapus transaksi belum tersedia.
