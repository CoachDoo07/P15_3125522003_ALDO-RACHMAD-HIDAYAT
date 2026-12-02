/**
 * Enum PeriodeTunggakan
 * Tanggung Jawab: Mendefinisikan kategori periode keterlambatan/penunggakan sewa kos
 * (Harian, Mingguan, Bulanan) beserta label tampilan dan satuan waktunya.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public enum PeriodeTunggakan {
    HARIAN("Harian", "hari"),
    MINGGUAN("Mingguan", "minggu"),
    BULANAN("Bulanan", "bulan");

    private final String label;
    private final String satuan;

    PeriodeTunggakan(String label, String satuan) {
        this.label = label;
        this.satuan = satuan;
    }

    public String getLabel() {
        return label;
    }

    public String getSatuan() {
        return satuan;
    }

    public static PeriodeTunggakan dariTeks(String teks) {
        if (teks == null || teks.isBlank()) {
            return HARIAN;
        }
        String bersih = teks.trim().toUpperCase();
        for (PeriodeTunggakan p : values()) {
            if (p.name().equals(bersih) || p.label.equalsIgnoreCase(bersih)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Periode penunggakan tidak dikenal: " + teks);
    }

    @Override
    public String toString() {
        return label;
    }
}
