-- ========================================================
-- Database: rental_bormmm
-- Sistem Manajemen Rental Kendaraan Bormmm Makassar
-- ========================================================

CREATE DATABASE IF NOT EXISTS `rental_bormmm` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `rental_bormmm`;

-- 1. Tabel Admin untuk Login
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
    `username` VARCHAR(50) NOT NULL PRIMARY KEY,
    `password` VARCHAR(100) NOT NULL,
    `nama_lengkap` VARCHAR(100) NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `admin` (`username`, `password`, `nama_lengkap`) VALUES
('admin', 'admin123', 'Administrator Rental Bormmm');

-- 2. Tabel Kendaraan
DROP TABLE IF EXISTS `kendaraan`;
CREATE TABLE `kendaraan` (
    `no_plat` VARCHAR(20) NOT NULL PRIMARY KEY,
    `jenis` VARCHAR(20) NOT NULL,
    `merk` VARCHAR(100) NOT NULL,
    `tarif_per_hari` BIGINT NOT NULL,
    `jumlah_kursi` INT DEFAULT 0,
    `kapasitas_mesin` INT DEFAULT 0,
    `jenis_transmisi` VARCHAR(30) NOT NULL,
    `tersedia` TINYINT(1) NOT NULL DEFAULT 1,
    `gambar` VARCHAR(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `kendaraan` (`no_plat`, `jenis`, `merk`, `tarif_per_hari`, `jumlah_kursi`, `kapasitas_mesin`, `jenis_transmisi`, `tersedia`, `gambar`) VALUES
('DD 1234 XY', 'Motor', 'Honda Vario 160', 85000, 0, 160, 'Matic', 0, 'uploads/kendaraan/DD_1234_XY.jpg'),
('DD 2345 AB', 'Motor', 'Yamaha NMAX', 100000, 0, 155, 'Matic', 0, 'uploads/kendaraan/DD_2345_AB.jpg'),
('DD 3456 BC', 'Motor', 'Honda Beat', 65000, 0, 110, 'Matic', 1, 'uploads/kendaraan/DD_3456_BC.jpg'),
('DD 4567 CD', 'Motor', 'Honda Supra X', 70000, 0, 125, 'Manual', 1, 'uploads/kendaraan/DD_4567_CD.jpg'),
('DD 5678 DE', 'Motor', 'Kawasaki KLX', 120000, 0, 150, 'Manual', 1, 'uploads/kendaraan/DD_5678_DE.jpg'),
('DD 8899 ZZ', 'Mobil', 'Toyota Avanza', 350000, 7, 0, 'Manual', 0, 'uploads/kendaraan/DD_8899_ZZ.jpg'),
('DD 9900 AA', 'Mobil', 'Daihatsu Xenia', 325000, 7, 0, 'Manual', 1, 'uploads/kendaraan/DD_9900_AA.jpg'),
('DD 1100 BB', 'Mobil', 'Honda Brio', 300000, 5, 0, 'Matic', 1, 'uploads/kendaraan/DD_1100_BB.jpg'),
('DD 2200 CC', 'Mobil', 'Suzuki Ertiga', 375000, 7, 0, 'Manual', 1, 'uploads/kendaraan/DD_2200_CC.jpg'),
('DD 3300 DD', 'Mobil', 'Toyota Innova', 500000, 7, 0, 'Matic', 1, 'uploads/kendaraan/DD_3300_DD.jpg');

-- 3. Tabel Pelanggan
DROP TABLE IF EXISTS `pelanggan`;
CREATE TABLE `pelanggan` (
    `id_pelanggan` VARCHAR(30) NOT NULL PRIMARY KEY,
    `nama` VARCHAR(100) NOT NULL,
    `no_hp` VARCHAR(30) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `pelanggan` (`id_pelanggan`, `nama`, `no_hp`) VALUES
('PLG-01', 'Budi Santoso', '081234567890'),
('PLG-02', 'Siti Rahma', '081200000002'),
('PLG-03', 'Andi Pratama', '081200000003'),
('PLG-04', 'Dewi Lestari', '081200000004'),
('PLG-05', 'Rizky Saputra', '081200000005');

-- 4. Tabel Transaksi Rental
DROP TABLE IF EXISTS `transaksi`;
CREATE TABLE `transaksi` (
    `id_transaksi` VARCHAR(30) NOT NULL PRIMARY KEY,
    `id_pelanggan` VARCHAR(30) NOT NULL,
    `no_plat` VARCHAR(20) NOT NULL,
    `tanggal_mulai` DATE NOT NULL,
    `lama_sewa` INT NOT NULL,
    `tarif_saat_sewa` BIGINT NOT NULL,
    `status` VARCHAR(20) NOT NULL,
    FOREIGN KEY (`id_pelanggan`) REFERENCES `pelanggan`(`id_pelanggan`),
    FOREIGN KEY (`no_plat`) REFERENCES `kendaraan`(`no_plat`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `transaksi` (`id_transaksi`, `id_pelanggan`, `no_plat`, `tanggal_mulai`, `lama_sewa`, `tarif_saat_sewa`, `status`) VALUES
('TRX-01', 'PLG-01', 'DD 1234 XY', CURDATE(), 3, 85000, 'AKTIF'),
('TRX-02', 'PLG-02', 'DD 8899 ZZ', CURDATE(), 2, 350000, 'AKTIF'),
('TRX-03', 'PLG-03', 'DD 2345 AB', CURDATE(), 4, 100000, 'AKTIF'),
('TRX-04', 'PLG-04', 'DD 9900 AA', CURDATE(), 1, 325000, 'SELESAI'),
('TRX-05', 'PLG-05', 'DD 3456 BC', CURDATE(), 2, 65000, 'SELESAI');
