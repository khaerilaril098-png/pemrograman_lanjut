-- ========================================================
-- Database: rental_bormmm
-- Sistem Manajemen Rental Kendaraan Bormmm Makassar
-- ========================================================

CREATE DATABASE IF NOT EXISTS `rental_bormmm` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `rental_bormmm`;

-- 1. Tabel Admin untuk Login
-- Catatan: password plain-text awal otomatis di-upgrade ke hash PBKDF2 bersalt saat login pertama via AuthService.validateAdmin
DROP TABLE IF EXISTS `transaksi`;
DROP TABLE IF EXISTS `promo`;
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
    `no_hp` VARCHAR(30) NOT NULL,
    `nik` VARCHAR(30) DEFAULT '-',
    `alamat` VARCHAR(255) DEFAULT '-'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `pelanggan` (`id_pelanggan`, `nama`, `no_hp`, `nik`, `alamat`) VALUES
('PLG-01', 'Budi Santoso', '081234567890', '7371011205920001', 'Jl. Pettarani No. 12, Makassar'),
('PLG-02', 'Siti Rahma', '081200000002', '7371024808950002', 'Jl. Sultan Alauddin No. 45, Makassar'),
('PLG-03', 'Andi Pratama', '081200000003', '7371031503900003', 'Jl. Urip Sumoharjo No. 88, Makassar'),
('PLG-04', 'Dewi Lestari', '081200000004', '7371046111940004', 'Jl. Perintis Kemerdekaan KM 9, Makassar'),
('PLG-05', 'Rizky Saputra', '081200000005', '7371052207960005', 'Jl. Hertasning Baru No. 21, Makassar');

-- 4. Tabel Promo & Diskon Berjangka Waktu
CREATE TABLE `promo` (
    `kode_promo` VARCHAR(30) NOT NULL PRIMARY KEY,
    `nama_promo` VARCHAR(100) NOT NULL,
    `diskon_persen` INT NOT NULL,
    `min_hari` INT NOT NULL DEFAULT 1,
    `tanggal_mulai` DATE NOT NULL,
    `tanggal_selesai` DATE NOT NULL,
    `aktif` TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `promo` (`kode_promo`, `nama_promo`, `diskon_persen`, `min_hari`, `tanggal_mulai`, `tanggal_selesai`, `aktif`) VALUES
('SEWA3HR', 'Diskon Sewa >= 3 Hari', 10, 3, '2026-01-01', '2026-12-31', 1),
('WEEKLY20', 'Paket Mingguan >= 7 Hari', 20, 7, '2026-01-01', '2026-12-31', 1),
('LIBURAN15', 'Promo Libur Akhir Tahun', 15, 1, '2026-12-20', '2026-12-31', 1);

-- 5. Tabel Transaksi Rental
CREATE TABLE `transaksi` (
    `id_transaksi` VARCHAR(30) NOT NULL PRIMARY KEY,
    `id_pelanggan` VARCHAR(30) NOT NULL,
    `no_plat` VARCHAR(20) NOT NULL,
    `tanggal_mulai` DATE NOT NULL,
    `lama_sewa` INT NOT NULL,
    `tarif_saat_sewa` BIGINT NOT NULL,
    `kode_promo` VARCHAR(30) DEFAULT NULL,
    `diskon_persen` INT NOT NULL DEFAULT 0,
    `nominal_diskon` BIGINT NOT NULL DEFAULT 0,
    `status` VARCHAR(20) NOT NULL,
    `tanggal_kembali` DATE DEFAULT NULL,
    `denda` BIGINT NOT NULL DEFAULT 0,
    FOREIGN KEY (`id_pelanggan`) REFERENCES `pelanggan`(`id_pelanggan`),
    FOREIGN KEY (`no_plat`) REFERENCES `kendaraan`(`no_plat`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `transaksi` (`id_transaksi`, `id_pelanggan`, `no_plat`, `tanggal_mulai`, `lama_sewa`, `tarif_saat_sewa`, `kode_promo`, `diskon_persen`, `nominal_diskon`, `status`, `tanggal_kembali`, `denda`) VALUES
('TRX-01', 'PLG-01', 'DD 1234 XY', CURDATE(), 3, 85000, 'SEWA3HR', 10, 25500, 'AKTIF', NULL, 0),
('TRX-02', 'PLG-02', 'DD 8899 ZZ', CURDATE(), 2, 350000, NULL, 0, 0, 'AKTIF', NULL, 0),
('TRX-03', 'PLG-03', 'DD 2345 AB', CURDATE(), 4, 100000, 'SEWA3HR', 10, 40000, 'AKTIF', NULL, 0),
('TRX-04', 'PLG-04', 'DD 9900 AA', CURDATE(), 1, 325000, NULL, 0, 0, 'SELESAI', CURDATE(), 0),
('TRX-05', 'PLG-05', 'DD 3456 BC', CURDATE(), 2, 65000, NULL, 0, 0, 'SELESAI', CURDATE(), 0);
