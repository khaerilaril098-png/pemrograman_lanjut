package rental.gui;

import rental.config.AppConfig;
import rental.model.Kendaraan;
import rental.model.Pelanggan;
import rental.model.TransaksiRental;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class TransaksiPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient RentalManager manager;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JComboBox<String> cbFilterStatus;
    private final JTextField txtSearch;

    public TransaksiPanel(RentalManager manager, Runnable onOpenKasir) {
        this.manager = manager;
        setLayout(new BorderLayout(16, 14));
        setBackground(AppTheme.BG_LIGHT);
        setBorder(new EmptyBorder(18, 22, 22, 22));

        // Top Panel: Header + Action Buttons (sejajar rata kiri tanpa indent ekstra)
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(AppTheme.BG_LIGHT);

        JLabel title = new JLabel("Daftar Transaksi");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY_DARK);
        topPanel.add(title, BorderLayout.NORTH);

        JPanel actionBtns = new JPanel();
        actionBtns.setLayout(new BoxLayout(actionBtns, BoxLayout.X_AXIS));
        actionBtns.setBackground(AppTheme.BG_LIGHT);

        JButton btnBaru = AppTheme.createButton("+ Transaksi Baru", AppTheme.PRIMARY, Color.WHITE);
        JButton btnKembali = AppTheme.createButton("Proses Pengembalian", AppTheme.SUCCESS, Color.WHITE);
        JButton btnCetak = AppTheme.createButton("Cetak Struk", AppTheme.PRIMARY_DARK, Color.WHITE);
        JButton btnExportCsv = AppTheme.createOutlineButton("Export CSV", AppTheme.PRIMARY_DARK, AppTheme.PRIMARY_DARK);

        for (JButton btn : new JButton[]{btnBaru, btnKembali, btnCetak, btnExportCsv}) {
            btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        }

        btnBaru.addActionListener(e -> {
            if (onOpenKasir != null) {
                onOpenKasir.run();
            }
        });
        btnKembali.addActionListener(e -> prosesPengembalian());
        btnCetak.addActionListener(e -> showStrukDialog());
        btnExportCsv.addActionListener(e -> exportCsv());

        actionBtns.add(btnBaru);
        actionBtns.add(Box.createHorizontalStrut(8));
        actionBtns.add(btnKembali);
        actionBtns.add(Box.createHorizontalStrut(8));
        actionBtns.add(btnCetak);
        actionBtns.add(Box.createHorizontalStrut(8));
        actionBtns.add(btnExportCsv);
        actionBtns.add(Box.createHorizontalGlue());
        topPanel.add(actionBtns, BorderLayout.SOUTH);

        // Filter Bar Card (GridBagLayout responsif agar selalu satu baris rapi)
        JPanel filterCard = AppTheme.createCardPanel(new Insets(10, 14, 10, 14));
        filterCard.setLayout(new GridBagLayout());
        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.gridy = 0;
        fgbc.anchor = GridBagConstraints.WEST;
        fgbc.fill = GridBagConstraints.NONE;

        fgbc.gridx = 0;
        fgbc.insets = new Insets(0, 0, 0, 8);
        filterCard.add(AppTheme.createFormLabel("Cari:"), fgbc);

        txtSearch = AppTheme.createStyledTextField(16);
        txtSearch.setMinimumSize(new Dimension(140, 34));
        txtSearch.setToolTipText("Cari berdasarkan ID transaksi, pelanggan, NIK, plat nomor, atau merk");
        AppTheme.onTextChange(txtSearch, this::refreshTable);
        fgbc.gridx = 1;
        fgbc.weightx = 1.0;
        fgbc.fill = GridBagConstraints.HORIZONTAL;
        fgbc.insets = new Insets(0, 0, 0, 14);
        filterCard.add(txtSearch, fgbc);

        fgbc.gridx = 2;
        fgbc.weightx = 0.0;
        fgbc.fill = GridBagConstraints.NONE;
        fgbc.insets = new Insets(0, 0, 0, 8);
        filterCard.add(AppTheme.createFormLabel("Status:"), fgbc);

        cbFilterStatus = AppTheme.createStyledComboBox(new String[]{"Semua Status", "AKTIF", "SELESAI"});
        cbFilterStatus.setPreferredSize(new Dimension(136, 34));
        cbFilterStatus.setMinimumSize(new Dimension(126, 34));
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

        // Table in Card
        JPanel tableCard = AppTheme.createCardPanel(new Insets(14, 14, 14, 14));
        tableCard.setLayout(new BorderLayout());

        String[] columns = {"ID Trx", "Pelanggan", "Kendaraan", "Tgl Mulai", "Rencana Kembali", "Durasi", "Tarif / Hari", "Diskon", "Denda", "Total Biaya", "Status", "Aksi"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return c == 11; }
        };
        table = AppTheme.createAutoTrackTable(tableModel, false);
        table.setRowHeight(38);
        AppTheme.setColumnWidths(table, 76, 152, 172, 96, 118, 70, 98, 138, 86, 108, 90, 86);

        // Perataan sel & header agar angka nominal, tanggal, dan status rapi tanpa terpotong
        int[] colAligns = {
                SwingConstants.CENTER, // ID Trx
                SwingConstants.LEFT,   // Pelanggan
                SwingConstants.LEFT,   // Kendaraan
                SwingConstants.CENTER, // Tgl Mulai
                SwingConstants.CENTER, // Rencana Kembali
                SwingConstants.CENTER, // Durasi
                SwingConstants.RIGHT,  // Tarif / Hari
                SwingConstants.RIGHT,  // Diskon
                SwingConstants.RIGHT,  // Denda
                SwingConstants.RIGHT,  // Total Biaya
                SwingConstants.CENTER, // Status
                SwingConstants.CENTER  // Aksi
        };

        AppTheme.applyHeaderAlignments(table, colAligns);

        DefaultTableCellRenderer centerRenderer = AppTheme.createCellRenderer(SwingConstants.CENTER);
        DefaultTableCellRenderer rightRenderer = AppTheme.createCellRenderer(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(6).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(7).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(8).setCellRenderer(rightRenderer);
        table.getColumnModel().getColumn(9).setCellRenderer(rightRenderer);

        // Status Renderer (Pill kapsul membulat)
        table.getColumnModel().getColumn(10).setCellRenderer(AppTheme.createStatusPillRenderer());

        // Tombol Aksi Edit (Ubah Durasi) & Hapus langsung pada baris tabel
        AppTheme.installRowEditDeleteActions(
                table,
                11,
                this::showEditLamaRowDialog,
                this::prosesHapusRow,
                "Ubah Durasi Sewa",
                "Hapus Riwayat Transaksi"
        );

        tableCard.add(AppTheme.createTableScrollPane(table), BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
        refreshTable();
    }

    private List<TransaksiRental> getFilteredTransaksi() {
        String search = txtSearch.getText().trim().toLowerCase(Locale.ROOT);
        String fStatus = (String) cbFilterStatus.getSelectedItem();
        List<TransaksiRental> filtered = new ArrayList<>();

        for (TransaksiRental t : manager.getDaftarTransaksi()) {
            String nik = t.getPelanggan().getNik() != null ? t.getPelanggan().getNik().toLowerCase(Locale.ROOT) : "";
            boolean matchSearch = search.isEmpty() ||
                    t.getIdTransaksi().toLowerCase(Locale.ROOT).contains(search) ||
                    t.getPelanggan().getIdPelanggan().toLowerCase(Locale.ROOT).contains(search) ||
                    t.getPelanggan().getNama().toLowerCase(Locale.ROOT).contains(search) ||
                    nik.contains(search) ||
                    t.getKendaraan().getNoPlat().toLowerCase(Locale.ROOT).contains(search) ||
                    t.getKendaraan().getMerk().toLowerCase(Locale.ROOT).contains(search);

            boolean matchStatus = "Semua Status".equals(fStatus) || t.getStatus().equalsIgnoreCase(fStatus);

            if (matchSearch && matchStatus) {
                filtered.add(t);
            }
        }
        return filtered;
    }

    public final void refreshTable() {
        AppTheme.cancelEditing(table);
        tableModel.setRowCount(0);
        for (TransaksiRental t : getFilteredTransaksi()) {
            String diskonText = t.getNominalDiskon() > 0
                    ? "-" + AppTheme.formatRupiah(t.getNominalDiskon()) + " (" + t.getDiskonPersen() + "%)"
                    : "-";
            tableModel.addRow(new Object[]{
                    t.getIdTransaksi(),
                    t.getPelanggan().getNama() + " (" + t.getPelanggan().getIdPelanggan() + ")",
                    t.getKendaraan().getMerk() + " [" + t.getKendaraan().getNoPlat() + "]",
                    t.getTanggalMulai().toString(),
                    t.getTanggalRencanaKembali().toString(),
                    t.getLamaSewa() + " Hari",
                    AppTheme.formatRupiah(t.getTarifSaatSewa()),
                    diskonText,
                    AppTheme.formatRupiah(t.getDenda()),
                    AppTheme.formatRupiah(t.hitungTotal()),
                    t.getStatus(),
                    ""
            });
        }
    }

    private void exportCsv() {
        List<TransaksiRental> rows = getFilteredTransaksi();
        if (rows.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Tidak ada data transaksi yang sesuai filter untuk diekspor.",
                    "Peringatan Export",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        File file = AppTheme.chooseSaveFile(
                this,
                "Export Laporan Transaksi ke CSV",
                "File CSV (*.csv)",
                "csv",
                "laporan_transaksi_rental.csv"
        );
        if (file == null) {
            return;
        }

        StringBuilder csv = new StringBuilder();
        csv.append('\uFEFF');
        csv.append("ID Transaksi,ID Pelanggan,NIK,Nama Pelanggan,No HP,No Plat,Merk Kendaraan,Tanggal Mulai,Rencana Kembali,Tanggal Kembali,Lama Sewa (Hari),Tarif/Hari,Subtotal Kotor,Kode Promo,Diskon (%),Nominal Diskon,Biaya Pokok Bersih,Denda,Total Tagihan,Status\r\n");

        for (TransaksiRental t : rows) {
            Pelanggan p = t.getPelanggan();
            Kendaraan k = t.getKendaraan();
            String tglKembali = t.getTanggalKembaliAktual() != null ? t.getTanggalKembaliAktual().toString() : "-";
            String[] cols = {
                    t.getIdTransaksi(),
                    p.getIdPelanggan(),
                    AppTheme.safeDisplayText(p.getNik()),
                    p.getNama(),
                    p.getNoHP(),
                    k.getNoPlat(),
                    k.getMerk(),
                    t.getTanggalMulai() != null ? t.getTanggalMulai().toString() : "",
                    t.getTanggalRencanaKembali() != null ? t.getTanggalRencanaKembali().toString() : "",
                    tglKembali,
                    String.valueOf(t.getLamaSewa()),
                    String.valueOf(t.getTarifSaatSewa()),
                    String.valueOf(t.hitungBiayaSewaKotor()),
                    t.getKodePromo() != null ? t.getKodePromo() : "-",
                    String.valueOf(t.getDiskonPersen()),
                    String.valueOf(t.getNominalDiskon()),
                    String.valueOf(t.hitungBiayaSewaPokok()),
                    String.valueOf(t.getDenda()),
                    String.valueOf(t.hitungTotal()),
                    t.getStatus()
            };
            for (int i = 0; i < cols.length; i++) {
                if (i > 0) {
                    csv.append(',');
                }
                csv.append(escapeCsv(cols[i]));
            }
            csv.append("\r\n");
        }

        try {
            Files.writeString(file.toPath(), csv.toString(), StandardCharsets.UTF_8);
            JOptionPane.showMessageDialog(this,
                    "Berhasil mengekspor " + rows.size() + " data transaksi ke:\n" + file.getAbsolutePath(),
                    "Export CSV Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menulis file CSV: " + ex.getMessage(),
                    "Kesalahan Export CSV",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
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
            JOptionPane.showMessageDialog(this, "Transaksi ini sudah berstatus Selesai.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        LocalDate tglKembaliAktual = LocalDate.now();
        long lateDays = trx.hitungHariTerlambat(tglKembaliAktual);
        long autoDenda = trx.hitungOtomatisDendaKeterlambatan(tglKembaliAktual);
        long biayaPokok = trx.hitungBiayaSewaPokok();

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Proses Pengembalian - " + idTrx, Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 24, 16, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblId = createValueLabel(trx.getIdTransaksi(), AppTheme.FONT_BOLD, AppTheme.PRIMARY_DARK);
        JLabel lblPelanggan = createValueLabel(trx.getPelanggan().getNama() + " (" + trx.getPelanggan().getIdPelanggan() + ")", AppTheme.FONT_BODY, AppTheme.TEXT_PRIMARY);
        JLabel lblKendaraan = createValueLabel(trx.getKendaraan().getMerk() + " [" + trx.getKendaraan().getNoPlat() + "]", AppTheme.FONT_BODY, AppTheme.TEXT_PRIMARY);
        JLabel lblTglMulai = createValueLabel(trx.getTanggalMulai().toString(), AppTheme.FONT_BODY, AppTheme.TEXT_PRIMARY);
        JLabel lblRencana = createValueLabel(trx.getTanggalRencanaKembali().toString(), AppTheme.FONT_BODY, AppTheme.TEXT_PRIMARY);
        JLabel lblAktual = createValueLabel(tglKembaliAktual.toString(), AppTheme.FONT_BOLD, AppTheme.TEXT_PRIMARY);

        String keterlambatanText = lateDays > 0
                ? lateDays + " Hari (Denda otomatis: " + AppTheme.formatRupiah(autoDenda) + ")"
                : "Tepat Waktu (0 Hari)";
        JLabel lblKeterlambatan = createValueLabel(
                keterlambatanText,
                AppTheme.FONT_BOLD,
                lateDays > 0 ? AppTheme.DANGER : AppTheme.SUCCESS
        );
        JLabel lblBiayaPokok = createValueLabel(
                AppTheme.formatRupiah(biayaPokok) + " (" + trx.getLamaSewa() + " hari x " + AppTheme.formatRupiah(trx.getTarifSaatSewa())
                        + (trx.getNominalDiskon() > 0
                        ? ", diskon " + trx.getDiskonPersen() + "% -" + AppTheme.formatRupiah(trx.getNominalDiskon())
                        : "")
                        + ")",
                AppTheme.FONT_BODY,
                AppTheme.TEXT_PRIMARY
        );

        JTextField txtDenda = AppTheme.createStyledTextField(16);
        txtDenda.setText(String.valueOf(autoDenda));

        JLabel lblTotalAkhir = new JLabel(AppTheme.formatRupiah(biayaPokok + autoDenda));
        lblTotalAkhir.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTotalAkhir.setForeground(AppTheme.PRIMARY_DARK);

        Runnable updateTotalAkhir = () -> {
            String raw = txtDenda.getText().trim();
            if (raw.isEmpty()) {
                lblTotalAkhir.setText("Masukkan nominal denda (>= 0)");
                lblTotalAkhir.setForeground(AppTheme.WARNING);
                return;
            }
            try {
                long dendaVal = Long.parseLong(raw);
                if (dendaVal < 0) {
                    lblTotalAkhir.setText("Denda tidak boleh negatif");
                    lblTotalAkhir.setForeground(AppTheme.DANGER);
                } else {
                    lblTotalAkhir.setText(AppTheme.formatRupiah(biayaPokok + dendaVal));
                    lblTotalAkhir.setForeground(AppTheme.PRIMARY_DARK);
                }
            } catch (NumberFormatException ex) {
                lblTotalAkhir.setText("Nominal denda tidak valid");
                lblTotalAkhir.setForeground(AppTheme.DANGER);
            }
        };

        AppTheme.onTextChange(txtDenda, updateTotalAkhir);

        AppTheme.addFormRow(form, gbc, 0, "ID Transaksi:", lblId);
        AppTheme.addFormRow(form, gbc, 1, "Pelanggan:", lblPelanggan);
        AppTheme.addFormRow(form, gbc, 2, "Kendaraan:", lblKendaraan);
        AppTheme.addFormRow(form, gbc, 3, "Tanggal Mulai:", lblTglMulai);
        AppTheme.addFormRow(form, gbc, 4, "Rencana Kembali:", lblRencana);
        AppTheme.addFormRow(form, gbc, 5, "Tanggal Kembali Aktual:", lblAktual);
        AppTheme.addFormRow(form, gbc, 6, "Status Keterlambatan:", lblKeterlambatan);

        JSeparator sep = new JSeparator();
        sep.setForeground(AppTheme.TABLE_GRID_COLOR);
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(8, 0, 8, 0);
        form.add(sep, gbc);

        AppTheme.addFormRow(form, gbc, 8, "Biaya Sewa Pokok:", lblBiayaPokok);
        AppTheme.addFormRow(form, gbc, 9, "Biaya Denda / Kerusakan (Rp):", txtDenda);
        AppTheme.addFormRow(form, gbc, 10, "Total Tagihan Akhir:", lblTotalAkhir);

        JButton btnBatal = AppTheme.createOutlineButton("Batal", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        JButton btnKonfirm = AppTheme.createButton("Konfirmasi Pengembalian", AppTheme.SUCCESS, Color.WHITE);

        Runnable confirmAction = () -> {
            String raw = txtDenda.getText().trim();
            long dendaInput;
            try {
                dendaInput = Long.parseLong(raw);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg,
                        "Biaya Denda / Kerusakan harus berupa angka bulat yang valid (>= 0).",
                        "Validasi Input",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dendaInput < 0) {
                JOptionPane.showMessageDialog(dlg,
                        "Biaya Denda / Kerusakan tidak boleh kurang dari 0.",
                        "Validasi Input",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                manager.prosesPengembalian(idTrx, tglKembaliAktual, dendaInput);
                JOptionPane.showMessageDialog(dlg,
                        "Pengembalian berhasil diproses.\n" +
                                "Kendaraan " + trx.getKendaraan().getNoPlat() + " kini berstatus Tersedia.\n" +
                                "Total Tagihan Akhir: " + AppTheme.formatRupiah(trx.hitungTotal()),
                        "Sukses",
                        JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                refreshTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        };

        btnBatal.addActionListener(e -> dlg.dispose());
        btnKonfirm.addActionListener(e -> confirmAction.run());
        txtDenda.addActionListener(e -> confirmAction.run());

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(AppTheme.createDialogFooter(btnBatal, btnKonfirm), BorderLayout.SOUTH);
        AppTheme.finishModalDialog(dlg, this, 540, btnKonfirm);
    }

    private static JLabel createValueLabel(String text, Font font, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(font);
        lbl.setForeground(color);
        return lbl;
    }

    private void showEditLamaRowDialog(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }

        String idTrx = (String) tableModel.getValueAt(row, 0);
        TransaksiRental trx = manager.cariTransaksi(idTrx);

        if (!"AKTIF".equals(trx.getStatus())) {
            JOptionPane.showMessageDialog(this, "Hanya transaksi aktif yang dapat diubah durasinya.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Ubah Durasi Sewa - " + idTrx, Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 24, 16, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblUnit = createValueLabel(
                trx.getKendaraan().getMerk() + " [" + trx.getKendaraan().getNoPlat() + "]",
                AppTheme.FONT_BOLD,
                AppTheme.TEXT_PRIMARY
        );
        JTextField txtLamaBaru = AppTheme.createStyledTextField(12);
        txtLamaBaru.setText(String.valueOf(trx.getLamaSewa()));

        JLabel lblEstimasiBaru = createValueLabel(
                AppTheme.formatRupiah(trx.hitungBiayaSewaPokok()),
                AppTheme.FONT_SUBTITLE,
                AppTheme.PRIMARY_DARK
        );

        Runnable updateEstimasi = () -> {
            try {
                int hari = Integer.parseInt(txtLamaBaru.getText().trim());
                if (hari > 0) {
                    lblEstimasiBaru.setText(AppTheme.formatRupiah(trx.estimasiBiayaPokok(hari)));
                    lblEstimasiBaru.setForeground(AppTheme.PRIMARY_DARK);
                } else {
                    lblEstimasiBaru.setText("Minimal 1 hari");
                    lblEstimasiBaru.setForeground(AppTheme.DANGER);
                }
            } catch (NumberFormatException ex) {
                lblEstimasiBaru.setText("Durasi tidak valid");
                lblEstimasiBaru.setForeground(AppTheme.DANGER);
            }
        };
        AppTheme.onTextChange(txtLamaBaru, updateEstimasi);

        AppTheme.addFormRow(form, gbc, 0, "Kendaraan:", lblUnit);
        AppTheme.addFormRow(form, gbc, 1, "Durasi Sewa (Hari):", txtLamaBaru);
        AppTheme.addFormRow(form, gbc, 2, "Estimasi Biaya Pokok:", lblEstimasiBaru);

        JButton btnBatal = AppTheme.createOutlineButton("Batal", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        JButton btnSimpan = AppTheme.createButton("Simpan", AppTheme.PRIMARY, Color.WHITE);

        Runnable saveAction = () -> {
            try {
                int lamaBaru = Integer.parseInt(txtLamaBaru.getText().trim());
                trx.ubahLamaSewa(lamaBaru);
                manager.updateTransaksi(trx);

                JOptionPane.showMessageDialog(dlg, "Durasi sewa berhasil diperbarui.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                refreshTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Durasi sewa harus berupa angka bulat positif.", "Kesalahan", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        };

        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> saveAction.run());
        txtLamaBaru.addActionListener(e -> saveAction.run());

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(AppTheme.createDialogFooter(btnBatal, btnSimpan), BorderLayout.SOUTH);
        AppTheme.finishModalDialog(dlg, this, 440, btnSimpan);
    }

    private void showStrukDialog() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi dari tabel untuk mencetak struk.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idTrx = (String) tableModel.getValueAt(row, 0);
        TransaksiRental t = manager.cariTransaksi(idTrx);
        showStrukDialog(this, t);
    }

    public static void showStrukDialog(Component parent, TransaksiRental t) {
        Window owner = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        JDialog dlg = new JDialog(owner, "Struk Rental - " + t.getIdTransaksi(), Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setLayout(new BorderLayout());
        dlg.setSize(540, 620);
        dlg.setMinimumSize(new Dimension(500, 560));
        dlg.setLocationRelativeTo(parent);
        dlg.getContentPane().setBackground(Color.WHITE);

        JTextArea txtReceipt = new JTextArea();
        txtReceipt.setEditable(false);
        txtReceipt.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtReceipt.setForeground(AppTheme.TEXT_PRIMARY);
        txtReceipt.setBackground(new Color(248, 250, 252));
        txtReceipt.setBorder(new EmptyBorder(18, 22, 18, 22));

        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append(centerReceiptLine(AppConfig.getAppName().toUpperCase(Locale.ROOT), 52)).append('\n');
        sb.append(centerReceiptLine(AppConfig.getAppAddress(), 52)).append('\n');
        sb.append(centerReceiptLine("Telp/WA: 0812-3456-7890", 52)).append('\n');
        sb.append("====================================================\n\n");
        sb.append(String.format("%-18s : %s\n", "ID Transaksi", t.getIdTransaksi()));
        sb.append(String.format("%-18s : %s (%s)\n", "Pelanggan", t.getPelanggan().getNama(), t.getPelanggan().getIdPelanggan()));
        sb.append(String.format("%-18s : %s\n", "NIK / No. KTP", AppTheme.safeDisplayText(t.getPelanggan().getNik())));
        sb.append(String.format("%-18s : %s\n", "No. Telepon", t.getPelanggan().getNoHP()));
        sb.append(String.format("%-18s : %s\n", "Alamat", AppTheme.safeDisplayText(t.getPelanggan().getAlamat())));
        sb.append(String.format("%-18s : %s\n", "Status Transaksi", t.getStatus()));
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%-18s : %s\n", "Jenis Kendaraan", t.getKendaraan().getJenis()));
        sb.append(String.format("%-18s : %s\n", "Plat Nomor", t.getKendaraan().getNoPlat()));
        sb.append(String.format("%-18s : %s\n", "Merk / Tipe", t.getKendaraan().getMerk()));
        sb.append(String.format("%-18s : %s\n", "Spesifikasi", t.getKendaraan().getDetailKhusus()));
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%-18s : %s\n", "Tanggal Mulai", t.getTanggalMulai()));
        sb.append(String.format("%-18s : %s\n", "Rencana Kembali", t.getTanggalRencanaKembali()));
        if (t.getTanggalKembaliAktual() != null) {
            sb.append(String.format("%-18s : %s\n", "Tanggal Kembali", t.getTanggalKembaliAktual()));
        }
        sb.append(String.format("%-18s : %d Hari\n", "Lama Sewa", t.getLamaSewa()));
        sb.append(String.format("%-18s : %s\n", "Tarif per Hari", AppTheme.formatRupiah(t.getTarifSaatSewa())));
        sb.append(String.format("%-18s : %s\n", "Subtotal Sewa", AppTheme.formatRupiah(t.hitungBiayaSewaKotor())));
        if (t.getNominalDiskon() > 0) {
            String labelPromo = (t.getKodePromo() != null ? t.getKodePromo() + " " : "") + t.getDiskonPersen() + "%";
            sb.append(String.format("%-18s : -%s (%s)\n", "Diskon Promo", AppTheme.formatRupiah(t.getNominalDiskon()), labelPromo));
            sb.append(String.format("%-18s : %s\n", "Biaya Sewa Bersih", AppTheme.formatRupiah(t.hitungBiayaSewaPokok())));
        }
        sb.append(String.format("%-18s : %s\n", "Denda / Tambahan", AppTheme.formatRupiah(t.getDenda())));
        sb.append("====================================================\n");
        sb.append(String.format("%-18s : %s\n", "TOTAL TAGIHAN", AppTheme.formatRupiah(t.hitungTotal())));
        sb.append("====================================================\n\n");
        sb.append("       Terima kasih telah mempercayakan perjalanan  \n");
        sb.append("              Anda kepada Rental Bormmm!            \n");

        txtReceipt.setText(sb.toString());
        txtReceipt.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(txtReceipt);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR));

        JPanel contentWrap = new JPanel(new BorderLayout());
        contentWrap.setBackground(Color.WHITE);
        contentWrap.setBorder(new EmptyBorder(16, 16, 12, 16));
        contentWrap.add(scroll, BorderLayout.CENTER);

        JButton btnPrint = AppTheme.createOutlineButton("Cetak Printer", AppTheme.PRIMARY_DARK, AppTheme.PRIMARY_DARK);
        btnPrint.addActionListener(e -> {
            try {
                boolean printed = txtReceipt.print();
                if (printed) {
                    JOptionPane.showMessageDialog(dlg,
                            "Struk berhasil dikirim ke printer.",
                            "Cetak Berhasil",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(dlg,
                        "Gagal mencetak struk: " + ex.getMessage(),
                        "Kesalahan Printer",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton btnSaveTxt = AppTheme.createButton("Simpan Struk (.txt)", AppTheme.SUCCESS, Color.WHITE);
        btnSaveTxt.addActionListener(e -> {
            String safeId = t.getIdTransaksi().replaceAll("[\\\\/:*?\"<>|]", "_");
            File file = AppTheme.chooseSaveFile(
                    dlg,
                    "Simpan Struk Rental (.txt)",
                    "File Teks (*.txt)",
                    "txt",
                    "struk_" + safeId + ".txt"
            );
            if (file != null) {
                try {
                    Files.writeString(file.toPath(), txtReceipt.getText(), StandardCharsets.UTF_8);
                    JOptionPane.showMessageDialog(dlg,
                            "Struk berhasil disimpan ke:\n" + file.getAbsolutePath(),
                            "Simpan Struk Berhasil",
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(dlg,
                            "Gagal menyimpan file struk: " + ex.getMessage(),
                            "Kesalahan",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton btnTutup = AppTheme.createButton("Tutup", AppTheme.PRIMARY, Color.WHITE);
        btnTutup.addActionListener(e -> dlg.dispose());

        dlg.add(contentWrap, BorderLayout.CENTER);
        dlg.add(AppTheme.createDialogFooter(btnPrint, btnSaveTxt, btnTutup), BorderLayout.SOUTH);
        AppTheme.installEscapeClose(dlg);
        dlg.setVisible(true);
    }

    private static String centerReceiptLine(String text, int width) {
        String clean = text == null ? "" : text.trim();
        if (clean.length() >= width) {
            return clean;
        }
        int leftPad = (width - clean.length()) / 2;
        int rightPad = width - clean.length() - leftPad;
        return " ".repeat(leftPad) + clean + " ".repeat(rightPad);
    }

    private void prosesHapusRow(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }

        String idTrx = (String) tableModel.getValueAt(row, 0);
        AppTheme.confirmAndDelete(
                this,
                "Apakah Anda yakin ingin menghapus data riwayat transaksi " + idTrx + "?",
                "Konfirmasi Hapus Transaksi",
                () -> manager.hapusTransaksi(idTrx),
                "Data transaksi berhasil dihapus.",
                this::refreshTable
        );
    }
}
