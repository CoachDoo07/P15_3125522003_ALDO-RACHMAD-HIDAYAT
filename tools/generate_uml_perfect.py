"""
generate_uml_perfect.py
Membuat dokumen UML SiKos Pertemuan 15 berstandar tinggi:
- UML-SiKos-P15.pdf (4 Halaman):
    Halaman 1 (Portrait A4): Use Case Diagram
    Halaman 2 (Portrait A4): Activity Diagram (dengan node Atomic Rollback khusus jalur gagal)
    Halaman 3 (Landscape A4): Sequence Diagram (Lifelines muat utuh, fragmen alt terdefinisi)
    Halaman 4 (Landscape A4): Class Diagram (Arsitektur lengkap, kotak kelas terpisah per layer, relasi jelas)
- Menyimpan 4 berkas gambar PNG resolusi tinggi di folder uml/
Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 Teknik Informatika — PENS PSDKU Sumenep
"""

import os
import math
from PIL import Image, ImageDraw, ImageFont
from reportlab.lib.pagesizes import A4, landscape
from reportlab.lib import colors
from reportlab.pdfgen import canvas as pdfcanvas

PROJECT_DIR = r"D:\Pak Haidar\P15_3125522003_ALDO RACHMAD HIDAYAT"
UML_DIR = os.path.join(PROJECT_DIR, "uml")
PDF_TMP = r"C:\Users\HYPE AMD\.gemini\antigravity\brain\9cc60da0-6f1b-456a-8935-483199556214\UML-SiKos-P15.pdf"
PDF_OUT = os.path.join(PROJECT_DIR, "UML-SiKos-P15.pdf")
os.makedirs(UML_DIR, exist_ok=True)

A4_P_W, A4_P_H = A4               # 595.27 x 841.89
A4_L_W, A4_L_H = landscape(A4)    # 841.89 x 595.27

# ══════════════════════════════════════════════════════════════════
#  HELPER GAMBAR DOKUMEN PDF (REPORTLAB)
# ══════════════════════════════════════════════════════════════════
def draw_pdf_header(c, w, h, title, subtitle):
    # Header bar
    c.setFillColor(colors.HexColor("#0f172a"))
    c.rect(0, h-64, w, 64, fill=1, stroke=0)
    c.setFillColor(colors.HexColor("#2563eb"))
    c.rect(0, h-66, w, 2, fill=1, stroke=0)

    c.setFillColor(colors.white)
    c.setFont("Helvetica-Bold", 14)
    c.drawCentredString(w/2, h-26, "UML SiKos — Pertemuan 15")

    c.setFont("Helvetica-Bold", 10.5)
    c.setFillColor(colors.HexColor("#93c5fd"))
    c.drawCentredString(w/2, h-42, title)

    c.setFont("Helvetica-Oblique", 8)
    c.setFillColor(colors.HexColor("#cbd5e1"))
    c.drawCentredString(w/2, h-56, subtitle)

def draw_pdf_footer(c, w, page_num):
    c.setFillColor(colors.HexColor("#f8fafc"))
    c.rect(0, 0, w, 24, fill=1, stroke=0)
    c.setStrokeColor(colors.HexColor("#cbd5e1"))
    c.setLineWidth(0.8)
    c.line(0, 24, w, 24)

    c.setFillColor(colors.HexColor("#1e293b"))
    c.setFont("Helvetica", 7.8)
    c.drawString(20, 8, "Aldo Rachmad Hidayat | NRP 3125522003 | D3 Teknik Informatika — PENS PSDKU Sumenep")
    c.drawRightString(w-20, 8, f"Halaman {page_num} / 4")

