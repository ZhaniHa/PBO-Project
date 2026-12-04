package smarthealth.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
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
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import smarthealth.exception.DataKesehatanTidakValidException;
import smarthealth.exception.DatabaseOperationException;
import smarthealth.model.AktivitasFisik;
import smarthealth.model.AktivitasHarian;
import smarthealth.model.CatatanHarian;
import smarthealth.model.IntensitasOlahraga;
import smarthealth.model.KonsumsiAir;
import smarthealth.model.Pengguna;
import smarthealth.model.PolaMakan;
import smarthealth.model.WaktuIstirahat;
import smarthealth.model.WaktuMakan;
import smarthealth.repository.AktivitasRepository;
import smarthealth.ui.components.InlineBanner;
import smarthealth.ui.components.RoundedPanel;
import smarthealth.ui.components.SegmentedControl;
import smarthealth.ui.components.VectorIcons;

/**
 * Layar Catatan Aktivitas dengan pemilih segmen, otomatisasi jam lokal,
 * kalkulasi otomatis durasi tidur, live preview kalori olahraga, preset makanan,
 * serta penguncian aman saat berpindah tab dalam mode edit.
 */
public class AktivitasPanel extends JPanel {

    private static final String CARD_FISIK = "FISIK";
    private static final String CARD_MAKAN = "MAKAN";
    private static final String CARD_AIR = "AIR";
    private static final String CARD_ISTIRAHAT = "ISTIRAHAT";

    private static final String VIEW_TABLE = "TABLE";
    private static final String VIEW_EMPTY = "EMPTY";
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final AktivitasRepository aktivitasRepo;
    private final Runnable onDataChanged;

    private Pengguna currentUser;
    private LocalDate currentDate = LocalDate.now();
    private CatatanHarian currentCatatan;
    private List<AktivitasHarian> displayedRows = new ArrayList<>();
    private int selectedAktivitasId = -1;
    private boolean suppressAutoCalc = false;

    private final SegmentedControl typeSwitcher = new SegmentedControl();
    private final JTextField txtJudul = new JTextField(18);
    private final JTextField txtCatatan = new JTextField(18);

    // Parameter Fisik + live calorie preview
    private final JTextField txtDurasiMenit = new JTextField("30", 12);
    private final JComboBox<IntensitasOlahraga> cbIntensitas = new JComboBox<>(IntensitasOlahraga.values());
    private final JLabel lblEstimasiKalori = new JLabel("Estimasi kalori terbakar: ~143 kkal");

    // Parameter Makan + preset menu lokal
    private final JComboBox<String> cbPresetMakan = new JComboBox<>(new String[]{
        "-- Input manual --",
        "Nasi Ayam Panggang & Sayur (620 kkal, 38g)",
        "Oatmeal Pisang & Telur (450 kkal, 22g)",
        "Nasi Padang Rendang (920 kkal, 40g)",
        "Salad Dada Ayam Panggang (420 kkal, 36g)",
        "Gado-Gado & Telur Rebus (560 kkal, 24g)",
        "Roti Gandum & Susu (380 kkal, 16g)"
    });
    private final JTextField txtKaloriMakan = new JTextField("500", 12);
    private final JTextField txtProteinGram = new JTextField("25", 12);
    private final JComboBox<WaktuMakan> cbWaktuMakan = new JComboBox<>(WaktuMakan.values());

    // Parameter Air
    private final JTextField txtVolumeMl = new JTextField("500", 12);
    private final JTextField txtWaktuMinum = new JTextField("09:00", 12);

