package rental.service;

import rental.model.Kendaraan;
import rental.model.Pelanggan;
import rental.model.TransaksiRental;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RentalManager {
    private List<Kendaraan> daftarKendaraan = new ArrayList<>();
    private List<Pelanggan> daftarPelanggan = new ArrayList<>();
    private List<TransaksiRental> daftarTransaksi = new ArrayList<>();

    public void tambahKendaraan(Kendaraan k) {
        for (Kendaraan existing : daftarKendaraan) {
            if (existing.getNoPlat().equalsIgnoreCase(k.getNoPlat())) {
                throw new IllegalArgumentException("Nomor plat kendaraan sudah terdaftar!");
            }
        }
        DatabaseHelper.saveKendaraan(k);
        daftarKendaraan.add(k);
    }

    public void updateKendaraan(Kendaraan k) {
        DatabaseHelper.saveKendaraan(k);
    }

    public void tambahPelanggan(Pelanggan p) {
        for (Pelanggan existing : daftarPelanggan) {
            if (existing.getIdPelanggan().equalsIgnoreCase(p.getIdPelanggan())) {
                throw new IllegalArgumentException("ID Pelanggan sudah terdaftar!");
            }
        }
        DatabaseHelper.savePelanggan(p);
        daftarPelanggan.add(p);
    }

    public void updatePelanggan(Pelanggan p) {
        DatabaseHelper.savePelanggan(p);
    }

    public TransaksiRental buatTransaksi(String idTrx, String idP, String noPlat, int lamaSewa) {
        for (TransaksiRental t : daftarTransaksi) {
            if (t.getIdTransaksi().equalsIgnoreCase(idTrx)) {
                throw new IllegalArgumentException("ID Transaksi sudah digunakan!");
            }
        }

        Pelanggan p = cariPelanggan(idP);
        Kendaraan k = cariKendaraan(noPlat);

        TransaksiRental trx = new TransaksiRental(idTrx, p, k, LocalDate.now(), lamaSewa);
        trx.mulaiRental();
        try {
            DatabaseHelper.saveTransaksi(trx);
            daftarTransaksi.add(trx);
            return trx;
        } catch (RuntimeException e) {
            k.tandaiTersedia();
            throw e;
        }
    }

    public void updateTransaksi(TransaksiRental t) {
        DatabaseHelper.saveTransaksi(t);
    }

    public void prosesPengembalian(String idTrx) {
        prosesPengembalian(idTrx, LocalDate.now(), -1L);
    }

    public void prosesPengembalian(String idTrx, LocalDate tanggalKembali, long denda) {
        LocalDate tglKembaliEfektif = (tanggalKembali != null) ? tanggalKembali : LocalDate.now();
        for (TransaksiRental t : daftarTransaksi) {
            if (t.getIdTransaksi().equalsIgnoreCase(idTrx)) {
                LocalDate prevTglKembali = t.getTanggalKembaliAktual();
                long prevDenda = t.getDenda();
                long finalDenda = (denda < 0)
                        ? t.hitungOtomatisDendaKeterlambatan(tglKembaliEfektif)
                        : denda;
                t.prosesPengembalian(tglKembaliEfektif, finalDenda);
                try {
                    DatabaseHelper.saveTransaksi(t);
                    return;
                } catch (RuntimeException e) {
                    t.muatStatusDariDb("AKTIF", prevTglKembali, prevDenda);
                    throw e;
                }
            }
        }
        throw new IllegalArgumentException("Transaksi tidak ditemukan.");
    }

    public Kendaraan cariKendaraan(String noPlat) {
        for (Kendaraan k : daftarKendaraan) {
            if (k.getNoPlat().equalsIgnoreCase(noPlat)) return k;
        }
        throw new IllegalArgumentException("Kendaraan dengan plat " + noPlat + " tidak ditemukan.");
    }

    public Pelanggan cariPelanggan(String id) {
        for (Pelanggan p : daftarPelanggan) {
            if (p.getIdPelanggan().equalsIgnoreCase(id)) return p;
        }
        throw new IllegalArgumentException("Pelanggan dengan ID " + id + " tidak ditemukan.");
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
        DatabaseHelper.deleteKendaraan(noPlat);
        daftarKendaraan.remove(kendaraan);
    }

    public void hapusPelanggan(String idPelanggan) {
        Pelanggan pelanggan = cariPelanggan(idPelanggan);
        for (TransaksiRental transaksi : daftarTransaksi) {
            if (transaksi.getPelanggan() == pelanggan) {
                throw new IllegalStateException("Pelanggan masih tercatat dalam riwayat transaksi.");
            }
        }
        DatabaseHelper.deletePelanggan(idPelanggan);
        daftarPelanggan.remove(pelanggan);
    }

    public TransaksiRental cariTransaksi(String idTransaksi) {
        for (TransaksiRental transaksi : daftarTransaksi) {
            if (transaksi.getIdTransaksi().equalsIgnoreCase(idTransaksi)) {
                return transaksi;
            }
        }
        throw new IllegalArgumentException("Transaksi dengan ID " + idTransaksi + " tidak ditemukan.");
    }

    public void hapusTransaksi(String idTransaksi) {
        TransaksiRental transaksi = cariTransaksi(idTransaksi);
        if (!"SELESAI".equals(transaksi.getStatus())) {
            throw new IllegalStateException("Transaksi aktif tidak dapat dihapus. Proses pengembalian terlebih dahulu.");
        }
        DatabaseHelper.deleteTransaksi(idTransaksi);
        daftarTransaksi.remove(transaksi);
    }

    public boolean loadFromDatabaseIfAvailable() {
        if (!DatabaseHelper.checkConnection()) return false;
        List<Kendaraan> kList = DatabaseHelper.loadKendaraan();
        List<Pelanggan> pList = DatabaseHelper.loadPelanggan();
        if (kList.isEmpty() && pList.isEmpty()) {
            return false;
        }
        daftarKendaraan = kList;
        daftarPelanggan = pList;
        daftarTransaksi = DatabaseHelper.loadTransaksi(this);
        return true;
    }

    public List<Kendaraan> getDaftarKendaraan() { return daftarKendaraan; }
    public List<Pelanggan> getDaftarPelanggan() { return daftarPelanggan; }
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

    public int hitungTransaksiAktif() {
        int count = 0;
        for (TransaksiRental t : daftarTransaksi) {
            if ("AKTIF".equals(t.getStatus())) count++;
        }
        return count;
    }

    public String generateNextPelangganId() {
        int num = daftarPelanggan.size() + 1;
        while (true) {
            String candidate = String.format("PLG-%02d", num);
            boolean exists = false;
            for (Pelanggan p : daftarPelanggan) {
                if (p.getIdPelanggan().equalsIgnoreCase(candidate)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) return candidate;
            num++;
        }
    }

    public String generateNextTransaksiId() {
        int num = daftarTransaksi.size() + 1;
        while (true) {
            String candidate = String.format("TRX-%02d", num);
            boolean exists = false;
            for (TransaksiRental t : daftarTransaksi) {
                if (t.getIdTransaksi().equalsIgnoreCase(candidate)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) return candidate;
            num++;
        }
    }
}
