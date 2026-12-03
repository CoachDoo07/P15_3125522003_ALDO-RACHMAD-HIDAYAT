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
 * Class PenyewaPanel
 * Tanggung Jawab: Antarmuka pengelolaan penyewa kos dengan tata letak form vertikal proporsional,
 * validasi kamar tersedia, pengaturan penunggakan (Harian/Mingguan/Bulanan) beserta bunga 0,5%,
 * tabel ber-tooltip detail tagihan, serta tombol aksi sesuai status hunian.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class PenyewaPanel extends JPanel {
    private final SiKosController controller;
    private final MainFrame mainFrame;

    private final JTextField txtId = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtTelp = new JTextField();
    private final JComboBox<String> cbKamar = new JComboBox<>();
    private final JButton btnDaftar = new JButton("Daftarkan Penyewa");

    private final JCheckBox chkHanyaAktif = new JCheckBox("Hanya penyewa aktif");
    private final JButton btnTunggakan = new JButton("Atur Tunggakan");
    private final JButton btnBayar = new JButton("Bayar Tagihan");
    private final JButton btnCheckout = new JButton("Check-out");
    private final JButton btnHapus = new JButton("Hapus Penyewa");

    private final PenyewaTableModel tableModel = new PenyewaTableModel();
    private final JTable tblPenyewa = new JTable(tableModel) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getRowCount() == 0) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
                g2.setColor(new Color(148, 163, 184));
                String pesan = "Belum ada penyewa terdaftar. Isi form di kiri lalu klik Daftarkan Penyewa.";
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(pesan)) / 2;
                int y = getHeight() / 2;
                g2.drawString(pesan, Math.max(10, x), y);
                g2.dispose();
            }
        }
    };

    public PenyewaPanel(SiKosController controller, MainFrame mainFrame) {
        this.controller = controller;
        this.mainFrame = mainFrame;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(12, 14, 12, 14));

        // 1. Petunjuk di Bagian Atas
        JLabel lblPetunjuk = new JLabel("Isi form di kiri untuk mendaftarkan penyewa. Pilih baris di tabel untuk atur tunggakan, bayar, check-out, atau hapus.");
        lblPetunjuk.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPetunjuk.setForeground(new Color(100, 116, 139));
        add(lblPetunjuk, BorderLayout.NORTH);

        // 2. Panel Form Vertikal di Sebelah Kiri
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBorder(new TitledBorder(new LineBorder(new Color(203, 213, 225)), "Pendaftaran Penyewa",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("SansSerif", Font.BOLD, 12), new Color(15, 23, 42)));
        pnlForm.setPreferredSize(new Dimension(265, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;

        // Label & Input ID Penyewa
        gbc.gridx = 0; gbc.gridy = row++;
        JLabel lblId = new JLabel("ID Penyewa:");
        lblId.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pnlForm.add(lblId, gbc);

        gbc.gridy = row++;
        txtId.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pnlForm.add(txtId, gbc);

        // Label & Input Nama Lengkap
        gbc.gridy = row++;
        JLabel lblNama = new JLabel("Nama Lengkap:");
        lblNama.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pnlForm.add(lblNama, gbc);

        gbc.gridy = row++;
        txtNama.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pnlForm.add(txtNama, gbc);

        // Label & Input Nomor Telepon
        gbc.gridy = row++;
        JLabel lblTelp = new JLabel("Nomor Telepon:");
        lblTelp.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pnlForm.add(lblTelp, gbc);

        gbc.gridy = row++;
        txtTelp.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pnlForm.add(txtTelp, gbc);

        // Label & Combo Kamar Tersedia
        gbc.gridy = row++;
        JLabel lblKamar = new JLabel("Pilih Kamar Tersedia:");
        lblKamar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pnlForm.add(lblKamar, gbc);

        gbc.gridy = row++;
        cbKamar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pnlForm.add(cbKamar, gbc);

        // Tombol Daftarkan Penyewa (Gaya Primer: Biru #2563EB)
        gbc.gridy = row++;
        gbc.insets = new Insets(14, 8, 8, 8);
        btnDaftar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnDaftar.setBackground(new Color(37, 99, 235));
        btnDaftar.setForeground(Color.WHITE);
        btnDaftar.setFocusPainted(false);
        pnlForm.add(btnDaftar, gbc);

        // Spacer ke bawah
        gbc.gridy = row++;
        gbc.weighty = 1.0;
        pnlForm.add(new JLabel(""), gbc);

        add(pnlForm, BorderLayout.WEST);

        // 3. Panel Tabel & Toolbar Aksi di Sebelah Kanan
        JPanel pnlRight = new JPanel(new BorderLayout(8, 8));

        // Toolbar Atas: Filter
        JPanel pnlToolbar = new JPanel(new BorderLayout());
        chkHanyaAktif.setFont(new Font("SansSerif", Font.PLAIN, 12));
        pnlToolbar.add(chkHanyaAktif, BorderLayout.CENTER);
        pnlRight.add(pnlToolbar, BorderLayout.NORTH);

        // Toolbar Bawah: Tombol Operasi Kontekstual
        JPanel pnlAksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));

        btnTunggakan.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnTunggakan.setEnabled(false);

        btnBayar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnBayar.setEnabled(false);

        btnCheckout.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btnCheckout.setEnabled(false);

        btnHapus.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnHapus.setBackground(new Color(220, 38, 38));
        btnHapus.setForeground(Color.WHITE);
        btnHapus.setFocusPainted(false);
        btnHapus.setEnabled(false);

        pnlAksi.add(btnTunggakan);
        pnlAksi.add(btnBayar);
        pnlAksi.add(btnCheckout);
        pnlAksi.add(btnHapus);

        pnlRight.add(pnlAksi, BorderLayout.SOUTH);

        // Konfigurasi Tabel Penyewa
        tblPenyewa.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tblPenyewa.setRowHeight(24);
        tblPenyewa.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tblPenyewa.getTableHeader().setReorderingAllowed(false);
        tblPenyewa.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Pengaturan Lebar Kolom
        tblPenyewa.getColumnModel().getColumn(0).setPreferredWidth(45);  // ID
        tblPenyewa.getColumnModel().getColumn(1).setPreferredWidth(115); // Nama
        tblPenyewa.getColumnModel().getColumn(2).setPreferredWidth(95);  // Telepon
        tblPenyewa.getColumnModel().getColumn(3).setPreferredWidth(50);  // Kamar
        tblPenyewa.getColumnModel().getColumn(4).setPreferredWidth(120); // Tunggakan
        tblPenyewa.getColumnModel().getColumn(5).setPreferredWidth(120); // Tagihan
        tblPenyewa.getColumnModel().getColumn(6).setPreferredWidth(70);  // Status

        // Renderer Kolom Tunggakan
        tblPenyewa.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                Penyewa p = tableModel.getPenyewaAt(row);
                if (!isSelected) {
                    if (p != null && p.getTagihan().isMenunggak()) {
                        c.setForeground(new Color(194, 65, 12)); // Oranye gelap peringatan
                    } else {
                        c.setForeground(new Color(100, 116, 139));
                    }
                }
                if (p != null && p.getTagihan().getLamaTunggakan() > 0) {
                    setToolTipText("Periode: " + p.getTagihan().getPeriodeTunggakan().getLabel() +
                            " | Lama: " + p.getTagihan().getLamaTunggakan() + " " + p.getTagihan().getPeriodeTunggakan().getSatuan() +
                            " | Bunga: " + p.getTagihan().getPersenBunga() + "% (" +
                            FormatRupiah.format(p.getTagihan().hitungBunga()) + ")");
                } else {
                    setToolTipText("Tidak ada penunggakan");
                }
                return c;
            }
        });

        // Renderer Kolom Tagihan (dengan Tooltip Detail)
        tblPenyewa.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                Penyewa p = tableModel.getPenyewaAt(row);
                if (p != null) {
                    Tagihan t = p.getTagihan();
                    setToolTipText("Pokok: " + FormatRupiah.format(t.getJumlahTagihan()) +
                            " | Bunga: " + FormatRupiah.format(t.hitungBunga()) +
                            " | Dibayar: " + FormatRupiah.format(t.getJumlahDibayar()) +
                            " | Sisa: " + FormatRupiah.format(t.getSisa()));
                }
                return c;
            }
        });

        // Renderer Kolom Status Hunian
        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    if ("Aktif".equalsIgnoreCase(String.valueOf(value))) {
                        c.setForeground(new Color(22, 163, 74)); // Hijau
                    } else {
                        c.setForeground(new Color(100, 116, 139)); // Abu-abu
                    }
                }
                return c;
            }
        };
        statusRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tblPenyewa.getColumnModel().getColumn(6).setCellRenderer(statusRenderer);

        JScrollPane spPenyewa = new JScrollPane(tblPenyewa);
        spPenyewa.setBorder(new LineBorder(new Color(203, 213, 225)));
        pnlRight.add(spPenyewa, BorderLayout.CENTER);

        add(pnlRight, BorderLayout.CENTER);

        // 4. Pasang Event Listeners
        btnDaftar.addActionListener(e -> aksiDaftarkanPenyewa());
        btnTunggakan.addActionListener(e -> aksiAturTunggakan());
        btnBayar.addActionListener(e -> aksiBayarTagihan());
        btnCheckout.addActionListener(e -> aksiCheckOut());
        btnHapus.addActionListener(e -> aksiHapusPenyewa());

        chkHanyaAktif.addItemListener(e -> filterTabel());

        // Update Status Tombol Aksi Sesuai Seleksi Baris
        tblPenyewa.getSelectionModel().addListSelectionListener(e -> updateStatusTombolAksi());

        // Shortcut Delete
        tblPenyewa.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE && btnHapus.isEnabled()) {
                    aksiHapusPenyewa();
                }
            }
        });

        refreshData();
    }

    private void updateStatusTombolAksi() {
        int row = tblPenyewa.getSelectedRow();
        if (row < 0) {
            btnTunggakan.setEnabled(false);
            btnBayar.setEnabled(false);
            btnCheckout.setEnabled(false);
            btnHapus.setEnabled(false);
            return;
        }

        Penyewa p = tableModel.getPenyewaAt(row);
        if (p == null) return;

        boolean bisaKelolaTagihan = p.isAktif() && !p.getTagihan().isLunas();
        btnTunggakan.setEnabled(bisaKelolaTagihan);
        btnBayar.setEnabled(bisaKelolaTagihan);
        btnCheckout.setEnabled(p.isAktif());
        btnHapus.setEnabled(!p.isAktif());
    }

    private void filterTabel() {
        List<Penyewa> daftar = controller.getKos().getDaftarPenyewa();
        if (chkHanyaAktif.isSelected()) {
            List<Penyewa> aktifSaja = new ArrayList<>();
            for (Penyewa p : daftar) {
                if (p.isAktif()) {
                    aktifSaja.add(p);
                }
            }
            tableModel.setDaftarPenyewa(aktifSaja);
        } else {
            tableModel.setDaftarPenyewa(daftar);
        }
        updateStatusTombolAksi();
    }

    private void aksiDaftarkanPenyewa() {
        try {
            String id = txtId.getText();
            String nama = txtNama.getText();
            String telp = txtTelp.getText();
            String itemKamar = (String) cbKamar.getSelectedItem();

            if (itemKamar == null || itemKamar.startsWith("Tidak ada")) {
                throw new IllegalArgumentException("Tidak ada kamar kosong yang tersedia untuk dihuni.");
            }

            // Ambil nomor kamar bersih (mis. "K02 - Double" -> "K02")
            String noKamar = itemKamar.split(" ")[0].trim();

            Penyewa p = controller.daftarkanPenyewa(id, nama, telp, noKamar);

            // Bersihkan form & kembalikan fokus
            txtId.setText("");
            txtNama.setText("");
            txtTelp.setText("");
            txtId.requestFocusInWindow();

            mainFrame.setStatusMessage("Penyewa " + p.getNama() + " berhasil didaftarkan di Kamar " + noKamar + ".", true);
            mainFrame.refreshAllPanels();
        } catch (Exception ex) {
            mainFrame.handleException(ex);
        }
    }

    private void aksiAturTunggakan() {
        int row = tblPenyewa.getSelectedRow();
        if (row < 0) return;

        Penyewa p = tableModel.getPenyewaAt(row);
        if (p == null) return;
        Tagihan t = p.getTagihan();

        JComboBox<PeriodeTunggakan> cbPeriode = new JComboBox<>(PeriodeTunggakan.values());
        cbPeriode.setSelectedItem(t.getPeriodeTunggakan());

        JSpinner spLama = new JSpinner(new SpinnerNumberModel(t.getLamaTunggakan(), 0, 365, 1));
        JTextField txtBunga = new JTextField(String.valueOf(t.getPersenBunga()));
        JLabel lblPreview = new JLabel();
        lblPreview.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblPreview.setForeground(new Color(15, 118, 110));

        Runnable updatePreview = () -> {
            try {
                PeriodeTunggakan pr = (PeriodeTunggakan) cbPeriode.getSelectedItem();
                int lama = ((Number) spLama.getValue()).intValue();
                double persen = Double.parseDouble(txtBunga.getText().trim().replace(',', '.'));
                if (lama < 0 || persen < 0 || persen > 100) {
                    lblPreview.setText("Nilai lama atau bunga tidak valid.");
                    return;
                }
                double bungaRp = (lama == 0 || persen == 0)
                        ? 0
                        : Math.round(t.getJumlahTagihan() * (persen / 100.0) * lama);
                double totalSisa = Math.max(0, t.getJumlahTagihan() + bungaRp - t.getJumlahDibayar());
                String satuan = (pr != null) ? pr.getSatuan() : "hari";
                lblPreview.setText("Bunga (" + lama + " " + satuan + " x " + persen + "%): " +
                        FormatRupiah.format(bungaRp) + "  |  Total Sisa: " + FormatRupiah.format(totalSisa));
            } catch (Exception ex) {
                lblPreview.setText("Masukkan angka bunga yang valid (mis. 0.5).");
            }
        };

        cbPeriode.addActionListener(e -> updatePreview.run());
        spLama.addChangeListener(e -> updatePreview.run());
        txtBunga.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updatePreview.run(); }
            @Override public void removeUpdate(DocumentEvent e) { updatePreview.run(); }
            @Override public void changedUpdate(DocumentEvent e) { updatePreview.run(); }
        });
        updatePreview.run();

        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setPreferredSize(new Dimension(430, 210));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        int r = 0;
        g.gridx = 0; g.gridy = r; g.weightx = 0;
        pnl.add(new JLabel("Penyewa / Kamar:"), g);
        g.gridx = 1; g.weightx = 1.0;
        pnl.add(new JLabel(p.getNama() + " (Kamar " + p.getKamarDitempati().getNomorKamar() +
                " - Pokok " + FormatRupiah.format(t.getJumlahTagihan()) + ")"), g);

        r++;
        g.gridx = 0; g.gridy = r; g.weightx = 0;
        pnl.add(new JLabel("Jenis Penunggakan:"), g);
        g.gridx = 1; g.weightx = 1.0;
        pnl.add(cbPeriode, g);

        r++;
        g.gridx = 0; g.gridy = r; g.weightx = 0;
        pnl.add(new JLabel("Lama Menunggak (0 = hapus):"), g);
        g.gridx = 1; g.weightx = 1.0;
        pnl.add(spLama, g);

        r++;
        g.gridx = 0; g.gridy = r; g.weightx = 0;
        pnl.add(new JLabel("Bunga per Periode (%):"), g);
        g.gridx = 1; g.weightx = 1.0;
        pnl.add(txtBunga, g);

        r++;
        g.gridx = 0; g.gridy = r; g.gridwidth = 2; g.insets = new Insets(10, 6, 4, 6);
        pnl.add(lblPreview, g);

        int hasil = JOptionPane.showConfirmDialog(this, pnl, "Atur Penunggakan & Bunga",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (hasil == JOptionPane.OK_OPTION) {
            try {
                PeriodeTunggakan pr = (PeriodeTunggakan) cbPeriode.getSelectedItem();
                int lama = ((Number) spLama.getValue()).intValue();
                double persen = Double.parseDouble(txtBunga.getText().trim().replace(',', '.'));
                controller.aturTunggakanPenyewa(p.getIdPenyewa(), pr, lama, persen);

                if (lama == 0) {
                    mainFrame.setStatusMessage("Penunggakan untuk " + p.getNama() + " direset (tidak menunggak).", true);
                } else {
                    mainFrame.setStatusMessage("Penunggakan " + p.getNama() + " diatur: " + lama + " " +
                            pr.getSatuan() + " (bunga " + FormatRupiah.format(p.getTagihan().hitungBunga()) + ").", true);
                }
                mainFrame.refreshAllPanels();
            } catch (Exception ex) {
                mainFrame.handleException(ex);
            }
        }
    }

    private void aksiBayarTagihan() {
        int row = tblPenyewa.getSelectedRow();
        if (row < 0) return;

        Penyewa p = tableModel.getPenyewaAt(row);
        if (p == null) return;

        Tagihan t = p.getTagihan();
        double sisa = t.getSisa();
        String infoBunga = t.isMenunggak()
                ? "Tagihan Pokok : " + FormatRupiah.format(t.getJumlahTagihan()) + "\n" +
                  "Bunga (" + t.getLamaTunggakan() + " " + t.getPeriodeTunggakan().getSatuan() +
                  " @ " + t.getPersenBunga() + "%) : " + FormatRupiah.format(t.hitungBunga()) + "\n"
                : "";

        String input = JOptionPane.showInputDialog(this,
                "Nama Penyewa : " + p.getNama() + "\n" +
                "Kamar        : " + p.getKamarDitempati().getNomorKamar() + "\n" +
                infoBunga +
                "Sisa Tagihan : " + FormatRupiah.format(sisa) + "\n\n" +
                "Masukkan Nominal Pembayaran (Rp):",
                (long) sisa);

        if (input == null || input.isBlank()) return;

        try {
            double nominal = Double.parseDouble(input.trim());
            Pembayaran bukti = controller.bayarTagihan(p.getIdPenyewa(), nominal);

            mainFrame.setStatusMessage("Pembayaran " + FormatRupiah.format(nominal) + " untuk " + p.getNama() + " berhasil dicatat.", true);

            // Tampilkan kwitansi bukti pembayaran sah
            JOptionPane.showMessageDialog(this,
                    "=== TANDA TERIMA PEMBAYARAN SEWA KOS ===\n" +
                    "ID Penyewa   : " + bukti.getIdPenyewa() + "\n" +
                    "Nama         : " + p.getNama() + "\n" +
                    "Kamar        : " + p.getKamarDitempati().getNomorKamar() + "\n" +
                    "Jumlah Bayar : " + FormatRupiah.format(bukti.getJumlah()) + "\n" +
                    "Status Tagihan: " + p.getTagihan().getStatusTagihan() + "\n" +
                    "Keterangan   : " + bukti.getKeterangan() + "\n" +
                    "========================================",
                    "Bukti Pembayaran", JOptionPane.INFORMATION_MESSAGE);

            mainFrame.refreshAllPanels();
        } catch (Exception ex) {
            mainFrame.handleException(ex);
        }
    }

    private void aksiCheckOut() {
        int row = tblPenyewa.getSelectedRow();
        if (row < 0) return;

        Penyewa p = tableModel.getPenyewaAt(row);
        if (p == null) return;

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Proses check-out untuk " + p.getNama() + " dari Kamar " + p.getKamarDitempati().getNomorKamar() + "?\n" +
                "Status Tagihan: " + p.getTagihan().getStatusTagihan(),
                "Konfirmasi Check-Out", JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                controller.checkOutPenyewa(p.getIdPenyewa());
                mainFrame.setStatusMessage("Check-out berhasil. Kamar " + p.getKamarDitempati().getNomorKamar() + " kembali Tersedia.", true);
                mainFrame.refreshAllPanels();
            } catch (Exception ex) {
                mainFrame.handleException(ex);
            }
        }
    }

    private void aksiHapusPenyewa() {
        int row = tblPenyewa.getSelectedRow();
        if (row < 0) return;

        Penyewa p = tableModel.getPenyewaAt(row);
        if (p == null) return;

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus riwayat penyewa " + p.getNama() + " (" + p.getIdPenyewa() + ") dari sistem?",
                "Konfirmasi Hapus Riwayat", JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                boolean berhasil = controller.hapusPenyewa(p.getIdPenyewa());
                if (berhasil) {
                    mainFrame.setStatusMessage("Riwayat penyewa " + p.getNama() + " berhasil dihapus.", true);
                    mainFrame.refreshAllPanels();
                }
            } catch (Exception ex) {
                mainFrame.handleException(ex);
            }
        }
    }

    public void refreshData() {
        filterTabel();

        // Update Combo Kamar Tersedia
        cbKamar.removeAllItems();
        List<Kamar> daftarKamar = controller.getKos().getDaftarKamar();
        int jmlTersedia = 0;
        for (Kamar k : daftarKamar) {
            if (!k.isTerisi()) {
                cbKamar.addItem(k.getNomorKamar() + " - " + k.getTipe() + " (" + FormatRupiah.format(k.getHargaSewa()) + ")");
                jmlTersedia++;
            }
        }

        if (jmlTersedia == 0) {
            cbKamar.addItem("Tidak ada kamar tersedia");
            btnDaftar.setEnabled(false);
        } else {
            btnDaftar.setEnabled(true);
        }

        updateStatusTombolAksi();
    }
}
