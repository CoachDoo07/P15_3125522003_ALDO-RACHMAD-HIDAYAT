/**
 * Class Exception: PembayaranTidakCukupException
 * Tanggung Jawab: Checked exception yang dilempar saat nominal pembayaran yang diberikan
 * lebih kecil dari sisa tagihan sewa yang harus dilunasi.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class PembayaranTidakCukupException extends Exception {
    public PembayaranTidakCukupException(String pesan) {
        super(pesan);
    }
}
