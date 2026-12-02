import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Class KamarTableModel
 * Tanggung Jawab: AbstractTableModel untuk menyajikan data kamar pada JTable
 * tanpa kolom nomor urut yang tidak perlu.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class KamarTableModel extends AbstractTableModel {
    private final String[] kolom = {"Nomor Kamar", "Tipe Kamar", "Harga / Bulan", "Status"};
    private List<Kamar> daftarKamar = new ArrayList<>();

    public void setDaftarKamar(List<Kamar> daftar) {
        this.daftarKamar = (daftar != null) ? new ArrayList<>(daftar) : new ArrayList<>();
        fireTableDataChanged();
    }

    public Kamar getKamarAt(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < daftarKamar.size()) {
            return daftarKamar.get(rowIndex);
        }
        return null;
    }

    @Override
    public int getRowCount() {
        return daftarKamar.size();
    }

    @Override
    public int getColumnCount() {
        return kolom.length;
    }

    @Override
    public String getColumnName(int columnIndex) {
        return kolom[columnIndex];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Kamar k = daftarKamar.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return k.getNomorKamar();
            case 1:
                return k.getTipe();
            case 2:
                return FormatRupiah.format(k.getHargaSewa());
            case 3:
                return k.getStatus();
            default:
                return "";
        }
    }
}
