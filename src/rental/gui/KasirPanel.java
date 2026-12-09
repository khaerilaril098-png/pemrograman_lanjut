package rental.gui;

import rental.model.Kendaraan;
import rental.model.Pelanggan;
import rental.model.PromoDiskon;
import rental.model.TransaksiRental;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class KasirPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient RentalManager manager;

    // Filter katalog
    private final JTextField txtSearch;
    private final JComboBox<String> cbFilterJenis;
    private final JCheckBox chkHanyaTersedia;
    private final JLabel lblTersediaBadge = AppTheme.createPillLabel("0 Unit Tersedia", new Color(209, 250, 229), new Color(6, 95, 70));
    private final JPanel catalogGrid = new JPanel(new GridLayout(0, 2, 12, 12));
    private int currentCatalogCols = 2;
    private boolean filterSingleRow = false;

    // Checkout / Kasir state
    private transient Kendaraan selectedKendaraan;
    private final JLabel lblNextTrxId = AppTheme.createPillLabel("TRX-01", AppTheme.PRIMARY_LIGHT, AppTheme.PRIMARY);
    private final JLabel lblSelectedPhoto = new JLabel();
    private final JLabel lblSelectedMerk = new JLabel("Belum ada unit dipilih");
    private final JLabel lblSelectedDetail = new JLabel("Pilih unit tersedia dari katalog");
    private final JLabel lblSelectedTarif = new JLabel("-");

    private final JRadioButton rbTerdaftar = new JRadioButton("Pelanggan Terdaftar", true);
    private final JRadioButton rbBaru = new JRadioButton("Pelanggan Baru");
    private final CardLayout customerCardLayout = new CardLayout() {
        @Override
        public Dimension preferredLayoutSize(Container parent) {
            Dimension d = visibleCardSize(parent, true);
            return d != null ? d : super.preferredLayoutSize(parent);
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            Dimension d = visibleCardSize(parent, false);
            return d != null ? d : super.minimumLayoutSize(parent);
        }

        private Dimension visibleCardSize(Container parent, boolean preferred) {
            for (Component comp : parent.getComponents()) {
                if (comp.isVisible()) {
                    Insets insets = parent.getInsets();
                    Dimension d = preferred ? comp.getPreferredSize() : comp.getMinimumSize();
                    return new Dimension(d.width + insets.left + insets.right, d.height + insets.top + insets.bottom);
                }
            }
            return null;
        }
    };
    private final JPanel customerCardContainer = new JPanel(customerCardLayout);
    private final JComboBox<String> cbPelanggan = new JComboBox<>();
    private final JTextField txtNamaBaru = AppTheme.createStyledTextField(14);
    private final JTextField txtNikBaru = AppTheme.createStyledTextField(14);
    private final JTextField txtHpBaru = AppTheme.createStyledTextField(14);
    private final JTextField txtAlamatBaru = AppTheme.createStyledTextField(14);
    private final JLabel lblAutoPlgId = new JLabel("ID Pelanggan: PLG-01");

    private final JTextField txtDurasi = AppTheme.createStyledTextField(4);
    private final JLabel lblTglKembali = new JLabel("-");
    private final JComboBox<String> cbPromo = new JComboBox<>();
    private final JLabel lblDiskonInfo = new JLabel("Tanpa diskon");
    private final JLabel lblTotalBayar = new JLabel("Rp 0");
    private final JTextField txtUangBayar = AppTheme.createStyledTextField(10);
    private final JLabel lblKembalian = new JLabel("Kembalian: -");
    private boolean updatingPromoCombo = false;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));

    public KasirPanel(RentalManager manager, Runnable onOpenTransaksi) {
        this.manager = manager;
        setLayout(new BorderLayout(16, 14));
        setBackground(AppTheme.BG_LIGHT);
        setBorder(new EmptyBorder(18, 20, 20, 20));

        // ================= KIRI: KATALOG KENDARAAN =================
        JPanel leftPane = new JPanel(new BorderLayout(0, 12));
        leftPane.setBackground(AppTheme.BG_LIGHT);

        // Header + Badge Unit Tersedia
        JPanel headerRow = new JPanel(new BorderLayout(8, 0));
        headerRow.setBackground(AppTheme.BG_LIGHT);

        JLabel title = new JLabel("Katalog Unit");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY_DARK);
        headerRow.add(title, BorderLayout.WEST);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        headerRight.setOpaque(false);
        headerRight.add(lblTersediaBadge);
        if (onOpenTransaksi != null) {
            JButton btnLihatTrx = AppTheme.createOutlineButton("Transaksi", AppTheme.PRIMARY, AppTheme.PRIMARY);
            btnLihatTrx.setBorder(new EmptyBorder(6, 10, 6, 10));
            btnLihatTrx.addActionListener(e -> onOpenTransaksi.run());
            headerRight.add(btnLihatTrx);
        }
        headerRow.add(headerRight, BorderLayout.EAST);

        // Filter Card (responsif: 1 baris di layar lebar, 2 baris sejajar di layar sempit)
        JPanel filterCard = AppTheme.createCardPanel(new Insets(12, 16, 12, 16));
        filterCard.setLayout(new GridBagLayout());

        JLabel lblCari = AppTheme.createFormLabel("Cari:");
        JLabel lblJenis = AppTheme.createFormLabel("Jenis:");

        txtSearch = AppTheme.createStyledTextField(12);
        txtSearch.setMinimumSize(new Dimension(120, 34));
        txtSearch.setToolTipText("Cari berdasarkan merk atau nomor plat");
        AppTheme.onTextChange(txtSearch, this::renderCatalogGrid);

        cbFilterJenis = AppTheme.createStyledComboBox(new String[]{"Semua Jenis", "Mobil", "Motor"});
        cbFilterJenis.setPreferredSize(new Dimension(138, 34));
        cbFilterJenis.setMinimumSize(new Dimension(134, 34));
        cbFilterJenis.addActionListener(e -> renderCatalogGrid());

        chkHanyaTersedia = new JCheckBox("Tersedia");
        chkHanyaTersedia.setOpaque(false);
        chkHanyaTersedia.setFont(AppTheme.FONT_BOLD);
        chkHanyaTersedia.setForeground(AppTheme.TEXT_PRIMARY);
        chkHanyaTersedia.setFocusPainted(false);
        chkHanyaTersedia.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chkHanyaTersedia.setToolTipText("Tampilkan hanya unit yang tersedia");
        chkHanyaTersedia.addActionListener(e -> renderCatalogGrid());

        JButton btnResetFilter = AppTheme.createResetButton(() -> {
            txtSearch.setText("");
            cbFilterJenis.setSelectedIndex(0);
            chkHanyaTersedia.setSelected(false);
            renderCatalogGrid();
        });

        applyFilterLayout(filterCard, lblCari, lblJenis, btnResetFilter, false);
        filterCard.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = filterCard.getWidth();
                if (w <= 0) return;
                boolean wantSingle = w >= 560;
                if (wantSingle != filterSingleRow) {
                    filterSingleRow = wantSingle;
                    applyFilterLayout(filterCard, lblCari, lblJenis, btnResetFilter, wantSingle);
                }
            }
        });

        JPanel leftTop = new JPanel(new BorderLayout(0, 10));
        leftTop.setBackground(AppTheme.BG_LIGHT);
        leftTop.add(headerRow, BorderLayout.NORTH);
        leftTop.add(filterCard, BorderLayout.SOUTH);
        leftPane.add(leftTop, BorderLayout.NORTH);

        // Grid Katalog di dalam JScrollPane (tracks viewport width -> tanpa horizontal scroll)
        catalogGrid.setBackground(AppTheme.BG_LIGHT);
        ScrollablePanel gridAnchor = new ScrollablePanel(new BorderLayout());
        gridAnchor.setBackground(AppTheme.BG_LIGHT);
        gridAnchor.setBorder(new EmptyBorder(2, 2, 12, 6));
        gridAnchor.add(catalogGrid, BorderLayout.NORTH);

        JScrollPane catalogScroll = new JScrollPane(gridAnchor);
        catalogScroll.setBorder(BorderFactory.createEmptyBorder());
        catalogScroll.getViewport().setBackground(AppTheme.BG_LIGHT);
        catalogScroll.getVerticalScrollBar().setUnitIncrement(18);
        catalogScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        catalogScroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int availWidth = catalogScroll.getViewport().getWidth() - 8;
                if (availWidth <= 0) {
                    return;
                }
                int nextCols = Math.max(1, Math.min(4, (availWidth + 12) / 235));
                if (nextCols != currentCatalogCols) {
                    currentCatalogCols = nextCols;
                    renderCatalogGrid();
                }
            }
        });
        leftPane.add(catalogScroll, BorderLayout.CENTER);

        add(leftPane, BorderLayout.CENTER);

        // ================= KANAN: PANEL CHECKOUT KASIR =================
        JPanel rightWrapper = createCheckoutPanel();
        JScrollPane rightScroll = new JScrollPane(rightWrapper);
        rightScroll.setBorder(BorderFactory.createEmptyBorder());
        rightScroll.getViewport().setBackground(Color.WHITE);
        rightScroll.getVerticalScrollBar().setUnitIncrement(16);
        rightScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        AppTheme.RoundedPanel rightCard = new AppTheme.RoundedPanel(new BorderLayout(), 16, Color.WHITE, AppTheme.BORDER_COLOR);
        rightCard.setBorder(new EmptyBorder(4, 4, 4, 4));
        rightCard.setPreferredSize(new Dimension(356, 0));
        rightCard.add(rightScroll, BorderLayout.CENTER);
        add(rightCard, BorderLayout.EAST);

        refreshData();
    }

    private JPanel createCheckoutPanel() {
        ScrollablePanel panel = new ScrollablePanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(16, 18, 18, 18));

        // 1. Header Ringkasan + ID Transaksi
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(Color.WHITE);
        hdr.setAlignmentX(Component.LEFT_ALIGNMENT);
        hdr.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        JLabel lblCheckoutTitle = new JLabel("Ringkasan Sewa");
        lblCheckoutTitle.setFont(AppTheme.FONT_SUBTITLE);
        lblCheckoutTitle.setForeground(AppTheme.PRIMARY_DARK);

        hdr.add(lblCheckoutTitle, BorderLayout.WEST);
        hdr.add(lblNextTrxId, BorderLayout.EAST);
        panel.add(hdr);
        panel.add(Box.createVerticalStrut(12));

        // 2. Unit Terpilih Box
        JLabel lblUnitHeading = AppTheme.createFormLabel("Unit Terpilih");
        lblUnitHeading.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblUnitHeading);
        panel.add(Box.createVerticalStrut(6));

        AppTheme.RoundedPanel unitBox = new AppTheme.RoundedPanel(new BorderLayout(12, 0), 14, new Color(248, 250, 252), AppTheme.BORDER_COLOR);
        unitBox.setBorder(new EmptyBorder(10, 12, 10, 12));
        unitBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        unitBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));

        lblSelectedPhoto.setPreferredSize(new Dimension(84, 56));
        lblSelectedPhoto.setHorizontalAlignment(SwingConstants.CENTER);
        lblSelectedPhoto.setIcon(AppTheme.createPlaceholderIcon(84, 56));

        JPanel unitInfo = new JPanel();
        unitInfo.setLayout(new BoxLayout(unitInfo, BoxLayout.Y_AXIS));
        unitInfo.setOpaque(false);

        lblSelectedMerk.setFont(AppTheme.FONT_BOLD);
        lblSelectedMerk.setForeground(AppTheme.TEXT_PRIMARY);
        lblSelectedDetail.setFont(AppTheme.FONT_SMALL);
        lblSelectedDetail.setForeground(AppTheme.TEXT_MUTED);
        lblSelectedTarif.setFont(AppTheme.FONT_SMALL_BOLD);
        lblSelectedTarif.setForeground(AppTheme.PRIMARY);

        unitInfo.add(lblSelectedMerk);
        unitInfo.add(Box.createVerticalStrut(3));
        unitInfo.add(lblSelectedDetail);
        unitInfo.add(Box.createVerticalStrut(3));
        unitInfo.add(lblSelectedTarif);

        unitBox.add(lblSelectedPhoto, BorderLayout.WEST);
        unitBox.add(unitInfo, BorderLayout.CENTER);
        panel.add(unitBox);
        panel.add(Box.createVerticalStrut(14));

        // 3. Data Penyewa (Terdaftar vs Baru)
        JLabel lblPenyewa = AppTheme.createFormLabel("Data Penyewa");
        lblPenyewa.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblPenyewa);
        panel.add(Box.createVerticalStrut(6));

        JPanel radioRow = new JPanel();
        radioRow.setLayout(new BoxLayout(radioRow, BoxLayout.X_AXIS));
        radioRow.setBackground(Color.WHITE);
        radioRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        radioRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        ButtonGroup bgCustomer = new ButtonGroup();
        bgCustomer.add(rbTerdaftar);
        bgCustomer.add(rbBaru);
        styleRadioButton(rbTerdaftar);
        styleRadioButton(rbBaru);
        rbTerdaftar.addActionListener(e -> switchCustomerCard("TERDAFTAR"));
        rbBaru.addActionListener(e -> switchCustomerCard("BARU"));

        radioRow.add(rbTerdaftar);
        radioRow.add(Box.createHorizontalStrut(14));
        radioRow.add(rbBaru);
        radioRow.add(Box.createHorizontalGlue());
        panel.add(radioRow);
        panel.add(Box.createVerticalStrut(8));

        // Card 1: Pelanggan Terdaftar
        JPanel pTerdaftar = new JPanel(new BorderLayout());
        pTerdaftar.setBackground(Color.WHITE);
        AppTheme.styleComboBox(cbPelanggan);
        cbPelanggan.setPreferredSize(new Dimension(240, 36));
        pTerdaftar.add(cbPelanggan, BorderLayout.NORTH);

        // Card 2: Pelanggan Baru
        AppTheme.RoundedPanel pBaru = new AppTheme.RoundedPanel(14, new Color(248, 250, 252), AppTheme.BORDER_COLOR);
        pBaru.setLayout(new BoxLayout(pBaru, BoxLayout.Y_AXIS));
        pBaru.setBorder(new EmptyBorder(12, 12, 12, 12));

        lblAutoPlgId.setFont(AppTheme.FONT_SMALL_BOLD);
        lblAutoPlgId.setForeground(AppTheme.PRIMARY_DARK);
        lblAutoPlgId.setAlignmentX(Component.LEFT_ALIGNMENT);

        pBaru.add(lblAutoPlgId);
        addNewCustomerField(pBaru, "Nama Lengkap:", txtNamaBaru);
        addNewCustomerField(pBaru, "NIK / No. KTP:", txtNikBaru);
        addNewCustomerField(pBaru, "No. Handphone / WA:", txtHpBaru);
        addNewCustomerField(pBaru, "Alamat / Domisili:", txtAlamatBaru);

        customerCardContainer.setBackground(Color.WHITE);
        customerCardContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        customerCardContainer.add(pTerdaftar, "TERDAFTAR");
        customerCardContainer.add(pBaru, "BARU");
        customerCardContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));
        panel.add(customerCardContainer);
        panel.add(Box.createVerticalStrut(14));

        // 4. Durasi Sewa
        JLabel lblDurasiTitle = AppTheme.createFormLabel("Durasi Sewa");
        lblDurasiTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblDurasiTitle);
        panel.add(Box.createVerticalStrut(6));

        JPanel durasiRow = new JPanel();
        durasiRow.setLayout(new BoxLayout(durasiRow, BoxLayout.X_AXIS));
        durasiRow.setBackground(Color.WHITE);
        durasiRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        durasiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JButton btnMinus = createStepperButton("-");
        JButton btnPlus = createStepperButton("+");
        txtDurasi.setText("1");
        txtDurasi.setHorizontalAlignment(SwingConstants.CENTER);
        Dimension durasiFieldDim = new Dimension(48, 34);
        txtDurasi.setPreferredSize(durasiFieldDim);
        txtDurasi.setMinimumSize(durasiFieldDim);
        txtDurasi.setMaximumSize(durasiFieldDim);

        btnMinus.addActionListener(e -> adjustDurasi(-1));
        btnPlus.addActionListener(e -> adjustDurasi(1));
        AppTheme.onTextChange(txtDurasi, this::updateSummary);

        durasiRow.add(btnMinus);
        durasiRow.add(Box.createHorizontalStrut(4));
        durasiRow.add(txtDurasi);
        durasiRow.add(Box.createHorizontalStrut(4));
        durasiRow.add(btnPlus);
        durasiRow.add(Box.createHorizontalStrut(10));
        durasiRow.add(createPresetButton("1 Hr", 1));
        durasiRow.add(Box.createHorizontalStrut(4));
        durasiRow.add(createPresetButton("3 Hr", 3));
        durasiRow.add(Box.createHorizontalStrut(4));
        durasiRow.add(createPresetButton("7 Hr", 7));
        durasiRow.add(Box.createHorizontalGlue());
        panel.add(durasiRow);
        panel.add(Box.createVerticalStrut(6));

        lblTglKembali.setFont(AppTheme.FONT_SMALL);
        lblTglKembali.setForeground(AppTheme.TEXT_MUTED);
        lblTglKembali.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblTglKembali);
        panel.add(Box.createVerticalStrut(12));

        // 4b. Promo / Diskon Berjangka Waktu
        JLabel lblPromoTitle = AppTheme.createFormLabel("Promo / Diskon");
        lblPromoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblPromoTitle);
        panel.add(Box.createVerticalStrut(6));

        AppTheme.styleComboBox(cbPromo);
        cbPromo.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbPromo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cbPromo.setPreferredSize(new Dimension(240, 36));
        cbPromo.addActionListener(e -> {
            if (!updatingPromoCombo) {
                updateSummary(false);
            }
        });
        panel.add(cbPromo);
        panel.add(Box.createVerticalStrut(14));

        // 5. Ringkasan Biaya & Pembayaran
        AppTheme.RoundedPanel totalBox = new AppTheme.RoundedPanel(14, AppTheme.PRIMARY_LIGHT, new Color(144, 202, 249));
        totalBox.setLayout(new BoxLayout(totalBox, BoxLayout.Y_AXIS));
        totalBox.setBorder(new EmptyBorder(12, 14, 12, 14));
        totalBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        totalBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 202));

        JLabel lblTotCap = new JLabel("TOTAL BIAYA SEWA");
        lblTotCap.setFont(AppTheme.FONT_SMALL_BOLD);
        lblTotCap.setForeground(AppTheme.PRIMARY_DARK);
        lblTotCap.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblDiskonInfo.setFont(AppTheme.FONT_SMALL_BOLD);
        lblDiskonInfo.setForeground(AppTheme.SUCCESS);
        lblDiskonInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblTotalBayar.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotalBayar.setForeground(AppTheme.PRIMARY_DARK);
        lblTotalBayar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel payRow = new JPanel(new BorderLayout(8, 0));
        payRow.setOpaque(false);
        payRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        payRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        JLabel lblBayarCap = new JLabel("Uang Bayar (Rp):");
        lblBayarCap.setFont(AppTheme.FONT_SMALL_BOLD);
        lblBayarCap.setForeground(AppTheme.TEXT_PRIMARY);
        AppTheme.onTextChange(txtUangBayar, this::updateKembalian);

        payRow.add(lblBayarCap, BorderLayout.WEST);
        payRow.add(txtUangBayar, BorderLayout.CENTER);

        lblKembalian.setFont(AppTheme.FONT_SMALL_BOLD);
        lblKembalian.setForeground(AppTheme.TEXT_MUTED);
        lblKembalian.setAlignmentX(Component.LEFT_ALIGNMENT);

        totalBox.add(lblTotCap);
        totalBox.add(Box.createVerticalStrut(2));
        totalBox.add(lblTotalBayar);
        totalBox.add(Box.createVerticalStrut(3));
        totalBox.add(lblDiskonInfo);
        totalBox.add(Box.createVerticalStrut(10));
        totalBox.add(payRow);
        totalBox.add(Box.createVerticalStrut(6));
        totalBox.add(lblKembalian);
        panel.add(totalBox);
        panel.add(Box.createVerticalStrut(16));

        // 6. Tombol Aksi
        JButton btnProses = AppTheme.createButton("Proses Sewa & Cetak Struk", AppTheme.SUCCESS, Color.WHITE);
        btnProses.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnProses.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnProses.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnProses.setPreferredSize(new Dimension(260, 42));
        btnProses.addActionListener(e -> prosesCheckout());

        JButton btnReset = AppTheme.createOutlineButton("Reset Pilihan", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        btnReset.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnReset.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnReset.setPreferredSize(new Dimension(260, 36));
        btnReset.addActionListener(e -> resetCheckoutForm());

        panel.add(btnProses);
        panel.add(Box.createVerticalStrut(8));
        panel.add(btnReset);

        return panel;
    }

    public final void refreshData() {
        // Pastikan kendaraan terpilih masih tersedia
        if (selectedKendaraan != null && !selectedKendaraan.isTersedia()) {
            selectedKendaraan = null;
        }

        lblNextTrxId.setText(manager.generateNextTransaksiId());
        lblAutoPlgId.setText("ID Pelanggan: " + manager.generateNextPelangganId());

        // Refresh dropdown pelanggan
        Object prevSelected = cbPelanggan.getSelectedItem();
        cbPelanggan.removeAllItems();
        for (Pelanggan p : manager.getDaftarPelanggan()) {
            cbPelanggan.addItem(p.getIdPelanggan() + " - " + p.getNama());
        }
        if (prevSelected != null) {
            cbPelanggan.setSelectedItem(prevSelected);
        }

        renderCatalogGrid();
        updateSelectedUnitBox();
        updateSummary();
    }

    private void renderCatalogGrid() {
        catalogGrid.removeAll();

        String search = txtSearch.getText().trim().toLowerCase(Locale.ROOT);
        String jenisFilter = (String) cbFilterJenis.getSelectedItem();
        boolean onlyAvail = chkHanyaTersedia.isSelected();

        List<Kendaraan> all = manager.getDaftarKendaraan();
        int availableCount = 0;
        List<Kendaraan> filtered = new ArrayList<>();

        for (Kendaraan k : all) {
            if (k.isTersedia()) availableCount++;

            boolean matchSearch = search.isEmpty()
                    || k.getNoPlat().toLowerCase(Locale.ROOT).contains(search)
                    || k.getMerk().toLowerCase(Locale.ROOT).contains(search);
            boolean matchJenis = "Semua Jenis".equals(jenisFilter)
                    || k.getJenis().equalsIgnoreCase(jenisFilter);
            boolean matchAvail = !onlyAvail || k.isTersedia();

            if (matchSearch && matchJenis && matchAvail) {
                filtered.add(k);
            }
        }

        // Urutkan unit Tersedia terlebih dahulu
        filtered.sort((a, b) -> Boolean.compare(b.isTersedia(), a.isTersedia()));
        lblTersediaBadge.setText(availableCount + " / " + all.size() + " Tersedia");

        if (filtered.isEmpty()) {
            catalogGrid.setLayout(new BorderLayout());
            JLabel empty = new JLabel("Tidak ada kendaraan yang sesuai filter.", SwingConstants.CENTER);
            empty.setFont(AppTheme.FONT_BODY);
            empty.setForeground(AppTheme.TEXT_MUTED);
            empty.setBorder(new EmptyBorder(40, 20, 40, 20));
            catalogGrid.add(empty, BorderLayout.CENTER);
        } else {
            catalogGrid.setLayout(new GridLayout(0, currentCatalogCols, 12, 12));
            for (Kendaraan k : filtered) {
                catalogGrid.add(createVehicleCard(k));
            }
        }

        catalogGrid.revalidate();
        catalogGrid.repaint();
    }

    private JPanel createVehicleCard(Kendaraan k) {
        boolean isAvail = k.isTersedia();
        boolean isSelected = selectedKendaraan != null
                && selectedKendaraan.getNoPlat().equals(k.getNoPlat());

        AppTheme.RoundedPanel card = new AppTheme.RoundedPanel(
                new BorderLayout(0, 8),
                14,
                isSelected ? new Color(239, 246, 255) : Color.WHITE,
                isSelected ? AppTheme.PRIMARY : AppTheme.BORDER_COLOR
        );
        card.setBorderThickness(isSelected ? 2 : 1);
        card.setBorder(new EmptyBorder(10, 12, 12, 12));

        // 1. Foto Kendaraan
        JLabel lblImg = new JLabel(AppTheme.loadVehicleImageIcon(k.getGambarPath(), 200, 112));
        lblImg.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(lblImg, BorderLayout.NORTH);

        // 2. Info Tengah
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JPanel badgeRow = new JPanel(new BorderLayout(6, 0));
        badgeRow.setOpaque(false);
        badgeRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblJenis = AppTheme.createPillLabel(k.getJenis().toUpperCase(Locale.ROOT), AppTheme.PRIMARY_LIGHT, AppTheme.PRIMARY_DARK);
        lblJenis.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblJenis.setBorder(new EmptyBorder(2, 8, 2, 8));

        JLabel lblStatus = AppTheme.createPillLabel(
                k.getStatusText(),
                isAvail ? new Color(209, 250, 229) : new Color(254, 243, 199),
                isAvail ? new Color(6, 95, 70) : new Color(146, 64, 14)
        );
        lblStatus.setBorder(new EmptyBorder(2, 8, 2, 8));

        badgeRow.add(lblJenis, BorderLayout.WEST);
        badgeRow.add(lblStatus, BorderLayout.EAST);

        JLabel lblMerk = new JLabel(k.getMerk());
        lblMerk.setFont(AppTheme.FONT_SUBTITLE);
        lblMerk.setForeground(AppTheme.TEXT_PRIMARY);
        lblMerk.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSpec = new JLabel(k.getNoPlat() + " • " + k.getDetailKhusus());
        lblSpec.setFont(AppTheme.FONT_SMALL);
        lblSpec.setForeground(AppTheme.TEXT_MUTED);
        lblSpec.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(badgeRow);
        info.add(Box.createVerticalStrut(6));
        info.add(lblMerk);
        info.add(Box.createVerticalStrut(2));
        info.add(lblSpec);
        card.add(info, BorderLayout.CENTER);

        // 3. Footer Harga + Tombol Pilih
        JPanel bottom = new JPanel(new BorderLayout(6, 0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
                new EmptyBorder(8, 0, 0, 0)
        ));

        JLabel lblHarga = new JLabel(AppTheme.formatRupiah(k.getTarifPerHari()) + "/hr");
        lblHarga.setFont(AppTheme.FONT_BOLD);
        lblHarga.setForeground(AppTheme.PRIMARY_DARK);

        JButton btnPilih;
        if (!isAvail) {
            btnPilih = AppTheme.createOutlineButton("Digunakan", AppTheme.BORDER_COLOR, AppTheme.TEXT_MUTED);
            btnPilih.setEnabled(false);
            btnPilih.setCursor(Cursor.getDefaultCursor());
        } else if (isSelected) {
            btnPilih = AppTheme.createButton("Terpilih", AppTheme.SUCCESS, Color.WHITE);
        } else {
            btnPilih = AppTheme.createButton("Pilih", AppTheme.PRIMARY, Color.WHITE);
        }
        btnPilih.setBorder(new EmptyBorder(6, 12, 6, 12));

        if (isAvail) {
            btnPilih.addActionListener(e -> selectKendaraan(k));
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selectKendaraan(k);
                }
            });
        }

        bottom.add(lblHarga, BorderLayout.WEST);
        bottom.add(btnPilih, BorderLayout.EAST);
        card.add(bottom, BorderLayout.SOUTH);

        return card;
    }

    private void selectKendaraan(Kendaraan k) {
        this.selectedKendaraan = k;
        renderCatalogGrid();
        updateSelectedUnitBox();
        updateSummary();
    }

    private void updateSelectedUnitBox() {
        if (selectedKendaraan == null) {
            lblSelectedPhoto.setIcon(AppTheme.createPlaceholderIcon(84, 56));
            lblSelectedMerk.setText("Belum ada unit dipilih");
            lblSelectedDetail.setText("Pilih unit tersedia dari katalog");
            lblSelectedTarif.setText("-");
        } else {
            lblSelectedPhoto.setIcon(AppTheme.loadVehicleImageIcon(selectedKendaraan.getGambarPath(), 84, 56));
            lblSelectedMerk.setText(selectedKendaraan.getMerk());
            lblSelectedDetail.setText(selectedKendaraan.getNoPlat() + " • " + selectedKendaraan.getJenis());
            lblSelectedTarif.setText(AppTheme.formatRupiah(selectedKendaraan.getTarifPerHari()) + " / hari");
        }
    }

    private void adjustDurasi(int delta) {
        int current = parsePositiveInt(txtDurasi.getText(), 1);
        int next = Math.max(1, current + delta);
        txtDurasi.setText(String.valueOf(next));
    }

    private void refreshPromoCombo(int durasi) {
        updatingPromoCombo = true;
        try {
            Object prev = cbPromo.getSelectedItem();
            String prevKey = prev != null ? prev.toString() : null;
            cbPromo.removeAllItems();
            cbPromo.addItem("Otomatis (Promo Terbaik)");
            for (PromoDiskon p : manager.getPromoBerlaku(LocalDate.now(), Math.max(1, durasi))) {
                cbPromo.addItem(p.getKodePromo() + " - " + p.getNamaPromo() + " (" + p.getDiskonPersen() + "%)");
            }
            cbPromo.addItem("Tanpa Diskon");
            if (prevKey != null) {
                for (int i = 0; i < cbPromo.getItemCount(); i++) {
                    if (cbPromo.getItemAt(i).equals(prevKey)) {
                        cbPromo.setSelectedIndex(i);
                        return;
                    }
                }
            }
            cbPromo.setSelectedIndex(0);
        } finally {
            updatingPromoCombo = false;
        }
    }

    private String getSelectedPromoOption() {
        Object sel = cbPromo.getSelectedItem();
        if (sel == null) return "AUTO";
        String text = sel.toString();
        if (text.startsWith("Otomatis")) return "AUTO";
        if (text.equals("Tanpa Diskon")) return "NONE";
        return text.split(" - ")[0].trim();
    }

    private void updateSummary() {
        updateSummary(true);
    }

    private void updateSummary(boolean reloadPromoCombo) {
        int durasi = parsePositiveInt(txtDurasi.getText(), 0);
        if (durasi > 0) {
            LocalDate kembali = LocalDate.now().plusDays(durasi);
            lblTglKembali.setText("Rencana Kembali: " + kembali.format(DATE_FMT));
        } else {
            lblTglKembali.setText("Masukkan durasi minimal 1 hari");
        }

        if (reloadPromoCombo) {
            refreshPromoCombo(durasi);
        }

        long kotor = (selectedKendaraan != null && durasi > 0)
                ? selectedKendaraan.getTarifPerHari() * durasi
                : 0L;
        PromoDiskon promo = manager.resolvePromo(getSelectedPromoOption(), LocalDate.now(), durasi);
        long total = manager.hitungEstimasiNeto(selectedKendaraan, durasi, promo);
        long potongan = Math.max(0L, kotor - total);

        if (potongan > 0 && promo != null) {
            lblDiskonInfo.setText("Subtotal " + AppTheme.formatRupiah(kotor)
                    + " | Hemat " + promo.getDiskonPersen() + "% (-" + AppTheme.formatRupiah(potongan) + ")");
            lblDiskonInfo.setForeground(AppTheme.SUCCESS);
        } else if (promo != null) {
            lblDiskonInfo.setText("Promo aktif: " + promo.getKodePromo() + " (" + promo.getDiskonPersen() + "%)");
            lblDiskonInfo.setForeground(AppTheme.PRIMARY);
        } else {
            lblDiskonInfo.setText("Tanpa potongan promo");
            lblDiskonInfo.setForeground(AppTheme.TEXT_MUTED);
        }

        lblTotalBayar.setText(AppTheme.formatRupiah(total));
        updateKembalian(total);
    }

    private void updateKembalian() {
        int durasi = parsePositiveInt(txtDurasi.getText(), 0);
        PromoDiskon promo = manager.resolvePromo(getSelectedPromoOption(), LocalDate.now(), durasi);
        long total = manager.hitungEstimasiNeto(selectedKendaraan, durasi, promo);
        updateKembalian(total);
    }

    private void updateKembalian(long total) {
        String raw = txtUangBayar.getText().trim().replaceAll("[.,\\s]", "");
        if (raw.isEmpty() || total == 0) {
            lblKembalian.setText("Kembalian: -");
            lblKembalian.setForeground(AppTheme.TEXT_MUTED);
            return;
        }
        try {
            long bayar = Long.parseLong(raw);
            long selisih = bayar - total;
            if (selisih >= 0) {
                lblKembalian.setText("Kembalian: " + AppTheme.formatRupiah(selisih));
                lblKembalian.setForeground(AppTheme.SUCCESS);
            } else {
                lblKembalian.setText("Kurang: " + AppTheme.formatRupiah(Math.abs(selisih)));
                lblKembalian.setForeground(AppTheme.DANGER);
            }
        } catch (NumberFormatException e) {
            lblKembalian.setText("Nominal bayar tidak valid");
            lblKembalian.setForeground(AppTheme.DANGER);
        }
    }

    private void prosesCheckout() {
        if (selectedKendaraan == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih kendaraan yang tersedia dari katalog terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int durasi = parsePositiveInt(txtDurasi.getText(), 0);
        if (durasi <= 0) {
            JOptionPane.showMessageDialog(this, "Durasi sewa harus berupa angka minimal 1 hari.", "Kesalahan Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String promoOption = getSelectedPromoOption();
        PromoDiskon promo = manager.resolvePromo(promoOption, LocalDate.now(), durasi);
        long total = manager.hitungEstimasiNeto(selectedKendaraan, durasi, promo);
        String rawBayar = txtUangBayar.getText().trim().replaceAll("[.,\\s]", "");
        if (!rawBayar.isEmpty()) {
            try {
                long bayar = Long.parseLong(rawBayar);
                if (bayar < total) {
                    JOptionPane.showMessageDialog(this, "Uang pembayaran masih kurang dari total biaya sewa (" + AppTheme.formatRupiah(total) + ").", "Pembayaran Kurang", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Nominal uang bayar harus berupa angka valid.", "Kesalahan Input", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        try {
            String idPelanggan;
            if (rbBaru.isSelected()) {
                String nama = txtNamaBaru.getText().trim();
                String nik = txtNikBaru.getText().trim();
                String hp = txtHpBaru.getText().trim();
                String alamat = txtAlamatBaru.getText().trim();
                idPelanggan = manager.generateNextPelangganId();
                manager.tambahPelanggan(new Pelanggan(idPelanggan, nama, hp, nik, alamat));
            } else {
                if (cbPelanggan.getSelectedItem() == null) {
                    JOptionPane.showMessageDialog(this, "Belum ada pelanggan terdaftar. Gunakan opsi Pelanggan Baru.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                idPelanggan = ((String) cbPelanggan.getSelectedItem()).split(" - ")[0].trim();
            }

            String idTrx = manager.generateNextTransaksiId();
            TransaksiRental trx = manager.buatTransaksi(idTrx, idPelanggan, selectedKendaraan.getNoPlat(), durasi, promoOption);

            resetCheckoutForm();
            refreshData();
            TransaksiPanel.showStrukDialog(this, trx);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Memproses Sewa", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetCheckoutForm() {
        selectedKendaraan = null;
        txtDurasi.setText("1");
        txtUangBayar.setText("");
        txtNamaBaru.setText("");
        txtNikBaru.setText("");
        txtHpBaru.setText("");
        txtAlamatBaru.setText("");
        rbTerdaftar.setSelected(true);
        switchCustomerCard("TERDAFTAR");
        refreshPromoCombo(1);
        updateSelectedUnitBox();
        updateSummary();
        renderCatalogGrid();
    }

    private void addNewCustomerField(JPanel container, String labelText, JTextField field) {
        container.add(Box.createVerticalStrut(8));
        JLabel lbl = AppTheme.createFormLabel(labelText);
        lbl.setFont(AppTheme.FONT_SMALL_BOLD);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMinimumSize(new Dimension(120, 34));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.add(lbl);
        container.add(Box.createVerticalStrut(4));
        container.add(field);
    }

    private void switchCustomerCard(String cardName) {
        customerCardLayout.show(customerCardContainer, cardName);
        customerCardContainer.revalidate();
        customerCardContainer.repaint();
    }

    private int parsePositiveInt(String text, int fallback) {
        try {
            int v = Integer.parseInt(text.trim());
            return v > 0 ? v : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private void styleRadioButton(JRadioButton rb) {
        rb.setBackground(Color.WHITE);
        rb.setFont(AppTheme.FONT_SMALL_BOLD);
        rb.setForeground(AppTheme.TEXT_PRIMARY);
        rb.setFocusPainted(false);
    }

    private JButton createStepperButton(String label) {
        JButton btn = AppTheme.createOutlineButton(label, AppTheme.BORDER_COLOR, AppTheme.PRIMARY_DARK);
        btn.setBorder(new EmptyBorder(4, 10, 4, 10));
        Dimension dim = new Dimension(34, 34);
        btn.setPreferredSize(dim);
        btn.setMinimumSize(dim);
        btn.setMaximumSize(dim);
        return btn;
    }

    private JButton createPresetButton(String label, int days) {
        JButton btn = AppTheme.createOutlineButton(label, AppTheme.PRIMARY_LIGHT, AppTheme.PRIMARY_DARK);
        btn.setFont(AppTheme.FONT_SMALL_BOLD);
        btn.setBorder(new EmptyBorder(4, 6, 4, 6));
        Dimension dim = new Dimension(44, 34);
        btn.setPreferredSize(dim);
        btn.setMinimumSize(dim);
        btn.setMaximumSize(dim);
        btn.addActionListener(e -> txtDurasi.setText(String.valueOf(days)));
        return btn;
    }

    private void applyFilterLayout(JPanel filterCard, JLabel lblCari, JLabel lblJenis, JButton btnResetFilter, boolean singleRow) {
        filterCard.removeAll();
        GridBagConstraints fg = new GridBagConstraints();
        fg.anchor = GridBagConstraints.WEST;
        fg.fill = GridBagConstraints.NONE;

        if (singleRow) {
            fg.gridy = 0;

            fg.gridx = 0;
            fg.weightx = 0.0;
            fg.insets = new Insets(0, 0, 0, 8);
            filterCard.add(lblCari, fg);

            fg.gridx = 1;
            fg.weightx = 1.0;
            fg.fill = GridBagConstraints.HORIZONTAL;
            fg.insets = new Insets(0, 0, 0, 14);
            filterCard.add(txtSearch, fg);

            fg.gridx = 2;
            fg.weightx = 0.0;
            fg.fill = GridBagConstraints.NONE;
            fg.insets = new Insets(0, 0, 0, 8);
            filterCard.add(lblJenis, fg);

            fg.gridx = 3;
            fg.insets = new Insets(0, 0, 0, 14);
            filterCard.add(cbFilterJenis, fg);

            fg.gridx = 4;
            fg.insets = new Insets(0, 0, 0, 14);
            filterCard.add(chkHanyaTersedia, fg);

            fg.gridx = 5;
            fg.anchor = GridBagConstraints.EAST;
            fg.insets = new Insets(0, 0, 0, 0);
            filterCard.add(btnResetFilter, fg);
        } else {
            fg.gridy = 0;
            fg.gridx = 0;
            fg.gridwidth = 1;
            fg.weightx = 0.0;
            fg.fill = GridBagConstraints.NONE;
            fg.insets = new Insets(0, 0, 10, 8);
            filterCard.add(lblCari, fg);

            fg.gridx = 1;
            fg.gridwidth = 3;
            fg.weightx = 1.0;
            fg.fill = GridBagConstraints.HORIZONTAL;
            fg.insets = new Insets(0, 0, 10, 0);
            filterCard.add(txtSearch, fg);

            fg.gridy = 1;
            fg.gridwidth = 1;
            fg.gridx = 0;
            fg.weightx = 0.0;
            fg.fill = GridBagConstraints.NONE;
            fg.insets = new Insets(0, 0, 0, 8);
            filterCard.add(lblJenis, fg);

            fg.gridx = 1;
            fg.insets = new Insets(0, 0, 0, 14);
            filterCard.add(cbFilterJenis, fg);

            fg.gridx = 2;
            fg.weightx = 1.0;
            fg.anchor = GridBagConstraints.WEST;
            fg.insets = new Insets(0, 0, 0, 12);
            filterCard.add(chkHanyaTersedia, fg);

            fg.gridx = 3;
            fg.weightx = 0.0;
            fg.anchor = GridBagConstraints.EAST;
            fg.insets = new Insets(0, 0, 0, 0);
            filterCard.add(btnResetFilter, fg);
        }

        filterCard.revalidate();
        filterCard.repaint();
    }

    private static class ScrollablePanel extends JPanel implements Scrollable {
        private static final long serialVersionUID = 1L;
        ScrollablePanel() {
            super();
        }

        ScrollablePanel(LayoutManager layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(18, visibleRect.height - 18);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
