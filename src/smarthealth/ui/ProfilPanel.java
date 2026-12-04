package smarthealth.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import smarthealth.exception.DataKesehatanTidakValidException;
import smarthealth.exception.DatabaseOperationException;
import smarthealth.model.JenisKelamin;
import smarthealth.model.JenisTarget;
import smarthealth.model.Pengguna;
import smarthealth.model.StrategiTarget;
import smarthealth.model.TingkatAktivitas;
import smarthealth.repository.PenggunaRepository;
import smarthealth.service.KalkulatorKesehatan;
import smarthealth.ui.components.BmiSpectrumBar;
import smarthealth.ui.components.InlineBanner;
import smarthealth.ui.components.RoundedPanel;

/**
 * Layar Profil & Target: editor profil dengan 3 kartu pilihan StrategiTarget visual,
 * spektrum BMI langsung, preview BMR/TDEE/Target kalori tanpa terpotong, dan tabel profil.
 */
public class ProfilPanel extends JPanel {

    private final PenggunaRepository penggunaRepo;
    private final KalkulatorKesehatan kalkulator;
    private final Consumer<Integer> onUsersChanged;

    private List<Pengguna> users = new ArrayList<>();
    private int selectedUserId = -1;
    private JenisTarget selectedTarget = JenisTarget.MENJAGA_BERAT;

    private final JTextField txtNama = new JTextField(18);
    private final JTextField txtUsia = new JTextField("20", 8);
    private final JComboBox<JenisKelamin> cbJenisKelamin = new JComboBox<>(JenisKelamin.values());
    private final JTextField txtBerat = new JTextField("68", 8);
    private final JTextField txtTinggi = new JTextField("172", 8);
    private final JComboBox<TingkatAktivitas> cbAktivitas = new JComboBox<>(TingkatAktivitas.values());

    private final Map<JenisTarget, StrategyCard> strategyCards = new LinkedHashMap<>();
    private final BmiSpectrumBar bmiBar = new BmiSpectrumBar();
    private final JLabel lblBmiHeadline = new JLabel("BMI 23.0 - Normal (Ideal)");
    private final JLabel lblBmrVal = new JLabel("1.660 kkal");
    private final JLabel lblTdeeVal = new JLabel("2.573 kkal");
    private final JLabel lblTargetVal = new JLabel("2.573 kkal");
    private final InlineBanner banner = new InlineBanner();

    private final JButton btnSimpan = Theme.createPrimaryButton("Tambah profil");
    private final JButton btnBaru = Theme.createSecondaryButton("Profil baru");
    private final JButton btnHapus = Theme.createDangerOutlineButton("Hapus");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"No", "Nama", "Usia", "Gender", "Berat", "Tinggi", "Aktivitas", "Target"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public ProfilPanel(PenggunaRepository penggunaRepo, KalkulatorKesehatan kalkulator, Consumer<Integer> onUsersChanged) {
        this.penggunaRepo = penggunaRepo;
        this.kalkulator = kalkulator;
        this.onUsersChanged = onUsersChanged;

        setBackground(Theme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 22, 24));
        setLayout(new BorderLayout(18, 0));

