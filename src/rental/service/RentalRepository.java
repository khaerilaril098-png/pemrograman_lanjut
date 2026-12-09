package rental.service;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import rental.model.Kendaraan;
import rental.model.Mobil;
import rental.model.Motor;
import rental.model.Pelanggan;
import rental.model.PromoDiskon;
import rental.model.TransaksiRental;

public final class RentalRepository {
    public record LoadedData(
            List<Kendaraan> kendaraan,
            List<Pelanggan> pelanggan,
            List<PromoDiskon> promo,
            List<TransaksiRental> transaksi
    ) {}

    private RentalRepository() {
    }

    public static LoadedData loadAll() throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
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
            DatabaseConnection.setLastConnectionError(e.getMessage());
            throw e;
        }
    }

    public static void saveKendaraan(Kendaraan k) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            saveKendaraanInternal(conn, k);
        } catch (Exception e) {
            throw DatabaseConnection.wrapDbWriteFailure(e);
        }
    }

    public static void deleteKendaraan(String noPlat) {
        DatabaseConnection.executeDelete("DELETE FROM kendaraan WHERE no_plat = ?", noPlat);
    }

    public static void savePelanggan(Pelanggan p) {
        String sql = "INSERT INTO pelanggan (id_pelanggan, nama, no_hp, nik, alamat) VALUES (?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE nama=?, no_hp=?, nik=?, alamat=?";
        String nik = Pelanggan.normalizeOptional(p.getNik());
        String alamat = Pelanggan.normalizeOptional(p.getAlamat());
        try (Connection conn = DatabaseConnection.getConnection();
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
            throw DatabaseConnection.wrapDbWriteFailure(e);
        }
    }

    public static void deletePelanggan(String idPelanggan) {
        DatabaseConnection.executeDelete("DELETE FROM pelanggan WHERE id_pelanggan = ?", idPelanggan);
    }

    public static void savePromo(PromoDiskon p) {
        String sql = "INSERT INTO promo (kode_promo, nama_promo, diskon_persen, min_hari, tanggal_mulai, tanggal_selesai, aktif) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE nama_promo=?, diskon_persen=?, min_hari=?, tanggal_mulai=?, tanggal_selesai=?, aktif=?";
        try (Connection conn = DatabaseConnection.getConnection();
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
            throw DatabaseConnection.wrapDbWriteFailure(e);
        }
    }

    public static void deletePromo(String kodePromo) {
        DatabaseConnection.executeDelete("DELETE FROM promo WHERE kode_promo = ?", kodePromo);
    }

    public static void saveTransaksi(TransaksiRental t) {
        String sql = "INSERT INTO transaksi (id_transaksi, id_pelanggan, no_plat, tanggal_mulai, lama_sewa, tarif_saat_sewa, kode_promo, diskon_persen, nominal_diskon, status, tanggal_kembali, denda) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE lama_sewa=?, tarif_saat_sewa=?, kode_promo=?, diskon_persen=?, nominal_diskon=?, status=?, tanggal_kembali=?, denda=?";
        try (Connection conn = DatabaseConnection.getConnection()) {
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
            throw DatabaseConnection.wrapDbWriteFailure(e);
        }
    }

    public static void deleteTransaksi(String idTransaksi) {
        DatabaseConnection.executeDelete("DELETE FROM transaksi WHERE id_transaksi = ?", idTransaksi);
    }

    private static List<Kendaraan> loadKendaraan(Connection conn) throws SQLException {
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

    private static List<Pelanggan> loadPelanggan(Connection conn) throws SQLException {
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

    private static List<PromoDiskon> loadPromo(Connection conn) throws SQLException {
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
}
