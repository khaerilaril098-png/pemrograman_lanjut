package rental.service;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import rental.config.AppConfig;
import rental.model.Kendaraan;
import rental.model.Mobil;
import rental.model.Motor;
import rental.model.Pelanggan;
import rental.model.TransaksiRental;

public class DatabaseHelper {
    private static final String DB_USER = AppConfig.getDbUser();
    private static final String DB_PASS = AppConfig.getDbPassword();

    private static volatile String activeDbUrl = null;
    private static volatile String activePort = null;
    private static volatile boolean gambarColumnEnsured = false;
    private static boolean driverAvailable = false;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            driverAvailable = true;
        } catch (ClassNotFoundException e) {
            driverAvailable = false;
        }
    }

    private static boolean isSchemaReady(Connection conn) {
        try (Statement st = conn.createStatement()) {
            st.executeQuery("SELECT 1 FROM kendaraan LIMIT 1");
            ensureGambarColumn(conn);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private static void ensureGambarColumn(Connection conn) {
        if (gambarColumnEnsured) {
            return;
        }
        try {
            DatabaseMetaData meta = conn.getMetaData();
            try (ResultSet rs = meta.getColumns(conn.getCatalog(), null, "kendaraan", "gambar")) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate("ALTER TABLE kendaraan ADD COLUMN gambar VARCHAR(255) DEFAULT NULL");
                    }
                }
            }
            gambarColumnEnsured = true;
        } catch (SQLException e) {
            System.err.println("Peringatan saat memeriksa kolom gambar: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        if (!driverAvailable) {
            throw new SQLException("Driver MySQL JDBC tidak ditemukan.");
        }

        if (activeDbUrl != null) {
            try {
                return DriverManager.getConnection(activeDbUrl, DB_USER, DB_PASS);
            } catch (SQLException ignored) {
                activeDbUrl = null;
                activePort = null;
            }
        }

        for (String port : AppConfig.getDbPorts()) {
            String candidateUrl = AppConfig.getDbUrl(port);
            Connection conn = null;
            try {
                conn = DriverManager.getConnection(candidateUrl, DB_USER, DB_PASS);
                if (isSchemaReady(conn)) {
                    activeDbUrl = candidateUrl;
                    activePort = port;
                    return conn;
                }
                conn.close();
            } catch (SQLException ignored) {
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException ignoredClose) {
                    }
                }
            }
        }

        throw new SQLException("Database MySQL siap pakai tidak ditemukan pada port: " + AppConfig.getDbPorts());
    }

    public static String getActivePort() {
        return activePort;
    }

    public static boolean checkConnection() {
        if (!driverAvailable) return false;
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean isDefaultAdmin(String username, String password) {
        return AppConfig.getDefaultAdminUser().equalsIgnoreCase(username)
                && AppConfig.getDefaultAdminPass().equals(password);
    }

    public static boolean validateAdmin(String username, String password) {
        if (!checkConnection()) {
            // Fallback default admin jika MySQL belum aktif
            return isDefaultAdmin(username, password);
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
            return isDefaultAdmin(username, password);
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
                String gambar = rs.getString("gambar");

                Kendaraan k;
                if ("Mobil".equalsIgnoreCase(jenis)) {
                    k = new Mobil(plat, merk, tarif, kursi, transmisi);
                } else {
                    k = new Motor(plat, merk, tarif, mesin, transmisi);
                }
                k.setGambarPath(gambar);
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
        String sql = "INSERT INTO kendaraan (no_plat, jenis, merk, tarif_per_hari, jumlah_kursi, kapasitas_mesin, jenis_transmisi, tersedia, gambar) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE merk=?, tarif_per_hari=?, jumlah_kursi=?, kapasitas_mesin=?, jenis_transmisi=?, tersedia=?, gambar=?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            int kursi = (k instanceof Mobil) ? ((Mobil) k).getJumlahKursi() : 0;
            int mesin = (k instanceof Motor) ? ((Motor) k).getKapasitasMesin() : 0;
            String transmisi = (k instanceof Mobil) ? ((Mobil) k).getJenisTransmisi() : ((Motor) k).getJenisTransmisi();
            int statusInt = k.isTersedia() ? 1 : 0;
            String gambar = k.getGambarPath();

            ps.setString(1, k.getNoPlat());
            ps.setString(2, k.getJenis());
            ps.setString(3, k.getMerk());
            ps.setLong(4, k.getTarifPerHari());
            ps.setInt(5, kursi);
            ps.setInt(6, mesin);
            ps.setString(7, transmisi);
            ps.setInt(8, statusInt);
            ps.setString(9, gambar);

            ps.setString(10, k.getMerk());
            ps.setLong(11, k.getTarifPerHari());
            ps.setInt(12, kursi);
            ps.setInt(13, mesin);
            ps.setString(14, transmisi);
            ps.setInt(15, statusInt);
            ps.setString(16, gambar);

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
