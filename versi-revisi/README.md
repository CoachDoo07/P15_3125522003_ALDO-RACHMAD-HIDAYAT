# SiKos (Sistem Informasi Kos) — Aplikasi Desktop Java Swing
**Demonstrasi Proyek dan Evaluasi Pemahaman Individu (Modul 15)**  
*Praktikum Pemrograman Berorientasi Objek — D3 Teknik Informatika, PENS PSDKU Sumenep*

---

### IDENTITAS MAHASISWA
- **Nama** : Aldo Rachmad Hidayat
- **NRP**  : 3125522003
- **Prodi**: D3 Teknik Informatika — PENS PSDKU Sumenep
- **Mata Kuliah**: Praktikum Pemrograman Berorientasi Objek (PBO)
- **Pertemuan**: 15 (Demonstrasi Proyek dan Evaluasi Pemahaman Individu)

---

## 1. Deskripsi Proyek
**SiKos (Sistem Informasi Kos)** adalah aplikasi pengelolaan hunian kos berbasis desktop (Java Swing) yang dibangun secara mandiri untuk mendemonstrasikan penguasaan prinsip Pemrograman Berorientasi Objek (OOP), arsitektur *Separation of Concerns* (MVC), dan persistensi berkas fisik berkeandalan tinggi dengan algoritma **True Atomic Rollback**.

Aplikasi ini mengadopsi struktur modular dengan total **23 berkas Java** (22 kelas aplikasi + 1 berkas pengujian otomatis):
1. **Lapisan Tampilan (View - Java Swing)**: `Main`, `MainFrame`, `DashboardPanel`, `KamarPanel`, `PenyewaPanel`, `KamarTableModel`, `PenyewaTableModel`. Bertugas menyajikan antarmuka visual, merespons aksi interaktif pengguna dengan Look and Feel Nimbus, serta mengatur status tombol aksi secara kontekstual mengikuti baris tabel yang dipilih.
2. **Lapisan Pengendali (Controller)**: `SiKosController`. Kelas Java murni yang steril dari dependensi pustaka GUI (`java.awt.*` dan `javax.swing.*`), mengelola status perubahan (*dirty flag* `berubah`), dan menghubungkan komponen tampilan dengan domain serta persistensi.
3. **Lapisan Utilitas (Utilities)**: `SiKosPath` (resolusi jalur direktori data secara dinamis) dan `FormatRupiah` (standarisasi pemformatan nominal mata uang seragam).
4. **Lapisan Layanan Domain (Service)**: `Kos`. Pengelola koleksi in-memory kamar dan penyewa, kalkulasi hunian dan potensi omset, serta pencarian case-insensitive dan substring.
5. **Lapisan Entitas Domain & Kontrak**: `Kamar`, `Penyewa`, `Tagihan`, `Pembayaran`, `Pengguna`, `PemilikKos`, serta antarmuka kontrak `DapatDicekStatus`. Menegakkan *class invariant fail-fast* langsung pada konstruktor.
6. **Lapisan Persistensi & Error Handling**: `SiKosRepository` (pembacaan dua tahap / *staged parsing* dan *atomic rollback*), serta Custom Checked Exceptions (`KamarTidakTersediaException`, `TagihanBelumLunasException`, `PembayaranTidakCukupException`).

---

## 2. Tangkapan Layar Antarmuka Aplikasi (Swing GUI)

Antarmuka aplikasi dibangun dengan ukuran awal 1000x680 piksel (responsif hingga batas minimum 900x600 piksel) tanpa menggunakan karakter emoji:

### A. Tab Ringkasan (Dashboard 4 Kartu Metrik & Laporan Teks Modal)
![Dashboard Ringkasan](docs/screenshots/01_ringkasan_1000x680.png)
*Tampilan 4 kartu metrik utama (Total Kamar, Kamar Tersedia, Penyewa Aktif, Potensi Omset), tabel ketersediaan per tipe kamar, tagihan belum lunas, dan tombol modal laporan teks.*

### B. Tab Kamar (Tabel Status Terwarnai & Form Input Fail-Fast)
![Manajemen Kamar](docs/screenshots/02_kamar_1000x680.png)
*Pencarian real-time via DocumentListener, checkbox 'Cocok persis', harga rata kanan berformat Rupiah, pewarnaan status (Tersedia hijau, Terisi abu-abu gelap), dan tombol Hapus dinamis.*

