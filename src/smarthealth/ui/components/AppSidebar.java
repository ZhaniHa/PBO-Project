package smarthealth.ui.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import smarthealth.model.Pengguna;
import smarthealth.ui.Theme;

/**
 * Sidebar navigasi tetap dengan ikon vektor custom, pemilih pengguna aktif, dan status MySQL.
 */
public class AppSidebar extends JPanel {

    public static final String NAV_DASHBOARD = "DASHBOARD";
    public static final String NAV_AKTIVITAS = "AKTIVITAS";
    public static final String NAV_RIWAYAT = "RIWAYAT";
    public static final String NAV_PROFIL = "PROFIL";

    private final Map<String, NavItemButton> navButtons = new LinkedHashMap<>();
    private final JComboBox<Pengguna> cbPengguna = new JComboBox<>();
    private final JLabel lblDbDot = new JLabel();
    private final JLabel lblDbText = new JLabel("Memeriksa MySQL...");
    private final JButton btnRefresh = Theme.createSecondaryButton("Sinkronkan", VectorIcons.create(VectorIcons.Kind.REFRESH, 14, Theme.INK_PRIMARY));

    private String activeKey = NAV_DASHBOARD;
    private Consumer<String> onNavigate;

    public AppSidebar(Consumer<String> onNavigate) {
        this.onNavigate = onNavigate;
        setPreferredSize(new Dimension(238, 0));
        setBackground(Theme.BG_SURFACE);
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER_HAIRLINE));
        setLayout(new BorderLayout());

        add(buildBrandHeader(), BorderLayout.NORTH);
        add(buildNavList(), BorderLayout.CENTER);
        add(buildSidebarFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildBrandHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(20, 18, 18, 18));

        JPanel mark = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.ACCENT_PINE);
                g2.fillRoundRect(0, 0, 34, 34, 10, 10);
                VectorIcons.create(VectorIcons.Kind.ACTIVITY, 20, Color.WHITE).paintIcon(this, g2, 7, 7);
                g2.dispose();
            }
        };
        mark.setOpaque(false);
        mark.setPreferredSize(new Dimension(34, 34));

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("SmartHealthLife");
        title.setFont(Theme.FONT_BRAND);
        title.setForeground(Theme.INK_PRIMARY);
        JLabel sub = new JLabel("Jurnal kesehatan harian");
        sub.setFont(Theme.FONT_CAPTION);
        sub.setForeground(Theme.INK_MUTED);
        textCol.add(title);
        textCol.add(sub);

        header.add(mark, BorderLayout.WEST);
        header.add(textCol, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildNavList() {
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(BorderFactory.createEmptyBorder(6, 12, 12, 12));

        addNavButton(list, NAV_DASHBOARD, "Ringkasan", VectorIcons.Kind.DASHBOARD);
        list.add(Box.createVerticalStrut(4));
        addNavButton(list, NAV_AKTIVITAS, "Aktivitas", VectorIcons.Kind.ACTIVITY);
        list.add(Box.createVerticalStrut(4));
        addNavButton(list, NAV_RIWAYAT, "Tren 7 hari", VectorIcons.Kind.TREND);
        list.add(Box.createVerticalStrut(4));
        addNavButton(list, NAV_PROFIL, "Profil & target", VectorIcons.Kind.PROFILE);
        list.add(Box.createVerticalGlue());
        return list;
    }

    private void addNavButton(JPanel list, String key, String label, VectorIcons.Kind iconKind) {
        NavItemButton btn = new NavItemButton(key, label, iconKind);
        btn.addActionListener(e -> {
            selectNav(key);
            if (onNavigate != null) {
                onNavigate.accept(key);
            }
        });
        navButtons.put(key, btn);
        list.add(btn);
    }

    private JPanel buildSidebarFooter() {
        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(14, 16, 16, 16)
        ));

        JLabel lblUser = new JLabel("Pengguna aktif");
        lblUser.setFont(Theme.FONT_SMALL_BOLD);
        lblUser.setForeground(Theme.INK_SECONDARY);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        cbPengguna.setFont(Theme.FONT_SMALL);
        cbPengguna.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        cbPengguna.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel statusRow = new JPanel(new BorderLayout(8, 0));
        statusRow.setOpaque(false);
        statusRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        statusRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblDbDot.setPreferredSize(new Dimension(10, 10));
        lblDbText.setFont(Theme.FONT_CAPTION);
        lblDbText.setForeground(Theme.INK_SECONDARY);
        statusRow.add(lblDbDot, BorderLayout.WEST);
        statusRow.add(lblDbText, BorderLayout.CENTER);

        btnRefresh.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnRefresh.setAlignmentX(Component.LEFT_ALIGNMENT);

        footer.add(lblUser);
        footer.add(Box.createVerticalStrut(6));
        footer.add(cbPengguna);
        footer.add(Box.createVerticalStrut(12));
        footer.add(statusRow);
        footer.add(Box.createVerticalStrut(10));
        footer.add(btnRefresh);
        return footer;
    }

    public void selectNav(String key) {
        if (!navButtons.containsKey(key)) {
            return;
        }
        this.activeKey = key;
        for (NavItemButton b : navButtons.values()) {
            b.setActive(b.key.equals(key));
        }
    }

    public JComboBox<Pengguna> getPenggunaCombo() {
        return cbPengguna;
    }

    public JButton getRefreshButton() {
        return btnRefresh;
    }

    public void setDatabaseOnline(boolean online) {
        Color dotColor = online ? Theme.SEMANTIC_SUCCESS : Theme.SEMANTIC_ALERT;
        lblDbDot.setIcon(new javax.swing.Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(dotColor);
                g2.fillOval(x, y + 1, 8, 8);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 10;
            }

            @Override
            public int getIconHeight() {
                return 10;
            }
        });
        lblDbText.setText(online ? "MySQL terhubung" : "MySQL terputus");
        lblDbText.setForeground(online ? Theme.INK_SECONDARY : Theme.SEMANTIC_ALERT);
    }

    private static final class NavItemButton extends JButton {
        private final String key;
        private final VectorIcons.Kind iconKind;
        private boolean active;

        private NavItemButton(String key, String label, VectorIcons.Kind iconKind) {
            super(label);
            this.key = key;
            this.iconKind = iconKind;
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setIconTextGap(10);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(210, 40));
            setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 12));
            setActive(NAV_DASHBOARD.equals(key));
        }

        private void setActive(boolean active) {
            this.active = active;
            setFont(active ? Theme.FONT_BODY_BOLD : Theme.FONT_BODY);
            setForeground(active ? Theme.ACCENT_PINE : Theme.INK_SECONDARY);
            setIcon(VectorIcons.create(iconKind, 17, active ? Theme.ACCENT_PINE : Theme.INK_MUTED));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(Theme.ACCENT_PINE_SOFT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Theme.ACCENT_PINE);
                g2.fillRoundRect(0, 7, 4, getHeight() - 14, 4, 4);
            } else if (getModel().isRollover()) {
                g2.setColor(Theme.BG_SUBTLE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
