package smarthealth.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import smarthealth.ui.components.RoundedPanel;

/**
 * Sistem token desain "Nordic Biometric Studio" untuk SmartHealthLife.
 */
public final class Theme {

    // Permukaan & Garis Struktural
    public static final Color BG_CANVAS = new Color(246, 247, 249);      // #F6F7F9
    public static final Color BG_SURFACE = Color.WHITE;                  // #FFFFFF
    public static final Color BG_SUBTLE = new Color(241, 243, 245);      // #F1F3F5
    public static final Color BORDER_HAIRLINE = new Color(228, 231, 236);// #E4E7EC
    public static final Color BORDER_STRONG = new Color(208, 213, 221);  // #D0D5DD

    // Tipografi Ink
    public static final Color INK_PRIMARY = new Color(17, 24, 39);       // #111827
    public static final Color INK_SECONDARY = new Color(82, 88, 102);    // #525866
    public static final Color INK_MUTED = new Color(118, 126, 140);      // #767E8C

    // Aksen Utama (Deep Botanical Pine)
    public static final Color ACCENT_PINE = new Color(27, 67, 50);       // #1B4332
    public static final Color ACCENT_PINE_HOVER = new Color(20, 51, 38); // #143326
    public static final Color ACCENT_PINE_SOFT = new Color(237, 244, 240);// #EDF4F0

    // Kanal Data Biometrik
    public static final Color CH_ENERGY = new Color(217, 93, 57);        // #D95D39
    public static final Color CH_ENERGY_SOFT = new Color(253, 241, 237); // #FDF1ED
    public static final Color CH_HYDRATION = new Color(37, 99, 235);     // #2563EB
    public static final Color CH_HYDRATION_SOFT = new Color(239, 246, 255);// #EFF6FF
    public static final Color CH_REST = new Color(91, 75, 138);          // #5B4B8A
    public static final Color CH_REST_SOFT = new Color(243, 241, 250);   // #F3F1FA

    // Semantik Status
    public static final Color SEMANTIC_SUCCESS = new Color(21, 128, 61); // #15803D
    public static final Color SEMANTIC_SUCCESS_SOFT = new Color(240, 253, 244);
    public static final Color SEMANTIC_WARNING = new Color(180, 83, 9);  // #B45309
    public static final Color SEMANTIC_WARNING_SOFT = new Color(255, 251, 235);
    public static final Color SEMANTIC_ALERT = new Color(200, 30, 30);   // #C81E1E
    public static final Color SEMANTIC_ALERT_SOFT = new Color(254, 242, 242);

    // Tipografi (Bahnschrift untuk metrik & heading, Segoe UI untuk teks operasional)
    public static final Font FONT_HERO_NUM = new Font("Bahnschrift", Font.BOLD, 42);
    public static final Font FONT_KPI_NUM = new Font("Bahnschrift", Font.BOLD, 24);
    public static final Font FONT_PAGE_TITLE = new Font("Bahnschrift", Font.BOLD, 22);
    public static final Font FONT_SECTION = new Font("Bahnschrift", Font.BOLD, 15);
    public static final Font FONT_BRAND = new Font("Bahnschrift", Font.BOLD, 17);

    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_CAPTION = new Font("Segoe UI", Font.PLAIN, 11);

    private Theme() {
    }

    public static RoundedPanel createSurfaceCard(int padV, int padH) {
        RoundedPanel panel = new RoundedPanel(14, BG_SURFACE, BORDER_HAIRLINE);
        panel.setBorder(BorderFactory.createEmptyBorder(padV, padH, padV, padH));
        return panel;
    }

    public static RoundedPanel createSurfaceCard() {
        return createSurfaceCard(18, 20);
    }

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, null, ACCENT_PINE, Color.WHITE, ACCENT_PINE_HOVER, ACCENT_PINE);
    }

    public static JButton createPrimaryButton(String text, Icon icon) {
        return createStyledButton(text, icon, ACCENT_PINE, Color.WHITE, ACCENT_PINE_HOVER, ACCENT_PINE);
    }

    public static JButton createSecondaryButton(String text) {
        return createStyledButton(text, null, BG_SURFACE, INK_PRIMARY, BG_SUBTLE, BORDER_STRONG);
    }

    public static JButton createSecondaryButton(String text, Icon icon) {
        return createStyledButton(text, icon, BG_SURFACE, INK_PRIMARY, BG_SUBTLE, BORDER_STRONG);
    }

    public static JButton createDangerOutlineButton(String text) {
        return createStyledButton(text, null, BG_SURFACE, SEMANTIC_ALERT, SEMANTIC_ALERT_SOFT, new Color(252, 165, 165));
    }

    private static JButton createStyledButton(
            String text,
            Icon icon,
            Color bg,
            Color fg,
            Color hoverBg,
            Color borderColor
    ) {
        JButton btn = new JButton(text, icon) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = !isEnabled()
                        ? BG_SUBTLE
                        : (getModel().isPressed() || getModel().isRollover() ? hoverBg : bg);
                Color stroke = !isEnabled() ? BORDER_HAIRLINE : borderColor;

                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(stroke);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BODY_BOLD);
        btn.setForeground(fg);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setIconTextGap(7);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return btn;
    }

    public static JLabel createSectionHeading(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SECTION);
        lbl.setForeground(INK_PRIMARY);
        return lbl;
    }

    public static void styleModernTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(INK_PRIMARY);
        table.setBackground(BG_SURFACE);
        table.setRowHeight(42);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BG_SUBTLE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(ACCENT_PINE_SOFT);
        table.setSelectionForeground(INK_PRIMARY);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setFont(FONT_SMALL_BOLD);
        table.getTableHeader().setForeground(INK_SECONDARY);
        table.getTableHeader().setBackground(BG_SUBTLE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column
            ) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                lbl.setFont(FONT_BODY);
                if (!isSelected) {
                    lbl.setBackground(BG_SURFACE);
                    lbl.setForeground(INK_PRIMARY);
                }
                String text = (value == null) ? "" : value.toString();
                lbl.setToolTipText(text.isEmpty() ? null : text);
                return lbl;
            }
        });
    }
}
