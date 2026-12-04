package smarthealth.ui.components;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import smarthealth.ui.Theme;

/**
 * Indikator spektrum BMI horizontal (15-35) menampilkan posisi pengguna terhadap batas kategori.
 */
public class BmiSpectrumBar extends JPanel {

    private double bmi = 22.0;

    public BmiSpectrumBar() {
        setOpaque(false);
        setPreferredSize(new Dimension(320, 48));
        setMinimumSize(new Dimension(240, 48));
    }

    public void setBmi(double bmi) {
        this.bmi = bmi;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int padX = 6;
        int barW = Math.max(120, getWidth() - padX * 2);
        int barY = 14;
        int barH = 10;

        // Rentang 15..35 (span 20)
        // Kurus: 15-18.5 (3.5/20), Normal: 18.5-25 (6.5/20), Berlebih: 25-30 (5/20), Obesitas: 30-35 (5/20)
        int w1 = (int) Math.round(barW * (3.5 / 20.0));
        int w2 = (int) Math.round(barW * (6.5 / 20.0));
        int w3 = (int) Math.round(barW * (5.0 / 20.0));
        int w4 = barW - w1 - w2 - w3;

        g2.setColor(new Color(96, 165, 250)); // Kurus
        g2.fillRoundRect(padX, barY, w1 + 4, barH, 8, 8);
        g2.setColor(Theme.SEMANTIC_SUCCESS); // Normal
        g2.fillRect(padX + w1, barY, w2, barH);
        g2.setColor(Theme.SEMANTIC_WARNING); // Berlebih
        g2.fillRect(padX + w1 + w2, barY, w3, barH);
        g2.setColor(Theme.SEMANTIC_ALERT); // Obesitas
        g2.fillRoundRect(padX + w1 + w2 + w3 - 4, barY, w4 + 4, barH, 8, 8);

        // Pin posisi BMI
        double clamped = Math.max(15.0, Math.min(35.0, bmi));
        int pinX = padX + (int) Math.round(((clamped - 15.0) / 20.0) * barW);
        g2.setColor(Color.WHITE);
        g2.fillOval(pinX - 7, barY - 2, 14, 14);
        g2.setColor(Theme.INK_PRIMARY);
        g2.fillOval(pinX - 4, barY + 1, 8, 8);

        // Label batas
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.setColor(Theme.INK_MUTED);
        FontMetrics fm = g2.getFontMetrics();
        int lblY = barY + barH + 14;
        g2.drawString("18.5", padX + w1 - fm.stringWidth("18.5") / 2, lblY);
        g2.drawString("25.0", padX + w1 + w2 - fm.stringWidth("25.0") / 2, lblY);
        g2.drawString("30.0", padX + w1 + w2 + w3 - fm.stringWidth("30.0") / 2, lblY);

        g2.dispose();
    }
}
