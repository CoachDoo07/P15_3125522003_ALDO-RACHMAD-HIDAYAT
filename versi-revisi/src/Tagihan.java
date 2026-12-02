/**
 * Class Tagihan
 * Tanggung Jawab: Mengelola kewajiban pembayaran sewa kamar, mencatat riwayat cicilan,
 * serta menghitung sisa tagihan dan status pelunasan.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class Tagihan {
    private double jumlahTagihan;
    private double jumlahDibayar;
    private boolean lunas;

    public Tagihan(double jumlahTagihan) {
        if (jumlahTagihan <= 0) {
            throw new IllegalArgumentException("Jumlah tagihan harus lebih dari 0, bukan: " + jumlahTagihan);
        }
        this.jumlahTagihan = jumlahTagihan;
        this.jumlahDibayar = 0;
        this.lunas = false;
    }

    // Konstruktor khusus untuk restorasi data dari berkas penyimpanan
    Tagihan(double jumlahTagihan, double jumlahDibayar, boolean lunas) {
        if (jumlahTagihan <= 0) {
            throw new IllegalArgumentException("Jumlah tagihan harus lebih dari 0, bukan: " + jumlahTagihan);
        }
        if (jumlahDibayar < 0) {
            throw new IllegalArgumentException("Jumlah dibayar tidak boleh negatif: " + jumlahDibayar);
        }
        this.jumlahTagihan = jumlahTagihan;
        this.jumlahDibayar = jumlahDibayar;
        this.lunas = lunas;
    }

    public void bayar(double jumlah) throws PembayaranTidakCukupException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pembayaran harus lebih dari 0, bukan: " + jumlah);
        }
        double sisa = getSisaTagihan();
        if (jumlah < sisa) {
            throw new PembayaranTidakCukupException("Pembayaran kurang Rp " + (long) (sisa - jumlah) +
                    " (tagihan Rp " + (long) jumlahTagihan + ", dibayar Rp " + (long) jumlah + ")");
        }
        this.jumlahDibayar += jumlah;
        this.lunas = true;
    }

    public double getJumlahTagihan() {
        return jumlahTagihan;
    }

    public double getJumlahDibayar() {
        return jumlahDibayar;
    }

    public double getSisaTagihan() {
        if (lunas) {
            return 0;
        }
        return Math.max(0, jumlahTagihan - jumlahDibayar);
    }

    public double getSisa() {
        return getSisaTagihan();
    }

    public boolean isLunas() {
        return lunas;
    }

    public String getStatusTagihan() {
        if (lunas) {
            return "Lunas";
        }
        return "Belum Lunas (sisa Rp " + (long) getSisaTagihan() + ")";
    }

    public String keCSV() {
        return (long) jumlahTagihan + "|" + (long) jumlahDibayar + "|" + lunas;
    }

    public static Tagihan dariCSV(String baris) {
        if (baris == null || baris.isBlank()) {
            throw new IllegalArgumentException("Baris data tagihan kosong.");
        }
        String[] cols = baris.split("\\|", -1);
        if (cols.length != 3) {
            throw new IllegalArgumentException("Format tagihan salah: butuh 3 kolom, dapat " + cols.length);
        }
        try {
            double tagihan = Double.parseDouble(cols[0].trim());
            double dibayar = Double.parseDouble(cols[1].trim());
            boolean lunas = Boolean.parseBoolean(cols[2].trim());
            return new Tagihan(tagihan, dibayar, lunas);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Format angka pada data tagihan tidak valid: " + baris);
        }
    }

    @Override
    public String toString() {
        return "Tagihan: Rp " + (long) jumlahTagihan + " | Dibayar: Rp " + (long) jumlahDibayar + " | " + getStatusTagihan();
    }
}
