package rental.service;

import rental.model.Kendaraan;
import rental.model.Mobil;
import rental.model.Motor;
import rental.model.Pelanggan;
import rental.model.TransaksiRental;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/rental_bormmm?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private static boolean driverAvailable = false;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            driverAvailable = true;
        } catch (ClassNotFoundException e) {
            driverAvailable = false;
        }
    }

    public static Connection getConnection() throws SQLException {
        if (!driverAvailable) {
            throw new SQLException("Driver MySQL JDBC tidak ditemukan.");
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    public static boolean checkConnection() {
        if (!driverAvailable) return false;
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean validateAdmin(String username, String password) {
        if (!checkConnection()) {
            // Fallback default admin jika MySQL belum aktif
            return "admin".equalsIgnoreCase(username) && "admin123".equals(password);
        }

        String sql = "SELECT * FROM admin WHERE username = ? AND password = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            return "admin".equalsIgnoreCase(username) && "admin123".equals(password);
        }
    }

    public static String getAdminFullName(String username) {
        if (!checkConnection()) return "Administrator Bormmm";
        String sql = "SELECT nama_lengkap FROM admin WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("nama_lengkap");
                }
            }
        } catch (Exception ignored) {}
        return "Administrator Bormmm";
    }

    public static List<Kendaraan> loadKendaraan() {
        List<Kendaraan> list = new ArrayList<>();
        if (!checkConnection()) return list;

        String sql = "SELECT * FROM kendaraan";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String plat = rs.getString("no_plat");
                String jenis = rs.getString("jenis");
                String merk = rs.getString("merk");
                long tarif = rs.getLong("tarif_per_hari");
                int kursi = rs.getInt("jumlah_kursi");
                int mesin = rs.getInt("kapasitas_mesin");
                String transmisi = rs.getString("jenis_transmisi");
                boolean tersedia = rs.getInt("tersedia") == 1;

                Kendaraan k;
                if ("Mobil".equalsIgnoreCase(jenis)) {
                    k = new Mobil(plat, merk, tarif, kursi, transmisi);
                } else {
                    k = new Motor(plat, merk, tarif, mesin, transmisi);
                }
                if (!tersedia) {
                    k.tandaiDisewa();
                }
                list.add(k);
            }
        } catch (Exception e) {
            System.err.println("Gagal membaca kendaraan dari database: " + e.getMessage());
        }
        return list;
    }

    public static void saveKendaraan(Kendaraan k) {
        if (!checkConnection()) return;
        String sql = "INSERT INTO kendaraan (no_plat, jenis, merk, tarif_per_hari, jumlah_kursi, kapasitas_mesin, jenis_transmisi, tersedia) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE merk=?, tarif_per_hari=?, jumlah_kursi=?, kapasitas_mesin=?, jenis_transmisi=?, tersedia=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int kursi = (k instanceof Mobil) ? ((Mobil) k).getJumlahKursi() : 0;
            int mesin = (k instanceof Motor) ? ((Motor) k).getKapasitasMesin() : 0;
            String transmisi = (k instanceof Mobil) ? ((Mobil) k).getJenisTransmisi() : ((Motor) k).getJenisTransmisi();
            int statusInt = k.isTersedia() ? 1 : 0;

            ps.setString(1, k.getNoPlat());
            ps.setString(2, k.getJenis());
            ps.setString(3, k.getMerk());
            ps.setLong(4, k.getTarifPerHari());
            ps.setInt(5, kursi);
            ps.setInt(6, mesin);
            ps.setString(7, transmisi);
            ps.setInt(8, statusInt);

            ps.setString(9, k.getMerk());
            ps.setLong(10, k.getTarifPerHari());
            ps.setInt(11, kursi);
            ps.setInt(12, mesin);
            ps.setString(13, transmisi);
            ps.setInt(14, statusInt);

            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Gagal menyimpan kendaraan ke DB: " + e.getMessage());
        }
    }

    public static void deleteKendaraan(String noPlat) {
        if (!checkConnection()) return;
        String sql = "DELETE FROM kendaraan WHERE no_plat = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noPlat);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Gagal menghapus kendaraan dari DB: " + e.getMessage());
        }
    }

    public static List<Pelanggan> loadPelanggan() {
        List<Pelanggan> list = new ArrayList<>();
        if (!checkConnection()) return list;

        String sql = "SELECT * FROM pelanggan";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Pelanggan(
                        rs.getString("id_pelanggan"),
                        rs.getString("nama"),
                        rs.getString("no_hp")
                ));
            }
        } catch (Exception e) {
            System.err.println("Gagal membaca pelanggan dari DB: " + e.getMessage());
        }
        return list;
    }

    public static void savePelanggan(Pelanggan p) {
        if (!checkConnection()) return;
        String sql = "INSERT INTO pelanggan (id_pelanggan, nama, no_hp) VALUES (?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE nama=?, no_hp=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getIdPelanggan());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getNoHP());
            ps.setString(4, p.getNama());
            ps.setString(5, p.getNoHP());
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Gagal menyimpan pelanggan ke DB: " + e.getMessage());
        }
    }

    public static void deletePelanggan(String idPelanggan) {
        if (!checkConnection()) return;
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPelanggan);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Gagal menghapus pelanggan dari DB: " + e.getMessage());
        }
    }

    public static List<TransaksiRental> loadTransaksi(RentalManager manager) {
        List<TransaksiRental> list = new ArrayList<>();
        if (!checkConnection()) return list;

        String sql = "SELECT * FROM transaksi";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String idTrx = rs.getString("id_transaksi");
                String idP = rs.getString("id_pelanggan");
                String plat = rs.getString("no_plat");
                Date tgl = rs.getDate("tanggal_mulai");
                LocalDate ld = tgl != null ? tgl.toLocalDate() : LocalDate.now();
                int lama = rs.getInt("lama_sewa");
                String status = rs.getString("status");

                Pelanggan p = manager.cariPelanggan(idP);
                Kendaraan k = manager.cariKendaraan(plat);

                // Buat instance transaksi
                // Jika kendaraan sudah disewa oleh transaksi aktif, lewati pengecekan
                boolean origStatus = k.isTersedia();
                k.tandaiTersedia();
                TransaksiRental tr = new TransaksiRental(idTrx, p, k, ld, lama);
                if ("SELESAI".equalsIgnoreCase(status)) {
                    tr.prosesPengembalian();
                } else {
                    tr.mulaiRental();
                }
                list.add(tr);
            }
        } catch (Exception e) {
            System.err.println("Gagal membaca transaksi dari DB: " + e.getMessage());
        }
        return list;
    }

    public static void saveTransaksi(TransaksiRental t) {
        if (!checkConnection()) return;
        String sql = "INSERT INTO transaksi (id_transaksi, id_pelanggan, no_plat, tanggal_mulai, lama_sewa, tarif_saat_sewa, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE lama_sewa=?, status=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getIdTransaksi());
            ps.setString(2, t.getPelanggan().getIdPelanggan());
            ps.setString(3, t.getKendaraan().getNoPlat());
            ps.setDate(4, Date.valueOf(t.getTanggalMulai()));
            ps.setInt(5, t.getLamaSewa());
            ps.setLong(6, t.getTarifSaatSewa());
            ps.setString(7, t.getStatus());

            ps.setInt(8, t.getLamaSewa());
            ps.setString(9, t.getStatus());

            ps.executeUpdate();

            // Update status ketersediaan kendaraan
            saveKendaraan(t.getKendaraan());
        } catch (Exception e) {
            System.err.println("Gagal menyimpan transaksi ke DB: " + e.getMessage());
        }
    }

    public static void deleteTransaksi(String idTransaksi) {
        if (!checkConnection()) return;
        String sql = "DELETE FROM transaksi WHERE id_transaksi = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idTransaksi);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Gagal menghapus transaksi dari DB: " + e.getMessage());
        }
    }
}