### C. Tab Penyewa (Pendaftaran Kamar Kosong & Aksi Kontekstual)
![Manajemen Penyewa](docs/screenshots/03_penyewa_1000x680.png)
*Form input proporsional (GridBagLayout weightx=1.0), combo box kamar kosong dinamis, dan status tombol Bayar/Check-out/Hapus yang aktif secara kontekstual mengikuti status baris terpilih.*

---

## 3. Persyaratan Sistem & Petunjuk Eksekusi
- **Kebutuhan Sistem**: Java Development Kit 17+ (telah diuji dan terverifikasi pada OpenJDK 25). Pustaka standar JDK murni tanpa dependensi eksternal (Tanpa Maven/Gradle/JavaFX).
- **Format & Lokasi Penyimpanan**: Seluruh data aktif disimpan dalam format CSV pipa (`|`) di dalam direktori `data/` (`data/kamar.txt` dan `data/penyewa.txt`) sebagai **Single Source of Truth**. Cadangan bersih tersedia di `data-contoh/`.

### A. Eksekusi Mandiri Cepat (Tanpa Membuka Terminal)
- **Windows**: Klik ganda pada `run.bat` atau jalankan via Command Prompt:
  ```cmd
  run.bat
  ```
- **Linux / macOS**: Berikan izin eksekusi lalu jalankan:
  ```bash
  chmod +x run.sh
  ./run.sh
  ```

### B. Menjalankan via Executable JAR (`SiKos.jar`)
Aplikasi telah dipaketkan ke dalam berkas `SiKos.jar` dengan manifest `Main-Class: Main`. Anda dapat membukanya secara langsung dengan:
- Klik ganda pada berkas `SiKos.jar`, atau
- Perintah terminal:
  ```bash
  java -jar SiKos.jar
  ```
- Jika ingin membuat ulang berkas JAR dari kode sumber:
  ```cmd
  build-jar.bat   # Windows
  ./build-jar.sh  # Linux / macOS
  ```

### C. Kompilasi & Eksekusi Manual (CLI)
1. Buka terminal pada folder proyek:
   ```cmd
   javac -encoding UTF-8 -d bin src/*.java
   ```
2. Jalankan aplikasi Desktop GUI:
   ```cmd
   java -cp bin Main
   ```
3. Jalankan pengujian otomatis headless (27 skenario):
   ```cmd
   java -cp bin TestSiKos
   ```

---

## 4. Struktur Direktori Proyek

