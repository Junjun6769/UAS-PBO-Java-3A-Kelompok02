-- ============================================================
-- JunDid Sports - Sistem Manajemen Lapangan (UAS PBO)
-- Struktur tabel dan data awal (dummy data) untuk pengujian.
-- DBMS : MySQL / MariaDB
-- Cara : import file ini lewat phpMyAdmin (tab Import) atau
--        mysql -u root < schema.sql
-- Catatan: tanggal data contoh memakai CURDATE(), jadi selalu
--          berada di 7 hari terakhir dan mengisi diagram Dashboard.
--          Menjalankan ulang file ini MENGHAPUS tabel bookings lama.
-- ============================================================

CREATE DATABASE IF NOT EXISTS db_booking_lapangan
    CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE db_booking_lapangan;

DROP TABLE IF EXISTS bookings;

CREATE TABLE bookings (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    nama_pemesan      VARCHAR(100) NOT NULL,
    jenis_lapangan    VARCHAR(50)  NOT NULL,   -- contoh: "Futsal - Lapangan A"
    tanggal           DATE         NOT NULL,
    jam_slot          VARCHAR(150) NOT NULL,   -- contoh: "08:00 - 10:00"
    hari_booking      VARCHAR(50)  NOT NULL,
    total_harga       DOUBLE       NOT NULL,
    tipe_pembayaran   VARCHAR(20)  NOT NULL,   -- "Full Payment" atau "DP"
    jumlah_bayar      DOUBLE       NOT NULL,
    sisa_bayar        DOUBLE       NOT NULL,
    status_pembayaran VARCHAR(50)  NOT NULL    -- "LUNAS" atau "DP (Kurang Rp ...)"
);

-- Tarif: Futsal Rp 120.000/jam, Badminton Rp 50.000/jam.
-- Sabtu dan Minggu dikali 1,2. DP = 50% dari total.
INSERT INTO bookings
    (nama_pemesan, jenis_lapangan, tanggal, jam_slot, hari_booking,
     total_harga, tipe_pembayaran, jumlah_bayar, sisa_bayar, status_pembayaran)
VALUES
    ('Budi Santoso',  'Futsal - Lapangan A',    CURDATE(),                     '19:00 - 21:00',                'Senin',  240000, 'Full Payment', 240000,      0, 'LUNAS'),
    ('Citra Dewi',    'Badminton - Lapangan B', CURDATE(),                     '16:00 - 17:00',                'Senin',   50000, 'DP',            25000,  25000, 'DP (Kurang Rp 25.000)'),
    ('Rizky Pratama', 'Futsal - Lapangan B',    CURDATE() - INTERVAL 1 DAY,    '20:00 - 22:00',                'Minggu', 288000, 'Full Payment', 288000,      0, 'LUNAS'),
    ('Dewi Lestari',  'Badminton - Lapangan A', CURDATE() - INTERVAL 2 DAY,    '09:00 - 11:00',                'Sabtu',  120000, 'DP',            60000,  60000, 'DP (Kurang Rp 60.000)'),
    ('Andi Wijaya',   'Futsal - Lapangan A',    CURDATE() - INTERVAL 3 DAY,    '18:00 - 19:00',                'Rabu',   120000, 'Full Payment', 120000,      0, 'LUNAS'),
    ('Maya Sari',     'Badminton - Lapangan A', CURDATE() - INTERVAL 3 DAY,    '10:00 - 12:00, 14:00 - 15:00', 'Rabu',   150000, 'Full Payment', 150000,      0, 'LUNAS'),
    ('Fajar Nugroho', 'Futsal - Lapangan B',    CURDATE() - INTERVAL 4 DAY,    '19:00 - 22:00',                'Selasa', 360000, 'DP',           180000, 180000, 'DP (Kurang Rp 180.000)'),
    ('Sari Ayu',      'Badminton - Lapangan B', CURDATE() - INTERVAL 5 DAY,    '08:00 - 10:00',                'Minggu', 120000, 'Full Payment', 120000,      0, 'LUNAS'),
    ('Hendra Kusuma', 'Futsal - Lapangan A',    CURDATE() - INTERVAL 6 DAY,    '15:00 - 17:00',                'Sabtu',  288000, 'Full Payment', 288000,      0, 'LUNAS'),
    ('Lina Marlina',  'Badminton - Lapangan A', CURDATE() - INTERVAL 6 DAY,    '19:00 - 20:00',                'Jumat',   50000, 'Full Payment',  50000,      0, 'LUNAS');
