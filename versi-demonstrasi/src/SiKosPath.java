import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Class Utility: SiKosPath
 * Tanggung Jawab: Menentukan direktori basis proyek dan lokasi berkas data (data/ dan data-contoh/)
 * secara andal berdasarkan lokasi berkas bytecode/JAR yang sedang dieksekusi,
 * bukan bergantung pada direktori kerja terminal (user.dir).
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class SiKosPath {
    private static Path projectDirCache = null;

    public static synchronized Path getProjectDir() {
        if (projectDirCache != null) {
            return projectDirCache;
        }

        try {
            URI uri = SiKosPath.class.getProtectionDomain().getCodeSource().getLocation().toURI();
            Path codePath = Paths.get(uri).toAbsolutePath().normalize();

            if (Files.isRegularFile(codePath)) {
                // Dieksekusi dari dalam berkas JAR (mis. SiKos.jar)
                projectDirCache = codePath.getParent();
            } else if (Files.isDirectory(codePath)) {
                // Dieksekusi dari direktori class (mis. bin/ atau src/)
                String folderName = codePath.getFileName().toString();
                if ("bin".equalsIgnoreCase(folderName) || "src".equalsIgnoreCase(folderName)) {
                    projectDirCache = codePath.getParent();
                } else {
                    projectDirCache = codePath;
                }
            }
        } catch (Exception ignored) {
        }

        if (projectDirCache == null) {
            projectDirCache = Paths.get(".").toAbsolutePath().normalize();
        }

        return projectDirCache;
    }

    public static Path getDataDir() {
        return getProjectDir().resolve("data");
    }

    public static Path getDataContohDir() {
        return getProjectDir().resolve("data-contoh");
    }

    public static Path getKamarPath() {
        return getDataDir().resolve("kamar.txt");
    }

    public static Path getPenyewaPath() {
        return getDataDir().resolve("penyewa.txt");
    }
}
