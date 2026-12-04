package smarthealth.ui.components;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/**
 * Kumpulan ikon vektor anti-aliased Graphics2D dengan ketebalan garis seragam (tanpa emoji).
 */
public final class VectorIcons {

    private VectorIcons() {
    }

    public enum Kind {
        DASHBOARD,
        ACTIVITY,
        TREND,
        PROFILE,
        FLAME,
        UTENSILS,
        DROPLET,
        MOON,
        PLUS,
        REFRESH,
        CHEVRON_LEFT,
        CHEVRON_RIGHT,
        CHECK,
        ALERT
    }

    public static Icon create(Kind kind, int size, Color color) {
        return new VectorIcon(kind, size, color);
    }

    private static final class VectorIcon implements Icon {
        private final Kind kind;
        private final int size;
        private final Color color;

        private VectorIcon(Kind kind, int size, Color color) {
            this.kind = kind;
            this.size = size;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);

            float s = size;
            float stroke = Math.max(1.5f, s * 0.1f);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (kind) {
                case DASHBOARD -> {
                    float pad = s * 0.14f;
                    float box = s * 0.30f;
                    float gap = s - pad * 2 - box;
                    g2.draw(new RoundRectangle2D.Float(pad, pad, box, box, 3, 3));
                    g2.draw(new RoundRectangle2D.Float(pad + gap, pad, box, box, 3, 3));
                    g2.draw(new RoundRectangle2D.Float(pad, pad + gap, box, box, 3, 3));
                    g2.draw(new RoundRectangle2D.Float(pad + gap, pad + gap, box, box, 3, 3));
                }
                case ACTIVITY -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(s * 0.10f, s * 0.55f);
                    p.lineTo(s * 0.30f, s * 0.55f);
                    p.lineTo(s * 0.42f, s * 0.20f);
                    p.lineTo(s * 0.58f, s * 0.80f);
                    p.lineTo(s * 0.70f, s * 0.48f);
                    p.lineTo(s * 0.90f, s * 0.48f);
                    g2.draw(p);
                }
                case TREND -> {
                    Path2D axis = new Path2D.Float();
                    axis.moveTo(s * 0.14f, s * 0.16f);
                    axis.lineTo(s * 0.14f, s * 0.84f);
                    axis.lineTo(s * 0.88f, s * 0.84f);
                    g2.draw(axis);

                    Path2D line = new Path2D.Float();
                    line.moveTo(s * 0.24f, s * 0.68f);
                    line.lineTo(s * 0.44f, s * 0.46f);
                    line.lineTo(s * 0.62f, s * 0.56f);
                    line.lineTo(s * 0.84f, s * 0.26f);
                    g2.draw(line);
                }
                case PROFILE -> {
                    float r = s * 0.18f;
                    g2.draw(new Ellipse2D.Float(s * 0.5f - r, s * 0.16f, r * 2, r * 2));
                    g2.draw(new Arc2D.Float(s * 0.20f, s * 0.58f, s * 0.60f, s * 0.42f, 0, 180, Arc2D.OPEN));
                }
                case FLAME -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(s * 0.52f, s * 0.12f);
                    p.curveTo(s * 0.82f, s * 0.40f, s * 0.82f, s * 0.84f, s * 0.50f, s * 0.88f);
                    p.curveTo(s * 0.18f, s * 0.84f, s * 0.20f, s * 0.48f, s * 0.36f, s * 0.36f);
                    p.curveTo(s * 0.36f, s * 0.48f, s * 0.46f, s * 0.52f, s * 0.52f, s * 0.12f);
                    g2.draw(p);
                }
                case UTENSILS -> {
                    // Fork left + knife right
                    g2.draw(new Line2D.Float(s * 0.32f, s * 0.15f, s * 0.32f, s * 0.86f));
                    g2.draw(new Line2D.Float(s * 0.22f, s * 0.15f, s * 0.22f, s * 0.40f));
                    g2.draw(new Line2D.Float(s * 0.42f, s * 0.15f, s * 0.42f, s * 0.40f));
                    g2.draw(new Line2D.Float(s * 0.22f, s * 0.40f, s * 0.42f, s * 0.40f));
                    g2.draw(new Line2D.Float(s * 0.68f, s * 0.15f, s * 0.68f, s * 0.86f));
                    g2.draw(new Arc2D.Float(s * 0.58f, s * 0.15f, s * 0.20f, s * 0.36f, 270, 180, Arc2D.OPEN));
                }
                case DROPLET -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(s * 0.50f, s * 0.14f);
                    p.curveTo(s * 0.80f, s * 0.48f, s * 0.80f, s * 0.86f, s * 0.50f, s * 0.86f);
                    p.curveTo(s * 0.20f, s * 0.86f, s * 0.20f, s * 0.48f, s * 0.50f, s * 0.14f);
                    g2.draw(p);
                }
                case MOON -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(s * 0.62f, s * 0.16f);
                    p.curveTo(s * 0.24f, s * 0.20f, s * 0.20f, s * 0.78f, s * 0.64f, s * 0.84f);
                    p.curveTo(s * 0.44f, s * 0.74f, s * 0.42f, s * 0.30f, s * 0.62f, s * 0.16f);
                    g2.draw(p);
                }
                case PLUS -> {
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.20f, s * 0.50f, s * 0.80f));
                    g2.draw(new Line2D.Float(s * 0.20f, s * 0.50f, s * 0.80f, s * 0.50f));
                }
                case REFRESH -> {
                    g2.draw(new Arc2D.Float(s * 0.18f, s * 0.18f, s * 0.64f, s * 0.64f, 40, 290, Arc2D.OPEN));
                    Path2D arrow = new Path2D.Float();
                    arrow.moveTo(s * 0.62f, s * 0.20f);
                    arrow.lineTo(s * 0.80f, s * 0.22f);
                    arrow.lineTo(s * 0.76f, s * 0.40f);
                    g2.draw(arrow);
                }
                case CHEVRON_LEFT -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(s * 0.62f, s * 0.22f);
                    p.lineTo(s * 0.34f, s * 0.50f);
                    p.lineTo(s * 0.62f, s * 0.78f);
                    g2.draw(p);
                }
                case CHEVRON_RIGHT -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(s * 0.38f, s * 0.22f);
                    p.lineTo(s * 0.66f, s * 0.50f);
                    p.lineTo(s * 0.38f, s * 0.78f);
                    g2.draw(p);
                }
                case CHECK -> {
                    Path2D p = new Path2D.Float();
                    p.moveTo(s * 0.20f, s * 0.52f);
                    p.lineTo(s * 0.42f, s * 0.74f);
                    p.lineTo(s * 0.82f, s * 0.28f);
                    g2.draw(p);
                }
                case ALERT -> {
                    g2.draw(new Ellipse2D.Float(s * 0.14f, s * 0.14f, s * 0.72f, s * 0.72f));
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.32f, s * 0.50f, s * 0.56f));
                    g2.draw(new Line2D.Float(s * 0.50f, s * 0.68f, s * 0.50f, s * 0.70f));
                }
            }
            g2.dispose();
        }
    }
}
