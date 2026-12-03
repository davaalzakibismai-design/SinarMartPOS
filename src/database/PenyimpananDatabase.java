package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import model.AntreanKirim;
import model.ArsipPenerimaan;
import model.Barang;
import model.Gudang;
import model.PenerimaanBarang;
import model.ReturBarang;
import model.ReturService;
import model.RiwayatPenjualan;

/**
 * Menyalin seluruh data aplikasi ke database SQLite.
 *
 * <p>Data harian tetap dibaca dari folder {@code data/} agar aplikasi bisa
 * berjalan tanpa library tambahan. Setiap kali data berubah, isi database
 * SQLite ikut diperbarui sehingga database selalu berisi kondisi terbaru dan
 * dapat dipakai untuk laporan atau integrasi lanjutan.</p>
 */
public class PenyimpananDatabase {

    private static final DateTimeFormatter WAKTU
            = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Database database;
    private final boolean aktif;

    public PenyimpananDatabase() {
        Database db = null;
        boolean siap = false;

        try {
            db = Database.getInstance();
            try (Connection koneksi = db.getConnection()) {
                siap = koneksi != null;
            }
        } catch (Throwable ex) {
            System.err.println("Database SQLite tidak aktif: " + ex.getMessage());
        }

        this.database = db;
        this.aktif = siap;
    }

    public boolean isAktif() {
        return aktif;
    }

    public String getUrl() {
        return database == null ? "-" : database.getUrl();
    }

    public void simpanSemua(Gudang gudang, RiwayatPenjualan riwayat,
            ReturService retur, ArsipPenerimaan penerimaan,
            AntreanKirim antrean) {
        if (!aktif) {
            return;
        }

        try (Connection koneksi = database.getConnection()) {
            koneksi.setAutoCommit(false);
            simpanBarang(koneksi, gudang.getDaftar());
            simpanPenjualan(koneksi, riwayat.getDaftar());
            simpanRetur(koneksi, retur.getDaftar());
            simpanPenerimaan(koneksi, penerimaan.getDaftar());
            simpanAntrean(koneksi, antrean.getDaftar());
            koneksi.commit();
        } catch (Throwable ex) {
            System.err.println("Gagal menyinkronkan database: " + ex.getMessage());
        }
    }

    private void simpanBarang(Connection koneksi, List<Barang> daftar)
            throws SQLException {
        String sql = "INSERT OR REPLACE INTO barang"
                + "(kode,nama,kategori,satuan,harga_beli,harga_jual,stok,"
                + "stok_minimum,aktif) VALUES(?,?,?,?,?,?,?,?,?)";

        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            for (Barang barang : daftar) {
                ps.setString(1, barang.getKodeBarang());
                ps.setString(2, barang.getNamaBarang());
                ps.setString(3, barang.getKategori());
                ps.setString(4, barang.getSatuan());
                ps.setDouble(5, barang.getHargaBeli());
                ps.setDouble(6, barang.getHargaJual());
                ps.setInt(7, barang.getStok());
                ps.setInt(8, barang.getStokMinimum());
                ps.setInt(9, barang.isAktif() ? 1 : 0);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void simpanPenjualan(Connection koneksi,
            List<RiwayatPenjualan.Catatan> daftar) throws SQLException {
        String sqlPenjualan = "INSERT OR REPLACE INTO penjualan"
                + "(id,waktu,total,diskon,metode) VALUES(?,?,?,?,?)";
        String sqlHapusItem = "DELETE FROM penjualan_item WHERE id_penjualan=?";
        String sqlItem = "INSERT INTO penjualan_item"
                + "(id_penjualan,kode_barang,nama_barang,jumlah,harga_jual,"
                + "harga_beli) VALUES(?,?,?,?,?,?)";

        try (PreparedStatement ps = koneksi.prepareStatement(sqlPenjualan);
                PreparedStatement hapus = koneksi.prepareStatement(sqlHapusItem);
                PreparedStatement item = koneksi.prepareStatement(sqlItem)) {
            for (RiwayatPenjualan.Catatan catatan : daftar) {
                ps.setString(1, catatan.getIdTransaksi());
                ps.setString(2, WAKTU.format(catatan.getWaktu()));
                ps.setDouble(3, catatan.getTotal());
                ps.setDouble(4, catatan.getDiskon());
                ps.setString(5, catatan.getMetode());
                ps.executeUpdate();

                hapus.setString(1, catatan.getIdTransaksi());
                hapus.executeUpdate();

                for (RiwayatPenjualan.Item detail : catatan.getItems()) {
                    item.setString(1, catatan.getIdTransaksi());
                    item.setString(2, detail.getKodeBarang());
                    item.setString(3, detail.getNamaBarang());
                    item.setInt(4, detail.getJumlah());
                    item.setDouble(5, detail.getHargaJual());
                    item.setDouble(6, detail.getHargaBeli());
                    item.executeUpdate();
                }
            }
        }
    }

    private void simpanRetur(Connection koneksi, List<ReturBarang> daftar)
            throws SQLException {
        String sql = "INSERT OR REPLACE INTO retur"
                + "(id,id_transaksi,kode_barang,nama_barang,jumlah,layak_jual,"
                + "nominal,modal,waktu) VALUES(?,?,?,?,?,?,?,?,?)";

        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            for (ReturBarang retur : daftar) {
                ps.setString(1, retur.getIdRetur());
                ps.setString(2, retur.getIdTransaksi());
                ps.setString(3, retur.getKodeBarang());
                ps.setString(4, retur.getNamaBarang());
                ps.setInt(5, retur.getJumlah());
                ps.setInt(6, retur.isLayakJual() ? 1 : 0);
                ps.setDouble(7, retur.getNominal());
                ps.setDouble(8, retur.getModal());
                ps.setString(9, WAKTU.format(retur.getWaktu()));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void simpanPenerimaan(Connection koneksi,
            List<PenerimaanBarang> daftar) throws SQLException {
        String sql = "INSERT OR REPLACE INTO penerimaan"
                + "(id,kode_barang,nama_barang,jumlah_baik,jumlah_rusak,"
                + "supplier,no_faktur,waktu) VALUES(?,?,?,?,?,?,?,?)";

        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            for (PenerimaanBarang terima : daftar) {
                ps.setString(1, terima.getIdPenerimaan());
                ps.setString(2, terima.getKodeBarang());
                ps.setString(3, terima.getNamaBarang());
                ps.setInt(4, terima.getJumlahBaik());
                ps.setInt(5, terima.getJumlahRusak());
                ps.setString(6, terima.getSupplier());
                ps.setString(7, terima.getNoFaktur());
                ps.setString(8, WAKTU.format(terima.getWaktu()));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void simpanAntrean(Connection koneksi,
            List<AntreanKirim.Item> daftar) throws SQLException {
        String sql = "INSERT OR REPLACE INTO antrean"
                + "(kunci,id_transaksi,total,waktu,status) VALUES(?,?,?,?,?)";

        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            for (AntreanKirim.Item item : daftar) {
                ps.setString(1, item.getKunci());
                ps.setString(2, item.getId());
                ps.setDouble(3, item.getTotal());
                ps.setString(4, item.getWaktu());
                ps.setString(5, item.getStatus());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
