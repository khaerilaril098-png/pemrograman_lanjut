package rental.gui;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BaseMultiResolutionImage;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.NumberFormat;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntConsumer;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import javax.swing.text.JTextComponent;

public class AppTheme {
    // Palet Warna Utama: Biru & Putih (Kontras Tinggi & Jelas)
    public static final Color PRIMARY = new Color(25, 118, 210);        // Biru Utama (#1976D2)
    public static final Color PRIMARY_DARK = new Color(13, 71, 161);    // Biru Tua (#0D47A1)
    public static final Color PRIMARY_LIGHT = new Color(227, 242, 253); // Biru Muda Seleksi (#E3F2FD)
    public static final Color ACCENT_BLUE = new Color(2, 136, 209);     // Biru Aksen (#0288D1)

    public static final Color SIDEBAR_BG = new Color(15, 44, 89);       // Biru Navy Gelap (#0F2C59)
    public static final Color SIDEBAR_ITEM_BG = new Color(23, 58, 112); // Biru Navy Item Non-Aktif
    public static final Color SIDEBAR_HOVER = new Color(32, 78, 145);   // Biru Navy Hover

    public static final Color BG_LIGHT = new Color(240, 245, 250);      // Latar Belakang Utama
    public static final Color CARD_BG = Color.WHITE;                    // Putih Bersih
    public static final Color FOOTER_BG = new Color(248, 250, 252);     // Latar Footer Dialog
    public static final Color TABLE_GRID_COLOR = new Color(220, 229, 240);
    public static final Color TABLE_ALT_ROW = new Color(245, 249, 255);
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
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
        return "Rp " + nf.format(nominal);
    }

    public static JButton createButton(String text, Color bg, Color fg) {
        return new CustomColorButton(text, bg, fg, null);
    }

    public static JButton createOutlineButton(String text, Color borderCol, Color fg) {
        return new CustomColorButton(text, Color.WHITE, fg, borderCol);
    }

    public static JPanel createCardPanel(Insets padding) {
        return createCardPanel(new BorderLayout(), padding);
    }

    public static JPanel createCardPanel(LayoutManager layout, Insets padding) {
        RoundedPanel card = new RoundedPanel(layout, 16, CARD_BG, BORDER_COLOR);
        if (padding != null) {
            card.setBorder(new EmptyBorder(padding.top, padding.left, padding.bottom, padding.right));
        }
        return card;
    }

    public static JPanel createPageHeader(String titleText, JComponent... rightComponents) {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);

        JLabel title = new JLabel(titleText);
        title.setFont(FONT_TITLE);
        title.setForeground(PRIMARY_DARK);
        header.add(title, BorderLayout.WEST);

        if (rightComponents != null && rightComponents.length > 0) {
            JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            rightPanel.setOpaque(false);
            for (JComponent comp : rightComponents) {
                if (comp != null) {
                    rightPanel.add(comp);
                }
            }
            header.add(rightPanel, BorderLayout.EAST);
        }
        return header;
    }

    public static JButton createResetButton(Runnable onReset) {
        JButton btn = createOutlineButton("Reset", PRIMARY, PRIMARY_DARK);
        btn.setBorder(new EmptyBorder(6, 14, 6, 14));
        btn.setPreferredSize(new Dimension(80, 34));
        btn.setMinimumSize(new Dimension(76, 34));
        if (onReset != null) {
            btn.addActionListener(e -> onReset.run());
        }
        return btn;
    }

    public static JLabel createReadOnlyValueLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(PRIMARY_DARK);
        lbl.setBorder(new EmptyBorder(6, 2, 6, 2));
        return lbl;
    }

    public static JCheckBox createShowPasswordToggle(JPasswordField... fields) {
        JCheckBox chkShow = new JCheckBox("Tampilkan Password");
        chkShow.setOpaque(false);
        chkShow.setFont(FONT_SMALL);
        chkShow.setForeground(TEXT_MUTED);
        chkShow.setFocusPainted(false);
        chkShow.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (fields != null && fields.length > 0) {
            char defaultEcho = '\u2022';
            for (JPasswordField pf : fields) {
                if (pf != null) {
                    defaultEcho = pf.getEchoChar();
                    break;
                }
            }
            final char resolvedDefaultEcho = defaultEcho;
            chkShow.addActionListener(e -> {
                char echo = chkShow.isSelected() ? (char) 0 : resolvedDefaultEcho;
                for (JPasswordField pf : fields) {
                    if (pf != null) {
                        pf.setEchoChar(echo);
                    }
                }
            });
        }
        return chkShow;
    }

    public static JTextField createStyledTextField(int columns) {
        JTextField txt = new JTextField(columns);
        styleTextInput(txt);
        Dimension pref = txt.getPreferredSize();
        txt.setPreferredSize(new Dimension(pref.width, 34));
        return txt;
    }

    public static void styleTextInput(JTextComponent comp) {
        comp.setFont(FONT_BODY);
        comp.setForeground(TEXT_PRIMARY);
        comp.setBackground(Color.WHITE);
        comp.setOpaque(true);
        Insets pad = new Insets(6, 12, 6, 12);
        RoundedBorder idleBorder = new RoundedBorder(10, BORDER_COLOR, 1, pad);
        RoundedBorder focusBorder = new RoundedBorder(10, PRIMARY, 2, pad);
        comp.setBorder(idleBorder);
        comp.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                comp.setBorder(focusBorder);
                comp.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                comp.setBorder(idleBorder);
                comp.repaint();
            }
        });
    }

    public static JLabel createFormLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    /**
     * Membuat JComboBox dengan garis batas membulat (rounded border) 4 sisi penuh
     * agar tampil modern dan tidak terpotong oleh tema bawaan Windows.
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
        cb.setOpaque(true);

        // Gunakan UI custom agar garis kanan dan sudut membulat tidak pernah terpotong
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
                btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
                lbl.setOpaque(true);
                if (isSelected && index >= 0) {
                    lbl.setBackground(PRIMARY_LIGHT);
                    lbl.setForeground(PRIMARY_DARK);
                } else {
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(TEXT_PRIMARY);
                }
                return lbl;
            }
        });

        cb.setBorder(new RoundedBorder(10, BORDER_COLOR, 1, new Insets(2, 6, 2, 6)));
        Dimension pref = cb.getPreferredSize();
        cb.setPreferredSize(new Dimension(Math.max(pref.width, 120), 34));
    }

    /**
     * Mengatur tampilan JTable beserta Header dan selnya agar memiliki garis batas
     * vertikal dan horizontal yang rapi serta seleksi baris tunggal.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(38);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(TABLE_GRID_COLOR);
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(PRIMARY_DARK);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setBorder(BorderFactory.createEmptyBorder());

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 40));
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(createHeaderRenderer(SwingConstants.LEFT));
        table.setDefaultRenderer(Object.class, createCellRenderer(SwingConstants.LEFT));
    }

    public static DefaultTableCellRenderer createHeaderRenderer(int alignment) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                lbl.setOpaque(true);
                lbl.setBackground(PRIMARY);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(FONT_BOLD);
                lbl.setHorizontalAlignment(alignment);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, PRIMARY_DARK),
                        new EmptyBorder(0, 12, 0, 12)
                ));
                return lbl;
            }
        };
    }

    public static void applyHeaderAlignments(JTable table, int... aligns) {
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                lbl.setOpaque(true);
                lbl.setBackground(PRIMARY);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(FONT_BOLD);
                lbl.setHorizontalAlignment(col >= 0 && col < aligns.length ? aligns[col] : SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 1, PRIMARY_DARK),
                        new EmptyBorder(0, 10, 0, 10)
                ));
                return lbl;
            }
        });
    }

    public static DefaultTableCellRenderer createCellRenderer(int alignment) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                c.setOpaque(true);
                c.setHorizontalAlignment(alignment);
                if (isSelected) {
                    c.setBackground(PRIMARY_LIGHT);
                    c.setForeground(PRIMARY_DARK);
                    c.setFont(FONT_BOLD);
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW);
                    c.setForeground(TEXT_PRIMARY);
                    c.setFont(FONT_BODY);
                }
                c.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, TABLE_GRID_COLOR),
                        new EmptyBorder(0, 12, 0, 12)
                ));
                return c;
            }
        };
    }

    public static JTable createAutoTrackTable(DefaultTableModel model, boolean useMinWidth) {
        JTable table = new JTable(model) {
            @Override
            public boolean getScrollableTracksViewportWidth() {
                if (getParent() == null) {
                    return false;
                }
                return useMinWidth
                        ? getMinimumSize().width <= getParent().getWidth()
                        : getPreferredSize().width < getParent().getWidth();
            }
        };
        styleTable(table);
        return table;
    }

    public static void cancelEditing(JTable table) {
        if (table != null && table.isEditing() && table.getCellEditor() != null) {
            table.getCellEditor().cancelCellEditing();
        }
    }

    public static JScrollPane createTableScrollPane(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(TABLE_GRID_COLOR));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    public static void addFormRow(JPanel form, GridBagConstraints gbc, int row, String labelText, JComponent field) {
        addFormRow(form, gbc, row, createFormLabel(labelText), field);
    }

    public static void addFormRow(JPanel form, GridBagConstraints gbc, int row, JComponent label, JComponent field) {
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

    public static void onTextChange(JTextComponent field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { action.run(); }
            @Override
            public void removeUpdate(DocumentEvent e) { action.run(); }
            @Override
            public void changedUpdate(DocumentEvent e) { action.run(); }
        });
    }

    public static JPanel createDialogFooter(JButton... buttons) {
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        btnPanel.setBackground(FOOTER_BG);
        btnPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(0, 14, 0, 14)
        ));
        for (JButton btn : buttons) {
            btnPanel.add(btn);
        }
        return btnPanel;
    }

    public static void installEscapeClose(JDialog dlg) {
        if (dlg != null) {
            dlg.getRootPane().registerKeyboardAction(
                    e -> dlg.dispose(),
                    KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                    JComponent.WHEN_IN_FOCUSED_WINDOW
            );
        }
    }

    public static void confirmAndDelete(
            Component parent,
            String message,
            String title,
            Runnable deleteAction,
            String successMessage,
            Runnable onSuccess) {
        int confirm = JOptionPane.showConfirmDialog(
                parent,
                message,
                title,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (deleteAction != null) {
                deleteAction.run();
            }
            if (successMessage != null && !successMessage.isEmpty()) {
                JOptionPane.showMessageDialog(parent, successMessage, "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            if (onSuccess != null) {
                onSuccess.run();
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(parent, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static File chooseSaveFile(
            Component parent,
            String dialogTitle,
            String filterDesc,
            String ext,
            String defaultFileName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(dialogTitle);
        if (filterDesc != null && ext != null && !ext.isEmpty()) {
            chooser.setFileFilter(new FileNameExtensionFilter(filterDesc, ext));
        }
        if (defaultFileName != null && !defaultFileName.isEmpty()) {
            chooser.setSelectedFile(new File(defaultFileName));
        }
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File file = chooser.getSelectedFile();
        if (ext != null && !ext.isEmpty()) {
            String normalizedExt = ext.startsWith(".") ? ext.substring(1) : ext;
            if (!file.getName().toLowerCase(Locale.ROOT).endsWith("." + normalizedExt.toLowerCase(Locale.ROOT))) {
                file = new File(file.getParentFile(), file.getName() + "." + normalizedExt);
            }
        }
        return file;
    }

    public static void finishModalDialog(JDialog dlg, Component relativeTo, int minWidth, JButton defaultButton) {
        if (defaultButton != null) {
            dlg.getRootPane().setDefaultButton(defaultButton);
        }
        installEscapeClose(dlg);
        dlg.pack();
        Dimension pref = dlg.getPreferredSize();
        dlg.setSize(new Dimension(Math.max(minWidth, pref.width), pref.height));
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(relativeTo);
        dlg.setVisible(true);
    }

    public static String safeDisplayText(String value) {
        return (value == null || value.trim().isEmpty()) ? "-" : value.trim();
    }

    public static void setColumnWidths(JTable table, int... widths) {
        TableColumnModel columnModel = table.getColumnModel();
        for (int i = 0; i < widths.length && i < columnModel.getColumnCount(); i++) {
            columnModel.getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    public static final class CustomColorButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final Color normalBg;
        private final Color hoverBg;
        private final Color borderCol;
        private boolean hovered = false;

        public CustomColorButton(String text, Color bg, Color fg, Color borderCol) {
            super(text);
            this.normalBg = bg;
            this.hoverBg = darkenColor(bg, 0.88f);
            this.borderCol = borderCol;

            setFont(FONT_BOLD);
            setForeground(fg);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 18, 8, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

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

            int w = getWidth();
            int h = getHeight();
            Color fill = !isEnabled()
                    ? new Color(203, 213, 225)
                    : (hovered ? hoverBg : normalBg);
            g2.setColor(fill);
            g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, Math.max(0, w - 1f), Math.max(0, h - 1f), 12f, 12f));

            if (borderCol != null) {
                Color strokeCol = !isEnabled()
                        ? BORDER_COLOR
                        : (hovered ? borderCol.darker() : borderCol);
                g2.setColor(strokeCol);
                g2.setStroke(new BasicStroke(1.25f));
                g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, Math.max(0, w - 1.5f), Math.max(0, h - 1.5f), 12f, 12f));
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static final class RoundedPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final int radius;
        private Color borderColor;
        private int borderThickness = 1;
        private Color topStripeColor;

        public RoundedPanel(int radius, Color bg, Color borderColor) {
            this(new FlowLayout(), radius, bg, borderColor);
        }

        public RoundedPanel(LayoutManager layout, int radius, Color bg, Color borderColor) {
            super(layout);
            this.radius = radius;
            this.borderColor = borderColor;
            setOpaque(false);
            if (bg != null) {
                setBackground(bg);
            }
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        public void setBorderThickness(int thickness) {
            this.borderThickness = Math.max(1, thickness);
            repaint();
        }

        public void setTopStripeColor(Color stripeColor) {
            this.topStripeColor = stripeColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Shape rr = new RoundRectangle2D.Float(0, 0, Math.max(0, w - 1), Math.max(0, h - 1), radius, radius);

            if (getBackground() != null) {
                g2.setColor(getBackground());
                g2.fill(rr);
            }

            if (topStripeColor != null) {
                Shape oldClip = g2.getClip();
                g2.setClip(rr);
                g2.setColor(topStripeColor);
                g2.fillRect(0, 0, w, 4);
                g2.setClip(oldClip);
            }

            if (borderColor != null && borderThickness > 0) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke((float) borderThickness));
                float inset = borderThickness / 2.0f;
                g2.draw(new RoundRectangle2D.Float(
                        inset,
                        inset,
                        Math.max(0, w - borderThickness - 0.5f),
                        Math.max(0, h - borderThickness - 0.5f),
                        radius,
                        radius
                ));
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class RoundedBorder extends AbstractBorder {
        private static final long serialVersionUID = 1L;
        private final int radius;
        private final Color color;
        private final int thickness;
        private final Insets padding;

        public RoundedBorder(int radius, Color color, int thickness, Insets padding) {
            this.radius = radius;
            this.color = color;
            this.thickness = thickness;
            this.padding = padding;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            RoundRectangle2D.Float roundRect = new RoundRectangle2D.Float(
                    x + 0.5f,
                    y + 0.5f,
                    Math.max(0, width - 1.5f),
                    Math.max(0, height - 1.5f),
                    radius,
                    radius
            );

            // Mask outer corners using nearest painted ancestor background so opaque inputs/combos appear cleanly rounded
            Color parentBg = BG_LIGHT;
            Container ancestor = c.getParent();
            while (ancestor != null) {
                if ((ancestor.isOpaque() || ancestor instanceof RoundedPanel) && ancestor.getBackground() != null) {
                    parentBg = ancestor.getBackground();
                    break;
                }
                ancestor = ancestor.getParent();
            }
            java.awt.geom.Area outerMask = new java.awt.geom.Area(new Rectangle(x, y, width, height));
            outerMask.subtract(new java.awt.geom.Area(roundRect));
            g2.setColor(parentBg);
            g2.fill(outerMask);

            g2.setColor(color);
            g2.setStroke(new BasicStroke((float) thickness));
            float inset = thickness / 2.0f;
            g2.draw(new RoundRectangle2D.Float(
                    x + inset,
                    y + inset,
                    Math.max(0, width - thickness - 0.5f),
                    Math.max(0, height - thickness - 0.5f),
                    radius,
                    radius
            ));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(padding.top, padding.left, padding.bottom, padding.right);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.top = padding.top;
            insets.left = padding.left;
            insets.bottom = padding.bottom;
            insets.right = padding.right;
            return insets;
        }
    }

    public static JLabel createPillLabel(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int h = getHeight();
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, Math.max(0, getWidth() - 1), Math.max(0, h - 1), h, h);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setOpaque(false);
        lbl.setFont(FONT_SMALL_BOLD);
        lbl.setForeground(fg);
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        lbl.setBorder(new EmptyBorder(3, 10, 3, 10));
        return lbl;
    }

    public static DefaultTableCellRenderer createStatusPillRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int r, int c) {
                String text = val != null ? val.toString() : "";
                Color bg;
                Color fg;
                if ("Tersedia".equalsIgnoreCase(text) || "SELESAI".equalsIgnoreCase(text)) {
                    bg = new Color(209, 250, 229);
                    fg = new Color(6, 95, 70);
                } else if ("Digunakan".equalsIgnoreCase(text) || "AKTIF".equalsIgnoreCase(text)) {
                    bg = new Color(254, 243, 199);
                    fg = new Color(146, 64, 14);
                } else {
                    bg = new Color(226, 232, 240);
                    fg = TEXT_PRIMARY;
                }

                JPanel cell = new JPanel(new GridBagLayout());
                cell.setOpaque(true);
                cell.setBackground(isSel ? PRIMARY_LIGHT : (r % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW));
                cell.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, TABLE_GRID_COLOR));
                cell.add(createPillLabel(text, bg, fg));
                return cell;
            }
        };
    }

    /**
     * Memasang kolom aksi (ikon Edit & Hapus) langsung di setiap baris JTable.
     */
    public static void installRowEditDeleteActions(
            JTable table,
            int actionColIndex,
            IntConsumer onEdit,
            IntConsumer onDelete,
            String editTooltip,
            String deleteTooltip) {
        TableColumn col = table.getColumnModel().getColumn(actionColIndex);
        col.setMinWidth(86);
        col.setPreferredWidth(88);
        col.setMaxWidth(104);
        col.setCellRenderer(new RowActionCell(table, onEdit, onDelete, editTooltip, deleteTooltip));
        col.setCellEditor(new RowActionCell(table, onEdit, onDelete, editTooltip, deleteTooltip));
    }

    public static Icon createSidebarIcon(String type, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                switch (type) {
                    case "DASHBOARD" -> {
                        g2.draw(new RoundRectangle2D.Double(1.5, 1.5, 5.2, 5.2, 1.8, 1.8));
                        g2.draw(new RoundRectangle2D.Double(9.3, 1.5, 5.2, 5.2, 1.8, 1.8));
                        g2.draw(new RoundRectangle2D.Double(1.5, 9.3, 5.2, 5.2, 1.8, 1.8));
                        g2.draw(new RoundRectangle2D.Double(9.3, 9.3, 5.2, 5.2, 1.8, 1.8));
                    }
                    case "KASIR" -> {
                        g2.draw(new RoundRectangle2D.Double(2.5, 1.5, 11.0, 13.0, 2.2, 2.2));
                        g2.draw(new Line2D.Double(5.2, 5.2, 10.8, 5.2));
                        g2.draw(new Line2D.Double(5.2, 8.2, 10.8, 8.2));
                        g2.draw(new Line2D.Double(5.2, 11.2, 8.5, 11.2));
                    }
                    case "TRANSAKSI" -> {
                        g2.draw(new Line2D.Double(2.0, 5.0, 13.5, 5.0));
                        g2.draw(new Line2D.Double(10.5, 2.2, 13.5, 5.0));
                        g2.draw(new Line2D.Double(10.5, 7.8, 13.5, 5.0));
                        g2.draw(new Line2D.Double(14.0, 11.0, 2.5, 11.0));
                        g2.draw(new Line2D.Double(5.5, 8.2, 2.5, 11.0));
                        g2.draw(new Line2D.Double(5.5, 13.8, 2.5, 11.0));
                    }
                    case "KENDARAAN" -> {
                        Path2D.Double roof = new Path2D.Double();
                        roof.moveTo(3.2, 7.5);
                        roof.lineTo(4.8, 3.8);
                        roof.lineTo(11.2, 3.8);
                        roof.lineTo(12.8, 7.5);
                        g2.draw(roof);
                        g2.draw(new RoundRectangle2D.Double(1.5, 7.5, 13.0, 4.5, 2.2, 2.2));
                        g2.draw(new Ellipse2D.Double(3.3, 11.3, 2.6, 2.6));
                        g2.draw(new Ellipse2D.Double(10.1, 11.3, 2.6, 2.6));
                        g2.draw(new Line2D.Double(4.0, 9.7, 5.4, 9.7));
                        g2.draw(new Line2D.Double(10.6, 9.7, 12.0, 9.7));
                    }
                    case "PELANGGAN" -> {
                        g2.draw(new Ellipse2D.Double(5.2, 1.8, 5.6, 5.6));
                        Path2D.Double shoulders = new Path2D.Double();
                        shoulders.moveTo(2.4, 14.0);
                        shoulders.curveTo(2.4, 10.2, 5.0, 9.2, 8.0, 9.2);
                        shoulders.curveTo(11.0, 9.2, 13.6, 10.2, 13.6, 14.0);
                        g2.draw(shoulders);
                    }
                    case "PROMO" -> {
                        Path2D.Double tag = new Path2D.Double();
                        tag.moveTo(2.0, 2.2);
                        tag.lineTo(8.2, 2.2);
                        tag.lineTo(14.0, 8.0);
                        tag.lineTo(8.0, 14.0);
                        tag.lineTo(2.0, 8.2);
                        tag.closePath();
                        g2.draw(tag);
                        g2.fill(new Ellipse2D.Double(4.5, 4.7, 2.2, 2.2));
                    }
                    case "PASSWORD" -> {
                        g2.draw(new RoundRectangle2D.Double(2.8, 7.2, 10.4, 7.0, 2.2, 2.2));
                        g2.draw(new Arc2D.Double(5.0, 2.0, 6.0, 7.2, 0, 180, Arc2D.OPEN));
                        g2.draw(new Line2D.Double(5.0, 5.6, 5.0, 7.2));
                        g2.draw(new Line2D.Double(11.0, 5.6, 11.0, 7.2));
                    }
                    case "LOGOUT" -> {
                        Path2D.Double door = new Path2D.Double();
                        door.moveTo(7.5, 2.0);
                        door.lineTo(2.5, 2.0);
                        door.lineTo(2.5, 14.0);
                        door.lineTo(7.5, 14.0);
                        g2.draw(door);
                        g2.draw(new Line2D.Double(6.2, 8.0, 13.8, 8.0));
                        g2.draw(new Line2D.Double(11.0, 5.2, 13.8, 8.0));
                        g2.draw(new Line2D.Double(11.0, 10.8, 13.8, 8.0));
                    }
                    default -> {
                    }
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return 16; }

            @Override
            public int getIconHeight() { return 16; }
        };
    }

    private static Icon createEditIcon(Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                Path2D.Double body = new Path2D.Double();
                body.moveTo(2.5, 11.5);
                body.lineTo(3.2, 8.6);
                body.lineTo(9.8, 2.0);
                body.lineTo(12.0, 4.2);
                body.lineTo(5.4, 10.8);
                body.closePath();
                g2.draw(body);
                g2.drawLine(8, 3, 11, 5);
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return 14; }

            @Override
            public int getIconHeight() { return 14; }
        };
    }

    private static Icon createDeleteIcon(Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                g2.draw(new Line2D.Double(2.0, 3.5, 12.0, 3.5));
                g2.draw(new RoundRectangle2D.Double(5.0, 1.5, 4.0, 2.0, 1.0, 1.0));
                // Badan tempat sampah
                Path2D.Double bin = new Path2D.Double();
                bin.moveTo(3.2, 3.5);
                bin.lineTo(4.0, 12.0);
                bin.lineTo(10.0, 12.0);
                bin.lineTo(10.8, 3.5);
                g2.draw(bin);
                // Garis dalam
                g2.draw(new Line2D.Double(5.8, 5.8, 5.8, 9.8));
                g2.draw(new Line2D.Double(8.2, 5.8, 8.2, 9.8));
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return 14; }

            @Override
            public int getIconHeight() { return 14; }
        };
    }

    private static JButton createRowActionButton(Icon icon, Color bg, Color hoverBg, Color borderColor, String tooltip) {
        JButton btn = new JButton(icon) {
            private boolean hovered = false;

            {
                setPreferredSize(new Dimension(28, 26));
                setMinimumSize(new Dimension(28, 26));
                setMaximumSize(new Dimension(28, 26));
                setFocusPainted(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setOpaque(false);
                setToolTipText(tooltip);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovered ? hoverBg : bg);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        return btn;
    }

    private static class RowActionCell extends AbstractCellEditor implements TableCellRenderer, TableCellEditor {
        private static final long serialVersionUID = 1L;
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        private final JPanel wrapper = new JPanel(new GridBagLayout());
        private int editingRow = -1;

        RowActionCell(
                JTable table,
                IntConsumer onEdit,
                IntConsumer onDelete,
                String editTooltip,
                String deleteTooltip) {

            JButton btnEdit = createRowActionButton(
                    createEditIcon(PRIMARY_DARK),
                    new Color(239, 246, 255),
                    new Color(219, 234, 254),
                    new Color(147, 197, 253),
                    editTooltip
            );
            JButton btnDelete = createRowActionButton(
                    createDeleteIcon(DANGER),
                    new Color(254, 242, 242),
                    new Color(254, 226, 226),
                    new Color(252, 165, 165),
                    deleteTooltip
            );

            btnEdit.addActionListener(e -> {
                int row = editingRow;
                fireEditingStopped();
                if (row >= 0 && row < table.getRowCount() && onEdit != null) {
                    onEdit.accept(row);
                }
            });
            btnDelete.addActionListener(e -> {
                int row = editingRow;
                fireEditingStopped();
                if (row >= 0 && row < table.getRowCount() && onDelete != null) {
                    onDelete.accept(row);
                }
            });

            panel.setOpaque(false);
            panel.add(btnEdit);
            panel.add(btnDelete);

            wrapper.setOpaque(true);
            wrapper.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, TABLE_GRID_COLOR));
            wrapper.add(panel);
        }

        private void applyRowBackground(boolean isSelected, int row) {
            wrapper.setBackground(isSelected ? PRIMARY_LIGHT : (row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFoc, int r, int c) {
            applyRowBackground(isSel, r);
            return wrapper;
        }

        @Override
        public Component getTableCellEditorComponent(JTable t, Object val, boolean isSel, int r, int c) {
            this.editingRow = r;
            applyRowBackground(true, r);
            return wrapper;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }

    /**
     * Menyalin file gambar kendaraan ke folder "uploads/kendaraan/" dan mengembalikan path relatifnya.
     */
    public static String copyVehicleImage(File sourceFile, String noPlat) throws IOException {
        Path uploadDir = Paths.get("uploads", "kendaraan");
        Files.createDirectories(uploadDir);

        String originalName = sourceFile.getName();
        String ext = "";
        int dotIdx = originalName.lastIndexOf('.');
        if (dotIdx >= 0) {
            ext = originalName.substring(dotIdx).toLowerCase(Locale.ROOT);
        }
        String safePlat = noPlat.trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_");
        String fileName = safePlat + "_" + System.currentTimeMillis() + ext;
        Path destPath = uploadDir.resolve(fileName);
        Files.copy(sourceFile.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);
        return "uploads/kendaraan/" + fileName;
    }

    private static final int MAX_ICON_CACHE_ENTRIES = 64;
    private static final Map<String, ImageIcon> VEHICLE_ICON_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<>(MAX_ICON_CACHE_ENTRIES, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, ImageIcon> eldest) {
                    return size() > MAX_ICON_CACHE_ENTRIES;
                }
            }
    );

    /**
     * Memuat gambar kendaraan dengan downscaling bertahap (anti-aliasing) dan dukungan HiDPI (1x & 2x).
     */
    public static ImageIcon loadVehicleImageIcon(String imagePath, int width, int height) {
        if (imagePath != null && !imagePath.trim().isEmpty()) {
            File file = new File(imagePath);
            if (file.exists() && file.isFile()) {
                String cacheKey = file.getAbsolutePath() + "|" + width + "x" + height + "|" + file.lastModified();
                ImageIcon cached = VEHICLE_ICON_CACHE.get(cacheKey);
                if (cached != null) {
                    return cached;
                }
                try {
                    BufferedImage src = ImageIO.read(file);
                    if (src != null) {
                        BufferedImage img1x = renderRoundedCover(src, width, height, 12f, 1f);
                        BufferedImage img2x = renderRoundedCover(src, width * 2, height * 2, 24f, 2f);
                        ImageIcon icon = new ImageIcon(new BaseMultiResolutionImage(img1x, img2x));
                        VEHICLE_ICON_CACHE.put(cacheKey, icon);
                        return icon;
                    }
                } catch (IOException ignored) {
                }
            }
        }
        return createPlaceholderIcon(width, height);
    }

    private static BufferedImage scaleDownProgressive(BufferedImage src, int targetW, int targetH) {
        int w = src.getWidth();
        int h = src.getHeight();
        if (w <= targetW && h <= targetH) {
            return src;
        }
        BufferedImage current = src;
        while (w / 2 >= targetW && h / 2 >= targetH) {
            int nextW = Math.max(targetW, w / 2);
            int nextH = Math.max(targetH, h / 2);
            BufferedImage step = new BufferedImage(nextW, nextH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = step.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(current, 0, 0, nextW, nextH, null);
            g.dispose();
            current = step;
            w = nextW;
            h = nextH;
        }
        if (w != targetW || h != targetH) {
            BufferedImage finalImg = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = finalImg.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.drawImage(current, 0, 0, targetW, targetH, null);
            g.dispose();
            current = finalImg;
        }
        return current;
    }

    private static BufferedImage renderRoundedCover(BufferedImage src, int width, int height, float radius, float strokeWidth) {
        BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        g2.setClip(new RoundRectangle2D.Float(0, 0, width, height, radius, radius));
        double scale = Math.max((double) width / src.getWidth(), (double) height / src.getHeight());
        int drawW = Math.max(width, (int) Math.round(src.getWidth() * scale));
        int drawH = Math.max(height, (int) Math.round(src.getHeight() * scale));
        BufferedImage scaled = scaleDownProgressive(src, drawW, drawH);
        int x = (width - drawW) / 2;
        int y = (height - drawH) / 2;
        g2.drawImage(scaled, x, y, null);

        g2.setClip(null);
        g2.setColor(BORDER_COLOR);
        g2.setStroke(new BasicStroke(strokeWidth));
        float inset = strokeWidth / 2f;
        g2.draw(new RoundRectangle2D.Float(
                inset,
                inset,
                Math.max(0, width - strokeWidth),
                Math.max(0, height - strokeWidth),
                radius,
                radius
        ));
        g2.dispose();
        return out;
    }

    public static ImageIcon createPlaceholderIcon(int width, int height) {
        BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(new Color(239, 246, 255));
        g2.fillRoundRect(0, 0, width - 1, height - 1, 12, 12);
        g2.setColor(new Color(191, 219, 254));
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, width - 1, height - 1, 12, 12);

        g2.setColor(new Color(100, 116, 139));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, width < 90 ? 10 : 12));
        String label = width < 90 ? "No Foto" : "Belum Ada Foto";
        FontMetrics fm = g2.getFontMetrics();
        int tx = (width - fm.stringWidth(label)) / 2;
        int ty = (height - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(label, tx, ty);
        g2.dispose();
        return new ImageIcon(out);
    }
}