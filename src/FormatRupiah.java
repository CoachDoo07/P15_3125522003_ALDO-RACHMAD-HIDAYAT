import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Class Utility: FormatRupiah
 * Tanggung Jawab: Menyediakan format baku mata uang Rupiah ("Rp 500.000")
 * tanpa angka desimal dengan pemisah ribuan berupa titik untuk seluruh antarmuka.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class FormatRupiah {
    private static final DecimalFormat DF;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.of("id", "ID"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DF = new DecimalFormat("#,##0", symbols);
    }

    public static String format(double nominal) {
        return "Rp " + DF.format(Math.round(nominal));
    }
}
