package rental.gui;

import rental.model.Kendaraan;
import rental.model.Pelanggan;
import rental.model.TransaksiRental;
import rental.service.RentalManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KasirPanel extends JPanel {
    private final RentalManager manager;

    // Filter katalog
    private final JTextField txtSearch;
    private final JComboBox<String> cbFilterJenis;
    private final JCheckBox chkHanyaTersedia;
    private final JLabel lblTersediaBadge = AppTheme.createPillLabel("0 Unit Tersedia", new Color(209, 250, 229), new Color(6, 95, 70));
    private final JPanel catalogGrid = new JPanel(new GridLayout(0, 2, 14, 14));

    // Checkout / Kasir state
    private Kendaraan selectedKendaraan;
    private final JLabel lblNextTrxId = AppTheme.createPillLabel("TRX-01", AppTheme.PRIMARY_LIGHT, AppTheme.PRIMARY);
    private final JLabel lblSelectedPhoto = new JLabel();
    private final JLabel lblSelectedMerk = new JLabel("Belum ada unit dipilih");
    private final JLabel lblSelectedDetail = new JLabel("Pilih kendaraan tersedia di katalog");
    private final JLabel lblSelectedTarif = new JLabel("-");

    private final JRadioButton rbTerdaftar = new JRadioButton("Pelanggan Terdaftar", true);
    private final JRadioButton rbBaru = new JRadioButton("Pelanggan Baru");
    private final CardLayout customerCardLayout = new CardLayout();
    private final JPanel customerCardContainer = new JPanel(customerCardLayout);
    private final JComboBox<String> cbPelanggan = new JComboBox<>();
    private final JTextField txtNamaBaru = AppTheme.createStyledTextField(14);
    private final JTextField txtHpBaru = AppTheme.createStyledTextField(14);
    private final JLabel lblAutoPlgId = new JLabel("ID Otomatis: PLG-01");

    private final JTextField txtDurasi = AppTheme.createStyledTextField(4);
    private final JLabel lblTglKembali = new JLabel("-");
    private final JLabel lblTotalBayar = new JLabel("Rp 0");
    private final JTextField txtUangBayar = AppTheme.createStyledTextField(12);
    private final JLabel lblKembalian = new JLabel("-");

    private final DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));

    public KasirPanel(RentalManager manager) {
        this(manager, null);
    }

    public KasirPanel(RentalManager manager, Runnable onOpenTransaksi) {
        this.manager = manager;
        setLayout(new BorderLayout(18, 16));
        setBackground(AppTheme.BG_LIGHT);
        setBorder(new EmptyBorder(20, 24, 24, 24));

        // ================= KIRI: KATALOG KENDARAAN =================
        JPanel leftPane = new JPanel(new BorderLayout(0, 12));
        leftPane.setBackground(AppTheme.BG_LIGHT);

        // Header + Alur + Badge Unit Tersedia
        JPanel headerRow = new JPanel(new BorderLayout(10, 0));
        headerRow.setBackground(AppTheme.BG_LIGHT);

        JPanel titleStack = new JPanel();
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.setOpaque(false);

        JLabel title = new JLabel("Katalog & Kasir Sewa Kendaraan");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.PRIMARY_DARK);

        JLabel subtitle = new JLabel("Langkah 1: Pilih unit tersedia di katalog -> lengkapi penyewa & durasi di kanan");
        subtitle.setFont(AppTheme.FONT_SMALL);
        subtitle.setForeground(AppTheme.TEXT_MUTED);

        titleStack.add(title);
        titleStack.add(Box.createVerticalStrut(2));
        titleStack.add(subtitle);
        headerRow.add(titleStack, BorderLayout.WEST);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headerRight.setOpaque(false);
        headerRight.add(lblTersediaBadge);
        if (onOpenTransaksi != null) {
            JButton btnLihatTrx = AppTheme.createOutlineButton("Lihat Transaksi Aktif & Pengembalian ->", AppTheme.PRIMARY, AppTheme.PRIMARY);
            btnLihatTrx.addActionListener(e -> onOpenTransaksi.run());
            headerRight.add(btnLihatTrx);
        }
        headerRow.add(headerRight, BorderLayout.EAST);

        // Filter Card
        JPanel filterCard = AppTheme.createCardPanel(new Insets(10, 14, 10, 14));
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));

        filterCard.add(AppTheme.createFormLabel("Cari:"));
        txtSearch = AppTheme.createStyledTextField(13);
        txtSearch.getDocument().addDocumentListener(createSimpleDocListener(this::renderCatalogGrid));
        filterCard.add(txtSearch);

        cbFilterJenis = AppTheme.createStyledComboBox(new String[]{"Semua Jenis", "Mobil", "Motor"});
        cbFilterJenis.setPreferredSize(new Dimension(122, 34));
        cbFilterJenis.addActionListener(e -> renderCatalogGrid());
        filterCard.add(cbFilterJenis);

        chkHanyaTersedia = new JCheckBox("Hanya Tersedia");
        chkHanyaTersedia.setBackground(Color.WHITE);
        chkHanyaTersedia.setFont(AppTheme.FONT_BOLD);
        chkHanyaTersedia.setForeground(AppTheme.TEXT_PRIMARY);
        chkHanyaTersedia.setFocusPainted(false);
        chkHanyaTersedia.addActionListener(e -> renderCatalogGrid());
        filterCard.add(chkHanyaTersedia);

        JButton btnResetFilter = AppTheme.createOutlineButton("Reset", AppTheme.PRIMARY, AppTheme.PRIMARY_DARK);
        btnResetFilter.setPreferredSize(new Dimension(78, 34));
        btnResetFilter.addActionListener(e -> {
            txtSearch.setText("");
            cbFilterJenis.setSelectedIndex(0);
            chkHanyaTersedia.setSelected(false);
            renderCatalogGrid();
        });
        filterCard.add(btnResetFilter);

        JPanel leftTop = new JPanel(new BorderLayout(0, 10));
        leftTop.setBackground(AppTheme.BG_LIGHT);
        leftTop.add(headerRow, BorderLayout.NORTH);
        leftTop.add(filterCard, BorderLayout.SOUTH);
        leftPane.add(leftTop, BorderLayout.NORTH);

        // Grid Katalog di dalam JScrollPane
        catalogGrid.setBackground(AppTheme.BG_LIGHT);
        JPanel gridAnchor = new JPanel(new BorderLayout());
        gridAnchor.setBackground(AppTheme.BG_LIGHT);
        gridAnchor.setBorder(new EmptyBorder(2, 2, 12, 6));
        gridAnchor.add(catalogGrid, BorderLayout.NORTH);

        JScrollPane catalogScroll = new JScrollPane(gridAnchor);
        catalogScroll.setBorder(BorderFactory.createEmptyBorder());
        catalogScroll.getViewport().setBackground(AppTheme.BG_LIGHT);
        catalogScroll.getVerticalScrollBar().setUnitIncrement(18);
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
        rightCard.setPreferredSize(new Dimension(385, 0));
        rightCard.add(rightScroll, BorderLayout.CENTER);
        add(rightCard, BorderLayout.EAST);

        refreshData();
    }

    private JPanel createCheckoutPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(18, 20, 20, 20));

        // 1. Header Ringkasan + ID Transaksi
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(Color.WHITE);
        hdr.setAlignmentX(Component.LEFT_ALIGNMENT);
        hdr.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel lblCheckoutTitle = new JLabel("Ringkasan Sewa");
        lblCheckoutTitle.setFont(AppTheme.FONT_SUBTITLE);
        lblCheckoutTitle.setForeground(AppTheme.PRIMARY_DARK);

        hdr.add(lblCheckoutTitle, BorderLayout.WEST);
        hdr.add(lblNextTrxId, BorderLayout.EAST);
        panel.add(hdr);
        panel.add(Box.createVerticalStrut(12));

        // 2. Unit Terpilih Box
        JLabel lblStep1 = AppTheme.createFormLabel("Langkah 1: Unit Terpilih");
        lblStep1.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblStep1);
        panel.add(Box.createVerticalStrut(6));

        AppTheme.RoundedPanel unitBox = new AppTheme.RoundedPanel(new BorderLayout(12, 0), 14, new Color(248, 250, 252), AppTheme.BORDER_COLOR);
        unitBox.setBorder(new EmptyBorder(10, 12, 10, 12));
        unitBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        unitBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

        lblSelectedPhoto.setPreferredSize(new Dimension(88, 58));
        lblSelectedPhoto.setHorizontalAlignment(SwingConstants.CENTER);
        lblSelectedPhoto.setIcon(AppTheme.createPlaceholderIcon(88, 58));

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
        JLabel lblPenyewa = AppTheme.createFormLabel("Langkah 2: Data Penyewa");
        lblPenyewa.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblPenyewa);
        panel.add(Box.createVerticalStrut(6));

        JPanel radioRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        radioRow.setBackground(Color.WHITE);
        radioRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        radioRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        ButtonGroup bgCustomer = new ButtonGroup();
        bgCustomer.add(rbTerdaftar);
        bgCustomer.add(rbBaru);
        styleRadioButton(rbTerdaftar);
        styleRadioButton(rbBaru);
        rbTerdaftar.addActionListener(e -> customerCardLayout.show(customerCardContainer, "TERDAFTAR"));
        rbBaru.addActionListener(e -> customerCardLayout.show(customerCardContainer, "BARU"));

        radioRow.add(rbTerdaftar);
        radioRow.add(Box.createHorizontalStrut(14));
        radioRow.add(rbBaru);
        panel.add(radioRow);
        panel.add(Box.createVerticalStrut(8));

        // Card 1: Pelanggan Terdaftar
        JPanel pTerdaftar = new JPanel(new BorderLayout());
        pTerdaftar.setBackground(Color.WHITE);
        AppTheme.styleComboBox(cbPelanggan);
        cbPelanggan.setPreferredSize(new Dimension(320, 36));
        pTerdaftar.add(cbPelanggan, BorderLayout.NORTH);

        // Card 2: Pelanggan Baru
        AppTheme.RoundedPanel pBaru = new AppTheme.RoundedPanel(14, new Color(248, 250, 252), AppTheme.BORDER_COLOR);
        pBaru.setLayout(new BoxLayout(pBaru, BoxLayout.Y_AXIS));
        pBaru.setBorder(new EmptyBorder(10, 12, 10, 12));

        lblAutoPlgId.setFont(AppTheme.FONT_SMALL_BOLD);
        lblAutoPlgId.setForeground(AppTheme.PRIMARY_DARK);
        lblAutoPlgId.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblNm = AppTheme.createFormLabel("Nama Lengkap:");
        lblNm.setFont(AppTheme.FONT_SMALL_BOLD);
        lblNm.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtNamaBaru.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtNamaBaru.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblHp = AppTheme.createFormLabel("No. Handphone / WA:");
        lblHp.setFont(AppTheme.FONT_SMALL_BOLD);
        lblHp.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtHpBaru.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtHpBaru.setAlignmentX(Component.LEFT_ALIGNMENT);

        pBaru.add(lblAutoPlgId);
        pBaru.add(Box.createVerticalStrut(6));
        pBaru.add(lblNm);
        pBaru.add(Box.createVerticalStrut(4));
        pBaru.add(txtNamaBaru);
        pBaru.add(Box.createVerticalStrut(8));
        pBaru.add(lblHp);
        pBaru.add(Box.createVerticalStrut(4));
        pBaru.add(txtHpBaru);

        customerCardContainer.setBackground(Color.WHITE);
        customerCardContainer.setAlignmentX(Component.LEFT_ALIGNMENT);
        customerCardContainer.add(pTerdaftar, "TERDAFTAR");
        customerCardContainer.add(pBaru, "BARU");
        customerCardContainer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));
        panel.add(customerCardContainer);
        panel.add(Box.createVerticalStrut(14));

        // 4. Durasi Sewa
        JLabel lblDurasiTitle = AppTheme.createFormLabel("Langkah 3: Durasi & Pembayaran");
        lblDurasiTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblDurasiTitle);
        panel.add(Box.createVerticalStrut(6));

        JPanel durasiRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        durasiRow.setBackground(Color.WHITE);
        durasiRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        durasiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JButton btnMinus = createStepperButton("-");
        JButton btnPlus = createStepperButton("+");
        txtDurasi.setText("1");
        txtDurasi.setHorizontalAlignment(SwingConstants.CENTER);
        txtDurasi.setPreferredSize(new Dimension(56, 34));

        btnMinus.addActionListener(e -> adjustDurasi(-1));
        btnPlus.addActionListener(e -> adjustDurasi(1));
        txtDurasi.getDocument().addDocumentListener(createSimpleDocListener(this::updateSummary));

        durasiRow.add(btnMinus);
        durasiRow.add(txtDurasi);
        durasiRow.add(btnPlus);
        durasiRow.add(Box.createHorizontalStrut(6));
        durasiRow.add(createPresetButton("1 Hr", 1));
        durasiRow.add(createPresetButton("3 Hr", 3));
        durasiRow.add(createPresetButton("7 Hr", 7));
        panel.add(durasiRow);
        panel.add(Box.createVerticalStrut(6));

        lblTglKembali.setFont(AppTheme.FONT_SMALL);
        lblTglKembali.setForeground(AppTheme.TEXT_MUTED);
        lblTglKembali.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblTglKembali);
        panel.add(Box.createVerticalStrut(14));

        // 5. Ringkasan Biaya & Pembayaran
        AppTheme.RoundedPanel totalBox = new AppTheme.RoundedPanel(14, AppTheme.PRIMARY_LIGHT, new Color(144, 202, 249));
        totalBox.setLayout(new BoxLayout(totalBox, BoxLayout.Y_AXIS));
        totalBox.setBorder(new EmptyBorder(12, 14, 12, 14));
        totalBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        totalBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JLabel lblTotCap = new JLabel("TOTAL BIAYA SEWA");
        lblTotCap.setFont(AppTheme.FONT_SMALL_BOLD);
        lblTotCap.setForeground(AppTheme.PRIMARY_DARK);
        lblTotCap.setAlignmentX(Component.LEFT_ALIGNMENT);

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
        txtUangBayar.getDocument().addDocumentListener(createSimpleDocListener(this::updateKembalian));

        payRow.add(lblBayarCap, BorderLayout.WEST);
        payRow.add(txtUangBayar, BorderLayout.CENTER);

        lblKembalian.setFont(AppTheme.FONT_SMALL_BOLD);
        lblKembalian.setForeground(AppTheme.TEXT_MUTED);
        lblKembalian.setAlignmentX(Component.LEFT_ALIGNMENT);

        totalBox.add(lblTotCap);
        totalBox.add(Box.createVerticalStrut(2));
        totalBox.add(lblTotalBayar);
        totalBox.add(Box.createVerticalStrut(10));
        totalBox.add(payRow);
        totalBox.add(Box.createVerticalStrut(6));
        totalBox.add(lblKembalian);
        panel.add(totalBox);
        panel.add(Box.createVerticalStrut(14));

        // 6. Tombol Aksi
        JLabel lblStep4 = AppTheme.createFormLabel("Langkah 4: Konfirmasi & Struk");
        lblStep4.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblStep4);
        panel.add(Box.createVerticalStrut(6));

        JButton btnProses = AppTheme.createButton("Proses Sewa & Cetak Struk", AppTheme.SUCCESS, Color.WHITE);
        btnProses.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnProses.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnProses.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnProses.setPreferredSize(new Dimension(320, 44));
        btnProses.addActionListener(e -> prosesCheckout());

        JButton btnReset = AppTheme.createOutlineButton("Reset Pilihan", AppTheme.BORDER_COLOR, AppTheme.TEXT_PRIMARY);
        btnReset.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnReset.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnReset.setPreferredSize(new Dimension(320, 36));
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
        lblAutoPlgId.setText("ID Otomatis: " + manager.generateNextPelangganId());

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

        String search = txtSearch.getText().trim().toLowerCase();
        String jenisFilter = (String) cbFilterJenis.getSelectedItem();
        boolean onlyAvail = chkHanyaTersedia.isSelected();

        List<Kendaraan> all = manager.getDaftarKendaraan();
        int availableCount = 0;
        List<Kendaraan> filtered = new ArrayList<>();

        for (Kendaraan k : all) {
            if (k.isTersedia()) availableCount++;

            boolean matchSearch = search.isEmpty()
                    || k.getNoPlat().toLowerCase().contains(search)
                    || k.getMerk().toLowerCase().contains(search);
            boolean matchJenis = "Semua Jenis".equals(jenisFilter)
                    || k.getJenis().equalsIgnoreCase(jenisFilter);
            boolean matchAvail = !onlyAvail || k.isTersedia();

            if (matchSearch && matchJenis && matchAvail) {
                filtered.add(k);
            }
        }

        // Urutkan unit Tersedia terlebih dahulu
        filtered.sort((a, b) -> Boolean.compare(b.isTersedia(), a.isTersedia()));
        lblTersediaBadge.setText(availableCount + " / " + all.size() + " Unit Tersedia");

        if (filtered.isEmpty()) {
            catalogGrid.setLayout(new BorderLayout());
            JLabel empty = new JLabel("Tidak ada kendaraan yang sesuai filter.", SwingConstants.CENTER);
            empty.setFont(AppTheme.FONT_BODY);
            empty.setForeground(AppTheme.TEXT_MUTED);
            empty.setBorder(new EmptyBorder(40, 20, 40, 20));
            catalogGrid.add(empty, BorderLayout.CENTER);
        } else {
            catalogGrid.setLayout(new GridLayout(0, 2, 14, 14));
            for (Kendaraan k : filtered) {
                catalogGrid.add(createVehicleCard(k));
            }
        }

        catalogGrid.revalidate();
        catalogGrid.repaint();
    }

    private JPanel createVehicleCard(Kendaraan k) {
        boolean isAvail = k.isTersedia();
        boolean isSelected = k == selectedKendaraan;

        AppTheme.RoundedPanel card = new AppTheme.RoundedPanel(
                new BorderLayout(0, 8),
                16,
                isSelected ? new Color(239, 246, 255) : Color.WHITE,
                isSelected ? AppTheme.PRIMARY : AppTheme.BORDER_COLOR
        );
        card.setBorderThickness(isSelected ? 2 : 1);
        card.setBorder(new EmptyBorder(12, 12, 12, 12));

        // 1. Foto Kendaraan
        JLabel lblImg = new JLabel(AppTheme.loadVehicleImageIcon(k.getGambarPath(), 240, 130));
        lblImg.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(lblImg, BorderLayout.NORTH);

        // 2. Info Tengah
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JPanel badgeRow = new JPanel(new BorderLayout());
        badgeRow.setOpaque(false);
        badgeRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblJenis = AppTheme.createPillLabel(k.getJenis().toUpperCase(), AppTheme.PRIMARY_LIGHT, AppTheme.PRIMARY_DARK);
        lblJenis.setFont(new Font("Segoe UI", Font.BOLD, 10));

        JLabel lblStatus = AppTheme.createPillLabel(
                k.getStatusText(),
                isAvail ? new Color(209, 250, 229) : new Color(254, 243, 199),
                isAvail ? new Color(6, 95, 70) : new Color(146, 64, 14)
        );

        badgeRow.add(lblJenis, BorderLayout.WEST);
        badgeRow.add(lblStatus, BorderLayout.EAST);

        JLabel lblMerk = new JLabel(k.getMerk());
        lblMerk.setFont(AppTheme.FONT_SUBTITLE);
        lblMerk.setForeground(AppTheme.TEXT_PRIMARY);
        lblMerk.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSpec = new JLabel(k.getNoPlat() + "  |  " + k.getDetailKhusus());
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
        JPanel bottom = new JPanel(new BorderLayout(8, 0));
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
        } else if (isSelected) {
            btnPilih = AppTheme.createButton("Terpilih", AppTheme.SUCCESS, Color.WHITE);
        } else {
            btnPilih = AppTheme.createButton("Pilih Unit", AppTheme.PRIMARY, Color.WHITE);
        }
        btnPilih.setBorder(new EmptyBorder(6, 12, 6, 12));

        if (isAvail) {
            btnPilih.addActionListener(e -> selectKendaraan(k));
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));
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
            lblSelectedPhoto.setIcon(AppTheme.createPlaceholderIcon(88, 58));
            lblSelectedMerk.setText("Belum ada unit dipilih");
            lblSelectedDetail.setText("Klik kartu kendaraan tersedia di kiri");
            lblSelectedTarif.setText("-");
        } else {
            lblSelectedPhoto.setIcon(AppTheme.loadVehicleImageIcon(selectedKendaraan.getGambarPath(), 88, 58));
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

    private void updateSummary() {
        int durasi = parsePositiveInt(txtDurasi.getText(), 0);
        if (durasi > 0) {
            LocalDate kembali = LocalDate.now().plusDays(durasi);
            lblTglKembali.setText("Rencana Kembali: " + kembali.format(dateFmt));
        } else {
            lblTglKembali.setText("Masukkan durasi minimal 1 hari");
        }

        long total = (selectedKendaraan != null && durasi > 0)
                ? selectedKendaraan.getTarifPerHari() * durasi
                : 0;
        lblTotalBayar.setText(AppTheme.formatRupiah(total));
        updateKembalian();
    }

    private void updateKembalian() {
        int durasi = parsePositiveInt(txtDurasi.getText(), 0);
        long total = (selectedKendaraan != null && durasi > 0)
                ? selectedKendaraan.getTarifPerHari() * durasi
                : 0;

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

        long total = selectedKendaraan.getTarifPerHari() * durasi;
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
                String hp = txtHpBaru.getText().trim();
                idPelanggan = manager.generateNextPelangganId();
                manager.tambahPelanggan(new Pelanggan(idPelanggan, nama, hp));
            } else {
                if (cbPelanggan.getSelectedItem() == null) {
                    JOptionPane.showMessageDialog(this, "Belum ada pelanggan terdaftar. Gunakan opsi Pelanggan Baru.", "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                idPelanggan = ((String) cbPelanggan.getSelectedItem()).split(" - ")[0].trim();
            }

            String idTrx = manager.generateNextTransaksiId();
            TransaksiRental trx = manager.buatTransaksi(idTrx, idPelanggan, selectedKendaraan.getNoPlat(), durasi);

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
        txtHpBaru.setText("");
        rbTerdaftar.setSelected(true);
        customerCardLayout.show(customerCardContainer, "TERDAFTAR");
        updateSelectedUnitBox();
        updateSummary();
        renderCatalogGrid();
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
        btn.setBorder(new EmptyBorder(4, 12, 4, 12));
        btn.setPreferredSize(new Dimension(38, 34));
        return btn;
    }

    private JButton createPresetButton(String label, int days) {
        JButton btn = AppTheme.createOutlineButton(label, AppTheme.PRIMARY_LIGHT, AppTheme.PRIMARY_DARK);
        btn.setFont(AppTheme.FONT_SMALL_BOLD);
        btn.setBorder(new EmptyBorder(4, 8, 4, 8));
        btn.setPreferredSize(new Dimension(48, 34));
        btn.addActionListener(e -> txtDurasi.setText(String.valueOf(days)));
        return btn;
    }

    private DocumentListener createSimpleDocListener(Runnable action) {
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
