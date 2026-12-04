package smarthealth.ui.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import smarthealth.ui.Theme;

/**
 * Bullet/progress track bar ramping (8px) dengan label kiri dan nilai aktual/target rata kanan.
 */
public class MetricTrackBar extends JPanel {

    private final JLabel lblTitle = new JLabel();
    private final JLabel lblValue = new JLabel("-");
    private final TrackCanvas trackCanvas = new TrackCanvas();

    private double ratio = 0.0;
    private Color fillColor = Theme.ACCENT_PINE;

    public MetricTrackBar(String title, Icon icon, Color fillColor) {
        this.fillColor = fillColor;
        setOpaque(false);
        setLayout(new BorderLayout(0, 6));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        lblTitle.setText(title);
        lblTitle.setFont(Theme.FONT_BODY_BOLD);
        lblTitle.setForeground(Theme.INK_PRIMARY);
        if (icon != null) {
            lblTitle.setIcon(icon);
            lblTitle.setIconTextGap(7);
        }

        lblValue.setFont(Theme.FONT_SMALL_BOLD);
        lblValue.setForeground(Theme.INK_SECONDARY);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(lblTitle, BorderLayout.WEST);
        top.add(lblValue, BorderLayout.EAST);

        trackCanvas.setPreferredSize(new Dimension(100, 10));
        add(top, BorderLayout.NORTH);
        add(trackCanvas, BorderLayout.CENTER);
    }

    public void setProgress(double actual, double target, String formattedValue) {
        this.ratio = (target <= 0) ? 0.0 : Math.max(0.0, Math.min(1.0, actual / target));
        this.lblValue.setText(formattedValue);
        trackCanvas.repaint();
    }

    private class TrackCanvas extends JPanel {
        TrackCanvas() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = 8;
            int y = (getHeight() - h) / 2;

            g2.setColor(new Color(232, 236, 239));
            g2.fillRoundRect(0, y, w, h, h, h);

            int fillW = (int) Math.round(w * ratio);
            if (fillW > 0) {
                fillW = Math.max(h, fillW);
                g2.setColor(fillColor);
                g2.fillRoundRect(0, y, Math.min(w, fillW), h, h, h);
            }
            g2.dispose();
        }
    }
}
