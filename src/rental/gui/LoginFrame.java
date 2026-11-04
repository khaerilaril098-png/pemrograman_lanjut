package rental.gui;

import rental.service.DatabaseHelper;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class LoginFrame extends JFrame {
    private final RentalManager manager;
    private final JTextField txtUsername = new JTextField("");
    private final JPasswordField txtPassword = new JPasswordField("");

    public LoginFrame(RentalManager manager) {
        this.manager = manager;

        setTitle("Login Administrator - Rental Bormmm Makassar");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Ukuran sama dengan Dashboard (MainFrame)
        setSize(1180, 740);
        setMinimumSize(new Dimension(1024, 650));
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(AppTheme.BG_LIGHT);

        // Bagian Atas: Header Nama Rental & Tempatnya
        rootPanel.add(createTopBrandHeader(), BorderLayout.NORTH);

        // Bagian Tengah: Kartu Login Admin tepat di tengah layar
        rootPanel.add(createCenterLoginCard(), BorderLayout.CENTER);

        setContentPane(rootPanel);
    }

    private JPanel createTopBrandHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(AppTheme.SIDEBAR_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, AppTheme.PRIMARY),
                new EmptyBorder(22, 24, 22, 24)
        ));

        JLabel lblBrand = new JLabel("RENTAL BORMMM");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblAddress = new JLabel("Jl. Sungai Saddang Baru Makassar");
        lblAddress.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblAddress.setForeground(new Color(200, 222, 250));
        lblAddress.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(lblBrand);
        header.add(Box.createVerticalStrut(4));
        header.add(lblAddress);

        return header;
    }

    private JPanel createCenterLoginCard() {
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(AppTheme.BG_LIGHT);
        centerWrapper.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Kartu Putih Form Login di Tengah
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(480, 500));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 0, 0, 0, AppTheme.PRIMARY),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1),
                        new EmptyBorder(32, 42, 32, 42)
                )
        ));

        JLabel lblTitle = new JLabel("Login Administrator");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(AppTheme.PRIMARY_DARK);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Masukkan password admin untuk mengakses dashboard");
        lblSubtitle.setFont(AppTheme.FONT_BODY);
        lblSubtitle.setForeground(AppTheme.TEXT_MUTED);
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(4));
        card.add(lblSubtitle);
        card.add(Box.createVerticalStrut(18));

        // Indikator Status Database
        boolean dbConnected = DatabaseHelper.checkConnection();
        JPanel dbPanel = new JPanel(new BorderLayout());
        dbPanel.setBackground(dbConnected ? new Color(236, 253, 245) : new Color(254, 243, 199));
        dbPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(dbConnected ? new Color(16, 185, 129) : new Color(245, 158, 11), 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        dbPanel.setMaximumSize(new Dimension(400, 38));
        dbPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDb = new JLabel(dbConnected
                ? "Status Database: MySQL XAMPP Terhubung"
                : "Status Database: Mode Memori Lokal (Offline)");
        lblDb.setFont(AppTheme.FONT_SMALL_BOLD);
        lblDb.setForeground(dbConnected ? new Color(6, 95, 70) : new Color(146, 64, 14));
        dbPanel.add(lblDb, BorderLayout.CENTER);

        card.add(dbPanel);
        card.add(Box.createVerticalStrut(20));

        // Field Username
        JLabel lblUser = new JLabel("Username Admin");
        lblUser.setFont(AppTheme.FONT_BOLD);
        lblUser.setForeground(AppTheme.TEXT_PRIMARY);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblUser);
        card.add(Box.createVerticalStrut(8));

        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setForeground(AppTheme.TEXT_PRIMARY);
        txtUsername.setMaximumSize(new Dimension(400, 42));
        txtUsername.setPreferredSize(new Dimension(396, 42));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1),
                new EmptyBorder(0, 12, 0, 12)
        ));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(txtUsername);

        card.add(Box.createVerticalStrut(16));

        // Field Password
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(AppTheme.FONT_BOLD);
        lblPass.setForeground(AppTheme.TEXT_PRIMARY);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblPass);
        card.add(Box.createVerticalStrut(8));

        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setForeground(AppTheme.TEXT_PRIMARY);
        txtPassword.setMaximumSize(new Dimension(400, 42));
        txtPassword.setPreferredSize(new Dimension(396, 42));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER_COLOR, 1),
                new EmptyBorder(0, 12, 0, 12)
        ));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(txtPassword);

        card.add(Box.createVerticalStrut(10));

        // Checkbox Tampilkan Password
        JCheckBox chkShow = new JCheckBox("Tampilkan Password");
        chkShow.setBackground(Color.WHITE);
        chkShow.setFont(AppTheme.FONT_SMALL);
        chkShow.setForeground(AppTheme.TEXT_MUTED);
        chkShow.setFocusPainted(false);
        chkShow.setAlignmentX(Component.LEFT_ALIGNMENT);
        char defaultEcho = txtPassword.getEchoChar();
        chkShow.addActionListener(e -> {
            if (chkShow.isSelected()) {
                txtPassword.setEchoChar((char) 0);
            } else {
                txtPassword.setEchoChar(defaultEcho);
            }
        });
        card.add(chkShow);

        card.add(Box.createVerticalStrut(20));

        // Tombol Masuk (Biru Kontras Tinggi)
        JButton btnLogin = AppTheme.createButton("MASUK KE DASHBOARD", AppTheme.PRIMARY, Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setMaximumSize(new Dimension(400, 46));
        btnLogin.setPreferredSize(new Dimension(396, 46));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> prosesLogin());
        card.add(btnLogin);

        card.add(Box.createVerticalStrut(20));

        // Kotak Info Kredensial Default (Lebar penuh agar tidak terpotong)
        JPanel infoBox = new JPanel(new BorderLayout());
        infoBox.setBackground(AppTheme.PRIMARY_LIGHT);
        infoBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(144, 202, 249), 1),
                new EmptyBorder(10, 14, 10, 14)
        ));
        infoBox.setMaximumSize(new Dimension(400, 42));
        infoBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblHint = new JLabel("Akun Default:   Username: admin   |   Password: admin123", SwingConstants.CENTER);
        lblHint.setFont(AppTheme.FONT_SMALL_BOLD);
        lblHint.setForeground(AppTheme.PRIMARY_DARK);
        infoBox.add(lblHint, BorderLayout.CENTER);
        card.add(infoBox);

        // Pintasan tombol Enter
        KeyAdapter enterKey = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    prosesLogin();
                }
            }
        };
        txtUsername.addKeyListener(enterKey);
        txtPassword.addKeyListener(enterKey);

        centerWrapper.add(card);
        return centerWrapper;
    }

    private void prosesLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Silakan isi Username dan Password terlebih dahulu.",
                    "Peringatan Input",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (DatabaseHelper.validateAdmin(user, pass)) {
            String namaLengkap = DatabaseHelper.getAdminFullName(user);
            Dimension currentSize = getSize();
            Point currentLoc = getLocation();
            int currentState = getExtendedState();

            dispose();

            SwingUtilities.invokeLater(() -> {
                MainFrame frame = new MainFrame(manager, user, namaLengkap);
                frame.setSize(currentSize);
                frame.setLocation(currentLoc);
                frame.setExtendedState(currentState);
                frame.setVisible(true);
            });
        } else {
            JOptionPane.showMessageDialog(this,
                    "Username atau Password salah!\nGunakan default: admin / admin123",
                    "Login Gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
