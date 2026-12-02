import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Program Pengujian Otomatis: TestSiKos
 * Tanggung Jawab: Menjalankan pengujian fungsional headless (tanpa GUI)
 * terhadap kelas domain, controller, exception, dan repository dengan jaminan atomic rollback.
 *
 * Kompilasi dan Eksekusi:
 *   cd src
 *   javac -encoding UTF-8 *.java
 *   java TestSiKos
 *
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class TestSiKos {
    private static int totalUji = 0;
    private static int suksesUji = 0;

    private static void assertTrue(boolean kondisi, String namaSkenario) {
        totalUji++;
        if (kondisi) {
            suksesUji++;
            System.out.println("  [PASS] Skenario " + totalUji + ": " + namaSkenario);
        } else {
            System.err.println("  [FAIL] Skenario " + totalUji + ": " + namaSkenario);
            throw new AssertionError("Kegagalan pada: " + namaSkenario);
        }
    }

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("  PENGUJIAN OTOMATIS MODUL 15: SIKOS OOP SWING (HEADLESS TEST)");
        System.out.println("  Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep");
        System.out.println("=================================================================\n");

        Path testDir = Paths.get("test_temp_p15");
        try {
            if (Files.exists(testDir)) {
                // Bersihkan direktori sementara jika ada
                Files.walk(testDir)
                     .sorted((a, b) -> b.compareTo(a))
                     .forEach(p -> { try { Files.deleteIfExists(p); } catch (Exception ignored) {} });
            }
            Files.createDirectories(testDir);

            Path pathKamar = testDir.resolve("kamar_test.txt");
            Path pathPenyewa = testDir.resolve("penyewa_test.txt");

            // ── 1. PENGUJIAN DOMAIN DASAR & INVARIANT ─────────────────────
            System.out.println(">>> 1. Pengujian Koleksi Kos & Invariant Kamar");
            Kos kos = new Kos("Kos Sejahtera");
            assertTrue(kos.getDaftarKamar().isEmpty() && kos.getDaftarPenyewa().isEmpty(),
                       "Koleksi awal Kos kosong");

            Kamar k1 = new Kamar("K01", "Single", 500000);
            Kamar k2 = new Kamar("K02", "Double", 750000);
            kos.tambahKamar(k1);
            kos.tambahKamar(k2);
            assertTrue(kos.getDaftarKamar().size() == 2 && kos.jumlahKamarTersedia() == 2,
                       "Tambah 2 kamar valid berhasil, status keduanya Tersedia");

            // Tolak nomor duplikat
            boolean duplikatDitolak = false;
            try {
                kos.tambahKamar(new Kamar("k01", "VIP", 1000000));
            } catch (IllegalArgumentException e) {
                duplikatDitolak = true;
            }
            assertTrue(duplikatDitolak && kos.getDaftarKamar().size() == 2,
                       "Tolak kamar dengan nomor duplikat (case-insensitive)");

            // Invariant nomor kamar kosong / spasi
            boolean spasiDitolak = false;
            try {
                new Kamar("   ", "Single", 500000);
            } catch (IllegalArgumentException e) {
                spasiDitolak = true;
            }
            assertTrue(spasiDitolak, "Invariant Kamar: tolak nomor kamar spasi saja");

            // Invariant tipe kamar kosong
            boolean tipeDitolak = false;
            try {
                new Kamar("K03", "  ", 500000);
            } catch (IllegalArgumentException e) {
                tipeDitolak = true;
            }
            assertTrue(tipeDitolak, "Invariant Kamar: tolak tipe kamar kosong atau hanya spasi");

            // Invariant karakter pipa '|'
            boolean pipaNomorDitolak = false;
            try {
                new Kamar("K03|X", "Single", 500000);
            } catch (IllegalArgumentException e) {
                pipaNomorDitolak = true;
            }
            assertTrue(pipaNomorDitolak, "Invariant Kamar: tolak nomor kamar mengandung karakter '|'");

            boolean pipaTipeDitolak = false;
            try {
                new Kamar("K03", "VIP|Deluxe", 500000);
            } catch (IllegalArgumentException e) {
                pipaTipeDitolak = true;
            }
            assertTrue(pipaTipeDitolak, "Invariant Kamar: tolak tipe kamar mengandung karakter '|'");

            // Invariant harga sewa <= 0
            boolean hargaDitolak = false;
            try {
                new Kamar("K03", "Single", -100000);
            } catch (IllegalArgumentException e) {
                hargaDitolak = true;
            }
            assertTrue(hargaDitolak, "Invariant Kamar: tolak harga sewa negatif atau nol");

            // ── 2. PENGUJIAN PENCARIAN & PENGHAPUSAN KAMAR ─────────────────
            System.out.println("\n>>> 2. Pengujian Pencarian & Operasi Penghapusan Kamar");
            Kamar temuK01 = kos.cariKamar("k01");
            assertTrue(temuK01 != null && temuK01.getNomorKamar().equals("K01"),
                       "Cari kamar persis case-insensitive ('k01' menemukan K01)");

            List<Kamar> cariSingle = kos.cariKamarSebagian("single");
            assertTrue(cariSingle.size() == 1 && cariSingle.get(0).getNomorKamar().equals("K01"),
                       "Cari kamar sebagian substring ('single' menemukan K01)");

            boolean hapusK99 = kos.hapusKamar("K99");
            assertTrue(!hapusK99 && kos.getDaftarKamar().size() == 2,
                       "Hapus kamar tidak terdaftar mengembalikan false tanpa error");

            // ── 3. PENGUJIAN PENYEWA, TAGIHAN, & CHECK-OUT ────────────────
            System.out.println("\n>>> 3. Pengujian Penyewa, Tagihan, dan Siklus Check-Out");
            Penyewa p1 = kos.daftarkanPenyewa("P01", "Budi Santoso", "081234567801", "K01");
            assertTrue(p1 != null && k1.isTerisi() && p1.getTagihan().getJumlahTagihan() == 500000,
                       "Daftarkan penyewa valid: K01 terisi dan tagihan dibuat otomatis");

            boolean duplikatPenyewaDitolak = false;
            try {
                kos.daftarkanPenyewa("p01", "Budi Kloning", "08129999", "K02");
            } catch (IllegalArgumentException e) {
                duplikatPenyewaDitolak = true;
            }
            assertTrue(duplikatPenyewaDitolak, "Tolak pendaftaran penyewa dengan ID duplikat ('p01')");

            boolean kamarTerisiDitolak = false;
            try {
                kos.daftarkanPenyewa("P02", "Siti Aminah", "081234567802", "K01");
            } catch (KamarTidakTersediaException e) {
                kamarTerisiDitolak = true;
            }
            assertTrue(kamarTerisiDitolak, "Tolak pendaftaran penyewa ke kamar yang sedang terisi");

            boolean hapusKamarTerisiDitolak = false;
            try {
                kos.hapusKamar("K01");
            } catch (IllegalStateException e) {
                hapusKamarTerisiDitolak = true;
            }
            assertTrue(hapusKamarTerisiDitolak && kos.cariKamar("K01") != null,
                       "Tolak hapus kamar yang sedang berstatus terisi (IllegalStateException)");

            boolean bayarNolDitolak = false;
            try {
                p1.bayarTagihan(0);
            } catch (IllegalArgumentException e) {
                bayarNolDitolak = true;
            }
            assertTrue(bayarNolDitolak, "Tolak pembayaran tagihan dengan nominal <= 0");

            boolean bayarKurangDitolak = false;
            try {
                p1.bayarTagihan(300000);
            } catch (PembayaranTidakCukupException e) {
                bayarKurangDitolak = e.getMessage().contains("kurang Rp 200000");
            }
            assertTrue(bayarKurangDitolak, "Tolak pembayaran tagihan kurang dari sisa (PembayaranTidakCukupException)");

            boolean checkoutGagal = false;
            try {
                p1.checkOut();
            } catch (TagihanBelumLunasException e) {
                checkoutGagal = true;
            }
            assertTrue(checkoutGagal && p1.isAktif() && k1.isTerisi(),
                       "Tolak check-out saat tagihan belum lunas (TagihanBelumLunasException)");

            Pembayaran bukti = p1.bayarTagihan(500000);
            p1.checkOut();
            assertTrue(p1.getTagihan().isLunas() && !p1.isAktif() && !k1.isTerisi() && bukti.getJumlah() == 500000,
                       "Pelunasan tagihan & check-out berhasil: K01 kembali Tersedia dan bukti terbentuk");

            boolean hapusAktifDitolak = false;
            Penyewa p2 = kos.daftarkanPenyewa("P02", "Siti Aminah", "081234567802", "K02");
            try {
                kos.hapusPenyewa("P02");
            } catch (IllegalStateException e) {
                hapusAktifDitolak = true;
            }
            assertTrue(hapusAktifDitolak, "Tolak hapus penyewa yang masih berstatus aktif menghuni");

            boolean hapusP1Sukses = kos.hapusPenyewa("P01");
            assertTrue(hapusP1Sukses && kos.cariPenyewa("P01") == null,
                       "Hapus penyewa yang sudah check-out (nonaktif) berhasil");

            // ── 4. PENGUJIAN REKAPITULASI & SIKOSCONTROLLER ────────────────
            System.out.println("\n>>> 4. Pengujian Rekapitulasi & SiKosController");
            Kamar k3 = new Kamar("K03", "VIP", 1200000);
            kos.tambahKamar(k3);
            double totalPotensi = kos.hitungPotensiPendapatan();
            int vipTersedia = kos.jumlahKamarTersediaPerTipe("VIP");
            assertTrue(totalPotensi == (500000 + 750000 + 1200000) && vipTersedia == 1,
                       "Hitung potensi omset dan kamar tersedia per tipe (Single, Double, VIP) akurat");

            SiKosController controller = new SiKosController(pathKamar, pathPenyewa);
            controller.tambahKamar("K01", "Single", "500000");
            controller.tambahKamar("K02", "Double", "750000");
            assertTrue(controller.isBerubah(), "SiKosController: flag 'berubah' otomatis bernilai true saat ada data baru");

            controller.simpan();
            assertTrue(!controller.isBerubah() && Files.exists(pathKamar) && Files.exists(pathPenyewa),
                       "Persistensi SiKosController: simpan berkas berhasil dan flag berubah menjadi false");

            // ── 5. PENGUJIAN TRUE ATOMIC ROLLBACK ─────────────────────────
            System.out.println("\n>>> 5. Pengujian True Atomic Rollback Antar-Berkas");
            // Catat state sebelum simulasi kegagalan
            int kamarSebelum = controller.getKos().getDaftarKamar().size();

            // Uji Rollback 1: berkas kamar.txt korup
            Path kamarKorup = testDir.resolve("kamar_corrupt.txt");
            Path penyewaValid = testDir.resolve("penyewa_valid.txt");
            Files.writeString(kamarKorup, "K01|Single|500000|false\nBARIS_RUSAK_TIDAK_LENGKAP\nK02|Double|750000|false");
            Files.writeString(penyewaValid, "");

            boolean rollbackKamarSukses = false;
            try {
                SiKosRepository.muat(controller.getKos(), kamarKorup, penyewaValid);
            } catch (IOException e) {
                rollbackKamarSukses = e.getMessage().contains("kamar.txt salah pada baris 2") &&
                                      controller.getKos().getDaftarKamar().size() == kamarSebelum;
            }
            assertTrue(rollbackKamarSukses, "Atomic Rollback: kamar.txt rusak ditolak pada baris 2 & state Kos lama utuh 100%");

            // Uji Rollback 2: berkas penyewa.txt merujuk kamar yang tidak ada
            Path kamarValid = testDir.resolve("kamar_valid.txt");
            Path penyewaKamarTidakAda = testDir.resolve("penyewa_invalid_kamar.txt");
            Files.writeString(kamarValid, "K01|Single|500000|false\nK02|Double|750000|false\n");
            Files.writeString(penyewaKamarTidakAda, "P01|Budi|081234|K99|true|500000|500000|true\n");

            boolean rollbackRelasiSukses = false;
            try {
                SiKosRepository.muat(controller.getKos(), kamarValid, penyewaKamarTidakAda);
            } catch (IOException e) {
                rollbackRelasiSukses = e.getMessage().contains("K99") &&
                                       controller.getKos().getDaftarKamar().size() == kamarSebelum;
            }
            assertTrue(rollbackRelasiSukses, "Atomic Rollback: penyewa.txt merujuk kamar tidak terdaftar (K99) ditolak & state utuh");

            // Uji Rollback 3: Inkonsistensi data dua arah (kamar terisi tapi tidak ada penyewa aktif)
            Path kamarTerisi = testDir.resolve("kamar_inconsistent.txt");
            Path penyewaKosong = testDir.resolve("penyewa_inconsistent.txt");
            Files.writeString(kamarTerisi, "K01|Single|500000|true\n"); // terisi = true
            Files.writeString(penyewaKosong, ""); // tidak ada penyewa aktif

            boolean rollbackKonsistensiSukses = false;
            try {
                SiKosRepository.muat(controller.getKos(), kamarTerisi, penyewaKosong);
            } catch (IOException e) {
                rollbackKonsistensiSukses = e.getMessage().contains("Inkonsistensi data: Kamar K01 berstatus terisi") &&
                                            controller.getKos().getDaftarKamar().size() == kamarSebelum;
            }
            assertTrue(rollbackKonsistensiSukses, "Atomic Rollback: inkonsistensi status terisi tanpa penyewa aktif ditolak & state utuh");

            // ── 6. PENGUJIAN PENUNGGAKAN (HARIAN, MINGGUAN, BULANAN) & BUNGA 0.5% ───
            System.out.println("\n>>> 6. Pengujian Penunggakan (Harian/Mingguan/Bulanan) & Bunga 0,5%");
            SiKosController ctrlT = new SiKosController(testDir.resolve("k_t.txt"), testDir.resolve("p_t.txt"));
            ctrlT.tambahKamar("K10", "Single", "500000");
            Penyewa pt = ctrlT.daftarkanPenyewa("P10", "Andi Wijaya", "08120001", "K10");

            // Skenario 28: Penunggakan Harian 4 hari @ 0,5% -> bunga = 4 * 0.005 * 500000 = 10000
            ctrlT.aturTunggakanPenyewa("P10", PeriodeTunggakan.HARIAN, 4);
            assertTrue(pt.getTagihan().hitungBunga() == 10000 && pt.getTagihan().getSisa() == 510000 && ctrlT.isBerubah(),
                       "Penunggakan Harian (4 hari x 0,5%): bunga Rp 10.000, sisa Rp 510.000");

            // Skenario 29: Penunggakan Mingguan 2 minggu @ 0,5% -> bunga = 2 * 0.005 * 500000 = 5000
            ctrlT.aturTunggakanPenyewa("P10", PeriodeTunggakan.MINGGUAN, 2);
            assertTrue(pt.getTagihan().hitungBunga() == 5000 && pt.getTagihan().getSisa() == 505000,
                       "Penunggakan Mingguan (2 minggu x 0,5%): bunga Rp 5.000, sisa Rp 505.000");

            // Skenario 30: Penunggakan Bulanan 3 bulan @ 0,5% -> bunga = 3 * 0.005 * 500000 = 7500
            ctrlT.aturTunggakanPenyewa("P10", PeriodeTunggakan.BULANAN, 3);
            assertTrue(pt.getTagihan().hitungBunga() == 7500 && pt.getTagihan().getSisa() == 507500,
                       "Penunggakan Bulanan (3 bulan x 0,5%): bunga Rp 7.500, sisa Rp 507.500");

            // Skenario 31: Persistensi simpan & muat ulang mempertahankan penunggakan 11 kolom
            ctrlT.simpan();
            SiKosController ctrlReload = new SiKosController(testDir.resolve("k_t.txt"), testDir.resolve("p_t.txt"));
            ctrlReload.muatUlang();
            Penyewa ptReload = ctrlReload.getKos().cariPenyewa("P10");
            assertTrue(ptReload != null && ptReload.getTagihan().getPeriodeTunggakan() == PeriodeTunggakan.BULANAN &&
                       ptReload.getTagihan().getLamaTunggakan() == 3 && ptReload.getTagihan().hitungBunga() == 7500,
                       "Persistensi CSV: simpan & muat ulang mempertahankan periode Bulanan, 3 bulan, bunga Rp 7.500");

            // Skenario 32: Tolak bayar hanya pokok (500rb) saat ada bunga, sukses jika bayar 507.500 & tolak ubah tunggakan pasca lunas
            boolean bayarTanpaBungaDitolak = false;
            try {
                ctrlReload.bayarTagihan("P10", 500000);
            } catch (PembayaranTidakCukupException e) {
                bayarTanpaBungaDitolak = e.getMessage().contains("kurang Rp 7500");
            }
            Pembayaran buktiBunga = ctrlReload.bayarTagihan("P10", 507500);
            boolean ubahTunggakanLunasDitolak = false;
            try {
                ctrlReload.aturTunggakanPenyewa("P10", PeriodeTunggakan.HARIAN, 1);
            } catch (IllegalStateException e) {
                ubahTunggakanLunasDitolak = true;
            }
            assertTrue(bayarTanpaBungaDitolak && ptReload.getTagihan().isLunas() &&
                       buktiBunga.getKeterangan().contains("bunga tunggakan") && ubahTunggakanLunasDitolak,
                       "Pembayaran mencakup bunga 0,5% wajib lunas & tolak tunggakan pasca lunas");

            // Skenario 33: Tolak nilai lama tunggakan negatif / persentase bunga invalid
            boolean lamaNegatifDitolak = false;
            try {
                pt.aturTunggakan(PeriodeTunggakan.HARIAN, -1, 0.5);
            } catch (IllegalArgumentException e) {
                lamaNegatifDitolak = true;
            }
            assertTrue(lamaNegatifDitolak, "Invariant Tunggakan: tolak lama penunggakan negatif");

            System.out.println("\n=================================================================");
            System.out.println("  HASIL AKHIR: " + suksesUji + " / " + totalUji + " SKENARIO BERHASIL LULUS 100%!");
            System.out.println("=================================================================");

        } catch (Exception e) {
            System.err.println("Terjadi error tak terduga: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        } finally {
            // Bersihkan file uji sementara
            try {
                if (Files.exists(testDir)) {
                    Files.walk(testDir)
                         .sorted((a, b) -> b.compareTo(a))
                         .forEach(p -> { try { Files.deleteIfExists(p); } catch (Exception ignored) {} });
                }
            } catch (Exception ignored) {}
        }
    }
}
