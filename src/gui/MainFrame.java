package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import database.PenyimpananDatabase;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import model.AntreanKirim;
import model.ArsipPenerimaan;
import model.Barang;
import model.Gudang;
import model.Peran;
import model.Pengguna;
import model.ReturService;
import model.RiwayatPenjualan;
import model.Shift;
import model.Transaksi;
import server.LayananServer;

/**
 * Jendela utama aplikasi SinarMart POS dengan hak akses kasir, admin gudang,
 * dan pemilik.
 */
public class MainFrame extends JFrame {

    public static final String LOGIN = "LOGIN";
    public static final String BUKA = "BUKA";
    public static final String KASIR = "KASIR";
    public static final String RIWAYAT = "RIWAYAT";
    public static final String TUTUP = "TUTUP";
    public static final String ADMIN = "ADMIN";
    public static final String LAPORAN = "LAPORAN";
    public static final String RETUR = "RETUR";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    private final AntreanKirim antrean = new AntreanKirim();
    private final LayananServer server = new LayananServer();
    private final Gudang gudang = new Gudang();
    private final RiwayatPenjualan riwayatPenjualan = new RiwayatPenjualan();
    private final ReturService returService = new ReturService();
    private final ArsipPenerimaan arsipPenerimaan = new ArsipPenerimaan();
    private final PenyimpananDatabase database; 

    private final JLabel statusKoneksi = new JLabel();
    private final JLabel infoBawah = new JLabel();
    private final JButton tombolKoneksi = new JButton();
    private final JButton navKasir = new JButton("Kasir");
    private final JButton navRiwayat = new JButton("Riwayat");
    private final JButton navTutup = new JButton("Tutup Kasir");
    private final JButton navBarang = new JButton("Barang");
    private final JButton navLaporan = new JButton("Laporan");
    private final JButton navRetur = new JButton("Retur");
    private final JButton navKeluar = new JButton("Keluar");

    private final LoginPanel loginPanel;
    private final BukaShiftPanel bukaPanel;
    private final KasirPanel kasirPanel;
    private final RiwayatPanel riwayatPanel;
    private final TutupShiftPanel tutupPanel;
    private final AdminPanel adminPanel;
    private final LaporanPanel laporanPanel;
    private final ReturPanel returPanel;

    private Pengguna pengguna;
    private Shift shift;

    public MainFrame() {
        setTitle("SinarMart POS - Kasir Toko Sinar Mart");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setMinimumSize(new Dimension(1060, 680));
        setSize(1180, 760);

        loginPanel = new LoginPanel(this);
        bukaPanel = new BukaShiftPanel(this);
        kasirPanel = new KasirPanel(this, gudang.getDaftar());
        riwayatPanel = new RiwayatPanel(this);
        tutupPanel = new TutupShiftPanel(this);
        adminPanel = new AdminPanel(this, gudang, arsipPenerimaan);
        laporanPanel = new LaporanPanel(this);
        returPanel = new ReturPanel(this);
        database = new PenyimpananDatabase();

        cards.add(loginPanel, LOGIN);
        cards.add(bukaPanel, BUKA);
        cards.add(kasirPanel, KASIR);
        cards.add(riwayatPanel, RIWAYAT);
        cards.add(tutupPanel, TUTUP);
        cards.add(adminPanel, ADMIN);
        cards.add(laporanPanel, LAPORAN);
        cards.add(returPanel, RETUR);

        add(buatHeader(), BorderLayout.NORTH);
        add(cards, BorderLayout.CENTER);
        add(buatStatusBawah(), BorderLayout.SOUTH);

        tampilkan(LOGIN);
        perbaruiHeader();
        simpanDatabase();
        setLocationRelativeTo(null);
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setBackground(new Color(30, 41, 59));
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new javax.swing.BoxLayout(judul, javax.swing.BoxLayout.Y_AXIS));

        JLabel nama = new JLabel("SinarMart POS");
        nama.setFont(new Font("Segoe UI", Font.BOLD, 19));
        nama.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Kasir Toko Sinar Mart");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(180, 190, 205));
        judul.add(nama);
        judul.add(sub);
        header.add(judul, BorderLayout.WEST);

        JPanel navigasi = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        navigasi.setOpaque(false);
        siapkanTombolNav(navKasir, KASIR);
        siapkanTombolNav(navRiwayat, RIWAYAT);
        siapkanTombolNav(navTutup, TUTUP);
        siapkanTombolNav(navBarang, ADMIN);
        siapkanTombolNav(navLaporan, LAPORAN);
        siapkanTombolNav(navRetur, RETUR);
        siapkanTombolNav(navKeluar, null);
        navKeluar.addActionListener(e -> logout());

