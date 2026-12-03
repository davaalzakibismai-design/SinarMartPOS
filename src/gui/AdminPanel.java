package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.ArsipPenerimaan;
import model.Barang;
import model.Gudang;
import model.PenerimaanBarang;

/**
 * Modul admin gudang: master barang, penerimaan barang dari pemasok, dan
 * peringatan stok menipis.
 */
public class AdminPanel extends JPanel {

    private static final DateTimeFormatter FORMAT_WAKTU
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final MainFrame frame;
    private final Gudang gudang;
    private final ArsipPenerimaan arsipPenerimaan;

    private final DefaultTableModel modelBarang;
    private final JTable tabelBarang;
    private final DefaultTableModel modelPenerimaan;
    private final DefaultTableModel modelMenipis;
    private final JComboBox<Barang> comboBarang = new JComboBox<>();

    private final JTextField jumlahDiterima = new JTextField(10);
    private final JTextField jumlahRusak = new JTextField(10);
    private final JTextField supplier = new JTextField(16);
    private final JTextField noFaktur = new JTextField(16);

    public AdminPanel(MainFrame frame, Gudang gudang,
            ArsipPenerimaan arsipPenerimaan) {
        this.frame = frame;
        this.gudang = gudang;
        this.arsipPenerimaan = arsipPenerimaan;

        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTabbedPane tab = new JTabbedPane();
        tab.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        modelBarang = modelBaru(
                new Object[]{"Kode", "Nama", "Kategori", "Satuan",
                    "Harga Beli", "Harga Jual", "Stok", "Min", "Status"});
        tabelBarang = tabelBaru(modelBarang);
        tab.addTab("Data Barang", buatTabBarang());

        modelPenerimaan = modelBaru(
                new Object[]{"Waktu", "ID", "Kode", "Barang",
                    "Baik", "Rusak", "Pemasok", "Faktur"});
        tab.addTab("Barang Masuk", buatTabPenerimaan());

        modelMenipis = modelBaru(
                new Object[]{"Kode", "Nama", "Stok", "Stok Minimum", "Satuan"});
        tab.addTab("Stok Menipis", buatTabMenipis());

        add(tab, BorderLayout.CENTER);
        refresh();
    }

