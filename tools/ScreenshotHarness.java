import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * ScreenshotHarness
 * Tanggung Jawab: Merender jendela MainFrame dan seluruh tab (Ringkasan, Kamar, Penyewa)
 * ke berkas PNG resolusi tinggi secara off-screen (headless BufferedImage)
 * pada resolusi 1000x680 dan 900x600. Disimpan di luar folder src/ proyek.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class ScreenshotHarness {

    public static void main(String[] args) {
        System.out.println("Memulai Screenshot Harness untuk SiKos Swing GUI...");

        // Setup Look and Feel
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        Font fontDefault = new Font("SansSerif", Font.PLAIN, 12);
        UIManager.put("defaultFont", fontDefault);

        Path outDir = Paths.get(args.length > 0 ? args[0] : "docs/screenshots");
        outDir.toFile().mkdirs();

        try {
            SiKosController controller = new SiKosController();
            controller.autoLoad();

            MainFrame frame = new MainFrame(controller);

            // 1. Render Tab 0: Ringkasan pada 1000x680
            captureFrame(frame, 1000, 680, 0, outDir.resolve("01_ringkasan_1000x680.png").toFile());
            System.out.println("✔ 01_ringkasan_1000x680.png berhasil dirender");

            // 2. Render Tab 1: Kamar pada 1000x680
            captureFrame(frame, 1000, 680, 1, outDir.resolve("02_kamar_1000x680.png").toFile());
            System.out.println("✔ 02_kamar_1000x680.png berhasil dirender");

            // 3. Render Tab 2: Penyewa pada 1000x680
            captureFrame(frame, 1000, 680, 2, outDir.resolve("03_penyewa_1000x680.png").toFile());
            System.out.println("✔ 03_penyewa_1000x680.png berhasil dirender");

            // 4. Render Tab 1: Kamar pada ukuran minimum 900x600
            captureFrame(frame, 900, 600, 1, outDir.resolve("04_kamar_900x600.png").toFile());
            System.out.println("✔ 04_kamar_900x600.png berhasil dirender");

            // 5. Render Tab 2: Penyewa pada ukuran minimum 900x600
            captureFrame(frame, 900, 600, 2, outDir.resolve("05_penyewa_900x600.png").toFile());
            System.out.println("✔ 05_penyewa_900x600.png berhasil dirender");

            // 6. Render State Error pada Status Bar
            frame.setStatusMessage("OPERASI DITOLAK: Kamar K01 sedang terisi dan tidak boleh dihapus.", false);
            captureFrame(frame, 1000, 680, 1, outDir.resolve("06_kamar_status_error.png").toFile());
            System.out.println("✔ 06_kamar_status_error.png berhasil dirender");

            System.out.println("Seluruh tangkapan layar antarmuka berhasil disimpan di: " + outDir.toAbsolutePath());
        } catch (Exception e) {
            System.err.println("Gagal merender tangkapan layar: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void captureFrame(MainFrame frame, int width, int height, int tabIndex, File outFile) throws Exception {
        frame.selectTab(tabIndex);
        frame.refreshAllPanels();

        frame.setSize(width, height);
        frame.addNotify();
        frame.validate();
        frame.doLayout();

        // Rekursif layout seluruh komponen
        layoutComponent(frame);

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(new Color(248, 250, 252));
        g2.fillRect(0, 0, width, height);

        // Render JMenuBar jika ada
        int menuH = 0;
        if (frame.getJMenuBar() != null) {
            JMenuBar mb = frame.getJMenuBar();
            menuH = 26;
            mb.setBounds(0, 0, width, menuH);
            mb.validate();
            mb.doLayout();
            mb.printAll(g2);
            g2.translate(0, menuH);
        }

        // Render ContentPane
        Container cp = frame.getContentPane();
        cp.setBounds(0, 0, width, height - menuH);
        cp.validate();
        cp.doLayout();
        layoutComponent(cp);
        cp.printAll(g2);

        g2.dispose();
        ImageIO.write(img, "png", outFile);
    }

    private static void layoutComponent(Component c) {
        c.doLayout();
        if (c instanceof Container cont) {
            for (Component child : cont.getComponents()) {
                layoutComponent(child);
            }
        }
    }
}
