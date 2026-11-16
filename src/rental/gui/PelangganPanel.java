package rental.gui;

import rental.model.Pelanggan;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PelangganPanel extends JPanel {
    private final RentalManager manager;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtSearch;

    public PelangganPanel(RentalManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(16, 16));
        setBackground(AppTheme.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        // Header + Action Buttons
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(AppTheme.BG_LIGHT);

        JLabel title = new JLabel("Manajemen Data Pelanggan");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY_DARK);
        topPanel.add(title, BorderLayout.WEST);

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBtns.setBackground(AppTheme.BG_LIGHT);

        JButton btnTambah = AppTheme.createButton("+ Tambah Pelanggan", AppTheme.PRIMARY, Color.WHITE);
        JButton btnEdit = AppTheme.createButton("Edit Kontak", AppTheme.ACCENT_BLUE, Color.WHITE);
        JButton btnHapus = AppTheme.createButton("Hapus Pelanggan", AppTheme.DANGER, Color.WHITE);

        btnTambah.addActionListener(e -> showTambahDialog());
        btnEdit.addActionListener(e -> showEditDialog());
        btnHapus.addActionListener(e -> prosesHapus());

        actionBtns.add(btnTambah);
        actionBtns.add(btnEdit);
        actionBtns.add(btnHapus);
        topPanel.add(actionBtns, BorderLayout.EAST);

        // Filter Bar Card
        JPanel filterCard = AppTheme.createCardPanel(new Insets(12, 16, 12, 16));
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 2));

        filterCard.add(AppTheme.createFormLabel("Cari ID / Nama / No HP:"));

        txtSearch = AppTheme.createStyledTextField(20);
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) { refreshTable(); }
        });
        filterCard.add(txtSearch);

        filterCard.add(Box.createHorizontalStrut(6));
        JButton btnReset = AppTheme.createOutlineButton("Reset", AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
        btnReset.setPreferredSize(new Dimension(85, 34));
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            refreshTable();
        });
        filterCard.add(btnReset);

        JPanel northContainer = new JPanel(new BorderLayout(0, 12));
        northContainer.setBackground(AppTheme.BG_LIGHT);
        northContainer.add(topPanel, BorderLayout.NORTH);
        northContainer.add(filterCard, BorderLayout.SOUTH);
        add(northContainer, BorderLayout.NORTH);

        // Table Card
        JPanel tableCard = AppTheme.createCardPanel(new Insets(14, 14, 14, 14));
        tableCard.setLayout(new BorderLayout());

        String[] columns = {"ID Pelanggan", "Nama Lengkap Penyewa", "Nomor Handphone / WhatsApp"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        AppTheme.styleTable(table);
        AppTheme.setColumnWidths(table, 140, 320, 260);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 229, 240)));
        scroll.getViewport().setBackground(Color.WHITE);
        tableCard.add(scroll, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
        refreshTable();
    }

    public final void refreshTable() {
        tableModel.setRowCount(0);
        String search = txtSearch.getText().trim().toLowerCase();

        for (Pelanggan p : manager.getDaftarPelanggan()) {
            boolean match = search.isEmpty() ||
                    p.getIdPelanggan().toLowerCase().contains(search) ||
                    p.getNama().toLowerCase().contains(search) ||
                    p.getNoHP().contains(search);

            if (match) {
                tableModel.addRow(new Object[]{
                        p.getIdPelanggan(),
                        p.getNama(),
                        p.getNoHP()
                });
            }
        }
    }

    private void showTambahDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Tambah Pelanggan Baru", true);
        dlg.setLayout(new BorderLayout());
        dlg.setSize(440, 270);
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 24, 16, 24));
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 12);
        gbc.anchor = GridBagConstraints.WEST;

        JTextField txtId = AppTheme.createStyledTextField(16);
        txtId.setText("PLG-0" + (manager.getDaftarPelanggan().size() + 1));
        JTextField txtNama = AppTheme.createStyledTextField(16);
        JTextField txtHP = AppTheme.createStyledTextField(16);

        addFormRow(form, gbc, 0, AppTheme.createFormLabel("ID Pelanggan:"), txtId);
        addFormRow(form, gbc, 1, AppTheme.createFormLabel("Nama Lengkap:"), txtNama);
        addFormRow(form, gbc, 2, AppTheme.createFormLabel("Nomor Handphone:"), txtHP);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR));
        JButton btnBatal = AppTheme.createOutlineButton("Batal", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        JButton btnSimpan = AppTheme.createButton("Simpan Pelanggan", AppTheme.PRIMARY, Color.WHITE);

        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                String id = txtId.getText().trim();
                String nama = txtNama.getText().trim();
                String hp = txtHP.getText().trim();

                manager.tambahPelanggan(new Pelanggan(id, nama, hp));
                JOptionPane.showMessageDialog(dlg, "Pelanggan berhasil didaftarkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                refreshTable();
            } catch (IllegalArgumentException ex) {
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
            JOptionPane.showMessageDialog(this, "Pilih pelanggan yang ingin diedit.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        Pelanggan p = manager.cariPelanggan(id);

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Data Pelanggan - " + id, true);
        dlg.setLayout(new BorderLayout());
        dlg.setSize(440, 270);
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 24, 16, 24));
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 12);
        gbc.anchor = GridBagConstraints.WEST;

        JTextField txtNama = AppTheme.createStyledTextField(16);
        txtNama.setText(p.getNama());
        JTextField txtHP = AppTheme.createStyledTextField(16);
        txtHP.setText(p.getNoHP());

        JLabel lblIdVal = new JLabel(p.getIdPelanggan());
        lblIdVal.setFont(AppTheme.FONT_BOLD);
        lblIdVal.setForeground(AppTheme.PRIMARY_DARK);

        addFormRow(form, gbc, 0, AppTheme.createFormLabel("ID Pelanggan:"), lblIdVal);
        addFormRow(form, gbc, 1, AppTheme.createFormLabel("Nama Lengkap:"), txtNama);
        addFormRow(form, gbc, 2, AppTheme.createFormLabel("Nomor Handphone:"), txtHP);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR));
        JButton btnBatal = AppTheme.createOutlineButton("Batal", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        JButton btnSimpan = AppTheme.createButton("Simpan Perubahan", AppTheme.PRIMARY, Color.WHITE);

        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                String nama = txtNama.getText().trim();
                String hp = txtHP.getText().trim();

                p.ubahData(nama, hp);
                manager.updatePelanggan(p);

                JOptionPane.showMessageDialog(dlg, "Data pelanggan berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                refreshTable();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(btnBatal);
        btnPanel.add(btnSimpan);

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, JComponent label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        form.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        form.add(field, gbc);
    }

    private void prosesHapus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan yang ingin dihapus dari tabel.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        int konfirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus pelanggan " + id + "?",
                "Konfirmasi Hapus Pelanggan",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (konfirm == JOptionPane.YES_OPTION) {
            try {
                manager.hapusPelanggan(id);
                JOptionPane.showMessageDialog(this, "Pelanggan berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