# ══════════════════════════════════════════════════════════════════
#  1. USE CASE DIAGRAM (PORTRAIT A4)
# ══════════════════════════════════════════════════════════════════
def render_usecase_pdf(c):
    w, h = A4_P_W, A4_P_H
    draw_pdf_header(c, w, h, "USE CASE DIAGRAM — SISTEM INFORMASI KOS",
                    "Aplikasi Desktop Java Swing dengan Validasi Invariant & Proteksi State")
    draw_pdf_footer(c, w, 1)

    # Batas Sistem Rectangle
    bx, by, bw, bh = 145, 45, 415, h - 130
    c.setFillColor(colors.HexColor("#f8fafc"))
    c.setStrokeColor(colors.HexColor("#94a3b8"))
    c.setLineWidth(1.2)
    c.roundRect(bx, by, bw, bh, 8, fill=1, stroke=1)

    c.setFillColor(colors.HexColor("#0f172a"))
    c.setFont("Helvetica-Bold", 10)
    c.drawString(bx + 12, by + bh - 18, "Sistem Informasi Kos (SiKos Desktop Swing)")

    # Aktor 1: Pemilik Kos (Kiri)
    ax1, ay1 = 70, 420
    # Kepala
    c.setFillColor(colors.HexColor("#1e3a8a"))
    c.circle(ax1, ay1 + 38, 12, fill=1, stroke=0)
    c.setStrokeColor(colors.HexColor("#1e3a8a"))
    c.setLineWidth(2)
    c.line(ax1, ay1 + 26, ax1, ay1)        # Badan
    c.line(ax1 - 16, ay1 + 18, ax1 + 16, ay1 + 18)  # Tangan
    c.line(ax1, ay1, ax1 - 12, ay1 - 22)  # Kaki kiri
    c.line(ax1, ay1, ax1 + 12, ay1 - 22)  # Kaki kanan
    c.setFont("Helvetica-Bold", 8.5)
    c.setFillColor(colors.HexColor("#0f172a"))
    c.drawCentredString(ax1, ay1 - 34, "Pemilik Kos")
    c.setFont("Helvetica-Oblique", 7.5)
    c.setFillColor(colors.HexColor("#64748b"))
    c.drawCentredString(ax1, ay1 - 44, "(Pengguna Utama)")

    # 10 Use Case Utama
    ucs = [
        (1, "UC01: Tampilkan Ringkasan & Omset", 280, 680),
        (2, "UC02: Tambah Kamar Baru", 280, 625),
        (3, "UC03: Tampilkan & Filter Kamar", 280, 570),
        (4, "UC04: Hapus Kamar Kosong", 280, 515),
        (5, "UC05: Daftarkan Penyewa ke Kamar", 280, 460),
        (6, "UC06: Bayar Tagihan Sewa", 280, 405),
        (7, "UC07: Check-Out Hunian", 280, 350),
        (8, "UC08: Hapus Riwayat Penyewa", 280, 295),
        (9, "UC09: Simpan Data (Ctrl+S)", 280, 240),
        (10, "UC10: Muat Ulang Data", 280, 185),
    ]

    # Auxiliary Use Cases (Kanan)
    aux_ucs = [
        ("UC-V: «include»\nValidasi Invariant Fail-Fast", 465, 540, colors.HexColor("#eff6ff"), colors.HexColor("#2563eb")),
        ("UC-E1: «extend»\nTolak Jika Kamar Terisi", 465, 470, colors.HexColor("#fef2f2"), colors.HexColor("#dc2626")),
        ("UC-E2: «extend»\nTolak Jika Belum Lunas", 465, 350, colors.HexColor("#fef2f2"), colors.HexColor("#dc2626")),
        ("UC-E3: «extend»\nProteksi Unsaved (Ketik YA)", 465, 185, colors.HexColor("#fffbeb"), colors.HexColor("#d97706")),
    ]

    # Gambar Garis Hubung Aktor ke 10 Use Case
    c.setStrokeColor(colors.HexColor("#64748b"))
    c.setLineWidth(1)
    for _, _, ucx, ucy in ucs:
        c.line(ax1 + 18, ay1 + 10, ucx - 85, ucy)

    # Gambar 10 Use Case Utama
    for num, text, ucx, ucy in ucs:
        c.setFillColor(colors.HexColor("#f0fdf4"))
        c.setStrokeColor(colors.HexColor("#16a34a"))
        c.setLineWidth(1.2)
        c.ellipse(ucx - 85, ucy - 18, ucx + 85, ucy + 18, fill=1, stroke=1)
        c.setFillColor(colors.HexColor("#0f172a"))
        c.setFont("Helvetica-Bold", 7.8)
        c.drawCentredString(ucx, ucy - 2.5, text)

    # Gambar 4 Auxiliary Use Case
    for text, cx, cy, bg, border in aux_ucs:
        c.setFillColor(bg)
        c.setStrokeColor(border)
        c.setLineWidth(1.2)
        c.ellipse(cx - 75, cy - 20, cx + 75, cy + 20, fill=1, stroke=1)
        c.setFillColor(colors.HexColor("#0f172a"))
        c.setFont("Helvetica-Bold", 7.2)
        lines = text.split("\n")
        if len(lines) == 1:
            c.drawCentredString(cx, cy - 2.5, lines[0])
        else:
            c.drawCentredString(cx, cy + 3, lines[0])
            c.setFont("Helvetica", 7.0)
            c.drawCentredString(cx, cy - 7, lines[1])

    # Gambar Relasi Include & Extend
    def draw_dashed_arrow(x1, y1, x2, y2, label):
        c.setStrokeColor(colors.HexColor("#2563eb"))
        c.setLineWidth(1)
        c.setDash([3, 2])
        c.line(x1, y1, x2, y2)
        c.setDash([])
        # Arrowhead
        ang = math.atan2(y2 - y1, x2 - x1)
        ah = 5
        c.setFillColor(colors.HexColor("#2563eb"))
        p = c.beginPath()
        p.moveTo(x2, y2)
        p.lineTo(x2 - ah * math.cos(ang - 0.4), y2 - ah * math.sin(ang - 0.4))
        p.lineTo(x2 - ah * math.cos(ang + 0.4), y2 - ah * math.sin(ang + 0.4))
        p.close()
        c.drawPath(p, fill=1, stroke=0)
        # Label
        mx, my = (x1 + x2)/2, (y1 + y2)/2
        c.setFont("Helvetica-Bold", 6.8)
        c.drawString(mx - 15, my + 4, label)

    # UC02 (Tambah) -> Validasi «include»
    draw_dashed_arrow(365, 625, 410, 555, "«include»")
    # UC05 (Daftar) -> Validasi «include»
    draw_dashed_arrow(365, 460, 410, 525, "«include»")

    # Tolak Kamar Terisi -> UC04 (Hapus) «extend»
    draw_dashed_arrow(410, 475, 365, 510, "«extend»")
    # Tolak Tagihan -> UC07 (Checkout) «extend»
    draw_dashed_arrow(400, 350, 365, 350, "«extend»")
    # Proteksi Unsaved -> UC10 (Muat) «extend»
    draw_dashed_arrow(400, 185, 365, 185, "«extend»")

