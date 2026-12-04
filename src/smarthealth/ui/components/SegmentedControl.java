package smarthealth.ui.components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JPanel;
import smarthealth.ui.Theme;

/**
 * Kontrol segmen horizontal berlatar subtle dengan pill aktif putih untuk memilih opsi secara visual.
 */
public class SegmentedControl extends JPanel {

    private final List<String> keys = new ArrayList<>();
    private final List<JButton> buttons = new ArrayList<>();
    private int selectedIndex = 0;
    private Consumer<String> onSelect;

    public SegmentedControl() {
        setOpaque(false);
        setLayout(new GridLayout(1, 0, 4, 0));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
    }

    public void addOption(String key, String label, Icon icon) {
        final int idx = keys.size();
        keys.add(key);

        JButton btn = new JButton(label, icon) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = (idx == selectedIndex);
                if (active) {
                    g2.setColor(Color.WHITE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(Theme.BORDER_HAIRLINE);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(230, 234, 238));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(Theme.FONT_SMALL_BOLD);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setRolloverEnabled(true);
        btn.setIconTextGap(6);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
        btn.addActionListener(e -> setSelectedKey(key, true));

        buttons.add(btn);
        add(btn);
        updateButtonStyles();
    }

    public void setOnSelect(Consumer<String> onSelect) {
        this.onSelect = onSelect;
    }

    public String getSelectedKey() {
        if (keys.isEmpty()) {
            return "";
        }
        return keys.get(selectedIndex);
    }

    public void setSelectedKey(String key, boolean notify) {
        int idx = keys.indexOf(key);
        if (idx >= 0) {
            selectedIndex = idx;
            updateButtonStyles();
            repaint();
            if (notify && onSelect != null) {
                onSelect.accept(key);
            }
        }
    }

    private void updateButtonStyles() {
        for (int i = 0; i < buttons.size(); i++) {
            JButton b = buttons.get(i);
            boolean active = (i == selectedIndex);
            b.setForeground(active ? Theme.ACCENT_PINE : Theme.INK_SECONDARY);
            b.setFont(active ? Theme.FONT_SMALL_BOLD : Theme.FONT_SMALL);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.BG_SUBTLE);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g2.setColor(Theme.BORDER_HAIRLINE);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        g2.dispose();
        super.paintComponent(g);
    }
}
