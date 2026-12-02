/**
 * Class Exception: KamarTidakTersediaException
 * Tanggung Jawab: Checked exception yang dilempar saat pendaftaran penyewa ditolak
 * karena kamar tujuan sudah terisi atau tidak tersedia.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class KamarTidakTersediaException extends Exception {
    public KamarTidakTersediaException(String pesan) {
        super(pesan);
    }
}