# ══════════════════════════════════════════════════════════════════
#  2. ACTIVITY DIAGRAM (PORTRAIT A4)
# ══════════════════════════════════════════════════════════════════
def render_activity_pdf(c):
    w, h = A4_P_W, A4_P_H
    draw_pdf_header(c, w, h, "ACTIVITY DIAGRAM — ALUR KERJA SIKOS & ATOMIC ROLLBACK",
                    "Penanganan Fail-Fast, Penguncian State 'Berubah', dan Rollback Khusus Jalur Gagal")
    draw_pdf_footer(c, w, 2)

    cx = w / 2

    def box(y, text, bg="#eff6ff", border="#2563eb", bw=240, bh=24, bold=True):
        c.setFillColor(colors.HexColor(bg))
        c.setStrokeColor(colors.HexColor(border))
        c.setLineWidth(1.1)
        c.roundRect(cx - bw/2, y - bh/2, bw, bh, 5, fill=1, stroke=1)
        c.setFillColor(colors.HexColor("#0f172a"))
        c.setFont("Helvetica-Bold" if bold else "Helvetica", 7.8)
        c.drawCentredString(cx, y - 2.5, text)

    def diamond(y, text, dw=160, dh=28):
        c.setFillColor(colors.HexColor("#fffbeb"))
        c.setStrokeColor(colors.HexColor("#d97706"))
        c.setLineWidth(1.1)
        p = c.beginPath()
        p.moveTo(cx, y + dh/2)
        p.lineTo(cx + dw/2, y)
        p.lineTo(cx, y - dh/2)
        p.lineTo(cx - dw/2, y)
        p.close()
        c.drawPath(p, fill=1, stroke=1)
        c.setFillColor(colors.HexColor("#0f172a"))
        c.setFont("Helvetica-Bold", 7.2)
        c.drawCentredString(cx, y - 2.5, text)

    def arrow(y1, y2, label=""):
        c.setStrokeColor(colors.HexColor("#334155"))
        c.setLineWidth(1)
        c.line(cx, y1, cx, y2)
        # Panah
        c.setFillColor(colors.HexColor("#334155"))
        p = c.beginPath()
        p.moveTo(cx, y2)
        p.lineTo(cx - 3.5, y2 + 6)
        p.lineTo(cx + 3.5, y2 + 6)
        p.close()
        c.drawPath(p, fill=1, stroke=0)
        if label:
            c.setFont("Helvetica-Bold", 6.8)
            c.setFillColor(colors.HexColor("#1e40af"))
            c.drawString(cx + 5, (y1 + y2)/2, label)

    # 1. Start Node
    c.setFillColor(colors.HexColor("#0f172a"))
    c.circle(cx, 730, 8, fill=1, stroke=0)
    arrow(722, 695)

    # 2. Main
    box(685, "1. Inisialisasi Aplikasi (Main.java & Look and Feel Nimbus)")
    arrow(673, 645)

    # 3. Decision Auto-Load
    diamond(630, "Berkas data/kamar.txt valid & konsisten?", dw=210, dh=30)

    # Cabang Kanan (Gagal Muat -> Atomic Rollback)
    c.setStrokeColor(colors.HexColor("#dc2626"))
    c.setLineWidth(1)
    c.line(cx + 105, 630, cx + 180, 630)
    c.line(cx + 180, 630, cx + 180, 575)
    c.setFont("Helvetica-Bold", 6.8)
    c.setFillColor(colors.HexColor("#dc2626"))
    c.drawString(cx + 112, 634, "[Tidak: Rusak]")

    # Node Khusus Jalur Gagal
    c.setFillColor(colors.HexColor("#fef2f2"))
    c.setStrokeColor(colors.HexColor("#dc2626"))
    c.roundRect(cx + 70, 545, 220, 30, 4, fill=1, stroke=1)
    c.setFillColor(colors.HexColor("#991b1b"))
    c.setFont("Helvetica-Bold", 7.2)
    c.drawCentredString(cx + 180, 563, "Atomic Rollback Terpicu:")
    c.setFont("Helvetica", 6.8)
    c.drawCentredString(cx + 180, 552, "Peringatan Error & Mulai Koleksi Kosong")

    c.line(cx + 180, 545, cx + 180, 510)
    c.line(cx + 180, 510, cx + 120, 510)

    # Cabang Bawah (Valid)
    arrow(615, 525, "[Ya: 100% Valid]")

    # 4. Tampilkan MainFrame
    box(510, "2. Tampilkan Jendela MainFrame (Desktop Swing 1000x680)", bg="#f0fdf4", border="#16a34a", bw=260)
    arrow(498, 465)

    # 5. Decision Pilih Aksi
    diamond(450, "Pilih Aksi Menu / Form Pengguna", dw=180, dh=28)

    # Aksi 1 (Kiri): Manipulasi Data
    c.setStrokeColor(colors.HexColor("#334155"))
    c.line(cx - 90, 450, cx - 180, 450)
    c.line(cx - 180, 450, cx - 180, 410)
    c.setFont("Helvetica-Bold", 6.8)
    c.setFillColor(colors.HexColor("#1e3a8a"))
    c.drawString(cx - 165, 454, "[Tambah / Daftar / Bayar]")

    c.setFillColor(colors.HexColor("#eff6ff"))
    c.setStrokeColor(colors.HexColor("#2563eb"))
    c.roundRect(cx - 265, 375, 170, 34, 4, fill=1, stroke=1)
    c.setFont("Helvetica-Bold", 7.0)
    c.drawCentredString(cx - 180, 396, "Validasi Invariant Fail-Fast")
    c.setFont("Helvetica", 6.6)
    c.drawCentredString(cx - 180, 384, "Sukses: Set flag 'berubah = true'")

    c.line(cx - 180, 375, cx - 180, 310)
    c.line(cx - 180, 310, cx - 100, 310)

    # Aksi 2 (Tengah): Simpan Data
    arrow(436, 385, "[Simpan Ctrl+S]")
    box(375, "Tulis File UTF-8 (data/) -> Set berubah = false", bg="#f0fdf4", border="#16a34a", bw=220)
    arrow(363, 310)

    # Aksi 3 (Kanan): Keluar / Muat Ulang
    c.line(cx + 90, 450, cx + 180, 450)
    c.line(cx + 180, 450, cx + 180, 410)
    c.setFont("Helvetica-Bold", 6.8)
    c.setFillColor(colors.HexColor("#1e3a8a"))
    c.drawString(cx + 98, 454, "[Muat Ulang / Keluar]")

    c.setFillColor(colors.HexColor("#fffbeb"))
    c.setStrokeColor(colors.HexColor("#d97706"))
    c.roundRect(cx + 95, 375, 170, 34, 4, fill=1, stroke=1)
    c.setFont("Helvetica-Bold", 7.0)
    c.drawCentredString(cx + 180, 396, "Proteksi Unsaved Changes")
    c.setFont("Helvetica", 6.6)
    c.drawCentredString(cx + 180, 384, "Jika berubah=true: Ketik 'YA'")

    c.line(cx + 180, 375, cx + 180, 310)
    c.line(cx + 180, 310, cx + 100, 310)

    # 6. Merge & Refresh
    c.circle(cx, 310, 4, fill=1, stroke=0)
    arrow(306, 260)
    box(250, "3. Refresh Seluruh Panel & Update Badge Simpan", bw=240)
    arrow(238, 195)

    # 7. Selesai
    box(185, "4. Aplikasi Ditutup / Selesai (System.exit)", bg="#f1f5f9", border="#64748b", bw=200)
    arrow(173, 140)

    # End Node (Bullseye)
    c.setFillColor(colors.HexColor("#0f172a"))
    c.circle(cx, 130, 9, fill=0, stroke=1)
    c.circle(cx, 130, 5, fill=1, stroke=0)

