package rental.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Merepresentasikan aturan diskon/promo rental kendaraan yang berlaku
 * dalam rentang tanggal tertentu dan/atau syarat durasi sewa minimum.
 */
public class PromoDiskon {
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));

    private String kodePromo;
    private String namaPromo;
    private int diskonPersen;
    private int minHari;
    private LocalDate tanggalMulai;
    private LocalDate tanggalSelesai;
    private boolean aktif;

    public PromoDiskon(String kodePromo, String namaPromo, int diskonPersen, int minHari,
                       LocalDate tanggalMulai, LocalDate tanggalSelesai, boolean aktif) {
        if (kodePromo == null || kodePromo.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode promo wajib diisi.");
        }
        if (namaPromo == null || namaPromo.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama promo wajib diisi.");
        }
        if (diskonPersen <= 0 || diskonPersen > 90) {
            throw new IllegalArgumentException("Persentase diskon harus berada di antara 1% hingga 90%.");
        }
        if (minHari <= 0) {
            throw new IllegalArgumentException("Minimal lama sewa harus lebih dari 0 hari.");
        }
        if (tanggalMulai == null || tanggalSelesai == null) {
            throw new IllegalArgumentException("Tanggal mulai dan tanggal selesai promo wajib diisi.");
        }
        if (tanggalSelesai.isBefore(tanggalMulai)) {
            throw new IllegalArgumentException("Tanggal selesai tidak boleh lebih awal dari tanggal mulai.");
        }

        this.kodePromo = kodePromo.trim().toUpperCase(Locale.ROOT);
        this.namaPromo = namaPromo.trim();
        this.diskonPersen = diskonPersen;
        this.minHari = minHari;
        this.tanggalMulai = tanggalMulai;
        this.tanggalSelesai = tanggalSelesai;
        this.aktif = aktif;
    }

    public void ubahData(String namaPromo, int diskonPersen, int minHari,
                         LocalDate tanggalMulai, LocalDate tanggalSelesai, boolean aktif) {
        if (namaPromo == null || namaPromo.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama promo wajib diisi.");
        }
        if (diskonPersen <= 0 || diskonPersen > 90) {
            throw new IllegalArgumentException("Persentase diskon harus berada di antara 1% hingga 90%.");
        }
        if (minHari <= 0) {
            throw new IllegalArgumentException("Minimal lama sewa harus lebih dari 0 hari.");
        }
        if (tanggalMulai == null || tanggalSelesai == null) {
            throw new IllegalArgumentException("Tanggal mulai dan tanggal selesai promo wajib diisi.");
        }
        if (tanggalSelesai.isBefore(tanggalMulai)) {
            throw new IllegalArgumentException("Tanggal selesai tidak boleh lebih awal dari tanggal mulai.");
        }

        this.namaPromo = namaPromo.trim();
        this.diskonPersen = diskonPersen;
        this.minHari = minHari;
        this.tanggalMulai = tanggalMulai;
        this.tanggalSelesai = tanggalSelesai;
        this.aktif = aktif;
    }

    public boolean isDalamPeriode(LocalDate tanggal) {
        if (tanggal == null) {
            return false;
        }
        return !tanggal.isBefore(tanggalMulai) && !tanggal.isAfter(tanggalSelesai);
    }

    public boolean isBerlaku(LocalDate tanggalSewa, int lamaSewa) {
        return aktif && lamaSewa >= minHari && isDalamPeriode(tanggalSewa);
    }

    public long hitungPotongan(long biayaKotor) {
        if (biayaKotor <= 0 || diskonPersen <= 0) {
            return 0L;
        }
        return (biayaKotor * diskonPersen) / 100L;
    }

    public String getStatusLabel(LocalDate referensiTanggal) {
        if (!aktif) {
            return "Nonaktif";
        }
        LocalDate tgl = referensiTanggal != null ? referensiTanggal : LocalDate.now();
        if (tgl.isBefore(tanggalMulai)) {
            return "Terjadwal";
        }
        if (tgl.isAfter(tanggalSelesai)) {
            return "Kadaluarsa";
        }
        return "Aktif";
    }

    public String getPeriodeText() {
        return tanggalMulai.format(DATE_FMT) + " - " + tanggalSelesai.format(DATE_FMT);
    }

    public String getKodePromo() { return kodePromo; }
    public String getNamaPromo() { return namaPromo; }
    public int getDiskonPersen() { return diskonPersen; }
    public int getMinHari() { return minHari; }
    public LocalDate getTanggalMulai() { return tanggalMulai; }
    public LocalDate getTanggalSelesai() { return tanggalSelesai; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }
}
