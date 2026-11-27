package rental.gui;

import rental.model.Kendaraan;
import rental.model.Mobil;
import rental.model.Motor;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class KendaraanPanel extends JPanel {
    private static final Color GRID_LINE_COLOR = new Color(220, 229, 240);
    private static final Color ZEBRA_ROW_BG = new Color(245, 249, 255);
    private static final Color FOOTER_BG = new Color(248, 250, 252);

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
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setBackground(AppTheme.BG_LIGHT);

        JLabel title = new JLabel("Daftar Kendaraan");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY_DARK);
        topPanel.add(title, BorderLayout.WEST);

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBtns.setBackground(AppTheme.BG_LIGHT);

        JButton btnDetail = AppTheme.createOutlineButton("Detail & Foto", AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
        JButton btnTambah = AppTheme.createButton("+ Tambah Kendaraan", AppTheme.PRIMARY, Color.WHITE);

        btnDetail.addActionListener(e -> showDetailDialog());
        btnTambah.addActionListener(e -> showKendaraanDialog(null));

        actionBtns.add(btnDetail);
        actionBtns.add(btnTambah);
        topPanel.add(actionBtns, BorderLayout.EAST);

        // Filter Bar Card (GridBagLayout agar tidak pernah wrap/terpotong di lebar minimum)
        JPanel filterCard = AppTheme.createCardPanel(new Insets(12, 16, 12, 16));
        filterCard.setLayout(new GridBagLayout());
        GridBagConstraints fg = new GridBagConstraints();
        fg.gridy = 0;
        fg.anchor = GridBagConstraints.WEST;
        fg.fill = GridBagConstraints.NONE;

        fg.gridx = 0;
        fg.weightx = 0.0;
        fg.insets = new Insets(0, 0, 0, 8);
        filterCard.add(AppTheme.createFormLabel("Cari:"), fg);

        txtSearch = AppTheme.createStyledTextField(14);
        txtSearch.setMinimumSize(new Dimension(120, 34));
        txtSearch.setPreferredSize(new Dimension(200, 34));
        txtSearch.setToolTipText("Cari berdasarkan nomor plat atau merk kendaraan");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refreshTable(); }

            @Override
            public void removeUpdate(DocumentEvent e) { refreshTable(); }

            @Override
            public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
        fg.gridx = 1;
        fg.weightx = 1.0;
        fg.fill = GridBagConstraints.HORIZONTAL;
        fg.insets = new Insets(0, 0, 0, 14);
        filterCard.add(txtSearch, fg);

        fg.gridx = 2;
        fg.weightx = 0.0;
        fg.fill = GridBagConstraints.NONE;
        fg.insets = new Insets(0, 0, 0, 8);
        filterCard.add(AppTheme.createFormLabel("Jenis:"), fg);

        cbFilterJenis = AppTheme.createStyledComboBox(new String[]{"Semua Jenis", "Mobil", "Motor"});
        cbFilterJenis.setPreferredSize(new Dimension(126, 34));
        cbFilterJenis.setMinimumSize(new Dimension(118, 34));
        cbFilterJenis.addActionListener(e -> refreshTable());
        fg.gridx = 3;
        fg.insets = new Insets(0, 0, 0, 14);
        filterCard.add(cbFilterJenis, fg);

        fg.gridx = 4;
        fg.insets = new Insets(0, 0, 0, 8);
        filterCard.add(AppTheme.createFormLabel("Status:"), fg);

        cbFilterStatus = AppTheme.createStyledComboBox(new String[]{"Semua Status", Kendaraan.STATUS_TERSEDIA, Kendaraan.STATUS_DIGUNAKAN});
        cbFilterStatus.setPreferredSize(new Dimension(136, 34));
        cbFilterStatus.setMinimumSize(new Dimension(128, 34));
        cbFilterStatus.addActionListener(e -> refreshTable());
        fg.gridx = 5;
        fg.insets = new Insets(0, 0, 0, 12);
        filterCard.add(cbFilterStatus, fg);

        JButton btnReset = AppTheme.createOutlineButton("Reset", AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
        btnReset.setBorder(new EmptyBorder(6, 14, 6, 14));
        btnReset.setPreferredSize(new Dimension(80, 34));
        btnReset.setMinimumSize(new Dimension(76, 34));
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            cbFilterJenis.setSelectedIndex(0);
            cbFilterStatus.setSelectedIndex(0);
            refreshTable();
        });
        fg.gridx = 6;
        fg.insets = new Insets(0, 0, 0, 0);
        filterCard.add(btnReset, fg);

        JPanel northContainer = new JPanel(new BorderLayout(0, 12));
        northContainer.setBackground(AppTheme.BG_LIGHT);
        northContainer.add(topPanel, BorderLayout.NORTH);
        northContainer.add(filterCard, BorderLayout.SOUTH);
        add(northContainer, BorderLayout.NORTH);

        // Table Card
        JPanel tableCard = AppTheme.createCardPanel(new Insets(14, 14, 14, 14));
        tableCard.setLayout(new BorderLayout());

        String[] columns = {"Foto", "No. Plat", "Jenis", "Merk / Model", "Spesifikasi", "Tarif / Hari", "Status", "Aksi"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return c == 7; }
        };
        table = new JTable(tableModel) {
            @Override
            public boolean getScrollableTracksViewportWidth() {
                return getParent() != null && getMinimumSize().width <= getParent().getWidth();
            }
        };
        AppTheme.styleTable(table);
        table.setRowHeight(60);
        AppTheme.setColumnWidths(table, 92, 105, 74, 170, 185, 122, 108, 88);

        lockColumnWidth(table.getColumnModel().getColumn(0), 88, 92, 96);
        table.getColumnModel().getColumn(1).setMinWidth(88);
        lockColumnWidth(table.getColumnModel().getColumn(2), 66, 74, 88);
        table.getColumnModel().getColumn(3).setMinWidth(120);
        table.getColumnModel().getColumn(4).setMinWidth(140);
        table.getColumnModel().getColumn(5).setMinWidth(104);
        lockColumnWidth(table.getColumnModel().getColumn(6), 98, 108, 118);

        // Penyelarasan Header untuk kolom ikon, nominal, status, dan aksi
        table.getColumnModel().getColumn(0).setHeaderRenderer(createAlignedHeaderRenderer(SwingConstants.CENTER));
        table.getColumnModel().getColumn(5).setHeaderRenderer(createAlignedHeaderRenderer(SwingConstants.RIGHT));
        table.getColumnModel().getColumn(6).setHeaderRenderer(createAlignedHeaderRenderer(SwingConstants.CENTER));
        table.getColumnModel().getColumn(7).setHeaderRenderer(createAlignedHeaderRenderer(SwingConstants.CENTER));

        // Renderer Thumbnail Foto
        table.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int r, int c) {
                super.getTableCellRendererComponent(t, "", isSel, false, r, c);
                setOpaque(true);
                setHorizontalAlignment(SwingConstants.CENTER);
                setBackground(isSel ? AppTheme.PRIMARY_LIGHT : (r % 2 == 0 ? Color.WHITE : ZEBRA_ROW_BG));
                setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, GRID_LINE_COLOR));
                String imgPath = val != null ? val.toString() : null;
                setIcon(AppTheme.loadVehicleImageIcon(imgPath, 72, 46));
                return this;
            }
        });

        // Renderer Kolom Tarif (Rata Kanan)
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, isSel, false, r, c);
                lbl.setOpaque(true);
                lbl.setHorizontalAlignment(SwingConstants.RIGHT);
                if (isSel) {
                    lbl.setBackground(AppTheme.PRIMARY_LIGHT);
                    lbl.setForeground(AppTheme.PRIMARY_DARK);
                    lbl.setFont(AppTheme.FONT_BOLD);
                } else {
                    lbl.setBackground(r % 2 == 0 ? Color.WHITE : ZEBRA_ROW_BG);
                    lbl.setForeground(AppTheme.TEXT_PRIMARY);
                    lbl.setFont(AppTheme.FONT_BODY);
                }
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, GRID_LINE_COLOR),
                        new EmptyBorder(0, 12, 0, 12)
                ));
                return lbl;
            }
        });

        // Renderer Kolom Status (Pill kapsul membulat)
        table.getColumnModel().getColumn(6).setCellRenderer(AppTheme.createStatusPillRenderer());

        // Tombol Aksi Edit & Hapus langsung pada baris tabel
        AppTheme.installRowEditDeleteActions(
                table,
                7,
                this::showEditRowDialog,
                this::prosesHapusRow,
                "Edit Data Kendaraan",
                "Hapus Kendaraan"
        );

        // Double click baris (selain kolom Aksi) untuk melihat foto & detail
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0 && table.columnAtPoint(e.getPoint()) != 7) {
                    showDetailDialog();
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

    private static void lockColumnWidth(TableColumn col, int min, int pref, int max) {
        col.setMinWidth(min);
        col.setPreferredWidth(pref);
        col.setMaxWidth(max);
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
        String fJenis = (String) cbFilterJenis.getSelectedItem();
        String fStatus = (String) cbFilterStatus.getSelectedItem();

        for (Kendaraan k : manager.getDaftarKendaraan()) {
            boolean matchSearch = search.isEmpty() ||
                    k.getNoPlat().toLowerCase().contains(search) ||
                    k.getMerk().toLowerCase().contains(search);

            boolean matchJenis = "Semua Jenis".equals(fJenis) || k.getJenis().equalsIgnoreCase(fJenis);
            boolean matchStatus = "Semua Status".equals(fStatus) ||
                    (Kendaraan.STATUS_TERSEDIA.equals(fStatus) && k.isTersedia()) ||
                    (Kendaraan.STATUS_DIGUNAKAN.equals(fStatus) && !k.isTersedia());

            if (matchSearch && matchJenis && matchStatus) {
                tableModel.addRow(new Object[]{
                        k.getGambarPath(),
                        k.getNoPlat(),
                        k.getJenis(),
                        k.getMerk(),
                        k.getDetailKhusus(),
                        AppTheme.formatRupiah(k.getTarifPerHari()),
                        k.getStatusText(),
                        ""
                });
            }
        }
    }

    private void showEditRowDialog(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }
        String noPlat = (String) tableModel.getValueAt(row, 1);
        Kendaraan k = manager.cariKendaraan(noPlat);
        if (k == null) {
            return;
        }
        showKendaraanDialog(k);
    }

    private void showKendaraanDialog(Kendaraan existing) {
        String dialogTitle = existing != null ? "Edit Kendaraan - " + existing.getNoPlat() : "Tambah Kendaraan Baru";
        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), dialogTitle, Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setLayout(new BorderLayout(0, 0));
        dlg.getContentPane().setBackground(Color.WHITE);

        // Main Split: Form di kiri, Upload Foto di kanan
        JPanel bodyPanel = new JPanel(new BorderLayout(20, 0));
        bodyPanel.setBackground(Color.WHITE);
        bodyPanel.setBorder(new EmptyBorder(20, 24, 18, 24));

        // Form Fields
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JComboBox<String> cbJenis = AppTheme.createStyledComboBox(new String[]{"Mobil", "Motor"});
        JTextField txtPlat = AppTheme.createStyledTextField(16);
        JTextField txtMerk = AppTheme.createStyledTextField(16);
        JTextField txtTarif = AppTheme.createStyledTextField(16);
        JLabel lblSpesifik = AppTheme.createFormLabel("Kapasitas Mesin (cc):");
        Dimension fixedLabelSize = lblSpesifik.getPreferredSize();
        lblSpesifik.setPreferredSize(fixedLabelSize);
        lblSpesifik.setMinimumSize(fixedLabelSize);
        lblSpesifik.setText("Jumlah Kursi:");

        JTextField txtSpesifik = AppTheme.createStyledTextField(16);
        JComboBox<String> cbTransmisi = AppTheme.createStyledComboBox(new String[]{"Matic", "Manual"});

        if (existing != null) {
            txtMerk.setText(existing.getMerk());
            txtTarif.setText(String.valueOf(existing.getTarifPerHari()));
            switch (existing) {
                case Mobil m -> {
                    lblSpesifik.setText("Jumlah Kursi:");
                    txtSpesifik.setText(String.valueOf(m.getJumlahKursi()));
                    cbTransmisi.setSelectedItem(m.getJenisTransmisi());
                }
                case Motor m -> {
                    lblSpesifik.setText("Kapasitas Mesin (cc):");
                    txtSpesifik.setText(String.valueOf(m.getKapasitasMesin()));
                    cbTransmisi.setSelectedItem(m.getJenisTransmisi());
                }
                default -> {}
            }
        } else {
            cbJenis.addActionListener(e -> {
                if ("Mobil".equals(cbJenis.getSelectedItem())) {
                    lblSpesifik.setText("Jumlah Kursi:");
                } else {
                    lblSpesifik.setText("Kapasitas Mesin (cc):");
                }
            });
        }

        int rowIdx = 0;
        if (existing != null) {
            JLabel lblPlatVal = new JLabel(existing.getNoPlat() + " (" + existing.getJenis() + ")");
            lblPlatVal.setFont(AppTheme.FONT_BOLD);
            lblPlatVal.setForeground(AppTheme.PRIMARY_DARK);
            lblPlatVal.setBorder(new EmptyBorder(6, 2, 6, 2));
            addFormRow(form, gbc, rowIdx++, AppTheme.createFormLabel("Nomor Plat:"), lblPlatVal);
        } else {
            addFormRow(form, gbc, rowIdx++, AppTheme.createFormLabel("Jenis Kendaraan:"), cbJenis);
            addFormRow(form, gbc, rowIdx++, AppTheme.createFormLabel("Nomor Plat:"), txtPlat);
        }
        addFormRow(form, gbc, rowIdx++, AppTheme.createFormLabel("Merk / Model:"), txtMerk);
        addFormRow(form, gbc, rowIdx++, AppTheme.createFormLabel("Tarif / Hari (Rp):"), txtTarif);
        addFormRow(form, gbc, rowIdx++, lblSpesifik, txtSpesifik);
        addFormRow(form, gbc, rowIdx, AppTheme.createFormLabel("Transmisi:"), cbTransmisi);

        bodyPanel.add(form, BorderLayout.CENTER);

        // Panel Upload Foto di Kanan
        AppTheme.RoundedPanel photoCard = new AppTheme.RoundedPanel(14, FOOTER_BG, AppTheme.BORDER_COLOR);
        photoCard.setLayout(new BoxLayout(photoCard, BoxLayout.Y_AXIS));
        photoCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        photoCard.setPreferredSize(new Dimension(224, 316));

        JLabel lblFotoHeader = new JLabel("Foto Kendaraan");
        lblFotoHeader.setFont(AppTheme.FONT_BOLD);
        lblFotoHeader.setForeground(AppTheme.PRIMARY_DARK);
        lblFotoHeader.setAlignmentX(Component.CENTER_ALIGNMENT);

        String initialPath = existing != null ? existing.getGambarPath() : null;
        boolean hasInitialPhoto = initialPath != null && !initialPath.trim().isEmpty();

        JLabel lblPreview = new JLabel();
        lblPreview.setPreferredSize(new Dimension(190, 136));
        lblPreview.setMaximumSize(new Dimension(190, 136));
        lblPreview.setHorizontalAlignment(SwingConstants.CENTER);
        lblPreview.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblPreview.setIcon(AppTheme.loadVehicleImageIcon(initialPath, 190, 136));

        String initialFileName = hasInitialPhoto ? new File(initialPath).getName() : "Belum ada foto";
        JLabel lblFileName = new JLabel(initialFileName);
        lblFileName.setFont(AppTheme.FONT_SMALL);
        lblFileName.setForeground(AppTheme.TEXT_MUTED);
        lblFileName.setHorizontalAlignment(SwingConstants.CENTER);
        lblFileName.setPreferredSize(new Dimension(190, 18));
        lblFileName.setMaximumSize(new Dimension(190, 18));
        lblFileName.setToolTipText(hasInitialPhoto ? initialFileName : null);
        lblFileName.setAlignmentX(Component.CENTER_ALIGNMENT);

        AtomicReference<File> selectedImageFile = new AtomicReference<>(null);
        AtomicBoolean removeImageRequested = new AtomicBoolean(false);

        JButton btnPilihFoto = AppTheme.createButton("Pilih Foto", AppTheme.ACCENT_BLUE, Color.WHITE);
        btnPilihFoto.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnPilihFoto.setPreferredSize(new Dimension(190, 34));
        btnPilihFoto.setMaximumSize(new Dimension(190, 34));
        btnPilihFoto.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnHapusFoto = AppTheme.createOutlineButton("Hapus Foto", AppTheme.BORDER_COLOR, AppTheme.TEXT_MUTED);
        btnHapusFoto.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnHapusFoto.setPreferredSize(new Dimension(190, 34));
        btnHapusFoto.setMaximumSize(new Dimension(190, 34));
        btnHapusFoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnHapusFoto.setVisible(hasInitialPhoto);

        btnPilihFoto.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Pilih Foto Kendaraan");
            chooser.setFileFilter(new FileNameExtensionFilter("File Gambar (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));
            if (chooser.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                File chosen = chooser.getSelectedFile();
                selectedImageFile.set(chosen);
                removeImageRequested.set(false);
                lblPreview.setIcon(AppTheme.loadVehicleImageIcon(chosen.getAbsolutePath(), 190, 136));
                lblFileName.setText(chosen.getName());
                lblFileName.setToolTipText(chosen.getName());
                btnHapusFoto.setVisible(true);
                photoCard.revalidate();
                photoCard.repaint();
            }
        });

        btnHapusFoto.addActionListener(e -> {
            selectedImageFile.set(null);
            removeImageRequested.set(true);
            lblPreview.setIcon(AppTheme.createPlaceholderIcon(190, 136));
            lblFileName.setText("Belum ada foto");
            lblFileName.setToolTipText(null);
            btnHapusFoto.setVisible(false);
            photoCard.revalidate();
            photoCard.repaint();
        });

        photoCard.add(lblFotoHeader);
        photoCard.add(Box.createVerticalStrut(10));
        photoCard.add(lblPreview);
        photoCard.add(Box.createVerticalStrut(8));
        photoCard.add(lblFileName);
        photoCard.add(Box.createVerticalStrut(12));
        photoCard.add(btnPilihFoto);
        photoCard.add(Box.createVerticalStrut(8));
        photoCard.add(btnHapusFoto);
        photoCard.add(Box.createVerticalGlue());

        bodyPanel.add(photoCard, BorderLayout.EAST);

        // Footer Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(FOOTER_BG);
        btnPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR),
                new EmptyBorder(0, 14, 0, 14)
        ));
        JButton btnBatal = AppTheme.createOutlineButton("Batal", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        JButton btnSimpan = AppTheme.createButton(existing != null ? "Simpan Perubahan" : "Simpan Kendaraan", AppTheme.PRIMARY, Color.WHITE);

        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                String merk = txtMerk.getText().trim();
                long tarif = Long.parseLong(txtTarif.getText().trim());
                int spesifik = Integer.parseInt(txtSpesifik.getText().trim());
                String transmisi = (String) cbTransmisi.getSelectedItem();

                if (existing != null) {
                    switch (existing) {
                        case Mobil mobil -> mobil.ubahData(merk, tarif, spesifik, transmisi);
                        case Motor motor -> motor.ubahData(merk, tarif, spesifik, transmisi);
                        default -> {}
                    }
                    if (selectedImageFile.get() != null) {
                        existing.setGambarPath(AppTheme.copyVehicleImage(selectedImageFile.get(), existing.getNoPlat()));
                    } else if (removeImageRequested.get()) {
                        existing.setGambarPath(null);
                    }
                    manager.updateKendaraan(existing);
                    JOptionPane.showMessageDialog(dlg, "Data kendaraan berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    String plat = txtPlat.getText().trim();
                    Kendaraan baru = "Mobil".equals(cbJenis.getSelectedItem())
                            ? new Mobil(plat, merk, tarif, spesifik, transmisi)
                            : new Motor(plat, merk, tarif, spesifik, transmisi);
                    if (selectedImageFile.get() != null) {
                        baru.setGambarPath(AppTheme.copyVehicleImage(selectedImageFile.get(), baru.getNoPlat()));
                    }
                    manager.tambahKendaraan(baru);
                    JOptionPane.showMessageDialog(dlg, "Kendaraan berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                }

                dlg.dispose();
                refreshTable();
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(dlg, "Tarif dan spesifikasi (kursi/cc) harus berupa angka valid!", "Kesalahan Input", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            } catch (IOException ioEx) {
                JOptionPane.showMessageDialog(dlg, "Gagal menyimpan file gambar: " + ioEx.getMessage(), "Kesalahan File", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(btnBatal);
        btnPanel.add(btnSimpan);

        dlg.add(bodyPanel, BorderLayout.CENTER);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.getRootPane().setDefaultButton(btnSimpan);
        installEscapeClose(dlg);

        dlg.pack();
        Dimension pref = dlg.getPreferredSize();
        dlg.setSize(new Dimension(Math.max(690, pref.width), pref.height));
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

    private void showDetailDialog() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kendaraan terlebih dahulu untuk melihat detailnya.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String noPlat = (String) tableModel.getValueAt(row, 1);
        Kendaraan k = manager.cariKendaraan(noPlat);
        if (k == null) {
            return;
        }

        JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Detail Kendaraan - " + k.getNoPlat(), Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 24, 18, 24));

        JLabel lblPhoto = new JLabel(AppTheme.loadVehicleImageIcon(k.getGambarPath(), 412, 232));
        lblPhoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(lblPhoto);
        content.add(Box.createVerticalStrut(16));

        AppTheme.RoundedPanel infoGrid = new AppTheme.RoundedPanel(new GridBagLayout(), 14, FOOTER_BG, AppTheme.BORDER_COLOR);
        infoGrid.setBorder(new EmptyBorder(14, 16, 14, 16));
        infoGrid.setAlignmentX(Component.CENTER_ALIGNMENT);

        GridBagConstraints ig = new GridBagConstraints();
        ig.anchor = GridBagConstraints.WEST;
        ig.fill = GridBagConstraints.HORIZONTAL;

        addDetailRow(infoGrid, ig, 0, "No. Plat / Jenis:", createDetailValue(k.getNoPlat() + " (" + k.getJenis() + ")", true));
        addDetailRow(infoGrid, ig, 1, "Merk / Model:", createDetailValue(k.getMerk(), false));
        addDetailRow(infoGrid, ig, 2, "Spesifikasi:", createDetailValue(k.getDetailKhusus(), false));
        addDetailRow(infoGrid, ig, 3, "Tarif / Hari:", createDetailValue(AppTheme.formatRupiah(k.getTarifPerHari()), true));

        JLabel lblStat = AppTheme.createPillLabel(
                k.getStatusText(),
                k.isTersedia() ? new Color(209, 250, 229) : new Color(254, 243, 199),
                k.isTersedia() ? new Color(6, 95, 70) : new Color(146, 64, 14)
        );
        JPanel statWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statWrap.setOpaque(false);
        statWrap.add(lblStat);
        addDetailRow(infoGrid, ig, 4, "Status:", statWrap);

        content.add(infoGrid);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(FOOTER_BG);
        btnPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR),
                new EmptyBorder(0, 14, 0, 14)
        ));
        JButton btnEdit = AppTheme.createOutlineButton("Edit Kendaraan", AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
        JButton btnTutup = AppTheme.createButton("Tutup", AppTheme.PRIMARY, Color.WHITE);

        btnEdit.addActionListener(e -> {
            dlg.dispose();
            showKendaraanDialog(k);
        });
        btnTutup.addActionListener(e -> dlg.dispose());

        btnPanel.add(btnEdit);
        btnPanel.add(btnTutup);

        dlg.add(content, BorderLayout.CENTER);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.getRootPane().setDefaultButton(btnTutup);
        installEscapeClose(dlg);

        dlg.pack();
        Dimension pref = dlg.getPreferredSize();
        dlg.setSize(new Dimension(Math.max(468, pref.width), pref.height));
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private static JLabel createDetailValue(String text, boolean highlight) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(highlight ? AppTheme.FONT_BOLD : AppTheme.FONT_BODY);
        lbl.setForeground(highlight ? AppTheme.PRIMARY_DARK : AppTheme.TEXT_PRIMARY);
        return lbl;
    }

    private static void addDetailRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, JComponent valueComp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(4, 0, 4, 16);
        panel.add(AppTheme.createFormLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 0, 4, 0);
        panel.add(valueComp, gbc);
    }

    private static void installEscapeClose(JDialog dlg) {
        dlg.getRootPane().registerKeyboardAction(
                e -> dlg.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private void prosesHapusRow(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }

        String noPlat = (String) tableModel.getValueAt(row, 1);
        int konfirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus kendaraan dengan plat " + noPlat + "?",
                "Konfirmasi Hapus Kendaraan",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (konfirm == JOptionPane.YES_OPTION) {
            try {
                manager.hapusKendaraan(noPlat);
                JOptionPane.showMessageDialog(this, "Kendaraan berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
