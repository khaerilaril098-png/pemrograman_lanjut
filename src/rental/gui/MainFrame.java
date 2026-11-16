package rental.gui;

import rental.config.AppConfig;
import rental.service.DatabaseHelper;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class MainFrame extends JFrame {
    private final RentalManager manager;
    private final String currentUsername;
    private final String currentAdminName;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);

    private final DashboardPanel dashboardPanel;
    private final KasirPanel kasirPanel;
    private final KendaraanPanel kendaraanPanel;
    private final PelangganPanel pelangganPanel;
    private final TransaksiPanel transaksiPanel;

    private final Map<String, SidebarButton> navButtons = new LinkedHashMap<>();
    private final JLabel lblPageTitle = new JLabel("Ringkasan Sistem & Statistik");

    public MainFrame(RentalManager manager) {
        this(manager, "admin", "Administrator Rental Bormmm");
    }

    public MainFrame(RentalManager manager, String username, String adminName) {
        this.manager = manager;
        this.currentUsername = username;
        this.currentAdminName = adminName;

        setTitle("Sistem Manajemen Rental Kendaraan - Rental Bormmm Makassar");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 740);
        setMinimumSize(new Dimension(1024, 650));
        setLocationRelativeTo(null);

        // Inisialisasi Panel Halaman
        dashboardPanel = new DashboardPanel(manager, this::showPage);
        kasirPanel = new KasirPanel(manager, () -> showPage("TRANSAKSI"));
        kendaraanPanel = new KendaraanPanel(manager);
        pelangganPanel = new PelangganPanel(manager);
        transaksiPanel = new TransaksiPanel(manager, () -> showPage("KASIR"));

        contentCards.add(dashboardPanel, "DASHBOARD");
        contentCards.add(kasirPanel, "KASIR");
        contentCards.add(kendaraanPanel, "KENDARAAN");
        contentCards.add(pelangganPanel, "PELANGGAN");
        contentCards.add(transaksiPanel, "TRANSAKSI");

        // Layout Utama: Sidebar di Kiri, Topbar + Konten di Kanan
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(AppTheme.BG_LIGHT);

        mainContainer.add(createSidebar(), BorderLayout.WEST);

        JPanel rightPane = new JPanel(new BorderLayout());
        rightPane.setBackground(AppTheme.BG_LIGHT);
        rightPane.add(createTopbar(), BorderLayout.NORTH);
        rightPane.add(contentCards, BorderLayout.CENTER);

        mainContainer.add(rightPane, BorderLayout.CENTER);
        setContentPane(mainContainer);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(260, getHeight()));
        sidebar.setBackground(AppTheme.SIDEBAR_BG);
        sidebar.setBorder(new EmptyBorder(24, 18, 24, 18));

        // 1. Brand / Logo Bagian Atas
        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(40, 80, 140)),
                new EmptyBorder(0, 4, 18, 4)
        ));

        JLabel lblLogo = new JLabel("RENTAL BORMMM");
        lblLogo.setFont(AppTheme.FONT_LOGO);
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblLocation = new JLabel(AppConfig.getAppAddress());
        lblLocation.setFont(AppTheme.FONT_SMALL);
        lblLocation.setForeground(new Color(190, 215, 245));
        lblLocation.setAlignmentX(Component.LEFT_ALIGNMENT);

        brandPanel.add(lblLogo);
        brandPanel.add(Box.createVerticalStrut(4));
        brandPanel.add(lblLocation);

        sidebar.add(brandPanel, BorderLayout.NORTH);

        // 2. Menu Navigasi Tengah (Dikelompokkan berdasarkan alur kerja)
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setOpaque(false);
        menuPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        JLabel lblOpsSection = createSidebarSectionLabel("ALUR OPERASIONAL");
        menuPanel.add(lblOpsSection);

        SidebarButton btnDash = createNavButton("Dashboard", "DASHBOARD", "Ringkasan Sistem & Alur Cepat");
        SidebarButton btnKasir = createNavButton("1. Kasir & Sewa Baru", "KASIR", "Langkah 1: Pilih Unit & Proses Sewa Pelanggan");
        SidebarButton btnTransaksi = createNavButton("2. Transaksi & Kembali", "TRANSAKSI", "Langkah 2: Pantau Sewa Aktif & Pengembalian");

        menuPanel.add(btnDash);
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(btnKasir);
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(btnTransaksi);

        menuPanel.add(Box.createVerticalStrut(16));
        JLabel lblMasterSection = createSidebarSectionLabel("DATA MASTER");
        menuPanel.add(lblMasterSection);

        SidebarButton btnKendaraan = createNavButton("Data Kendaraan", "KENDARAAN", "Manajemen Armada Mobil & Motor");
        SidebarButton btnPelanggan = createNavButton("Data Pelanggan", "PELANGGAN", "Manajemen Data Kontak Pelanggan");

        menuPanel.add(btnKendaraan);
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(btnPelanggan);

        sidebar.add(menuPanel, BorderLayout.CENTER);

        // 3. Footer Sidebar (Info Admin, Status DB, & Tombol Logout)
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(40, 80, 140)),
                new EmptyBorder(16, 4, 0, 4)
        ));

        JLabel lblAdminInfo = new JLabel("Admin: " + currentAdminName);
        lblAdminInfo.setFont(AppTheme.FONT_SMALL_BOLD);
        lblAdminInfo.setForeground(Color.WHITE);
        lblAdminInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        boolean dbConn = DatabaseHelper.checkConnection();
        JLabel lblStatus = new JLabel(dbConn
                ? "Status: MySQL Terhubung (:" + DatabaseHelper.getActivePort() + ")"
                : "Status: Mode Offline (Lokal)");
        lblStatus.setFont(AppTheme.FONT_SMALL);
        lblStatus.setForeground(dbConn ? new Color(110, 231, 183) : new Color(253, 224, 71));
        lblStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnLogout = AppTheme.createButton("Logout (Keluar Sistem)", AppTheme.DANGER, Color.WHITE);
        btnLogout.setMaximumSize(new Dimension(240, 40));
        btnLogout.setPreferredSize(new Dimension(224, 40));
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.addActionListener(e -> {
            int konfirm = JOptionPane.showConfirmDialog(this,
                    "Apakah Anda yakin ingin keluar (Logout) ke halaman Login Admin?",
                    "Konfirmasi Logout",
                    JOptionPane.YES_NO_OPTION);
            if (konfirm == JOptionPane.YES_OPTION) {
                Dimension currentSize = getSize();
                Point currentLoc = getLocation();
                int state = getExtendedState();
                dispose();
                SwingUtilities.invokeLater(() -> {
                    LoginFrame login = new LoginFrame(manager);
                    login.setSize(currentSize);
                    login.setLocation(currentLoc);
                    login.setExtendedState(state);
                    login.setVisible(true);
                });
            }
        });

        JLabel lblVersion = new JLabel("Rental Bormmm Swing v2.2");
        lblVersion.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblVersion.setForeground(new Color(140, 175, 215));
        lblVersion.setAlignmentX(Component.LEFT_ALIGNMENT);

        footer.add(lblAdminInfo);
        footer.add(Box.createVerticalStrut(4));
        footer.add(lblStatus);
        footer.add(Box.createVerticalStrut(12));
        footer.add(btnLogout);
        footer.add(Box.createVerticalStrut(10));
        footer.add(lblVersion);

        sidebar.add(footer, BorderLayout.SOUTH);

        setActiveButton(btnDash);
        return sidebar;
    }

    private JLabel createSidebarSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(new Color(148, 180, 225));
        lbl.setBorder(new EmptyBorder(0, 6, 10, 0));
        lbl.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        return lbl;
    }

    private SidebarButton createNavButton(String title, String cardKey, String pageHeader) {
        SidebarButton btn = new SidebarButton(title, pageHeader);
        btn.addActionListener(e -> showPage(cardKey));

        navButtons.put(cardKey, btn);
        return btn;
    }

    /**
     * Menampilkan halaman berdasarkan key CardLayout serta menyinkronkan judul topbar,
     * status tombol sidebar aktif, dan pembaruan data panel terkait.
     */
    public void showPage(String cardKey) {
        SidebarButton targetBtn = navButtons.get(cardKey);
        if (targetBtn == null) {
            return;
        }
        cardLayout.show(contentCards, cardKey);
        lblPageTitle.setText(targetBtn.getPageHeader());
        setActiveButton(targetBtn);

        switch (cardKey) {
            case "DASHBOARD" -> dashboardPanel.refreshData();
            case "KASIR" -> kasirPanel.refreshData();
            case "KENDARAAN" -> kendaraanPanel.refreshTable();
            case "PELANGGAN" -> pelangganPanel.refreshTable();
            case "TRANSAKSI" -> transaksiPanel.refreshTable();
            default -> {}
        }
    }

    private void setActiveButton(SidebarButton activeBtn) {
        for (SidebarButton btn : navButtons.values()) {
            btn.setActive(btn == activeBtn);
        }
    }

    private JPanel createTopbar() {
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(Color.WHITE);
        topbar.setPreferredSize(new Dimension(getWidth(), 60));
        topbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER_COLOR),
                new EmptyBorder(0, 24, 0, 24)
        ));

        lblPageTitle.setFont(AppTheme.FONT_SUBTITLE);
        lblPageTitle.setForeground(AppTheme.PRIMARY_DARK);
        topbar.add(lblPageTitle, BorderLayout.WEST);

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID"));
        String todayStr = LocalDate.now().format(dtf);

        JLabel lblDate = new JLabel("Tanggal: " + todayStr + "   |   User: " + currentUsername);
        lblDate.setFont(AppTheme.FONT_BOLD);
        lblDate.setForeground(AppTheme.TEXT_MUTED);
        topbar.add(lblDate, BorderLayout.EAST);

        return topbar;
    }

    /**
     * Tombol navigasi sidebar custom yang menggambar latar belakang sendiri
     * sehingga teks menu selalu tampil putih terang di atas warna biru tua/cerah.
     */
    private static class SidebarButton extends JButton {
        private final String pageHeader;
        private boolean active = false;
        private boolean hovered = false;

        public SidebarButton(String text, String pageHeader) {
            super(text);
            this.pageHeader = pageHeader;
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(Color.WHITE);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(12, 16, 12, 16));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(240, 46));
            setPreferredSize(new Dimension(224, 46));
            setAlignmentX(Component.LEFT_ALIGNMENT);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public String getPageHeader() {
            return pageHeader;
        }

        public void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                g2.setColor(AppTheme.PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(227, 242, 253));
                g2.fillRoundRect(4, 10, 4, getHeight() - 20, 4, 4);
            } else if (hovered) {
                g2.setColor(AppTheme.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            } else {
                g2.setColor(AppTheme.SIDEBAR_ITEM_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }

            g2.dispose();
            setForeground(Color.WHITE);
            super.paintComponent(g);
        }
    }
}
