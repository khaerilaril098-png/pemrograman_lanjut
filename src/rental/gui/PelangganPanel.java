package rental.gui;

import rental.model.Pelanggan;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;
import java.util.function.Supplier;

public final class PelangganPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient RentalManager manager;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtSearch;

    public PelangganPanel(RentalManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(16, 16));
        setBackground(AppTheme.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        // Header + Action Buttons
        JButton btnTambah = AppTheme.createButton("+ Tambah Pelanggan", AppTheme.PRIMARY, Color.WHITE);
        btnTambah.addActionListener(e -> showTambahDialog());
        JPanel topPanel = AppTheme.createPageHeader("Daftar Pelanggan", btnTambah);

        // Filter Bar Card (GridBagLayout agar konsisten dan tidak pernah wrap/terpotong)
        JPanel filterCard = AppTheme.createCardPanel(new Insets(12, 16, 12, 16));
        filterCard.setLayout(new GridBagLayout());
        GridBagConstraints fg = new GridBagConstraints();
        fg.gridy = 0;
        fg.anchor = GridBagConstraints.WEST;
        fg.fill = GridBagConstraints.NONE;

        fg.gridx = 0;
        fg.weightx = 0.0;
        fg.insets = new Insets(0, 0, 0, 10);
        filterCard.add(AppTheme.createFormLabel("Cari Pelanggan:"), fg);

        txtSearch = AppTheme.createStyledTextField(22);
        txtSearch.setMinimumSize(new Dimension(200, 34));
        txtSearch.setPreferredSize(new Dimension(320, 34));
        txtSearch.setToolTipText("Cari berdasarkan ID, NIK, nama, nomor HP, atau alamat");
        AppTheme.onTextChange(txtSearch, this::refreshTable);
        fg.gridx = 1;
        fg.weightx = 0.0;
        fg.insets = new Insets(0, 0, 0, 10);
        filterCard.add(txtSearch, fg);

        JButton btnReset = AppTheme.createResetButton(() -> {
            txtSearch.setText("");
            refreshTable();
        });
        fg.gridx = 2;
        fg.insets = new Insets(0, 0, 0, 0);
        filterCard.add(btnReset, fg);

        // Spacer kanan agar kontrol tetap rapi di sisi kiri pada layar lebar
        fg.gridx = 3;
        fg.weightx = 1.0;
        fg.fill = GridBagConstraints.HORIZONTAL;
        filterCard.add(Box.createHorizontalGlue(), fg);

        JPanel northContainer = new JPanel(new BorderLayout(0, 12));
        northContainer.setBackground(AppTheme.BG_LIGHT);
        northContainer.add(topPanel, BorderLayout.NORTH);
        northContainer.add(filterCard, BorderLayout.SOUTH);
        add(northContainer, BorderLayout.NORTH);

        // Table Card
        JPanel tableCard = AppTheme.createCardPanel(new Insets(14, 14, 14, 14));
        tableCard.setLayout(new BorderLayout());

        String[] columns = {"ID", "NIK / KTP", "Nama Lengkap", "No. HP", "Alamat", "Aksi"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return c == 5; }
        };
        table = AppTheme.createAutoTrackTable(tableModel, true);
        table.setRowHeight(40);
        AppTheme.setColumnWidths(table, 88, 150, 180, 138, 220, 88);

        TableColumn idCol = table.getColumnModel().getColumn(0);
        idCol.setMinWidth(76);
        idCol.setMaxWidth(110);
        table.getColumnModel().getColumn(1).setMinWidth(135);
        table.getColumnModel().getColumn(2).setMinWidth(140);
        table.getColumnModel().getColumn(3).setMinWidth(120);
        table.getColumnModel().getColumn(4).setMinWidth(150);

        table.getColumnModel().getColumn(5).setHeaderRenderer(AppTheme.createHeaderRenderer(SwingConstants.CENTER));

        AppTheme.installRowEditDeleteActions(
                table,
                5,
                this::showEditRowDialog,
                this::prosesHapusRow,
                "Edit Data Pelanggan",
                "Hapus Pelanggan"
        );

        // Double click baris (selain kolom Aksi) untuk membuka dialog edit cepat
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (e.getClickCount() == 2 && row >= 0 && table.columnAtPoint(e.getPoint()) != 5) {
                    showEditRowDialog(row);
                }
            }
        });

        tableCard.add(AppTheme.createTableScrollPane(table), BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
        refreshTable();
    }

    public final void refreshTable() {
        AppTheme.cancelEditing(table);
        tableModel.setRowCount(0);
        String search = txtSearch.getText().trim().toLowerCase(Locale.ROOT);

        for (Pelanggan p : manager.getDaftarPelanggan()) {
            String nik = AppTheme.safeDisplayText(p.getNik());
            String alamat = AppTheme.safeDisplayText(p.getAlamat());
            boolean match = search.isEmpty() ||
                    p.getIdPelanggan().toLowerCase(Locale.ROOT).contains(search) ||
                    nik.toLowerCase(Locale.ROOT).contains(search) ||
                    p.getNama().toLowerCase(Locale.ROOT).contains(search) ||
                    p.getNoHP().toLowerCase(Locale.ROOT).contains(search) ||
                    alamat.toLowerCase(Locale.ROOT).contains(search);

            if (match) {
                tableModel.addRow(new Object[]{
                        p.getIdPelanggan(),
                        nik,
                        p.getNama(),
                        p.getNoHP(),
                        alamat,
                        ""
                });
            }
        }
    }

    private void showTambahDialog() {
        openPelangganDialog(null);
    }

    private void showEditRowDialog(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        Pelanggan p = manager.cariPelanggan(id);
        openPelangganDialog(p);
    }

    private void openPelangganDialog(Pelanggan existing) {
        String dialogTitle = existing != null ? "Edit Pelanggan - " + existing.getIdPelanggan() : "Tambah Pelanggan Baru";

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), dialogTitle, Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 24, 18, 24));
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        final Supplier<String> idSupplier;
        JComponent idComponent;
        if (existing != null) {
            idSupplier = existing::getIdPelanggan;
            idComponent = AppTheme.createReadOnlyValueLabel(existing.getIdPelanggan());
        } else {
            JTextField txtId = AppTheme.createStyledTextField(18);
            txtId.setText(manager.generateNextPelangganId());
            idSupplier = () -> txtId.getText().trim();
            idComponent = txtId;
        }

        JTextField txtNama = AppTheme.createStyledTextField(18);
        JTextField txtNik = AppTheme.createStyledTextField(18);
        JTextField txtHP = AppTheme.createStyledTextField(18);
        JTextField txtAlamat = AppTheme.createStyledTextField(18);

        if (existing != null) {
            txtNama.setText(existing.getNama());
            txtNik.setText(toEditableValue(existing.getNik()));
            txtHP.setText(existing.getNoHP());
            txtAlamat.setText(toEditableValue(existing.getAlamat()));
        }

        AppTheme.addFormRow(form, gbc, 0, AppTheme.createFormLabel("ID Pelanggan:"), idComponent);
        AppTheme.addFormRow(form, gbc, 1, "Nama Lengkap:", txtNama);
        AppTheme.addFormRow(form, gbc, 2, "NIK / KTP:", txtNik);
        AppTheme.addFormRow(form, gbc, 3, "No. HP:", txtHP);
        AppTheme.addFormRow(form, gbc, 4, "Alamat:", txtAlamat);

        JButton btnBatal = AppTheme.createOutlineButton("Batal", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        JButton btnSimpan = AppTheme.createButton(
                existing != null ? "Simpan Perubahan" : "Simpan Pelanggan",
                AppTheme.PRIMARY,
                Color.WHITE
        );

        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                String nama = txtNama.getText().trim();
                String nik = txtNik.getText().trim();
                String hp = txtHP.getText().trim();
                String alamat = txtAlamat.getText().trim();

                if (existing != null) {
                    existing.ubahData(nama, hp, nik, alamat);
                    manager.updatePelanggan(existing);
                    JOptionPane.showMessageDialog(dlg, "Data pelanggan berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    String id = idSupplier.get();
                    manager.tambahPelanggan(new Pelanggan(id, nama, hp, nik, alamat));
                    JOptionPane.showMessageDialog(dlg, "Pelanggan berhasil didaftarkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                }
                dlg.dispose();
                refreshTable();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        });

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(AppTheme.createDialogFooter(btnBatal, btnSimpan), BorderLayout.SOUTH);
        AppTheme.finishModalDialog(dlg, this, 480, btnSimpan);
    }

    private String toEditableValue(String value) {
        if (value == null) return "";
        String trimmed = value.trim();
        return (trimmed.isEmpty() || "-".equals(trimmed)) ? "" : trimmed;
    }

    private void prosesHapusRow(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        AppTheme.confirmAndDelete(
                this,
                "Apakah Anda yakin ingin menghapus pelanggan " + id + "?",
                "Konfirmasi Hapus Pelanggan",
                () -> manager.hapusPelanggan(id),
                "Pelanggan berhasil dihapus.",
                this::refreshTable
        );
    }
}
