-- SIGALON: skema Tahap 1 + data uji, akun, dan user aplikasi Tahap 2 (satu berkas, impor sekali)
DROP DATABASE IF EXISTS sigalon;
CREATE DATABASE sigalon CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sigalon;
-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Nov 21, 2026 at 04:06 AM
-- Server version: 10.11.16-MariaDB
-- PHP Version: 8.3.36

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `sigalon`
--

-- --------------------------------------------------------

--
-- Table structure for table `detail_transaksi`
--

CREATE TABLE `detail_transaksi` (
  `id_detail` int(11) NOT NULL,
  `no_transaksi` varchar(20) NOT NULL,
  `id_produk` varchar(10) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `harga_satuan` decimal(10,2) NOT NULL,
  `subtotal` decimal(12,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `pelanggan`
--

CREATE TABLE `pelanggan` (
  `id_pelanggan` varchar(10) NOT NULL,
  `nama_pelanggan` varchar(60) NOT NULL,
  `alamat` varchar(120) DEFAULT NULL,
  `no_hp` varchar(20) DEFAULT NULL,
  `username` varchar(30) DEFAULT NULL,
  `kata_sandi` char(64) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `pelanggan`
--

INSERT INTO `pelanggan` (`id_pelanggan`, `nama_pelanggan`, `alamat`, `no_hp`, `username`, `kata_sandi`) VALUES
('PL000', 'Pelanggan Umum', NULL, NULL, NULL, NULL),
('PL001', 'Ibu Siti', 'Ciporang, Kuningan', '081234567890', NULL, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `pengguna`
--

CREATE TABLE `pengguna` (
  `id_pengguna` varchar(10) NOT NULL,
  `username` varchar(30) NOT NULL,
  `kata_sandi` char(64) NOT NULL,
  `nama_pengguna` varchar(60) NOT NULL,
  `peran` enum('Pemilik','Karyawan') NOT NULL,
  `aktif` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `pengguna`
--

INSERT INTO `pengguna` (`id_pengguna`, `username`, `kata_sandi`, `nama_pengguna`, `peran`, `aktif`) VALUES
('U001', 'dadi', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Bapak Dadi', 'Pemilik', 1),
('U002', 'karyawan1', '4b544df5bd793515057a6ae1e49a44c57f038333dcd9a1e6af0d6cca04e1fac3', 'Karyawan Depot', 'Karyawan', 1);

-- --------------------------------------------------------

--
-- Table structure for table `pesanan`
--

CREATE TABLE `pesanan` (
  `id_pesanan` int(11) NOT NULL,
  `tanggal` datetime NOT NULL DEFAULT current_timestamp(),
  `id_pelanggan` varchar(10) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `alamat_antar` varchar(150) DEFAULT NULL,
  `catatan` varchar(150) DEFAULT NULL,
  `status` enum('Baru','Diproses','Selesai','Batal') NOT NULL DEFAULT 'Baru'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `piutang`
--

CREATE TABLE `piutang` (
  `id_piutang` int(11) NOT NULL,
  `no_transaksi` varchar(20) NOT NULL,
  `jumlah_piutang` decimal(12,2) NOT NULL,
  `terbayar` decimal(12,2) NOT NULL DEFAULT 0.00,
  `status` enum('Belum Lunas','Lunas') NOT NULL DEFAULT 'Belum Lunas',
  `tanggal_lunas` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `produk`
--

CREATE TABLE `produk` (
  `id_produk` varchar(10) NOT NULL,
  `nama_produk` varchar(60) NOT NULL,
  `jenis` enum('Layanan','Barang') NOT NULL,
  `harga` decimal(10,2) NOT NULL,
  `stok` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `produk`
--

INSERT INTO `produk` (`id_produk`, `nama_produk`, `jenis`, `harga`, `stok`) VALUES
('P001', 'Isi Ulang Galon', 'Layanan', 6000.00, NULL),
('P002', 'Galon Kosong', 'Barang', 25000.00, 15);

-- --------------------------------------------------------

--
-- Table structure for table `stok_masuk`
--

CREATE TABLE `stok_masuk` (
  `id_stok` int(11) NOT NULL,
  `tanggal` date NOT NULL,
  `jenis` enum('Air','Galon') NOT NULL,
  `keterangan` varchar(100) DEFAULT NULL,
  `jumlah` decimal(10,2) NOT NULL,
  `biaya` decimal(12,2) NOT NULL DEFAULT 0.00,
  `id_pengguna` varchar(10) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `transaksi`
--

CREATE TABLE `transaksi` (
  `no_transaksi` varchar(20) NOT NULL,
  `tanggal` date NOT NULL,
  `id_pelanggan` varchar(10) NOT NULL,
  `id_pengguna` varchar(10) NOT NULL,
  `total` decimal(12,2) NOT NULL DEFAULT 0.00,
  `dibayar` decimal(12,2) NOT NULL DEFAULT 0.00,
  `status_bayar` enum('Lunas','Utang') NOT NULL,
  `metode` enum('Tunai','Transfer') NOT NULL DEFAULT 'Tunai'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  ADD PRIMARY KEY (`id_detail`),
  ADD KEY `fk_det_transaksi` (`no_transaksi`),
  ADD KEY `fk_det_produk` (`id_produk`);

--
-- Indexes for table `pelanggan`
--
ALTER TABLE `pelanggan`
  ADD PRIMARY KEY (`id_pelanggan`),
  ADD UNIQUE KEY `username` (`username`);

--
-- Indexes for table `pengguna`
--
ALTER TABLE `pengguna`
  ADD PRIMARY KEY (`id_pengguna`),
  ADD UNIQUE KEY `username` (`username`);

--
-- Indexes for table `pesanan`
--
ALTER TABLE `pesanan`
  ADD PRIMARY KEY (`id_pesanan`),
  ADD KEY `fk_pes_pelanggan` (`id_pelanggan`);

--
-- Indexes for table `piutang`
--
ALTER TABLE `piutang`
  ADD PRIMARY KEY (`id_piutang`),
  ADD UNIQUE KEY `no_transaksi` (`no_transaksi`);

--
-- Indexes for table `produk`
--
ALTER TABLE `produk`
  ADD PRIMARY KEY (`id_produk`);

--
-- Indexes for table `stok_masuk`
--
ALTER TABLE `stok_masuk`
  ADD PRIMARY KEY (`id_stok`),
  ADD KEY `fk_stok_pengguna` (`id_pengguna`);

--
-- Indexes for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD PRIMARY KEY (`no_transaksi`),
  ADD KEY `fk_tr_pelanggan` (`id_pelanggan`),
  ADD KEY `fk_tr_pengguna` (`id_pengguna`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  MODIFY `id_detail` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `pesanan`
--
ALTER TABLE `pesanan`
  MODIFY `id_pesanan` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `piutang`
--
ALTER TABLE `piutang`
  MODIFY `id_piutang` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `stok_masuk`
--
ALTER TABLE `stok_masuk`
  MODIFY `id_stok` int(11) NOT NULL AUTO_INCREMENT;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  ADD CONSTRAINT `fk_det_produk` FOREIGN KEY (`id_produk`) REFERENCES `produk` (`id_produk`),
  ADD CONSTRAINT `fk_det_transaksi` FOREIGN KEY (`no_transaksi`) REFERENCES `transaksi` (`no_transaksi`) ON DELETE CASCADE;

--
-- Constraints for table `pesanan`
--
ALTER TABLE `pesanan`
  ADD CONSTRAINT `fk_pes_pelanggan` FOREIGN KEY (`id_pelanggan`) REFERENCES `pelanggan` (`id_pelanggan`) ON UPDATE CASCADE;

--
-- Constraints for table `piutang`
--
ALTER TABLE `piutang`
  ADD CONSTRAINT `fk_piu_transaksi` FOREIGN KEY (`no_transaksi`) REFERENCES `transaksi` (`no_transaksi`);

--
-- Constraints for table `stok_masuk`
--
ALTER TABLE `stok_masuk`
  ADD CONSTRAINT `fk_stok_pengguna` FOREIGN KEY (`id_pengguna`) REFERENCES `pengguna` (`id_pengguna`) ON UPDATE CASCADE;

--
-- Constraints for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD CONSTRAINT `fk_tr_pelanggan` FOREIGN KEY (`id_pelanggan`) REFERENCES `pelanggan` (`id_pelanggan`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_tr_pengguna` FOREIGN KEY (`id_pengguna`) REFERENCES `pengguna` (`id_pengguna`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;


COMMIT;
-- SIGALON - skrip tambahan Tahap 2 (jalankan SETELAH mengimpor sigalon_SQL.sql ke database `sigalon`).
-- Skrip ini TIDAK mengubah struktur tabel; hanya menambah user aplikasi, data uji, dan menyesuaikan nama/username akun.
USE sigalon;

-- 1. User khusus aplikasi (bukan root): hanya hak data
CREATE USER IF NOT EXISTS 'app_sigalon'@'localhost' IDENTIFIED BY 'sandi_kuat';
GRANT SELECT, INSERT, UPDATE, DELETE ON sigalon.* TO 'app_sigalon'@'localhost';
FLUSH PRIVILEGES;

-- 2. Data uji (data peragaan mengikuti hasil wawancara: Rp6.000 per galon, stok galon 15)
INSERT INTO pelanggan (id_pelanggan, nama_pelanggan, alamat, no_hp) VALUES
 ('PL002','Pak Rahmat','Ciporang RT 03/RW 01','081200000002'),
 ('PL003','Warung Bu Ina','Jl. RE Martadinata No. 80','081200000003'),
 ('PL004','Pak Ujang','Cijoho RT 02/RW 03','081200000004'),
 ('PL005','Ibu Neneng','Ciporang RT 04/RW 02','081200000005');

INSERT INTO produk (id_produk, nama_produk, jenis, harga, stok) VALUES
 ('P003','Isi Ulang Galon + Antar','Layanan',6000.00,NULL);

INSERT INTO transaksi (no_transaksi, tanggal, id_pelanggan, id_pengguna, total, dibayar, status_bayar, metode) VALUES
 ('TR-20261020-001','2026-10-20','PL001','U002',12000.00,12000.00,'Lunas','Tunai'),
 ('TR-20261020-002','2026-10-20','PL002','U002',18000.00,10000.00,'Utang','Tunai'),
 ('TR-20261020-003','2026-10-20','PL003','U002',30000.00,30000.00,'Lunas','Transfer');

INSERT INTO detail_transaksi (no_transaksi, id_produk, jumlah, harga_satuan, subtotal) VALUES
 ('TR-20261020-001','P001',2,6000.00,12000.00),
 ('TR-20261020-002','P003',3,6000.00,18000.00),
 ('TR-20261020-003','P001',5,6000.00,30000.00);

INSERT INTO piutang (no_transaksi, jumlah_piutang, terbayar, status) VALUES
 ('TR-20261020-002',8000.00,0.00,'Belum Lunas');

INSERT INTO stok_masuk (tanggal, jenis, keterangan, jumlah, biaya, id_pengguna) VALUES
 ('2026-10-20','Air','Isi tangki 500 L',500.00,70000.00,'U001'),
 ('2026-10-20','Galon','Stok awal galon kosong',15.00,0.00,'U001');

-- 3. Penyesuaian akun
-- Karyawan: Pak Asep (username asep, kata sandi karyawan123)
UPDATE pengguna SET username = 'asep', nama_pengguna = 'Pak Asep' WHERE id_pengguna = 'U002';
-- Akun pelanggan contoh: Ibu Siti (username siti, kata sandi pelanggan123; hash SHA-256)
UPDATE pelanggan SET username = 'siti',
  kata_sandi = 'c72b07da279dcd31547fbce04ba65815266ae8689b0fe069ad9080502c57b264'
  WHERE id_pelanggan = 'PL001';

-- 4. Contoh pesanan pelanggan
INSERT INTO pesanan (tanggal, id_pelanggan, jumlah, alamat_antar, catatan, status) VALUES
 ('2026-10-21 08:15:00','PL001',3,'Ciporang, Kuningan','Antar sebelum siang','Baru'),
 ('2026-10-20 16:40:00','PL003',5,'Jl. RE Martadinata No. 80','','Selesai');