        navigasi.add(navKasir);
        navigasi.add(navRiwayat);
        navigasi.add(navTutup);
        navigasi.add(navBarang);
        navigasi.add(navLaporan);
        navigasi.add(navRetur);
        navigasi.add(navKeluar);
        header.add(navigasi, BorderLayout.CENTER);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        kanan.setOpaque(false);

        statusKoneksi.setOpaque(true);
        statusKoneksi.setForeground(Color.WHITE);
        statusKoneksi.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusKoneksi.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        statusKoneksi.setHorizontalAlignment(SwingConstants.CENTER);

        tombolKoneksi.setFocusPainted(false);
        tombolKoneksi.addActionListener(e -> toggleKoneksi());

        kanan.add(statusKoneksi);
        kanan.add(tombolKoneksi);
        header.add(kanan, BorderLayout.EAST);

        return header;
    }

    private void siapkanTombolNav(JButton tombol, String kartu) {
        tombol.setFocusPainted(false);
        tombol.setBackground(new Color(51, 65, 85));
        tombol.setForeground(Color.WHITE);
        tombol.setMargin(new java.awt.Insets(4, 8, 4, 8));

        if (kartu == null) {
            return;
        }

        tombol.addActionListener(e -> {
            if ((KASIR.equals(kartu) || TUTUP.equals(kartu)) && shift == null) {
                if (pengguna != null && pengguna.isPemilik() && KASIR.equals(kartu)) {
                    bukaPanel.reset();
                    tampilkan(BUKA);
                    return;
                }
                JOptionPane.showMessageDialog(this,
                        "Buka shift terlebih dahulu sebagai kasir.",
                        "Shift belum aktif",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            tampilkan(kartu);
        });
    }

    private JPanel buatStatusBawah() {
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(Color.WHITE);
        bawah.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        infoBawah.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoBawah.setForeground(new Color(80, 86, 95));
        bawah.add(infoBawah, BorderLayout.WEST);

        JLabel versi = new JLabel("SinarMart POS 1.1");
        versi.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        versi.setForeground(new Color(130, 136, 145));
        bawah.add(versi, BorderLayout.EAST);
        return bawah;
    }

    public void login(String nama, Peran peran) {
        try {
            pengguna = new Pengguna(nama, peran);
            shift = null;
            perbaruiHeader();

            if (peran == Peran.KASIR) {
                bukaPanel.reset();
                tampilkan(BUKA);
            } else if (peran == Peran.ADMIN_GUDANG) {
                adminPanel.refresh();
                tampilkan(ADMIN);
            } else {
                laporanPanel.refresh();
                tampilkan(LAPORAN);
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Login gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        if (pengguna == null) {
            return;
        }

        if (shift != null && !shift.isTerkunci()) {
            JOptionPane.showMessageDialog(this,
                    "Tutup shift terlebih dahulu sebelum keluar.",
                    "Shift masih terbuka",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        shift = null;
        pengguna = null;
        loginPanel.reset();
        tampilkan(LOGIN);
        perbaruiHeader();
    }

    public void bukaShift(String namaKasir, double modalAwal) {
        if (pengguna == null
                || (!pengguna.isKasir() && !pengguna.isPemilik())) {
            JOptionPane.showMessageDialog(this,
                    "Hanya kasir atau pemilik yang dapat membuka shift.",
                    "Akses ditolak",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            shift = Shift.buka(namaKasir, modalAwal);
            kasirPanel.setShift(shift);
            tutupPanel.setShift(shift);
            riwayatPanel.refresh();
            perbaruiHeader();
            tampilkan(KASIR);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Shift gagal dibuka",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void transaksiSelesai(Transaksi transaksi) {
        if (transaksi != null && transaksi.isLunas()) {
            riwayatPenjualan.tambah(transaksi);
            gudang.simpan();
        }

        if (server.isOnline()) {
            antrean.kirimSemua(server);
        }

        dataBerubah();
    }

    /**
     * Dipanggil setelah master barang, stok, retur, atau transaksi berubah.
     */
    public void dataBerubah() {
        gudang.simpan();
        kasirPanel.refreshBarang();
        adminPanel.refresh();
        laporanPanel.refresh();
        returPanel.refresh();
        riwayatPanel.refresh();
        perbaruiHeader();
        simpanDatabase();
    }

    private void simpanDatabase() {
        if (database != null && database.isAktif()) {
            database.simpanSemua(gudang, riwayatPenjualan,
                    returService, arsipPenerimaan, antrean);
        }
    }

    public void kirimUlang() {
        if (!server.isOnline()) {
            JOptionPane.showMessageDialog(this,
                    "Koneksi sedang terputus. Sambungkan koneksi terlebih dahulu.",
                    "Masih offline",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int menungguSebelum = antrean.jumlahMenunggu();
        if (menungguSebelum == 0) {
            JOptionPane.showMessageDialog(this,
                    "Tidak ada transaksi yang menunggu dikirim.",
                    "Antrean kosong",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int berhasil = antrean.kirimSemua(server);
        riwayatPanel.refresh();
        perbaruiHeader();

        JOptionPane.showMessageDialog(this,
                berhasil + " transaksi berhasil dikirim.\n"
                + "Duplikat dengan kunci yang sama otomatis diabaikan server.",
                "Kirim ulang selesai",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void toggleKoneksi() {
        server.setOnline(!server.isOnline());

        if (server.isOnline()) {
            int berhasil = antrean.kirimSemua(server);
            riwayatPanel.refresh();
            perbaruiHeader();

            if (berhasil > 0) {
                JOptionPane.showMessageDialog(this,
                        "Koneksi tersambung. " + berhasil
                        + " transaksi dalam antrean berhasil dikirim.",
                        "Online",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            perbaruiHeader();
            riwayatPanel.refresh();
            JOptionPane.showMessageDialog(this,
                    "Koneksi diputus. Transaksi berikutnya akan disimpan lokal "
                    + "dan masuk antrean sampai koneksi tersambung kembali.",
                    "Mode offline",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public void shiftDitutup() {
        perbaruiHeader();
        riwayatPanel.refresh();
    }

    public void shiftBaru() {
        shift = null;
        bukaPanel.reset();
        tampilkan(BUKA);
        perbaruiHeader();
    }

    private void perbaruiHeader() {
        boolean online = server.isOnline();
        boolean login = pengguna != null;
        boolean kasir = login && pengguna.isKasir();
        boolean admin = login && pengguna.isAdmin();
        boolean pemilik = login && pengguna.isPemilik();

        statusKoneksi.setText(online ? "ONLINE" : "OFFLINE");
        statusKoneksi.setBackground(online
                ? new Color(46, 125, 50)
                : new Color(198, 40, 40));
        tombolKoneksi.setText(online ? "Putuskan Koneksi" : "Sambungkan Koneksi");

        navKasir.setVisible(kasir || pemilik);
        navTutup.setVisible(kasir || pemilik);
        navRiwayat.setVisible(kasir || pemilik);
        navBarang.setVisible(admin || pemilik);
        navLaporan.setVisible(pemilik);
        navRetur.setVisible(pemilik);
        navKeluar.setVisible(login);

        boolean shiftAktif = shift != null && !shift.isTerkunci();
        navKasir.setEnabled(shiftAktif || (pemilik && shift == null));
        navTutup.setEnabled(shift != null);

        String info;
        if (pengguna == null) {
            info = "Silakan login untuk memulai";
        } else {
            info = "Pengguna: " + pengguna.getNama()
                    + " (" + pengguna.getPeran().getLabel() + ")";

            if (shift != null) {
                info += "   |   Shift kasir: " + shift.getIdKasir()
                        + " (" + shift.getWaktuBukaTeks() + ")"
                        + (shift.isTerkunci() ? " TERKUNCI" : "");
            }

            info += "   |   Antrean: " + antrean.jumlahMenunggu()
                    + "   |   Stok menipis: " + gudang.getStokMenipis().size();
        }
        infoBawah.setText(info);
    }

    private void tampilkan(String kartu) {
        switch (kartu) {
            case RIWAYAT:
                riwayatPanel.refresh();
                break;
            case TUTUP:
                tutupPanel.refresh();
                break;
            case ADMIN:
                adminPanel.refresh();
                break;
            case LAPORAN:
                laporanPanel.refresh();
                break;
            case RETUR:
                returPanel.refresh();
                break;
            case KASIR:
                kasirPanel.refreshBarang();
                break;
            default:
                break;
        }
        cardLayout.show(cards, kartu);
    }

    public AntreanKirim getAntrean() {
        return antrean;
    }

    public LayananServer getServer() {
        return server;
    }

    public Shift getShift() {
        return shift;
    }

    public Gudang getGudang() {
        return gudang;
    }

    public RiwayatPenjualan getRiwayatPenjualan() {
        return riwayatPenjualan;
    }

    public ReturService getReturService() {
        return returService;
    }

    public ArsipPenerimaan getArsipPenerimaan() {
        return arsipPenerimaan;
    }

    public List<Barang> getDaftarBarang() {
        return gudang.getDaftar();
    }

    public boolean isPemilik() {
        return pengguna != null && pengguna.isPemilik();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
