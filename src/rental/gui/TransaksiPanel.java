package rental.gui;

import rental.model.Kendaraan;
import rental.model.Pelanggan;
import rental.model.PromoDiskon;
import rental.model.TransaksiRental;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransaksiPanel extends JPanel {
    private static final Color TABLE_GRID_COLOR = new Color(220, 229, 240);
    private static final Color TABLE_ALT_ROW = new Color(245, 249, 255);

    private final RentalManager manager;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JComboBox<String> cbFilterStatus;
    private final JTextField txtSearch;

    public TransaksiPanel(RentalManager manager) {
        this(manager, null);
    }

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
            } else {
                showBuatTransaksiDialog();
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
        txtSearch.getDocument().addDocumentListener(createSimpleDocListener(this::refreshTable));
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

        // Table in Card
        JPanel tableCard = AppTheme.createCardPanel(new Insets(14, 14, 14, 14));
        tableCard.setLayout(new BorderLayout());

        String[] columns = {"ID Trx", "Pelanggan", "Kendaraan", "Tgl Mulai", "Rencana Kembali", "Durasi", "Tarif / Hari", "Diskon", "Denda", "Total Biaya", "Status", "Aksi"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return c == 11; }
        };
        table = new JTable(tableModel) {
            @Override
            public boolean getScrollableTracksViewportWidth() {
                return getParent() != null && getPreferredSize().width < getParent().getWidth();
            }
        };
        AppTheme.styleTable(table);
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

        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                lbl.setOpaque(true);
                lbl.setBackground(AppTheme.PRIMARY);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(AppTheme.FONT_BOLD);
                lbl.setHorizontalAlignment(col >= 0 && col < colAligns.length ? colAligns[col] : SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, AppTheme.PRIMARY_DARK),
                        new EmptyBorder(0, 10, 0, 10)
                ));
                return lbl;
            }
        });

        DefaultTableCellRenderer centerRenderer = createAlignedCellRenderer(SwingConstants.CENTER);
        DefaultTableCellRenderer rightRenderer = createAlignedCellRenderer(SwingConstants.RIGHT);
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

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(TABLE_GRID_COLOR));
        scroll.getViewport().setBackground(Color.WHITE);
        tableCard.add(scroll, BorderLayout.CENTER);

        add(tableCard, BorderLayout.CENTER);
        refreshTable();
    }

    private static DefaultTableCellRenderer createAlignedCellRenderer(int alignment) {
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
        if (table.isEditing()) {
            table.getCellEditor().cancelCellEditing();
        }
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

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Laporan Transaksi ke CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("File CSV (*.csv)", "csv"));
        chooser.setSelectedFile(new File("laporan_transaksi_rental.csv"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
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
                    nonEmptyOrDash(p.getNik()),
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

    private static String nonEmptyOrDash(String value) {
        return (value == null || value.trim().isEmpty()) ? "-" : value.trim();
    }

    private void showBuatTransaksiDialog() {
        if (manager.getDaftarPelanggan().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Belum ada pelanggan terdaftar. Silakan tambahkan data pelanggan terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Kendaraan> tersediaList = new ArrayList<>();
        for (Kendaraan k : manager.getDaftarKendaraan()) {
            if (k.isTersedia()) tersediaList.add(k);
        }

        if (tersediaList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada kendaraan yang sedang tersedia untuk disewa saat ini.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Buat Transaksi Rental Baru", true);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 24, 16, 24));
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JTextField txtIdTrx = AppTheme.createStyledTextField(15);
        txtIdTrx.setText(manager.generateNextTransaksiId());

        JComboBox<String> cbPelanggan = new JComboBox<>();
        for (Pelanggan p : manager.getDaftarPelanggan()) {
            cbPelanggan.addItem(p.getIdPelanggan() + " - " + p.getNama());
        }
        AppTheme.styleComboBox(cbPelanggan);

        JComboBox<String> cbKendaraan = new JComboBox<>();
        for (Kendaraan k : tersediaList) {
            cbKendaraan.addItem(k.getNoPlat() + " - " + k.getMerk() + " (" + AppTheme.formatRupiah(k.getTarifPerHari()) + "/hari)");
        }
        AppTheme.styleComboBox(cbKendaraan);

        JTextField txtLama = AppTheme.createStyledTextField(15);
        txtLama.setText("1");
        JLabel lblTotalEstimasi = new JLabel("Rp 0");
        lblTotalEstimasi.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalEstimasi.setForeground(AppTheme.PRIMARY_DARK);

        Runnable hitungEstimasi = () -> {
            try {
                int selectedIdx = cbKendaraan.getSelectedIndex();
                if (selectedIdx >= 0 && selectedIdx < tersediaList.size()) {
                    long tarif = tersediaList.get(selectedIdx).getTarifPerHari();
                    int lama = Integer.parseInt(txtLama.getText().trim());
                    if (lama > 0) {
                        long kotor = tarif * lama;
                        PromoDiskon best = manager.cariPromoTerbaik(LocalDate.now(), lama);
                        long diskon = best != null ? best.hitungPotongan(kotor) : 0L;
                        long neto = Math.max(0L, kotor - diskon);
                        lblTotalEstimasi.setText(best != null
                                ? AppTheme.formatRupiah(neto) + " (Diskon " + best.getKodePromo() + " " + best.getDiskonPersen() + "%)"
                                : AppTheme.formatRupiah(neto));
                    } else {
                        lblTotalEstimasi.setText("Rp 0");
                    }
                }
            } catch (NumberFormatException ignored) {
                lblTotalEstimasi.setText("Rp 0");
            }
        };

        cbKendaraan.addActionListener(e -> hitungEstimasi.run());
        txtLama.getDocument().addDocumentListener(createSimpleDocListener(hitungEstimasi));
        hitungEstimasi.run();

        addFormRow(form, gbc, 0, AppTheme.createFormLabel("ID Transaksi:"), txtIdTrx);
        addFormRow(form, gbc, 1, AppTheme.createFormLabel("Pelanggan:"), cbPelanggan);
        addFormRow(form, gbc, 2, AppTheme.createFormLabel("Kendaraan Tersedia:"), cbKendaraan);
        addFormRow(form, gbc, 3, AppTheme.createFormLabel("Lama Sewa (Hari):"), txtLama);
        addFormRow(form, gbc, 4, AppTheme.createFormLabel("Estimasi Total Biaya:"), lblTotalEstimasi);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR));
        JButton btnBatal = AppTheme.createOutlineButton("Batal", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        JButton btnSimpan = AppTheme.createButton("Mulai Rental", AppTheme.PRIMARY, Color.WHITE);

        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                String idTrx = txtIdTrx.getText().trim();
                String idP = ((String) cbPelanggan.getSelectedItem()).split(" - ")[0].trim();
                String noPlat = ((String) cbKendaraan.getSelectedItem()).split(" - ")[0].trim();
                int lama = Integer.parseInt(txtLama.getText().trim());

                manager.buatTransaksi(idTrx, idP, noPlat, lama);
                JOptionPane.showMessageDialog(dlg, "Transaksi rental " + idTrx + " berhasil dibuat.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                refreshTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Lama sewa harus berupa angka bulat positif.", "Kesalahan", JOptionPane.ERROR_MESSAGE);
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
        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(6, 0, 6, 14);
        form.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(6, 0, 6, 0);
        form.add(field, gbc);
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
        long lateDays = tglKembaliAktual.isAfter(trx.getTanggalRencanaKembali())
                ? ChronoUnit.DAYS.between(trx.getTanggalRencanaKembali(), tglKembaliAktual)
                : 0L;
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

        txtDenda.getDocument().addDocumentListener(createSimpleDocListener(updateTotalAkhir));

        addFormRow(form, gbc, 0, AppTheme.createFormLabel("ID Transaksi:"), lblId);
        addFormRow(form, gbc, 1, AppTheme.createFormLabel("Pelanggan:"), lblPelanggan);
        addFormRow(form, gbc, 2, AppTheme.createFormLabel("Kendaraan:"), lblKendaraan);
        addFormRow(form, gbc, 3, AppTheme.createFormLabel("Tanggal Mulai:"), lblTglMulai);
        addFormRow(form, gbc, 4, AppTheme.createFormLabel("Rencana Kembali:"), lblRencana);
        addFormRow(form, gbc, 5, AppTheme.createFormLabel("Tanggal Kembali Aktual:"), lblAktual);
        addFormRow(form, gbc, 6, AppTheme.createFormLabel("Status Keterlambatan:"), lblKeterlambatan);

        JSeparator sep = new JSeparator();
        sep.setForeground(TABLE_GRID_COLOR);
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(8, 0, 8, 0);
        form.add(sep, gbc);

        addFormRow(form, gbc, 8, AppTheme.createFormLabel("Biaya Sewa Pokok:"), lblBiayaPokok);
        addFormRow(form, gbc, 9, AppTheme.createFormLabel("Biaya Denda / Kerusakan (Rp):"), txtDenda);
        addFormRow(form, gbc, 10, AppTheme.createFormLabel("Total Tagihan Akhir:"), lblTotalAkhir);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR));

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

        btnPanel.add(btnBatal);
        btnPanel.add(btnKonfirm);

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.pack();
        dlg.setSize(new Dimension(Math.max(540, dlg.getPreferredSize().width), dlg.getPreferredSize().height));
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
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
                new Font("Segoe UI", Font.BOLD, 15),
                AppTheme.PRIMARY_DARK
        );

        Runnable updateEstimasi = () -> {
            try {
                int hari = Integer.parseInt(txtLamaBaru.getText().trim());
                if (hari > 0) {
                    long kotor = trx.getTarifSaatSewa() * hari;
                    long diskon = (kotor * trx.getDiskonPersen()) / 100L;
                    lblEstimasiBaru.setText(AppTheme.formatRupiah(Math.max(0L, kotor - diskon)));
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
        txtLamaBaru.getDocument().addDocumentListener(createSimpleDocListener(updateEstimasi));

        addFormRow(form, gbc, 0, AppTheme.createFormLabel("Kendaraan:"), lblUnit);
        addFormRow(form, gbc, 1, AppTheme.createFormLabel("Durasi Sewa (Hari):"), txtLamaBaru);
        addFormRow(form, gbc, 2, AppTheme.createFormLabel("Estimasi Biaya Pokok:"), lblEstimasiBaru);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR));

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

        btnPanel.add(btnBatal);
        btnPanel.add(btnSimpan);

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.pack();
        dlg.setSize(new Dimension(Math.max(440, dlg.getPreferredSize().width), dlg.getPreferredSize().height));
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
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
        sb.append("                  RENTAL BORMMM                     \n");
        sb.append("         Jl. Sungai Saddang Baru Makassar           \n");
        sb.append("             Telp/WA: 0812-3456-7890                \n");
        sb.append("====================================================\n\n");
        sb.append(String.format("%-18s : %s\n", "ID Transaksi", t.getIdTransaksi()));
        sb.append(String.format("%-18s : %s (%s)\n", "Pelanggan", t.getPelanggan().getNama(), t.getPelanggan().getIdPelanggan()));
        sb.append(String.format("%-18s : %s\n", "NIK / No. KTP", nonEmptyOrDash(t.getPelanggan().getNik())));
        sb.append(String.format("%-18s : %s\n", "No. Telepon", t.getPelanggan().getNoHP()));
        sb.append(String.format("%-18s : %s\n", "Alamat", nonEmptyOrDash(t.getPelanggan().getAlamat())));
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

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR));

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
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Simpan Struk Rental (.txt)");
            chooser.setFileFilter(new FileNameExtensionFilter("File Teks (*.txt)", "txt"));
            String safeId = t.getIdTransaksi().replaceAll("[\\\\/:*?\"<>|]", "_");
            chooser.setSelectedFile(new File("struk_" + safeId + ".txt"));
            if (chooser.showSaveDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".txt")) {
                    file = new File(file.getParentFile(), file.getName() + ".txt");
                }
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

        btnPanel.add(btnPrint);
        btnPanel.add(btnSaveTxt);
        btnPanel.add(btnTutup);

        dlg.add(contentWrap, BorderLayout.CENTER);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void prosesHapusRow(int row) {
        if (row < 0 || row >= tableModel.getRowCount()) {
            return;
        }

        String idTrx = (String) tableModel.getValueAt(row, 0);
        int konfirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus data riwayat transaksi " + idTrx + "?",
                "Konfirmasi Hapus Transaksi",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (konfirm == JOptionPane.YES_OPTION) {
            try {
                manager.hapusTransaksi(idTrx);
                JOptionPane.showMessageDialog(this, "Data transaksi berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static DocumentListener createSimpleDocListener(Runnable action) {
        return new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { action.run(); }
            @Override
            public void removeUpdate(DocumentEvent e) { action.run(); }
            @Override
            public void changedUpdate(DocumentEvent e) { action.run(); }
        };
    }
}