# ══════════════════════════════════════════════════════════════════
#  3. SEQUENCE DIAGRAM (LANDSCAPE A4)
# ══════════════════════════════════════════════════════════════════
def render_sequence_pdf(c):
    w, h = A4_L_W, A4_L_H
    draw_pdf_header(c, w, h, "SEQUENCE DIAGRAM — SIKOS (OPERASI LENGKAP & ATOMIC ROLLBACK)",
                    "Interaksi Lengkap dengan Lifeline Rapi, Margin Aman, dan Fragmen Alt Simulasi")
    draw_pdf_footer(c, w, 3)

    # 7 Lifeline
    cols = [
        (":PemilikKos", 75),
        (":KamarPanel", 195),
        (":SiKosController", 325),
        (":Kos", 445),
        (":Kamar", 555),
        (":SiKosRepository", 675),
        ("File (Disk)", 785)
    ]

    top_y = h - 90
    bot_y = 45

    # Gambar Box Lifeline Atas
    for name, lx in cols:
        c.setFillColor(colors.HexColor("#f8fafc"))
        c.setStrokeColor(colors.HexColor("#2563eb"))
        c.setLineWidth(1)
        c.roundRect(lx - 48, top_y - 12, 96, 24, 4, fill=1, stroke=1)
        c.setFillColor(colors.HexColor("#0f172a"))
        c.setFont("Helvetica-Bold", 7.5)
        c.drawCentredString(lx, top_y - 3, name)

        # Garis Putus Lifeline
        c.setStrokeColor(colors.HexColor("#cbd5e1"))
        c.setLineWidth(0.8)
        c.setDash([3, 3])
        c.line(lx, top_y - 12, lx, bot_y)
        c.setDash([])

    def msg(y, x1, x2, text, num="", dashed=False, color="#1e3a8a"):
        c.setStrokeColor(colors.HexColor(color))
        c.setLineWidth(0.9)
        if dashed:
            c.setDash([3, 2])
        else:
            c.setDash([])
        c.line(x1, y, x2, y)
        c.setDash([])

        # Panah
        c.setFillColor(colors.HexColor(color))
        ang = 0 if x2 > x1 else math.pi
        ah = 4.5
        p = c.beginPath()
        p.moveTo(x2, y)
        p.lineTo(x2 - ah * math.cos(ang - 0.4), y - ah * math.sin(ang - 0.4))
        p.lineTo(x2 - ah * math.cos(ang + 0.4), y - ah * math.sin(ang + 0.4))
        p.close()
        c.drawPath(p, fill=1, stroke=0)

        # Teks
        label = f"{num} {text}".strip()
        c.setFont("Helvetica-Bold" if not dashed else "Helvetica", 6.5)
        c.setFillColor(colors.HexColor(color))
        mx = (x1 + x2) / 2
        c.drawCentredString(mx, y + 2.5, label)

    # 1. Tambah Kamar K01
    msg(470, 75, 195, "Form: K01, Single, 500000 + [Tambah]", "1:")
    msg(452, 195, 325, "tambahKamar(\"K01\", \"Single\", \"500000\")", "2:")
    msg(434, 325, 555, "new Kamar(\"K01\", \"Single\", 500000)", "3:")
    msg(416, 325, 445, "tambahKamar(kamar)", "4:")
    msg(398, 325, 195, "setBerubah(true)", "5:", dashed=True)
    msg(380, 195, 75, "Status bar: Kamar K01 berhasil ditambahkan", "6:", dashed=True, color="#16a34a")

    # 2. Cari Persis K01
    msg(355, 75, 195, "Ketik 'k01' pada kolom pencarian", "7:")
    msg(337, 195, 325, "getKos().cariKamar(\"k01\")", "8:")
    msg(319, 325, 445, "cariKamar(\"k01\")", "9:")
    msg(301, 445, 195, "return Kamar K01", "10:", dashed=True)
    msg(283, 195, 75, "Tabel memfilter baris K01", "11:", dashed=True, color="#16a34a")

    # 3. Simpan Data Ctrl+S
    msg(258, 75, 195, "Tekan Ctrl+S (Menu Simpan)", "12:")
    msg(240, 195, 325, "simpan()", "13:")
    msg(222, 325, 675, "simpan(kos, pathKamar, pathPenyewa)", "14:")
    msg(204, 675, 785, "Tulis data/kamar.txt & data/penyewa.txt", "15:")
    msg(186, 325, 195, "setBerubah(false) -> Badge Tersimpan", "16:", dashed=True)

    # 4. Fragmen ALT: Muat Ulang (Simulasi Rollback vs Sukses)
    ay_top = 168
    ay_bot = 52
    c.setFillColor(colors.HexColor("#fffdf5"))
    c.setStrokeColor(colors.HexColor("#d97706"))
    c.setLineWidth(1)
    c.roundRect(165, ay_bot, 645, ay_top - ay_bot, 4, fill=1, stroke=1)

    c.setFillColor(colors.HexColor("#b45309"))
    c.setFont("Helvetica-Bold", 7.2)
    c.drawString(172, ay_top - 10, "alt: Muat Ulang Data (True Atomic Rollback)")

    # Separator Line Alt
    c.setStrokeColor(colors.HexColor("#f59e0b"))
    c.setDash([3, 2])
    c.line(165, 108, 810, 108)
    c.setDash([])

    # Kasus Gagal (Atas)
    c.setFont("Helvetica-Bold", 6.6)
    c.setFillColor(colors.HexColor("#dc2626"))
    c.drawString(172, 148, "[Berkas Rusak / Inkonsisten]")
    msg(136, 195, 675, "muat() -> Format baris 2 rusak", "17a:", color="#dc2626")
    msg(120, 675, 195, "throw IOException -> State Kos LAMA UTUH 100%", "18a:", dashed=True, color="#dc2626")

    # Kasus Sukses (Bawah)
    c.setFont("Helvetica-Bold", 6.6)
    c.setFillColor(colors.HexColor("#16a34a"))
    c.drawString(172, 94, "[Berkas 100% Valid]")
    msg(86, 195, 675, "muat() -> 2 berkas & relasi valid", "17b:", color="#16a34a")
    msg(68, 675, 445, "gantiData(kamarBaru, penyewaBaru)", "18b:", color="#16a34a")

