/**
 * Class Tagihan
 * Tanggung Jawab: Mengelola kewajiban pembayaran sewa kamar, penunggakan (harian,
 * mingguan, bulanan) beserta bunga keterlambatan ringan (default 0,5% per periode),
 * mencatat pembayaran, serta menghitung sisa tagihan dan status pelunasan.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class Tagihan {
    public static final double BUNGA_DEFAULT_PERSEN = 0.5;

    private double jumlahTagihan;
    private double jumlahDibayar;
    private boolean lunas;
    private PeriodeTunggakan periodeTunggakan;
    private int lamaTunggakan;
    private double persenBunga;

    public Tagihan(double jumlahTagihan) {
        if (jumlahTagihan <= 0) {
            throw new IllegalArgumentException("Jumlah tagihan harus lebih dari 0, bukan: " + jumlahTagihan);
        }
        this.jumlahTagihan = jumlahTagihan;
        this.jumlahDibayar = 0;
        this.lunas = false;
        this.periodeTunggakan = PeriodeTunggakan.HARIAN;
        this.lamaTunggakan = 0;
        this.persenBunga = BUNGA_DEFAULT_PERSEN;
    }

    // Konstruktor khusus untuk restorasi data dari berkas penyimpanan
    Tagihan(double jumlahTagihan, double jumlahDibayar, boolean lunas) {
        this(jumlahTagihan, jumlahDibayar, lunas, PeriodeTunggakan.HARIAN, 0, BUNGA_DEFAULT_PERSEN);
    }

    // Konstruktor khusus untuk restorasi lengkap termasuk penunggakan dan bunga
    Tagihan(double jumlahTagihan, double jumlahDibayar, boolean lunas,
            PeriodeTunggakan periodeTunggakan, int lamaTunggakan, double persenBunga) {
        if (jumlahTagihan <= 0) {
            throw new IllegalArgumentException("Jumlah tagihan harus lebih dari 0, bukan: " + jumlahTagihan);
        }
        if (jumlahDibayar < 0) {
            throw new IllegalArgumentException("Jumlah dibayar tidak boleh negatif: " + jumlahDibayar);
        }
        if (lamaTunggakan < 0) {
            throw new IllegalArgumentException("Lama penunggakan tidak boleh negatif: " + lamaTunggakan);
        }
        if (persenBunga < 0 || persenBunga > 100) {
            throw new IllegalArgumentException("Persentase bunga harus berada di rentang 0% - 100%.");
        }
        this.jumlahTagihan = jumlahTagihan;
        this.jumlahDibayar = jumlahDibayar;
        this.lunas = lunas;
        this.periodeTunggakan = (periodeTunggakan != null) ? periodeTunggakan : PeriodeTunggakan.HARIAN;
        this.lamaTunggakan = lamaTunggakan;
        this.persenBunga = persenBunga;
    }

    public void aturTunggakan(PeriodeTunggakan periode, int lama) {
        aturTunggakan(periode, lama, BUNGA_DEFAULT_PERSEN);
    }

    public void aturTunggakan(PeriodeTunggakan periode, int lama, double persenBunga) {
        if (lunas) {
            throw new IllegalStateException("Tagihan sudah lunas, tidak dapat mengatur penunggakan.");
        }
        if (periode == null) {
            throw new IllegalArgumentException("Periode penunggakan tidak boleh kosong.");
        }
        if (lama < 0) {
            throw new IllegalArgumentException("Lama penunggakan tidak boleh negatif, bukan: " + lama);
        }
        if (persenBunga < 0 || persenBunga > 100) {
            throw new IllegalArgumentException("Persentase bunga harus antara 0% sampai 100%.");
        }
        this.periodeTunggakan = periode;
        this.lamaTunggakan = lama;
        this.persenBunga = persenBunga;
    }

    public double hitungBunga() {
        if (lamaTunggakan <= 0 || persenBunga <= 0) {
            return 0;
        }
        return Math.round(jumlahTagihan * (persenBunga / 100.0) * lamaTunggakan);
    }

    public double getTotalTagihan() {
        return jumlahTagihan + hitungBunga();
    }

    public void bayar(double jumlah) throws PembayaranTidakCukupException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pembayaran harus lebih dari 0, bukan: " + jumlah);
        }
        double sisa = getSisaTagihan();
        if (jumlah < sisa) {
            String rincianBunga = isMenunggak() ? ", bunga Rp " + (long) hitungBunga() : "";
            throw new PembayaranTidakCukupException("Pembayaran kurang Rp " + (long) (sisa - jumlah) +
                    " (tagihan pokok Rp " + (long) jumlahTagihan + rincianBunga +
                    ", dibayar Rp " + (long) jumlah + ")");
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

    public PeriodeTunggakan getPeriodeTunggakan() {
        return periodeTunggakan;
    }

    public int getLamaTunggakan() {
        return lamaTunggakan;
    }

    public double getPersenBunga() {
        return persenBunga;
    }

    public boolean isMenunggak() {
        return !lunas && lamaTunggakan > 0;
    }

    public double getSisaTagihan() {
        if (lunas) {
            return 0;
        }
        return Math.max(0, getTotalTagihan() - jumlahDibayar);
    }

    public double getSisa() {
        return getSisaTagihan();
    }

    public boolean isLunas() {
        return lunas;
    }

    public String getInfoTunggakan() {
        if (lamaTunggakan <= 0) {
            return "-";
        }
        return lamaTunggakan + " " + periodeTunggakan.getSatuan() +
                " (+" + FormatRupiah.format(hitungBunga()) + ")";
    }

    public String getStatusTagihan() {
        if (lunas) {
            if (lamaTunggakan > 0) {
                return "Lunas (termasuk bunga " + FormatRupiah.format(hitungBunga()) + ")";
            }
            return "Lunas";
        }
        if (lamaTunggakan > 0) {
            return "Menunggak " + lamaTunggakan + " " + periodeTunggakan.getSatuan() +
                    " (bunga Rp " + (long) hitungBunga() + ", sisa Rp " + (long) getSisaTagihan() + ")";
        }
        return "Belum Lunas (sisa Rp " + (long) getSisaTagihan() + ")";
    }

    public String keCSV() {
        return (long) jumlahTagihan + "|" + (long) jumlahDibayar + "|" + lunas + "|" +
                periodeTunggakan.name() + "|" + lamaTunggakan + "|" + persenBunga;
    }

    public static Tagihan dariCSV(String baris) {
        if (baris == null || baris.isBlank()) {
            throw new IllegalArgumentException("Baris data tagihan kosong.");
        }
        String[] cols = baris.split("\\|", -1);
        if (cols.length != 3 && cols.length != 6) {
            throw new IllegalArgumentException("Format tagihan salah: butuh 3 atau 6 kolom, dapat " + cols.length);
        }
        try {
            double tagihan = Double.parseDouble(cols[0].trim());
            double dibayar = Double.parseDouble(cols[1].trim());
            boolean lunas = Boolean.parseBoolean(cols[2].trim());
            if (cols.length == 6) {
                PeriodeTunggakan periode = PeriodeTunggakan.dariTeks(cols[3].trim());
                int lama = Integer.parseInt(cols[4].trim());
                double bunga = Double.parseDouble(cols[5].trim());
                return new Tagihan(tagihan, dibayar, lunas, periode, lama, bunga);
            }
            return new Tagihan(tagihan, dibayar, lunas);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Format angka pada data tagihan tidak valid: " + baris);
        }
    }

    @Override
    public String toString() {
        return "Tagihan: Rp " + (long) getTotalTagihan() + " | Dibayar: Rp " + (long) jumlahDibayar + " | " + getStatusTagihan();
    }
}
