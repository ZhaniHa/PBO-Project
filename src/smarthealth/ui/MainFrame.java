package smarthealth.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import smarthealth.config.DatabaseConnection;
import smarthealth.exception.DatabaseOperationException;
import smarthealth.model.CatatanHarian;
import smarthealth.model.Pengguna;
import smarthealth.repository.AktivitasRepository;
import smarthealth.repository.PenggunaRepository;
import smarthealth.service.KalkulatorKesehatan;
import smarthealth.service.MesinRekomendasi;
import smarthealth.service.RingkasanAnalisisHarian;
import smarthealth.ui.components.AppSidebar;
import smarthealth.ui.components.VectorIcons;

/**
 * Shell aplikasi utama SmartHealthLife dengan navigasi sidebar kiri,
 * header kontekstual tipis, dan CardLayout untuk 4 layar utama.
 */
public class MainFrame extends JFrame {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"));

    private final PenggunaRepository penggunaRepo = new PenggunaRepository();
    private final AktivitasRepository aktivitasRepo = new AktivitasRepository();
    private final KalkulatorKesehatan kalkulator = new KalkulatorKesehatan();
    private final MesinRekomendasi mesinRekomendasi = new MesinRekomendasi(kalkulator);

    private final AppSidebar sidebar;
    private final JLabel lblPageTitle = new JLabel("Ringkasan hari ini");
    private final JLabel lblPageSubtitle = new JLabel("Pantau skor kesehatan, target energi, dan rekomendasi harian");
    private final JLabel lblTanggal = new JLabel();
    private final JButton btnPrevDay = Theme.createSecondaryButton("", VectorIcons.create(VectorIcons.Kind.CHEVRON_LEFT, 15, Theme.INK_PRIMARY));
    private final JButton btnToday = Theme.createSecondaryButton("Hari ini");
    private final JButton btnNextDay = Theme.createSecondaryButton("", VectorIcons.create(VectorIcons.Kind.CHEVRON_RIGHT, 15, Theme.INK_PRIMARY));
    private final JButton btnQuickCta = Theme.createPrimaryButton("Catat aktivitas", VectorIcons.create(VectorIcons.Kind.PLUS, 14, java.awt.Color.WHITE));

    private final CardLayout workspaceLayout = new CardLayout();
    private final JPanel workspacePanel = new JPanel(workspaceLayout);

    private final DashboardPanel dashboardPanel;
    private final AktivitasPanel aktivitasPanel;
    private final RiwayatAnalisisPanel riwayatPanel = new RiwayatAnalisisPanel();
    private final ProfilPanel profilPanel;

    private LocalDate activeDate = LocalDate.now();
    private boolean suppressComboEvent = false;

