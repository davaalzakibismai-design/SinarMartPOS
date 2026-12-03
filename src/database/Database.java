package database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Koneksi database SQLite untuk SinarMart POS.
 * Database disimpan sebagai satu berkas: data/sinarmart.db.
 */
public final class Database {

    private static final Path DEFAULT_FILE = Path.of("data", "sinarmart.db");
    private static Database instance;

    private final String url;

    public static synchronized Database getInstance() {
        if (instance == null) {
            instance = new Database(DEFAULT_FILE);
        }
        return instance;
    }

    public Database(Path file) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
        } catch (IOException ex) {
            throw new RuntimeException("Gagal membuat folder database: " + ex.getMessage(), ex);
        }

        this.url = "jdbc:sqlite:" + file.toAbsolutePath();
        inisialisasi();
    }

    public Connection getConnection() {
        try {
            Connection koneksi = DriverManager.getConnection(url);
            try (Statement s = koneksi.createStatement()) {
                s.execute("PRAGMA foreign_keys = ON");
            }
            return koneksi;
        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Gagal terhubung ke database SQLite.\n"
                    + "Pastikan lib/sqlite-jdbc-3.50.3.0.jar ada di classpath.\n"
                    + ex.getMessage(), ex);
        }
    }

    public String getUrl() {
        return url;
    }

    private void inisialisasi() {
        String[] tabel = {
            "CREATE TABLE IF NOT EXISTS barang ("
            + "kode TEXT PRIMARY KEY,"
            + "nama TEXT NOT NULL,"
            + "kategori TEXT,"
            + "satuan TEXT,"
            + "harga_beli REAL NOT NULL,"
            + "harga_jual REAL NOT NULL,"
            + "stok INTEGER NOT NULL,"
            + "stok_minimum INTEGER NOT NULL,"
            + "aktif INTEGER NOT NULL DEFAULT 1)",

            "CREATE TABLE IF NOT EXISTS penjualan ("
            + "id TEXT PRIMARY KEY,"
            + "waktu TEXT NOT NULL,"
            + "total REAL NOT NULL,"
            + "diskon REAL NOT NULL,"
            + "metode TEXT)",

            "CREATE TABLE IF NOT EXISTS penjualan_item ("
            + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + "id_penjualan TEXT NOT NULL,"
            + "kode_barang TEXT NOT NULL,"
            + "nama_barang TEXT NOT NULL,"
            + "jumlah INTEGER NOT NULL,"
            + "harga_jual REAL NOT NULL,"
            + "harga_beli REAL NOT NULL,"
            + "FOREIGN KEY (id_penjualan) REFERENCES penjualan(id) ON DELETE CASCADE)",

            "CREATE TABLE IF NOT EXISTS retur ("
            + "id TEXT PRIMARY KEY,"
            + "id_transaksi TEXT NOT NULL,"
            + "kode_barang TEXT NOT NULL,"
            + "nama_barang TEXT NOT NULL,"
            + "jumlah INTEGER NOT NULL,"
            + "layak_jual INTEGER NOT NULL,"
            + "nominal REAL NOT NULL,"
            + "modal REAL NOT NULL,"
            + "waktu TEXT NOT NULL)",

            "CREATE TABLE IF NOT EXISTS penerimaan ("
            + "id TEXT PRIMARY KEY,"
            + "kode_barang TEXT NOT NULL,"
            + "nama_barang TEXT NOT NULL,"
            + "jumlah_baik INTEGER NOT NULL,"
            + "jumlah_rusak INTEGER NOT NULL,"
            + "supplier TEXT,"
            + "no_faktur TEXT,"
            + "waktu TEXT NOT NULL)",

            "CREATE TABLE IF NOT EXISTS antrean ("
            + "kunci TEXT PRIMARY KEY,"
            + "id_transaksi TEXT NOT NULL,"
            + "total REAL NOT NULL,"
            + "waktu TEXT NOT NULL,"
            + "status TEXT NOT NULL)",

            "CREATE TABLE IF NOT EXISTS server_kunci ("
            + "kunci TEXT PRIMARY KEY)",

            "CREATE TABLE IF NOT EXISTS nomor_transaksi ("
            + "tanggal TEXT PRIMARY KEY,"
            + "urutan INTEGER NOT NULL)",

            "CREATE INDEX IF NOT EXISTS idx_penjualan_item "
            + "ON penjualan_item(id_penjualan)",

            "CREATE INDEX IF NOT EXISTS idx_retur_transaksi "
            + "ON retur(id_transaksi)"
        };

        try (Connection koneksi = getConnection();
                Statement s = koneksi.createStatement()) {
            for (String sql : tabel) {
                s.execute(sql);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Gagal menyiapkan tabel database: "
                    + ex.getMessage(), ex);
        }
    }
}
