package rental.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import rental.config.AppConfig;
import rental.model.Kendaraan;
import rental.model.Mobil;
import rental.model.Motor;
import rental.model.Pelanggan;
import rental.model.PromoDiskon;
import rental.model.TransaksiRental;

public class DatabaseHelper {
    private static final String DB_USER = AppConfig.getDbUser();
    private static final String DB_PASS = AppConfig.getDbPassword();

    private static final String PBKDF2_PREFIX = "pbkdf2$";
    private static final String PBKDF2_ALGO = "PBKDF2WithHmacSHA256";
    private static final int PBKDF2_ITERATIONS = 65536;
    private static final int PBKDF2_SALT_BYTES = 16;
    private static final int PBKDF2_KEY_BITS = 256;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final String[][] REQUIRED_COLUMNS = {
        {"kendaraan", "gambar", "ALTER TABLE kendaraan ADD COLUMN gambar VARCHAR(255) DEFAULT NULL"},
        {"pelanggan", "nik", "ALTER TABLE pelanggan ADD COLUMN nik VARCHAR(30) DEFAULT '-'"},
        {"pelanggan", "alamat", "ALTER TABLE pelanggan ADD COLUMN alamat VARCHAR(255) DEFAULT '-'"},
        {"transaksi", "tanggal_kembali", "ALTER TABLE transaksi ADD COLUMN tanggal_kembali DATE DEFAULT NULL"},
        {"transaksi", "denda", "ALTER TABLE transaksi ADD COLUMN denda BIGINT NOT NULL DEFAULT 0"},
        {"transaksi", "kode_promo", "ALTER TABLE transaksi ADD COLUMN kode_promo VARCHAR(30) DEFAULT NULL"},
        {"transaksi", "diskon_persen", "ALTER TABLE transaksi ADD COLUMN diskon_persen INT NOT NULL DEFAULT 0"},
        {"transaksi", "nominal_diskon", "ALTER TABLE transaksi ADD COLUMN nominal_diskon BIGINT NOT NULL DEFAULT 0"}
    };

    private static volatile String activeDbUrl = null;
    private static volatile String activePort = null;
    private static volatile String lastConnectionError = null;
    private static volatile boolean schemaColumnsEnsured = false;

    public record LoadedData(
            List<Kendaraan> kendaraan,
            List<Pelanggan> pelanggan,
            List<PromoDiskon> promo,
            List<TransaksiRental> transaksi
    ) {}

    private static boolean isSchemaReady(Connection conn) {
        String[] requiredTables = {"kendaraan", "pelanggan", "transaksi", "admin"};
        try (Statement st = conn.createStatement()) {
            for (String table : requiredTables) {
                try (ResultSet rs = st.executeQuery("SELECT 1 FROM " + table + " LIMIT 1")) {
                    // Verifikasi keberadaan tabel dan tutup ResultSet segera
                }
            }
            ensureSchemaColumns(conn);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private static void ensureSchemaColumns(Connection conn) {
        if (schemaColumnsEnsured) {
            return;
        }
        try {
            DatabaseMetaData meta = conn.getMetaData();
            String catalog = conn.getCatalog();
            for (String[] col : REQUIRED_COLUMNS) {
                ensureColumn(conn, meta, catalog, col[0], col[1], col[2]);
            }
            ensurePromoTable(conn);
            schemaColumnsEnsured = true;
        } catch (SQLException e) {
            System.err.println("Peringatan saat migrasi kolom skema: " + e.getMessage());
        }
    }

    private static boolean columnExists(DatabaseMetaData meta, String catalog, String tableName, String columnName) throws SQLException {
        try (ResultSet rs = meta.getColumns(catalog, null, tableName, columnName)) {
            if (rs.next()) {
                return true;
            }
        }
        try (ResultSet rs = meta.getColumns(catalog, null, tableName.toUpperCase(Locale.ROOT), columnName.toUpperCase(Locale.ROOT))) {
            return rs.next();
        }
    }

    private static void ensureColumn(Connection conn, DatabaseMetaData meta, String catalog,
                                     String tableName, String columnName, String alterSql) throws SQLException {
        if (!columnExists(meta, catalog, tableName, columnName)) {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate(alterSql);
            }
        }
    }

    private static void ensurePromoTable(Connection conn) throws SQLException {
        String createSql = "CREATE TABLE IF NOT EXISTS `promo` (" +
                "`kode_promo` VARCHAR(30) NOT NULL PRIMARY KEY," +
                "`nama_promo` VARCHAR(100) NOT NULL," +
                "`diskon_persen` INT NOT NULL," +
                "`min_hari` INT NOT NULL DEFAULT 1," +
                "`tanggal_mulai` DATE NOT NULL," +
                "`tanggal_selesai` DATE NOT NULL," +
                "`aktif` TINYINT(1) NOT NULL DEFAULT 1" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(createSql);
        }
    }