        add(buildEditorCard(), BorderLayout.WEST);
        add(buildUsersTableCard(), BorderLayout.CENTER);
        wireEvents();
    }

    private JPanel buildEditorCard() {
        RoundedPanel card = Theme.createSurfaceCard(20, 22);
        card.setPreferredSize(new Dimension(470, 0));
        card.setLayout(new BorderLayout(0, 12));
        card.add(Theme.createSectionHeading("Profil pengguna & target kesehatan"), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 0, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Nama lengkap", txtNama);
        addRow(form, gbc, 1, "Usia & gender", buildInlinePair(txtUsia, cbJenisKelamin));
        addRow(form, gbc, 2, "Berat (kg) & tinggi (cm)", buildInlinePair(txtBerat, txtTinggi));
        addRow(form, gbc, 3, "Tingkat aktivitas", cbAktivitas);

        body.add(form);
        body.add(Box.createVerticalStrut(10));

        JLabel lblStrategi = new JLabel("Pilih strategi target kalori");
        lblStrategi.setFont(Theme.FONT_SMALL_BOLD);
        lblStrategi.setForeground(Theme.INK_SECONDARY);
        lblStrategi.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(lblStrategi);
        body.add(Box.createVerticalStrut(6));

        JPanel strategyRow = new JPanel(new GridLayout(1, 3, 8, 0));
        strategyRow.setOpaque(false);
        strategyRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        strategyRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        addStrategyCard(strategyRow, JenisTarget.MENURUNKAN_BERAT, "Turunkan berat", "Defisit -500");
        addStrategyCard(strategyRow, JenisTarget.MENJAGA_BERAT, "Jaga berat", "Seimbang TDEE");
        addStrategyCard(strategyRow, JenisTarget.MENAIKKAN_BERAT, "Naikkan berat", "Surplus +400");
        body.add(strategyRow);
        body.add(Box.createVerticalStrut(12));

        // Panel spektrum BMI & kalkulasi langsung
        RoundedPanel calcBox = new RoundedPanel(12, Theme.BG_CANVAS, Theme.BORDER_HAIRLINE);
        calcBox.setLayout(new BorderLayout(0, 8));
        calcBox.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        calcBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 148));
        calcBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblBmiHeadline.setFont(Theme.FONT_BODY_BOLD);
        lblBmiHeadline.setForeground(Theme.INK_PRIMARY);
        calcBox.add(lblBmiHeadline, BorderLayout.NORTH);
        calcBox.add(bmiBar, BorderLayout.CENTER);

        JPanel metrics3 = new JPanel(new GridLayout(1, 3, 8, 0));
        metrics3.setOpaque(false);
        metrics3.add(buildMiniMetric("BMR harian", lblBmrVal, Theme.INK_PRIMARY));
        metrics3.add(buildMiniMetric("TDEE harian", lblTdeeVal, Theme.INK_PRIMARY));
        metrics3.add(buildMiniMetric("Target kalori", lblTargetVal, Theme.ACCENT_PINE));
        calcBox.add(metrics3, BorderLayout.SOUTH);

        body.add(calcBox);
        body.add(Box.createVerticalStrut(10));
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(banner);

        card.add(body, BorderLayout.CENTER);

        JPanel actions = new JPanel(new BorderLayout(8, 0));
        actions.setOpaque(false);
        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBtns.setOpaque(false);
        btnHapus.setEnabled(false);
        rightBtns.add(btnBaru);
        rightBtns.add(btnHapus);

        actions.add(btnSimpan, BorderLayout.CENTER);
        actions.add(rightBtns, BorderLayout.EAST);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildInlinePair(Component left, Component right) {
        JPanel p = new JPanel(new GridLayout(1, 2, 8, 0));
        p.setOpaque(false);
        if (left instanceof JTextField tf) {
            tf.setPreferredSize(new Dimension(90, 34));
        }
        if (right instanceof JTextField tf) {
            tf.setPreferredSize(new Dimension(90, 34));
        } else if (right instanceof JComboBox<?> cb) {
            cb.setPreferredSize(new Dimension(110, 34));
        }
        p.add(left);
        p.add(right);
        return p;
    }

    private void addRow(JPanel p, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.36;
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.INK_SECONDARY);
        p.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.64;
        if (comp instanceof JTextField tf) {
            tf.setPreferredSize(new Dimension(200, 34));
        } else if (comp instanceof JComboBox<?> cb) {
            cb.setPreferredSize(new Dimension(200, 34));
        }
        p.add(comp, gbc);
    }

    private void addStrategyCard(JPanel parent, JenisTarget target, String title, String desc) {
        StrategyCard card = new StrategyCard(target, title, desc);
        card.addActionListener(e -> selectStrategy(target));
        strategyCards.put(target, card);
        parent.add(card);
    }

    private void selectStrategy(JenisTarget target) {
        this.selectedTarget = target;
        for (StrategyCard sc : strategyCards.values()) {
            sc.setSelected(sc.target == target);
        }
        updatePreviewSilent();
    }

    private JPanel buildMiniMetric(String title, JLabel valLabel, Color valColor) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(Theme.FONT_CAPTION);
        t.setForeground(Theme.INK_MUTED);
        valLabel.setFont(Theme.FONT_BODY_BOLD);
        valLabel.setForeground(valColor);
        p.add(t, BorderLayout.NORTH);
        p.add(valLabel, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildUsersTableCard() {
        RoundedPanel card = Theme.createSurfaceCard(20, 22);
        card.setLayout(new BorderLayout(0, 12));
        card.add(Theme.createSectionHeading("Daftar profil terdaftar (klik baris untuk ubah)"), BorderLayout.NORTH);

        Theme.styleModernTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(36);
        table.getColumnModel().getColumn(0).setMaxWidth(42);
        table.getColumnModel().getColumn(1).setPreferredWidth(115);
        table.getColumnModel().getColumn(2).setPreferredWidth(44);
        table.getColumnModel().getColumn(2).setMaxWidth(50);
        table.getColumnModel().getColumn(3).setPreferredWidth(78);
        table.getColumnModel().getColumn(4).setPreferredWidth(62);
        table.getColumnModel().getColumn(5).setPreferredWidth(62);
        table.getColumnModel().getColumn(6).setPreferredWidth(76);
        table.getColumnModel().getColumn(7).setPreferredWidth(145);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_HAIRLINE, 1, true));
        scroll.getViewport().setBackground(Theme.BG_SURFACE);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void wireEvents() {
        btnSimpan.addActionListener(e -> handleSave());
        btnBaru.addActionListener(e -> resetForm());
        btnHapus.addActionListener(e -> handleDelete());

        cbJenisKelamin.addActionListener(e -> updatePreviewSilent());
        cbAktivitas.addActionListener(e -> updatePreviewSilent());

        DocumentListener liveDoc = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { updatePreviewSilent(); }
            @Override
            public void removeUpdate(DocumentEvent e) { updatePreviewSilent(); }
            @Override
            public void changedUpdate(DocumentEvent e) { updatePreviewSilent(); }
        };
        txtUsia.getDocument().addDocumentListener(liveDoc);
        txtBerat.getDocument().addDocumentListener(liveDoc);
        txtTinggi.getDocument().addDocumentListener(liveDoc);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < users.size()) {
                    populateForm(users.get(row));
                }
            }
        });
    }

    public void setUsers(List<Pengguna> users, Pengguna activeUser) {
        this.users = (users == null) ? new ArrayList<>() : users;
        tableModel.setRowCount(0);
        int no = 1;
        for (Pengguna u : this.users) {
            tableModel.addRow(new Object[]{
                no++,
                u.getNama(),
                u.getUsia(),
                u.getJenisKelamin().getLabel(),
                String.format("%.1f kg", u.getBeratKg()),
                String.format("%.0f cm", u.getTinggiCm()),
                formatAktivitasLabel(u.getTingkatAktivitas()),
                u.getStrategiTarget().getJenisTarget().getLabel()
            });
        }
        if (activeUser != null) {
            populateForm(activeUser);
        } else {
            resetForm();
        }
    }

    private String formatAktivitasLabel(TingkatAktivitas ta) {
        return switch (ta) {
            case SEDENTARY -> "Sangat jarang";
            case RINGAN -> "Ringan";
            case SEDANG -> "Sedang";
            case AKTIF -> "Aktif";
            case SANGAT_AKTIF -> "Sangat aktif";
        };
    }

    private void populateForm(Pengguna u) {
        selectedUserId = u.getId();
        txtNama.setText(u.getNama());
        txtUsia.setText(String.valueOf(u.getUsia()));
        cbJenisKelamin.setSelectedItem(u.getJenisKelamin());
        txtBerat.setText(String.valueOf(u.getBeratKg()));
        txtTinggi.setText(String.valueOf(u.getTinggiCm()));
        cbAktivitas.setSelectedItem(u.getTingkatAktivitas());
        selectStrategy(u.getStrategiTarget().getJenisTarget());
        btnSimpan.setText("Simpan perubahan");
        btnHapus.setEnabled(true);
        banner.clear();
    }

    private Pengguna buildPenggunaFromForm(int id) throws DataKesehatanTidakValidException {
        return new Pengguna(
                id,
                txtNama.getText(),
                Integer.parseInt(txtUsia.getText().trim()),
                (JenisKelamin) cbJenisKelamin.getSelectedItem(),
                Double.parseDouble(txtBerat.getText().trim()),
                Double.parseDouble(txtTinggi.getText().trim()),
                (TingkatAktivitas) cbAktivitas.getSelectedItem(),
                StrategiTarget.dariJenis(selectedTarget)
        );
    }

    private void updatePreviewSilent() {
        try {
            String nama = txtNama.getText().trim().isEmpty() ? "Preview" : txtNama.getText();
            Pengguna temp = new Pengguna(
                    0,
                    nama,
                    Integer.parseInt(txtUsia.getText().trim()),
                    (JenisKelamin) cbJenisKelamin.getSelectedItem(),
                    Double.parseDouble(txtBerat.getText().trim()),
                    Double.parseDouble(txtTinggi.getText().trim()),
                    (TingkatAktivitas) cbAktivitas.getSelectedItem(),
                    StrategiTarget.dariJenis(selectedTarget)
            );
            double bmi = kalkulator.hitungBMI(temp.getBeratKg(), temp.getTinggiCm());
            double bmr = kalkulator.hitungBMR(temp);
            double tdee = kalkulator.hitungTDEE(temp);
            double target = kalkulator.hitungTargetKalori(temp);

            lblBmiHeadline.setText(String.format("BMI %.1f - %s", bmi, kalkulator.kategoriBMI(bmi)));
            bmiBar.setBmi(bmi);
            lblBmrVal.setText(String.format("%,.0f kkal", bmr));
            lblTdeeVal.setText(String.format("%,.0f kkal", tdee));
            lblTargetVal.setText(String.format("%,.0f kkal", target));
        } catch (Exception ignored) {
        }
    }

    private void handleSave() {
        boolean isUpdate = selectedUserId > 0;
        try {
            Pengguna p = buildPenggunaFromForm(isUpdate ? selectedUserId : 0);
            if (isUpdate) {
                penggunaRepo.update(p);
            } else {
                p = penggunaRepo.insert(p);
            }
            onUsersChanged.accept(p.getId());
            banner.showSuccess(isUpdate ? "Profil berhasil diperbarui." : "Profil baru berhasil ditambahkan.");
        } catch (NumberFormatException ex) {
            banner.showError("Usia, berat, dan tinggi harus diisi dengan angka valid.");
        } catch (DataKesehatanTidakValidException | DatabaseOperationException ex) {
            banner.showError(ex.getMessage());
        }
    }

    private void handleDelete() {
        if (selectedUserId <= 0) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus profil pengguna ini beserta seluruh catatan aktivitasnya?",
                "Konfirmasi hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            penggunaRepo.delete(selectedUserId);
            resetForm();
            onUsersChanged.accept(-1);
            banner.showSuccess("Profil berhasil dihapus.");
        } catch (DatabaseOperationException ex) {
            banner.showError(ex.getMessage());
        }
    }

    private void resetForm() {
        selectedUserId = -1;
        txtNama.setText("");
        txtUsia.setText("20");
        txtBerat.setText("65");
        txtTinggi.setText("170");
        cbJenisKelamin.setSelectedIndex(0);
        cbAktivitas.setSelectedItem(TingkatAktivitas.SEDANG);
        selectStrategy(JenisTarget.MENJAGA_BERAT);
        btnSimpan.setText("Tambah profil");
        btnHapus.setEnabled(false);
        table.clearSelection();
        banner.clear();
        updatePreviewSilent();
    }

    private static final class StrategyCard extends JButton {
        private final JenisTarget target;
        private boolean selected;
        private final JLabel lblTitle;
        private final JLabel lblDesc;

        private StrategyCard(JenisTarget target, String title, String desc) {
            this.target = target;
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            lblTitle = new JLabel(title);
            lblTitle.setFont(Theme.FONT_SMALL_BOLD);
            lblDesc = new JLabel(desc);
            lblDesc.setFont(Theme.FONT_CAPTION);

            add(lblTitle);
            add(Box.createVerticalStrut(4));
            add(lblDesc);
            setSelected(false);
        }

        @Override
        public void setSelected(boolean selected) {
            this.selected = selected;
            lblTitle.setForeground(selected ? Theme.ACCENT_PINE : Theme.INK_PRIMARY);
            lblDesc.setForeground(selected ? Theme.ACCENT_PINE : Theme.INK_MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = selected ? Theme.ACCENT_PINE_SOFT : (getModel().isRollover() ? Theme.BG_SUBTLE : Theme.BG_SURFACE);
            Color stroke = selected ? Theme.ACCENT_PINE : Theme.BORDER_HAIRLINE;
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.setColor(stroke);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
