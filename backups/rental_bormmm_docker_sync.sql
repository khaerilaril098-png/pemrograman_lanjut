-- MySQL dump 10.13  Distrib 8.4.13, for Linux (x86_64)
--
-- Host: localhost    Database: rental_bormmm
-- ------------------------------------------------------
-- Server version	8.4.13

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `rental_bormmm`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `rental_bormmm` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `rental_bormmm`;

--
-- Table structure for table `admin`
--

DROP TABLE IF EXISTS `admin`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admin` (
  `username` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  `nama_lengkap` varchar(100) NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admin`
--

LOCK TABLES `admin` WRITE;
/*!40000 ALTER TABLE `admin` DISABLE KEYS */;
INSERT INTO `admin` VALUES ('admin','pbkdf2$fLg82pui5gFFgp8iTKDeNw==$KY6vshylePX7asYt1TgsT/bKi2ORsiPstIVFsI31Mig=','Administrator Rental Bormmm','2026-12-07 14:29:20');
/*!40000 ALTER TABLE `admin` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `kendaraan`
--

DROP TABLE IF EXISTS `kendaraan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `kendaraan` (
  `no_plat` varchar(20) NOT NULL,
  `jenis` varchar(20) NOT NULL,
  `merk` varchar(100) NOT NULL,
  `tarif_per_hari` bigint NOT NULL,
  `jumlah_kursi` int DEFAULT '0',
  `kapasitas_mesin` int DEFAULT '0',
  `jenis_transmisi` varchar(30) NOT NULL,
  `tersedia` tinyint(1) NOT NULL DEFAULT '1',
  `gambar` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`no_plat`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `kendaraan`
--

LOCK TABLES `kendaraan` WRITE;
/*!40000 ALTER TABLE `kendaraan` DISABLE KEYS */;
INSERT INTO `kendaraan` VALUES ('DD 1100 BB','Mobil','Honda Brio',300000,5,0,'Matic',1,'uploads/kendaraan/DD_1100_BB.jpg'),('DD 1234 XY','Motor','Honda Vario 160',85000,0,160,'Matic',1,'uploads/kendaraan/DD_1234_XY.jpg'),('DD 2200 CC','Mobil','Suzuki Ertiga',375000,7,0,'Manual',0,'uploads/kendaraan/DD_2200_CC.jpg'),('DD 2345 AB','Motor','Yamaha NMAX',100000,0,155,'Matic',0,'uploads/kendaraan/DD_2345_AB.jpg'),('DD 3300 DD','Mobil','Toyota Innova',500000,7,0,'Matic',0,'uploads/kendaraan/DD_3300_DD.jpg'),('DD 3456 BC','Motor','Honda Beat',65000,0,110,'Matic',0,'uploads/kendaraan/DD_3456_BC.jpg'),('DD 4567 CD','Motor','Honda Supra X',70000,0,125,'Manual',1,'uploads/kendaraan/DD_4567_CD.jpg'),('DD 5678 DE','Motor','Kawasaki KLX',120000,0,150,'Manual',0,'uploads/kendaraan/DD_5678_DE.jpg'),('DD 8899 ZZ','Mobil','Toyota Avanza',350000,7,0,'Manual',1,'uploads/kendaraan/DD_8899_ZZ.jpg'),('DD 9900 AA','Mobil','Daihatsu Xenia',325000,7,0,'Manual',1,'uploads/kendaraan/DD_9900_AA.jpg');
/*!40000 ALTER TABLE `kendaraan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pelanggan`
--

DROP TABLE IF EXISTS `pelanggan`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pelanggan` (
  `id_pelanggan` varchar(30) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `no_hp` varchar(30) NOT NULL,
  `nik` varchar(30) DEFAULT '-',
  `alamat` varchar(255) DEFAULT '-',
  PRIMARY KEY (`id_pelanggan`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pelanggan`
--

LOCK TABLES `pelanggan` WRITE;
/*!40000 ALTER TABLE `pelanggan` DISABLE KEYS */;
INSERT INTO `pelanggan` VALUES ('PLG-01','Budi Santoso','081234567890','7371011205920001','Jl. Pettarani No. 12, Makassar'),('PLG-02','Siti Rahma','081200000002','7371024808950002','Jl. Sultan Alauddin No. 45, Makassar'),('PLG-03','Andi Pratama','081200000003','7371031503900003','Jl. Urip Sumoharjo No. 88, Makassar'),('PLG-04','Dewi Lestari','081200000004','7371046111940004','Jl. Perintis Kemerdekaan KM 9, Makassar'),('PLG-05','Rizky Saputra','081200000005','7371052207960005','Jl. Hertasning Baru No. 21, Makassar');
/*!40000 ALTER TABLE `pelanggan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `promo`
--

DROP TABLE IF EXISTS `promo`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `promo` (
  `kode_promo` varchar(30) NOT NULL,
  `nama_promo` varchar(100) NOT NULL,
  `diskon_persen` int NOT NULL,
  `min_hari` int NOT NULL DEFAULT '1',
  `tanggal_mulai` date NOT NULL,
  `tanggal_selesai` date NOT NULL,
  `aktif` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`kode_promo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `promo`
--

LOCK TABLES `promo` WRITE;
/*!40000 ALTER TABLE `promo` DISABLE KEYS */;
INSERT INTO `promo` VALUES ('12/12','Mars',10,1,'2026-12-09','2027-01-08',1),('LIBURAN15','Promo Libur Akhir Tahun',15,1,'2026-12-20','2026-12-31',1),('SEWA3HR','Diskon Sewa >= 3 Hari',10,3,'2026-01-01','2026-12-31',1),('WEEKLY20','Paket Mingguan >= 7 Hari',20,7,'2026-01-01','2026-12-31',1);
/*!40000 ALTER TABLE `promo` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `transaksi`
--

DROP TABLE IF EXISTS `transaksi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `transaksi` (
  `id_transaksi` varchar(30) NOT NULL,
  `id_pelanggan` varchar(30) NOT NULL,
  `no_plat` varchar(20) NOT NULL,
  `tanggal_mulai` date NOT NULL,
  `lama_sewa` int NOT NULL,
  `tarif_saat_sewa` bigint NOT NULL,
  `kode_promo` varchar(30) DEFAULT NULL,
  `diskon_persen` int NOT NULL DEFAULT '0',
  `nominal_diskon` bigint NOT NULL DEFAULT '0',
  `status` varchar(20) NOT NULL,
  `tanggal_kembali` date DEFAULT NULL,
  `denda` bigint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id_transaksi`),
  KEY `id_pelanggan` (`id_pelanggan`),
  KEY `no_plat` (`no_plat`),
  CONSTRAINT `transaksi_ibfk_1` FOREIGN KEY (`id_pelanggan`) REFERENCES `pelanggan` (`id_pelanggan`),
  CONSTRAINT `transaksi_ibfk_2` FOREIGN KEY (`no_plat`) REFERENCES `kendaraan` (`no_plat`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `transaksi`
--

LOCK TABLES `transaksi` WRITE;
/*!40000 ALTER TABLE `transaksi` DISABLE KEYS */;
INSERT INTO `transaksi` VALUES ('TRX-01','PLG-01','DD 1234 XY','2026-12-07',3,85000,'SEWA3HR',10,25500,'SELESAI','2026-12-09',0),('TRX-02','PLG-02','DD 8899 ZZ','2026-12-07',2,350000,NULL,0,0,'SELESAI','2026-12-09',0),('TRX-03','PLG-03','DD 2345 AB','2026-12-07',4,100000,'SEWA3HR',10,40000,'SELESAI','2026-12-09',0),('TRX-04','PLG-04','DD 9900 AA','2026-12-07',1,325000,NULL,0,0,'SELESAI','2026-12-07',0),('TRX-05','PLG-05','DD 3456 BC','2026-12-07',2,65000,NULL,0,0,'SELESAI','2026-12-07',0),('TRX-06','PLG-01','DD 3300 DD','2026-12-09',1,500000,NULL,0,0,'AKTIF',NULL,0),('TRX-07','PLG-01','DD 3456 BC','2026-12-09',1,65000,NULL,0,0,'AKTIF',NULL,0),('TRX-08','PLG-01','DD 2200 CC','2026-12-09',1,375000,NULL,0,0,'AKTIF',NULL,0),('TRX-09','PLG-01','DD 5678 DE','2026-12-09',1,120000,NULL,0,0,'AKTIF',NULL,0),('TRX-10','PLG-01','DD 2345 AB','2026-12-09',1,100000,NULL,0,0,'SELESAI','2026-12-09',0),('TRX-11','PLG-01','DD 2345 AB','2026-12-09',1,100000,'12/12',10,10000,'AKTIF',NULL,0);
/*!40000 ALTER TABLE `transaksi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'rental_bormmm'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-09 17:13:17
