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
        JPanel filterCard = AppTheme.createCardPanel();
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 4));

        JLabel lblCari = new JLabel("Cari ID / Nama / No HP:");
        lblCari.setFont(AppTheme.FONT_BOLD);
        lblCari.setForeground(AppTheme.TEXT_PRIMARY);
        filterCard.add(lblCari);

        txtSearch = AppTheme.createStyledTextField(20);
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) { refreshTable(); }
        });
        filterCard.add(txtSearch);

        filterCard.add(Box.createHorizontalStrut(8));
        JButton btnReset = AppTheme.createOutlineButton("Reset Pencarian", AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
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
        JPanel tableCard = AppTheme.createCardPanel();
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
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR));
        scroll.getViewport().setBackground(Color.WHITE);
        tableCard.add(scroll, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
        refreshTable();
    }

    public void refreshTable() {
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
        dlg.setLayout(new BorderLayout(16, 16));
        dlg.setSize(420, 300);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridLayout(3, 2, 12, 14));
        form.setBorder(new EmptyBorder(24, 24, 10, 24));
        form.setBackground(Color.WHITE);

        JTextField txtId = AppTheme.createStyledTextField(15);
        txtId.setText("PLG-0" + (manager.getDaftarPelanggan().size() + 1));
        JTextField txtNama = AppTheme.createStyledTextField(15);
        JTextField txtHP = AppTheme.createStyledTextField(15);

        form.add(createFormLabel("ID Pelanggan:"));
        form.add(txtId);
        form.add(createFormLabel("Nama Lengkap:"));
        form.add(txtNama);
        form.add(createFormLabel("Nomor Handphone:"));
        form.add(txtHP);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        btnPanel.setBackground(Color.WHITE);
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
            JOptionPane.showMessageDialog(this, "Pilih pelanggan yang ingin diedit.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        Pelanggan p = manager.cariPelanggan(id);

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Data Pelanggan - " + id, true);
        dlg.setLayout(new BorderLayout(16, 16));
        dlg.setSize(420, 290);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridLayout(3, 2, 12, 14));
        form.setBorder(new EmptyBorder(24, 24, 10, 24));
        form.setBackground(Color.WHITE);

        JTextField txtNama = AppTheme.createStyledTextField(15);
        txtNama.setText(p.getNama());
        JTextField txtHP = AppTheme.createStyledTextField(15);
        txtHP.setText(p.getNoHP());

        form.add(createFormLabel("ID Pelanggan:"));
        JLabel lblIdVal = new JLabel(p.getIdPelanggan());
        lblIdVal.setFont(AppTheme.FONT_BOLD);
        lblIdVal.setForeground(AppTheme.PRIMARY_DARK);
        form.add(lblIdVal);
        form.add(createFormLabel("Nama Lengkap:"));
        form.add(txtNama);
        form.add(createFormLabel("Nomor Handphone:"));
        form.add(txtHP);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        btnPanel.setBackground(Color.WHITE);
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
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