    // Parameter Istirahat + kalkulasi otomatis durasi dari Jam Tidur & Jam Bangun
    private final JTextField txtJamTidur = new JTextField("22:30", 6);
    private final JTextField txtJamBangun = new JTextField("06:00", 6);
    private final JTextField txtDurasiTidur = new JTextField("7.5", 12);
    private final JComboBox<Integer> cbKualitasTidur = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});

    private final CardLayout paramCardLayout = new CardLayout();
    private final JPanel dynamicParamPanel = new JPanel(paramCardLayout);
    private final InlineBanner formBanner = new InlineBanner();

    private final JButton btnSimpan = Theme.createPrimaryButton("Simpan aktivitas");
    private final JButton btnHapus = Theme.createDangerOutlineButton("Hapus");
    private final JButton btnReset = Theme.createSecondaryButton("Reset");

    private final SegmentedControl filterControl = new SegmentedControl();
    private final CardLayout listCardLayout = new CardLayout();
    private final JPanel listContainer = new JPanel(listCardLayout);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Jenis", "Aktivitas", "Rincian", "Kalori", "Catatan"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public AktivitasPanel(AktivitasRepository aktivitasRepo, Runnable onDataChanged) {
        this.aktivitasRepo = aktivitasRepo;
        this.onDataChanged = onDataChanged;

        setBackground(Theme.BG_CANVAS);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 22, 24));
        setLayout(new BorderLayout(18, 0));

        add(buildFormCard(), BorderLayout.WEST);
        add(buildTableCard(), BorderLayout.CENTER);
        wireEvents();
    }

    private JPanel buildFormCard() {
        RoundedPanel card = Theme.createSurfaceCard(20, 22);
        card.setPreferredSize(new Dimension(430, 0));
        card.setLayout(new BorderLayout(0, 14));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(Theme.createSectionHeading("Catat aktivitas harian"), BorderLayout.NORTH);

        typeSwitcher.addOption(CARD_FISIK, "Olahraga", VectorIcons.create(VectorIcons.Kind.FLAME, 14, Theme.CH_ENERGY));
        typeSwitcher.addOption(CARD_MAKAN, "Makan", VectorIcons.create(VectorIcons.Kind.UTENSILS, 14, Theme.ACCENT_PINE));
        typeSwitcher.addOption(CARD_AIR, "Air", VectorIcons.create(VectorIcons.Kind.DROPLET, 14, Theme.CH_HYDRATION));
        typeSwitcher.addOption(CARD_ISTIRAHAT, "Tidur", VectorIcons.create(VectorIcons.Kind.MOON, 14, Theme.CH_REST));
        top.add(typeSwitcher, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 2, 6, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        addFieldRow(form, gbc, row++, "Judul aktivitas", txtJudul);

        dynamicParamPanel.setOpaque(false);
        dynamicParamPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 0, Theme.BG_SUBTLE),
                BorderFactory.createEmptyBorder(8, 0, 8, 0)
        ));
        dynamicParamPanel.add(buildFisikCard(), CARD_FISIK);
        dynamicParamPanel.add(buildMakanCard(), CARD_MAKAN);
        dynamicParamPanel.add(buildAirCard(), CARD_AIR);
        dynamicParamPanel.add(buildIstirahatCard(), CARD_ISTIRAHAT);

        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        form.add(dynamicParamPanel, gbc);
        gbc.gridwidth = 1;

        addFieldRow(form, gbc, row++, "Catatan opsional", txtCatatan);

        gbc.gridx = 0;
        gbc.gridy = row++;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 0, 4, 0);
        form.add(formBanner, gbc);

        gbc.gridy = row;
        gbc.weighty = 1.0;
        form.add(new JPanel() {{ setOpaque(false); }}, gbc);

        card.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new BorderLayout(8, 0));
        actions.setOpaque(false);
        JPanel secondaryBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        secondaryBtns.setOpaque(false);
        btnHapus.setEnabled(false);
        secondaryBtns.add(btnReset);
        secondaryBtns.add(btnHapus);

        actions.add(btnSimpan, BorderLayout.CENTER);
        actions.add(secondaryBtns, BorderLayout.EAST);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildFisikCard() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        addFieldRow(p, gbc, 0, "Durasi (menit)", txtDurasiMenit);
        addFieldRow(p, gbc, 1, "Intensitas", cbIntensitas);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        lblEstimasiKalori.setFont(Theme.FONT_SMALL_BOLD);
        lblEstimasiKalori.setForeground(Theme.ACCENT_PINE);
        lblEstimasiKalori.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        p.add(lblEstimasiKalori, gbc);
        return p;
    }

    private JPanel buildMakanCard() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        addFieldRow(p, gbc, 0, "Preset cepat", cbPresetMakan);
        addFieldRow(p, gbc, 1, "Kalori (kkal)", txtKaloriMakan);
        addFieldRow(p, gbc, 2, "Protein (gram)", txtProteinGram);
        addFieldRow(p, gbc, 3, "Waktu makan", cbWaktuMakan);
        return p;
    }

    private JPanel buildAirCard() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        addFieldRow(p, gbc, 0, "Volume (ml)", txtVolumeMl);
        addFieldRow(p, gbc, 1, "Waktu minum", txtWaktuMinum);
        return p;
    }

    private JPanel buildIstirahatCard() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        cbKualitasTidur.setSelectedItem(4);

        JPanel jamPair = new JPanel(new java.awt.GridLayout(1, 2, 8, 0));
        jamPair.setOpaque(false);
        txtJamTidur.setPreferredSize(new Dimension(80, 34));
        txtJamBangun.setPreferredSize(new Dimension(80, 34));
        jamPair.add(txtJamTidur);
        jamPair.add(txtJamBangun);

        addFieldRow(p, gbc, 0, "Tidur & bangun", jamPair);
        addFieldRow(p, gbc, 1, "Durasi (jam)", txtDurasiTidur);
        addFieldRow(p, gbc, 2, "Kualitas (1-5)", cbKualitasTidur);
        return p;
    }

    private void addFieldRow(JPanel container, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.36;
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.INK_SECONDARY);
        container.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.64;
        if (comp instanceof JTextField tf) {
            tf.setPreferredSize(new Dimension(180, 34));
        } else if (comp instanceof JComboBox<?> cb) {
            cb.setPreferredSize(new Dimension(180, 34));
        }
        container.add(comp, gbc);
    }

    private JPanel buildTableCard() {
        RoundedPanel card = Theme.createSurfaceCard(20, 22);
        card.setLayout(new BorderLayout(0, 14));

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(Theme.createSectionHeading("Daftar aktivitas pada tanggal terpilih"), BorderLayout.NORTH);

        filterControl.addOption("SEMUA", "Semua", null);
        filterControl.addOption(CARD_FISIK, "Olahraga", null);
        filterControl.addOption(CARD_MAKAN, "Makan", null);
        filterControl.addOption(CARD_AIR, "Air", null);
        filterControl.addOption(CARD_ISTIRAHAT, "Tidur", null);
        top.add(filterControl, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        Theme.styleModernTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(115);
        table.getColumnModel().getColumn(0).setMaxWidth(135);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setMaxWidth(110);

        table.getColumnModel().getColumn(0).setCellRenderer(new JenisBadgeRenderer());
        DefaultTableCellRenderer rightNum = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                lbl.setHorizontalAlignment(SwingConstants.RIGHT);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 12));
                lbl.setFont(Theme.FONT_BODY_BOLD);
                if (!s) {
                    lbl.setBackground(Theme.BG_SURFACE);
                    String txt = String.valueOf(v);
                    if (txt.startsWith("+")) {
                        lbl.setForeground(Theme.CH_ENERGY);
                    } else if (txt.startsWith("-")) {
                        lbl.setForeground(Theme.ACCENT_PINE);
                    } else {
                        lbl.setForeground(Theme.INK_MUTED);
                    }
                }
                return lbl;
            }
        };
        table.getColumnModel().getColumn(3).setCellRenderer(rightNum);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_HAIRLINE, 1, true));
        scroll.getViewport().setBackground(Theme.BG_SURFACE);

        listContainer.setOpaque(false);
        listContainer.add(scroll, VIEW_TABLE);
        listContainer.add(buildEmptyState(), VIEW_EMPTY);

        card.add(listContainer, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildEmptyState() {
        JPanel empty = new JPanel(new GridBagLayout());
        empty.setBackground(Theme.BG_SURFACE);
        empty.setBorder(BorderFactory.createLineBorder(Theme.BORDER_HAIRLINE, 1, true));

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));

        JLabel icon = new JLabel(VectorIcons.create(VectorIcons.Kind.ACTIVITY, 36, Theme.INK_MUTED));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel title = new JLabel("Belum ada catatan pada tanggal ini");
        title.setFont(Theme.FONT_SECTION);
        title.setForeground(Theme.INK_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel desc = new JLabel("Isi formulir di sebelah kiri untuk mulai mencatat olahraga, makan, air, atau tidur.");
        desc.setFont(Theme.FONT_SMALL);
        desc.setForeground(Theme.INK_MUTED);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        inner.add(icon);
        inner.add(Box.createVerticalStrut(10));
        inner.add(title);
        inner.add(Box.createVerticalStrut(4));
        inner.add(desc);
        empty.add(inner);
        return empty;
    }

    private void wireEvents() {
        typeSwitcher.setOnSelect(key -> {
            // Kunci keselamatan: berpindah jenis saat edit keluar dari mode edit agar tidak menimpa record lama
            if (selectedAktivitasId > 0) {
                selectedAktivitasId = -1;
                btnSimpan.setText("Simpan aktivitas");
                btnHapus.setEnabled(false);
                table.clearSelection();
            }
            paramCardLayout.show(dynamicParamPanel, key);
            formBanner.clear();
        });
        filterControl.setOnSelect(key -> refreshTableRows());

        cbIntensitas.addActionListener(e -> updateCaloriePreview());
        txtDurasiMenit.getDocument().addDocumentListener(new SimpleDocListener(this::updateCaloriePreview));

        SimpleDocListener sleepCalc = new SimpleDocListener(this::recalculateSleepDuration);
        txtJamTidur.getDocument().addDocumentListener(sleepCalc);
        txtJamBangun.getDocument().addDocumentListener(sleepCalc);

        cbPresetMakan.addActionListener(e -> applyFoodPreset());

        btnSimpan.addActionListener(e -> handleSave());
        btnHapus.addActionListener(e -> handleDelete());
        btnReset.addActionListener(e -> resetForm());

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < displayedRows.size()) {
                    populateFormForEdit(displayedRows.get(row));
                }
            }
        });
    }

    private void updateCaloriePreview() {
        try {
            int menit = Integer.parseInt(txtDurasiMenit.getText().trim());
            IntensitasOlahraga intensitas = (IntensitasOlahraga) cbIntensitas.getSelectedItem();
            double berat = (currentUser != null) ? currentUser.getBeratKg() : 65.0;
            if (menit > 0 && intensitas != null) {
                double bakar = intensitas.getNilaiMet() * 3.5 * berat / 200.0 * menit;
                lblEstimasiKalori.setText(String.format("Estimasi kalori terbakar: ~%.0f kkal", bakar));
                return;
            }
        } catch (NumberFormatException ignored) {
        }
        lblEstimasiKalori.setText("Estimasi kalori terbakar: -");
    }

    private void recalculateSleepDuration() {
        if (suppressAutoCalc) {
            return;
        }
        String t1 = txtJamTidur.getText().trim();
        String t2 = txtJamBangun.getText().trim();
        if (!t1.matches("^\\d{1,2}:\\d{2}$") || !t2.matches("^\\d{1,2}:\\d{2}$")) {
            return;
        }
        try {
            LocalTime start = LocalTime.parse(t1.length() == 4 ? "0" + t1 : t1, TIME_FMT);
            LocalTime end = LocalTime.parse(t2.length() == 4 ? "0" + t2 : t2, TIME_FMT);
            int minsStart = start.getHour() * 60 + start.getMinute();
            int minsEnd = end.getHour() * 60 + end.getMinute();
            int diff = (minsEnd >= minsStart) ? (minsEnd - minsStart) : (1440 - minsStart + minsEnd);
            if (diff > 0) {
                double jam = Math.round((diff / 60.0) * 10.0) / 10.0;
                txtDurasiTidur.setText(String.valueOf(jam));
            }
        } catch (Exception ignored) {
        }
    }

    private void applyFoodPreset() {
        int idx = cbPresetMakan.getSelectedIndex();
        switch (idx) {
            case 1 -> { txtJudul.setText("Nasi Ayam Panggang & Sayur"); txtKaloriMakan.setText("620"); txtProteinGram.setText("38"); }
            case 2 -> { txtJudul.setText("Oatmeal Pisang & Telur"); txtKaloriMakan.setText("450"); txtProteinGram.setText("22"); }
            case 3 -> { txtJudul.setText("Nasi Padang Rendang"); txtKaloriMakan.setText("920"); txtProteinGram.setText("40"); }
            case 4 -> { txtJudul.setText("Salad Dada Ayam Panggang"); txtKaloriMakan.setText("420"); txtProteinGram.setText("36"); }
            case 5 -> { txtJudul.setText("Gado-Gado & Telur Rebus"); txtKaloriMakan.setText("560"); txtProteinGram.setText("24"); }
            case 6 -> { txtJudul.setText("Roti Gandum & Susu"); txtKaloriMakan.setText("380"); txtProteinGram.setText("16"); }
            default -> { }
        }
    }

    public void setContext(Pengguna user, LocalDate tanggal, CatatanHarian catatan) {
        this.currentUser = user;
        this.currentDate = (tanggal == null) ? LocalDate.now() : tanggal;
        this.currentCatatan = catatan;
        resetForm();
        refreshTableRows();
        updateCaloriePreview();
    }

    private void refreshTableRows() {
        tableModel.setRowCount(0);
        displayedRows = new ArrayList<>();
        if (currentCatatan == null) {
            listCardLayout.show(listContainer, VIEW_EMPTY);
            return;
        }
        String filter = filterControl.getSelectedKey();
        displayedRows = new ArrayList<>(currentCatatan.getAktivitasByJenis(filter));
        if (displayedRows.isEmpty()) {
            listCardLayout.show(listContainer, VIEW_EMPTY);
            return;
        }

        for (AktivitasHarian a : displayedRows) {
            double dampak = a.hitungDampakKalori();
            String dampakText = (dampak == 0)
                    ? "0 kkal"
                    : String.format("%+.0f kkal", dampak);
            tableModel.addRow(new Object[]{
                a.getJenisKode(),
                a.getJudul(),
                a.getRingkasanDetail(),
                dampakText,
                a.getCatatan()
            });
        }
        listCardLayout.show(listContainer, VIEW_TABLE);
    }

    private void populateFormForEdit(AktivitasHarian a) {
        selectedAktivitasId = a.getId();
        txtJudul.setText(a.getJudul());
        txtCatatan.setText(a.getCatatan());
        formBanner.clear();

        if (a instanceof AktivitasFisik fisik) {
            typeSwitcher.setSelectedKey(CARD_FISIK, false);
            paramCardLayout.show(dynamicParamPanel, CARD_FISIK);
            txtDurasiMenit.setText(String.valueOf(fisik.getDurasiMenit()));
            cbIntensitas.setSelectedItem(fisik.getIntensitas());
            updateCaloriePreview();
        } else if (a instanceof PolaMakan makan) {
            typeSwitcher.setSelectedKey(CARD_MAKAN, false);
            paramCardLayout.show(dynamicParamPanel, CARD_MAKAN);
            cbPresetMakan.setSelectedIndex(0);
            txtKaloriMakan.setText(String.format("%.0f", makan.getKalori()));
            txtProteinGram.setText(String.format("%.1f", makan.getProteinGram()));
            cbWaktuMakan.setSelectedItem(makan.getWaktuMakan());
        } else if (a instanceof KonsumsiAir air) {
            typeSwitcher.setSelectedKey(CARD_AIR, false);
            paramCardLayout.show(dynamicParamPanel, CARD_AIR);
            txtVolumeMl.setText(String.valueOf(air.getVolumeMl()));
            txtWaktuMinum.setText(air.getWaktuKonsumsi());
        } else if (a instanceof WaktuIstirahat tidur) {
            typeSwitcher.setSelectedKey(CARD_ISTIRAHAT, false);
            paramCardLayout.show(dynamicParamPanel, CARD_ISTIRAHAT);
            suppressAutoCalc = true;
            String rentang = tidur.getRentangWaktu();
            if (rentang != null && rentang.contains("-")) {
                String[] parts = rentang.split("-", 2);
                txtJamTidur.setText(parts[0].trim());
                txtJamBangun.setText(parts[1].trim());
            }
            txtDurasiTidur.setText(String.valueOf(tidur.getDurasiJam()));
            suppressAutoCalc = false;
            cbKualitasTidur.setSelectedItem(tidur.getKualitasTidur());
        }

        btnSimpan.setText("Simpan perubahan");
        btnHapus.setEnabled(true);
    }

    private void handleSave() {
        if (currentUser == null) {
            formBanner.showError("Pilih atau buat profil pengguna terlebih dahulu.");
            return;
        }
        boolean isUpdate = selectedAktivitasId > 0;
        try {
            AktivitasHarian aktivitas = buildAktivitasFromForm(isUpdate ? selectedAktivitasId : 0);
            if (isUpdate) {
                aktivitasRepo.update(aktivitas);
            } else {
                aktivitasRepo.insert(aktivitas);
            }
            onDataChanged.run();
            formBanner.showSuccess(isUpdate ? "Aktivitas berhasil diperbarui." : "Aktivitas baru berhasil disimpan.");
        } catch (NumberFormatException ex) {
            formBanner.showError("Kolom angka harus diisi dengan format numerik yang valid.");
        } catch (DataKesehatanTidakValidException | DatabaseOperationException ex) {
            formBanner.showError(ex.getMessage());
        }
    }

    private AktivitasHarian buildAktivitasFromForm(int id) throws DataKesehatanTidakValidException {
        String judul = txtJudul.getText();
        String catatan = txtCatatan.getText();
        String kode = typeSwitcher.getSelectedKey();

        return switch (kode) {
            case CARD_FISIK -> new AktivitasFisik(
                    id,
                    currentUser.getId(),
                    currentDate,
                    judul,
                    Integer.parseInt(txtDurasiMenit.getText().trim()),
                    (IntensitasOlahraga) cbIntensitas.getSelectedItem(),
                    currentUser.getBeratKg(),
                    catatan
            );
            case CARD_MAKAN -> new PolaMakan(
                    id,
                    currentUser.getId(),
                    currentDate,
                    judul,
                    Double.parseDouble(txtKaloriMakan.getText().trim()),
                    Double.parseDouble(txtProteinGram.getText().trim()),
                    (WaktuMakan) cbWaktuMakan.getSelectedItem(),
                    catatan
            );
            case CARD_AIR -> new KonsumsiAir(
                    id,
                    currentUser.getId(),
                    currentDate,
                    judul,
                    Integer.parseInt(txtVolumeMl.getText().trim()),
                    txtWaktuMinum.getText(),
                    catatan
            );
            case CARD_ISTIRAHAT -> {
                String jamT = txtJamTidur.getText().trim();
                String jamB = txtJamBangun.getText().trim();
                String rentang = (jamT.isEmpty() || jamB.isEmpty()) ? "22:30 - 06:00" : (jamT + " - " + jamB);
                yield new WaktuIstirahat(
                        id,
                        currentUser.getId(),
                        currentDate,
                        judul,
                        Double.parseDouble(txtDurasiTidur.getText().trim()),
                        (Integer) cbKualitasTidur.getSelectedItem(),
                        rentang,
                        catatan
                );
            }
            default -> throw new DataKesehatanTidakValidException("Jenis aktivitas tidak dikenal.");
        };
    }

    private void handleDelete() {
        if (selectedAktivitasId <= 0) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Hapus catatan aktivitas ini?",
                "Konfirmasi hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            aktivitasRepo.delete(selectedAktivitasId);
            resetForm();
            onDataChanged.run();
            formBanner.showSuccess("Aktivitas berhasil dihapus.");
        } catch (DatabaseOperationException ex) {
            formBanner.showError(ex.getMessage());
        }
    }

    private WaktuMakan detectWaktuMakanOtomatis() {
        int jam = LocalTime.now().getHour();
        if (jam >= 5 && jam <= 10) {
            return WaktuMakan.SARAPAN;
        }
        if (jam >= 11 && jam <= 14) {
            return WaktuMakan.MAKAN_SIANG;
        }
        if (jam >= 18 && jam <= 21) {
            return WaktuMakan.MAKAN_MALAM;
        }
        return WaktuMakan.CAMILAN;
    }

    private void resetForm() {
        selectedAktivitasId = -1;
        txtJudul.setText("");
        txtCatatan.setText("");
        txtDurasiMenit.setText("30");
        cbPresetMakan.setSelectedIndex(0);
        txtKaloriMakan.setText("500");
        txtProteinGram.setText("25");
        cbWaktuMakan.setSelectedItem(detectWaktuMakanOtomatis());
        txtVolumeMl.setText("500");
        txtWaktuMinum.setText(LocalTime.now().format(TIME_FMT));

        suppressAutoCalc = true;
        txtJamTidur.setText("22:30");
        txtJamBangun.setText("06:00");
        txtDurasiTidur.setText("7.5");
        suppressAutoCalc = false;

        cbKualitasTidur.setSelectedItem(4);
        btnSimpan.setText("Simpan aktivitas");
        btnHapus.setEnabled(false);
        table.clearSelection();
        updateCaloriePreview();
    }

    private static final class SimpleDocListener implements DocumentListener {
        private final Runnable callback;

        private SimpleDocListener(Runnable callback) {
            this.callback = callback;
        }

        @Override
        public void insertUpdate(DocumentEvent e) { callback.run(); }

        @Override
        public void removeUpdate(DocumentEvent e) { callback.run(); }

        @Override
        public void changedUpdate(DocumentEvent e) { callback.run(); }
    }

    private static final class JenisBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column
        ) {
            String kode = value == null ? "" : value.toString();
            String label;
            Color bg;
            Color fg;
            switch (kode) {
                case "FISIK" -> {
                    label = "Olahraga";
                    bg = Theme.ACCENT_PINE_SOFT;
                    fg = Theme.ACCENT_PINE;
                }
                case "MAKAN" -> {
                    label = "Pola makan";
                    bg = Theme.CH_ENERGY_SOFT;
                    fg = Theme.CH_ENERGY;
                }
                case "AIR" -> {
                    label = "Hidrasi";
                    bg = Theme.CH_HYDRATION_SOFT;
                    fg = Theme.CH_HYDRATION;
                }
                default -> {
                    label = "Istirahat";
                    bg = Theme.CH_REST_SOFT;
                    fg = Theme.CH_REST;
                }
            }

            JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 9));
            wrap.setBackground(isSelected ? tbl.getSelectionBackground() : Theme.BG_SURFACE);

            RoundedPanel pill = new RoundedPanel(999, bg, null);
            pill.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
            pill.setLayout(new BorderLayout());
            JLabel lbl = new JLabel(label);
            lbl.setFont(Theme.FONT_CAPTION);
            lbl.setForeground(fg);
            pill.add(lbl, BorderLayout.CENTER);
            wrap.add(pill);
            return wrap;
        }
    }
}
