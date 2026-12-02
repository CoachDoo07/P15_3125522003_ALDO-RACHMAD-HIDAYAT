/**
 * Class Exception: TagihanBelumLunasException
 * Tanggung Jawab: Checked exception yang dilempar saat operasi check-out ditolak
 * karena penyewa masih memiliki tunggakan tagihan yang belum dilunasi.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class TagihanBelumLunasException extends Exception {
    public TagihanBelumLunasException(String pesan) {
        super(pesan);
    }
}
