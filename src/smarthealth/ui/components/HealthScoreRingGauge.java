package smarthealth.ui.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import javax.swing.JPanel;
import smarthealth.ui.Theme;

/**
 * Gauge busur 270 derajat anti-aliased sebagai titik fokus utama skor kesehatan harian.
 */
public class HealthScoreRingGauge extends JPanel {

    private int skor = 0;
    private String statusText = "Belum ada data";

    public HealthScoreRingGauge() {
        setOpaque(false);
        setPreferredSize(new Dimension(210, 200));
        setMinimumSize(new Dimension(180, 175));
    }

    public void setScore(int skor, String statusText) {
        this.skor = Math.max(0, Math.min(100, skor));
        this.statusText = (statusText == null || statusText.isEmpty()) ? "-" : statusText;
        repaint();
    }

    private Color resolveArcColor() {
        if (skor >= 85) {
            return Theme.SEMANTIC_SUCCESS;
        }
        if (skor >= 65) {
            return Theme.ACCENT_PINE;
        }
        if (skor >= 45) {
            return Theme.SEMANTIC_WARNING;
        }
        return Theme.SEMANTIC_ALERT;
    }

    private Color resolvePillBg() {
        if (skor >= 85) {
            return Theme.SEMANTIC_SUCCESS_SOFT;
        }
        if (skor >= 65) {
            return Theme.ACCENT_PINE_SOFT;
        }
        if (skor >= 45) {
            return Theme.SEMANTIC_WARNING_SOFT;
        }
        return Theme.SEMANTIC_ALERT_SOFT;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int w = getWidth();
        int h = getHeight();
        int diameter = Math.min(w - 28, h - 36);
        diameter = Math.max(110, diameter);
        int x = (w - diameter) / 2;
        int y = 10;

        float strokeW = Math.max(11f, diameter * 0.085f);
        g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Track 270 derajat (start 225, sweep -270)
        g2.setColor(new Color(232, 236, 239));
        g2.draw(new Arc2D.Float(x, y, diameter, diameter, 225, -270, Arc2D.OPEN));

        // Active progress arc
        Color arcColor = resolveArcColor();
        if (skor > 0) {
            float sweep = -(270.0f * skor / 100.0f);
            g2.setColor(arcColor);
            g2.draw(new Arc2D.Float(x, y, diameter, diameter, 225f, sweep, Arc2D.OPEN));
        }

        // Angka skor tengah
        String scoreStr = String.valueOf(skor);
        g2.setFont(Theme.FONT_HERO_NUM);
        g2.setColor(Theme.INK_PRIMARY);
        FontMetrics fmScore = g2.getFontMetrics();
        int cx = x + diameter / 2;
        int cy = y + diameter / 2;
        g2.drawString(scoreStr, cx - fmScore.stringWidth(scoreStr) / 2, cy + 4);

        // Label "/ 100"
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.setColor(Theme.INK_MUTED);
        String outOf = "dari 100";
        FontMetrics fmOut = g2.getFontMetrics();
        g2.drawString(outOf, cx - fmOut.stringWidth(outOf) / 2, cy + 23);

        // Status pill di bagian bawah busur terbuka
        g2.setFont(Theme.FONT_SMALL_BOLD);
        FontMetrics fmStatus = g2.getFontMetrics();
        int pillW = fmStatus.stringWidth(statusText) + 22;
        int pillH = 24;
        int pillX = cx - pillW / 2;
        int pillY = y + diameter - 16;

        g2.setColor(resolvePillBg());
        g2.fillRoundRect(pillX, pillY, pillW, pillH, 999, 999);
        g2.setColor(arcColor);
        g2.drawString(statusText, pillX + 11, pillY + 16);

        g2.dispose();
    }
}
