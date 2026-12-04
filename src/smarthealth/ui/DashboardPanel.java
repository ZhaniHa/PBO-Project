package smarthealth.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import smarthealth.exception.DataKesehatanTidakValidException;
import smarthealth.exception.DatabaseOperationException;
import smarthealth.model.AktivitasFisik;
import smarthealth.model.AktivitasHarian;
import smarthealth.model.IntensitasOlahraga;
import smarthealth.model.KonsumsiAir;
import smarthealth.model.Pengguna;
import smarthealth.model.PrioritasRekomendasi;
import smarthealth.model.RekomendasiKebiasaan;
import smarthealth.model.WaktuIstirahat;
import smarthealth.repository.AktivitasRepository;
import smarthealth.service.RingkasanAnalisisHarian;
import smarthealth.ui.components.HealthScoreRingGauge;
import smarthealth.ui.components.InlineBanner;
import smarthealth.ui.components.MetricTrackBar;
import smarthealth.ui.components.RoundedPanel;
import smarthealth.ui.components.VectorIcons;

/**
 * Layar Ringkasan Hari Ini dengan tata letak asimetris 2 kolom:
 * Gauge skor biometrik, telemetri target, rekomendasi terarah, dan catat cepat 1-klik.
 */
public class DashboardPanel extends JPanel {

    private final AktivitasRepository aktivitasRepo;
    private final Runnable onDataChanged;

    private Pengguna currentUser;
    private LocalDate currentDate = LocalDate.now();
    private double currentTotalTidurJam = 0.0;

    private final HealthScoreRingGauge scoreGauge = new HealthScoreRingGauge();
    private final JLabel lblBmiVal = new JLabel("-");
    private final JLabel lblBmiKat = new JLabel("Belum ada profil");
    private final JLabel lblBmrVal = new JLabel("-");
    private final JLabel lblTdeeVal = new JLabel("-");
    private final JLabel lblStrategi = new JLabel("Strategi target belum dipilih");

    private final JLabel lblKaloriNetto = new JLabel("0");
    private final JLabel lblKaloriTarget = new JLabel("Target 0 kkal");
    private final JLabel lblKaloriDetail = new JLabel("Masuk 0 kkal  |  Terbakar 0 kkal");
    private final MetricTrackBar trackKalori = new MetricTrackBar(
            "Keseimbangan kalori", VectorIcons.create(VectorIcons.Kind.UTENSILS, 15, Theme.CH_ENERGY), Theme.CH_ENERGY);
    private final MetricTrackBar trackOlahraga = new MetricTrackBar(
            "Aktivitas fisik", VectorIcons.create(VectorIcons.Kind.FLAME, 15, Theme.ACCENT_PINE), Theme.ACCENT_PINE);
    private final MetricTrackBar trackAir = new MetricTrackBar(
            "Hidrasi harian", VectorIcons.create(VectorIcons.Kind.DROPLET, 15, Theme.CH_HYDRATION), Theme.CH_HYDRATION);
    private final MetricTrackBar trackTidur = new MetricTrackBar(
            "Durasi istirahat", VectorIcons.create(VectorIcons.Kind.MOON, 15, Theme.CH_REST), Theme.CH_REST);

    private final JPanel rekomendasiList = new JPanel();
    private final InlineBanner quickBanner = new InlineBanner();

    public DashboardPanel(AktivitasRepository aktivitasRepo, Runnable onDataChanged) {
        this.aktivitasRepo = aktivitasRepo;
        this.onDataChanged = onDataChanged;

        setBackground(Theme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 22, 24));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;

        // Kiri Atas: Hero Skor Kesehatan + Profil Biologis (52%)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.52;
        gbc.weighty = 0.49;
        gbc.insets = new Insets(0, 0, 16, 16);
        add(buildHeroScoreCard(), gbc);

        // Kanan Atas: Telemetri Target Harian (48%)
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.48;
        gbc.weighty = 0.49;
        gbc.insets = new Insets(0, 0, 16, 0);
        add(buildTelemetryCard(), gbc);

        // Kiri Bawah: Rekomendasi Terarah (52%)
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.52;
        gbc.weighty = 0.51;
        gbc.insets = new Insets(0, 0, 0, 16);
        add(buildRecommendationsCard(), gbc);

