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
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.ReturBarang;
import model.RiwayatPenjualan;

/**
 * Layar retur barang. Hanya dapat diakses pemilik. Retur maksimal 2 hari,
 * jumlah dibatasi sisa pembelian, dan stok hanya kembali bila layak jual.
 */
public class ReturPanel extends JPanel {

    private static final DateTimeFormatter FORMAT_WAKTU
            = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final MainFrame frame;

    private final JComboBox<RiwayatPenjualan.Catatan> comboTransaksi
            = new JComboBox<>();
    private final JLabel infoBatas = new JLabel("Pilih transaksi");
    private final DefaultTableModel modelItems;
    private final JTable tabelItems;
    private final DefaultTableModel modelRetur;
    private final JTextField jumlah = new JTextField(6);
    private final JComboBox<String> kondisi
            = new JComboBox<>(new String[]{"Layak jual (stok kembali)",
                "Rusak (dicatat kerugian)"});

    public ReturPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 8));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel atas = new JPanel(new GridBagLayout());
        atas.setBackground(Color.WHITE);
        atas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 220, 226)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        gbc.gridx = 0;
        atas.add(new JLabel("Transaksi"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        atas.add(comboTransaksi, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        gbc.gridx = 0;
        atas.add(new JLabel("Jumlah retur"), gbc);
        gbc.gridx = 1;
        atas.add(jumlah, gbc);
        gbc.gridx = 2;
        atas.add(new JLabel("Kondisi"), gbc);
        gbc.gridx = 3;
        atas.add(kondisi, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 4;
        infoBatas.setForeground(new Color(100, 106, 115));
        atas.add(infoBatas, gbc);

        gbc.gridy++;
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        JButton proses = new JButton("Proses Retur (persetujuan pemilik)");
        proses.setBackground(new Color(198, 40, 40));
        proses.setForeground(Color.WHITE);
        proses.setFocusPainted(false);
        proses.addActionListener(e -> prosesRetur());
        atas.add(proses, gbc);

        add(atas, BorderLayout.NORTH);

        modelItems = new DefaultTableModel(
                new Object[]{"Kode", "Nama Barang", "Jumlah Beli",
                    "Sudah Retur", "Sisa", "Harga"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelItems = tabelBaru(modelItems);
        JScrollPane scrollItems = new JScrollPane(tabelItems);
        scrollItems.setBorder(BorderFactory.createTitledBorder(
                "Barang pada transaksi terpilih"));

        modelRetur = new DefaultTableModel(
                new Object[]{"Waktu", "ID Retur", "ID Transaksi",
                    "Barang", "Jumlah", "Nominal", "Kondisi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabelRetur = tabelBaru(modelRetur);
        JScrollPane scrollRetur = new JScrollPane(tabelRetur);
        scrollRetur.setBorder(BorderFactory.createTitledBorder("Riwayat retur"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                scrollItems, scrollRetur);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        comboTransaksi.addActionListener(e -> refreshItems());
        tabelItems.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabelItems.getSelectedRow() >= 0) {
                jumlah.setText("1");
            }
        });

        refresh();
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

    public void refresh() {
        RiwayatPenjualan.Catatan terpilih
                = (RiwayatPenjualan.Catatan) comboTransaksi.getSelectedItem();
        String idTerpilih = terpilih == null ? null : terpilih.getIdTransaksi();

        comboTransaksi.removeAllItems();
        for (RiwayatPenjualan.Catatan catatan
                : frame.getRiwayatPenjualan().getDaftar()) {
            comboTransaksi.addItem(catatan);
        }

        if (idTerpilih != null) {
            for (int i = 0; i < comboTransaksi.getItemCount(); i++) {
                if (comboTransaksi.getItemAt(i).getIdTransaksi().equals(idTerpilih)) {
                    comboTransaksi.setSelectedIndex(i);
                    break;
                }
            }
        }

        modelRetur.setRowCount(0);
        for (ReturBarang r : frame.getReturService().getDaftar()) {
            modelRetur.addRow(new Object[]{
                r.getWaktu().format(FORMAT_WAKTU),
                r.getIdRetur(),
                r.getIdTransaksi(),
                r.getNamaBarang(),
                r.getJumlah(),
                FormatUang.rupiah(r.getNominal()),
                r.getKondisi()
            });
        }

        refreshItems();
    }

    private void refreshItems() {
        modelItems.setRowCount(0);
        RiwayatPenjualan.Catatan catatan
                = (RiwayatPenjualan.Catatan) comboTransaksi.getSelectedItem();

        if (catatan == null) {
            infoBatas.setText("Belum ada transaksi tersimpan.");
            return;
        }

        infoBatas.setText("Batas retur: "
                + catatan.getWaktu().plusDays(2).format(FORMAT_WAKTU)
                + "   |   Total transaksi: " + FormatUang.rupiah(catatan.getTotal()));

        for (RiwayatPenjualan.Item item : catatan.getItems()) {
            int sudah = frame.getReturService().jumlahSudahRetur(
                    catatan.getIdTransaksi(), item.getKodeBarang());
            modelItems.addRow(new Object[]{
                item.getKodeBarang(),
                item.getNamaBarang(),
                item.getJumlah(),
                sudah,
                item.getJumlah() - sudah,
                FormatUang.rupiah(item.getHargaJual())
            });
        }
    }

    private void prosesRetur() {
        RiwayatPenjualan.Catatan catatan
                = (RiwayatPenjualan.Catatan) comboTransaksi.getSelectedItem();
        int baris = tabelItems.getSelectedRow();

        if (catatan == null || baris < 0) {
            JOptionPane.showMessageDialog(this,
                    "Pilih transaksi dan barang yang akan diretur.",
                    "Belum ada pilihan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int jumlahRetur = Integer.parseInt(jumlah.getText().trim());
            RiwayatPenjualan.Item item = catatan.getItems().get(baris);

            ReturBarang retur = frame.getReturService().proses(
                    catatan, item, jumlahRetur,
                    kondisi.getSelectedIndex() == 0,
                    frame.getGudang()
            );

            frame.dataBerubah();
            refresh();

            JOptionPane.showMessageDialog(this,
                    "Retur berhasil dicatat.\n"
                    + "ID retur: " + retur.getIdRetur() + "\n"
                    + "Nominal dikembalikan: " + FormatUang.rupiah(retur.getNominal()) + "\n"
                    + "Kondisi: " + retur.getKondisi(),
                    "Retur berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Jumlah retur harus berupa angka bulat.",
                    "Format salah",
                    JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Retur ditolak",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
