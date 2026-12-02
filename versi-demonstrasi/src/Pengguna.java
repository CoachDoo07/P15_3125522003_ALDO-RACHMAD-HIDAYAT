/**
 * Abstract Class Pengguna
 * Tanggung Jawab: Kelas induk abstrak untuk entitas pengguna sistem (Pemilik Kos dan Penyewa).
 * Menegakkan enkapsulasi atribut dasar dan validasi fail-fast terhadap karakter pemisah berkas.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public abstract class Pengguna {
    protected String nama;
    protected String noTelepon;

    public Pengguna(String nama, String noTelepon) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pengguna tidak boleh kosong.");
        }
        if (noTelepon == null || noTelepon.isBlank()) {
            throw new IllegalArgumentException("Nomor telepon tidak boleh kosong.");
        }
        if (nama.contains("|") || nama.contains("\n") || nama.contains("\r")) {
            throw new IllegalArgumentException("Nama tidak boleh mengandung karakter '|' atau baris baru.");
        }
        if (noTelepon.contains("|") || noTelepon.contains("\n") || noTelepon.contains("\r")) {
            throw new IllegalArgumentException("Nomor telepon tidak boleh mengandung karakter '|' atau baris baru.");
        }
        this.nama = nama.trim();
        this.noTelepon = noTelepon.trim();
    }

    public String getNama() {
        return nama;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public abstract String getPeran();

    @Override
    public String toString() {
        return getPeran() + ": " + nama + " (" + noTelepon + ")";
    }
}
