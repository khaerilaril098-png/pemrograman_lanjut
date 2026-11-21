package rental.gui;

import rental.model.TransaksiRental;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

public class DashboardPanel extends JPanel {
    private final RentalManager manager;
    private final Consumer<String> onNavigate;
    private final JLabel lblTotalKendaraan = new JLabel("0");
    private final JLabel lblTersedia = new JLabel("0");
    private final JLabel lblDisewa = new JLabel("0");
    private final JLabel lblTotalPelanggan = new JLabel("0");
    private final JLabel lblTransaksiAktif = new JLabel("0");
    private final JLabel lblPendapatan = new JLabel("Rp 0");

    private final DefaultTableModel recentModel;
    private final JTable recentTable;

    public DashboardPanel(RentalManager manager) {
        this(manager, null);
    }

    public DashboardPanel(RentalManager manager, Consumer<String> onNavigate) {
        this.manager = manager;
        this.onNavigate = onNavigate;
        setLayout(new BorderLayout(16, 16));
        setBackground(AppTheme.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        // Header Bar: Judul Ringkas + Aksi Cepat
        JPanel headerBar = new JPanel(new BorderLayout(12, 0));
        headerBar.setBackground(AppTheme.BG_LIGHT);

        JLabel title = new JLabel("Ringkasan Operasional");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY_DARK);

        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        quickActions.setOpaque(false);

        JButton btnSewaBaru = AppTheme.createButton("Sewa Baru", AppTheme.PRIMARY, Color.WHITE);
        JButton btnPengembalian = AppTheme.createButton("Pengembalian", AppTheme.SUCCESS, Color.WHITE);
        JButton btnKelolaArmada = AppTheme.createOutlineButton("Kelola Kendaraan", AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);

        if (onNavigate != null) {
            btnSewaBaru.addActionListener(e -> onNavigate.accept("KASIR"));
            btnPengembalian.addActionListener(e -> onNavigate.accept("TRANSAKSI"));
            btnKelolaArmada.addActionListener(e -> onNavigate.accept("KENDARAAN"));
        } else {
            btnSewaBaru.setEnabled(false);
            btnPengembalian.setEnabled(false);
            btnKelolaArmada.setEnabled(false);
        }

        quickActions.add(btnSewaBaru);
        quickActions.add(btnPengembalian);
        quickActions.add(btnKelolaArmada);

        headerBar.add(title, BorderLayout.WEST);
        headerBar.add(quickActions, BorderLayout.EAST);
        add(headerBar, BorderLayout.NORTH);

        // Center Content: Cards + Recent Table
        JPanel centerPanel = new JPanel(new BorderLayout(0, 18));
        centerPanel.setBackground(AppTheme.BG_LIGHT);

        // Stats Cards Grid
        JPanel statsContainer = new JPanel(new GridLayout(2, 3, 16, 16));
        statsContainer.setBackground(AppTheme.BG_LIGHT);

        statsContainer.add(createStatCard("TOTAL KENDARAAN", lblTotalKendaraan, "Unit mobil & motor", AppTheme.PRIMARY, "KENDARAAN"));
        statsContainer.add(createStatCard("KENDARAAN TERSEDIA", lblTersedia, "Siap disewa", AppTheme.SUCCESS, "KENDARAAN"));
        statsContainer.add(createStatCard("KENDARAAN DIGUNAKAN", lblDisewa, "Sedang disewa", AppTheme.WARNING, "KENDARAAN"));
        statsContainer.add(createStatCard("PELANGGAN TERDAFTAR", lblTotalPelanggan, "Total pelanggan", AppTheme.PRIMARY_DARK, "PELANGGAN"));
        statsContainer.add(createStatCard("TRANSAKSI BERJALAN", lblTransaksiAktif, "Belum dikembalikan", AppTheme.ACCENT_BLUE, "TRANSAKSI"));
        statsContainer.add(createStatCard("TOTAL NILAI SEWA", lblPendapatan, "Total pendapatan sewa", AppTheme.PRIMARY_DARK, "TRANSAKSI"));

        centerPanel.add(statsContainer, BorderLayout.NORTH);

        // Recent Table Section
        JPanel tableCard = AppTheme.createCardPanel(new Insets(16, 18, 16, 18));
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);

        JLabel tblTitle = new JLabel("Transaksi Terkini");
        tblTitle.setFont(AppTheme.FONT_SUBTITLE);
        tblTitle.setForeground(AppTheme.PRIMARY_DARK);
        tableHeader.add(tblTitle, BorderLayout.WEST);

        if (onNavigate != null) {
            JLabel lblLihatSemua = new JLabel("Lihat Semua");
            lblLihatSemua.setFont(AppTheme.FONT_SMALL_BOLD);
            lblLihatSemua.setForeground(AppTheme.PRIMARY);
            lblLihatSemua.setCursor(new Cursor(Cursor.HAND_CURSOR));
            lblLihatSemua.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    onNavigate.accept("TRANSAKSI");
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    lblLihatSemua.setForeground(AppTheme.PRIMARY_DARK);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    lblLihatSemua.setForeground(AppTheme.PRIMARY);
                }
            });
            tableHeader.add(lblLihatSemua, BorderLayout.EAST);
        }

        tableCard.add(tableHeader, BorderLayout.NORTH);

        String[] cols = {"ID Trx", "Pelanggan", "Kendaraan", "Tgl Mulai", "Rencana Kembali", "Durasi", "Total Biaya", "Status"};
        recentModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        recentTable = new JTable(recentModel);
        AppTheme.styleTable(recentTable);
        AppTheme.setColumnWidths(recentTable, 80, 150, 230, 105, 115, 80, 125, 105);

        // Renderer kolom Status berbentuk Pill kapsul membulat
        recentTable.getColumnModel().getColumn(7).setCellRenderer(AppTheme.createStatusPillRenderer());

        JScrollPane scroll = new JScrollPane(recentTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 229, 240)));
        scroll.getViewport().setBackground(Color.WHITE);
        tableCard.add(scroll, BorderLayout.CENTER);

        centerPanel.add(tableCard, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        refreshData();
    }

    private JPanel createStatCard(String title, JLabel valueLabel, String subtitle, Color accentColor, String targetCard) {
        Color stripeColor = accentColor != null ? accentColor : AppTheme.PRIMARY;
        AppTheme.RoundedPanel card = new AppTheme.RoundedPanel(new BorderLayout(0, 6), 16, Color.WHITE, AppTheme.BORDER_COLOR);
        card.setTopStripeColor(stripeColor);
        card.setBorder(new EmptyBorder(16, 18, 14, 18));

        if (onNavigate != null && targetCard != null) {
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    onNavigate.accept(targetCard);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    card.setBorderColor(stripeColor);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    card.setBorderColor(AppTheme.BORDER_COLOR);
                }
            });
        }

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(AppTheme.FONT_SMALL_BOLD);
        lblTitle.setForeground(stripeColor);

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

    public final void refreshData() {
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
