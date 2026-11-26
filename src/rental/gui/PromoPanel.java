package rental.gui;

import rental.model.PromoDiskon;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Panel manajemen promo dan diskon berjangka waktu (berdasarkan rentang tanggal
 * dan syarat minimal durasi sewa).
 */
public class PromoPanel extends JPanel {
    private static final Color TABLE_GRID_COLOR = new Color(220, 229, 240);
    private static final Color TABLE_ALT_ROW = new Color(248, 250, 252);

    private final RentalManager manager;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtSearch;
    private final JComboBox<String> cbFilterStatus;

    public PromoPanel(RentalManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(16, 16));
        setBackground(AppTheme.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        // Top Panel
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(AppTheme.BG_LIGHT);

        JLabel title = new JLabel("Daftar Promo & Diskon");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY_DARK);
        topPanel.add(title, BorderLayout.WEST);

        JButton btnTambah = AppTheme.createButton("+ Tambah Promo", AppTheme.PRIMARY, Color.WHITE);
        btnTambah.addActionListener(e -> showPromoDialog(null));
        topPanel.add(btnTambah, BorderLayout.EAST);

        // Filter Card
        JPanel filterCard = AppTheme.createCardPanel(new Insets(12, 16, 12, 16));
        filterCard.setLayout(new GridBagLayout());
        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.gridy = 0;
        fgbc.anchor = GridBagConstraints.WEST;

        fgbc.gridx = 0;
        fgbc.weightx = 0.0;
        fgbc.insets = new Insets(0, 0, 0, 8);
        filterCard.add(AppTheme.createFormLabel("Cari:"), fgbc);

