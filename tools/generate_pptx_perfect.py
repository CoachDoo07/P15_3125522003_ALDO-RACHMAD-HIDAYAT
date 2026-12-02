"""
tools/generate_pptx_perfect.py
Membuat presentasi PowerPoint (presentasi.pptx) 5 slide untuk Modul 15
Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 Teknik Informatika — PENS PSDKU Sumenep
Bebas emoji, nama field Java asli (nomorKamar, hargaSewa), 23 file Java, screenshot tersemat.
"""

import os
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN

ROOT_DIR = r"D:\Pak Haidar\P15_3125522003_ALDO RACHMAD HIDAYAT"
PPTX_OUT = os.path.join(ROOT_DIR, "presentasi.pptx")
SHOT_DIR = os.path.join(ROOT_DIR, "docs", "screenshots")

def build_presentation():
    prs = Presentation()
    prs.slide_width = Inches(13.333)  # Widescreen 16:9
    prs.slide_height = Inches(7.5)

    blank_layout = prs.slide_layouts[6]

    # Palet Warna Akademis dan Elegan
    c_navy = RGBColor(15, 23, 42)      # #0f172a
    c_blue = RGBColor(30, 64, 175)     # #1e40af
    c_dark = RGBColor(30, 41, 59)      # #1e293b
    c_muted = RGBColor(100, 116, 139)  # #64748b
    c_card_bg = RGBColor(241, 245, 249) # #f1f5f9
    c_border = RGBColor(203, 213, 225)

    def add_header(slide, title, category="MODUL 15 - PRAKTIKUM PEMROGRAMAN BERORIENTASI OBJEK"):
        h_box = slide.shapes.add_textbox(Inches(0.8), Inches(0.4), Inches(11.7), Inches(1.1))
        tf = h_box.text_frame
        tf.word_wrap = True
        
        p0 = tf.paragraphs[0]
        p0.text = category.upper()
        p0.font.size = Pt(10.5)
        p0.font.bold = True
        p0.font.color.rgb = c_blue

        p1 = tf.add_paragraph()
        p1.text = title
        p1.font.size = Pt(21)
        p1.font.bold = True
        p1.font.color.rgb = c_navy

    def add_footer(slide, slide_num):
        f_box = slide.shapes.add_textbox(Inches(0.8), Inches(6.85), Inches(11.7), Inches(0.45))
        tf = f_box.text_frame
        p = tf.paragraphs[0]
        p.text = f"Aldo Rachmad Hidayat | NRP 3125522003 | D3 Teknik Informatika - PENS PSDKU Sumenep    |    Slide {slide_num} / 5"
        p.font.size = Pt(9.5)
        p.font.color.rgb = c_muted

    # ==================================================================
    # SLIDE 1: JUDUL, IDENTITAS, MASALAH & TARGET PENGGUNA
    # ==================================================================
    s1 = prs.slides.add_slide(blank_layout)
    
    t_box = s1.shapes.add_textbox(Inches(0.8), Inches(0.8), Inches(11.7), Inches(2.2))
    tf1 = t_box.text_frame
    p_kicker = tf1.paragraphs[0]
    p_kicker.text = "DEMONSTRASI PROYEK DAN EVALUASI PEMAHAMAN INDIVIDU"
    p_kicker.font.size = Pt(12)
    p_kicker.font.bold = True
    p_kicker.font.color.rgb = c_blue

    p_title = tf1.add_paragraph()
    p_title.text = "SiKos: Sistem Informasi Kos - Desktop Java Swing"
    p_title.font.size = Pt(28)
    p_title.font.bold = True
    p_title.font.color.rgb = c_navy

    p_sub = tf1.add_paragraph()
    p_sub.text = "Implementasi OOP Mandiri, Arsitektur MVC Non-Swing Controller, dan Persistensi True Atomic Rollback"
    p_sub.font.size = Pt(13.5)
    p_sub.font.color.rgb = c_muted

    # Card 1: Identitas
    c1 = s1.shapes.add_textbox(Inches(0.8), Inches(3.2), Inches(3.6), Inches(3.4))
    t1 = c1.text_frame
    t1.word_wrap = True
    p = t1.paragraphs[0]
    p.text = "IDENTITAS MAHASISWA"
    p.font.bold = True; p.font.size = Pt(12.5); p.font.color.rgb = c_blue
    
    items_id = [
        "Nama: Aldo Rachmad Hidayat",
        "NRP: 3125522003",
        "Program Studi: D3 Teknik Informatika",
        "Institusi: PENS PSDKU Sumenep",
        "Mata Kuliah: Praktikum PBO",
        "Evaluasi: Demonstrasi Modul 15",
        "Bahasa & Framework: Java 17+ (Swing)"
    ]
    for it in items_id:
        pi = t1.add_paragraph()
        pi.text = "- " + it
        pi.font.size = Pt(10.5); pi.font.color.rgb = c_dark

    # Card 2: Latar Belakang & Masalah
    c2 = s1.shapes.add_textbox(Inches(4.7), Inches(3.2), Inches(3.7), Inches(3.4))
    t2 = c2.text_frame
    t2.word_wrap = True
    p = t2.paragraphs[0]
    p.text = "LATAR BELAKANG & MASALAH"
    p.font.bold = True; p.font.size = Pt(12.5); p.font.color.rgb = c_blue
    
    items_prob = [
        "Pengelolaan kos konvensional rentan pencatatan ganda dan tagihan terlewat.",
        "Aplikasi GUI sering mencampurkan logika bisnis dengan komponen tampilan.",
        "Rawan data korup (split-brain) jika proses simpan/muat berkas terputus sebagian.",
        "Kurangnya proteksi unsaved changes saat pengguna menutup jendela aplikasi.",
        "Format mata uang dan status data tidak seragam membingungkan pemilik kos."
    ]
    for it in items_prob:
        pi = t2.add_paragraph()
        pi.text = "- " + it
        pi.font.size = Pt(10); pi.font.color.rgb = c_dark

    # Card 3: Sasaran Pengguna & Solusi
    c3 = s1.shapes.add_textbox(Inches(8.7), Inches(3.2), Inches(3.8), Inches(3.4))
    t3 = c3.text_frame
    t3.word_wrap = True
    p = t3.paragraphs[0]
    p.text = "SASARAN & NILAI MANFAAT"
    p.font.bold = True; p.font.size = Pt(12.5); p.font.color.rgb = c_blue
    
    items_sol = [
        "Target Pengguna: Pemilik dan pengelola kos mandiri.",
        "Antarmuka desktop responsif berbasis Java Swing (Nimbus L&F).",
        "Single Source of Truth: data/kamar.txt dan data/penyewa.txt terisolasi rapi.",
        "Pemisahan tegas MVC: Controller murni tanpa ketergantungan java.awt / javax.swing.",
        "Integritas 100%: True Atomic Rollback menjaga berkas fisik dari korupsi parsial."
    ]
    for it in items_sol:
        pi = t3.add_paragraph()
        pi.text = "- " + it
        pi.font.size = Pt(10); pi.font.color.rgb = c_dark

    add_footer(s1, 1)

    # ==================================================================
    # SLIDE 2: FITUR UTAMA & SCREENSHOT ANTARMUKA (RINGKASAN & KAMAR)
    # ==================================================================
    s2 = prs.slides.add_slide(blank_layout)
    add_header(s2, "Fitur Utama & Tampilan Antarmuka Grafis (Swing)")

    col1 = s2.shapes.add_textbox(Inches(0.8), Inches(1.6), Inches(4.8), Inches(5.0))
    tf2_1 = col1.text_frame
    tf2_1.word_wrap = True
    p = tf2_1.paragraphs[0]
    p.text = "FITUR OPERASIONAL UTAMA"
    p.font.bold = True; p.font.size = Pt(12.5); p.font.color.rgb = c_blue

    features = [
        ("Dashboard Rekapitulasi", "4 kartu metrik (Total Kamar, Kamar Tersedia, Penyewa Aktif, Potensi Omset) dan dialog laporan teks ringkas."),
        ("Manajemen Kamar Cerdas", "Form input fail-fast, pencarian real-time DocumentListener, tabel status terwarnai, proteksi hapus kamar terisi."),
        ("Manajemen Penyewa & Tagihan", "Pendaftaran kamar kosong, pelunasan tagihan bertahap/lunas, dan syarat checkout wajib lunas."),
        ("Single Source of Truth Data", "Penyimpanan berkas terpusat di folder data/ yang diselesaikan secara dinamis via SiKosPath."),
        ("Proteksi Perubahan (Dirty Flag)", "Badge status Tersimpan/Belum Disimpan dinamis dan dialog konfirmasi ketik 'YA' sebelum aksi berisiko.")
    ]
    for f_title, f_desc in features:
        p_ft = tf2_1.add_paragraph()
        p_ft.text = "- " + f_title
        p_ft.font.bold = True; p_ft.font.size = Pt(11); p_ft.font.color.rgb = c_navy
        p_fd = tf2_1.add_paragraph()
        p_fd.text = "   " + f_desc
        p_fd.font.size = Pt(9.5); p_fd.font.color.rgb = c_dark

    # Embed Screenshot 1: Ringkasan
    shot1_path = os.path.join(SHOT_DIR, "01_ringkasan_1000x680.png")
    if os.path.exists(shot1_path):
        s2.shapes.add_picture(shot1_path, Inches(5.8), Inches(1.7), Inches(3.5), Inches(2.35))
        lbl1 = s2.shapes.add_textbox(Inches(5.8), Inches(4.08), Inches(3.5), Inches(0.4))
        lbl1.text_frame.paragraphs[0].text = "Gambar 1: Tab Ringkasan (Dashboard 4 Kartu)"
        lbl1.text_frame.paragraphs[0].font.size = Pt(9); lbl1.text_frame.paragraphs[0].font.color.rgb = c_muted

    # Embed Screenshot 2: Kamar
    shot2_path = os.path.join(SHOT_DIR, "02_kamar_1000x680.png")
    if os.path.exists(shot2_path):
        s2.shapes.add_picture(shot2_path, Inches(9.5), Inches(1.7), Inches(3.5), Inches(2.35))
        lbl2 = s2.shapes.add_textbox(Inches(9.5), Inches(4.08), Inches(3.5), Inches(0.4))
        lbl2.text_frame.paragraphs[0].text = "Gambar 2: Tab Kamar (Tabel & Form Input)"
        lbl2.text_frame.paragraphs[0].font.size = Pt(9); lbl2.text_frame.paragraphs[0].font.color.rgb = c_muted

    # Embed Screenshot 3: Penyewa
    shot3_path = os.path.join(SHOT_DIR, "03_penyewa_1000x680.png")
    if os.path.exists(shot3_path):
        s2.shapes.add_picture(shot3_path, Inches(5.8), Inches(4.5), Inches(3.5), Inches(2.1))
        lbl3 = s2.shapes.add_textbox(Inches(5.8), Inches(6.55), Inches(3.5), Inches(0.3))
        lbl3.text_frame.paragraphs[0].text = "Gambar 3: Tab Penyewa (Aksi Kontekstual)"
        lbl3.text_frame.paragraphs[0].font.size = Pt(9); lbl3.text_frame.paragraphs[0].font.color.rgb = c_muted

    # Card Batasan Sistem
    c_lim = s2.shapes.add_textbox(Inches(9.5), Inches(4.5), Inches(3.5), Inches(2.1))
    tf_lim = c_lim.text_frame
    tf_lim.word_wrap = True
    p_lim_t = tf_lim.paragraphs[0]
    p_lim_t.text = "BATASAN TEKNIS"
    p_lim_t.font.bold = True; p_lim_t.font.size = Pt(10.5); p_lim_t.font.color.rgb = c_blue
    lim_bullets = [
        "Standar JDK 17+ murni (tanpa Maven/Gradle/JavaFX).",
        "Single-user desktop aplikasi.",
        "Persistensi teks CSV pipa ('|') di folder data/.",
        "Headless testing otomatis (TestSiKos.java)."
    ]
    for b in lim_bullets:
        pb = tf_lim.add_paragraph()
        pb.text = "- " + b
        pb.font.size = Pt(9); pb.font.color.rgb = c_dark

    add_footer(s2, 2)

    # ==================================================================
    # SLIDE 3: DIAGRAM UML & PEMBAGIAN TANGGUNG JAWAB (23 FILE JAVA)
    # ==================================================================
    s3 = prs.slides.add_slide(blank_layout)
    add_header(s3, "Diagram UML & Pembagian Tanggung Jawab Kelas (23 File Java)")

    c3_1 = s3.shapes.add_textbox(Inches(0.8), Inches(1.6), Inches(5.6), Inches(5.1))
    t3_1 = c3_1.text_frame
    t3_1.word_wrap = True
    p = t3_1.paragraphs[0]
    p.text = "4 DIAGRAM UML RESMI MODUL 15"
    p.font.bold = True; p.font.size = Pt(12.5); p.font.color.rgb = c_blue

    umls = [
        ("1. Use Case Diagram", "Aktor Pemilik Kos & Penyewa; 10 use case fungsional; relasi <<include>> Validasi Invariant dan <<extend>> Proteksi Unsaved Changes."),
        ("2. Activity Diagram", "Alur mulai program, inisialisasi GUI, pemuatan berkas fisik, percabangan aksi, fail-fast rejection, hingga atomic rollback pada jalur gagal."),
        ("3. Sequence Diagram", "Interaksi antar-komponen: PemilikKos -> KamarPanel -> SiKosController -> Kos -> Kamar -> SiKosRepository -> Berkas Fisik."),
        ("4. Class Diagram", "Arsitektur lengkap 23 file Java terbagi atas View, Controller, Service Domain, Entitas, Repository, Utilities, dan Custom Exceptions.")
    ]
    for u_name, u_desc in umls:
        pu = t3_1.add_paragraph()
        pu.text = "- " + u_name
        pu.font.bold = True; pu.font.size = Pt(11); pu.font.color.rgb = c_navy
        pud = t3_1.add_paragraph()
        pud.text = "   " + u_desc
        pud.font.size = Pt(9.5); pud.font.color.rgb = c_dark

    c3_2 = s3.shapes.add_textbox(Inches(6.8), Inches(1.6), Inches(5.7), Inches(5.1))
    t3_2 = c3_2.text_frame
    t3_2.word_wrap = True
    p = t3_2.paragraphs[0]
    p.text = "SEPARATION OF CONCERNS (STRUKTUR 23 FILE JAVA)"
    p.font.bold = True; p.font.size = Pt(12.5); p.font.color.rgb = c_blue

    layers = [
        ("Lapisan View / GUI (7 File)", "Main, MainFrame, DashboardPanel, KamarPanel, PenyewaPanel, KamarTableModel, PenyewaTableModel. Menangani tampilan dan event visual."),
        ("Lapisan Controller (1 File)", "SiKosController (Non-Swing). Mengelola dirty flag, mengorkestrasi aksi UI ke model dan repository."),
        ("Lapisan Utilities (2 File)", "SiKosPath (resolusi path direktori portabel) dan FormatRupiah (format mata uang seragam)."),
        ("Lapisan Service Domain (1 File)", "Kos. Pengelola koleksi kamar dan penyewa, kalkulasi omset, pencarian substring case-insensitive."),
        ("Lapisan Entitas & Kontrak (7 File)", "DapatDicekStatus, Pengguna, PemilikKos, Penyewa, Kamar, Tagihan, Pembayaran. Enkapsulasi murni dan validasi fail-fast."),
        ("Lapisan Persistensi & Error (4 File)", "SiKosRepository (True Atomic Rollback), KamarTidakTersediaException, TagihanBelumLunasException, PembayaranTidakCukupException."),
        ("Lapisan Pengujian (1 File)", "TestSiKos (runner otomatis 27 skenario headless).")
    ]
    for l_name, l_desc in layers:
        pl = t3_2.add_paragraph()
        pl.text = "- " + l_name
        pl.font.bold = True; pl.font.size = Pt(10.5); pl.font.color.rgb = c_navy
        pld = t3_2.add_paragraph()
        pld.text = "   " + l_desc
        pld.font.size = Pt(9); pld.font.color.rgb = c_dark

    add_footer(s3, 3)

    # ==================================================================
    # SLIDE 4: PENERAPAN OOP, INVARIANT FAIL-FAST, ATOMIC ROLLBACK
    # ==================================================================
    s4 = prs.slides.add_slide(blank_layout)
    add_header(s4, "Penerapan Prinsip OOP, Invariant Fail-Fast & Atomic Rollback")

    c4_1 = s4.shapes.add_textbox(Inches(0.8), Inches(1.6), Inches(5.6), Inches(5.1))
    t4_1 = c4_1.text_frame
    t4_1.word_wrap = True
    p = t4_1.paragraphs[0]
    p.text = "PENERAPAN PILAR UTAMA JAVA OOP"
    p.font.bold = True; p.font.size = Pt(12.5); p.font.color.rgb = c_blue

    oops = [
        ("Encapsulation", "Field menggunakan modifier private dan protected (nomorKamar, tipe, hargaSewa, terisi, nama, noTelepon). Validasi ketat di constructor menjamin objek tidak pernah berada dalam invalid state."),
        ("Inheritance", "PemilikKos dan Penyewa mewarisi state dan perilaku dasar dari abstract class Pengguna."),
        ("Abstraction", "Pengguna mendeklarasikan abstract method getPeran() yang wajib diimplementasikan oleh kelas turunan secara spesifik."),
        ("Polymorphism", "Pemanggilan getPeran() dieksekusi secara polimorfik ('Pemilik Kos' vs 'Penyewa')."),
        ("Interface / Contract", "DapatDicekStatus menetapkan method getStatus() yang diimplementasikan konkret oleh kelas Kamar.")
    ]
    for o_name, o_desc in oops:
        po = t4_1.add_paragraph()
        po.text = "- " + o_name + ": " + o_desc
        po.font.size = Pt(10); po.font.color.rgb = c_dark

    c4_2 = s4.shapes.add_textbox(Inches(6.8), Inches(1.6), Inches(5.7), Inches(5.1))
    t4_2 = c4_2.text_frame
    t4_2.word_wrap = True
    p = t4_2.paragraphs[0]
    p.text = "INVARIANT FAIL-FAST & PERSISTENSI ATOMIK"
    p.font.bold = True; p.font.size = Pt(12.5); p.font.color.rgb = c_blue

    mechanisms = [
        ("Class Invariant Fail-Fast di Constructor", "Konstruktor menolak string kosong, pemisah '|', baris baru '\\n', '\\r', serta nominal hargaSewa <= 0 sebelum objek terbentuk."),
        ("Custom Checked Exceptions", "KamarTidakTersediaException, TagihanBelumLunasException, PembayaranTidakCukupException memaksa penanganan error terdefinisi di controller."),
        ("Staged Parsing Dua Tahap", "SiKosRepository membaca data/kamar.txt dan data/penyewa.txt ke koleksi sementara terlebih dahulu tanpa menyentuh memori aktif."),
        ("Validasi Integritas Referensial Dua Arah", "Memastikan konsistensi status kamar.isTerisi() dengan keberadaan tepat satu penyewa aktif yang menempatinya."),
        ("Atomic State Swap", "Koleksi memori HANYA diperbarui jika kedua berkas 100% valid. Jika ditemukan baris korup, state lama dipertahankan utuh.")
    ]
    for m_name, m_desc in mechanisms:
        pm = t4_2.add_paragraph()
        pm.text = "- " + m_name
        pm.font.bold = True; pm.font.size = Pt(10.5); pm.font.color.rgb = c_navy
        pmd = t4_2.add_paragraph()
        pmd.text = "   " + m_desc
        pmd.font.size = Pt(9); pmd.font.color.rgb = c_dark

    add_footer(s4, 4)

    # ==================================================================
    # SLIDE 5: HASIL PENGUJIAN (27/27 PASS) & EVALUASI PERBAIKAN
    # ==================================================================
    s5 = prs.slides.add_slide(blank_layout)
    add_header(s5, "Hasil Pengujian Fungsional (27/27 PASS) & Evaluasi Teknis")

    c5_1 = s5.shapes.add_textbox(Inches(0.8), Inches(1.6), Inches(5.6), Inches(5.1))
    t5_1 = c5_1.text_frame
    t5_1.word_wrap = True
    p = t5_1.paragraphs[0]
    p.text = "REKAPITULASI PENGUJIAN OTOMATIS (27/27 PASS)"
    p.font.bold = True; p.font.size = Pt(12.5); p.font.color.rgb = c_blue

    tests = [
        ("Skenario 1 - 8 (Domain Kamar & Kos)", "Koleksi awal, penambahan kamar valid, duplikasi nomor kamar, invariant nomor/tipe kosong atau berkarakter '|', harga <= 0. [PASS]"),
        ("Skenario 9 - 12 (Pencarian & Hapus)", "Pencarian substring case-insensitive, penghapusan kamar kosong berhasil, proteksi penolakan hapus kamar terisi. [PASS]"),
        ("Skenario 13 - 18 (Penyewa & Tagihan)", "Invariant Pengguna, sewa kamar kosong berhasil, penolakan sewa kamar terisi, bayar tagihan valid & kurang. [PASS]"),
        ("Skenario 19 - 22 (Checkout & Laporan)", "Tolak checkout jika belum lunas, checkout sukses kamar kembali tersedia, format rekapitulasi laporan kos. [PASS]"),
        ("Skenario 23 - 27 (Controller & Atomic Rollback)", "Tracking dirty flag berubah, simpan berkas fisik, rollback atomik saat format baris korup dan referensi fiktif. [PASS]")
    ]
    for t_name, t_desc in tests:
        pt = t5_1.add_paragraph()
        pt.text = "- " + t_name
        pt.font.bold = True; pt.font.size = Pt(10.5); pt.font.color.rgb = c_navy
        ptd = t5_1.add_paragraph()
        ptd.text = "   " + t_desc
        ptd.font.size = Pt(9); ptd.font.color.rgb = c_dark

    c5_2 = s5.shapes.add_textbox(Inches(6.8), Inches(1.6), Inches(5.7), Inches(5.1))
    t5_2 = c5_2.text_frame
    t5_2.word_wrap = True
    p = t5_2.paragraphs[0]
    p.text = "PERBAIKAN DARI TEMUAN REVIEW NYATA"
    p.font.bold = True; p.font.size = Pt(12.5); p.font.color.rgb = c_blue

    fixes = [
        ("Eliminasi Data Ganda", "Menghapus duplikasi berkas di src/ dan root, menetapkan data/kamar.txt dan data/penyewa.txt sebagai single source of truth dengan fallback data-contoh/."),
        ("Status Aksi Kontekstual", "Tombol Bayar, Checkout, dan Hapus kini diaktifkan secara dinamis mengikuti status baris tabel yang dipilih, mencegah illegal state."),
        ("Layout Responsif & Format Rapi", "Perbaikan GridBagLayout form penyewa (weightx = 1.0) agar input tidak menciut, dan standarisasi mata uang via FormatRupiah."),
        ("Penyederhanaan Dashboard", "Merampingkan 6 kartu renggang menjadi 4 kartu metrik padat serta memindahkan teks laporan ke dialog modal."),
        ("Pembersihan Artefak & Visual", "Menghilangkan seluruh emoji dari antarmuka, menyatukan dokumen README.md tunggal, dan merapikan diagram UML berstandar IEEE.")
    ]
    for f_name, f_desc in fixes:
        pf = t5_2.add_paragraph()
        pf.text = "- " + f_name
        pf.font.bold = True; pf.font.size = Pt(10.5); pf.font.color.rgb = c_navy
        pfd = t5_2.add_paragraph()
        pfd.text = "   " + f_desc
        pfd.font.size = Pt(9); pfd.font.color.rgb = c_dark

    add_footer(s5, 5)

    prs.save(PPTX_OUT)
    print("Presentasi berhasil dibuat di:", PPTX_OUT, "Ukuran:", os.path.getsize(PPTX_OUT), "bytes")

if __name__ == "__main__":
    build_presentation()
