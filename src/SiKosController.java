import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Class SiKosController
 * Tanggung Jawab: Controller murni (bebas komponen Swing) yang mengorkestrasi interaksi
 * antara tampilan antarmuka, model domain Kos, dan persistensi berkas SiKosRepository.
 * Mengelola status perubahan data yang belum tersimpan (dirty flag 'berubah').
 * Dapat diuji secara headless 100% tanpa membuka jendela GUI.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class SiKosController {
    private final Kos kos;
    private final PemilikKos pemilikKos;
    private boolean berubah;
    private final Path pathKamar;
    private final Path pathPenyewa;

    public SiKosController() {
        this(SiKosPath.getKamarPath(), SiKosPath.getPenyewaPath());
    }

    public SiKosController(Path pathKamar, Path pathPenyewa) {
        this.kos = new Kos("Kos Sejahtera PENS");
        this.pemilikKos = new PemilikKos("Ilham", "0812-3456-7890");
        this.berubah = false;
        this.pathKamar = pathKamar;
        this.pathPenyewa = pathPenyewa;
    }

    public Kos getKos() {
        return kos;
    }

    public PemilikKos getPemilikKos() {
        return pemilikKos;
    }

    public boolean isBerubah() {
        return berubah;
    }

    public void setBerubah(boolean berubah) {
        this.berubah = berubah;
    }

    public Path getPathKamar() {
        return pathKamar;
    }

    public Path getPathPenyewa() {
        return pathPenyewa;
    }

    public void tambahKamar(String nomor, String tipe, String hargaStr) {
        if (hargaStr == null || hargaStr.isBlank()) {
            throw new IllegalArgumentException("Harga sewa kamar tidak boleh kosong.");
        }
        double harga;
        try {
            harga = Double.parseDouble(hargaStr.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Harga sewa harus berupa angka valid, bukan: " + hargaStr);
        }
        Kamar kamar = new Kamar(nomor, tipe, harga);
        kos.tambahKamar(kamar);
        this.berubah = true;
    }

    public boolean hapusKamar(String nomor) {
        boolean berhasil = kos.hapusKamar(nomor);
        if (berhasil) {
            this.berubah = true;
        }
        return berhasil;
    }

    public Penyewa daftarkanPenyewa(String id, String nama, String telp, String nomorKamar) throws KamarTidakTersediaException {
        Penyewa p = kos.daftarkanPenyewa(id, nama, telp, nomorKamar);
        this.berubah = true;
        return p;
    }

    public Pembayaran bayarTagihan(String idPenyewa, double jumlah) throws PembayaranTidakCukupException {
        Penyewa p = kos.cariPenyewa(idPenyewa);
        if (p == null) {
            throw new IllegalArgumentException("Penyewa dengan ID " + idPenyewa + " tidak ditemukan.");
        }
        Pembayaran bukti = p.bayarTagihan(jumlah);
        this.berubah = true;
        return bukti;
    }

    public void aturTunggakanPenyewa(String idPenyewa, PeriodeTunggakan periode, int lama) {
        aturTunggakanPenyewa(idPenyewa, periode, lama, Tagihan.BUNGA_DEFAULT_PERSEN);
    }

    public void aturTunggakanPenyewa(String idPenyewa, PeriodeTunggakan periode, int lama, double persenBunga) {
        Penyewa p = kos.cariPenyewa(idPenyewa);
        if (p == null) {
            throw new IllegalArgumentException("Penyewa dengan ID " + idPenyewa + " tidak ditemukan.");
        }
        p.aturTunggakan(periode, lama, persenBunga);
        this.berubah = true;
    }

    public void checkOutPenyewa(String idPenyewa) throws TagihanBelumLunasException {
        Penyewa p = kos.cariPenyewa(idPenyewa);
        if (p == null) {
            throw new IllegalArgumentException("Penyewa dengan ID " + idPenyewa + " tidak ditemukan.");
        }
        p.checkOut();
        this.berubah = true;
    }

    public boolean hapusPenyewa(String id) {
        boolean berhasil = kos.hapusPenyewa(id);
        if (berhasil) {
            this.berubah = true;
        }
        return berhasil;
    }

    public void simpan() throws IOException {
        SiKosRepository.simpan(kos, pathKamar, pathPenyewa);
        this.berubah = false;
    }

    public void muatUlang() throws IOException {
        SiKosRepository.muat(kos, pathKamar, pathPenyewa);
        this.berubah = false;
    }

    public boolean autoLoad() {
        if (!Files.exists(pathKamar)) {
            Path contohKamar = SiKosPath.getDataContohDir().resolve("kamar.txt");
            Path contohPenyewa = SiKosPath.getDataContohDir().resolve("penyewa.txt");
            if (Files.exists(contohKamar)) {
                try {
                    if (pathKamar.getParent() != null) {
                        Files.createDirectories(pathKamar.getParent());
                    }
                    Files.copy(contohKamar, pathKamar, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    if (Files.exists(contohPenyewa)) {
                        Files.copy(contohPenyewa, pathPenyewa, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    }
                } catch (IOException ignored) {}
            }
        }

        if (Files.exists(pathKamar)) {
            try {
                muatUlang();
                return true;
            } catch (IOException e) {
                // Berkas rusak/inkonsisten: mulai dengan koleksi kosong
                return false;
            }
        }
        return true;
    }

    public void resetKeDataContoh() throws IOException {
        Path contohKamar = SiKosPath.getDataContohDir().resolve("kamar.txt");
        Path contohPenyewa = SiKosPath.getDataContohDir().resolve("penyewa.txt");
        if (!Files.exists(contohKamar)) {
            throw new IOException("Berkas template data-contoh/kamar.txt tidak ditemukan.");
        }
        if (pathKamar.getParent() != null) {
            Files.createDirectories(pathKamar.getParent());
        }
        Files.copy(contohKamar, pathKamar, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        if (Files.exists(contohPenyewa)) {
            Files.copy(contohPenyewa, pathPenyewa, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        muatUlang();
    }

    public String dapatkanLaporanPemilik() {
        return pemilikKos.tampilkanLaporan(kos);
    }
}
