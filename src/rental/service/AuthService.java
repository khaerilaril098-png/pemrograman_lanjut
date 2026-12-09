package rental.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Locale;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class AuthService {
    private static final String PBKDF2_PREFIX = "pbkdf2$";
    private static final String PBKDF2_ALGO = "PBKDF2WithHmacSHA256";
    private static final int PBKDF2_ITERATIONS = 65536;
    private static final int PBKDF2_SALT_BYTES = 16;
    private static final int PBKDF2_KEY_BITS = 256;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private AuthService() {
    }

    public static boolean validateAdmin(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null) {
            return false;
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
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
        try (Connection conn = DatabaseConnection.getConnection()) {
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
            }
            DatabaseConnection.mirrorToSecondary(mirrorConn -> {
                try (PreparedStatement mps = mirrorConn.prepareStatement(sql)) {
                    mps.setString(1, hashedNew);
                    mps.setString(2, trimmedUser);
                    mps.executeUpdate();
                }
            });
            return true;
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyimpan perubahan password ke database MySQL: " + e.getMessage(), e);
        }
    }

    public static String getAdminFullName(String username) {
        String sql = "SELECT nama_lengkap FROM admin WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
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
                String upgradedHash = hashPassword(password);
                String upgradeSql = "UPDATE admin SET password = ? WHERE username = ?";
                try (PreparedStatement ups = conn.prepareStatement(upgradeSql)) {
                    ups.setString(1, upgradedHash);
                    ups.setString(2, trimmedUser);
                    ups.executeUpdate();
                } catch (SQLException ignored) {
                }
                DatabaseConnection.mirrorToSecondary(mirrorConn -> {
                    try (PreparedStatement mps = mirrorConn.prepareStatement(upgradeSql)) {
                        mps.setString(1, upgradedHash);
                        mps.setString(2, trimmedUser);
                        mps.executeUpdate();
                    }
                });
                return true;
            }
        }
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
}
