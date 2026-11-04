package rental.gui;

import rental.model.Kendaraan;
import rental.model.Mobil;
import rental.model.Motor;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class KendaraanPanel extends JPanel {
    private final RentalManager manager;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JComboBox<String> cbFilterJenis;
    private final JComboBox<String> cbFilterStatus;
    private final JTextField txtSearch;

    public KendaraanPanel(RentalManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(16, 16));
        setBackground(AppTheme.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        // Header + Actions
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(AppTheme.BG_LIGHT);

        JLabel title = new JLabel("Manajemen Data Kendaraan");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY_DARK);
        topPanel.add(title, BorderLayout.WEST);

        // Action Buttons
        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBtns.setBackground(AppTheme.BG_LIGHT);

        JButton btnTambah = AppTheme.createButton("+ Tambah Kendaraan", AppTheme.PRIMARY, Color.WHITE);
        JButton btnEdit = AppTheme.createButton("Edit Data", AppTheme.ACCENT_BLUE, Color.WHITE);
        JButton btnHapus = AppTheme.createButton("Hapus Kendaraan", AppTheme.DANGER, Color.WHITE);

        btnTambah.addActionListener(e -> showTambahDialog());
        btnEdit.addActionListener(e -> showEditDialog());
        btnHapus.addActionListener(e -> prosesHapus());

        actionBtns.add(btnTambah);
        actionBtns.add(btnEdit);
        actionBtns.add(btnHapus);
        topPanel.add(actionBtns, BorderLayout.EAST);

        // Filter Bar Card
        JPanel filterCard = AppTheme.createCardPanel();
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 4));

        JLabel lblCari = new JLabel("Cari Plat / Merk:");
        lblCari.setFont(AppTheme.FONT_BOLD);
        lblCari.setForeground(AppTheme.TEXT_PRIMARY);
        filterCard.add(lblCari);

        txtSearch = AppTheme.createStyledTextField(14);
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) { refreshTable(); }
        });
        filterCard.add(txtSearch);

        filterCard.add(Box.createHorizontalStrut(8));
        JLabel lblJenis = new JLabel("Jenis:");
        lblJenis.setFont(AppTheme.FONT_BOLD);
        lblJenis.setForeground(AppTheme.TEXT_PRIMARY);
        filterCard.add(lblJenis);

        cbFilterJenis = AppTheme.createStyledComboBox(new String[]{"Semua Jenis", "Mobil", "Motor"});
        cbFilterJenis.setPreferredSize(new Dimension(135, 32));
        cbFilterJenis.addActionListener(e -> refreshTable());
        filterCard.add(cbFilterJenis);

        filterCard.add(Box.createHorizontalStrut(8));
        JLabel lblStatus = new JLabel("Status:");
        lblStatus.setFont(AppTheme.FONT_BOLD);
        lblStatus.setForeground(AppTheme.TEXT_PRIMARY);
        filterCard.add(lblStatus);

        cbFilterStatus = AppTheme.createStyledComboBox(new String[]{"Semua Status", "Tersedia", "Sedang Disewa"});
        cbFilterStatus.setPreferredSize(new Dimension(150, 32));
        cbFilterStatus.addActionListener(e -> refreshTable());
        filterCard.add(cbFilterStatus);

        filterCard.add(Box.createHorizontalStrut(8));
        JButton btnReset = AppTheme.createOutlineButton("Reset Filter", AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cbFilterJenis.setSelectedIndex(0);
            cbFilterStatus.setSelectedIndex(0);
            refreshTable();
        });
        filterCard.add(btnReset);

        JPanel northContainer = new JPanel(new BorderLayout(0, 12));
        northContainer.setBackground(AppTheme.BG_LIGHT);
        northContainer.add(topPanel, BorderLayout.NORTH);
        northContainer.add(filterCard, BorderLayout.SOUTH);
        add(northContainer, BorderLayout.NORTH);

        // Table Card
        JPanel tableCard = AppTheme.createCardPanel();
        tableCard.setLayout(new BorderLayout());

        String[] columns = {"No. Plat", "Jenis Unit", "Merk / Tipe Kendaraan", "Spesifikasi Detail", "Tarif Sewa / Hari", "Status Ketersediaan"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        AppTheme.styleTable(table);
        AppTheme.setColumnWidths(table, 110, 90, 180, 210, 140, 140);

        // Custom renderer for Status column
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int r, int c) {
                JLabel comp = (JLabel) super.getTableCellRendererComponent(t, val, isSel, hasFoc, r, c);
                comp.setOpaque(true);
                comp.setHorizontalAlignment(JLabel.CENTER);
                comp.setBackground(isSel ? AppTheme.PRIMARY_LIGHT : (r % 2 == 0 ? Color.WHITE : new Color(245, 249, 255)));
                String s = (val != null) ? val.toString() : "";
                if ("Tersedia".equalsIgnoreCase(s)) {
                    comp.setForeground(AppTheme.SUCCESS);
                    comp.setFont(AppTheme.FONT_BOLD);
                } else {
                    comp.setForeground(AppTheme.WARNING);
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
        String fJenis = (String) cbFilterJenis.getSelectedItem();
        String fStatus = (String) cbFilterStatus.getSelectedItem();

        for (Kendaraan k : manager.getDaftarKendaraan()) {
            boolean matchSearch = search.isEmpty() ||
                    k.getNoPlat().toLowerCase().contains(search) ||
                    k.getMerk().toLowerCase().contains(search);

            boolean matchJenis = "Semua Jenis".equals(fJenis) || k.getJenis().equalsIgnoreCase(fJenis);
            boolean matchStatus = "Semua Status".equals(fStatus) ||
                    ("Tersedia".equals(fStatus) && k.isTersedia()) ||
                    ("Sedang Disewa".equals(fStatus) && !k.isTersedia());

            if (matchSearch && matchJenis && matchStatus) {
                tableModel.addRow(new Object[]{
                        k.getNoPlat(),
                        k.getJenis(),
                        k.getMerk(),
                        k.getDetailKhusus(),
                        AppTheme.formatRupiah(k.getTarifPerHari()),
                        k.isTersedia() ? "Tersedia" : "Sedang Disewa"
                });
            }
        }
    }

    private void showTambahDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Tambah Kendaraan Baru", true);
        dlg.setLayout(new BorderLayout(16, 16));
        dlg.setSize(450, 420);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridLayout(6, 2, 12, 14));
        form.setBorder(new EmptyBorder(24, 24, 10, 24));
        form.setBackground(Color.WHITE);

        JComboBox<String> cbJenis = AppTheme.createStyledComboBox(new String[]{"Mobil", "Motor"});
        JTextField txtPlat = AppTheme.createStyledTextField(15);
        JTextField txtMerk = AppTheme.createStyledTextField(15);
        JTextField txtTarif = AppTheme.createStyledTextField(15);
        JLabel lblSpesifik = new JLabel("Jumlah Kursi:");
        lblSpesifik.setFont(AppTheme.FONT_BOLD);
        JTextField txtSpesifik = AppTheme.createStyledTextField(15);
        JComboBox<String> cbTransmisi = AppTheme.createStyledComboBox(new String[]{"Matic", "Manual"});

        cbJenis.addActionListener(e -> {
            if ("Mobil".equals(cbJenis.getSelectedItem())) {
                lblSpesifik.setText("Jumlah Kursi:");
            } else {
                lblSpesifik.setText("Kapasitas Mesin (cc):");
            }
        });

        form.add(createFormLabel("Jenis Kendaraan:"));
        form.add(cbJenis);
        form.add(createFormLabel("Nomor Plat:"));
        form.add(txtPlat);
        form.add(createFormLabel("Merk / Model:"));
        form.add(txtMerk);
        form.add(createFormLabel("Tarif per Hari (Rp):"));
        form.add(txtTarif);
        form.add(lblSpesifik);
        form.add(txtSpesifik);
        form.add(createFormLabel("Jenis Transmisi:"));
        form.add(cbTransmisi);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        btnPanel.setBackground(Color.WHITE);
        JButton btnBatal = AppTheme.createOutlineButton("Batal", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        JButton btnSimpan = AppTheme.createButton("Simpan Kendaraan", AppTheme.PRIMARY, Color.WHITE);

        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                String plat = txtPlat.getText().trim();
                String merk = txtMerk.getText().trim();
                long tarif = Long.parseLong(txtTarif.getText().trim());
                int spesifik = Integer.parseInt(txtSpesifik.getText().trim());
                String transmisi = (String) cbTransmisi.getSelectedItem();

                if ("Mobil".equals(cbJenis.getSelectedItem())) {
                    manager.tambahKendaraan(new Mobil(plat, merk, tarif, spesifik, transmisi));
                } else {
                    manager.tambahKendaraan(new Motor(plat, merk, tarif, spesifik, transmisi));
                }

                JOptionPane.showMessageDialog(dlg, "Kendaraan berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                refreshTable();
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(dlg, "Tarif dan spesifikasi (kursi/cc) harus berupa angka valid!", "Kesalahan Input", JOptionPane.ERROR_MESSAGE);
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

    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kendaraan yang ingin diedit dari tabel terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String noPlat = (String) tableModel.getValueAt(row, 0);
        Kendaraan k = manager.cariKendaraan(noPlat);

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Data Kendaraan - " + noPlat, true);
        dlg.setLayout(new BorderLayout(16, 16));
        dlg.setSize(450, 380);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridLayout(5, 2, 12, 14));
        form.setBorder(new EmptyBorder(24, 24, 10, 24));
        form.setBackground(Color.WHITE);

        JTextField txtMerk = AppTheme.createStyledTextField(15);
        txtMerk.setText(k.getMerk());
        JTextField txtTarif = AppTheme.createStyledTextField(15);
        txtTarif.setText(String.valueOf(k.getTarifPerHari()));
        JLabel lblSpesifik = createFormLabel(k instanceof Mobil ? "Jumlah Kursi:" : "Kapasitas Mesin (cc):");
        JTextField txtSpesifik = AppTheme.createStyledTextField(15);
        JComboBox<String> cbTransmisi = AppTheme.createStyledComboBox(new String[]{"Matic", "Manual"});

        if (k instanceof Mobil) {
            Mobil m = (Mobil) k;
            txtSpesifik.setText(String.valueOf(m.getJumlahKursi()));
            cbTransmisi.setSelectedItem(m.getJenisTransmisi());
        } else if (k instanceof Motor) {
            Motor m = (Motor) k;
            txtSpesifik.setText(String.valueOf(m.getKapasitasMesin()));
            cbTransmisi.setSelectedItem(m.getJenisTransmisi());
        }

        form.add(createFormLabel("Nomor Plat:"));
        JLabel lblPlatVal = new JLabel(k.getNoPlat() + " (" + k.getJenis() + ")");
        lblPlatVal.setFont(AppTheme.FONT_BOLD);
        lblPlatVal.setForeground(AppTheme.PRIMARY_DARK);
        form.add(lblPlatVal);
        form.add(createFormLabel("Merk / Model:"));
        form.add(txtMerk);
        form.add(createFormLabel("Tarif per Hari (Rp):"));
        form.add(txtTarif);
        form.add(lblSpesifik);
        form.add(txtSpesifik);
        form.add(createFormLabel("Jenis Transmisi:"));
        form.add(cbTransmisi);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        btnPanel.setBackground(Color.WHITE);
        JButton btnBatal = AppTheme.createOutlineButton("Batal", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        JButton btnSimpan = AppTheme.createButton("Simpan Perubahan", AppTheme.PRIMARY, Color.WHITE);

        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                String merk = txtMerk.getText().trim();
                long tarif = Long.parseLong(txtTarif.getText().trim());
                int spesifik = Integer.parseInt(txtSpesifik.getText().trim());
                String transmisi = (String) cbTransmisi.getSelectedItem();

                if (k instanceof Mobil) {
                    ((Mobil) k).ubahData(merk, tarif, spesifik, transmisi);
                } else if (k instanceof Motor) {
                    ((Motor) k).ubahData(merk, tarif, spesifik, transmisi);
                }

                manager.updateKendaraan(k);

                JOptionPane.showMessageDialog(dlg, "Data kendaraan berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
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

    private void prosesHapus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kendaraan yang ingin dihapus dari tabel.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String noPlat = (String) tableModel.getValueAt(row, 0);
        int konfirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus kendaraan dengan plat " + noPlat + "?",
                "Konfirmasi Hapus Kendaraan",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (konfirm == JOptionPane.YES_OPTION) {
            try {
                manager.hapusKendaraan(noPlat);
                JOptionPane.showMessageDialog(this, "Kendaraan berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
