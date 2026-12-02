import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Class KamarPanel
 * Tanggung Jawab: Antarmuka pengelolaan kamar kos dengan tata letak form vertikal di kiri,
 * tabel di kanan, pencarian real-time (DocumentListener), dan tombol hapus bersyarat seleksi.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class KamarPanel extends JPanel {
    private final SiKosController controller;
    private final MainFrame mainFrame;

    private final JTextField txtNomor = new JTextField();
    private final JComboBox<String> cbTipe = new JComboBox<>(new String[]{"Single", "Double", "VIP"});
    private final JTextField txtHarga = new JTextField();
    private final JButton btnTambah = new JButton("Tambah Kamar");

    private final JTextField txtCari = new JTextField();
    private final JCheckBox chkPersis = new JCheckBox("Cocok persis");
    private final JButton btnHapus = new JButton("Hapus Kamar");

    private final KamarTableModel tableModel = new KamarTableModel();
    private final JTable tblKamar = new JTable(tableModel) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getRowCount() == 0) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
                g2.setColor(new Color(148, 163, 184));
                String pesan = "Belum ada kamar. Isi form di kiri lalu klik Tambah Kamar.";
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(pesan)) / 2;
                int y = getHeight() / 2;
                g2.drawString(pesan, Math.max(10, x), y);
                g2.dispose();
            }
        }
    };

    public KamarPanel(SiKosController controller, MainFrame mainFrame) {
        this.controller = controller;
        this.mainFrame = mainFrame;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 14, 12, 14));

        // 1. Petunjuk di Bagian Paling Atas
        JLabel lblPetunjuk = new JLabel("Isi form di kiri, lalu klik Tambah Kamar. Pilih baris di tabel untuk menghapus.");
        lblPetunjuk.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPetunjuk.setForeground(new Color(100, 116, 139));
        add(lblPetunjuk, BorderLayout.NORTH);

        // 2. Panel Form Vertikal di Sebelah Kiri
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(new TitledBorder(new LineBorder(new Color(203, 213, 225)), "Tambah Kamar Baru",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12), new Color(15, 23, 42)));
        pnlForm.setPreferredSize(new Dimension(280, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;

        // Label & Input Nomor Kamar
        gbc.gridx = 0; gbc.gridy = row++;
        JLabel lblNomor = new JLabel("Nomor Kamar:");
        lblNomor.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pnlForm.add(lblNomor, gbc);

        gbc.gridy = row++;
        txtNomor.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pnlForm.add(txtNomor, gbc);

        // Label & Input Tipe Kamar
        gbc.gridy = row++;
        JLabel lblTipe = new JLabel("Tipe Kamar:");
        lblTipe.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pnlForm.add(lblTipe, gbc);

        gbc.gridy = row++;
        cbTipe.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pnlForm.add(cbTipe, gbc);

        // Label & Input Harga Sewa
        gbc.gridy = row++;
        JLabel lblHarga = new JLabel("Harga Sewa / Bulan (Rp):");
        lblHarga.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pnlForm.add(lblHarga, gbc);

        gbc.gridy = row++;
        txtHarga.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pnlForm.add(txtHarga, gbc);

        // Tombol Tambah Kamar (Gaya Primer: Biru #2563EB)
        gbc.gridy = row++;
        gbc.insets = new Insets(14, 8, 8, 8);
        btnTambah.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnTambah.setBackground(new Color(37, 99, 235));
        btnTambah.setForeground(Color.WHITE);
        btnTambah.setFocusPainted(false);
        pnlForm.add(btnTambah, gbc);

        // Spacer ke bawah
        gbc.gridy = row++;
        gbc.weighty = 1.0;
        pnlForm.add(new JLabel(""), gbc);

        add(pnlForm, BorderLayout.WEST);

        // 3. Panel Tabel & Toolbar di Sebelah Kanan
        JPanel pnlRight = new JPanel(new BorderLayout(8, 8));

        // Toolbar Pencarian Real-Time di Atas Tabel
        JPanel pnlSearch = new JPanel(new BorderLayout(8, 8));
        JLabel lblCari = new JLabel("Pencarian:");
        lblCari.setFont(new Font("SansSerif", Font.PLAIN, 12));

        txtCari.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txtCari.setToolTipText("Ketik untuk memfilter nomor atau tipe kamar...");

        chkPersis.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel pnlSearchInput = new JPanel(new BorderLayout(6, 6));
        pnlSearchInput.add(txtCari, BorderLayout.CENTER);
        pnlSearchInput.add(chkPersis, BorderLayout.EAST);

        pnlSearch.add(lblCari, BorderLayout.WEST);
        pnlSearch.add(pnlSearchInput, BorderLayout.CENTER);
        pnlRight.add(pnlSearch, BorderLayout.NORTH);

        // Konfigurasi Tabel Kamar
        tblKamar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tblKamar.setRowHeight(24);
        tblKamar.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tblKamar.getTableHeader().setReorderingAllowed(false);
        tblKamar.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Custom Renderer: Harga rata kanan, Status berwarna
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tblKamar.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);

        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    if ("Tersedia".equalsIgnoreCase(String.valueOf(value))) {
                        c.setForeground(new Color(22, 163, 74)); // Hijau
                    } else {
                        c.setForeground(new Color(75, 85, 99));  // Abu-abu tua
                    }
                }
                return c;
            }
        };
        statusRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tblKamar.getColumnModel().getColumn(3).setCellRenderer(statusRenderer);

        JScrollPane spKamar = new JScrollPane(tblKamar);
        spKamar.setBorder(new LineBorder(new Color(203, 213, 225)));
        pnlRight.add(spKamar, BorderLayout.CENTER);

        // Toolbar Bawah: Tombol Hapus (Gaya Bahaya: Merah #DC2626)
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        btnHapus.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnHapus.setBackground(new Color(220, 38, 38));
        btnHapus.setForeground(Color.WHITE);
        btnHapus.setFocusPainted(false);
        btnHapus.setEnabled(false); // Nonaktif sampai ada baris yang dipilih
        pnlBottom.add(btnHapus);
        pnlRight.add(pnlBottom, BorderLayout.SOUTH);

        add(pnlRight, BorderLayout.CENTER);

        // 4. Pasang Event Listeners
        btnTambah.addActionListener(e -> aksiTambahKamar());
        txtHarga.addActionListener(e -> aksiTambahKamar()); // Tekan Enter di field harga = Tambah

        btnHapus.addActionListener(e -> aksiHapusKamar());

        // Keyboard Shortcut: Tekan Delete pada tabel
        tblKamar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE && btnHapus.isEnabled()) {
                    aksiHapusKamar();
                }
            }
        });

        // Kontrol Aktivasi Tombol Hapus Berdasarkan Seleksi
        tblKamar.getSelectionModel().addListSelectionListener(e -> {
            boolean adaSeleksi = tblKamar.getSelectedRow() >= 0;
            btnHapus.setEnabled(adaSeleksi);
        });

        // Pencarian Real-Time (DocumentListener & ItemListener)
        DocumentListener dl = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filterTabel(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filterTabel(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filterTabel(); }
        };
        txtCari.getDocument().addDocumentListener(dl);
        chkPersis.addItemListener(e -> filterTabel());

        refreshData();
    }

    private void filterTabel() {
        String keyword = txtCari.getText();
        if (keyword == null || keyword.isBlank()) {
            tableModel.setDaftarKamar(controller.getKos().getDaftarKamar());
            return;
        }

        if (chkPersis.isSelected()) {
            Kamar k = controller.getKos().cariKamar(keyword);
            tableModel.setDaftarKamar(k != null ? List.of(k) : List.of());
        } else {
            tableModel.setDaftarKamar(controller.getKos().cariKamarSebagian(keyword));
        }
    }

    private void aksiTambahKamar() {
        try {
            String nomor = txtNomor.getText();
            String tipe = (String) cbTipe.getSelectedItem();
            String harga = txtHarga.getText();

            controller.tambahKamar(nomor, tipe, harga);

            // Bersihkan form dan kembalikan fokus
            txtNomor.setText("");
            txtHarga.setText("");
            txtNomor.requestFocusInWindow();

            mainFrame.setStatusMessage("Kamar " + nomor.trim() + " berhasil ditambahkan.", true);
            mainFrame.refreshAllPanels();
        } catch (Exception ex) {
            mainFrame.handleException(ex);
        }
    }

    private void aksiHapusKamar() {
        int row = tblKamar.getSelectedRow();
        if (row < 0) return;

        Kamar k = tableModel.getKamarAt(row);
        if (k == null) return;

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus Kamar " + k.getNomorKamar() + "?",
                "Konfirmasi Hapus Kamar", JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                boolean berhasil = controller.hapusKamar(k.getNomorKamar());
                if (berhasil) {
                    mainFrame.setStatusMessage("Kamar " + k.getNomorKamar() + " berhasil dihapus.", true);
                    mainFrame.refreshAllPanels();
                }
            } catch (Exception ex) {
                mainFrame.handleException(ex);
            }
        }
    }

    public void refreshData() {
        filterTabel();
        btnHapus.setEnabled(tblKamar.getSelectedRow() >= 0);
    }
}
