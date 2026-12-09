package rental.service;

import rental.model.Kendaraan;
import rental.model.Pelanggan;
import rental.model.PromoDiskon;
import rental.model.TransaksiRental;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class RentalManager {
    private List<Kendaraan> daftarKendaraan = new ArrayList<>();
    private List<Pelanggan> daftarPelanggan = new ArrayList<>();
    private List<PromoDiskon> daftarPromo = new ArrayList<>();
    private List<TransaksiRental> daftarTransaksi = new ArrayList<>();

    private static <T> T findOrThrow(List<T> items, Predicate<T> matcher, String notFoundMessage) {
        for (T item : items) {
            if (matcher.test(item)) {
                return item;
            }
        }
        throw new IllegalArgumentException(notFoundMessage);
    }

    private static String generateNextId(String prefix, Predicate<String> exists) {
        int num = 1;
        while (true) {
            String candidate = String.format("%s-%02d", prefix, num);
            if (!exists.test(candidate)) {
                return candidate;
            }
            num++;
        }
    }

    public boolean loginAdmin(String username, String password) {
        return AuthService.validateAdmin(username, password);
    }

    public String getAdminFullName(String username) {
        return AuthService.getAdminFullName(username);
    }

    public boolean ubahPasswordAdmin(String username, String oldPass, String newPass) {
        return AuthService.updateAdminPassword(username, oldPass, newPass);
    }

    public void tambahKendaraan(Kendaraan k) {
        for (Kendaraan existing : daftarKendaraan) {
            if (existing.getNoPlat().equalsIgnoreCase(k.getNoPlat())) {
                throw new IllegalArgumentException("Nomor plat kendaraan sudah terdaftar!");
            }
        }
        RentalRepository.saveKendaraan(k);
        daftarKendaraan.add(k);
    }

    public void updateKendaraan(Kendaraan k) {
        RentalRepository.saveKendaraan(k);
    }

    public void tambahPelanggan(Pelanggan p) {
        for (Pelanggan existing : daftarPelanggan) {
            if (existing.getIdPelanggan().equalsIgnoreCase(p.getIdPelanggan())) {
                throw new IllegalArgumentException("ID Pelanggan sudah terdaftar!");
            }
        }
        RentalRepository.savePelanggan(p);
        daftarPelanggan.add(p);
    }

    public void updatePelanggan(Pelanggan p) {
        RentalRepository.savePelanggan(p);
    }

    public void tambahPromo(PromoDiskon promo) {
        for (PromoDiskon existing : daftarPromo) {
            if (existing.getKodePromo().equalsIgnoreCase(promo.getKodePromo())) {
                throw new IllegalArgumentException("Kode promo sudah terdaftar!");
            }
        }
        RentalRepository.savePromo(promo);
        daftarPromo.add(promo);
    }

    public void updatePromo(PromoDiskon promo) {
        RentalRepository.savePromo(promo);
    }

    public PromoDiskon cariPromo(String kodePromo) {
        return findOrThrow(
                daftarPromo,
                p -> p.getKodePromo().equalsIgnoreCase(kodePromo),
                "Promo dengan kode " + kodePromo + " tidak ditemukan."
        );
    }

    public void hapusPromo(String kodePromo) {
        PromoDiskon promo = cariPromo(kodePromo);
        RentalRepository.deletePromo(promo.getKodePromo());
        daftarPromo.remove(promo);
    }

    public List<PromoDiskon> getPromoBerlaku(LocalDate tanggal, int lamaSewa) {
        LocalDate tgl = (tanggal != null) ? tanggal : LocalDate.now();
        List<PromoDiskon> hasil = new ArrayList<>();
        for (PromoDiskon p : daftarPromo) {
            if (p.isBerlaku(tgl, lamaSewa)) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public PromoDiskon cariPromoTerbaik(LocalDate tanggal, int lamaSewa) {
        PromoDiskon terbaik = null;
        for (PromoDiskon p : getPromoBerlaku(tanggal, lamaSewa)) {
            if (terbaik == null || p.getDiskonPersen() > terbaik.getDiskonPersen()) {
                terbaik = p;
            }
        }
        return terbaik;
    }

    public PromoDiskon resolvePromo(String promoOption, LocalDate tanggal, int lamaSewa) {
        if (lamaSewa <= 0 || promoOption == null) {
            return null;
        }
        String opt = promoOption.trim();
        if (opt.isEmpty() || "NONE".equalsIgnoreCase(opt)) {
            return null;
        }
        LocalDate tgl = (tanggal != null) ? tanggal : LocalDate.now();
        if ("AUTO".equalsIgnoreCase(opt)) {
            return cariPromoTerbaik(tgl, lamaSewa);
        }
        try {
            PromoDiskon p = cariPromo(opt);
            return p.isBerlaku(tgl, lamaSewa) ? p : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public long hitungEstimasiNeto(Kendaraan k, int durasi, PromoDiskon promo) {
        if (k == null || durasi <= 0) {
            return 0L;
        }
        long kotor = k.getTarifPerHari() * durasi;
        long diskon = (promo != null) ? promo.hitungPotongan(kotor) : 0L;
        return Math.max(0L, kotor - diskon);
    }

    public TransaksiRental buatTransaksi(String idTrx, String idP, String noPlat, int lamaSewa, String promoOption) {
        for (TransaksiRental t : daftarTransaksi) {
            if (t.getIdTransaksi().equalsIgnoreCase(idTrx)) {
                throw new IllegalArgumentException("ID Transaksi sudah digunakan!");
            }
        }

        Pelanggan p = cariPelanggan(idP);
        Kendaraan k = cariKendaraan(noPlat);
        LocalDate hariIni = LocalDate.now();

        PromoDiskon promoDipakai;
        if ("NONE".equalsIgnoreCase(promoOption) || (promoOption != null && promoOption.trim().isEmpty())) {
            promoDipakai = null;
        } else if (promoOption == null || "AUTO".equalsIgnoreCase(promoOption)) {
            promoDipakai = cariPromoTerbaik(hariIni, lamaSewa);
        } else {
            promoDipakai = cariPromo(promoOption.trim());
            if (!promoDipakai.isBerlaku(hariIni, lamaSewa)) {
                throw new IllegalArgumentException("Promo " + promoDipakai.getKodePromo()
                        + " tidak berlaku pada tanggal/durasi sewa ini (Min. "
                        + promoDipakai.getMinHari() + " hari, periode " + promoDipakai.getPeriodeText() + ").");
            }
        }

        String kodePromo = promoDipakai != null ? promoDipakai.getKodePromo() : null;
        int diskonPersen = promoDipakai != null ? promoDipakai.getDiskonPersen() : 0;

        TransaksiRental trx = new TransaksiRental(idTrx, p, k, hariIni, lamaSewa,
                k.getTarifPerHari(), kodePromo, diskonPersen, true);
        trx.mulaiRental();
        try {
            RentalRepository.saveTransaksi(trx);
            daftarTransaksi.add(trx);
            return trx;
        } catch (RuntimeException e) {
            k.tandaiTersedia();
            throw e;
        }
    }

    public void updateTransaksi(TransaksiRental t) {
        RentalRepository.saveTransaksi(t);
    }

    public void prosesPengembalian(String idTrx, LocalDate tanggalKembali, long denda) {
        LocalDate tglKembaliEfektif = (tanggalKembali != null) ? tanggalKembali : LocalDate.now();
        TransaksiRental t = cariTransaksi(idTrx);
        LocalDate prevTglKembali = t.getTanggalKembaliAktual();
        long prevDenda = t.getDenda();
        long finalDenda = (denda < 0)
                ? t.hitungOtomatisDendaKeterlambatan(tglKembaliEfektif)
                : denda;
        t.prosesPengembalian(tglKembaliEfektif, finalDenda);
        try {
            RentalRepository.saveTransaksi(t);
        } catch (RuntimeException e) {
            t.muatStatusDariDb("AKTIF", prevTglKembali, prevDenda);
            throw e;
        }
    }

    public Kendaraan cariKendaraan(String noPlat) {
        return findOrThrow(
                daftarKendaraan,
                k -> k.getNoPlat().equalsIgnoreCase(noPlat),
                "Kendaraan dengan plat " + noPlat + " tidak ditemukan."
        );
    }

    public Pelanggan cariPelanggan(String id) {
        return findOrThrow(
                daftarPelanggan,
                p -> p.getIdPelanggan().equalsIgnoreCase(id),
                "Pelanggan dengan ID " + id + " tidak ditemukan."
        );
    }

    public void hapusKendaraan(String noPlat) {
        Kendaraan kendaraan = cariKendaraan(noPlat);
        if (!kendaraan.isTersedia()) {
            throw new IllegalStateException("Kendaraan sedang digunakan dan tidak dapat dihapus.");
        }
        for (TransaksiRental transaksi : daftarTransaksi) {
            if (transaksi.getKendaraan() == kendaraan) {
                throw new IllegalStateException("Kendaraan masih tercatat dalam riwayat transaksi.");
            }
        }
        RentalRepository.deleteKendaraan(noPlat);
        daftarKendaraan.remove(kendaraan);
    }

    public void hapusPelanggan(String idPelanggan) {
        Pelanggan pelanggan = cariPelanggan(idPelanggan);
        for (TransaksiRental transaksi : daftarTransaksi) {
            if (transaksi.getPelanggan() == pelanggan) {
                throw new IllegalStateException("Pelanggan masih tercatat dalam riwayat transaksi.");
            }
        }
        RentalRepository.deletePelanggan(idPelanggan);
        daftarPelanggan.remove(pelanggan);
    }

    public TransaksiRental cariTransaksi(String idTransaksi) {
        return findOrThrow(
                daftarTransaksi,
                t -> t.getIdTransaksi().equalsIgnoreCase(idTransaksi),
                "Transaksi dengan ID " + idTransaksi + " tidak ditemukan."
        );
    }

    public void hapusTransaksi(String idTransaksi) {
        TransaksiRental transaksi = cariTransaksi(idTransaksi);
        if (!"SELESAI".equals(transaksi.getStatus())) {
            throw new IllegalStateException("Transaksi aktif tidak dapat dihapus. Proses pengembalian terlebih dahulu.");
        }
        RentalRepository.deleteTransaksi(idTransaksi);
        daftarTransaksi.remove(transaksi);
    }

    public boolean loadFromDatabaseIfAvailable() {
        try {
            RentalRepository.LoadedData data = RentalRepository.loadAll();
            daftarKendaraan = data.kendaraan();
            daftarPelanggan = data.pelanggan();
            daftarPromo = data.promo();
            daftarTransaksi = data.transaksi();
            return true;
        } catch (SQLException | RuntimeException e) {
            return false;
        }
    }

    public List<Kendaraan> getDaftarKendaraan() { return daftarKendaraan; }
    public List<Pelanggan> getDaftarPelanggan() { return daftarPelanggan; }
    public List<PromoDiskon> getDaftarPromo() { return daftarPromo; }
    public List<TransaksiRental> getDaftarTransaksi() { return daftarTransaksi; }

    public long hitungTotalPendapatan() {
        long total = 0;
        for (TransaksiRental t : daftarTransaksi) {
            total += t.hitungTotal();
        }
        return total;
    }

    public int hitungKendaraanDisewa() {
        int count = 0;
        for (Kendaraan k : daftarKendaraan) {
            if (!k.isTersedia()) count++;
        }
        return count;
    }

    public int hitungKendaraanTersedia() {
        int count = 0;
        for (Kendaraan k : daftarKendaraan) {
            if (k.isTersedia()) count++;
        }
        return count;
    }

    public int hitungTransaksiAktif() {
        int count = 0;
        for (TransaksiRental t : daftarTransaksi) {
            if ("AKTIF".equals(t.getStatus())) count++;
        }
        return count;
    }

    public String generateNextPelangganId() {
        return generateNextId("PLG", candidate -> {
            for (Pelanggan p : daftarPelanggan) {
                if (p.getIdPelanggan().equalsIgnoreCase(candidate)) {
                    return true;
                }
            }
            return false;
        });
    }

    public String generateNextTransaksiId() {
        return generateNextId("TRX", candidate -> {
            for (TransaksiRental t : daftarTransaksi) {
                if (t.getIdTransaksi().equalsIgnoreCase(candidate)) {
                    return true;
                }
            }
            return false;
        });
    }
}
