package rental.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.util.Locale;

public class AppTheme {
    // Palet Warna Utama: Biru & Putih (Kontras Tinggi & Jelas)
    public static final Color PRIMARY = new Color(25, 118, 210);        // Biru Utama (#1976D2)
    public static final Color PRIMARY_HOVER = new Color(21, 101, 192);  // Biru Hover (#1565C0)
    public static final Color PRIMARY_DARK = new Color(13, 71, 161);    // Biru Tua (#0D47A1)
    public static final Color PRIMARY_LIGHT = new Color(227, 242, 253); // Biru Muda Seleksi (#E3F2FD)
    public static final Color ACCENT_BLUE = new Color(2, 136, 209);     // Biru Aksen (#0288D1)

    public static final Color SIDEBAR_BG = new Color(15, 44, 89);       // Biru Navy Gelap (#0F2C59)
    public static final Color SIDEBAR_ITEM_BG = new Color(23, 58, 112); // Biru Navy Item Non-Aktif
    public static final Color SIDEBAR_HOVER = new Color(32, 78, 145);   // Biru Navy Hover

    public static final Color BG_LIGHT = new Color(240, 245, 250);      // Latar Belakang Utama
    public static final Color CARD_BG = Color.WHITE;                    // Putih Bersih
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);     // Hitam Slate Tajam (#0F172A)
    public static final Color TEXT_MUTED = new Color(71, 85, 105);      // Abu-abu Tua Jelas (#475569)
    public static final Color BORDER_COLOR = new Color(180, 196, 215);  // Garis Batas Tegas & Utuh

    public static final Color SUCCESS = new Color(5, 150, 105);         // Hijau Tegas (#059669)
    public static final Color DANGER = new Color(220, 38, 38);          // Merah Tegas (#DC2626)
    public static final Color WARNING = new Color(217, 119, 6);         // Oranye Tegas (#D97706)

    // Tipografi Tajam & Mudah Dibaca
    public static final Font FONT_LOGO = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 19);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 12);

    public static void applyAntiAliasing() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
    }

    public static String formatRupiah(long nominal) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.GERMANY);
        return "Rp " + nf.format(nominal);
    }

    public static JButton createButton(String text, Color bg, Color fg) {
        return new CustomColorButton(text, bg, fg, null);
    }

    public static JButton createOutlineButton(String text, Color borderCol, Color fg) {
        return new CustomColorButton(text, Color.WHITE, fg, borderCol);
    }

    public static JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(18, 20, 18, 20)
        ));
        return card;
    }

    public static JTextField createStyledTextField(int columns) {
        JTextField txt = new JTextField(columns);
        txt.setFont(FONT_BODY);
        txt.setForeground(TEXT_PRIMARY);
        txt.setBackground(Color.WHITE);
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return txt;
    }

    /**
     * Membuat JComboBox dengan garis batas (border) 4 sisi penuh (kiri, kanan, atas, bawah)
     * agar garis bagian kanan tidak terpotong oleh tema bawaan Windows.
     */
    public static <T> JComboBox<T> createStyledComboBox(T[] items) {
        JComboBox<T> cb = new JComboBox<>(items);
        styleComboBox(cb);
        return cb;
    }

    public static void styleComboBox(JComboBox<?> cb) {
        cb.setFont(FONT_BODY);
        cb.setForeground(TEXT_PRIMARY);
        cb.setBackground(Color.WHITE);
        cb.setFocusable(false);

        // Gunakan UI custom agar garis kanan (right border) tidak pernah hilang
        cb.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton btn = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(Color.WHITE);
                        g2.fillRect(0, 0, getWidth(), getHeight());

                        // Gambar ikon panah bawah (chevron) yang tajam
                        int w = getWidth();
                        int h = getHeight();
                        int cx = w / 2;
                        int cy = h / 2;
                        g2.setColor(PRIMARY_DARK);
                        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                        g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                        g2.dispose();
                    }
                };
                btn.setBorder(BorderFactory.createEmptyBorder());
                btn.setContentAreaFilled(false);
                btn.setFocusPainted(false);
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                return btn;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(Color.WHITE);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });

        // Renderer item di dalam dropdown list dan saat terpilih
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(FONT_BODY);
                lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
                if (isSelected) {
                    lbl.setBackground(PRIMARY_LIGHT);
                    lbl.setForeground(PRIMARY_DARK);
                } else {
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(TEXT_PRIMARY);
                }
                return lbl;
            }
        });

        // Garis kotak utuh 4 sisi (Atas, Bawah, Kiri, Kanan)
        cb.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
    }

    /**
     * Mengatur tampilan JTable beserta Header dan selnya agar memiliki garis batas
     * vertikal dan horizontal yang utuh termasuk di bagian paling kanan.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(36);
        Color gridLineColor = new Color(210, 222, 238);
        table.setGridColor(gridLineColor);
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(PRIMARY_DARK);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setFillsViewportHeight(true);
        table.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, gridLineColor));

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                lbl.setOpaque(true);
                lbl.setBackground(PRIMARY);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(FONT_BOLD);
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, PRIMARY_DARK),
                        new EmptyBorder(0, 12, 0, 12)
                ));
                return lbl;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                c.setOpaque(true);
                if (isSelected) {
                    c.setBackground(PRIMARY_LIGHT);
                    c.setForeground(PRIMARY_DARK);
                    c.setFont(FONT_BOLD);
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 249, 255));
                    c.setForeground(TEXT_PRIMARY);
                    c.setFont(FONT_BODY);
                }
                c.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, gridLineColor),
                        new EmptyBorder(0, 12, 0, 12)
                ));
                return c;
            }
        });
    }

    public static void setColumnWidths(JTable table, int... widths) {
        TableColumnModel columnModel = table.getColumnModel();
        for (int i = 0; i < widths.length && i < columnModel.getColumnCount(); i++) {
            columnModel.getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    public static class CustomColorButton extends JButton {
        private Color normalBg;
        private Color hoverBg;
        private Color textFg;
        private Color borderCol;
        private boolean hovered = false;

        public CustomColorButton(String text, Color bg, Color fg, Color borderCol) {
            super(text);
            this.normalBg = bg;
            this.hoverBg = darkenColor(bg, 0.88f);
            this.textFg = fg;
            this.borderCol = borderCol;

            setFont(FONT_BOLD);
            setForeground(fg);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 18, 8, 18));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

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

        private Color darkenColor(Color c, float factor) {
            if (c.equals(Color.WHITE)) {
                return new Color(235, 243, 252);
            }
            return new Color(
                    Math.max((int) (c.getRed() * factor), 0),
                    Math.max((int) (c.getGreen() * factor), 0),
                    Math.max((int) (c.getBlue() * factor), 0)
            );
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setColor(hovered ? hoverBg : normalBg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);

            if (borderCol != null) {
                g2.setColor(hovered ? borderCol.darker() : borderCol);
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 6, 6);
            }

            g2.dispose();
            setForeground(textFg);
            super.paintComponent(g);
        }
    }
}
