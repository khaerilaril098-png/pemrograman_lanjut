package rental.model;

public class Pelanggan {
    private String idPelanggan;
    private String nama;
    private String noHP;
    private String nik;
    private String alamat;

    public Pelanggan(String idPelanggan, String nama, String noHP) {
        this(idPelanggan, nama, noHP, "-", "-");
    }

    public Pelanggan(String idPelanggan, String nama, String noHP, String nik, String alamat) {
        if (idPelanggan == null || idPelanggan.trim().isEmpty() || nama == null || nama.trim().isEmpty() || noHP == null || noHP.trim().isEmpty()) {
            throw new IllegalArgumentException("ID, Nama, dan Nomor HP Pelanggan wajib diisi.");
        }
        this.idPelanggan = idPelanggan.trim();
        this.nama = nama.trim();
        this.noHP = noHP.trim();
        this.nik = normalizeOptional(nik);
        this.alamat = normalizeOptional(alamat);
    }

    private static String normalizeOptional(String value) {
        return (value == null || value.trim().isEmpty()) ? "-" : value.trim();
    }

    public String getIdPelanggan() { return idPelanggan; }
    public String getNama() { return nama; }
    public String getNoHP() { return noHP; }
    public String getNik() { return nik; }
    public String getAlamat() { return alamat; }

    public void ubahKontak(String noHPBaru) {
        if (noHPBaru == null || noHPBaru.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor HP baru tidak boleh kosong.");
        }
        this.noHP = noHPBaru.trim();
    }

    public void ubahData(String nama, String noHP) {
        ubahData(nama, noHP, this.nik, this.alamat);
    }

    public void ubahData(String nama, String noHP, String nik, String alamat) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        ubahKontak(noHP);
        this.nama = nama.trim();
        this.nik = normalizeOptional(nik);
        this.alamat = normalizeOptional(alamat);
    }

    public String tampilkanData() {
        return "ID: " + idPelanggan + " | NIK: " + nik + " | Nama: " + nama + " | No. HP: " + noHP + " | Alamat: " + alamat;
    }
}
