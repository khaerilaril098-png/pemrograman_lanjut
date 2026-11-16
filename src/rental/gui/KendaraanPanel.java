package rental.gui;

import rental.model.Kendaraan;
import rental.model.Mobil;
import rental.model.Motor;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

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

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBtns.setBackground(AppTheme.BG_LIGHT);

        JButton btnTambah = AppTheme.createButton("+ Tambah Kendaraan", AppTheme.PRIMARY, Color.WHITE);
        JButton btnDetail = AppTheme.createOutlineButton("Lihat Foto", AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
        JButton btnEdit = AppTheme.createButton("Edit Data", AppTheme.ACCENT_BLUE, Color.WHITE);
        JButton btnHapus = AppTheme.createButton("Hapus", AppTheme.DANGER, Color.WHITE);

        btnTambah.addActionListener(e -> showKendaraanDialog(null));
        btnDetail.addActionListener(e -> showDetailDialog());
        btnEdit.addActionListener(e -> showEditSelectedDialog());
        btnHapus.addActionListener(e -> prosesHapus());

        actionBtns.add(btnTambah);
        actionBtns.add(btnDetail);
        actionBtns.add(btnEdit);
        actionBtns.add(btnHapus);
        topPanel.add(actionBtns, BorderLayout.EAST);

        // Filter Bar Card
        JPanel filterCard = AppTheme.createCardPanel(new Insets(12, 16, 12, 16));
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 2));

        JLabel lblCari = AppTheme.createFormLabel("Cari Plat / Merk:");
        filterCard.add(lblCari);

        txtSearch = AppTheme.createStyledTextField(15);
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) { refreshTable(); }
        });
        filterCard.add(txtSearch);

        filterCard.add(Box.createHorizontalStrut(6));
        filterCard.add(AppTheme.createFormLabel("Jenis:"));

        cbFilterJenis = AppTheme.createStyledComboBox(new String[]{"Semua Jenis", "Mobil", "Motor"});
        cbFilterJenis.setPreferredSize(new Dimension(130, 34));
        cbFilterJenis.addActionListener(e -> refreshTable());
        filterCard.add(cbFilterJenis);

        filterCard.add(Box.createHorizontalStrut(6));
        filterCard.add(AppTheme.createFormLabel("Status:"));

        cbFilterStatus = AppTheme.createStyledComboBox(new String[]{"Semua Status", Kendaraan.STATUS_TERSEDIA, Kendaraan.STATUS_DIGUNAKAN});
        cbFilterStatus.setPreferredSize(new Dimension(145, 34));
        cbFilterStatus.addActionListener(e -> refreshTable());
        filterCard.add(cbFilterStatus);

        filterCard.add(Box.createHorizontalStrut(6));
        JButton btnReset = AppTheme.createOutlineButton("Reset", AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
        btnReset.setPreferredSize(new Dimension(85, 34));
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
        JPanel tableCard = AppTheme.createCardPanel(new Insets(14, 14, 14, 14));
        tableCard.setLayout(new BorderLayout());

        String[] columns = {"Foto", "No. Plat", "Jenis", "Merk / Tipe Kendaraan", "Spesifikasi Detail", "Tarif Sewa / Hari", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        AppTheme.styleTable(table);
        table.setRowHeight(58);
        AppTheme.setColumnWidths(table, 92, 105, 80, 175, 200, 130, 125);

        // Renderer Thumbnail Foto
        table.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int r, int c) {
                JLabel lbl = new JLabel();
                lbl.setOpaque(true);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setBackground(isSel ? AppTheme.PRIMARY_LIGHT : (r % 2 == 0 ? Color.WHITE : new Color(245, 249, 255)));
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(220, 229, 240)));
                String imgPath = val != null ? val.toString() : null;
                lbl.setIcon(AppTheme.loadVehicleImageIcon(imgPath, 72, 46));
                return lbl;
            }
        });

        // Renderer Kolom Status (Pill kapsul membulat)
        table.getColumnModel().getColumn(6).setCellRenderer(AppTheme.createStatusPillRenderer());

        // Double click baris untuk melihat foto & detail
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    showDetailDialog();
                }
            }
        });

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
                        k.getStatusText()
                });
            }
        }
    }

    private void showEditSelectedDialog() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kendaraan yang ingin diedit dari tabel terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String noPlat = (String) tableModel.getValueAt(row, 1);
        Kendaraan k = manager.cariKendaraan(noPlat);
        showKendaraanDialog(k);
    }

    private void showKendaraanDialog(Kendaraan existing) {
        boolean isEdit = existing != null;
        String dialogTitle = isEdit ? "Edit Data Kendaraan - " + existing.getNoPlat() : "Tambah Kendaraan Baru";
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), dialogTitle, true);
        dlg.setLayout(new BorderLayout(0, 0));
        dlg.setSize(680, 440);
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Color.WHITE);

        // Main Split: Form di kiri, Upload Foto di kanan
        JPanel bodyPanel = new JPanel(new BorderLayout(20, 0));
        bodyPanel.setBackground(Color.WHITE);
        bodyPanel.setBorder(new EmptyBorder(22, 24, 16, 24));

        // Form Fields (GridBagLayout agar rapi dan proporsional)
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 12);
        gbc.anchor = GridBagConstraints.WEST;

        JComboBox<String> cbJenis = AppTheme.createStyledComboBox(new String[]{"Mobil", "Motor"});
        JTextField txtPlat = AppTheme.createStyledTextField(16);
        JTextField txtMerk = AppTheme.createStyledTextField(16);
        JTextField txtTarif = AppTheme.createStyledTextField(16);
        JLabel lblSpesifik = AppTheme.createFormLabel("Jumlah Kursi:");
        JTextField txtSpesifik = AppTheme.createStyledTextField(16);
        JComboBox<String> cbTransmisi = AppTheme.createStyledComboBox(new String[]{"Matic", "Manual"});

        if (isEdit) {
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
        if (isEdit) {
            JLabel lblPlatVal = new JLabel(existing.getNoPlat() + " (" + existing.getJenis() + ")");
            lblPlatVal.setFont(AppTheme.FONT_BOLD);
            lblPlatVal.setForeground(AppTheme.PRIMARY_DARK);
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
        AppTheme.RoundedPanel photoCard = new AppTheme.RoundedPanel(14, new Color(248, 250, 252), AppTheme.BORDER_COLOR);
        photoCard.setLayout(new BoxLayout(photoCard, BoxLayout.Y_AXIS));
        photoCard.setBorder(new EmptyBorder(14, 14, 14, 14));
        photoCard.setPreferredSize(new Dimension(225, 290));

        JLabel lblFotoHeader = new JLabel("Foto Kendaraan");
        lblFotoHeader.setFont(AppTheme.FONT_BOLD);
        lblFotoHeader.setForeground(AppTheme.PRIMARY_DARK);
        lblFotoHeader.setAlignmentX(Component.CENTER_ALIGNMENT);

        String initialPath = isEdit ? existing.getGambarPath() : null;
        JLabel lblPreview = new JLabel();
        lblPreview.setPreferredSize(new Dimension(190, 136));
        lblPreview.setMaximumSize(new Dimension(190, 136));
        lblPreview.setHorizontalAlignment(SwingConstants.CENTER);
        lblPreview.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblPreview.setIcon(AppTheme.loadVehicleImageIcon(initialPath, 190, 136));

        JLabel lblFileName = new JLabel(initialPath != null ? new File(initialPath).getName() : "Belum ada file dipilih");
        lblFileName.setFont(AppTheme.FONT_SMALL);
        lblFileName.setForeground(AppTheme.TEXT_MUTED);
        lblFileName.setAlignmentX(Component.CENTER_ALIGNMENT);

        AtomicReference<File> selectedImageFile = new AtomicReference<>(null);
        AtomicBoolean removeImageRequested = new AtomicBoolean(false);

        JButton btnPilihFoto = AppTheme.createButton("Pilih Gambar...", AppTheme.ACCENT_BLUE, Color.WHITE);
        btnPilihFoto.setMaximumSize(new Dimension(190, 34));
        btnPilihFoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnPilihFoto.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Pilih Foto Kendaraan");
            chooser.setFileFilter(new FileNameExtensionFilter("File Gambar (JPG, PNG, WEBP, GIF)", "jpg", "jpeg", "png", "webp", "gif"));
            if (chooser.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                File chosen = chooser.getSelectedFile();
                selectedImageFile.set(chosen);
                removeImageRequested.set(false);
                lblPreview.setIcon(AppTheme.loadVehicleImageIcon(chosen.getAbsolutePath(), 190, 136));
                lblFileName.setText(chosen.getName());
            }
        });

        JButton btnHapusFoto = AppTheme.createOutlineButton("Hapus Foto", AppTheme.BORDER_COLOR, AppTheme.TEXT_MUTED);
        btnHapusFoto.setMaximumSize(new Dimension(190, 32));
        btnHapusFoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnHapusFoto.addActionListener(e -> {
            selectedImageFile.set(null);
            removeImageRequested.set(true);
            lblPreview.setIcon(AppTheme.createPlaceholderIcon(190, 136));
            lblFileName.setText("Foto dihapus");
        });

        photoCard.add(lblFotoHeader);
        photoCard.add(Box.createVerticalStrut(10));
        photoCard.add(lblPreview);
        photoCard.add(Box.createVerticalStrut(8));
        photoCard.add(lblFileName);
        photoCard.add(Box.createVerticalStrut(12));
        photoCard.add(btnPilihFoto);
        photoCard.add(Box.createVerticalStrut(6));
        photoCard.add(btnHapusFoto);

        bodyPanel.add(photoCard, BorderLayout.EAST);

        // Footer Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR));
        JButton btnBatal = AppTheme.createOutlineButton("Batal", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        JButton btnSimpan = AppTheme.createButton(isEdit ? "Simpan Perubahan" : "Simpan Kendaraan", AppTheme.PRIMARY, Color.WHITE);

        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                String merk = txtMerk.getText().trim();
                long tarif = Long.parseLong(txtTarif.getText().trim());
                int spesifik = Integer.parseInt(txtSpesifik.getText().trim());
                String transmisi = (String) cbTransmisi.getSelectedItem();

                if (isEdit) {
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

    private void showDetailDialog() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kendaraan dari tabel untuk melihat foto dan detailnya.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String noPlat = (String) tableModel.getValueAt(row, 1);
        Kendaraan k = manager.cariKendaraan(noPlat);

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Detail Kendaraan - " + k.getNoPlat(), true);
        dlg.setLayout(new BorderLayout());
        dlg.setSize(460, 480);
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(20, 24, 16, 24));

        JLabel lblPhoto = new JLabel(AppTheme.loadVehicleImageIcon(k.getGambarPath(), 400, 230));
        lblPhoto.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(lblPhoto);
        content.add(Box.createVerticalStrut(16));

        AppTheme.RoundedPanel infoGrid = new AppTheme.RoundedPanel(new GridLayout(5, 2, 10, 8), 14, new Color(248, 250, 252), AppTheme.BORDER_COLOR);
        infoGrid.setBorder(new EmptyBorder(12, 16, 12, 16));
        infoGrid.setMaximumSize(new Dimension(410, 168));

        infoGrid.add(AppTheme.createFormLabel("No. Plat / Jenis:"));
        infoGrid.add(new JLabel(k.getNoPlat() + " (" + k.getJenis() + ")"));
        infoGrid.add(AppTheme.createFormLabel("Merk / Model:"));
        infoGrid.add(new JLabel(k.getMerk()));
        infoGrid.add(AppTheme.createFormLabel("Spesifikasi:"));
        infoGrid.add(new JLabel(k.getDetailKhusus()));
        infoGrid.add(AppTheme.createFormLabel("Tarif per Hari:"));
        infoGrid.add(new JLabel(AppTheme.formatRupiah(k.getTarifPerHari())));
        infoGrid.add(AppTheme.createFormLabel("Status:"));
        JLabel lblStat = AppTheme.createPillLabel(
                k.getStatusText(),
                k.isTersedia() ? new Color(209, 250, 229) : new Color(254, 243, 199),
                k.isTersedia() ? new Color(6, 95, 70) : new Color(146, 64, 14)
        );
        JPanel statWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statWrap.setOpaque(false);
        statWrap.add(lblStat);
        infoGrid.add(statWrap);

        content.add(infoGrid);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR));
        JButton btnEdit = AppTheme.createOutlineButton("Edit & Ganti Foto", AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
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
        dlg.setVisible(true);
    }

    private void prosesHapus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kendaraan yang ingin dihapus dari tabel.", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
