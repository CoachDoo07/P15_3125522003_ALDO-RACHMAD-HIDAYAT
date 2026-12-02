/**
 * Class Penyewa
 * Tanggung Jawab: Entitas penyewa kamar kos yang mewarisi Pengguna.
 * Mengelola referensi ke Kamar yang ditempati, objek Tagihan sewa, dan status aktif hunian.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class Penyewa extends Pengguna {
    private String idPenyewa;
    private Kamar kamarDitempati;
    private Tagihan tagihan;
    private boolean aktif;

    public Penyewa(String idPenyewa, String nama, String noTelepon, Kamar kamar) throws KamarTidakTersediaException {
        super(nama, noTelepon);
        if (idPenyewa == null || idPenyewa.isBlank()) {
            throw new IllegalArgumentException("ID Penyewa tidak boleh kosong.");
        }
        if (idPenyewa.contains("|") || idPenyewa.contains("\n") || idPenyewa.contains("\r")) {
            throw new IllegalArgumentException("ID Penyewa tidak boleh mengandung karakter '|' atau baris baru.");
        }
        if (kamar == null) {
            throw new IllegalArgumentException("Kamar yang ditempati tidak boleh null.");
        }
        if (kamar.isTerisi()) {
            throw new KamarTidakTersediaException("Pendaftaran gagal: Kamar " + kamar.getNomorKamar() + " sudah terisi oleh penghuni lain.");
        }

        this.idPenyewa = idPenyewa.trim();
        this.kamarDitempati = kamar;
        this.tagihan = new Tagihan(kamar.getHargaSewa());
        this.aktif = true;
        this.kamarDitempati.setTerisi(true);
    }

    // Konstruktor package-private khusus untuk restorasi data dari repository tanpa efek samping ganda
    Penyewa(String idPenyewa, String nama, String noTelepon, Kamar kamar, boolean aktif, Tagihan tagihan) {
        super(nama, noTelepon);
        if (idPenyewa == null || idPenyewa.isBlank() || idPenyewa.contains("|")) {
            throw new IllegalArgumentException("ID Penyewa tidak valid pada saat restorasi data: " + idPenyewa);
        }
        if (kamar == null) {
            throw new IllegalArgumentException("Kamar untuk penyewa " + idPenyewa + " tidak boleh null.");
        }
        if (tagihan == null) {
            throw new IllegalArgumentException("Tagihan untuk penyewa " + idPenyewa + " tidak boleh null.");
        }
        this.idPenyewa = idPenyewa.trim();
        this.kamarDitempati = kamar;
        this.aktif = aktif;
        this.tagihan = tagihan;
    }

    @Override
    public String getPeran() {
        return "Penyewa";
    }

    public String getIdPenyewa() {
        return idPenyewa;
    }

    public Kamar getKamarDitempati() {
        return kamarDitempati;
    }

    public Tagihan getTagihan() {
        return tagihan;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void aturTunggakan(PeriodeTunggakan periode, int lama, double persenBunga) {
        if (!aktif) {
            throw new IllegalStateException("Penyewa " + nama + " sudah check-out, tidak dapat mengatur penunggakan.");
        }
        tagihan.aturTunggakan(periode, lama, persenBunga);
    }

    public Pembayaran bayarTagihan(double jumlah) throws PembayaranTidakCukupException {
        String infoTunggakan = tagihan.isMenunggak()
                ? " + bunga tunggakan " + tagihan.getLamaTunggakan() + " " +
                  tagihan.getPeriodeTunggakan().getSatuan() + " (" + FormatRupiah.format(tagihan.hitungBunga()) + ")"
                : "";
        tagihan.bayar(jumlah);
        return new Pembayaran(idPenyewa, jumlah,
                "Pembayaran sewa kamar " + kamarDitempati.getNomorKamar() + infoTunggakan);
    }

    public void checkOut() throws TagihanBelumLunasException {
        if (!tagihan.isLunas()) {
            throw new TagihanBelumLunasException("Check-out ditolak: Tagihan penyewa " + nama +
                    " belum lunas (" + tagihan.getStatusTagihan() + "). Harap selesaikan pembayaran terlebih dahulu.");
        }
        this.aktif = false;
        if (kamarDitempati != null) {
            kamarDitempati.setTerisi(false);
        }
    }

    public String keCSV() {
        return idPenyewa + "|" + nama + "|" + noTelepon + "|" +
               kamarDitempati.getNomorKamar() + "|" + aktif + "|" +
               (long) tagihan.getJumlahTagihan() + "|" + (long) tagihan.getJumlahDibayar() + "|" + tagihan.isLunas() + "|" +
               tagihan.getPeriodeTunggakan().name() + "|" + tagihan.getLamaTunggakan() + "|" + tagihan.getPersenBunga();
    }

    public static Penyewa dariCSV(String baris, Kamar kamar) {
        if (baris == null || baris.isBlank()) {
            throw new IllegalArgumentException("Baris data penyewa kosong.");
        }
        String[] cols = baris.split("\\|", -1);
        if (cols.length != 8 && cols.length != 11) {
            throw new IllegalArgumentException("Format data penyewa salah: butuh 8 atau 11 kolom, ditemukan " + cols.length);
        }
        String id = cols[0].trim();
        String nama = cols[1].trim();
        String telp = cols[2].trim();
        String noKamar = cols[3].trim();
        boolean aktif = Boolean.parseBoolean(cols[4].trim());

        if (kamar == null || !kamar.getNomorKamar().equalsIgnoreCase(noKamar)) {
            throw new IllegalArgumentException("Relasi kamar tidak cocok untuk penyewa " + id + ": butuh kamar " + noKamar);
        }

        try {
            double jumlahTagihan = Double.parseDouble(cols[5].trim());
            double jumlahDibayar = Double.parseDouble(cols[6].trim());
            boolean lunas = Boolean.parseBoolean(cols[7].trim());
            Tagihan restoredTagihan;
            if (cols.length == 11) {
                PeriodeTunggakan periode = PeriodeTunggakan.dariTeks(cols[8].trim());
                int lama = Integer.parseInt(cols[9].trim());
                double bunga = Double.parseDouble(cols[10].trim());
                restoredTagihan = new Tagihan(jumlahTagihan, jumlahDibayar, lunas, periode, lama, bunga);
            } else {
                restoredTagihan = new Tagihan(jumlahTagihan, jumlahDibayar, lunas);
            }
            return new Penyewa(id, nama, telp, kamar, aktif, restoredTagihan);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Format numerik tagihan penyewa tidak valid pada baris: " + baris);
        }
    }

    @Override
    public String toString() {
        return "Penyewa [" + idPenyewa + "] " + nama + " (" + noTelepon + ") -> Kamar " +
                (kamarDitempati != null ? kamarDitempati.getNomorKamar() : "-") +
                " | Aktif: " + aktif + " | " + tagihan.getStatusTagihan();
    }
}