        // Kanan Bawah: Catat Cepat 1-Klik (48%)
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 0.48;
        gbc.weighty = 0.51;
        gbc.insets = new Insets(0, 0, 0, 0);
        add(buildQuickLogCard(), gbc);
    }

    private JPanel buildHeroScoreCard() {
        RoundedPanel card = Theme.createSurfaceCard(20, 22);
        card.setLayout(new BorderLayout(0, 14));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(Theme.createSectionHeading("Skor kesehatan harian"), BorderLayout.WEST);

        lblStrategi.setFont(Theme.FONT_SMALL_BOLD);
        lblStrategi.setForeground(Theme.ACCENT_PINE);
        topRow.add(lblStrategi, BorderLayout.EAST);
        card.add(topRow, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints cg = new GridBagConstraints();
        cg.gridx = 0;
        cg.gridy = 0;
        cg.weightx = 0.46;
        cg.fill = GridBagConstraints.BOTH;
        center.add(scoreGauge, cg);

        JPanel bioPanel = new JPanel(new GridLayout(3, 1, 0, 10));
        bioPanel.setOpaque(false);
        bioPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(8, 22, 8, 4)
        ));
        bioPanel.add(buildBioMetricRow("Indeks massa tubuh (BMI)", lblBmiVal, lblBmiKat));
        bioPanel.add(buildBioMetricRow("Metabolisme basal (BMR)", lblBmrVal, new JLabel("Energi istirahat per hari")));
        bioPanel.add(buildBioMetricRow("Kebutuhan energi (TDEE)", lblTdeeVal, new JLabel("Termasuk tingkat aktivitas")));

        cg.gridx = 1;
        cg.weightx = 0.54;
        center.add(bioPanel, cg);

        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildBioMetricRow(String label, JLabel valLabel, JLabel subLabel) {
        JPanel p = new JPanel(new BorderLayout(2, 2));
        p.setOpaque(false);

        JLabel title = new JLabel(label);
        title.setFont(Theme.FONT_SMALL);
        title.setForeground(Theme.INK_MUTED);

        valLabel.setFont(Theme.FONT_KPI_NUM);
        valLabel.setForeground(Theme.INK_PRIMARY);

        subLabel.setFont(Theme.FONT_CAPTION);
        subLabel.setForeground(Theme.INK_SECONDARY);

        p.add(title, BorderLayout.NORTH);
        p.add(valLabel, BorderLayout.CENTER);
        p.add(subLabel, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildTelemetryCard() {
        RoundedPanel card = Theme.createSurfaceCard(20, 22);
        card.setLayout(new BorderLayout(0, 14));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Theme.createSectionHeading("Pencapaian target hari ini"), BorderLayout.WEST);
        lblKaloriTarget.setFont(Theme.FONT_SMALL_BOLD);
        lblKaloriTarget.setForeground(Theme.CH_ENERGY);
        header.add(lblKaloriTarget, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        // Ringkasan angka energi utama
        RoundedPanel energyBox = new RoundedPanel(10, Theme.BG_CANVAS, Theme.BORDER_HAIRLINE);
        energyBox.setLayout(new BorderLayout(8, 2));
        energyBox.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        energyBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JPanel leftEnergy = new JPanel(new BorderLayout());
        leftEnergy.setOpaque(false);
        JLabel lblNetTitle = new JLabel("Kalori netto hari ini");
        lblNetTitle.setFont(Theme.FONT_CAPTION);
        lblNetTitle.setForeground(Theme.INK_MUTED);
        lblKaloriNetto.setFont(Theme.FONT_KPI_NUM);
        lblKaloriNetto.setForeground(Theme.INK_PRIMARY);
        leftEnergy.add(lblNetTitle, BorderLayout.NORTH);
        leftEnergy.add(lblKaloriNetto, BorderLayout.CENTER);

        lblKaloriDetail.setFont(Theme.FONT_SMALL);
        lblKaloriDetail.setForeground(Theme.INK_SECONDARY);
        lblKaloriDetail.setHorizontalAlignment(SwingConstants.RIGHT);

        energyBox.add(leftEnergy, BorderLayout.WEST);
        energyBox.add(lblKaloriDetail, BorderLayout.EAST);

        body.add(energyBox);
        body.add(Box.createVerticalStrut(14));
        body.add(trackKalori);
        body.add(Box.createVerticalStrut(10));
        body.add(trackOlahraga);
        body.add(Box.createVerticalStrut(10));
        body.add(trackAir);
        body.add(Box.createVerticalStrut(10));
        body.add(trackTidur);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildRecommendationsCard() {
        RoundedPanel card = Theme.createSurfaceCard(18, 22);
        card.setLayout(new BorderLayout(0, 10));
        card.add(Theme.createSectionHeading("Rekomendasi kebiasaan sehat"), BorderLayout.NORTH);

        rekomendasiList.setLayout(new BoxLayout(rekomendasiList, BoxLayout.Y_AXIS));
        rekomendasiList.setBackground(Theme.BG_SURFACE);

        JScrollPane scroll = new JScrollPane(rekomendasiList);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(Theme.BG_SURFACE);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildQuickLogCard() {
        RoundedPanel card = Theme.createSurfaceCard(18, 22);
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        header.add(Theme.createSectionHeading("Catat cepat"), BorderLayout.NORTH);
        JLabel sub = new JLabel("Tambahkan rutinitas umum dalam satu klik ke tanggal aktif");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(Theme.INK_MUTED);
        header.add(sub, BorderLayout.SOUTH);
        card.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 12, 12));
        grid.setOpaque(false);
        grid.add(createQuickPresetButton(
                "+250 ml air", "Segelas air putih",
                VectorIcons.create(VectorIcons.Kind.DROPLET, 18, Theme.CH_HYDRATION),
                Theme.CH_HYDRATION_SOFT,
                () -> quickInsertAir(250, "Segelas Air Putih")
        ));
        grid.add(createQuickPresetButton(
                "+500 ml air", "Satu botol minum",
                VectorIcons.create(VectorIcons.Kind.DROPLET, 18, Theme.CH_HYDRATION),
                Theme.CH_HYDRATION_SOFT,
                () -> quickInsertAir(500, "Botol Air Mineral 500 ml")
        ));
        grid.add(createQuickPresetButton(
                "Jalan 30 menit", "Aktivitas ringan",
                VectorIcons.create(VectorIcons.Kind.FLAME, 18, Theme.CH_ENERGY),
                Theme.CH_ENERGY_SOFT,
                this::quickInsertWalk
        ));
        grid.add(createQuickPresetButton(
                "Tidur 8 jam", "Istirahat malam optimal",
                VectorIcons.create(VectorIcons.Kind.MOON, 18, Theme.CH_REST),
                Theme.CH_REST_SOFT,
                this::quickInsertSleep
        ));

        JPanel centerWrap = new JPanel(new BorderLayout(0, 10));
        centerWrap.setOpaque(false);
        centerWrap.add(grid, BorderLayout.CENTER);
        centerWrap.add(quickBanner, BorderLayout.SOUTH);

        card.add(centerWrap, BorderLayout.CENTER);
        return card;
    }

    private JButton createQuickPresetButton(
            String title, String subtitle, Icon icon, Color iconBg, Runnable action
    ) {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isPressed() ? Theme.BG_SUBTLE
                        : (getModel().isRollover() ? new Color(248, 250, 252) : Theme.BG_SURFACE);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(getModel().isRollover() ? Theme.BORDER_STRONG : Theme.BORDER_HAIRLINE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setLayout(new BorderLayout(10, 0));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        RoundedPanel iconBadge = new RoundedPanel(10, iconBg, null);
        iconBadge.setPreferredSize(new Dimension(38, 38));
        iconBadge.setLayout(new BorderLayout());
        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER);
        iconBadge.add(iconLbl, BorderLayout.CENTER);

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        JLabel lblT = new JLabel(title);
        lblT.setFont(Theme.FONT_BODY_BOLD);
        lblT.setForeground(Theme.INK_PRIMARY);
        JLabel lblS = new JLabel(subtitle);
        lblS.setFont(Theme.FONT_CAPTION);
        lblS.setForeground(Theme.INK_MUTED);
        textCol.add(lblT);
        textCol.add(Box.createVerticalStrut(2));
        textCol.add(lblS);

        btn.add(iconBadge, BorderLayout.WEST);
        btn.add(textCol, BorderLayout.CENTER);
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private void quickInsertAir(int ml, String judul) {
        if (currentUser == null) {
            quickBanner.showError("Pilih profil pengguna terlebih dahulu.");
            return;
        }
        try {
            AktivitasHarian air = new KonsumsiAir(
                    currentUser.getId(), currentDate, judul, ml, "Catat cepat", "Ditambahkan via Catat cepat"
            );
            aktivitasRepo.insert(air);
            quickBanner.showSuccess("Berhasil mencatat +" + ml + " ml air.");
            onDataChanged.run();
        } catch (DataKesehatanTidakValidException | DatabaseOperationException ex) {
            quickBanner.showError(ex.getMessage());
        }
    }

    private void quickInsertWalk() {
        if (currentUser == null) {
            quickBanner.showError("Pilih profil pengguna terlebih dahulu.");
            return;
        }
        try {
            AktivitasHarian fisik = new AktivitasFisik(
                    currentUser.getId(), currentDate, "Jalan Kaki 30 Menit", 30,
                    IntensitasOlahraga.RINGAN, currentUser.getBeratKg(), "Ditambahkan via Catat cepat"
            );
            aktivitasRepo.insert(fisik);
            quickBanner.showSuccess("Berhasil mencatat olahraga 30 menit.");
            onDataChanged.run();
        } catch (DataKesehatanTidakValidException | DatabaseOperationException ex) {
            quickBanner.showError(ex.getMessage());
        }
    }

    private void quickInsertSleep() {
        if (currentUser == null) {
            quickBanner.showError("Pilih profil pengguna terlebih dahulu.");
            return;
        }
        if (currentTotalTidurJam >= 4.0) {
            quickBanner.showError(String.format(
                    "Tidur hari ini sudah tercatat (%.1f jam). Ubah melalui layar Aktivitas bila perlu.",
                    currentTotalTidurJam));
            return;
        }
        try {
            AktivitasHarian tidur = new WaktuIstirahat(
                    currentUser.getId(), currentDate, "Tidur Malam Optimal", 8.0, 4,
                    "22:00 - 06:00", "Ditambahkan via Catat cepat"
            );
            aktivitasRepo.insert(tidur);
            quickBanner.showSuccess("Berhasil mencatat tidur 8.0 jam.");
            onDataChanged.run();
        } catch (DataKesehatanTidakValidException | DatabaseOperationException ex) {
            quickBanner.showError(ex.getMessage());
        }
    }

    public void updateData(Pengguna pengguna, LocalDate tanggal, RingkasanAnalisisHarian ringkasan) {
        this.currentUser = pengguna;
        this.currentDate = (tanggal == null) ? LocalDate.now() : tanggal;
        rekomendasiList.removeAll();

        if (pengguna == null || ringkasan == null) {
            this.currentTotalTidurJam = 0.0;
            scoreGauge.setScore(0, "Belum ada profil");
            lblBmiVal.setText("-");
            lblBmiKat.setText("Buat profil di menu Profil & target");
            lblBmrVal.setText("-");
            lblTdeeVal.setText("-");
            lblStrategi.setText("-");
            lblKaloriNetto.setText("0 kkal");
            lblKaloriTarget.setText("Target 0 kkal");
            lblKaloriDetail.setText("Masuk 0 kkal  |  Terbakar 0 kkal  |  Protein 0 g");
            trackKalori.setProgress(0, 1, "0 / 0 kkal");
            trackOlahraga.setProgress(0, 30, "0 / 30 menit");
            trackAir.setProgress(0, 2000, "0 / 2000 ml");
            trackTidur.setProgress(0, 8, "0.0 / 8.0 jam");
            rekomendasiList.revalidate();
            rekomendasiList.repaint();
            return;
        }

        this.currentTotalTidurJam = ringkasan.getTotalTidurJam();
        scoreGauge.setScore(ringkasan.getSkorKesehatan(), ringkasan.getStatusHarian());
        lblBmiVal.setText(String.format("%.1f", ringkasan.getBmi()));
        lblBmiKat.setText(ringkasan.getKategoriBmi());
        lblBmrVal.setText(String.format("%,.0f kkal", ringkasan.getBmr()));
        lblTdeeVal.setText(String.format("%,.0f kkal", ringkasan.getTdee()));
        lblStrategi.setText(pengguna.getStrategiTarget().getJenisTarget().getLabel());

        lblKaloriNetto.setText(String.format("%,.0f kkal", ringkasan.getKaloriNetto()));
        lblKaloriTarget.setText(String.format("Target %,.0f kkal", ringkasan.getTargetKalori()));
        lblKaloriDetail.setText(String.format(
                "<html><div style='text-align:right'>Masuk %,.0f  |  Bakar %,.0f kkal<br>Protein: <b>%.0f / %.0f g</b></div></html>",
                ringkasan.getKaloriMasuk(), ringkasan.getKaloriKeluar(),
                ringkasan.getTotalProteinGram(), ringkasan.getTargetProteinGram()));

        trackKalori.setProgress(
                Math.max(0, ringkasan.getKaloriNetto()),
                ringkasan.getTargetKalori(),
                String.format("%,.0f / %,.0f kkal", ringkasan.getKaloriNetto(), ringkasan.getTargetKalori())
        );
        trackOlahraga.setProgress(
                ringkasan.getMenitOlahraga(),
                30,
                ringkasan.getMenitOlahraga() + " / 30 menit"
        );
        trackAir.setProgress(
                ringkasan.getTotalAirMl(),
                ringkasan.getTargetAirMl(),
                String.format("%,d / %,d ml", ringkasan.getTotalAirMl(), ringkasan.getTargetAirMl())
        );
        trackTidur.setProgress(
                ringkasan.getTotalTidurJam(),
                8.0,
                String.format("%.1f / 8.0 jam", ringkasan.getTotalTidurJam())
        );

        int count = ringkasan.getRekomendasi().size();
        for (int i = 0; i < count; i++) {
            RekomendasiKebiasaan item = ringkasan.getRekomendasi().get(i);
            rekomendasiList.add(buildRecommendationRow(item, i < count - 1));
        }

        rekomendasiList.revalidate();
        rekomendasiList.repaint();
    }

    private JPanel buildRecommendationRow(RekomendasiKebiasaan item, boolean withDivider) {
        Color dotColor;
        if (item.getPrioritas() == PrioritasRekomendasi.TINGGI) {
            dotColor = Theme.SEMANTIC_ALERT;
        } else if (item.getPrioritas() == PrioritasRekomendasi.SEDANG) {
            dotColor = Theme.SEMANTIC_WARNING;
        } else if (item.getPrioritas() == PrioritasRekomendasi.APRESIASI) {
            dotColor = Theme.SEMANTIC_SUCCESS;
        } else {
            dotColor = Theme.CH_HYDRATION;
        }

        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(Theme.BG_SURFACE);
        row.setBorder(BorderFactory.createCompoundBorder(
                withDivider
                        ? BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BG_SUBTLE)
                        : BorderFactory.createEmptyBorder(),
                BorderFactory.createEmptyBorder(6, 2, 6, 6)
        ));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JPanel dotPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(dotColor);
                g2.fillOval(2, 6, 8, 8);
                g2.dispose();
            }
        };
        dotPanel.setOpaque(false);
        dotPanel.setPreferredSize(new Dimension(14, 24));

        JPanel textCol = new JPanel(new BorderLayout(0, 2));
        textCol.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        JLabel lblJudul = new JLabel(item.getJudul());
        lblJudul.setFont(Theme.FONT_BODY_BOLD);
        lblJudul.setForeground(Theme.INK_PRIMARY);
        JLabel lblKat = new JLabel(item.getKategori());
        lblKat.setFont(Theme.FONT_CAPTION);
        lblKat.setForeground(dotColor);
        titleRow.add(lblJudul, BorderLayout.WEST);
        titleRow.add(lblKat, BorderLayout.EAST);

        JLabel lblPesan = new JLabel("<html><body style='width: 280px;'>" + escapeHtml(item.getPesan()) + "</body></html>");
        lblPesan.setFont(Theme.FONT_SMALL);
        lblPesan.setForeground(Theme.INK_SECONDARY);

        textCol.add(titleRow, BorderLayout.NORTH);
        textCol.add(lblPesan, BorderLayout.CENTER);

        row.add(dotPanel, BorderLayout.WEST);
        row.add(textCol, BorderLayout.CENTER);
        return row;
    }

    private String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
