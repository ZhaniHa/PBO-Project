package smarthealth.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import smarthealth.model.CatatanHarian;
import smarthealth.model.Pengguna;
import smarthealth.repository.AktivitasRepository;
import smarthealth.service.MesinRekomendasi;
import smarthealth.service.RingkasanAnalisisHarian;
import smarthealth.ui.components.InlineBanner;
import smarthealth.ui.components.RoundedPanel;

/**
 * Layar Tren 7 Hari: grafik Area+Line skor kesehatan, perbandingan kalori netto vs target
 * dengan hover tooltip akurat, ringkasan statistik riwayat_evaluasi, ekspor CSV, dan navigasi klik baris.
 */
public class RiwayatAnalisisPanel extends JPanel {

    private static final DateTimeFormatter SHORT_FMT = DateTimeFormatter.ofPattern("dd/MM");

    private final List<RingkasanAnalisisHarian> riwayatList = new ArrayList<>();
    private final ScoreAreaChart scoreChart = new ScoreAreaChart();
    private final CalorieBarChart calorieChart = new CalorieBarChart();
    private final JLabel lblStatistik = new JLabel("Rata-rata skor: -  |  Rekor tertinggi: -");
    private final JButton btnEksporCsv = Theme.createSecondaryButton("Ekspor CSV");
    private final InlineBanner exportBanner = new InlineBanner();
    private Consumer<LocalDate> onDateSelected;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Tanggal", "Masuk", "Bakar", "Netto", "Target", "Air", "Tidur", "Skor", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public RiwayatAnalisisPanel() {
        setBackground(Theme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 22, 24));
        setLayout(new BorderLayout(0, 16));

        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 16, 0));
        chartsRow.setOpaque(false);
        chartsRow.setPreferredSize(new Dimension(0, 280));

        RoundedPanel leftCard = Theme.createSurfaceCard(18, 20);
        leftCard.setLayout(new BorderLayout(0, 8));
        leftCard.add(buildChartHeader("Tren skor kesehatan (7 hari)", "Batas ideal 85", Theme.ACCENT_PINE), BorderLayout.NORTH);
        leftCard.add(scoreChart, BorderLayout.CENTER);

        RoundedPanel rightCard = Theme.createSurfaceCard(18, 20);
        rightCard.setLayout(new BorderLayout(0, 8));
        rightCard.add(buildChartHeader("Kalori netto vs target", "Garis merah: target", Theme.CH_ENERGY), BorderLayout.NORTH);
        rightCard.add(calorieChart, BorderLayout.CENTER);

        chartsRow.add(leftCard);
        chartsRow.add(rightCard);

        RoundedPanel tableCard = Theme.createSurfaceCard(18, 20);
        tableCard.setLayout(new BorderLayout(0, 10));

        JPanel tableHeader = new JPanel(new BorderLayout(12, 0));
        tableHeader.setOpaque(false);

        JPanel leftTitle = new JPanel(new BorderLayout(0, 2));
        leftTitle.setOpaque(false);
        leftTitle.add(Theme.createSectionHeading("Rekapitulasi evaluasi harian"), BorderLayout.NORTH);
        lblStatistik.setFont(Theme.FONT_CAPTION);
        lblStatistik.setForeground(Theme.INK_SECONDARY);
        leftTitle.add(lblStatistik, BorderLayout.SOUTH);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightActions.setOpaque(false);
        JLabel hint = new JLabel("Klik 2x baris untuk buka detail tanggal");
        hint.setFont(Theme.FONT_CAPTION);
        hint.setForeground(Theme.INK_MUTED);
        rightActions.add(hint);
        rightActions.add(btnEksporCsv);

        tableHeader.add(leftTitle, BorderLayout.WEST);
        tableHeader.add(rightActions, BorderLayout.EAST);

        JPanel topWrap = new JPanel(new BorderLayout(0, 6));
        topWrap.setOpaque(false);
        topWrap.add(tableHeader, BorderLayout.NORTH);
        topWrap.add(exportBanner, BorderLayout.SOUTH);
        tableCard.add(topWrap, BorderLayout.NORTH);

        configureTable();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_HAIRLINE, 1, true));
        scroll.getViewport().setBackground(Theme.BG_SURFACE);
        tableCard.add(scroll, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, chartsRow, tableCard);
        split.setResizeWeight(0.46);
        split.setDividerSize(10);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);

        wireEvents();
    }

    public void setOnDateSelected(Consumer<LocalDate> onDateSelected) {
        this.onDateSelected = onDateSelected;
    }

    private void wireEvents() {
        btnEksporCsv.addActionListener(e -> exportCsv());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0 && row < riwayatList.size() && onDateSelected != null) {
                        onDateSelected.accept(riwayatList.get(row).getTanggal());
                    }
                }
            }
        });
    }

    private void exportCsv() {
        if (riwayatList.isEmpty()) {
            exportBanner.showError("Belum ada data riwayat untuk diekspor.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Rekap Kesehatan 7 Hari (CSV)");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV File (*.csv)", "csv"));
        chooser.setSelectedFile(new File("rekap_smarthealth_" + LocalDate.now() + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = chooser.getSelectedFile();
        if (!target.getName().toLowerCase().endsWith(".csv")) {
            target = new File(target.getAbsolutePath() + ".csv");
        }
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(target), StandardCharsets.UTF_8))) {
            out.println("Tanggal,Kalori Masuk (kkal),Kalori Bakar (kkal),Kalori Netto (kkal),Target Kalori (kkal),Protein (g),Air (ml),Tidur (jam),Skor,Status");
            for (RingkasanAnalisisHarian r : riwayatList) {
                out.printf("%s,%.0f,%.0f,%.0f,%.0f,%.0f,%d,%.1f,%d,%s%n",
                        r.getTanggal(),
                        r.getKaloriMasuk(),
                        r.getKaloriKeluar(),
                        r.getKaloriNetto(),
                        r.getTargetKalori(),
                        r.getTotalProteinGram(),
                        r.getTotalAirMl(),
                        r.getTotalTidurJam(),
                        r.getSkorKesehatan(),
                        r.getStatusHarian());
            }
            exportBanner.showSuccess("Rekap berhasil diekspor ke: " + target.getName());
        } catch (Exception ex) {
            exportBanner.showError("Gagal mengekspor CSV: " + ex.getMessage());
        }
    }

    private JPanel buildChartHeader(String title, String legend, Color accent) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(Theme.createSectionHeading(title), BorderLayout.WEST);
        JLabel lg = new JLabel(legend);
        lg.setFont(Theme.FONT_CAPTION);
        lg.setForeground(accent);
        p.add(lg, BorderLayout.EAST);
        return p;
    }

    private void configureTable() {
        Theme.styleModernTable(table);
        DefaultTableCellRenderer rightAlign = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                lbl.setHorizontalAlignment(SwingConstants.RIGHT);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 12));
                if (!s) {
                    lbl.setBackground(Theme.BG_SURFACE);
                    lbl.setForeground(Theme.INK_PRIMARY);
                }
                return lbl;
            }
        };
        for (int col = 1; col <= 7; col++) {
            table.getColumnModel().getColumn(col).setCellRenderer(rightAlign);
        }
        table.getColumnModel().getColumn(8).setCellRenderer(new StatusBadgeRenderer());
        table.getColumnModel().getColumn(8).setPreferredWidth(130);
    }

    public void updateHistory(
            Pengguna pengguna,
            Map<LocalDate, CatatanHarian> historyMap,
            MesinRekomendasi mesin,
            AktivitasRepository.StatistikEvaluasi stats
    ) {
        riwayatList.clear();
        tableModel.setRowCount(0);

        if (stats != null && stats.jumlahHariTercatat() > 0) {
            lblStatistik.setText(String.format(
                    "Rata-rata skor: %.1f  |  Rekor tertinggi: %d  (%d hari tercatat)",
                    stats.rataRataSkor(), stats.skorTertinggi(), stats.jumlahHariTercatat()));
        } else {
            lblStatistik.setText("Rata-rata skor: -  |  Rekor tertinggi: -");
        }

        if (pengguna == null || historyMap == null) {
            scoreChart.repaint();
            calorieChart.repaint();
            return;
        }

        for (Map.Entry<LocalDate, CatatanHarian> entry : historyMap.entrySet()) {
            RingkasanAnalisisHarian r = mesin.analisisHarian(pengguna, entry.getValue());
            riwayatList.add(r);
            tableModel.addRow(new Object[]{
                r.getTanggal().toString(),
                String.format("%,.0f kkal", r.getKaloriMasuk()),
                String.format("%,.0f kkal", r.getKaloriKeluar()),
                String.format("%,.0f kkal", r.getKaloriNetto()),
                String.format("%,.0f kkal", r.getTargetKalori()),
                String.format("%,d ml", r.getTotalAirMl()),
                String.format("%.1f jam", r.getTotalTidurJam()),
                r.getSkorKesehatan(),
                r.getStatusHarian()
            });
        }
        scoreChart.repaint();
        calorieChart.repaint();
    }

    private abstract class HoverableChart extends JPanel {
        protected int hoveredIndex = -1;

        HoverableChart() {
            setBackground(Theme.BG_SURFACE);
            MouseAdapter ma = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    updateHover(e.getPoint());
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (hoveredIndex != -1) {
                        hoveredIndex = -1;
                        repaint();
                    }
                }
            };
            addMouseMotionListener(ma);
            addMouseListener(ma);
        }

        protected abstract int getPlotX();

        protected abstract int getPlotRightPad();

        protected void updateHover(Point pt) {
            if (riwayatList.isEmpty()) {
                return;
            }
            int plotX = getPlotX();
            int plotW = Math.max(80, getWidth() - plotX - getPlotRightPad());
            int n = riwayatList.size();
            int nearest = -1;
            double bestDist = Double.MAX_VALUE;
            for (int i = 0; i < n; i++) {
                int cx = plotX + (n == 1 ? plotW / 2 : (int) Math.round(i * (plotW / (double) (n - 1))));
                double d = Math.abs(pt.x - cx);
                if (d < bestDist && d <= 36) {
                    bestDist = d;
                    nearest = i;
                }
            }
            if (nearest != hoveredIndex) {
                hoveredIndex = nearest;
                repaint();
            }
        }

        protected void drawTooltip(Graphics2D g2, int anchorX, int anchorY, String line1, String line2) {
            g2.setFont(Theme.FONT_CAPTION);
            FontMetrics fm = g2.getFontMetrics();
            int w = Math.max(fm.stringWidth(line1), fm.stringWidth(line2)) + 18;
            int h = 38;
            int tx = Math.max(8, Math.min(getWidth() - w - 8, anchorX - w / 2));
            int ty = Math.max(6, anchorY - h - 10);

            g2.setColor(Theme.INK_PRIMARY);
            g2.fillRoundRect(tx, ty, w, h, 8, 8);
            g2.setColor(Color.WHITE);
            g2.drawString(line1, tx + 9, ty + 15);
            g2.setColor(new Color(203, 213, 225));
            g2.drawString(line2, tx + 9, ty + 30);
        }
    }

    private class ScoreAreaChart extends HoverableChart {
        @Override
        protected int getPlotX() {
            return 36;
        }

        @Override
        protected int getPlotRightPad() {
            return 20;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            if (riwayatList.isEmpty()) {
                g2.setColor(Theme.INK_MUTED);
                g2.setFont(Theme.FONT_SMALL);
                g2.drawString("Belum ada data riwayat.", 20, getHeight() / 2);
                g2.dispose();
                return;
            }

            int plotX = getPlotX();
            int plotY = 18;
            int plotW = Math.max(80, getWidth() - plotX - getPlotRightPad());
            int plotH = Math.max(60, getHeight() - 48);

            g2.setFont(Theme.FONT_CAPTION);
            for (int tick : new int[]{0, 50, 100}) {
                int y = plotY + plotH - (int) Math.round((tick / 100.0) * plotH);
                g2.setColor(Theme.BG_SUBTLE);
                g2.drawLine(plotX, y, plotX + plotW, y);
                g2.setColor(Theme.INK_MUTED);
                g2.drawString(String.valueOf(tick), 6, y + 4);
            }

            int idealY = plotY + plotH - (int) Math.round(0.85 * plotH);
            Stroke oldStroke = g2.getStroke();
            g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 4f}, 0f));
            g2.setColor(Theme.SEMANTIC_SUCCESS);
            g2.drawLine(plotX, idealY, plotX + plotW, idealY);
            g2.setStroke(oldStroke);

            int n = riwayatList.size();
            int[] xs = new int[n];
            int[] ys = new int[n];
            for (int i = 0; i < n; i++) {
                xs[i] = plotX + (n == 1 ? plotW / 2 : (int) Math.round(i * (plotW / (double) (n - 1))));
                int skor = riwayatList.get(i).getSkorKesehatan();
                ys[i] = plotY + plotH - (int) Math.round((skor / 100.0) * plotH);
            }

            if (n > 1) {
                Path2D area = new Path2D.Float();
                area.moveTo(xs[0], plotY + plotH);
                for (int i = 0; i < n; i++) {
                    area.lineTo(xs[i], ys[i]);
                }
                area.lineTo(xs[n - 1], plotY + plotH);
                area.closePath();
                g2.setPaint(new GradientPaint(0, plotY, new Color(27, 67, 50, 48), 0, plotY + plotH, new Color(27, 67, 50, 4)));
                g2.fill(area);

                Path2D line = new Path2D.Float();
                line.moveTo(xs[0], ys[0]);
                for (int i = 1; i < n; i++) {
                    line.lineTo(xs[i], ys[i]);
                }
                g2.setColor(Theme.ACCENT_PINE);
                g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(line);
                g2.setStroke(oldStroke);
            }

            for (int i = 0; i < n; i++) {
                boolean hover = (i == hoveredIndex);
                g2.setColor(Color.WHITE);
                g2.fillOval(xs[i] - (hover ? 6 : 5), ys[i] - (hover ? 6 : 5), hover ? 12 : 10, hover ? 12 : 10);
                g2.setColor(Theme.ACCENT_PINE);
                g2.fillOval(xs[i] - (hover ? 4 : 3), ys[i] - (hover ? 4 : 3), hover ? 8 : 6, hover ? 8 : 6);

                String dateStr = riwayatList.get(i).getTanggal().format(SHORT_FMT);
                g2.setColor(Theme.INK_MUTED);
                g2.setFont(Theme.FONT_CAPTION);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(dateStr, xs[i] - fm.stringWidth(dateStr) / 2, plotY + plotH + 16);
            }

            if (hoveredIndex >= 0 && hoveredIndex < n) {
                RingkasanAnalisisHarian r = riwayatList.get(hoveredIndex);
                drawTooltip(g2, xs[hoveredIndex], ys[hoveredIndex],
                        r.getTanggal().format(SHORT_FMT) + " - Skor " + r.getSkorKesehatan(),
                        r.getStatusHarian());
            }
            g2.dispose();
        }
    }

    private class CalorieBarChart extends HoverableChart {
        @Override
        protected int getPlotX() {
            return 44;
        }

        @Override
        protected int getPlotRightPad() {
            return 18;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            if (riwayatList.isEmpty()) {
                g2.setColor(Theme.INK_MUTED);
                g2.setFont(Theme.FONT_SMALL);
                g2.drawString("Belum ada data kalori.", 20, getHeight() / 2);
                g2.dispose();
                return;
            }

            int plotX = getPlotX();
            int plotY = 18;
            int plotW = Math.max(80, getWidth() - plotX - getPlotRightPad());
            int plotH = Math.max(60, getHeight() - 48);

            double maxVal = 500.0;
            for (RingkasanAnalisisHarian r : riwayatList) {
                maxVal = Math.max(maxVal, Math.max(r.getKaloriNetto(), r.getTargetKalori()) * 1.15);
            }

            g2.setColor(Theme.BG_SUBTLE);
            g2.drawLine(plotX, plotY + plotH, plotX + plotW, plotY + plotH);

            double target = riwayatList.get(0).getTargetKalori();
            int targetY = plotY + plotH - (int) Math.round((target / maxVal) * plotH);
            Stroke old = g2.getStroke();
            g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{5f, 4f}, 0f));
            g2.setColor(Theme.SEMANTIC_ALERT);
            g2.drawLine(plotX, targetY, plotX + plotW, targetY);
            g2.setStroke(old);

            g2.setFont(Theme.FONT_CAPTION);
            g2.setColor(Theme.SEMANTIC_ALERT);
            g2.drawString(String.format("%,.0f", target), 4, Math.max(plotY + 10, targetY + 4));

            int n = riwayatList.size();
            int barW = Math.max(14, Math.min(28, plotW / Math.max(1, n * 2)));
            for (int i = 0; i < n; i++) {
                RingkasanAnalisisHarian r = riwayatList.get(i);
                int cx = plotX + (n == 1 ? plotW / 2 : (int) Math.round(i * (plotW / (double) (n - 1))));
                double val = Math.max(0, r.getKaloriNetto());
                int barH = (int) Math.round((val / maxVal) * plotH);
                int bx = cx - barW / 2;
                int by = plotY + plotH - barH;

                g2.setColor(i == hoveredIndex ? new Color(194, 65, 12) : Theme.CH_ENERGY);
                g2.fillRoundRect(bx, by, barW, Math.max(3, barH), 6, 6);

                String dateStr = r.getTanggal().format(SHORT_FMT);
                g2.setColor(Theme.INK_MUTED);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(dateStr, cx - fm.stringWidth(dateStr) / 2, plotY + plotH + 16);
            }

            if (hoveredIndex >= 0 && hoveredIndex < n) {
                RingkasanAnalisisHarian r = riwayatList.get(hoveredIndex);
                int cx = plotX + (n == 1 ? plotW / 2 : (int) Math.round(hoveredIndex * (plotW / (double) (n - 1))));
                int barH = (int) Math.round((Math.max(0, r.getKaloriNetto()) / maxVal) * plotH);
                drawTooltip(g2, cx, plotY + plotH - barH,
                        String.format("%s - Netto %,.0f kkal", r.getTanggal().format(SHORT_FMT), r.getKaloriNetto()),
                        String.format("Masuk %,.0f | Bakar %,.0f", r.getKaloriMasuk(), r.getKaloriKeluar()));
            }
            g2.dispose();
        }
    }

    private static final class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column
        ) {
            String status = value == null ? "-" : value.toString();
            Color bg = Theme.SEMANTIC_ALERT_SOFT;
            Color fg = Theme.SEMANTIC_ALERT;
            if ("Sangat Sehat".equals(status)) {
                bg = Theme.SEMANTIC_SUCCESS_SOFT;
                fg = Theme.SEMANTIC_SUCCESS;
            } else if ("Cukup Baik".equals(status)) {
                bg = Theme.ACCENT_PINE_SOFT;
                fg = Theme.ACCENT_PINE;
            } else if ("Perlu Perbaikan".equals(status)) {
                bg = Theme.SEMANTIC_WARNING_SOFT;
                fg = Theme.SEMANTIC_WARNING;
            }

            JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 9));
            wrap.setBackground(isSelected ? tbl.getSelectionBackground() : Theme.BG_SURFACE);
            RoundedPanel pill = new RoundedPanel(999, bg, null);
            pill.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
            pill.setLayout(new BorderLayout());
            JLabel lbl = new JLabel(status);
            lbl.setFont(Theme.FONT_CAPTION);
            lbl.setForeground(fg);
            pill.add(lbl, BorderLayout.CENTER);
            wrap.add(pill);
            return wrap;
        }
    }
}