    private static Connection getConnection() throws SQLException {
        if (activeDbUrl != null) {
            try {
                Connection conn = DriverManager.getConnection(activeDbUrl, DB_USER, DB_PASS);
                if (!schemaColumnsEnsured) {
                    ensureSchemaColumns(conn);
                }
                lastConnectionError = null;
                return conn;
            } catch (SQLException ignored) {
                activeDbUrl = null;
                activePort = null;
            }
        }

        List<String> attemptErrors = new ArrayList<>();
        for (String port : AppConfig.getDbPorts()) {
            String candidateUrl = AppConfig.getDbUrl(port);
            Connection conn = null;
            try {
                conn = DriverManager.getConnection(candidateUrl, DB_USER, DB_PASS);
                if (isSchemaReady(conn)) {
                    activeDbUrl = candidateUrl;
                    activePort = port;
                    lastConnectionError = null;
                    return conn;
                }
                attemptErrors.add("port " + port + " (terhubung, tetapi tabel skema belum lengkap)");
                conn.close();
            } catch (SQLException e) {
                attemptErrors.add("port " + port + " (" + e.getMessage() + ")");
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException ignoredClose) {
                    }
                }
            }
        }

        String detail = "Database MySQL siap pakai tidak ditemukan pada port " + AppConfig.getDbPorts()
                + ": " + String.join("; ", attemptErrors);
        lastConnectionError = detail;
        System.err.println("[DatabaseHelper] " + detail);
        throw new SQLException(detail);
    }

    public static String getActivePort() {
        return activePort;
    }

    public static String getLastConnectionError() {
        return lastConnectionError;
    }

    private static RuntimeException wrapDbWriteFailure(Exception e) {
        return new IllegalStateException("Gagal menyimpan perubahan ke database MySQL: " + e.getMessage(), e);
    }

    private static String hashPassword(String plain) {
        if (plain == null) {
            throw new IllegalArgumentException("Password tidak boleh null.");
        }
        byte[] salt = new byte[PBKDF2_SALT_BYTES];
        SECURE_RANDOM.nextBytes(salt);
        byte[] derived = pbkdf2(plain.toCharArray(), salt);
        Base64.Encoder encoder = Base64.getEncoder();
        return PBKDF2_PREFIX + encoder.encodeToString(salt) + "$" + encoder.encodeToString(derived);
    }

    private static byte[] pbkdf2(char[] password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS);
            try {
                SecretKeyFactory skf = SecretKeyFactory.getInstance(PBKDF2_ALGO);
                return skf.generateSecret(spec).getEncoded();
            } finally {
                spec.clearPassword();
            }
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Algoritma PBKDF2 tidak tersedia.", e);
        }
    }

    private static boolean verifyPbkdf2(String plain, String stored) {
        String body = stored.substring(PBKDF2_PREFIX.length());
        int sep = body.indexOf('$');
        if (sep <= 0 || sep == body.length() - 1) {
            return false;
        }
        try {
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] salt = decoder.decode(body.substring(0, sep));
            byte[] expected = decoder.decode(body.substring(sep + 1));
            byte[] actual = pbkdf2(plain.toCharArray(), salt);
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static String legacySha256Hex(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                int v = b & 0xff;
                if (v < 16) {
                    hex.append('0');
                }
                hex.append(Integer.toHexString(v));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma SHA-256 tidak tersedia.", e);
        }
    }

    private static boolean validateAdmin(Connection conn, String trimmedUser, String password) throws SQLException {
        String sql = "SELECT password FROM admin WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trimmedUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return false;
                }
                String storedPass = rs.getString("password");
                if (storedPass == null) {
                    return false;
                }
                if (storedPass.startsWith(PBKDF2_PREFIX)) {
                    return verifyPbkdf2(password, storedPass);
                }

                boolean matchesLegacySha = MessageDigest.isEqual(
                        storedPass.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8),
                        legacySha256Hex(password).getBytes(StandardCharsets.UTF_8)
                );
                boolean matchesPlain = MessageDigest.isEqual(
                        storedPass.getBytes(StandardCharsets.UTF_8),
                        password.getBytes(StandardCharsets.UTF_8)
                );
                if (!matchesLegacySha && !matchesPlain) {
                    return false;
                }

                // Auto-upgrade hash SHA-256 lawas / plain-text ke PBKDF2 bersalt
                String upgradeSql = "UPDATE admin SET password = ? WHERE username = ?";
                try (PreparedStatement ups = conn.prepareStatement(upgradeSql)) {
                    ups.setString(1, hashPassword(password));
                    ups.setString(2, trimmedUser);
                    ups.executeUpdate();
                } catch (SQLException ignored) {
                }
                return true;
            }
        }
    }

    public static boolean validateAdmin(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null) {
            return false;
        }
        try (Connection conn = getConnection()) {
            return validateAdmin(conn, username.trim(), password);
        } catch (SQLException e) {
            throw new IllegalStateException("Koneksi database MySQL tidak aktif. Pastikan Docker/MySQL sudah berjalan.\nDetail: " + e.getMessage(), e);
        }
    }

    public static boolean updateAdminPassword(String username, String oldPassword, String newPassword) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username admin tidak valid.");
        }
        if (oldPassword == null || oldPassword.isEmpty()) {
            throw new IllegalArgumentException("Password lama wajib diisi.");
        }
        if (newPassword == null || newPassword.trim().length() < 4) {
            throw new IllegalArgumentException("Password baru minimal 4 karakter.");
        }

        String trimmedUser = username.trim();
        try (Connection conn = getConnection()) {
            if (!validateAdmin(conn, trimmedUser, oldPassword)) {
                throw new IllegalArgumentException("Password lama tidak sesuai.");
            }
            String hashedNew = hashPassword(newPassword.trim());
            String sql = "UPDATE admin SET password = ? WHERE username = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, hashedNew);
                ps.setString(2, trimmedUser);
                int updated = ps.executeUpdate();
                if (updated <= 0) {
                    throw new IllegalStateException("Akun admin '" + trimmedUser + "' tidak ditemukan di database.");
                }
                return true;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan perubahan password ke database MySQL: " + e.getMessage(), e);
        }
    }

    public static String getAdminFullName(String username) {
        String sql = "SELECT nama_lengkap FROM admin WHERE username = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String nama = rs.getString("nama_lengkap");
                    if (nama != null && !nama.trim().isEmpty()) {
                        return nama;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return "Administrator Rental Bormmm";
    }

    public static LoadedData loadAll() throws SQLException {
        try (Connection conn = getConnection()) {
            List<Kendaraan> kendaraan = loadKendaraan(conn);
            List<Pelanggan> pelanggan = loadPelanggan(conn);
            List<PromoDiskon> promo = loadPromo(conn);

            Map<String, Pelanggan> pelangganById = new HashMap<>(pelanggan.size() * 2);
            for (Pelanggan p : pelanggan) {
                pelangganById.put(p.getIdPelanggan().toUpperCase(Locale.ROOT), p);
            }
            Map<String, Kendaraan> kendaraanByPlat = new HashMap<>(kendaraan.size() * 2);
            for (Kendaraan k : kendaraan) {
                kendaraanByPlat.put(k.getNoPlat().toUpperCase(Locale.ROOT), k);
            }

            List<TransaksiRental> transaksi = loadTransaksi(conn, pelangganById, kendaraanByPlat);
            return new LoadedData(kendaraan, pelanggan, promo, transaksi);
        } catch (SQLException | RuntimeException e) {
            lastConnectionError = e.getMessage();
            throw e;
        }
    }

    public static List<Kendaraan> loadKendaraan() {
        try (Connection conn = getConnection()) {
            return loadKendaraan(conn);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca kendaraan dari database: " + e.getMessage(), e);
        }
    }

    public static List<Kendaraan> loadKendaraan(Connection conn) throws SQLException {
        List<Kendaraan> list = new ArrayList<>();
        String sql = "SELECT * FROM kendaraan";
        try (Statement stmt = conn.createStatement();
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

                Kendaraan k = "Mobil".equalsIgnoreCase(jenis)
                        ? new Mobil(plat, merk, tarif, kursi, transmisi)
                        : new Motor(plat, merk, tarif, mesin, transmisi);
                k.setGambarPath(gambar);
                if (!tersedia) {
                    k.tandaiDisewa();
                }
                list.add(k);
            }
        }
        return list;
    }

    public static void saveKendaraan(Kendaraan k) {
        try (Connection conn = getConnection()) {
            saveKendaraanInternal(conn, k);
        } catch (Exception e) {
            throw wrapDbWriteFailure(e);
        }
    }

    private static void saveKendaraanInternal(Connection conn, Kendaraan k) throws SQLException {
        String sql = "INSERT INTO kendaraan (no_plat, jenis, merk, tarif_per_hari, jumlah_kursi, kapasitas_mesin, jenis_transmisi, tersedia, gambar) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE merk=?, tarif_per_hari=?, jumlah_kursi=?, kapasitas_mesin=?, jenis_transmisi=?, tersedia=?, gambar=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            int kursi = 0;
            int mesin = 0;
            if (k instanceof Mobil m) {
                kursi = m.getJumlahKursi();
            } else if (k instanceof Motor m) {
                mesin = m.getKapasitasMesin();
            }
            String transmisi = k.getJenisTransmisi();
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
        }
    }

    private static void executeDelete(String sql, String key) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.executeUpdate();
        } catch (Exception e) {
            throw wrapDbWriteFailure(e);
        }
    }

    public static void deleteKendaraan(String noPlat) {
        executeDelete("DELETE FROM kendaraan WHERE no_plat = ?", noPlat);
    }

    public static List<Pelanggan> loadPelanggan() {
        try (Connection conn = getConnection()) {
            return loadPelanggan(conn);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca pelanggan dari DB: " + e.getMessage(), e);
        }
    }

    public static List<Pelanggan> loadPelanggan(Connection conn) throws SQLException {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Pelanggan(
                        rs.getString("id_pelanggan"),
                        rs.getString("nama"),
                        rs.getString("no_hp"),
                        Pelanggan.normalizeOptional(rs.getString("nik")),
                        Pelanggan.normalizeOptional(rs.getString("alamat"))
                ));
            }
        }
        return list;
    }

    public static void savePelanggan(Pelanggan p) {
        String sql = "INSERT INTO pelanggan (id_pelanggan, nama, no_hp, nik, alamat) VALUES (?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE nama=?, no_hp=?, nik=?, alamat=?";
        String nik = Pelanggan.normalizeOptional(p.getNik());
        String alamat = Pelanggan.normalizeOptional(p.getAlamat());
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getIdPelanggan());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getNoHP());
            ps.setString(4, nik);
            ps.setString(5, alamat);
            ps.setString(6, p.getNama());
            ps.setString(7, p.getNoHP());
            ps.setString(8, nik);
            ps.setString(9, alamat);
            ps.executeUpdate();
        } catch (Exception e) {
            throw wrapDbWriteFailure(e);
        }
    }

    public static void deletePelanggan(String idPelanggan) {
        executeDelete("DELETE FROM pelanggan WHERE id_pelanggan = ?", idPelanggan);
    }

    public static List<TransaksiRental> loadTransaksi(RentalManager manager) {
        try (Connection conn = getConnection()) {
            Map<String, Pelanggan> pelangganById = new HashMap<>();
            for (Pelanggan p : manager.getDaftarPelanggan()) {
                pelangganById.put(p.getIdPelanggan().toUpperCase(Locale.ROOT), p);
            }
            Map<String, Kendaraan> kendaraanByPlat = new HashMap<>();
            for (Kendaraan k : manager.getDaftarKendaraan()) {
                kendaraanByPlat.put(k.getNoPlat().toUpperCase(Locale.ROOT), k);
            }
            return loadTransaksi(conn, pelangganById, kendaraanByPlat);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca transaksi dari DB: " + e.getMessage(), e);
        }
    }

    private static List<TransaksiRental> loadTransaksi(Connection conn,
                                                       Map<String, Pelanggan> pelangganById,
                                                       Map<String, Kendaraan> kendaraanByPlat) throws SQLException {
        List<TransaksiRental> list = new ArrayList<>();
        String sql = "SELECT * FROM transaksi";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String idTrx = rs.getString("id_transaksi");
                String idP = rs.getString("id_pelanggan");
                String plat = rs.getString("no_plat");
                Date tgl = rs.getDate("tanggal_mulai");
                LocalDate ld = tgl != null ? tgl.toLocalDate() : LocalDate.now();
                int lama = rs.getInt("lama_sewa");
                long tarifSaatSewa = rs.getLong("tarif_saat_sewa");
                String status = rs.getString("status");
                String kodePromo = rs.getString("kode_promo");
                int diskonPersen = rs.getInt("diskon_persen");
                long nominalDiskon = rs.getLong("nominal_diskon");
                Date tglKembaliSql = rs.getDate("tanggal_kembali");
                LocalDate tglKembali = tglKembaliSql != null ? tglKembaliSql.toLocalDate() : null;
                long denda = rs.getLong("denda");

                Pelanggan p = idP != null ? pelangganById.get(idP.toUpperCase(Locale.ROOT)) : null;
                if (p == null) {
                    throw new IllegalStateException("Data pelanggan '" + idP + "' untuk transaksi '" + idTrx + "' tidak ditemukan.");
                }
                Kendaraan k = plat != null ? kendaraanByPlat.get(plat.toUpperCase(Locale.ROOT)) : null;
                if (k == null) {
                    throw new IllegalStateException("Data kendaraan '" + plat + "' untuk transaksi '" + idTrx + "' tidak ditemukan.");
                }

                TransaksiRental tr = new TransaksiRental(idTrx, p, k, ld, lama, tarifSaatSewa, false);
                tr.muatPromoDariDb(kodePromo, diskonPersen, nominalDiskon);
                tr.muatStatusDariDb(status, tglKembali, denda);
                list.add(tr);
            }
        }
        return list;
    }

    private static void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value != null) {
            ps.setString(index, value);
        } else {
            ps.setNull(index, Types.VARCHAR);
        }
    }

    private static void setNullableDate(PreparedStatement ps, int index, LocalDate value) throws SQLException {
        if (value != null) {
            ps.setDate(index, Date.valueOf(value));
        } else {
            ps.setNull(index, Types.DATE);
        }
    }

    public static void saveTransaksi(TransaksiRental t) {
        String sql = "INSERT INTO transaksi (id_transaksi, id_pelanggan, no_plat, tanggal_mulai, lama_sewa, tarif_saat_sewa, kode_promo, diskon_persen, nominal_diskon, status, tanggal_kembali, denda) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE lama_sewa=?, tarif_saat_sewa=?, kode_promo=?, diskon_persen=?, nominal_diskon=?, status=?, tanggal_kembali=?, denda=?";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, t.getIdTransaksi());
                    ps.setString(2, t.getPelanggan().getIdPelanggan());
                    ps.setString(3, t.getKendaraan().getNoPlat());
                    ps.setDate(4, Date.valueOf(t.getTanggalMulai()));
                    ps.setInt(5, t.getLamaSewa());
                    ps.setLong(6, t.getTarifSaatSewa());
                    setNullableString(ps, 7, t.getKodePromo());
                    ps.setInt(8, t.getDiskonPersen());
                    ps.setLong(9, t.getNominalDiskon());
                    ps.setString(10, t.getStatus());
                    setNullableDate(ps, 11, t.getTanggalKembaliAktual());
                    ps.setLong(12, t.getDenda());

                    ps.setInt(13, t.getLamaSewa());
                    ps.setLong(14, t.getTarifSaatSewa());
                    setNullableString(ps, 15, t.getKodePromo());
                    ps.setInt(16, t.getDiskonPersen());
                    ps.setLong(17, t.getNominalDiskon());
                    ps.setString(18, t.getStatus());
                    setNullableDate(ps, 19, t.getTanggalKembaliAktual());
                    ps.setLong(20, t.getDenda());

                    ps.executeUpdate();
                }
                saveKendaraanInternal(conn, t.getKendaraan());
                conn.commit();
            } catch (Exception inner) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
                throw inner;
            }
        } catch (Exception e) {
            throw wrapDbWriteFailure(e);
        }
    }

    public static List<PromoDiskon> loadPromo() {
        try (Connection conn = getConnection()) {
            return loadPromo(conn);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal membaca promo dari database: " + e.getMessage(), e);
        }
    }

    public static List<PromoDiskon> loadPromo(Connection conn) throws SQLException {
        List<PromoDiskon> list = new ArrayList<>();
        String sql = "SELECT * FROM promo ORDER BY tanggal_mulai ASC, min_hari ASC";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Date dMulai = rs.getDate("tanggal_mulai");
                Date dSelesai = rs.getDate("tanggal_selesai");
                list.add(new PromoDiskon(
                        rs.getString("kode_promo"),
                        rs.getString("nama_promo"),
                        rs.getInt("diskon_persen"),
                        rs.getInt("min_hari"),
                        dMulai != null ? dMulai.toLocalDate() : LocalDate.now(),
                        dSelesai != null ? dSelesai.toLocalDate() : LocalDate.now(),
                        rs.getInt("aktif") == 1
                ));
            }
        }
        return list;
    }

    public static void savePromo(PromoDiskon p) {
        String sql = "INSERT INTO promo (kode_promo, nama_promo, diskon_persen, min_hari, tanggal_mulai, tanggal_selesai, aktif) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE nama_promo=?, diskon_persen=?, min_hari=?, tanggal_mulai=?, tanggal_selesai=?, aktif=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getKodePromo());
            ps.setString(2, p.getNamaPromo());
            ps.setInt(3, p.getDiskonPersen());
            ps.setInt(4, p.getMinHari());
            ps.setDate(5, Date.valueOf(p.getTanggalMulai()));
            ps.setDate(6, Date.valueOf(p.getTanggalSelesai()));
            ps.setInt(7, p.isAktif() ? 1 : 0);

            ps.setString(8, p.getNamaPromo());
            ps.setInt(9, p.getDiskonPersen());
            ps.setInt(10, p.getMinHari());
            ps.setDate(11, Date.valueOf(p.getTanggalMulai()));
            ps.setDate(12, Date.valueOf(p.getTanggalSelesai()));
            ps.setInt(13, p.isAktif() ? 1 : 0);
            ps.executeUpdate();
        } catch (Exception e) {
            throw wrapDbWriteFailure(e);
        }
    }

    public static void deletePromo(String kodePromo) {
        executeDelete("DELETE FROM promo WHERE kode_promo = ?", kodePromo);
    }

    public static void deleteTransaksi(String idTransaksi) {
        executeDelete("DELETE FROM transaksi WHERE id_transaksi = ?", idTransaksi);
    }
}
