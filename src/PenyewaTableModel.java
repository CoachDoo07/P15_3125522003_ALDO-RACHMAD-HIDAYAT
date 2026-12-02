import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * Class PenyewaTableModel
 * Tanggung Jawab: AbstractTableModel untuk menyajikan data penyewa kos
 * dengan kolom tunggakan/bunga, format tagihan rapi, dan status hunian.
 * 
 * Identitas: Aldo Rachmad Hidayat | NRP 3125522003 | D3 TI PENS PSDKU Sumenep
 */
public class PenyewaTableModel extends AbstractTableModel {
    private final String[] kolom = {"ID", "Nama Lengkap", "No. Telepon", "Kamar", "Tunggakan", "Tagihan", "Status"};
    private List<Penyewa> daftarPenyewa = new ArrayList<>();

    public void setDaftarPenyewa(List<Penyewa> daftar) {
        this.daftarPenyewa = (daftar != null) ? new ArrayList<>(daftar) : new ArrayList<>();
        fireTableDataChanged();
    }

    public Penyewa getPenyewaAt(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < daftarPenyewa.size()) {
            return daftarPenyewa.get(rowIndex);
        }
        return null;
    }

    @Override
    public int getRowCount() {
        return daftarPenyewa.size();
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
        Penyewa p = daftarPenyewa.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return p.getIdPenyewa();
            case 1:
                return p.getNama();
            case 2:
                return p.getNoTelepon();
            case 3:
                return (p.getKamarDitempati() != null) ? p.getKamarDitempati().getNomorKamar() : "-";
            case 4:
                return p.getTagihan().getInfoTunggakan();
            case 5:
                if (p.getTagihan().isLunas()) {
                    return "Lunas";
                }
                return "Sisa: " + FormatRupiah.format(p.getTagihan().getSisa());
            case 6:
                return p.isAktif() ? "Aktif" : "Check-Out";
            default:
                return "";
        }
    }
}
