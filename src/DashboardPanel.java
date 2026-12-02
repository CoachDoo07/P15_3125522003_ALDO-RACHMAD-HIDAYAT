import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Class DashboardPanel
 * Tanggung Jawab: Menyajikan tab Ringkasan hunian dengan 4 kartu metrik kompak,
 * tabel ketersediaan per tipe kamar, daftar tagihan belum lunas,
 * serta tombol untuk membuka laporan teks resmi Pemilik Kos dalam dialog terpisah.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class DashboardPanel extends JPanel {
    private final SiKosController controller;

    private final JLabel lblTotalKamar = new JLabel("0");
    private final JLabel lblKamarTersedia = new JLabel("0");
    private final JLabel lblPenyewaAktif = new JLabel("0");
    private final JLabel lblPotensiOmset = new JLabel("Rp 0");

    private final DefaultTableModel modelTipe = new DefaultTableModel(
            new String[]{"Tipe Kamar", "Total Unit", "Terisi", "Tersedia"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblTipe = new JTable(modelTipe);

    private final DefaultTableModel modelTagihan = new DefaultTableModel(
            new String[]{"Nama Penyewa", "Kamar", "Tunggakan", "Sisa Tagihan"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblTagihan = new JTable(modelTagihan);

    public DashboardPanel(SiKosController controller) {
        this.controller = controller;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 14, 12, 14));

        // 1. Baris Petunjuk dan Tombol Laporan di Bagian Atas
        JPanel pnlHeader = new JPanel(new BorderLayout(8, 8));
        JLabel lblPetunjuk = new JLabel("Pantau status hunian, ketersediaan kamar per tipe, dan tagihan yang belum lunas.");
        lblPetunjuk.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPetunjuk.setForeground(new Color(100, 116, 139));

        JButton btnLaporan = new JButton("Lihat Laporan Teks");
        btnLaporan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnLaporan.addActionListener(e -> bukaDialogLaporanTeks());

        pnlHeader.add(lblPetunjuk, BorderLayout.WEST);
        pnlHeader.add(btnLaporan, BorderLayout.EAST);
        add(pnlHeader, BorderLayout.NORTH);

        // 2. Baris 4 Kartu Metrik Kompak
        JPanel pnlCards = new JPanel(new GridLayout(1, 4, 12, 12));
        pnlCards.setPreferredSize(new Dimension(800, 82));
        pnlCards.add(buatKartuMetrik("Total Kamar", lblTotalKamar));
        pnlCards.add(buatKartuMetrik("Kamar Tersedia", lblKamarTersedia));
        pnlCards.add(buatKartuMetrik("Penyewa Aktif", lblPenyewaAktif));
        pnlCards.add(buatKartuMetrik("Potensi Omset / Bulan", lblPotensiOmset));

        // 3. Panel Tengah: Dua Tabel Rapi (Ketersediaan per Tipe & Tagihan Belum Lunas)
        JPanel pnlTables = new JPanel(new GridLayout(1, 2, 12, 12));

        // Tabel Tipe
        tblTipe.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tblTipe.setRowHeight(24);
        tblTipe.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tblTipe.getTableHeader().setReorderingAllowed(false);
        JScrollPane spTipe = new JScrollPane(tblTipe);
        spTipe.setBorder(new TitledBorder(new LineBorder(new Color(203, 213, 225)), "Ketersediaan per Tipe Kamar",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12), new Color(15, 23, 42)));

        // Tabel Tagihan
        tblTagihan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tblTagihan.setRowHeight(24);
        tblTagihan.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tblTagihan.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tblTagihan.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

        JScrollPane spTagihan = new JScrollPane(tblTagihan);
        spTagihan.setBorder(new TitledBorder(new LineBorder(new Color(203, 213, 225)), "Tagihan Sewa Belum Lunas",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12), new Color(15, 23, 42)));

        pnlTables.add(spTipe);
        pnlTables.add(spTagihan);

        JPanel pnlCenter = new JPanel(new BorderLayout(12, 12));
        pnlCenter.add(pnlCards, BorderLayout.NORTH);
        pnlCenter.add(pnlTables, BorderLayout.CENTER);
        add(pnlCenter, BorderLayout.CENTER);

        refreshData();
    }

    private JPanel buatKartuMetrik(String label, JLabel lblNilai) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(new Color(248, 250, 252));
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));

        lblNilai.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblNilai.setForeground(new Color(15, 23, 42));

        JLabel lblJudul = new JLabel(label);
        lblJudul.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblJudul.setForeground(new Color(100, 116, 139));

        card.add(lblNilai, BorderLayout.CENTER);
        card.add(lblJudul, BorderLayout.SOUTH);
        return card;
    }

    private void bukaDialogLaporanTeks() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Laporan Resmi Pemilik Kos", true);
        dlg.setLayout(new BorderLayout(10, 10));
        dlg.setSize(520, 380);
        dlg.setLocationRelativeTo(this);

        JTextArea txt = new JTextArea(controller.dapatkanLaporanPemilik());
        txt.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txt.setEditable(false);
        txt.setBackground(new Color(248, 250, 252));
        txt.setBorder(new EmptyBorder(10, 12, 10, 12));
        txt.setCaretPosition(0);

        JButton btnTutup = new JButton("Tutup");
        btnTutup.addActionListener(e -> dlg.dispose());
        JPanel pnlBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlBawah.add(btnTutup);

        dlg.add(new JScrollPane(txt), BorderLayout.CENTER);
        dlg.add(pnlBawah, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    public void refreshData() {
        Kos kos = controller.getKos();

        int totalKamar = kos.getDaftarKamar().size();
        int tersedia = kos.jumlahKamarTersedia();
        long aktif = kos.getDaftarPenyewa().stream().filter(Penyewa::isAktif).count();
        double potensi = kos.hitungPotensiPendapatan();

        lblTotalKamar.setText(String.valueOf(totalKamar));
        lblKamarTersedia.setText(String.valueOf(tersedia));
        lblPenyewaAktif.setText(String.valueOf(aktif));
        lblPotensiOmset.setText(FormatRupiah.format(potensi));

        // Refresh Tabel Ketersediaan per Tipe
        modelTipe.setRowCount(0);
        String[] tipeList = {"Single", "Double", "VIP"};
        for (String t : tipeList) {
            int total = (int) kos.getDaftarKamar().stream().filter(k -> k.getTipe().equalsIgnoreCase(t)).count();
            int kosong = kos.jumlahKamarTersediaPerTipe(t);
            int terisi = total - kosong;
            modelTipe.addRow(new Object[]{t, total, terisi, kosong});
        }

        // Refresh Tabel Tagihan Belum Lunas
        modelTagihan.setRowCount(0);
        for (Penyewa p : kos.getDaftarPenyewa()) {
            if (p.isAktif() && !p.getTagihan().isLunas()) {
                modelTagihan.addRow(new Object[]{
                        p.getNama(),
                        p.getKamarDitempati().getNomorKamar(),
                        p.getTagihan().getInfoTunggakan(),
                        FormatRupiah.format(p.getTagihan().getSisa())
                });
            }
        }
    }
}