```text
.
├── src/                               # 23 berkas kode sumber Java (Default Package)
│   ├── Main.java                      # Titik masuk utama Swing (Nimbus Look & Feel)
│   ├── MainFrame.java                 # Jendela utama JFrame (Menu, Badge status simpan dinamis)
│   ├── DashboardPanel.java            # Panel rekapitulasi 4 kartu metrik & dialog laporan
│   ├── KamarPanel.java                # Panel kamar (pencarian real-time, form fail-fast)
│   ├── PenyewaPanel.java              # Panel penyewa (form proporsional, aksi kontekstual)
│   ├── KamarTableModel.java           # AbstractTableModel untuk JTable kamar
│   ├── PenyewaTableModel.java         # AbstractTableModel untuk JTable penyewa
│   ├── SiKosController.java           # Controller murni tanpa import Swing (manajer dirty flag)
│   ├── SiKosPath.java                 # Utilitas resolusi path direktori portabel
│   ├── FormatRupiah.java              # Utilitas format mata uang standar ("Rp 500.000")
│   ├── Kos.java                       # Service pengelola koleksi hunian & kalkulasi omset
│   ├── Kamar.java                     # Entitas kamar (implements DapatDicekStatus)
│   ├── Penyewa.java                   # Entitas penyewa (extends Pengguna, factory dariCSV)
│   ├── Pengguna.java                  # Abstract base class pengguna (nama, noTelepon)
│   ├── PemilikKos.java                # Entitas pemilik kos (extends Pengguna)
│   ├── Tagihan.java                   # Entitas tagihan sewa bulanan
│   ├── Pembayaran.java                # Entitas rekaman bukti pembayaran sah
│   ├── DapatDicekStatus.java          # Interface kontrak getStatus()
│   ├── SiKosRepository.java           # Persistensi True Atomic Rollback dua berkas
│   ├── KamarTidakTersediaException.java # Checked Exception: kamar sudah terisi
│   ├── TagihanBelumLunasException.java  # Checked Exception: check-out ditolak karena tunggakan
│   ├── PembayaranTidakCukupException.java # Checked Exception: pembayaran kurang dari sisa
│   └── TestSiKos.java                 # Runner pengujian otomatis 27 skenario headless
│
├── bin/                               # Direktori luaran bytecode (*.class)
├── data/                              # Single Source of Truth data aktif aplikasi
│   ├── kamar.txt                      # Berkas data kamar aktif
│   └── penyewa.txt                    # Berkas data penyewa aktif
├── data-contoh/                       # Cadangan data awal bersih (master reset)
│   ├── kamar.txt                      # 5 data kamar awal (K01 - K05)
│   └── penyewa.txt                    # 2 data penyewa awal (1 aktif belum lunas, 1 checkout)
├── docs/
│   └── screenshots/                   # Tangkapan layar GUI resolusi tinggi (PNG)
├── uml/                               # Berkas sumber diagram PlantUML dan gambar PNG
│   ├── usecase.puml & usecase.png     # Use Case Diagram
│   ├── activity.puml & activity.png   # Activity Diagram (Atomic rollback khusus jalur gagal)
│   ├── sequence.puml & sequence.png   # Sequence Diagram (Lifelines rapi & alt fragments)
│   ├── class.puml & class.png         # Class Diagram arsitektur lengkap 23 file Java
│   └── UML-SiKos-P15.pdf              # Dokumen PDF 4 halaman diagram UML resmi
│
├── tools/                             # Skrip otomatisasi pengujian visual & pembuatan dokumen
│   ├── ScreenshotHarness.java         # Generator tangkapan layar off-screen headless
│   ├── generate_uml_perfect.py        # Generator dokumen UML ReportLab & PyMuPDF
│   └── generate_pptx_perfect.py       # Generator slide presentasi resmi 5 halaman
│
├── versi-demonstrasi/                 # Salinan beku mandiri lengkap untuk demonstrasi Modul 15
├── versi-revisi/                      # Salinan kerja mandiri lengkap untuk revisi tugas mendatang
├── run.bat & run.sh                   # Skrip kompilasi dan eksekusi
├── build-jar.bat & build-jar.sh       # Skrip perakit SiKos.jar
├── SiKos.jar                          # Executable JAR siap pakai
├── presentasi.pptx                    # Slide presentasi 5 halaman widescreen 16:9
├── UML-SiKos-P15.pdf                  # Dokumen 4 halaman resmi diagram UML P15
├── catatan-perbaikan.md               # Evaluasi 5 prioritas temuan nyata dan solusinya
└── refleksi-individu.md               # Panduan lembar refleksi mahasiswa dengan tag [TULIS SENDIRI]
```

---

## 5. Pemetaan Prinsip Pemrograman Berorientasi Objek (OOP)

| No | Prinsip OOP | Bukti Kelas / Antarmuka | Penjelasan Implementasi Konkret |
|:---:|---|---|---|
| 1 | **Encapsulation** | `Kamar`, `Penyewa`, `Tagihan`, `Pembayaran`, `Pengguna`, `Kos` | Seluruh atribut bernilai `private` atau `protected`. Akses hanya melalui getter dan metode mutasi terverifikasi. Invariant fail-fast pada konstruktor menjamin data selalu valid (menolak string kosong, spasi saja, karakter pemisah `'\|'`, dan nominal `<= 0`). |
| 2 | **Inheritance** | `PemilikKos extends Pengguna`, `Penyewa extends Pengguna` | Kelas turunan mewarisi atribut `nama`, `noTelepon`, serta logika validasi identitas dari kelas induk abstrak `Pengguna`. |
| 3 | **Abstraction** | `abstract class Pengguna` | Mendeklarasikan method abstrak `public abstract String getPeran()`. Kelas abstrak tidak dapat diinstansiasi secara langsung tanpa realisasi konkret perannya. |
| 4 | **Polymorphism** | `Pengguna.getPeran()` pada `PemilikKos` & `Penyewa` | Pemanggilan `p.getPeran()` dieksekusi secara dinamis saat runtime sesuai objek riil (mengembalikan `"Pemilik Kos"` atau `"Penyewa"`). |
| 5 | **Interface** | `DapatDicekStatus` diwujudkan oleh `Kamar` | Kontrak metode `public String getStatus()` diimplementasikan konkret pada `Kamar` untuk mengembalikan status operasional (`"Tersedia"` atau `"Terisi"`). |
| 6 | **Exception Handling** | `KamarTidakTersediaException`, `TagihanBelumLunasException`, `PembayaranTidakCukupException` | Checked exceptions khusus yang membawa pesan kontekstual penolakan operasi bisnis secara terstruktur untuk ditangkap oleh controller dan ditampilkan pada dialog antarmuka. |
| 7 | **Collections Framework** | `Kos` (`ArrayList<Kamar>`, `ArrayList<Penyewa>`) | Manajemen data in-memory menggunakan `java.util.List` dan `java.util.ArrayList`, dilengkapi mekanisme pencarian case-insensitive dan pencarian sebagian (substring). |
| 8 | **True Atomic Rollback File I/O** | `SiKosRepository` | Pembacaan dua tahap (*staged parsing*): berkas dibaca ke koleksi sementara (`sementaraKamar`, `sementaraPenyewa`). Validasi format baris, duplikasi, dan integritas dua arah (`kamar.isTerisi() <=> tepat 1 penyewa aktif`) dilakukan menyeluruh. Koleksi memori HANYA diperbarui jika kedua berkas 100% valid. |

