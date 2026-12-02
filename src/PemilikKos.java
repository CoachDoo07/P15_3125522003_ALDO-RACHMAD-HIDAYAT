/**
 * Class PemilikKos
 * Tanggung Jawab: Entitas pemilik kos yang mewarisi Pengguna.
 * Menyediakan method tampilkanLaporan yang mengembalikan teks ringkasan untuk antarmuka GUI.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class PemilikKos extends Pengguna {

    public PemilikKos(String nama, String noTelepon) {
        super(nama, noTelepon);
    }

    @Override
    public String getPeran() {
        return "Pemilik Kos";
    }

    public String tampilkanLaporan(Kos kos) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Laporan Ringkasan Kos ===\n");
        sb.append("Nama Kos        : ").append(kos.getNamaKos()).append("\n");
        sb.append("Pemilik Kos     : ").append(nama).append(" (").append(noTelepon).append(")\n");
        sb.append("Total Kamar     : ").append(kos.getDaftarKamar().size()).append(" unit\n");
        sb.append("Kamar Tersedia  : ").append(kos.jumlahKamarTersedia()).append(" unit\n");
        sb.append("  - Single      : ").append(kos.jumlahKamarTersediaPerTipe("Single")).append(" unit\n");
        sb.append("  - Double      : ").append(kos.jumlahKamarTersediaPerTipe("Double")).append(" unit\n");
        sb.append("  - VIP         : ").append(kos.jumlahKamarTersediaPerTipe("VIP")).append(" unit\n");
        sb.append("Penyewa Aktif   : ").append(kos.getDaftarPenyewa().stream().filter(Penyewa::isAktif).count()).append(" orang\n");
        long jmlMenunggak = kos.getDaftarPenyewa().stream().filter(p -> p.isAktif() && p.getTagihan().isMenunggak()).count();
        double totalBunga = kos.getDaftarPenyewa().stream()
                .filter(p -> p.isAktif() && p.getTagihan().isMenunggak())
                .mapToDouble(p -> p.getTagihan().hitungBunga()).sum();
        sb.append("Menunggak       : ").append(jmlMenunggak).append(" orang (Total Bunga: ")
          .append(FormatRupiah.format(totalBunga)).append(")\n");
        sb.append("Potensi Omset   : ").append(FormatRupiah.format(kos.hitungPotensiPendapatan())).append(" / bulan\n");
        sb.append("=============================\n");
        return sb.toString();
    }
}
