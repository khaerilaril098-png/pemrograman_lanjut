package rental.gui;

import rental.model.Pelanggan;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PelangganPanel extends JPanel {
    private static final Color GRID_LINE_COLOR = new Color(220, 229, 240);
    private static final Color FOOTER_BG = new Color(248, 250, 252);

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
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setBackground(AppTheme.BG_LIGHT);

        JLabel title = new JLabel("Daftar Pelanggan");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY_DARK);
        topPanel.add(title, BorderLayout.WEST);

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBtns.setBackground(AppTheme.BG_LIGHT);

        JButton btnTambah = AppTheme.createButton("+ Tambah Pelanggan", AppTheme.PRIMARY, Color.WHITE);
        btnTambah.addActionListener(e -> showTambahDialog());

        actionBtns.add(btnTambah);
        topPanel.add(actionBtns, BorderLayout.EAST);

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
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refreshTable(); }

            @Override
            public void removeUpdate(DocumentEvent e) { refreshTable(); }

            @Override
            public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
        fg.gridx = 1;
        fg.weightx = 0.0;
        fg.insets = new Insets(0, 0, 0, 10);
        filterCard.add(txtSearch, fg);

        JButton btnReset = AppTheme.createOutlineButton("Reset", AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
        btnReset.setBorder(new EmptyBorder(6, 14, 6, 14));
        btnReset.setPreferredSize(new Dimension(80, 34));
        btnReset.setMinimumSize(new Dimension(76, 34));
        btnReset.addActionListener(e -> {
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
        table = new JTable(tableModel) {
            @Override
            public boolean getScrollableTracksViewportWidth() {
                return getParent() != null && getMinimumSize().width <= getParent().getWidth();
            }
        };
        AppTheme.styleTable(table);
        table.setRowHeight(40);
        AppTheme.setColumnWidths(table, 88, 150, 180, 138, 220, 88);

        TableColumn idCol = table.getColumnModel().getColumn(0);
        idCol.setMinWidth(76);
        idCol.setMaxWidth(110);
        table.getColumnModel().getColumn(1).setMinWidth(135);
        table.getColumnModel().getColumn(2).setMinWidth(140);
        table.getColumnModel().getColumn(3).setMinWidth(120);
        table.getColumnModel().getColumn(4).setMinWidth(150);

        table.getColumnModel().getColumn(5).setHeaderRenderer(createAlignedHeaderRenderer(SwingConstants.CENTER));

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

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(GRID_LINE_COLOR));
        scroll.getViewport().setBackground(Color.WHITE);
        tableCard.add(scroll, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
        refreshTable();
    }

    private static DefaultTableCellRenderer createAlignedHeaderRenderer(int alignment) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                lbl.setOpaque(true);
                lbl.setBackground(AppTheme.PRIMARY);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(AppTheme.FONT_BOLD);
                lbl.setHorizontalAlignment(alignment);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, AppTheme.PRIMARY_DARK),
                        new EmptyBorder(0, 12, 0, 12)
                ));
                return lbl;
            }
        };
    }

    public final void refreshTable() {
        if (table.isEditing()) {
            table.getCellEditor().cancelCellEditing();
        }
        tableModel.setRowCount(0);
        String search = txtSearch.getText().trim().toLowerCase();

        for (Pelanggan p : manager.getDaftarPelanggan()) {
            String nik = safeDisplayText(p.getNik());
            String alamat = safeDisplayText(p.getAlamat());
            boolean match = search.isEmpty() ||
                    p.getIdPelanggan().toLowerCase().contains(search) ||
                    nik.toLowerCase().contains(search) ||
                    p.getNama().toLowerCase().contains(search) ||
                    p.getNoHP().toLowerCase().contains(search) ||
                    alamat.toLowerCase().contains(search);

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
        if (p == null) {
            return;
        }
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

        JTextField txtId = AppTheme.createStyledTextField(18);
        JComponent idComponent;
        if (existing != null) {
            JLabel lblIdVal = new JLabel(existing.getIdPelanggan());
            lblIdVal.setFont(AppTheme.FONT_BOLD);
            lblIdVal.setForeground(AppTheme.PRIMARY_DARK);
            lblIdVal.setBorder(new EmptyBorder(6, 2, 6, 2));
            idComponent = lblIdVal;
        } else {
            txtId.setText(manager.generateNextPelangganId());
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

        addFormRow(form, gbc, 0, AppTheme.createFormLabel("ID Pelanggan:"), idComponent);
        addFormRow(form, gbc, 1, AppTheme.createFormLabel("Nama Lengkap:"), txtNama);
        addFormRow(form, gbc, 2, AppTheme.createFormLabel("NIK / KTP:"), txtNik);
        addFormRow(form, gbc, 3, AppTheme.createFormLabel("No. HP:"), txtHP);
        addFormRow(form, gbc, 4, AppTheme.createFormLabel("Alamat:"), txtAlamat);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(FOOTER_BG);
        btnPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR),
                new EmptyBorder(0, 14, 0, 14)
        ));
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
                    String id = txtId.getText().trim();
                    manager.tambahPelanggan(new Pelanggan(id, nama, hp, nik, alamat));
                    JOptionPane.showMessageDialog(dlg, "Pelanggan berhasil didaftarkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                }
                dlg.dispose();
                refreshTable();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(btnBatal);
        btnPanel.add(btnSimpan);

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.getRootPane().setDefaultButton(btnSimpan);
        dlg.getRootPane().registerKeyboardAction(
                e -> dlg.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        dlg.pack();
        Dimension pref = dlg.getPreferredSize();
        dlg.setSize(new Dimension(Math.max(480, pref.width), pref.height));
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private String safeDisplayText(String value) {
        return (value == null || value.trim().isEmpty()) ? "-" : value.trim();
    }

    private String toEditableValue(String value) {
        if (value == null) return "";
        String trimmed = value.trim();
        return (trimmed.isEmpty() || "-".equals(trimmed)) ? "" : trimmed;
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
        if (row < 0 || row >= tableModel.getRowCount()) {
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
