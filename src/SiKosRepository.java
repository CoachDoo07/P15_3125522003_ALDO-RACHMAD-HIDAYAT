import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Class SiKosRepository
 * Tanggung Jawab: Satu-satunya kelas yang menyentuh berkas fisik disk (kamar.txt dan penyewa.txt).
 * Menerapkan algoritma TRUE ATOMIC ROLLBACK: pembacaan kedua berkas dilakukan ke koleksi sementara
 * dan divalidasi integritas sintaks serta konsistensi referensial dua arah (kamar terisi <=> 1 penyewa aktif).
 * Koleksi Kos yang sedang berjalan TIDAK AKAN tersentuh apabila terjadi kegagalan sekecil apa pun.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class SiKosRepository {

    public static void simpan(Kos kos, Path pathKamar, Path pathPenyewa) throws IOException {
        if (kos == null) {
            throw new IllegalArgumentException("Objek Kos tidak boleh null saat menyimpan data.");
        }
        if (pathKamar == null || pathPenyewa == null) {
            throw new IllegalArgumentException("Path berkas penyimpanan tidak boleh null.");
        }

        // Tulis berkas kamar.txt
        if (pathKamar.getParent() != null) {
            Files.createDirectories(pathKamar.getParent());
        }
        try (BufferedWriter bwKamar = Files.newBufferedWriter(pathKamar, StandardCharsets.UTF_8)) {
            for (Kamar k : kos.getDaftarKamar()) {
                bwKamar.write(k.keCSV());
                bwKamar.newLine();
            }
        }

        // Tulis berkas penyewa.txt
        if (pathPenyewa.getParent() != null) {
            Files.createDirectories(pathPenyewa.getParent());
        }
        try (BufferedWriter bwPenyewa = Files.newBufferedWriter(pathPenyewa, StandardCharsets.UTF_8)) {
            for (Penyewa p : kos.getDaftarPenyewa()) {
                bwPenyewa.write(p.keCSV());
                bwPenyewa.newLine();
            }
        }
    }

    public static void muat(Kos kos, Path pathKamar, Path pathPenyewa) throws IOException {
        if (kos == null) {
            throw new IllegalArgumentException("Objek Kos tidak boleh null saat memuat data.");
        }
        if (pathKamar == null || !Files.exists(pathKamar)) {
            throw new FileNotFoundException("Berkas kamar tidak ditemukan: " + pathKamar);
        }

        // KOLEKSI SEMENTARA (Staged collections untuk jaminan Atomic Rollback)
        List<Kamar> sementaraKamar = new ArrayList<>();
        List<Penyewa> sementaraPenyewa = new ArrayList<>();
        Set<String> setNomorKamar = new HashSet<>();
        Set<String> setPenyewaId = new HashSet<>();

        // 1. Baca dan validasi kamar.txt
        try (BufferedReader brKamar = Files.newBufferedReader(pathKamar, StandardCharsets.UTF_8)) {
            String baris;
            int nomorBaris = 0;
            while ((baris = brKamar.readLine()) != null) {
                nomorBaris++;
                if (baris.trim().isEmpty()) {
                    continue; // Baris kosong diabaikan
                }

                String[] cols = baris.split("\\|", -1);
                if (cols.length != 4) {
                    throw new IOException("Format berkas kamar.txt salah pada baris " + nomorBaris +
                            ": butuh tepat 4 kolom, ditemukan " + cols.length + " kolom.");
                }

                String noKamar = cols[0].trim();
                String tipe = cols[1].trim();
                if (noKamar.isEmpty()) {
                    throw new IOException("Data tidak valid pada berkas kamar.txt baris " + nomorBaris + ": Nomor kamar kosong.");
                }
                if (tipe.isEmpty()) {
                    throw new IOException("Data tidak valid pada berkas kamar.txt baris " + nomorBaris + ": Tipe kamar kosong.");
                }

                double harga;
                try {
                    harga = Double.parseDouble(cols[2].trim());
                } catch (NumberFormatException e) {
                    throw new IOException("Data tidak valid pada berkas kamar.txt baris " + nomorBaris +
                            ": Harga sewa bukan angka valid (" + cols[2] + ").");
                }
                if (harga <= 0) {
                    throw new IOException("Data tidak valid pada berkas kamar.txt baris " + nomorBaris +
                            ": Harga sewa harus lebih dari 0, bukan: " + harga);
                }

                boolean terisi = Boolean.parseBoolean(cols[3].trim());

                if (setNomorKamar.contains(noKamar.toLowerCase())) {
                    throw new IOException("Data duplikat pada berkas kamar.txt baris " + nomorBaris +
                            ": Nomor kamar '" + noKamar + "' ganda.");
                }
                setNomorKamar.add(noKamar.toLowerCase());

                Kamar k = new Kamar(noKamar, tipe, harga);
                k.setTerisi(terisi);
                sementaraKamar.add(k);
            }
        }

        // 2. Baca dan validasi penyewa.txt (jika berkas ada)
        if (pathPenyewa != null && Files.exists(pathPenyewa)) {
            try (BufferedReader brPenyewa = Files.newBufferedReader(pathPenyewa, StandardCharsets.UTF_8)) {
                String baris;
                int nomorBaris = 0;
                while ((baris = brPenyewa.readLine()) != null) {
                    nomorBaris++;
                    if (baris.trim().isEmpty()) {
                        continue;
                    }

                    String[] cols = baris.split("\\|", -1);
                    if (cols.length != 8 && cols.length != 11) {
                        throw new IOException("Format berkas penyewa.txt salah pada baris " + nomorBaris +
                                ": butuh 8 atau 11 kolom, ditemukan " + cols.length + " kolom.");
                    }

                    String id = cols[0].trim();
                    String nama = cols[1].trim();
                    String telp = cols[2].trim();
                    String noKamarTarget = cols[3].trim();
                    boolean aktif = Boolean.parseBoolean(cols[4].trim());

                    if (id.isEmpty() || nama.isEmpty() || telp.isEmpty() || noKamarTarget.isEmpty()) {
                        throw new IOException("Data tidak lengkap pada berkas penyewa.txt baris " + nomorBaris + ".");
                    }

                    if (setPenyewaId.contains(id.toLowerCase())) {
                        throw new IOException("Data duplikat pada berkas penyewa.txt baris " + nomorBaris +
                                ": ID penyewa '" + id + "' ganda.");
                    }
                    setPenyewaId.add(id.toLowerCase());

                    // Cari kamar yang dirujuk di dalam koleksi sementaraKamar
                    Kamar kamarDitempati = null;
                    for (Kamar k : sementaraKamar) {
                        if (k.getNomorKamar().equalsIgnoreCase(noKamarTarget)) {
                            kamarDitempati = k;
                            break;
                        }
                    }
                    if (kamarDitempati == null) {
                        throw new IOException("Inkonsistensi data referensi pada berkas penyewa.txt baris " + nomorBaris +
                                ": Kamar '" + noKamarTarget + "' tidak terdaftar pada berkas kamar.txt.");
                    }

                    double jumlahTagihan;
                    double jumlahDibayar;
                    try {
                        jumlahTagihan = Double.parseDouble(cols[5].trim());
                        jumlahDibayar = Double.parseDouble(cols[6].trim());
                    } catch (NumberFormatException e) {
                        throw new IOException("Format angka tagihan pada penyewa.txt baris " + nomorBaris + " tidak valid.");
                    }
                    if (jumlahTagihan <= 0) {
                        throw new IOException("Jumlah tagihan pada penyewa.txt baris " + nomorBaris + " harus lebih dari 0.");
                    }
                    if (jumlahDibayar < 0) {
                        throw new IOException("Jumlah dibayar pada penyewa.txt baris " + nomorBaris + " tidak boleh negatif.");
                    }
                    boolean lunas = Boolean.parseBoolean(cols[7].trim());

                    Tagihan tagihanRestored;
                    if (cols.length == 11) {
                        PeriodeTunggakan periode;
                        int lama;
                        double persenBunga;
                        try {
                            periode = PeriodeTunggakan.dariTeks(cols[8].trim());
                            lama = Integer.parseInt(cols[9].trim());
                            persenBunga = Double.parseDouble(cols[10].trim());
                        } catch (IllegalArgumentException e) {
                            throw new IOException("Data penunggakan pada penyewa.txt baris " + nomorBaris +
                                    " tidak valid: " + e.getMessage());
                        }
                        if (lama < 0 || persenBunga < 0 || persenBunga > 100) {
                            throw new IOException("Nilai penunggakan/bunga pada penyewa.txt baris " + nomorBaris +
                                    " di luar batas valid.");
                        }
                        tagihanRestored = new Tagihan(jumlahTagihan, jumlahDibayar, lunas, periode, lama, persenBunga);
                    } else {
                        tagihanRestored = new Tagihan(jumlahTagihan, jumlahDibayar, lunas);
                    }
                    Penyewa p = new Penyewa(id, nama, telp, kamarDitempati, aktif, tagihanRestored);
                    sementaraPenyewa.add(p);
                }
            }
        }

        // 3. Validasi Konsistensi Dua Arah Antar-Berkas:
        //    kamar.isTerisi() <=> terdapat tepat 1 penyewa aktif di kamar tersebut
        for (Kamar k : sementaraKamar) {
            int hitungPenyewaAktif = 0;
            for (Penyewa p : sementaraPenyewa) {
                if (p.isAktif() && p.getKamarDitempati().getNomorKamar().equalsIgnoreCase(k.getNomorKamar())) {
                    hitungPenyewaAktif++;
                }
            }

            if (k.isTerisi() && hitungPenyewaAktif != 1) {
                throw new IOException("Inkonsistensi data: Kamar " + k.getNomorKamar() +
                        " berstatus terisi tetapi ditemukan " + hitungPenyewaAktif + " penyewa aktif di berkas penyewa.txt.");
            }
            if (!k.isTerisi() && hitungPenyewaAktif > 0) {
                throw new IOException("Inkonsistensi data: Kamar " + k.getNomorKamar() +
                        " berstatus tersedia tetapi ditempati oleh " + hitungPenyewaAktif + " penyewa aktif.");
            }
        }

        // 4. ATOMIC REPLACEMENT (Penggantian koleksi memori sekaligus HANYA jika semua berkas 100% valid)
        kos.gantiData(sementaraKamar, sementaraPenyewa);
    }
}
