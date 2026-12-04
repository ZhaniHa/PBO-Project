package smarthealth.ui.components;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.Timer;
import smarthealth.ui.Theme;

/**
 * Banner notifikasi inline untuk validasi form atau umpan balik aksi tanpa pop-up.
 */
public class InlineBanner extends RoundedPanel {

    private final JLabel lblMessage = new JLabel();
    private Timer autoHideTimer;

    public InlineBanner() {
        super(10, Theme.BG_SUBTLE, Theme.BORDER_HAIRLINE);
        setLayout(new BorderLayout(8, 0));
        setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        lblMessage.setFont(Theme.FONT_SMALL_BOLD);
        add(lblMessage, BorderLayout.CENTER);
        setVisible(false);
    }

    public void showSuccess(String message) {
        stopTimer();
        setFillColor(Theme.SEMANTIC_SUCCESS_SOFT);
        setBorderColor(new Color(134, 239, 172));
        lblMessage.setForeground(Theme.SEMANTIC_SUCCESS);
        lblMessage.setIcon(VectorIcons.create(VectorIcons.Kind.CHECK, 15, Theme.SEMANTIC_SUCCESS));
        lblMessage.setText("<html><body style='width:290px'>" + escape(message) + "</body></html>");
        setVisible(true);
        revalidate();
        repaint();

        autoHideTimer = new Timer(3500, e -> clear());
        autoHideTimer.setRepeats(false);
        autoHideTimer.start();
    }

    public void showError(String message) {
        stopTimer();
        setFillColor(Theme.SEMANTIC_ALERT_SOFT);
        setBorderColor(new Color(252, 165, 165));
        lblMessage.setForeground(Theme.SEMANTIC_ALERT);
        lblMessage.setIcon(VectorIcons.create(VectorIcons.Kind.ALERT, 15, Theme.SEMANTIC_ALERT));
        lblMessage.setText("<html><body style='width:290px'>" + escape(message) + "</body></html>");
        setVisible(true);
        revalidate();
        repaint();
    }

    public void clear() {
        stopTimer();
        setVisible(false);
        revalidate();
        repaint();
    }

    private void stopTimer() {
        if (autoHideTimer != null && autoHideTimer.isRunning()) {
            autoHideTimer.stop();
        }
    }

    private String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