# ══════════════════════════════════════════════════════════════════
#  4. CLASS DIAGRAM (LANDSCAPE A4)
# ══════════════════════════════════════════════════════════════════
def render_class_pdf(c):
    w, h = A4_L_W, A4_L_H
    draw_pdf_header(c, w, h, "CLASS DIAGRAM — ARSITEKTUR KELAS LENGKAP SIKOS",
                    "Separation of Concerns: View Swing, Controller, Model Domain, Helper & Persistensi")
    draw_pdf_footer(c, w, 4)

    # Helper Card Class
    def draw_class(x, y, cw, ch, name, stereotype="", attrs=None, methods=None, bg="#f8fafc", border="#2563eb"):
        c.setFillColor(colors.HexColor(bg))
        c.setStrokeColor(colors.HexColor(border))
        c.setLineWidth(1)
        c.roundRect(x, y - ch, cw, ch, 4, fill=1, stroke=1)

        # Header Class
        header_h = 24 if stereotype else 18
        c.setFillColor(colors.HexColor(border))
        c.rect(x, y - header_h, cw, header_h, fill=1, stroke=0)

        c.setFillColor(colors.white)
        if stereotype:
            c.setFont("Helvetica-Oblique", 6.2)
            c.drawCentredString(x + cw/2, y - 8, f"«{stereotype}»")
            c.setFont("Helvetica-Bold", 7.2)
            c.drawCentredString(x + cw/2, y - 19, name)
        else:
            c.setFont("Helvetica-Bold", 7.5)
            c.drawCentredString(x + cw/2, y - 12, name)

        curr_y = y - header_h - 4
        c.setFillColor(colors.HexColor("#0f172a"))
        if attrs:
            c.setFont("Helvetica", 6.3)
            for a in attrs:
                c.drawString(x + 5, curr_y - 6, a)
                curr_y -= 9
            c.setStrokeColor(colors.HexColor("#cbd5e1"))
            c.setLineWidth(0.5)
            c.line(x, curr_y - 2, x + cw, curr_y - 2)
            curr_y -= 5

        if methods:
            c.setFont("Helvetica", 6.2)
            for m in methods:
                c.drawString(x + 5, curr_y - 6, m)
                curr_y -= 9

    # ── LAPISAN 1: VIEW (SWING) (Baris Atas: y = 515) ────────────────
    # Background Group View
    c.setFillColor(colors.HexColor("#f1f5f9"))
    c.setStrokeColor(colors.HexColor("#cbd5e1"))
    c.roundRect(25, 340, 790, 180, 6, fill=1, stroke=1)
    c.setFillColor(colors.HexColor("#475569"))
    c.setFont("Helvetica-Bold", 8)
    c.drawString(35, 508, "LAPISAN VIEW (JAVA SWING)")

    draw_class(35, 498, 140, 142, "MainFrame", stereotype="JFrame",
               attrs=["- controller: SiKosController", "- tabbedPane: JTabbedPane", "- lblBadgeSimpan: JLabel"],
               methods=["+ handleException(ex: Exception)", "+ setStatusMessage(msg, sukses)", "+ refreshAllPanels(): void"])

    draw_class(185, 498, 145, 142, "DashboardPanel", stereotype="JPanel",
               attrs=["- lblTotalKamar: JLabel", "- tblTipe: JTable", "- tblTagihan: JTable"],
               methods=["+ refreshData(): void", "- bukaDialogLaporanTeks(): void"])

    draw_class(340, 498, 155, 142, "KamarPanel", stereotype="JPanel",
               attrs=["- txtNomor, txtHarga: JTextField", "- txtCari: JTextField", "- btnHapus: JButton"],
               methods=["+ refreshData(): void", "- aksiTambahKamar(): void", "- filterTabel(): void"])

    draw_class(505, 498, 160, 142, "PenyewaPanel", stereotype="JPanel",
               attrs=["- txtId, txtNama, txtTelp", "- cbKamar: JComboBox", "- btnBayar, btnCheckout"],
               methods=["+ refreshData(): void", "- updateStatusTombolAksi(): void", "- aksiBayarTagihan(): void"])

    draw_class(675, 498, 130, 66, "KamarTableModel", stereotype="AbstractTableModel",
               attrs=["- kolom: String[]"], methods=["+ getKamarAt(row): Kamar"])

    draw_class(675, 422, 130, 66, "PenyewaTableModel", stereotype="AbstractTableModel",
               attrs=["- kolom: String[]"], methods=["+ getPenyewaAt(row): Penyewa"])

    # ── LAPISAN 2: CONTROLLER & PERSISTENSI (Tengah: y = 320) ────────
    c.setFillColor(colors.HexColor("#f8fafc"))
    c.setStrokeColor(colors.HexColor("#cbd5e1"))
    c.roundRect(25, 205, 790, 125, 6, fill=1, stroke=1)
    c.setFillColor(colors.HexColor("#475569"))
    c.setFont("Helvetica-Bold", 8)
    c.drawString(35, 318, "LAPISAN CONTROLLER & PERSISTENSI")

    draw_class(35, 308, 220, 92, "SiKosController",
               attrs=["- kos: Kos", "- pemilikKos: PemilikKos", "- berubah: boolean", "- pathKamar, pathPenyewa: Path"],
               methods=["+ tambahKamar(...), hapusKamar(...)", "+ daftarkanPenyewa(...), bayarTagihan(...)", "+ simpan(): void, muatUlang(): void", "+ resetKeDataContoh(): void"])

    draw_class(270, 308, 140, 92, "SiKosPath", stereotype="utility",
               attrs=["- projectDirCache: Path"],
               methods=["+ {static} getProjectDir(): Path", "+ {static} getDataDir(): Path", "+ {static} getDataContohDir()", "+ {static} getKamarPath(): Path"])

    draw_class(425, 308, 185, 92, "SiKosRepository",
               methods=["+ {static} simpan(kos, kPath, pPath)", "+ {static} muat(kos, kPath, pPath)"])

    draw_class(625, 308, 180, 92, "FormatRupiah", stereotype="utility",
               attrs=["- DF: DecimalFormat"],
               methods=["+ {static} format(nominal: double): String"])

    # ── LAPISAN 3: DOMAIN ENTITIES & EXCEPTIONS (Bawah: y = 190) ─────
    c.setFillColor(colors.HexColor("#f8fafc"))
    c.setStrokeColor(colors.HexColor("#cbd5e1"))
    c.roundRect(25, 30, 790, 165, 6, fill=1, stroke=1)
    c.setFillColor(colors.HexColor("#475569"))
    c.setFont("Helvetica-Bold", 8)
    c.drawString(35, 183, "LAPISAN MODEL DOMAIN & EXCEPTIONS")

    draw_class(35, 173, 140, 70, "Pengguna", stereotype="abstract",
               attrs=["# nama: String", "# noTelepon: String"], methods=["+ {abstract} getPeran(): String"])

    draw_class(35, 95, 140, 58, "PemilikKos",
               methods=["+ getPeran(): String", "+ tampilkanLaporan(kos): String"])

    draw_class(185, 173, 160, 134, "Penyewa",
               attrs=["- idPenyewa: String", "- kamarDitempati: Kamar", "- tagihan: Tagihan", "- aktif: boolean"],
               methods=["+ bayarTagihan(jumlah): Pembayaran", "+ checkOut(): void", "+ {static} dariCSV(baris, kamar)"])

    draw_class(355, 173, 150, 134, "Kamar", stereotype="DapatDicekStatus",
               attrs=["- nomorKamar: String", "- tipe: String", "- hargaSewa: double", "- terisi: boolean"],
               methods=["+ getStatus(): String", "+ keCSV(): String", "+ {static} dariCSV(baris): Kamar"])

    draw_class(515, 173, 145, 134, "Tagihan",
               attrs=["- jumlahTagihan: double", "- jumlahDibayar: double", "- lunas: boolean"],
               methods=["+ bayar(jumlah: double): void", "+ getSisa(): double", "+ getStatusTagihan(): String", "+ keCSV(): String"])

    draw_class(670, 173, 135, 60, "Pembayaran",
               attrs=["- idPenyewa: String", "- jumlah: double"], methods=["+ getJumlah(): double"])

    draw_class(670, 105, 135, 68, "Exceptions", stereotype="checked",
               methods=["• KamarTidakTersedia", "• TagihanBelumLunas", "• PembayaranTidakCukup"])

