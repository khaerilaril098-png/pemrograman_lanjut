package rental.gui;

import rental.model.Kendaraan;
import rental.model.Pelanggan;
import rental.model.TransaksiRental;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TransaksiPanel extends JPanel {
    private final RentalManager manager;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JComboBox<String> cbFilterStatus;
    private final JTextField txtSearch;

    public TransaksiPanel(RentalManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(16, 16));
        setBackground(AppTheme.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        // Top Panel: Header + Action Buttons
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(AppTheme.BG_LIGHT);

        JLabel title = new JLabel("Manajemen Transaksi & Sewa");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY_DARK);
        topPanel.add(title, BorderLayout.WEST);

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBtns.setBackground(AppTheme.BG_LIGHT);

        JButton btnBaru = AppTheme.createButton("+ Transaksi Baru", AppTheme.PRIMARY, Color.WHITE);
        JButton btnKembali = AppTheme.createButton("Proses Pengembalian", AppTheme.SUCCESS, Color.WHITE);
        JButton btnEditLama = AppTheme.createButton("Ubah Durasi", AppTheme.ACCENT_BLUE, Color.WHITE);
        JButton btnCetak = AppTheme.createButton("Cetak Struk", AppTheme.PRIMARY_DARK, Color.WHITE);
        JButton btnHapus = AppTheme.createButton("Hapus", AppTheme.DANGER, Color.WHITE);

        btnBaru.addActionListener(e -> showBuatTransaksiDialog());
        btnKembali.addActionListener(e -> prosesPengembalian());
        btnEditLama.addActionListener(e -> showEditLamaDialog());
        btnCetak.addActionListener(e -> showStrukDialog());
        btnHapus.addActionListener(e -> prosesHapus());

        actionBtns.add(btnBaru);
        actionBtns.add(btnKembali);
        actionBtns.add(btnEditLama);
        actionBtns.add(btnCetak);
        actionBtns.add(btnHapus);
        topPanel.add(actionBtns, BorderLayout.EAST);

        // Filter Bar Card
        JPanel filterCard = AppTheme.createCardPanel();
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 4));

        JLabel lblCari = new JLabel("Cari ID / Pelanggan / Plat:");
        lblCari.setFont(AppTheme.FONT_BOLD);
        lblCari.setForeground(AppTheme.TEXT_PRIMARY);
        filterCard.add(lblCari);

        txtSearch = AppTheme.createStyledTextField(16);
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) { refreshTable(); }
        });
        filterCard.add(txtSearch);

        filterCard.add(Box.createHorizontalStrut(8));
        JLabel lblStatus = new JLabel("Status Transaksi:");
        lblStatus.setFont(AppTheme.FONT_BOLD);
        lblStatus.setForeground(AppTheme.TEXT_PRIMARY);
        filterCard.add(lblStatus);

        cbFilterStatus = AppTheme.createStyledComboBox(new String[]{"Semua Status", "AKTIF", "SELESAI"});
        cbFilterStatus.setPreferredSize(new Dimension(145, 32));
        cbFilterStatus.addActionListener(e -> refreshTable());
        filterCard.add(cbFilterStatus);

        filterCard.add(Box.createHorizontalStrut(8));
        JButton btnReset = AppTheme.createOutlineButton("Reset Filter", AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cbFilterStatus.setSelectedIndex(0);
            refreshTable();
        });
        filterCard.add(btnReset);

        JPanel northContainer = new JPanel(new BorderLayout(0, 12));
        northContainer.setBackground(AppTheme.BG_LIGHT);
        northContainer.add(topPanel, BorderLayout.NORTH);
        northContainer.add(filterCard, BorderLayout.SOUTH);
        add(northContainer, BorderLayout.NORTH);

        // Table in Card
        JPanel tableCard = AppTheme.createCardPanel();
        tableCard.setLayout(new BorderLayout());

        String[] columns = {"ID Trx", "Nama Pelanggan", "Unit Kendaraan", "Tgl Mulai", "Rencana Kembali", "Durasi", "Tarif / Hari", "Total Biaya", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        AppTheme.styleTable(table);
        AppTheme.setColumnWidths(table, 75, 165, 200, 95, 110, 75, 110, 115, 85);

        // Status Renderer
        table.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int r, int c) {
                JLabel comp = (JLabel) super.getTableCellRendererComponent(t, val, isSel, hasFoc, r, c);
                comp.setOpaque(true);
                comp.setHorizontalAlignment(JLabel.CENTER);
                comp.setBackground(isSel ? AppTheme.PRIMARY_LIGHT : (r % 2 == 0 ? Color.WHITE : new Color(245, 249, 255)));
                String s = (val != null) ? val.toString() : "";
                if ("AKTIF".equalsIgnoreCase(s)) {
                    comp.setForeground(AppTheme.WARNING);
                    comp.setFont(AppTheme.FONT_BOLD);
                } else {
                    comp.setForeground(AppTheme.SUCCESS);
                    comp.setFont(AppTheme.FONT_BOLD);
                }
                comp.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(210, 222, 238)));
                return comp;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR));
        scroll.getViewport().setBackground(Color.WHITE);
        tableCard.add(scroll, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
        refreshTable();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        String search = txtSearch.getText().trim().toLowerCase();
        String fStatus = (String) cbFilterStatus.getSelectedItem();

        for (TransaksiRental t : manager.getDaftarTransaksi()) {
            boolean matchSearch = search.isEmpty() ||
                    t.getIdTransaksi().toLowerCase().contains(search) ||
                    t.getPelanggan().getNama().toLowerCase().contains(search) ||
                    t.getKendaraan().getNoPlat().toLowerCase().contains(search) ||
                    t.getKendaraan().getMerk().toLowerCase().contains(search);

            boolean matchStatus = "Semua Status".equals(fStatus) || t.getStatus().equalsIgnoreCase(fStatus);

            if (matchSearch && matchStatus) {
                tableModel.addRow(new Object[]{
                        t.getIdTransaksi(),
                        t.getPelanggan().getNama() + " (" + t.getPelanggan().getIdPelanggan() + ")",
                        t.getKendaraan().getMerk() + " [" + t.getKendaraan().getNoPlat() + "]",
                        t.getTanggalMulai().toString(),
                        t.getTanggalRencanaKembali().toString(),
                        t.getLamaSewa() + " Hari",
                        AppTheme.formatRupiah(t.getTarifSaatSewa()),
                        AppTheme.formatRupiah(t.hitungTotal()),
                        t.getStatus()
                });
            }
        }
    }

    private void showBuatTransaksiDialog() {
        if (manager.getDaftarPelanggan().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada pelanggan terdaftar! Silakan tambahkan data pelanggan terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.util.List<Kendaraan> tersediaList = new java.util.ArrayList<>();
        for (Kendaraan k : manager.getDaftarKendaraan()) {
            if (k.isTersedia()) tersediaList.add(k);
        }

        if (tersediaList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada kendaraan yang sedang tersedia untuk disewa saat ini.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Buat Transaksi Rental Baru", true);
        dlg.setLayout(new BorderLayout(16, 16));
        dlg.setSize(520, 400);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridLayout(5, 2, 12, 14));
        form.setBorder(new EmptyBorder(24, 24, 10, 24));
        form.setBackground(Color.WHITE);

        JTextField txtIdTrx = AppTheme.createStyledTextField(15);
        txtIdTrx.setText("TRX-0" + (manager.getDaftarTransaksi().size() + 1));

        JComboBox<String> cbPelanggan = new JComboBox<>();
        for (Pelanggan p : manager.getDaftarPelanggan()) {
            cbPelanggan.addItem(p.getIdPelanggan() + " - " + p.getNama());
        }
        AppTheme.styleComboBox(cbPelanggan);

        JComboBox<String> cbKendaraan = new JComboBox<>();
        for (Kendaraan k : tersediaList) {
            cbKendaraan.addItem(k.getNoPlat() + " - " + k.getMerk() + " (" + AppTheme.formatRupiah(k.getTarifPerHari()) + "/hari)");
        }
        AppTheme.styleComboBox(cbKendaraan);

        JTextField txtLama = AppTheme.createStyledTextField(15);
        txtLama.setText("1");
        JLabel lblTotalEstimasi = new JLabel("Rp 0");
        lblTotalEstimasi.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalEstimasi.setForeground(AppTheme.PRIMARY_DARK);

        Runnable hitungEstimasi = () -> {
            try {
                int selectedIdx = cbKendaraan.getSelectedIndex();
                if (selectedIdx >= 0 && selectedIdx < tersediaList.size()) {
                    long tarif = tersediaList.get(selectedIdx).getTarifPerHari();
                    int lama = Integer.parseInt(txtLama.getText().trim());
                    if (lama > 0) {
                        lblTotalEstimasi.setText(AppTheme.formatRupiah(tarif * lama));
                    }
                }
            } catch (Exception ignored) {}
        };

        cbKendaraan.addActionListener(e -> hitungEstimasi.run());
        txtLama.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) { hitungEstimasi.run(); }
        });
        hitungEstimasi.run();

        form.add(createFormLabel("ID Transaksi:"));
        form.add(txtIdTrx);
        form.add(createFormLabel("Pilih Pelanggan:"));
        form.add(cbPelanggan);
        form.add(createFormLabel("Pilih Kendaraan Tersedia:"));
        form.add(cbKendaraan);
        form.add(createFormLabel("Lama Sewa (Hari):"));
        form.add(txtLama);
        form.add(createFormLabel("Estimasi Total Biaya:"));
        form.add(lblTotalEstimasi);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        btnPanel.setBackground(Color.WHITE);
        JButton btnBatal = AppTheme.createOutlineButton("Batal", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        JButton btnSimpan = AppTheme.createButton("Mulai Rental", AppTheme.PRIMARY, Color.WHITE);

        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                String idTrx = txtIdTrx.getText().trim();
                String idP = ((String) cbPelanggan.getSelectedItem()).split(" - ")[0].trim();
                String noPlat = ((String) cbKendaraan.getSelectedItem()).split(" - ")[0].trim();
                int lama = Integer.parseInt(txtLama.getText().trim());

                manager.buatTransaksi(idTrx, idP, noPlat, lama);
                JOptionPane.showMessageDialog(dlg, "Transaksi rental berhasil dibuat & kendaraan telah ditandai sedang disewa!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(btnBatal);
        btnPanel.add(btnSimpan);

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private JLabel createFormLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppTheme.FONT_BOLD);
        lbl.setForeground(AppTheme.TEXT_PRIMARY);
        return lbl;
    }

    private void prosesPengembalian() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi yang ingin diproses pengembaliannya.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idTrx = (String) tableModel.getValueAt(row, 0);
        TransaksiRental trx = manager.cariTransaksi(idTrx);

        if (!"AKTIF".equals(trx.getStatus())) {
            JOptionPane.showMessageDialog(this, "Transaksi ini sudah berstatus SELESAI.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Proses pengembalian untuk transaksi " + idTrx + " (" + trx.getKendaraan().getMerk() + ")?\n" +
                        "Total Tagihan: " + AppTheme.formatRupiah(trx.hitungTotal()),
                "Konfirmasi Pengembalian Kendaraan",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                manager.prosesPengembalian(idTrx);
                JOptionPane.showMessageDialog(this, "Pengembalian berhasil! Kendaraan " + trx.getKendaraan().getNoPlat() + " kini kembali berstatus TERSEDIA.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditLamaDialog() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi yang ingin diubah lama sewanya.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idTrx = (String) tableModel.getValueAt(row, 0);
        TransaksiRental trx = manager.cariTransaksi(idTrx);

        if (!"AKTIF".equals(trx.getStatus())) {
            JOptionPane.showMessageDialog(this, "Hanya transaksi AKTIF yang dapat diubah durasinya.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String input = JOptionPane.showInputDialog(this, "Masukkan durasi sewa baru (hari):", trx.getLamaSewa());
        if (input != null && !input.trim().isEmpty()) {
            try {
                int lamaBaru = Integer.parseInt(input.trim());
                trx.ubahLamaSewa(lamaBaru);
                manager.updateTransaksi(trx);

                JOptionPane.showMessageDialog(this, "Durasi sewa berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showStrukDialog() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi dari tabel untuk mencetak struk.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idTrx = (String) tableModel.getValueAt(row, 0);
        TransaksiRental t = manager.cariTransaksi(idTrx);

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Struk Rental - " + idTrx, true);
        dlg.setLayout(new BorderLayout(16, 16));
        dlg.setSize(500, 540);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Color.WHITE);

        JTextArea txtReceipt = new JTextArea();
        txtReceipt.setEditable(false);
        txtReceipt.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtReceipt.setForeground(AppTheme.TEXT_PRIMARY);
        txtReceipt.setBackground(new Color(248, 250, 252));
        txtReceipt.setBorder(new EmptyBorder(18, 22, 18, 22));

        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("                  RENTAL BORMMM                     \n");
        sb.append("         Jl. Sungai Saddang Baru Makassar           \n");
        sb.append("             Telp/WA: 0812-3456-7890                \n");
        sb.append("====================================================\n\n");
        sb.append(String.format("%-18s : %s\n", "ID Transaksi", t.getIdTransaksi()));
        sb.append(String.format("%-18s : %s (%s)\n", "Pelanggan", t.getPelanggan().getNama(), t.getPelanggan().getIdPelanggan()));
        sb.append(String.format("%-18s : %s\n", "No. Telepon", t.getPelanggan().getNoHP()));
        sb.append(String.format("%-18s : %s\n", "Status Transaksi", t.getStatus()));
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%-18s : %s\n", "Jenis Kendaraan", t.getKendaraan().getJenis()));
        sb.append(String.format("%-18s : %s\n", "Plat Nomor", t.getKendaraan().getNoPlat()));
        sb.append(String.format("%-18s : %s\n", "Merk / Tipe", t.getKendaraan().getMerk()));
        sb.append(String.format("%-18s : %s\n", "Spesifikasi", t.getKendaraan().getDetailKhusus()));
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%-18s : %s\n", "Tanggal Mulai", t.getTanggalMulai()));
        sb.append(String.format("%-18s : %s\n", "Rencana Kembali", t.getTanggalRencanaKembali()));
        sb.append(String.format("%-18s : %d Hari\n", "Lama Sewa", t.getLamaSewa()));
        sb.append(String.format("%-18s : %s\n", "Tarif per Hari", AppTheme.formatRupiah(t.getTarifSaatSewa())));
        sb.append("====================================================\n");
        sb.append(String.format("%-18s : %s\n", "TOTAL TAGIHAN", AppTheme.formatRupiah(t.hitungTotal())));
        sb.append("====================================================\n\n");
        sb.append("       Terima kasih telah mempercayakan perjalanan  \n");
        sb.append("              Anda kepada Rental Bormmm!            \n");

        txtReceipt.setText(sb.toString());

        JScrollPane scroll = new JScrollPane(txtReceipt);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        btnPanel.setBackground(Color.WHITE);
        JButton btnTutup = AppTheme.createButton("Tutup Struk", AppTheme.PRIMARY, Color.WHITE);
        btnTutup.addActionListener(e -> dlg.dispose());
        btnPanel.add(btnTutup);

        dlg.add(scroll, BorderLayout.CENTER);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void prosesHapus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi yang ingin dihapus dari tabel.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idTrx = (String) tableModel.getValueAt(row, 0);
        int konfirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus data riwayat transaksi " + idTrx + "?",
                "Konfirmasi Hapus Transaksi",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (konfirm == JOptionPane.YES_OPTION) {
            try {
                manager.hapusTransaksi(idTrx);
                JOptionPane.showMessageDialog(this, "Data transaksi berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
