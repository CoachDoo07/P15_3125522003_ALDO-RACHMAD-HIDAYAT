# Panduan & Lembar Refleksi Individu Mahasiswa
**Demonstrasi Proyek dan Evaluasi Pemahaman Individu (Modul 15)**  
*Praktikum Pemrograman Berorientasi Objek — D3 Teknik Informatika, PENS PSDKU Sumenep*

---

### IDENTITAS MAHASISWA
- **Nama Lengkap** : Aldo Rachmad Hidayat
- **NRP**          : 3125522003
- **Program Studi**: D3 Teknik Informatika
- **Kampus**       : PENS PSDKU Sumenep
- **Mata Kuliah**  : Praktikum Pemrograman Berorientasi Objek (PBO)
- **Topik Proyek** : SiKos (Sistem Informasi Kos) — Aplikasi Desktop Java Swing

---

### PETUNJUK PENGISIAN REFLEKSI
Dokumen ini dirancang sebagai panduan persiapan evaluasi lisan dan wawancara kode sumber individu dengan dosen penguji. Isilah bagian bertanda `[TULIS SENDIRI]` berdasarkan pemahaman teknis Anda selama mengonstruksi, menguji, dan merefaktor proyek SiKos. Gunakan petunjuk teknis yang disediakan di tiap bagian sebagai acuan jawaban.

---

### 1. Kontribusi yang Dapat Dibuktikan Secara Teknis
*Petunjuk: Tuliskan secara spesifik bagian arsitektur kode atau algoritma yang Anda bangun sendiri dan dapat dibuktikan keandalannya melalui kode sumber atau hasil pengujian otomatis.*

- **Pemisahan Controller Bebas Dependensi Swing (`SiKosController.java`)**
  - *Petunjuk Teknis*: Jelaskan mengapa controller tidak mengimpor `java.awt.*` maupun `javax.swing.*`, bagaimana state `berubah` (dirty flag) dikelola, dan buktikan dengan jalannya 27 skenario pengujian di `TestSiKos.java` secara headless tanpa memerlukan tampilan GUI.
  - *Refleksi Anda*:
    `[TULIS SENDIRI: Jelaskan pengalaman Anda merancang SiKosController, bagaimana membedakan tugas antara controller dan view, serta bagaimana Anda membuktikan keandalan controller menggunakan pengujian otomatis TestSiKos.]`

- **Implementasi True Atomic Rollback Dua Berkas (`SiKosRepository.java`)**
  - *Petunjuk Teknis*: Jelaskan teknik *staged parsing* (pembacaan berkas fisik ke koleksi penampung sementara terlebih dahulu), validasi format baris per nomor baris, dan validasi integritas referensial dua arah (`kamar.isTerisi() <=> tepat satu penyewa aktif`). Jelaskan mengapa penggantian data di memori hanya dilakukan jika kedua berkas 100% valid.
  - *Refleksi Anda*:
    `[TULIS SENDIRI: Jelaskan bagaimana Anda mencegah terjadinya split-brain atau data korup jika berkas penyewa.txt rusak sebagian saat berkas kamar.txt sudah dibaca.]`

- **Penegakan Invariant Fail-Fast di Konstruktor Entitas Domain**
  - *Petunjuk Teknis*: Tunjukkan konstruktor pada `Kamar`, `Pengguna`, `Penyewa`, dan `Tagihan`. Jelaskan mengapa validasi string kosong/spasi, pembersihan spasi (*trim*), larangan karakter pipa pemisah `'|'`, dan validasi angka `> 0` diletakkan di konstruktor entitas, bukan hanya pada form antarmuka GUI.
  - *Refleksi Anda*:
    `[TULIS SENDIRI: Jelaskan alasan teknis menolak nilai ilegal langsung saat instansiasi objek dan bagaimana custom checked exception membantu menangkap kesalahan sejak dini.]`

---

### 2. Keputusan Desain yang Paling Dipahami
*Petunjuk: Jelaskan mengapa Anda memilih keputusan arsitektur tertentu dibandingkan alternatif lain, beserta trade-off dan manfaat jangka panjangnya bagi pemeliharaan sistem.*

- **Penyimpanan Berkas Terpusat (Single Source of Truth) via `SiKosPath.java`**
  - *Petunjuk Teknis*: Jelaskan masalah yang terjadi ketika data ganda tersimpan di folder `src/` dan root folder proyek. Jelaskan bagaimana kelas utilitas `SiKosPath` mendeteksi lokasi direktori kerja secara dinamis dan mengarahkan pembacaan/penulisan secara konsisten ke folder `data/` dengan cadangan aman di `data-contoh/`.
  - *Refleksi Anda*:
    `[TULIS SENDIRI: Uraikan mengapa pemusatan folder data/ penting untuk portabilitas program saat dijalankan via run.bat, CLI, maupun berkas SiKos.jar.]`