# ══════════════════════════════════════════════════════════════════
#  BUILD PDF & EKSPOR GAMBAR PNG
# ══════════════════════════════════════════════════════════════════
def generate_all():
    print("Membuat dokumen PDF sementara di: " + PDF_TMP)
    c = pdfcanvas.Canvas(PDF_TMP)

    # Halaman 1: Use Case (Portrait)
    c.setPageSize((A4_P_W, A4_P_H))
    render_usecase_pdf(c)
    c.showPage()

    # Halaman 2: Activity (Portrait)
    c.setPageSize((A4_P_W, A4_P_H))
    render_activity_pdf(c)
    c.showPage()

    # Halaman 3: Sequence (Landscape)
    c.setPageSize((A4_L_W, A4_L_H))
    render_sequence_pdf(c)
    c.showPage()

    # Halaman 4: Class (Landscape)
    c.setPageSize((A4_L_W, A4_L_H))
    render_class_pdf(c)
    c.showPage()

    c.save()
    print("✔ Dokumen PDF berhasil dibuat di: " + PDF_TMP)

    # Rasterisasi PDF ke PNG menggunakan PyMuPDF
    import fitz
    import shutil
    doc = fitz.open(PDF_TMP)
    names = ["usecase.png", "activity.png", "sequence.png", "class.png"]
    for i, page in enumerate(doc):
        pix = page.get_pixmap(dpi=150)
        out_png = os.path.join(UML_DIR, names[i])
        pix.save(out_png)
        print(f"✔ Halaman {i+1} dirender ke: {out_png}")
    doc.close()

    try:
        shutil.copyfile(PDF_TMP, PDF_OUT)
        print("✔ Dokumen PDF disalin ke: " + PDF_OUT)
    except Exception as e:
        print("Catatan salin PDF: " + str(e))

if __name__ == "__main__":
    generate_all()
