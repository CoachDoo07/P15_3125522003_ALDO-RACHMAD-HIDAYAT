/**
 * Class Kamar
 * Tanggung Jawab: Entitas hunian kamar kos yang mengimplementasikan DapatDicekStatus.
 * Memvalidasi invariant fail-fast pada konstruktor dan serialisasi CSV 4 kolom.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class Kamar implements DapatDicekStatus {
    private String nomorKamar;
    private String tipe;
    private double hargaSewa;
    private boolean terisi;

    public Kamar(String nomorKamar, String tipe, double hargaSewa) {
        if (nomorKamar == null || nomorKamar.isBlank()) {
            throw new IllegalArgumentException("Nomor kamar tidak boleh kosong.");
        }
        if (tipe == null || tipe.isBlank()) {
            throw new IllegalArgumentException("Tipe kamar tidak boleh kosong.");
        }
        if (nomorKamar.contains("|") || nomorKamar.contains("\n") || nomorKamar.contains("\r")) {
            throw new IllegalArgumentException("Nomor kamar tidak boleh mengandung karakter '|' atau baris baru.");
        }
        if (tipe.contains("|") || tipe.contains("\n") || tipe.contains("\r")) {
            throw new IllegalArgumentException("Tipe kamar tidak boleh mengandung karakter '|' atau baris baru.");
        }
        if (hargaSewa <= 0) {
            throw new IllegalArgumentException("Harga sewa harus lebih dari 0, bukan: " + hargaSewa);
        }

        this.nomorKamar = nomorKamar.trim();
        this.tipe = tipe.trim();
        this.hargaSewa = hargaSewa;
        this.terisi = false;
    }

    @Override
    public String getStatus() {
        return terisi ? "Terisi" : "Tersedia";
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public String getTipe() {
        return tipe;
    }

    public double getHargaSewa() {
        return hargaSewa;
    }

    public boolean isTerisi() {
        return terisi;
    }

    public void setTerisi(boolean terisi) {
        this.terisi = terisi;
    }

    public String keCSV() {
        return nomorKamar + "|" + tipe + "|" + (long) hargaSewa + "|" + terisi;
    }

    public static Kamar dariCSV(String baris) {
        if (baris == null || baris.isBlank()) {
            throw new IllegalArgumentException("Baris data kamar kosong.");
        }
        String[] cols = baris.split("\\|", -1);
        if (cols.length != 4) {
            throw new IllegalArgumentException("Format salah: butuh tepat 4 kolom, dapat " + cols.length);
        }
        double harga;
        try {
            harga = Double.parseDouble(cols[2].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Format harga kamar tidak valid: " + cols[2]);
        }
        Kamar k = new Kamar(cols[0], cols[1], harga);
        k.setTerisi(Boolean.parseBoolean(cols[3].trim()));
        return k;
    }

    @Override
    public String toString() {
        return "Kamar " + nomorKamar + " (" + tipe + ") - Rp " + (long) hargaSewa + " [" + getStatus() + "]";
    }
}
