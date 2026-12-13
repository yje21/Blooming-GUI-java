import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Sistem Toko Bunga (Florist) - Latihan GUI Java Swing
 *
 * 1. Top-level container    : JFrame
 * 2. Intermediate container : JPanel, JScrollPane
 * 3. Atomic component       : JLabel, JComboBox, JSpinner, JTextField, JCheckBox, JButton, JTable
 * 4. Layout                 : BorderLayout, GridLayout, FlowLayout
 * 5. Event listener         : ActionListener (interface), KeyAdapter dan WindowAdapter (adapter class)
 */
public class TokoBunga extends JFrame {

    private static final String[] NAMA = {
            "Mawar Merah", "Mawar Putih", "Tulip", "Lily", "Bunga Matahari", "Anggrek", "Baby's Breath"
    };
    private static final int[] HARGA = {15000, 14000, 20000, 18000, 12000, 35000, 8000};   // per tangkai
    private static final int BIAYA_KARTU = 5000;

    private final JComboBox<String> cbBunga = new JComboBox<>(NAMA);
    private final JLabel lblHarga = new JLabel();
    private final JSpinner spJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final JTextField tfPembeli = new JTextField();
    private final JCheckBox ckKartu = new JCheckBox("Kartu ucapan (+" + rp(BIAYA_KARTU) + ")");
    private final JTextField tfPesan = new JTextField();
    private final JLabel lblTotal = new JLabel("TOTAL: Rp0", SwingConstants.LEFT);

    private final DefaultTableModel tabel = new DefaultTableModel(
            new String[]{"Bunga", "Harga", "Jumlah", "Subtotal"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tbl = new JTable(tabel);

    public TokoBunga() {
        super("Blooming");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));                          // Layout 1: BorderLayout

        add(buatJudul(), BorderLayout.NORTH);
        add(buatPanelForm(), BorderLayout.WEST);
        add(buatPanelKeranjang(), BorderLayout.CENTER);
        add(buatPanelBawah(), BorderLayout.SOUTH);

        pasangEvent();
        perbaruiHarga();

        setSize(820, 480);
        setMinimumSize(new Dimension(720, 420));
        setLocationRelativeTo(null);
    }

    // ====== Pembuatan tampilan ======
    private JLabel buatJudul() {
        JLabel judul = new JLabel("Blooming", SwingConstants.CENTER);
        judul.setFont(new Font("SansSerif", Font.BOLD, 24));
        judul.setForeground(Color.WHITE);
        judul.setOpaque(true);
        judul.setBackground(new Color(41, 128, 185));
        judul.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        return judul;
    }

