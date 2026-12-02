import javax.swing.*;
import java.awt.Font;

/**
 * Class Main
 * Tanggung Jawab: Titik masuk utama aplikasi (Entrypoint).
 * Menginisialisasi Look and Feel Nimbus dengan fallback aman,
 * menginstansiasi SiKosController dan MainFrame di dalam Event Dispatch Thread (SwingUtilities.invokeLater).
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class Main {
    public static void main(String[] args) {
        // Terapkan Look and Feel Nimbus dengan fallback ke sistem default
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Gunakan default cross-platform Java
            }
        }

        // Terapkan font SansSerif secara konsisten
        Font fontDefault = new Font("SansSerif", Font.PLAIN, 12);
        UIManager.put("defaultFont", fontDefault);

        // Jalankan GUI di dalam Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            SiKosController controller = new SiKosController();
            MainFrame frame = new MainFrame(controller);
            frame.setVisible(true);
        });
    }
}
