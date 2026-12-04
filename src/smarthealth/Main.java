package smarthealth;

import java.awt.Color;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import smarthealth.ui.MainFrame;
import smarthealth.ui.Theme;

/**
 * Titik masuk aplikasi desktop SmartHealthLife dengan FlatLaf & tema Nordic Biometric Studio.
 */
public class Main {

    public static void main(String[] args) {
        setupLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }

    public static void setupLookAndFeel() {
        try {
            Class<?> flatLaf = Class.forName("com.formdev.flatlaf.FlatLightLaf");
            flatLaf.getMethod("setup").invoke(null);

            UIManager.put("Component.arc", 10);
            UIManager.put("Button.arc", 10);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("Component.focusColor", Theme.ACCENT_PINE);
            UIManager.put("Component.borderColor", Theme.BORDER_STRONG);
            UIManager.put("TextField.background", Color.WHITE);
            UIManager.put("ComboBox.background", Color.WHITE);
            UIManager.put("ScrollBar.width", 8);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.showButtons", false);
            UIManager.put("ScrollBar.track", Theme.BG_CANVAS);
            UIManager.put("ScrollBar.thumb", new Color(203, 213, 225));
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.gridColor", new Color(241, 243, 245));
            UIManager.put("defaultFont", Theme.FONT_BODY);
            return;
        } catch (Throwable ignored) {
        }

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            UIManager.put("defaultFont", Theme.FONT_BODY);
        } catch (Exception ignored) {
        }
    }
}