---

## 6. Tabel Hasil Pengujian Fungsional (TestSiKos.java)
Pengujian otomatis dilakukan secara independen terhadap logika domain, integritas data, dan controller melalui program `TestSiKos.java`. Sebanyak **27 skenario pengujian** dieksekusi dan seluruhnya menghasilkan status **PASS (100%)**:

| No | Skenario Pengujian | Input / Operasi | Hasil yang Diharapkan | Status |
|:---:|---|---|---|:---:|
| 1 | Koleksi awal Kos kosong | `new Kos("Kos Sejahtera")` | `daftarKamar` dan `daftarPenyewa` berukuran 0 | **PASS** |
| 2 | Tambah 2 kamar valid | `tambahKamar(K01, K02)` | Kamar bertambah 2, status keduanya Tersedia | **PASS** |
| 3 | Tolak kamar nomor duplikat | `tambahKamar(k01)` (huruf kecil) | Melempar `IllegalArgumentException` (case-insensitive) | **PASS** |
| 4 | Invariant: nomor kamar spasi | `new Kamar("   ", "Single", 500000)` | Melempar `IllegalArgumentException` (fail-fast) | **PASS** |
| 5 | Invariant: tipe kamar spasi | `new Kamar("K03", "  ", 500000)` | Melempar `IllegalArgumentException` (fail-fast) | **PASS** |
| 6 | Invariant: nomor mengandung `'\|'` | `new Kamar("K03\|X", "Single", 500000)` | Melempar `IllegalArgumentException` (karakter ilegal) | **PASS** |
| 7 | Invariant: tipe mengandung `'\|'` | `new Kamar("K03", "VIP\|Deluxe", 500000)` | Melempar `IllegalArgumentException` (karakter ilegal) | **PASS** |
| 8 | Invariant: harga sewa `<= 0` | `new Kamar("K03", "Single", -100000)` | Melempar `IllegalArgumentException` (harga negatif) | **PASS** |
| 9 | Cari kamar persis | `cariKamar("k01")` | Menemukan objek kamar K01 secara case-insensitive | **PASS** |
| 10 | Cari kamar substring | `cariKamarSebagian("single")` | Menemukan daftar kamar ber-tipe Single | **PASS** |
| 11 | Hapus kamar tidak terdaftar | `hapusKamar("K99")` | Mengembalikan `false` tanpa error dan state utuh | **PASS** |
| 12 | Daftarkan penyewa valid | `daftarkanPenyewa("P01", ... , "K01")` | K01 berubah Terisi, tagihan dibuat Rp 500.000 | **PASS** |
| 13 | Tolak ID penyewa duplikat | `daftarkanPenyewa("p01", ... , "K02")` | Melempar `IllegalArgumentException` (duplikasi ID) | **PASS** |
| 14 | Tolak daftar ke kamar terisi | `daftarkanPenyewa("P02", ... , "K01")` | Melempar `KamarTidakTersediaException` | **PASS** |
| 15 | Tolak hapus kamar terisi | `hapusKamar("K01")` | Melempar `IllegalStateException` (kamar berpenghuni) | **PASS** |
| 16 | Tolak bayar tagihan `<= 0` | `p1.bayarTagihan(0)` | Melempar `IllegalArgumentException` (nominal tidak valid) | **PASS** |
| 17 | Tolak bayar tagihan kurang | `p1.bayarTagihan(300000)` dari 500rb | Melempar `PembayaranTidakCukupException` ("kurang Rp 200000") | **PASS** |
| 18 | Tolak check-out belum lunas | `p1.checkOut()` sebelum lunas | Melempar `TagihanBelumLunasException`, status tetap aktif | **PASS** |
| 19 | Pelunasan & check-out sukses | `p1.bayarTagihan(500000); checkOut()` | Tagihan lunas, penyewa nonaktif, K01 kembali Tersedia | **PASS** |
| 20 | Tolak hapus penyewa aktif | `hapusPenyewa("P02")` saat aktif | Melempar `IllegalStateException` | **PASS** |
| 21 | Hapus penyewa nonaktif | `hapusPenyewa("P01")` pasca check-out | Berhasil menghapus riwayat dari koleksi kos | **PASS** |
| 22 | Kalkulasi omset & filter tipe | `hitungPotensiPendapatan()` & per tipe | Akumulasi potensi omset dan kamar per tipe tepat | **PASS** |
| 23 | Controller: deteksi flag berubah | `controller.tambahKamar(...)` | `controller.isBerubah()` otomatis bernilai `true` | **PASS** |
| 24 | Controller: reset flag pasca simpan | `controller.simpan()` | Berkas fisik tertulis, flag `berubah` menjadi `false` | **PASS** |
| 25 | Rollback: berkas kamar rusak | Baris ke-2 `kamar.txt` tidak lengkap | Ditolak pada baris 2, memori lama dipertahankan 100% | **PASS** |
| 26 | Rollback: kamar penyewa tidak ada | `penyewa.txt` merujuk kamar K99 | Ditolak karena K99 tidak ada, memori lama aman | **PASS** |
| 27 | Rollback: inkonsistensi dua arah | Kamar K01 terisi tapi penyewa kosong | Ditolak karena inkonsistensi status, memori lama utuh | **PASS** |

