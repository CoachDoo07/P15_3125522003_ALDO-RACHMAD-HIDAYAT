import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

/**
 * Class MainFrame
 * Tanggung Jawab: Jendela utama antarmuka pengguna Java Swing (1000x680, min 900x600).
 * Mengelola Look and Feel Nimbus, font SansSerif, 3 tab bersih (Ringkasan, Kamar, Penyewa),
 * menu File (Simpan Ctrl+S, Muat Ulang, Reset ke Data Contoh, Keluar),
 * menu Bantuan > Tentang yang menampilkan lokasi folder data,
 * serta status bar dengan badge status simpan dinamis ("Tersimpan" / "Belum disimpan").
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class MainFrame extends JFrame {
    private final SiKosController controller;

    private final DashboardPanel dashboardPanel;
    private final KamarPanel kamarPanel;
    private final PenyewaPanel penyewaPanel;
    private final JTabbedPane tabbedPane = new JTabbedPane();

    private final JLabel lblStatus = new JLabel("Siap.");
    private final JLabel lblBadgeSimpan = new JLabel("Tersimpan");

    public MainFrame(SiKosController controller) {
        this.controller = controller;

        this.dashboardPanel = new DashboardPanel(controller);
        this.kamarPanel = new KamarPanel(controller, this);
        this.penyewaPanel = new PenyewaPanel(controller, this);

        initUI();
    }

    private void initUI() {
        updateJudulJendela();
        setSize(1000, 680);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        // Menu Bar
        setJMenuBar(createMenuBar());

        // 3 Tab Utama (Tanpa Emoji)
        tabbedPane.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabbedPane.addTab("Ringkasan", dashboardPanel);
        tabbedPane.addTab("Kamar", kamarPanel);
        tabbedPane.addTab("Penyewa", penyewaPanel);

        // Status Bar di Bagian Bawah
        JPanel pnlStatus = new JPanel(new BorderLayout(10, 0));
        pnlStatus.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
                new EmptyBorder(6, 14, 6, 14)
        ));
        pnlStatus.setBackground(new Color(248, 250, 252));

        lblStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblStatus.setForeground(new Color(51, 65, 85));

        lblBadgeSimpan.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblBadgeSimpan.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(2, 8, 2, 8)
        ));
        updateBadgeSimpan();

        pnlStatus.add(lblStatus, BorderLayout.CENTER);
        pnlStatus.add(lblBadgeSimpan, BorderLayout.EAST);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(tabbedPane, BorderLayout.CENTER);
        getContentPane().add(pnlStatus, BorderLayout.SOUTH);

        // Window Closing Listener
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                konfirmasiKeluar();
            }
        });

        // Auto-load data awal
        boolean loadOk = controller.autoLoad();
        if (!loadOk) {
            JOptionPane.showMessageDialog(this,
                    "Peringatan: Berkas penyimpanan data rusak atau inkonsisten.\n" +
                    "Aplikasi dimulai dengan koleksi kosong untuk menjaga integritas data.",
                    "Peringatan Muat Data", JOptionPane.WARNING_MESSAGE);
        }

        refreshAllPanels();
        setStatusMessage("Aplikasi SiKos siap digunakan.", true);
    }

    private JMenuBar createMenuBar() {
        JMenuBar mb = new JMenuBar();
        mb.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JMenu menuFile = new JMenu("File");
        menuFile.setFont(new Font("SansSerif", Font.PLAIN, 12));
        menuFile.setMnemonic('F');

        JMenuItem itemSimpan = new JMenuItem("Simpan Data");
        itemSimpan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        itemSimpan.setAccelerator(KeyStroke.getKeyStroke("control S"));
        itemSimpan.addActionListener(e -> aksiSimpan());

        JMenuItem itemMuatUlang = new JMenuItem("Muat Ulang Data");
        itemMuatUlang.setFont(new Font("SansSerif", Font.PLAIN, 12));
        itemMuatUlang.addActionListener(e -> aksiMuatUlang());

        JMenuItem itemReset = new JMenuItem("Reset ke Data Contoh");
        itemReset.setFont(new Font("SansSerif", Font.PLAIN, 12));
        itemReset.addActionListener(e -> aksiResetDataContoh());

        JMenuItem itemKeluar = new JMenuItem("Keluar");
        itemKeluar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        itemKeluar.addActionListener(e -> konfirmasiKeluar());

        menuFile.add(itemSimpan);
        menuFile.add(itemMuatUlang);
        menuFile.add(itemReset);
        menuFile.addSeparator();
        menuFile.add(itemKeluar);

        JMenu menuBantuan = new JMenu("Bantuan");
        menuBantuan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        menuBantuan.setMnemonic('B');

        JMenuItem itemTentang = new JMenuItem("Tentang SiKos");
        itemTentang.setFont(new Font("SansSerif", Font.PLAIN, 12));
        itemTentang.addActionListener(e -> aksiTentang());
        menuBantuan.add(itemTentang);

        mb.add(menuFile);
        mb.add(menuBantuan);
        return mb;
    }

    private void aksiSimpan() {
        try {
            controller.simpan();
            // Sukses tidak menampilkan modal dialog, hanya status bar hijau
            setStatusMessage("Data berhasil disimpan ke berkas fisik disk.", true);
            refreshAllPanels();
        } catch (IOException ex) {
            handleException(ex);
        }
    }

    private void aksiMuatUlang() {
        if (controller.isBerubah()) {
            String input = JOptionPane.showInputDialog(this,
                    "Ada perubahan data yang belum disimpan!\n" +
                    "Ketik \"YA\" untuk mengabaikan perubahan dan memuat ulang dari disk:",
                    "Konfirmasi Muat Ulang", JOptionPane.WARNING_MESSAGE);
            if (input == null || !input.trim().equalsIgnoreCase("YA")) {
                setStatusMessage("Operasi muat ulang data dibatalkan.", false);
                return;
            }
        }

        try {
            controller.muatUlang();
            setStatusMessage("Data berhasil dimuat ulang dari disk.", true);
            refreshAllPanels();
        } catch (IOException ex) {
            handleException(ex);
        }
    }

    private void aksiResetDataContoh() {
        String input = JOptionPane.showInputDialog(this,
                "PERINGATAN: Seluruh data saat ini akan digantikan dengan data contoh murni!\n" +
                "Ketik \"YA\" untuk melanjutkan reset data:",
                "Konfirmasi Reset Data Contoh", JOptionPane.WARNING_MESSAGE);

        if (input != null && input.trim().equalsIgnoreCase("YA")) {
            try {
                controller.resetKeDataContoh();
                setStatusMessage("Data berhasil direset ke data contoh murni.", true);
                refreshAllPanels();
            } catch (IOException ex) {
                handleException(ex);
            }
        } else {
            setStatusMessage("Operasi reset ke data contoh dibatalkan.", false);
        }
    }

    private void aksiTentang() {
        String info = "SiKos (Sistem Informasi Kos) — Modul 15\n" +
                "Praktikum Pemrograman Berorientasi Objek\n" +
                "D3 Teknik Informatika — PENS PSDKU Sumenep\n\n" +
                "Identitas Pengembang:\n" +
                "Aldo Rachmad Hidayat | NRP 3125522003\n\n" +
                "Lokasi Folder Data yang Digunakan:\n" +
                SiKosPath.getDataDir().toString() + "\n\n" +
                "Status: Java 17+ (Swing GUI Standar, True Atomic Rollback)";
        JOptionPane.showMessageDialog(this, info, "Tentang SiKos", JOptionPane.INFORMATION_MESSAGE);
    }

    private void konfirmasiKeluar() {
        if (controller.isBerubah()) {
            String input = JOptionPane.showInputDialog(this,
                    "Ada perubahan data yang belum disimpan!\n" +
                    "Ketik \"YA\" untuk mengabaikan perubahan dan keluar dari aplikasi:",
                    "Konfirmasi Keluar Aplikasi", JOptionPane.WARNING_MESSAGE);
            if (input == null || !input.trim().equalsIgnoreCase("YA")) {
                setStatusMessage("Batal keluar: Perubahan belum tersimpan dipertahankan.", false);
                return;
            }
        }
        dispose();
        System.exit(0);
    }

    public void handleException(Exception ex) {
        String judul;
        if (ex instanceof IllegalArgumentException) {
            judul = "DATA DITOLAK";
        } else if (ex instanceof IllegalStateException ||
                   ex instanceof KamarTidakTersediaException ||
                   ex instanceof TagihanBelumLunasException ||
                   ex instanceof PembayaranTidakCukupException) {
            judul = "OPERASI DITOLAK";
        } else if (ex instanceof IOException) {
            judul = "OPERASI FILE GAGAL";
        } else {
            judul = "KESALAHAN SISTEM";
        }

        String pesan = ex.getMessage() != null ? ex.getMessage() : ex.toString();
        setStatusMessage(judul + ": " + pesan, false);
        JOptionPane.showMessageDialog(this, pesan, judul, JOptionPane.ERROR_MESSAGE);
    }

    public void setStatusMessage(String pesan, boolean sukses) {
        lblStatus.setText(pesan);
        if (sukses) {
            lblStatus.setForeground(new Color(22, 163, 74)); // Hijau #16A34A
        } else {
            lblStatus.setForeground(new Color(220, 38, 38)); // Merah #DC2626
        }
    }

    private void updateBadgeSimpan() {
        if (controller.isBerubah()) {
            lblBadgeSimpan.setText("Belum disimpan");
            lblBadgeSimpan.setForeground(new Color(220, 38, 38)); // Merah
            lblBadgeSimpan.setBackground(new Color(254, 242, 242));
        } else {
            lblBadgeSimpan.setText("Tersimpan");
            lblBadgeSimpan.setForeground(new Color(22, 163, 74)); // Hijau
            lblBadgeSimpan.setBackground(new Color(240, 253, 244));
        }
        lblBadgeSimpan.setOpaque(true);
    }

    private void updateJudulJendela() {
        String base = "SiKos - Sistem Informasi Kos";
        String identitas = "Aldo Rachmad Hidayat (3125522003)";
        if (controller != null && controller.isBerubah()) {
            setTitle(base + " * | " + identitas);
        } else {
            setTitle(base + " | " + identitas);
        }
    }

    public void selectTab(int index) {
        if (index >= 0 && index < tabbedPane.getTabCount()) {
            tabbedPane.setSelectedIndex(index);
        }
    }

    public void refreshAllPanels() {
        dashboardPanel.refreshData();
        kamarPanel.refreshData();
        penyewaPanel.refreshData();
        updateBadgeSimpan();
        updateJudulJendela();
    }
}