    public MainFrame() {
        super("SmartHealthLife - Manajemen Pola Hidup & Kesehatan (UAS PBO D03)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1140, 740));
        setSize(1280, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_CANVAS);
        setLayout(new BorderLayout());

        sidebar = new AppSidebar(this::navigateTo);
        dashboardPanel = new DashboardPanel(aktivitasRepo, this::refreshActiveUserData);
        aktivitasPanel = new AktivitasPanel(aktivitasRepo, this::refreshActiveUserData);
        profilPanel = new ProfilPanel(penggunaRepo, kalkulator, this::reloadAll);

        add(sidebar, BorderLayout.WEST);

        JPanel mainShell = new JPanel(new BorderLayout());
        mainShell.setBackground(Theme.BG_CANVAS);
        mainShell.add(buildTopHeader(), BorderLayout.NORTH);
        mainShell.add(buildWorkspace(), BorderLayout.CENTER);
        add(mainShell, BorderLayout.CENTER);

        wireEvents();
        navigateTo(AppSidebar.NAV_DASHBOARD);
        reloadAll(-1);
    }

    private JPanel buildTopHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(Theme.BG_SURFACE);
        header.setPreferredSize(new Dimension(0, 70));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)
        ));

        JPanel titleCol = new JPanel(new BorderLayout(0, 2));
        titleCol.setOpaque(false);
        lblPageTitle.setFont(Theme.FONT_PAGE_TITLE);
        lblPageTitle.setForeground(Theme.INK_PRIMARY);
        lblPageSubtitle.setFont(Theme.FONT_SMALL);
        lblPageSubtitle.setForeground(Theme.INK_MUTED);
        titleCol.add(lblPageTitle, BorderLayout.NORTH);
        titleCol.add(lblPageSubtitle, BorderLayout.SOUTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        controls.setOpaque(false);

        btnPrevDay.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
        btnNextDay.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
        lblTanggal.setFont(Theme.FONT_BODY_BOLD);
        lblTanggal.setForeground(Theme.INK_PRIMARY);
        lblTanggal.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        updateDateLabel();

        controls.add(btnPrevDay);
        controls.add(lblTanggal);
        controls.add(btnNextDay);
        controls.add(btnToday);
        controls.add(btnQuickCta);

        header.add(titleCol, BorderLayout.WEST);
        header.add(controls, BorderLayout.EAST);
        return header;
    }

    private JPanel buildWorkspace() {
        workspacePanel.setBackground(Theme.BG_CANVAS);
        workspacePanel.add(dashboardPanel, AppSidebar.NAV_DASHBOARD);
        workspacePanel.add(aktivitasPanel, AppSidebar.NAV_AKTIVITAS);
        workspacePanel.add(riwayatPanel, AppSidebar.NAV_RIWAYAT);
        workspacePanel.add(profilPanel, AppSidebar.NAV_PROFIL);
        return workspacePanel;
    }

    private void wireEvents() {
        JComboBox<Pengguna> cbPengguna = sidebar.getPenggunaCombo();
        cbPengguna.addActionListener(e -> {
            if (!suppressComboEvent) {
                refreshActiveUserData();
            }
        });
        sidebar.getRefreshButton().addActionListener(e -> reloadAll(-1));

        btnPrevDay.addActionListener(e -> jumpToDate(activeDate.minusDays(1)));
        btnToday.addActionListener(e -> jumpToDate(LocalDate.now()));
        btnNextDay.addActionListener(e -> {
            LocalDate next = activeDate.plusDays(1);
            if (!next.isAfter(LocalDate.now())) {
                jumpToDate(next);
            }
        });
        btnQuickCta.addActionListener(e -> navigateTo(AppSidebar.NAV_AKTIVITAS));

        riwayatPanel.setOnDateSelected(date -> {
            jumpToDate(date);
            navigateTo(AppSidebar.NAV_DASHBOARD);
        });
    }

    private void jumpToDate(LocalDate date) {
        LocalDate today = LocalDate.now();
        activeDate = (date == null || date.isAfter(today)) ? today : date;
        updateDateLabel();
        refreshActiveUserData();
    }

    public final void navigateTo(String key) {
        sidebar.selectNav(key);
        workspaceLayout.show(workspacePanel, key);
        switch (key) {
            case AppSidebar.NAV_AKTIVITAS -> {
                lblPageTitle.setText("Catatan aktivitas");
                lblPageSubtitle.setText("Catat olahraga, pola makan, konsumsi air, dan kualitas tidur");
                btnQuickCta.setVisible(false);
            }
            case AppSidebar.NAV_RIWAYAT -> {
                lblPageTitle.setText("Tren 7 hari");
                lblPageSubtitle.setText("Evaluasi konsistensi skor kesehatan dan keseimbangan kalori mingguan");
                btnQuickCta.setVisible(true);
            }
            case AppSidebar.NAV_PROFIL -> {
                lblPageTitle.setText("Profil & target kesehatan");
                lblPageSubtitle.setText("Kelola profil pengguna, strategi target kalori, dan spektrum BMI");
                btnQuickCta.setVisible(false);
            }
            default -> {
                lblPageTitle.setText("Ringkasan hari ini");
                lblPageSubtitle.setText("Pantau skor kesehatan, target energi, dan rekomendasi harian");
                btnQuickCta.setVisible(true);
            }
        }
    }

    private void updateDateLabel() {
        lblTanggal.setText(activeDate.format(DATE_FMT));
        btnNextDay.setEnabled(activeDate.isBefore(LocalDate.now()));
    }

    public final void reloadAll() {
        reloadAll(-1);
    }

    public final void reloadAll(int preferredUserId) {
        JComboBox<Pengguna> cbPengguna = sidebar.getPenggunaCombo();
        try {
            DatabaseConnection.initializeDatabaseIfNeeded();
            sidebar.setDatabaseOnline(true);

            Pengguna previouslySelected = (Pengguna) cbPengguna.getSelectedItem();
            int targetId = (preferredUserId > 0)
                    ? preferredUserId
                    : ((previouslySelected != null) ? previouslySelected.getId() : -1);

            List<Pengguna> users = penggunaRepo.findAll();
            suppressComboEvent = true;
            cbPengguna.removeAllItems();
            Pengguna toSelect = null;
            for (Pengguna u : users) {
                cbPengguna.addItem(u);
                if (u.getId() == targetId) {
                    toSelect = u;
                }
            }
            if (toSelect == null && !users.isEmpty()) {
                toSelect = users.get(0);
            }
            if (toSelect != null) {
                cbPengguna.setSelectedItem(toSelect);
            }
            suppressComboEvent = false;

            profilPanel.setUsers(users, toSelect);
            refreshActiveUserData();
        } catch (DatabaseOperationException ex) {
            suppressComboEvent = false;
            sidebar.setDatabaseOnline(false);
            profilPanel.setUsers(List.of(), null);
            dashboardPanel.updateData(null, activeDate, null);
            aktivitasPanel.setContext(null, activeDate, null);
            riwayatPanel.updateHistory(null, null, mesinRekomendasi, null);
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage() + "\nNyalakan MySQL di XAMPP lalu klik 'Sinkronkan' di sidebar.",
                    "Koneksi database terputus",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void refreshActiveUserData() {
        Pengguna activeUser = (Pengguna) sidebar.getPenggunaCombo().getSelectedItem();
        if (activeUser == null) {
            dashboardPanel.updateData(null, activeDate, null);
            aktivitasPanel.setContext(null, activeDate, null);
            riwayatPanel.updateHistory(null, null, mesinRekomendasi, null);
            return;
        }

        try {
            CatatanHarian catatan = aktivitasRepo.findByPenggunaAndTanggal(
                    activeUser.getId(), activeDate, activeUser.getBeratKg());
            RingkasanAnalisisHarian ringkasan = mesinRekomendasi.analisisHarian(activeUser, catatan);
            aktivitasRepo.simpanRingkasanEvaluasi(activeUser.getId(), activeDate, ringkasan);

            Map<LocalDate, CatatanHarian> history7Days = aktivitasRepo.findRiwayatByPengguna(
                    activeUser.getId(), activeDate.minusDays(6), activeDate, activeUser.getBeratKg());
            AktivitasRepository.StatistikEvaluasi stats = aktivitasRepo.getStatistikEvaluasi(activeUser.getId());

            dashboardPanel.updateData(activeUser, activeDate, ringkasan);
            aktivitasPanel.setContext(activeUser, activeDate, catatan);
            riwayatPanel.updateHistory(activeUser, history7Days, mesinRekomendasi, stats);
            sidebar.setDatabaseOnline(true);
        } catch (DatabaseOperationException ex) {
            sidebar.setDatabaseOnline(false);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal memuat data", JOptionPane.ERROR_MESSAGE);
        }
    }
}