    private DefaultTableModel modelBaru(Object[] kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable tabelBaru(DefaultTableModel model) {
        JTable tabel = new JTable(model);
        tabel.setRowHeight(26);
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabel.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabel.setGridColor(new Color(230, 232, 236));
        tabel.setSelectionBackground(new Color(210, 230, 250));
        tabel.setSelectionForeground(Color.BLACK);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return tabel;
    }

    private JPanel buatTabBarang() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JScrollPane scroll = new JScrollPane(tabelBarang);
        scroll.setBorder(BorderFactory.createTitledBorder(
                "Master barang (harga jual tidak boleh di bawah harga beli)"));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tombol.setOpaque(false);

        JButton tambah = new JButton("Tambah Barang");
        tambah.addActionListener(e -> {
            if (BarangDialog.tampilkan(frame, gudang, null, frame.isPemilik())) {
                frame.dataBerubah();
            }
        });

        JButton ubah = new JButton("Ubah");
        ubah.addActionListener(e -> {
            Barang barang = barangTerpilih();
            if (barang == null) {
                peringatan("Pilih barang terlebih dahulu.");
                return;
            }
            if (BarangDialog.tampilkan(frame, gudang, barang, frame.isPemilik())) {
                frame.dataBerubah();
            }
        });

        JButton aktif = new JButton("Aktif / Nonaktif");
        aktif.addActionListener(e -> {
            Barang barang = barangTerpilih();
            if (barang == null) {
                peringatan("Pilih barang terlebih dahulu.");
                return;
            }
            barang.setAktif(!barang.isAktif());
            gudang.simpan();
            frame.dataBerubah();
        });

        JButton segarkan = new JButton("Segarkan");
        segarkan.addActionListener(e -> refresh());

        tombol.add(tambah);
        tombol.add(ubah);
        tombol.add(aktif);
        tombol.add(segarkan);
        panel.add(tombol, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatTabPenerimaan() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 220, 226)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        gbc.gridx = 0;
        form.add(new JLabel("Barang"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        form.add(comboBarang, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        form.add(new JLabel("Jumlah diterima"), gbc);
        gbc.gridx = 1;
        form.add(jumlahDiterima, gbc);
        gbc.gridx = 2;
        form.add(new JLabel("Jumlah rusak"), gbc);
        gbc.gridx = 3;
        form.add(jumlahRusak, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        form.add(new JLabel("Pemasok"), gbc);
        gbc.gridx = 1;
        form.add(supplier, gbc);
        gbc.gridx = 2;
        form.add(new JLabel("No. faktur"), gbc);
        gbc.gridx = 3;
        form.add(noFaktur, gbc);

        gbc.gridy++;
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        JButton catat = new JButton("Catat Barang Masuk");
        catat.setBackground(new Color(25, 118, 210));
        catat.setForeground(Color.WHITE);
        catat.setFocusPainted(false);
        catat.addActionListener(e -> catatPenerimaan());
        form.add(catat, gbc);

        JLabel info = new JLabel(
                "Stok bertambah hanya dari barang baik. Barang rusak dicatat terpisah.");
        info.setForeground(new Color(100, 106, 115));
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        form.add(info, gbc);

        panel.add(form, BorderLayout.NORTH);

        JTable tabel = tabelBaru(modelPenerimaan);
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createTitledBorder("Riwayat penerimaan"));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatTabMenipis() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTable tabel = tabelBaru(modelMenipis);
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createTitledBorder(
                "Barang dengan stok di bawah/sama dengan batas minimum"));
        panel.add(scroll, BorderLayout.CENTER);

        JButton segarkan = new JButton("Segarkan");
        segarkan.addActionListener(e -> refresh());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bawah.setOpaque(false);
        bawah.add(segarkan);
        panel.add(bawah, BorderLayout.SOUTH);
        return panel;
    }

    public void refresh() {
        Barang terpilih = (Barang) comboBarang.getSelectedItem();

        modelBarang.setRowCount(0);
        for (Barang b : gudang.getDaftar()) {
            modelBarang.addRow(new Object[]{
                b.getKodeBarang(),
                b.getNamaBarang(),
                b.getKategori(),
                b.getSatuan(),
                FormatUang.rupiah(b.getHargaBeli()),
                FormatUang.rupiah(b.getHargaJual()),
                b.getStok(),
                b.getStokMinimum(),
                b.isAktif() ? "Aktif" : "Nonaktif"
            });
        }

        modelMenipis.setRowCount(0);
        for (Barang b : gudang.getStokMenipis()) {
            modelMenipis.addRow(new Object[]{
                b.getKodeBarang(),
                b.getNamaBarang(),
                b.getStok(),
                b.getStokMinimum(),
                b.getSatuan()
            });
        }

        modelPenerimaan.setRowCount(0);
        for (PenerimaanBarang p : arsipPenerimaan.getDaftar()) {
            modelPenerimaan.addRow(new Object[]{
                p.getWaktu().format(FORMAT_WAKTU),
                p.getIdPenerimaan(),
                p.getKodeBarang(),
                p.getNamaBarang(),
                p.getJumlahBaik(),
                p.getJumlahRusak(),
                p.getSupplier(),
                p.getNoFaktur()
            });
        }

        comboBarang.removeAllItems();
        for (Barang b : gudang.getDaftar()) {
            comboBarang.addItem(b);
        }
        if (terpilih != null) {
            for (int i = 0; i < comboBarang.getItemCount(); i++) {
                Barang b = comboBarang.getItemAt(i);
                if (b.getKodeBarang().equalsIgnoreCase(terpilih.getKodeBarang())) {
                    comboBarang.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private Barang barangTerpilih() {
        int baris = tabelBarang.getSelectedRow();
        if (baris < 0) {
            return null;
        }
        return gudang.getDaftar().get(baris);
    }

    private void catatPenerimaan() {
        Barang barang = (Barang) comboBarang.getSelectedItem();
        if (barang == null) {
            peringatan("Pilih barang yang diterima.");
            return;
        }

        try {
            int total = Integer.parseInt(jumlahDiterima.getText().trim());
            int rusak = jumlahRusak.getText().trim().isEmpty()
                    ? 0 : Integer.parseInt(jumlahRusak.getText().trim());

            PenerimaanBarang p = arsipPenerimaan.catat(
                    barang, total, rusak,
                    supplier.getText(), noFaktur.getText(), gudang
            );

            jumlahDiterima.setText("");
            jumlahRusak.setText("");
            noFaktur.setText("");

            frame.dataBerubah();
            refresh();

            JOptionPane.showMessageDialog(this,
                    "Barang masuk dicatat.\n"
                    + "Baik: " + p.getJumlahBaik()
                    + ", rusak: " + p.getJumlahRusak()
                    + "\nStok " + barang.getNamaBarang()
                    + " sekarang: " + barang.getStok(),
                    "Penerimaan berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            peringatan("Jumlah diterima dan rusak harus berupa angka bulat.");
        } catch (RuntimeException ex) {
            peringatan(ex.getMessage());
        }
    }

    private void peringatan(String teks) {
        JOptionPane.showMessageDialog(this, teks,
                "Perhatian", JOptionPane.WARNING_MESSAGE);
    }
}
