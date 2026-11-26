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
    private final PromoPanel promoPanel;
    private final TransaksiPanel transaksiPanel;

    private final Map<String, SidebarButton> navButtons = new LinkedHashMap<>();
    private final JLabel lblPageTitle = new JLabel("Dashboard");

    public MainFrame(RentalManager manager) {
        this(manager, "admin", "Administrator Rental Bormmm");
    }

    public MainFrame(RentalManager manager, String username, String adminName) {
        this.manager = manager;
        this.currentUsername = username;
        this.currentAdminName = adminName;

        setTitle("Rental Bormmm - Manajemen Rental Kendaraan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 740);
        setMinimumSize(new Dimension(1024, 650));
        setLocationRelativeTo(null);

        // Inisialisasi Panel Halaman
        dashboardPanel = new DashboardPanel(manager, this::showPage);
        kasirPanel = new KasirPanel(manager, () -> showPage("TRANSAKSI"));
        kendaraanPanel = new KendaraanPanel(manager);
        pelangganPanel = new PelangganPanel(manager);
        promoPanel = new PromoPanel(manager);
        transaksiPanel = new TransaksiPanel(manager, () -> showPage("KASIR"));

        contentCards.add(dashboardPanel, "DASHBOARD");
        contentCards.add(kasirPanel, "KASIR");
        contentCards.add(kendaraanPanel, "KENDARAAN");
        contentCards.add(pelangganPanel, "PELANGGAN");
        contentCards.add(promoPanel, "PROMO");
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
        sidebar.setPreferredSize(new Dimension(264, getHeight()));
        sidebar.setBackground(AppTheme.SIDEBAR_BG);
        sidebar.setBorder(new EmptyBorder(20, 18, 18, 18));

        // 1. Brand / Logo Bagian Atas
        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(40, 80, 140)),
                new EmptyBorder(0, 4, 16, 4)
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

        // 2. Menu Navigasi Tengah
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setOpaque(false);
        menuPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        JLabel lblOpsSection = createSidebarSectionLabel("OPERASIONAL");
        menuPanel.add(lblOpsSection);

        SidebarButton btnDash = createNavButton("Dashboard", "DASHBOARD", "Dashboard");
        SidebarButton btnKasir = createNavButton("Kasir & Sewa Baru", "KASIR", "Kasir & Sewa Baru");
        SidebarButton btnTransaksi = createNavButton("Transaksi & Pengembalian", "TRANSAKSI", "Transaksi & Pengembalian");

        menuPanel.add(btnDash);
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(btnKasir);
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(btnTransaksi);

        menuPanel.add(Box.createVerticalStrut(18));
        JLabel lblMasterSection = createSidebarSectionLabel("DATA MASTER");
        menuPanel.add(lblMasterSection);

        SidebarButton btnKendaraan = createNavButton("Data Kendaraan", "KENDARAAN", "Data Kendaraan");
        SidebarButton btnPelanggan = createNavButton("Data Pelanggan", "PELANGGAN", "Data Pelanggan");
        SidebarButton btnPromo = createNavButton("Promo & Diskon", "PROMO", "Promo & Diskon");

        menuPanel.add(btnKendaraan);
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(btnPelanggan);
        menuPanel.add(Box.createVerticalStrut(8));
        menuPanel.add(btnPromo);

        sidebar.add(menuPanel, BorderLayout.CENTER);

        // 3. Footer Sidebar (Ubah Password & Logout)
        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(40, 80, 140)),
                new EmptyBorder(14, 0, 0, 0)
        ));

        JButton btnUbahPassword = new AppTheme.CustomColorButton(
                "Ubah Password",
                AppTheme.SIDEBAR_ITEM_BG,
                Color.WHITE,
                new Color(70, 115, 180)
        );
        btnUbahPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnUbahPassword.setPreferredSize(new Dimension(228, 38));
        btnUbahPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnUbahPassword.addActionListener(e -> showUbahPasswordDialog());

        JButton btnLogout = AppTheme.createButton("Logout", AppTheme.DANGER, Color.WHITE);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnLogout.setPreferredSize(new Dimension(228, 38));
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.addActionListener(e -> {
            int konfirm = JOptionPane.showConfirmDialog(this,
                    "Apakah Anda yakin ingin keluar ke halaman login?",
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

        footer.add(btnUbahPassword);
        footer.add(Box.createVerticalStrut(8));
        footer.add(btnLogout);

        sidebar.add(footer, BorderLayout.SOUTH);

        setActiveButton(btnDash);
        return sidebar;
    }

    private void showUbahPasswordDialog() {
        JDialog dlg = new JDialog(this, "Ubah Password", true);
        dlg.setLayout(new BorderLayout());
        dlg.getContentPane().setBackground(Color.WHITE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 24, 14, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JLabel lblUserVal = new JLabel(currentAdminName + " (" + currentUsername + ")");
        lblUserVal.setFont(AppTheme.FONT_BOLD);
        lblUserVal.setForeground(AppTheme.PRIMARY_DARK);

        JPasswordField txtOldPass = new JPasswordField(18);
        JPasswordField txtNewPass = new JPasswordField(18);
        JPasswordField txtConfirmPass = new JPasswordField(18);
        for (JPasswordField pf : new JPasswordField[]{txtOldPass, txtNewPass, txtConfirmPass}) {
            AppTheme.stylePasswordField(pf);
            Dimension pref = pf.getPreferredSize();
            pf.setPreferredSize(new Dimension(Math.max(pref.width, 220), 34));
        }

        JCheckBox chkShow = new JCheckBox("Tampilkan Password");
        chkShow.setOpaque(false);
        chkShow.setFont(AppTheme.FONT_SMALL);
        chkShow.setForeground(AppTheme.TEXT_MUTED);
        chkShow.setFocusPainted(false);
        chkShow.setCursor(new Cursor(Cursor.HAND_CURSOR));
        char defaultEcho = txtOldPass.getEchoChar();
        chkShow.addActionListener(e -> {
            char echo = chkShow.isSelected() ? (char) 0 : defaultEcho;
            txtOldPass.setEchoChar(echo);
            txtNewPass.setEchoChar(echo);
            txtConfirmPass.setEchoChar(echo);
        });

        Insets labelInsets = new Insets(6, 0, 6, 14);
        Insets fieldInsets = new Insets(6, 0, 6, 0);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0; gbc.insets = labelInsets;
        form.add(AppTheme.createFormLabel("Akun"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.insets = fieldInsets;
        form.add(lblUserVal, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0; gbc.insets = labelInsets;
        form.add(AppTheme.createFormLabel("Password Lama"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.insets = fieldInsets;
        form.add(txtOldPass, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0; gbc.insets = labelInsets;
        form.add(AppTheme.createFormLabel("Password Baru"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.insets = fieldInsets;
        form.add(txtNewPass, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0; gbc.insets = labelInsets;
        form.add(AppTheme.createFormLabel("Konfirmasi Password"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.insets = fieldInsets;
        form.add(txtConfirmPass, gbc);

        gbc.gridx = 1; gbc.gridy = 4; gbc.insets = new Insets(2, 0, 4, 0);
        form.add(chkShow, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(new Color(248, 250, 252));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_COLOR));

        JButton btnBatal = AppTheme.createOutlineButton("Batal", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        JButton btnSimpan = AppTheme.createButton("Simpan Password", AppTheme.PRIMARY, Color.WHITE);

        Runnable submitAction = () -> {
            String oldPass = new String(txtOldPass.getPassword()).trim();
            String newPass = new String(txtNewPass.getPassword()).trim();
            String confirmPass = new String(txtConfirmPass.getPassword()).trim();

            if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                JOptionPane.showMessageDialog(dlg,
                        "Semua kolom password wajib diisi.",
                        "Peringatan Input",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(dlg,
                        "Password Baru dan Konfirmasi Password Baru tidak cocok!",
                        "Validasi Password",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (newPass.length() < 4) {
                JOptionPane.showMessageDialog(dlg,
                        "Password Baru minimal harus 4 karakter.",
                        "Validasi Password",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                boolean updated = DatabaseHelper.updateAdminPassword(currentUsername, oldPass, newPass);
                if (updated) {
                    JOptionPane.showMessageDialog(dlg,
                            "Password administrator berhasil diperbarui!",
                            "Sukses",
                            JOptionPane.INFORMATION_MESSAGE);
                    dlg.dispose();
                } else {
                    JOptionPane.showMessageDialog(dlg,
                            "Gagal memperbarui password administrator.",
                            "Gagal Ubah Password",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg,
                        ex.getMessage(),
                        "Gagal Ubah Password",
                        JOptionPane.ERROR_MESSAGE);
            }
        };

        btnBatal.addActionListener(e -> dlg.dispose());
        btnSimpan.addActionListener(e -> submitAction.run());
        txtConfirmPass.addActionListener(e -> submitAction.run());

        btnPanel.add(btnBatal);
        btnPanel.add(btnSimpan);

        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnPanel, BorderLayout.SOUTH);
        dlg.pack();
        dlg.setMinimumSize(new Dimension(480, dlg.getPreferredSize().height));
        dlg.setSize(new Dimension(Math.max(480, dlg.getPreferredSize().width), dlg.getPreferredSize().height));
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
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
            case "PROMO" -> promoPanel.refreshTable();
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

        JPanel rightMeta = new JPanel(new GridBagLayout());
        rightMeta.setOpaque(false);

        JPanel metaRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        metaRow.setOpaque(false);

        JLabel lblDate = new JLabel(todayStr);
        lblDate.setFont(AppTheme.FONT_BODY);
        lblDate.setForeground(AppTheme.TEXT_MUTED);

        JLabel lblAdminBadge = AppTheme.createPillLabel(currentAdminName, AppTheme.PRIMARY_LIGHT, AppTheme.PRIMARY_DARK);

        metaRow.add(lblDate);
        metaRow.add(lblAdminBadge);
        rightMeta.add(metaRow);
        topbar.add(rightMeta, BorderLayout.EAST);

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
            setBorder(new EmptyBorder(12, 16, 12, 12));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            setPreferredSize(new Dimension(228, 44));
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
            super.paintComponent(g);
        }
    }
}
