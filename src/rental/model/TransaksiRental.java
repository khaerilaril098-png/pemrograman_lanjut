package rental.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public class TransaksiRental {
    private String idTransaksi;
    private Pelanggan pelanggan;
    private Kendaraan kendaraan;
    private LocalDate tanggalMulai;
    private int lamaSewa;
    private long tarifSaatSewa;
    private String kodePromo;
    private int diskonPersen;
    private long nominalDiskon;
    private String status; // "AKTIF" atau "SELESAI"
    private LocalDate tanggalKembaliAktual;
    private long denda;

    public TransaksiRental(String idTransaksi, Pelanggan pelanggan, Kendaraan kendaraan, LocalDate tanggalMulai, int lamaSewa,
                           long tarifSaatSewa, boolean checkAvailability) {
        this(idTransaksi, pelanggan, kendaraan, tanggalMulai, lamaSewa, tarifSaatSewa, null, 0, checkAvailability);
    }

    public TransaksiRental(String idTransaksi, Pelanggan pelanggan, Kendaraan kendaraan, LocalDate tanggalMulai, int lamaSewa,
                           long tarifSaatSewa, String kodePromo, int diskonPersen, boolean checkAvailability) {
        if (idTransaksi == null || idTransaksi.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Transaksi wajib diisi.");
        }
        if (pelanggan == null || kendaraan == null) {
            throw new IllegalArgumentException("Pelanggan dan Kendaraan wajib diisi.");
        }
        if (tanggalMulai == null) {
            throw new IllegalArgumentException("Tanggal mulai sewa wajib diisi.");
        }
        if (lamaSewa <= 0) {
            throw new IllegalArgumentException("Lama sewa harus lebih dari 0 hari.");
        }
        if (checkAvailability && !kendaraan.isTersedia()) {
            throw new IllegalArgumentException("Kendaraan sedang digunakan!");
        }
        this.idTransaksi = idTransaksi.trim();
        this.pelanggan = pelanggan;
        this.kendaraan = kendaraan;
        this.tanggalMulai = tanggalMulai;
        this.lamaSewa = lamaSewa;
        this.tarifSaatSewa = tarifSaatSewa > 0 ? tarifSaatSewa : kendaraan.getTarifPerHari();
        this.kodePromo = (kodePromo == null || kodePromo.trim().isEmpty()) ? null : kodePromo.trim();
        this.diskonPersen = Math.max(0, Math.min(90, diskonPersen));
        this.nominalDiskon = hitungNominalDiskon(this.tarifSaatSewa, this.lamaSewa, this.diskonPersen);
        this.status = "AKTIF";
        this.tanggalKembaliAktual = null;
        this.denda = 0L;
    }

    private static long hitungNominalDiskon(long tarif, int lama, int persen) {
        if (tarif <= 0 || lama <= 0 || persen <= 0) {
            return 0L;
        }
        return (tarif * lama * persen) / 100L;
    }

    public void mulaiRental() {
        this.kendaraan.tandaiDisewa();
        this.status = "AKTIF";
    }

    public void ubahLamaSewa(int lamaSewa) {
        if (!"AKTIF".equals(this.status)) {
            throw new IllegalStateException("Hanya transaksi aktif yang dapat diedit.");
        }
        if (lamaSewa <= 0) {
            throw new IllegalArgumentException("Lama sewa harus lebih dari 0 hari.");
        }
        this.lamaSewa = lamaSewa;
        this.nominalDiskon = hitungNominalDiskon(this.tarifSaatSewa, this.lamaSewa, this.diskonPersen);
    }

    public long hitungBiayaSewaKotor() {
        return tarifSaatSewa * lamaSewa;
    }

    public long hitungBiayaSewaPokok() {
        return Math.max(0L, hitungBiayaSewaKotor() - nominalDiskon);
    }

    public long estimasiBiayaPokok(int lamaHari) {
        if (lamaHari <= 0) {
            return 0L;
        }
        long kotor = tarifSaatSewa * lamaHari;
        return Math.max(0L, kotor - hitungNominalDiskon(tarifSaatSewa, lamaHari, diskonPersen));
    }

    public long hitungHariTerlambat(LocalDate tanggalKembali) {
        LocalDate rencanaKembali = getTanggalRencanaKembali();
        if (tanggalKembali != null && tanggalKembali.isAfter(rencanaKembali)) {
            return ChronoUnit.DAYS.between(rencanaKembali, tanggalKembali);
        }
        return 0L;
    }

    public long hitungOtomatisDendaKeterlambatan(LocalDate tanggalKembali) {
        return hitungHariTerlambat(tanggalKembali) * tarifSaatSewa;
    }

    public long hitungTotal() {
        return hitungBiayaSewaPokok() + denda;
    }

    public LocalDate getTanggalRencanaKembali() {
        return tanggalMulai.plusDays(lamaSewa);
    }

    public void prosesPengembalian(LocalDate tanggalKembali, long dendaAkhir) {
        if (!"AKTIF".equals(this.status)) {
            throw new IllegalStateException("Transaksi sudah selesai.");
        }
        this.status = "SELESAI";
        this.tanggalKembaliAktual = (tanggalKembali != null ? tanggalKembali : LocalDate.now());
        this.denda = Math.max(0L, dendaAkhir);
        this.kendaraan.tandaiTersedia();
    }

    public void muatStatusDariDb(String statusDb, LocalDate tglKembaliDb, long dendaDb) {
        this.status = (statusDb != null && !statusDb.trim().isEmpty())
                ? statusDb.trim().toUpperCase(Locale.ROOT)
                : "AKTIF";
        this.tanggalKembaliAktual = tglKembaliDb;
        this.denda = Math.max(0L, dendaDb);
        if ("AKTIF".equalsIgnoreCase(this.status)) {
            this.kendaraan.tandaiDisewa();
        }
    }

    public void muatPromoDariDb(String kodePromoDb, int diskonPersenDb, long nominalDiskonDb) {
        this.kodePromo = (kodePromoDb == null || kodePromoDb.trim().isEmpty()) ? null : kodePromoDb.trim();
        this.diskonPersen = Math.max(0, diskonPersenDb);
        this.nominalDiskon = Math.max(0L, nominalDiskonDb);
    }

    public String getIdTransaksi() { return idTransaksi; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public Kendaraan getKendaraan() { return kendaraan; }
    public LocalDate getTanggalMulai() { return tanggalMulai; }
    public int getLamaSewa() { return lamaSewa; }
    public long getTarifSaatSewa() { return tarifSaatSewa; }
    public String getKodePromo() { return kodePromo; }
    public int getDiskonPersen() { return diskonPersen; }
    public long getNominalDiskon() { return nominalDiskon; }
    public String getStatus() { return status; }
    public LocalDate getTanggalKembaliAktual() { return tanggalKembaliAktual; }
    public long getDenda() { return denda; }
}