    private JPanel buatPanelForm() {
        JPanel form = new JPanel(new GridLayout(6, 2, 6, 10));        // Layout 2: GridLayout
        form.add(new JLabel("Pilih bunga:"));
        form.add(cbBunga);
        form.add(new JLabel("Harga:"));
        form.add(lblHarga);
        form.add(new JLabel("Jumlah (tangkai):"));
        form.add(spJumlah);
        form.add(new JLabel("Nama pembeli:"));
        form.add(tfPembeli);
        form.add(ckKartu);
        form.add(new JLabel());
        form.add(new JLabel("Pesan kartu:"));
        form.add(tfPesan);
        tfPesan.setEnabled(false);

        JButton btnTambah = new JButton("Tambah ke Keranjang");
        btnTambah.addActionListener(e -> tambahItem());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER));
        tombol.add(btnTambah);

        JPanel luar = new JPanel(new BorderLayout(0, 10));
        luar.setBorder(BorderFactory.createTitledBorder("Pesanan"));
        luar.add(form, BorderLayout.NORTH);
        luar.add(tombol, BorderLayout.CENTER);
        luar.setPreferredSize(new Dimension(330, 0));
        return luar;
    }

    private JScrollPane buatPanelKeranjang() {
        tbl.setRowHeight(26);
        tbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        DefaultTableCellRenderer rupiah = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(rp((Integer) value));
                setHorizontalAlignment(RIGHT);
            }
        };
        tbl.getColumnModel().getColumn(1).setCellRenderer(rupiah);
        tbl.getColumnModel().getColumn(3).setCellRenderer(rupiah);

        JScrollPane sp = new JScrollPane(tbl);
        sp.setBorder(BorderFactory.createTitledBorder("Keranjang"));
        return sp;
    }

    private JPanel buatPanelBawah() {
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTotal.setForeground(new Color(41, 128, 185));
        lblTotal.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));

        JButton btnHapus = new JButton("Hapus Item");
        JButton btnCheckout = new JButton("Checkout");
        btnHapus.addActionListener(e -> hapusItem());
        btnCheckout.addActionListener(e -> checkout());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));   // Layout 3: FlowLayout
        tombol.add(btnHapus);
        tombol.add(btnCheckout);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(lblTotal, BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.EAST);
        return bawah;
    }

    // ====== Event ======
    private void pasangEvent() {
        // ActionListener: ganti bunga -> perbarui harga
        cbBunga.addActionListener(e -> perbaruiHarga());

        // ActionListener: centang kartu ucapan -> aktifkan kolom pesan, hitung ulang total
        ckKartu.addActionListener(e -> {
            tfPesan.setEnabled(ckKartu.isSelected());
            hitungTotal();
        });

        // KeyAdapter: tekan Delete di tabel untuk menghapus item
        tbl.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                    hapusItem();
                }
            }
        });

        // WindowAdapter: konfirmasi keluar
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (JOptionPane.showConfirmDialog(TokoBunga.this, "Yakin ingin keluar?",
                        "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    dispose();
                    System.exit(0);
                }
            }
        });
    }

    // ====== Logika ======
    private void perbaruiHarga() {
        lblHarga.setText(rp(HARGA[cbBunga.getSelectedIndex()]) + " / tangkai");
    }

    private void tambahItem() {
        int idx = cbBunga.getSelectedIndex();
        int jumlah = (Integer) spJumlah.getValue();

        // Jika bunga sudah ada di keranjang, tambahkan jumlahnya
        for (int r = 0; r < tabel.getRowCount(); r++) {
            if (tabel.getValueAt(r, 0).equals(NAMA[idx])) {
                int baru = (Integer) tabel.getValueAt(r, 2) + jumlah;
                tabel.setValueAt(baru, r, 2);
                tabel.setValueAt(baru * HARGA[idx], r, 3);
                hitungTotal();
                return;
            }
        }
        tabel.addRow(new Object[]{NAMA[idx], HARGA[idx], jumlah, HARGA[idx] * jumlah});
        hitungTotal();
    }

    private void hapusItem() {
        int row = tbl.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih item di keranjang terlebih dahulu.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        tabel.removeRow(row);
        hitungTotal();
    }

    private int subtotal() {
        int total = 0;
        for (int r = 0; r < tabel.getRowCount(); r++) {
            total += (Integer) tabel.getValueAt(r, 3);
        }
        return total;
    }

    private int biayaKartu() {
        return ckKartu.isSelected() ? BIAYA_KARTU : 0;
    }

    private void hitungTotal() {
        lblTotal.setText("TOTAL: " + rp(subtotal() + biayaKartu()));
    }

    private void checkout() {
        String pembeli = tfPembeli.getText().trim();
        if (tabel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (pembeli.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama pembeli belum diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ckKartu.isSelected() && tfPesan.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pesan kartu ucapan belum diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("============== BLOOMING ==============\n");
        sb.append("Tanggal : ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))).append('\n');
        sb.append("Pembeli : ").append(pembeli).append("\n");
        sb.append("--------------------------------------\n");
        for (int r = 0; r < tabel.getRowCount(); r++) {
            sb.append(String.format("%-15s %3d x %-9s%n",
                    tabel.getValueAt(r, 0), tabel.getValueAt(r, 2), rp((Integer) tabel.getValueAt(r, 1))));
            sb.append(String.format("%30s%n", rp((Integer) tabel.getValueAt(r, 3))));
        }
        sb.append("--------------------------------------\n");
        sb.append(String.format("%-20s %15s%n", "Subtotal", rp(subtotal())));
        if (ckKartu.isSelected()) {
            sb.append(String.format("%-20s %15s%n", "Kartu ucapan", rp(BIAYA_KARTU)));
        }
        sb.append(String.format("%-20s %15s%n", "TOTAL", rp(subtotal() + biayaKartu())));
        if (ckKartu.isSelected()) {
            sb.append("\nPesan kartu:\n\"").append(tfPesan.getText().trim()).append("\"\n");
        }
        sb.append("\nTerima kasih sudah berbelanja!\n");

        JTextArea area = new JTextArea(sb.toString(), 18, 40);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Struk Pembelian", JOptionPane.PLAIN_MESSAGE);

        // Reset untuk pesanan berikutnya
        tabel.setRowCount(0);
        tfPembeli.setText("");
        ckKartu.setSelected(false);
        tfPesan.setText("");
        tfPesan.setEnabled(false);
        spJumlah.setValue(1);
        hitungTotal();
    }

    private static String rp(int nilai) {
        return "Rp" + NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).format(nilai);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // pakai tampilan default
        }
        SwingUtilities.invokeLater(() -> new TokoBunga().setVisible(true));
    }
}
