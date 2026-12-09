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
public final class PromoPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient RentalManager manager;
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
        JButton btnTambah = AppTheme.createButton("+ Tambah Promo", AppTheme.PRIMARY, Color.WHITE);
        btnTambah.addActionListener(e -> showPromoDialog(null));
        JPanel topPanel = AppTheme.createPageHeader("Daftar Promo & Diskon", btnTambah);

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
        AppTheme.onTextChange(txtSearch, this::refreshTable);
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

        JButton btnReset = AppTheme.createResetButton(() -> {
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
        AppTheme.applyHeaderAlignments(table, aligns);

        DefaultTableCellRenderer centerRenderer = AppTheme.createCellRenderer(SwingConstants.CENTER);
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

        tableCard.add(AppTheme.createTableScrollPane(table), BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
        refreshTable();
    }

    private static DefaultTableCellRenderer createPromoStatusPillRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JPanel cell = new JPanel(new GridBagLayout());
                cell.setOpaque(true);
                cell.setBackground(isSelected ? AppTheme.PRIMARY_LIGHT : (row % 2 == 0 ? Color.WHITE : AppTheme.TABLE_ALT_ROW));
                cell.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, AppTheme.TABLE_GRID_COLOR));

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
        AppTheme.cancelEditing(table);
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
        JDialog dlg = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                existing != null ? "Edit Promo - " + existing.getKodePromo() : "Tambah Promo & Diskon Baru",
                Dialog.ModalityType.APPLICATION_MODAL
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

        if (existing != null) {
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

        AppTheme.addFormRow(form, gbc, 0, "Kode Promo:", txtKode);
        AppTheme.addFormRow(form, gbc, 1, "Nama Program Promo:", txtNama);
        AppTheme.addFormRow(form, gbc, 2, "Diskon (%):", txtDiskon);
        AppTheme.addFormRow(form, gbc, 3, "Minimal Durasi (Hari):", txtMinHari);
        AppTheme.addFormRow(form, gbc, 4, "Tanggal Mulai (YYYY-MM-DD):", txtTglMulai);
        AppTheme.addFormRow(form, gbc, 5, "Tanggal Selesai (YYYY-MM-DD):", txtTglSelesai);
        AppTheme.addFormRow(form, gbc, 6, "Status Aktivasi:", chkAktif);

        JButton btnBatal = AppTheme.createOutlineButton("Batal", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        JButton btnSimpan = AppTheme.createButton(existing != null ? "Simpan Perubahan" : "Simpan Promo", AppTheme.PRIMARY, Color.WHITE);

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

                if (existing != null) {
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

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(AppTheme.createDialogFooter(btnBatal, btnSimpan), BorderLayout.SOUTH);
        AppTheme.finishModalDialog(dlg, this, 520, btnSimpan);
    }

    private void prosesHapusRow(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) return;
        String kode = (String) tableModel.getValueAt(row, 0);
        AppTheme.confirmAndDelete(
                this,
                "Hapus aturan promo " + kode + "? (Riwayat transaksi lama tetap aman karena memakai snapshot diskon.)",
                "Konfirmasi Hapus Promo",
                () -> manager.hapusPromo(kode),
                null,
                this::refreshTable
        );
    }
}