- **Pemisahan Model Tabel Swing (`KamarTableModel.java` & `PenyewaTableModel.java`)**
  - *Petunjuk Teknis*: Jelaskan mengapa pemanfaatan `AbstractTableModel` jauh lebih baik daripada memanipulasi `DefaultTableModel` secara langsung atau mengisi `JTable` manual dengan array string. Jelaskan bagaimana status seleksi baris tabel mengendalikan aktivasi tombol Bayar, Check-out, dan Hapus secara kontekstual.
  - *Refleksi Anda*:
    `[TULIS SENDIRI: Jelaskan bagaimana pemisahan table model mempermudah pembaruan data tampilan secara dinamis saat terjadi mutasi data tanpa mengganggu struktur antarmuka.]`

- **Format Rupiah Terstandarisasi (`FormatRupiah.java`)**
  - *Petunjuk Teknis*: Jelaskan latar belakang pembuatan kelas utilitas `FormatRupiah` untuk menyeragamkan tampilan angka di seluruh kartu dashboard, tabel kamar, tabel penyewa, dialog tagihan, dan laporan teks tanpa menimbulkan inkonsistensi string ("Rp500.000" vs "Rp 500000").
  - *Refleksi Anda*:
    `[TULIS SENDIRI: Tuliskan manfaat penggunaan pemusatan pemformatan angka terhadap kemudahan membaca nominal sewa dan omset.]`

---

### 3. Pemahaman Alur Data dan Penanganan Kesalahan (Error Handling)
*Petunjuk: Jelaskan pemahaman Anda terhadap siklus hidup data mulai dari input pengguna, pemrosesan bisnis, hingga persistensi fisik di media penyimpanan.*

- **Alur Transaksi Sewa Kamar dan Pembayaran Tagihan**
  - *Pertanyaan Panduan*: Apa yang terjadi ketika penyewa baru mendaftar? Mengapa sistem menolak jika kamar yang dipilih sudah berstatus terisi? Bagaimana hubungan antara `Penyewa`, `Kamar`, dan objek `Tagihan`?
  - *Jawaban Anda*:
    `[TULIS SENDIRI: Rangkum urutan pembuatan objek Penyewa, perubahan status kamar menjadi terisi, pembuatan tagihan otomatis, hingga proses pelunasan dan check-out.]`

- **Hierarki dan Strategi Custom Checked Exceptions**
  - *Pertanyaan Panduan*: Sebutkan 3 custom checked exceptions yang Anda buat (`KamarTidakTersediaException`, `TagihanBelumLunasException`, `PembayaranTidakCukupException`). Mengapa menggunakan *checked exception* (turunan `Exception`) alih-alih *unchecked exception* (`RuntimeException`) untuk skenario bisnis tersebut?
  - *Jawaban Anda*:
    `[TULIS SENDIRI: Jelaskan mengapa ketiga kasus di atas merupakan kondisi abnormal bisnis yang wajib diantisipasi oleh pemanggil method, serta bagaimana UI menampilkan dialog pesan penolakan yang ramah pengguna.]`

- **Proteksi Unsaved Changes dan Dirty Flag**
  - *Pertanyaan Panduan*: Bagaimana cara kerja indikator badge simpan (warna hijau "Tersimpan" vs merah "Belum Disimpan")? Mengapa pengguna diwajibkan mengetik kata `"YA"` saat hendak menutup aplikasi atau memuat ulang data jika masih ada perubahan yang belum disimpan?
  - *Jawaban Anda*:
    `[TULIS SENDIRI: Ceritakan implementasi pelacakan dirty flag pada SiKosController dan penanganan event WindowListener pada MainFrame.]`

---

### 4. Evaluasi Mandiri dan Rencana Pembelajaran Berkelanjutan
*Petunjuk: Tuliskan evaluasi kritis terhadap hasil karya Anda serta area yang masih dapat ditingkatkan di masa mendatang.*

- **Tantangan Terbesar yang Berhasil Diatasi:**
  `[TULIS SENDIRI: Ceritakan kendala teknis paling menantang yang Anda hadapi (misal: penataan GridBagLayout di Swing agar tidak menciut, penanganan file lock di Windows, atau sinkronisasi parsing dua berkas CSV) dan bagaimana Anda menyelesaikannya.]`

- **Rencana Peningkatan di Masa Mendatang:**
  `[TULIS SENDIRI: Sebutkan rencana peningkatan jika proyek ini dilanjutkan, misalnya migrasi penyimpanan dari flat file CSV ke relational database SQLite/MySQL, penambahan fitur pencetakan kuitansi PDF secara langsung, atau autentikasi multi-user dengan hak akses berbeda.]`

---
*Dokumen refleksi ini disiapkan oleh Aldo Rachmad Hidayat (NRP 3125522003) untuk kelengkapan berkas evaluasi individu Modul 15 Praktikum PBO.*
