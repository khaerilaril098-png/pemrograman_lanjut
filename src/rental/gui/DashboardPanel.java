package rental.gui;

import rental.model.TransaksiRental;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private final RentalManager manager;
    private final JLabel lblTotalKendaraan = new JLabel("0");
    private final JLabel lblTersedia = new JLabel("0");
    private final JLabel lblDisewa = new JLabel("0");
    private final JLabel lblTotalPelanggan = new JLabel("0");
    private final JLabel lblTransaksiAktif = new JLabel("0");
    private final JLabel lblPendapatan = new JLabel("Rp 0");

    private final DefaultTableModel recentModel;
    private final JTable recentTable;

    public DashboardPanel(RentalManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(16, 16));
        setBackground(AppTheme.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout(0, 4));
        headerPanel.setBackground(AppTheme.BG_LIGHT);

        JLabel title = new JLabel("Ringkasan Sistem Rental Bormmm");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY_DARK);

        JLabel subtitle = new JLabel("Jl. Sungai Saddang Baru Makassar - Monitor kendaraan dan transaksi rental secara langsung");
        subtitle.setFont(AppTheme.FONT_BODY);
        subtitle.setForeground(AppTheme.TEXT_MUTED);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Center Content: Cards + Recent Table
        JPanel centerPanel = new JPanel(new BorderLayout(0, 18));
        centerPanel.setBackground(AppTheme.BG_LIGHT);

        // Stats Cards Grid
        JPanel statsContainer = new JPanel(new GridLayout(2, 3, 16, 16));
        statsContainer.setBackground(AppTheme.BG_LIGHT);

        statsContainer.add(createStatCard("TOTAL KENDARAAN", lblTotalKendaraan, "Mobil & Motor Terdaftar", AppTheme.PRIMARY));
        statsContainer.add(createStatCard("KENDARAAN TERSEDIA", lblTersedia, "Siap disewa kapan saja", AppTheme.SUCCESS));
        statsContainer.add(createStatCard("SEDANG DISEWA", lblDisewa, "Dalam pemakaian penyewa", AppTheme.WARNING));
        statsContainer.add(createStatCard("PELANGGAN TERDAFTAR", lblTotalPelanggan, "Data kontak pelanggan aktif", AppTheme.PRIMARY_DARK));
        statsContainer.add(createStatCard("TRANSAKSI BERJALAN", lblTransaksiAktif, "Sewa yang belum kembali", AppTheme.ACCENT_BLUE));
        statsContainer.add(createStatCard("TOTAL NILAI SEWA", lblPendapatan, "Akumulasi seluruh transaksi", AppTheme.PRIMARY_DARK));

        centerPanel.add(statsContainer, BorderLayout.NORTH);

        // Recent Table Section
        JPanel tableCard = AppTheme.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));

        JLabel tblTitle = new JLabel("Daftar Transaksi Rental Terkini");
        tblTitle.setFont(AppTheme.FONT_SUBTITLE);
        tblTitle.setForeground(AppTheme.PRIMARY_DARK);
        tableCard.add(tblTitle, BorderLayout.NORTH);

        String[] cols = {"ID Trx", "Nama Pelanggan", "Unit Kendaraan (Plat)", "Tgl Mulai", "Rencana Kembali", "Durasi", "Total Biaya", "Status"};
        recentModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        recentTable = new JTable(recentModel);
        AppTheme.styleTable(recentTable);
        AppTheme.setColumnWidths(recentTable, 80, 150, 230, 105, 115, 80, 125, 95);

        // Renderer kolom Status agar berwarna tegas dan bergaris tepi utuh
        recentTable.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, isSel, hasFoc, r, c);
                lbl.setOpaque(true);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(AppTheme.FONT_BOLD);
                lbl.setBackground(isSel ? AppTheme.PRIMARY_LIGHT : (r % 2 == 0 ? Color.WHITE : new Color(245, 249, 255)));
                String s = val != null ? val.toString() : "";
                lbl.setForeground("AKTIF".equalsIgnoreCase(s) ? AppTheme.WARNING : AppTheme.SUCCESS);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(210, 222, 238)));
                return lbl;
            }
        });

        JScrollPane scroll = new JScrollPane(recentTable);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER_COLOR));
        scroll.getViewport().setBackground(Color.WHITE);
        tableCard.add(scroll, BorderLayout.CENTER);

        centerPanel.add(tableCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        refreshData();
    }

    private JPanel createStatCard(String title, JLabel valueLabel, String subtitle, Color accentColor) {
        JPanel card = AppTheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 6));

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accentColor),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1),
                        BorderFactory.createEmptyBorder(14, 18, 14, 18)
                )
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(AppTheme.FONT_SMALL_BOLD);
        lblTitle.setForeground(AppTheme.PRIMARY_DARK);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(AppTheme.TEXT_PRIMARY);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(AppTheme.FONT_SMALL);
        lblSub.setForeground(AppTheme.TEXT_MUTED);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
        return card;
    }

    public void refreshData() {
        int totalKendaraan = manager.getDaftarKendaraan().size();
        int disewa = manager.hitungKendaraanDisewa();
        int tersedia = totalKendaraan - disewa;
        int totalPelanggan = manager.getDaftarPelanggan().size();
        int aktif = manager.hitungTransaksiAktif();
        long pendapatan = manager.hitungTotalPendapatan();

        lblTotalKendaraan.setText(String.valueOf(totalKendaraan));
        lblTersedia.setText(String.valueOf(tersedia));
        lblDisewa.setText(String.valueOf(disewa));
        lblTotalPelanggan.setText(String.valueOf(totalPelanggan));
        lblTransaksiAktif.setText(String.valueOf(aktif));
        lblPendapatan.setText(AppTheme.formatRupiah(pendapatan));

        recentModel.setRowCount(0);
        java.util.List<TransaksiRental> list = manager.getDaftarTransaksi();
        for (int i = list.size() - 1; i >= 0; i--) {
            TransaksiRental t = list.get(i);
            recentModel.addRow(new Object[]{
                    t.getIdTransaksi(),
                    t.getPelanggan().getNama(),
                    t.getKendaraan().getMerk() + " (" + t.getKendaraan().getNoPlat() + ")",
                    t.getTanggalMulai().toString(),
                    t.getTanggalRencanaKembali().toString(),
                    t.getLamaSewa() + " Hari",
                    AppTheme.formatRupiah(t.hitungTotal()),
                    t.getStatus()
            });
        }
    }
}