        txtSearch = AppTheme.createStyledTextField(16);
        txtSearch.setMinimumSize(new Dimension(180, 34));
        txtSearch.setPreferredSize(new Dimension(240, 34));
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) { refreshTable(); }
        });
        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        fgbc.fill = GridBagConstraints.HORIZONTAL;
        fgbc.insets = new Insets(0, 0, 0, 12);
        filterCard.add(txtSearch, fgbc);

        fgbc.gridx = 2;
        fgbc.weightx = 0.0;
        fgbc.fill = GridBagConstraints.NONE;
        fgbc.insets = new Insets(0, 0, 0, 8);
        filterCard.add(AppTheme.createFormLabel("Status:"), fgbc);

        cbFilterStatus = AppTheme.createStyledComboBox(new String[]{"Semua Status", "Aktif", "Terjadwal", "Kadaluarsa", "Nonaktif"});
        cbFilterStatus.setPreferredSize(new Dimension(140, 34));
        cbFilterStatus.addActionListener(e -> refreshTable());
        fgbc.gridx = 3;
        fgbc.insets = new Insets(0, 0, 0, 10);
        filterCard.add(cbFilterStatus, fgbc);

        JButton btnReset = AppTheme.createOutlineButton("Reset", AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
        btnReset.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnReset.setPreferredSize(new Dimension(76, 34));
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cbFilterStatus.setSelectedIndex(0);
            refreshTable();
        });
        fgbc.gridx = 4;
        fgbc.insets = new Insets(0, 0, 0, 0);
        filterCard.add(btnReset, fgbc);

        JPanel northContainer = new JPanel(new BorderLayout(0, 12));
        northContainer.setBackground(AppTheme.BG_LIGHT);
        northContainer.add(topPanel, BorderLayout.NORTH);
        northContainer.add(filterCard, BorderLayout.SOUTH);
        add(northContainer, BorderLayout.NORTH);

        // Table Card
        JPanel tableCard = AppTheme.createCardPanel(new Insets(14, 14, 14, 14));
        tableCard.setLayout(new BorderLayout());

        String[] columns = {"Kode Promo", "Nama Program Promo", "Diskon", "Min. Sewa", "Periode Berlaku", "Status", "Aksi"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return c == 6; }
        };
        table = new JTable(tableModel);
        AppTheme.styleTable(table);
        table.setRowHeight(40);
        AppTheme.setColumnWidths(table, 120, 225, 84, 100, 215, 110, 88);

        int[] aligns = {
                SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.CENTER,
                SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER
        };
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                lbl.setOpaque(true);
                lbl.setBackground(AppTheme.PRIMARY);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(AppTheme.FONT_BOLD);
                lbl.setHorizontalAlignment(col >= 0 && col < aligns.length ? aligns[col] : SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, AppTheme.PRIMARY_DARK),
                        new EmptyBorder(0, 10, 0, 10)
                ));
                return lbl;
            }
        });

        DefaultTableCellRenderer centerRenderer = createAlignedRenderer(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(createPromoStatusPillRenderer());

        AppTheme.installRowEditDeleteActions(
                table,
                6,
                this::showEditRowDialog,
                this::prosesHapusRow,
                "Edit Promo & Diskon",
                "Hapus Promo"
        );

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(TABLE_GRID_COLOR));
        scroll.getViewport().setBackground(Color.WHITE);
        tableCard.add(scroll, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
        refreshTable();
    }

    private static DefaultTableCellRenderer createAlignedRenderer(int alignment) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                c.setOpaque(true);
                c.setHorizontalAlignment(alignment);
                if (isSelected) {
                    c.setBackground(AppTheme.PRIMARY_LIGHT);
                    c.setForeground(AppTheme.PRIMARY_DARK);
                    c.setFont(AppTheme.FONT_BOLD);
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW);
                    c.setForeground(AppTheme.TEXT_PRIMARY);
                    c.setFont(AppTheme.FONT_BODY);
                }
                c.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, TABLE_GRID_COLOR),
                        new EmptyBorder(0, 10, 0, 10)
                ));
                return c;
            }
        };
    }

    private static DefaultTableCellRenderer createPromoStatusPillRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JPanel cell = new JPanel(new GridBagLayout());
                cell.setOpaque(true);
                cell.setBackground(isSelected ? AppTheme.PRIMARY_LIGHT : (row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW));
                cell.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, TABLE_GRID_COLOR));

                String status = value != null ? value.toString() : "";
                Color bg;
                Color fg;
                switch (status) {
                    case "Aktif" -> {
                        bg = new Color(209, 250, 229);
                        fg = new Color(6, 95, 70);
                    }
                    case "Terjadwal" -> {
                        bg = new Color(219, 234, 254);
                        fg = new Color(30, 64, 175);
                    }
                    case "Kadaluarsa" -> {
                        bg = new Color(254, 243, 199);
                        fg = new Color(146, 64, 14);
                    }
                    default -> {
                        bg = new Color(241, 245, 249);
                        fg = new Color(100, 116, 139);
                    }
                }
                cell.add(AppTheme.createPillLabel(status, bg, fg));
                return cell;
            }
        };
    }

    public final void refreshTable() {
        if (table.isEditing()) {
            table.getCellEditor().cancelCellEditing();
        }
        tableModel.setRowCount(0);
        String search = txtSearch.getText().trim().toLowerCase(Locale.ROOT);
        String statusFilter = (String) cbFilterStatus.getSelectedItem();
        LocalDate today = LocalDate.now();

        for (PromoDiskon p : manager.getDaftarPromo()) {
            String status = p.getStatusLabel(today);
            boolean matchSearch = search.isEmpty()
                    || p.getKodePromo().toLowerCase(Locale.ROOT).contains(search)
                    || p.getNamaPromo().toLowerCase(Locale.ROOT).contains(search);
            boolean matchStatus = "Semua Status".equals(statusFilter) || status.equalsIgnoreCase(statusFilter);

            if (matchSearch && matchStatus) {
                tableModel.addRow(new Object[]{
                        p.getKodePromo(),
                        p.getNamaPromo(),
                        p.getDiskonPersen() + "%",
                        p.getMinHari() + " Hari",
                        p.getPeriodeText(),
                        status,
                        ""
                });
            }
        }
    }

    private void showEditRowDialog(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) return;
        String kode = (String) tableModel.getValueAt(row, 0);
        PromoDiskon promo = manager.cariPromo(kode);
        showPromoDialog(promo);
    }

    private void showPromoDialog(PromoDiskon existing) {
        boolean isEdit = existing != null;
        JDialog dlg = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                isEdit ? "Edit Promo - " + existing.getKodePromo() : "Tambah Promo & Diskon Baru",
                true
        );
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 24, 16, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JTextField txtKode = AppTheme.createStyledTextField(16);
        JTextField txtNama = AppTheme.createStyledTextField(20);
        JTextField txtDiskon = AppTheme.createStyledTextField(10);
        JTextField txtMinHari = AppTheme.createStyledTextField(10);
        JTextField txtTglMulai = AppTheme.createStyledTextField(14);
        JTextField txtTglSelesai = AppTheme.createStyledTextField(14);
        JCheckBox chkAktif = new JCheckBox("Promo Aktif");
        chkAktif.setBackground(Color.WHITE);
        chkAktif.setFont(AppTheme.FONT_BOLD);
        chkAktif.setForeground(AppTheme.TEXT_PRIMARY);
        chkAktif.setFocusPainted(false);

        if (isEdit) {
            txtKode.setText(existing.getKodePromo());
            txtKode.setEditable(false);
            txtKode.setBackground(new Color(241, 245, 249));
            txtNama.setText(existing.getNamaPromo());
            txtDiskon.setText(String.valueOf(existing.getDiskonPersen()));
            txtMinHari.setText(String.valueOf(existing.getMinHari()));
            txtTglMulai.setText(existing.getTanggalMulai().toString());
            txtTglSelesai.setText(existing.getTanggalSelesai().toString());
            chkAktif.setSelected(existing.isAktif());
        } else {
            LocalDate today = LocalDate.now();
            txtDiskon.setText("10");
            txtMinHari.setText("3");
            txtTglMulai.setText(today.toString());
            txtTglSelesai.setText(today.plusDays(30).toString());
            chkAktif.setSelected(true);
        }

        addFormRow(form, gbc, 0, AppTheme.createFormLabel("Kode Promo:"), txtKode);
        addFormRow(form, gbc, 1, AppTheme.createFormLabel("Nama Program Promo:"), txtNama);
        addFormRow(form, gbc, 2, AppTheme.createFormLabel("Diskon (%):"), txtDiskon);
        addFormRow(form, gbc, 3, AppTheme.createFormLabel("Minimal Durasi (Hari):"), txtMinHari);
        addFormRow(form, gbc, 4, AppTheme.createFormLabel("Tanggal Mulai (YYYY-MM-DD):"), txtTglMulai);
        addFormRow(form, gbc, 5, AppTheme.createFormLabel("Tanggal Selesai (YYYY-MM-DD):"), txtTglSelesai);
        addFormRow(form, gbc, 6, AppTheme.createFormLabel("Status Aktivasi:"), chkAktif);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR));
        JButton btnBatal = AppTheme.createOutlineButton("Batal", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        JButton btnSimpan = AppTheme.createButton(isEdit ? "Simpan Perubahan" : "Simpan Promo", AppTheme.PRIMARY, Color.WHITE);

        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                String kode = txtKode.getText().trim().toUpperCase(Locale.ROOT);
                String nama = txtNama.getText().trim();
                int diskon = Integer.parseInt(txtDiskon.getText().trim());
                int minHari = Integer.parseInt(txtMinHari.getText().trim());
                LocalDate tglMulai = LocalDate.parse(txtTglMulai.getText().trim());
                LocalDate tglSelesai = LocalDate.parse(txtTglSelesai.getText().trim());
                boolean aktif = chkAktif.isSelected();

                if (isEdit) {
                    existing.ubahData(nama, diskon, minHari, tglMulai, tglSelesai, aktif);
                    manager.updatePromo(existing);
                } else {
                    manager.tambahPromo(new PromoDiskon(kode, nama, diskon, minHari, tglMulai, tglSelesai, aktif));
                }

                JOptionPane.showMessageDialog(dlg, "Data promo berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                refreshTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Diskon (%) dan Minimal Durasi harus berupa angka bulat.", "Validasi Input", JOptionPane.ERROR_MESSAGE);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dlg, "Format tanggal harus YYYY-MM-DD (contoh: 2026-12-31).", "Validasi Tanggal", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(btnBatal);
        btnPanel.add(btnSimpan);

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.pack();
        dlg.setSize(new Dimension(Math.max(520, dlg.getPreferredSize().width), dlg.getPreferredSize().height));
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, JComponent label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(6, 0, 6, 14);
        form.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(6, 0, 6, 0);
        form.add(field, gbc);
    }

    private void prosesHapusRow(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) return;
        String kode = (String) tableModel.getValueAt(row, 0);
        int konfirm = JOptionPane.showConfirmDialog(this,
                "Hapus aturan promo " + kode + "? (Riwayat transaksi lama tetap aman karena memakai snapshot diskon.)",
                "Konfirmasi Hapus Promo",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (konfirm == JOptionPane.YES_OPTION) {
            try {
                manager.hapusPromo(kode);
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
