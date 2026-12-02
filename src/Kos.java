import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Class Kos
 * Tanggung Jawab: Pengelola koleksi kamar dan penyewa dalam hunian kos.
 * Memusatkan validasi pencegahan nomor kamar ganda, penghapusan kamar terisi,
 * kalkulasi omset, serta pencarian case-insensitive dan substring.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class Kos {
    private String namaKos;
    private final List<Kamar> daftarKamar;
    private final List<Penyewa> daftarPenyewa;

    public Kos(String namaKos) {
        if (namaKos == null || namaKos.isBlank()) {
            throw new IllegalArgumentException("Nama kos tidak boleh kosong.");
        }
        this.namaKos = namaKos.trim();
        this.daftarKamar = new ArrayList<>();
        this.daftarPenyewa = new ArrayList<>();
    }

    public String getNamaKos() {
        return namaKos;
    }

    public void setNamaKos(String namaKos) {
        if (namaKos == null || namaKos.isBlank()) {
            throw new IllegalArgumentException("Nama kos tidak boleh kosong.");
        }
        this.namaKos = namaKos.trim();
    }

    public List<Kamar> getDaftarKamar() {
        return Collections.unmodifiableList(daftarKamar);
    }

    public List<Penyewa> getDaftarPenyewa() {
        return Collections.unmodifiableList(daftarPenyewa);
    }

    public void tambahKamar(Kamar kamar) {
        if (kamar == null) {
            throw new IllegalArgumentException("Kamar tidak boleh null.");
        }
        if (cariKamar(kamar.getNomorKamar()) != null) {
            throw new IllegalArgumentException("Kamar dengan nomor " + kamar.getNomorKamar() + " sudah terdaftar.");
        }
        daftarKamar.add(kamar);
    }

    public Kamar cariKamar(String nomorKamar) {
        if (nomorKamar == null || nomorKamar.isBlank()) {
            return null;
        }
        String target = nomorKamar.trim();
        for (Kamar k : daftarKamar) {
            if (k.getNomorKamar().equalsIgnoreCase(target)) {
                return k;
            }
        }
        return null;
    }

    public List<Kamar> cariKamarSebagian(String keyword) {
        List<Kamar> hasil = new ArrayList<>();
        if (keyword == null || keyword.isBlank()) {
            hasil.addAll(daftarKamar);
            return hasil;
        }
        String key = keyword.trim().toLowerCase();
        for (Kamar k : daftarKamar) {
            if (k.getNomorKamar().toLowerCase().contains(key) || k.getTipe().toLowerCase().contains(key)) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public boolean hapusKamar(String nomorKamar) {
        Kamar k = cariKamar(nomorKamar);
        if (k == null) {
            return false;
        }
        if (k.isTerisi()) {
            throw new IllegalStateException("OPERASI DITOLAK: Kamar " + k.getNomorKamar() + " sedang terisi oleh penyewa aktif dan tidak boleh dihapus.");
        }
        return daftarKamar.remove(k);
    }

    public Penyewa daftarkanPenyewa(String id, String nama, String telp, String nomorKamar) throws KamarTidakTersediaException {
        if (cariPenyewa(id) != null) {
            throw new IllegalArgumentException("Penyewa dengan ID " + id + " sudah terdaftar.");
        }
        Kamar k = cariKamar(nomorKamar);
        if (k == null) {
            throw new IllegalArgumentException("Kamar dengan nomor " + nomorKamar + " tidak ditemukan.");
        }
        Penyewa p = new Penyewa(id, nama, telp, k);
        daftarPenyewa.add(p);
        return p;
    }

    public Penyewa cariPenyewa(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        String target = id.trim();
        for (Penyewa p : daftarPenyewa) {
            if (p.getIdPenyewa().equalsIgnoreCase(target)) {
                return p;
            }
        }
        return null;
    }

    public boolean hapusPenyewa(String id) {
        Penyewa p = cariPenyewa(id);
        if (p == null) {
            return false;
        }
        if (p.isAktif()) {
            throw new IllegalStateException("OPERASI DITOLAK: Penyewa " + p.getNama() + " masih aktif menghuni kamar " +
                    p.getKamarDitempati().getNomorKamar() + ". Lakukan check-out terlebih dahulu.");
        }
        return daftarPenyewa.remove(p);
    }

    public double hitungPotensiPendapatan() {
        double total = 0;
        for (Kamar k : daftarKamar) {
            total += k.getHargaSewa();
        }
        return total;
    }

    public int jumlahKamarTersedia() {
        int count = 0;
        for (Kamar k : daftarKamar) {
            if (!k.isTerisi()) {
                count++;
            }
        }
        return count;
    }

    public int jumlahKamarTersediaPerTipe(String tipe) {
        if (tipe == null || tipe.isBlank()) {
            return 0;
        }
        String targetTipe = tipe.trim();
        int count = 0;
        for (Kamar k : daftarKamar) {
            if (!k.isTerisi() && k.getTipe().equalsIgnoreCase(targetTipe)) {
                count++;
            }
        }
        return count;
    }

    // Metode internal khusus atomic rollback replacement oleh SiKosRepository
    void gantiData(List<Kamar> kamarBaru, List<Penyewa> penyewaBaru) {
        this.daftarKamar.clear();
        this.daftarKamar.addAll(kamarBaru);
        this.daftarPenyewa.clear();
        this.daftarPenyewa.addAll(penyewaBaru);
    }
}
