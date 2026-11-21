package rental.gui;

import rental.config.AppConfig;
import rental.service.DatabaseHelper;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class LoginFrame extends JFrame {
    private final RentalManager manager;
    private final JTextField txtUsername = new JTextField("");
    private final JPasswordField txtPassword = new JPasswordField("");

    public LoginFrame(RentalManager manager) {
        this.manager = manager;

        setTitle("Login - Rental Bormmm");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 740);
        setMinimumSize(new Dimension(1024, 650));
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(AppTheme.BG_LIGHT);

        rootPanel.add(createTopBrandHeader(), BorderLayout.NORTH);
        rootPanel.add(createCenterLoginCard(), BorderLayout.CENTER);

        setContentPane(rootPanel);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                txtUsername.requestFocusInWindow();
            }
        });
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

        JLabel lblAddress = new JLabel(AppConfig.getAppAddress());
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
        centerWrapper.setBorder(new EmptyBorder(24, 24, 24, 24));

        AppTheme.RoundedPanel card = new AppTheme.RoundedPanel(18, Color.WHITE, AppTheme.BORDER_COLOR);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setTopStripeColor(AppTheme.PRIMARY);
        card.setBorder(new EmptyBorder(36, 40, 36, 40));

        JLabel lblTitle = new JLabel("Login Administrator");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(AppTheme.PRIMARY_DARK);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Masuk dengan akun administrator Anda");
        lblSubtitle.setFont(AppTheme.FONT_BODY);
        lblSubtitle.setForeground(AppTheme.TEXT_MUTED);
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(6));
        card.add(lblSubtitle);
        card.add(Box.createVerticalStrut(24));

        // Field Username
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(AppTheme.FONT_BOLD);
        lblUser.setForeground(AppTheme.TEXT_PRIMARY);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblUser);
        card.add(Box.createVerticalStrut(6));

        AppTheme.styleTextInput(txtUsername);
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setMaximumSize(new Dimension(360, 42));
        txtUsername.setPreferredSize(new Dimension(360, 42));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(txtUsername);

        card.add(Box.createVerticalStrut(16));

        // Field Password
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(AppTheme.FONT_BOLD);
        lblPass.setForeground(AppTheme.TEXT_PRIMARY);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblPass);
        card.add(Box.createVerticalStrut(6));

        AppTheme.stylePasswordField(txtPassword);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setMaximumSize(new Dimension(360, 42));
        txtPassword.setPreferredSize(new Dimension(360, 42));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(txtPassword);

        card.add(Box.createVerticalStrut(10));

        // Checkbox Tampilkan Password
        JCheckBox chkShow = new JCheckBox("Tampilkan Password");
        chkShow.setOpaque(false);
        chkShow.setFont(AppTheme.FONT_SMALL);
        chkShow.setForeground(AppTheme.TEXT_MUTED);
        chkShow.setFocusPainted(false);
        chkShow.setCursor(new Cursor(Cursor.HAND_CURSOR));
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

        card.add(Box.createVerticalStrut(24));

        // Tombol Masuk
        JButton btnLogin = AppTheme.createButton("Masuk", AppTheme.PRIMARY, Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setMaximumSize(new Dimension(360, 44));
        btnLogin.setPreferredSize(new Dimension(360, 44));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> prosesLogin());
        card.add(btnLogin);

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
                    "Username atau Password salah! Silakan periksa kembali kredensial Anda.",
                    "Login Gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