---

## 7. Panduan Alur Uji Dosen Penguji Saat Demonstrasi
Penguji/Dosen dapat memverifikasi sistem secara runtut melalui langkah berikut:
1. **Luncurkan Aplikasi**: Klik ganda `run.bat` atau `SiKos.jar`. Jendela desktop 1000x680 terbuka di tengah layar dengan Look and Feel Nimbus.
2. **Periksa Dashboard**: Perhatikan 4 kartu metrik (Total Kamar, Kamar Tersedia, Penyewa Aktif, Potensi Omset). Klik tombol **Lihat Laporan Teks** untuk memunculkan rekapitulasi kos formal yang mencantumkan nama pemilik kos "Ilham".
3. **Uji Tambah & Cari Kamar**:
   - Pada Tab Kamar, masukkan Nomor `K06`, Tipe `VIP`, Harga `1200000`. Klik tombol **Tambah Kamar** -> Sukses bertambah.
   - Ketik `k06` pada kolom pencarian dan centang "Cocok persis" -> Baris kamar ditemukan seketika.
   - Hapus teks pencarian -> Seluruh kamar kembali tampil.
4. **Uji Validasi Fail-Fast**:
   - Coba tambahkan kamar nomor `k06` kembali -> Muncul dialog peringatan penolakan duplikasi.
   - Coba masukkan nomor `K07|X` atau harga `-50000` -> Konstruktor fail-fast menolak dan menampilkan dialog penolakan.
5. **Uji Transaksi Pembayaran & Check-Out**:
   - Pada Tab Penyewa, pilih penyewa aktif `Budi Santoso` (menempati K01, tagihan Rp 500.000).
   - Tombol **Check-out** dan **Bayar Tagihan** otomatis aktif. Klik **Check-out** -> Ditolak karena tagihan belum lunas.
   - Klik **Bayar Tagihan**, masukkan nominal `300000` -> Ditolak dengan pesan jelas: *"Pembayaran kurang Rp 200.000"*.
   - Masukkan nominal `500000` -> Pembayaran diterima, kwitansi pembayaran tercetak.
   - Klik **Check-out** -> Berhasil! Status hunian berubah non-aktif dan Kamar K01 otomatis kembali berstatus Tersedia di tab Kamar.
6. **Uji Proteksi Unsaved Changes**:
   - Perhatikan badge merah pada status bar: `[Belum Disimpan]`.
   - Coba tutup jendela aplikasi atau pilih Menu File -> Muat Ulang Data -> Sistem memunculkan dialog pengaman yang mewajibkan pengetikan kata `"YA"`.
   - Tekan pintasan keyboard `Ctrl+S` -> Data tersimpan rapi ke `data/kamar.txt` dan `data/penyewa.txt`, badge status berubah hijau: `[Tersimpan]`.
