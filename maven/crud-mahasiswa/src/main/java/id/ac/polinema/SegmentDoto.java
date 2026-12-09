package id.ac.polinema;

import id.ac.polinema.backend.Project;
import id.ac.polinema.backend.Segment;
import id.ac.polinema.backend.Task;
import id.ac.polinema.backend.User;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class SegmentDoto extends JFrame {

    private final User currentUser;
    private Project currentProject;
    private JLabel lblProjMeta;
    private JPanel segmentsBoardPanel;
    private UIComponents.RoundedTextField txtNewSegment;
    private JTable tblSegment;
    private DefaultTableModel tableModel;
    private List<Segment> currentSegments;

    // [REVISI] Komponen untuk kategori/status task
    private JTable tblTask;
    private DefaultTableModel taskModel;
    private List<Task> currentTasks;
    private final Map<String, JLabel> statusChipCounts = new HashMap<>();
    private UIComponents.RoundedTextField txtNewTask;
    private JComboBox<Segment> cmbTaskSegment;
    private JComboBox<String> cmbTaskStatus;
    private JComboBox<String> cmbTaskPriority;
    private JComboBox<String> cmbChangeStatus;

    public SegmentDoto() {
        this(null, null);
    }

    public SegmentDoto(User user) {
        this(user, null);
    }

    public SegmentDoto(User user, Project initialProject) {
        this.currentUser = (user != null) ? user : User.findFirstUser();

        setTitle("Doto - Kelola Segment Proyek");
        setSize(1200, 760);
        setMinimumSize(new Dimension(1000, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        UIComponents.PastelBackgroundPanel root = new UIComponents.PastelBackgroundPanel();
        root.add(createSimpleNavBar(), BorderLayout.NORTH);

        JPanel bodyWrapper = new JPanel(new BorderLayout(0, 14));
        bodyWrapper.setOpaque(false);
        bodyWrapper.setBorder(new EmptyBorder(16, 40, 20, 40));

        // ================= HEADER PROYEK =================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));

        JLabel lblBreadcrumb = new JLabel("PROJECTS / SEGMENTS");
        lblBreadcrumb.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblBreadcrumb.setForeground(UIComponents.ACCENT_PINK);

        JLabel lblTitle = new JLabel("Kelola Segment Proyek");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(UIComponents.TEXT_DARK);

        lblProjMeta = new JLabel("Pilih proyek untuk melihat dan mengelola kolom segment.");
        lblProjMeta.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblProjMeta.setForeground(UIComponents.TEXT_MUTED);

        titleBlock.add(lblBreadcrumb);
        titleBlock.add(lblTitle);
        titleBlock.add(lblProjMeta);

        headerPanel.add(titleBlock, BorderLayout.WEST);

        // ================= BOARD KARTU SEGMENT =================
        segmentsBoardPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        segmentsBoardPanel.setOpaque(false);

        JScrollPane scrollCards = new JScrollPane(segmentsBoardPanel);
        scrollCards.setOpaque(false);
        scrollCards.getViewport().setOpaque(false);
        scrollCards.setBorder(null);
        scrollCards.setPreferredSize(new Dimension(0, 212));
        scrollCards.getHorizontalScrollBar().setUnitIncrement(16);

        // ================= TABEL RINGKASAN SEGMENT (kiri bawah) =================
        UIComponents.RoundedPanel tableCard = new UIComponents.RoundedPanel(18, new Color(255, 255, 255, 195));
        tableCard.setBorderColor(new Color(255, 255, 255, 230));
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(new EmptyBorder(14, 16, 14, 16));
        tableCard.setPreferredSize(new Dimension(360, 0));

        JLabel lblTableTitle = new JLabel("Daftar Segment Aktif");
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTableTitle.setForeground(UIComponents.TEXT_DARK);

        String[] cols = {"No", "Posisi", "Nama Segment", "ID Segment"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblSegment = new JTable(tableModel);
        tblSegment.setRowHeight(26);
        tblSegment.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblSegment.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane tableScroll = new JScrollPane(tblSegment);
        tableScroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        tableCard.add(lblTableTitle, BorderLayout.NORTH);
        tableCard.add(tableScroll, BorderLayout.CENTER);

        // ================= [REVISI] KARTU TASK & KATEGORI STATUS (kanan bawah) =================
        UIComponents.RoundedPanel taskCard = buildTaskCard();

        JPanel bottomPanel = new JPanel(new BorderLayout(16, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.add(tableCard, BorderLayout.WEST);
        bottomPanel.add(taskCard, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 14));
        centerPanel.setOpaque(false);
        centerPanel.add(scrollCards, BorderLayout.NORTH);
        centerPanel.add(bottomPanel, BorderLayout.CENTER);

        bodyWrapper.add(headerPanel, BorderLayout.NORTH);
        bodyWrapper.add(centerPanel, BorderLayout.CENTER);

        root.add(bodyWrapper, BorderLayout.CENTER);
        setContentPane(root);

        loadProjects(initialProject);
    }

    // [REVISI] Kartu daftar task + ringkasan kategori status + form tambah / ubah status
    private UIComponents.RoundedPanel buildTaskCard() {
        UIComponents.RoundedPanel card = new UIComponents.RoundedPanel(18, new Color(255, 255, 255, 195));
        card.setBorderColor(new Color(255, 255, 255, 230));
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        // --- Atas: judul + chip hitungan per status ---
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel lblTaskTitle = new JLabel("Task & Kategori Status");
        lblTaskTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTaskTitle.setForeground(UIComponents.TEXT_DARK);
        lblTaskTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel chips = new JPanel(new GridLayout(1, Task.STATUSES.length, 8, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        chips.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        for (String st : Task.STATUSES) {
            UIComponents.RoundedPanel chip = new UIComponents.RoundedPanel(10, new Color(241, 245, 249));
            chip.setLayout(new BorderLayout(6, 0));
            chip.setBorder(new EmptyBorder(5, 8, 5, 8));
            JLabel lblSt = new JLabel(st);
            lblSt.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            lblSt.setForeground(UIComponents.TEXT_MUTED);
            JLabel lblCnt = new JLabel("0");
            lblCnt.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblCnt.setForeground(UIComponents.TEXT_DARK);
            statusChipCounts.put(st, lblCnt);
            chip.add(lblSt, BorderLayout.CENTER);
            chip.add(lblCnt, BorderLayout.EAST);
            chips.add(chip);
        }

        JLabel lblSync = new JLabel("Angka di Dashboard mengikuti status task yang di-assign ke kamu.");
        lblSync.setFont(new Font("Segoe UI", Font.ITALIC, 10));
        lblSync.setForeground(UIComponents.TEXT_MUTED);
        lblSync.setBorder(new EmptyBorder(4, 0, 0, 0));
        lblSync.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(lblTaskTitle);
        top.add(Box.createVerticalStrut(8));
        top.add(chips);
        top.add(lblSync);

        // --- Tengah: tabel task ---
        String[] taskCols = {"ID", "Judul Task", "Segment", "Status", "Prioritas", "Assignee"};
        taskModel = new DefaultTableModel(taskCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblTask = new JTable(taskModel);
        tblTask.setRowHeight(26);
        tblTask.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblTask.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblTask.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblTask.getColumnModel().getColumn(0).setPreferredWidth(70);
        tblTask.getColumnModel().getColumn(1).setPreferredWidth(220);

        JScrollPane taskScroll = new JScrollPane(tblTask);
        taskScroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        // --- Bawah: form tambah task + ubah status ---
        JPanel forms = new JPanel();
        forms.setOpaque(false);
        forms.setLayout(new BoxLayout(forms, BoxLayout.Y_AXIS));

        JPanel addRow = new JPanel(new GridBagLayout());
        addRow.setOpaque(false);
        addRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(0, 0, 0, 8);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridy = 0;

        txtNewTask = new UIComponents.RoundedTextField("Judul task baru");
        txtNewTask.setPreferredSize(new Dimension(0, 34));
        g.gridx = 0;
        g.weightx = 1.0;
        addRow.add(txtNewTask, g);

        cmbTaskSegment = new JComboBox<>();
        cmbTaskSegment.setPreferredSize(new Dimension(120, 34));
        g.gridx = 1;
        g.weightx = 0;
        addRow.add(cmbTaskSegment, g);

        cmbTaskStatus = new JComboBox<>(Task.STATUSES);
        cmbTaskStatus.setSelectedItem("Todo");
        cmbTaskStatus.setPreferredSize(new Dimension(110, 34));
        g.gridx = 2;
        addRow.add(cmbTaskStatus, g);

        cmbTaskPriority = new JComboBox<>(Task.PRIORITIES);
        cmbTaskPriority.setSelectedItem("MEDIUM");
        cmbTaskPriority.setPreferredSize(new Dimension(90, 34));
        g.gridx = 3;
        addRow.add(cmbTaskPriority, g);

        UIComponents.GradientButton btnAddTask = new UIComponents.GradientButton(
                "Tambah Task", UIComponents.PINK_START, UIComponents.PINK_END);
        btnAddTask.setPreferredSize(new Dimension(110, 34));
        btnAddTask.addActionListener(e -> tambahTask());
        g.gridx = 4;
        g.insets = new Insets(0, 0, 0, 0);
        addRow.add(btnAddTask, g);

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        statusRow.setOpaque(false);
        statusRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblChange = new JLabel("Ubah status task terpilih ke:");
        lblChange.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblChange.setForeground(UIComponents.TEXT_MUTED);
        cmbChangeStatus = new JComboBox<>(Task.STATUSES);
        UIComponents.RoundedButton btnApply = new UIComponents.RoundedButton("Terapkan", new Color(224, 242, 254));
        btnApply.setForeground(new Color(3, 105, 161));
        btnApply.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnApply.setPreferredSize(new Dimension(90, 28));
        btnApply.addActionListener(e -> ubahStatusTerpilih());
        statusRow.add(lblChange);
        statusRow.add(cmbChangeStatus);
        statusRow.add(btnApply);

        forms.add(addRow);
        forms.add(Box.createVerticalStrut(6));
        forms.add(statusRow);

        card.add(top, BorderLayout.NORTH);
        card.add(taskScroll, BorderLayout.CENTER);
        card.add(forms, BorderLayout.SOUTH);
        return card;
    }

    private void loadProjects(Project initialProject) {
        if (initialProject != null) {
            this.currentProject = initialProject;
        } else {
            List<Project> projects = Project.getAll();
            this.currentProject = projects.isEmpty() ? null : projects.get(0);
        }
        reloadSegments();
    }

    private void reloadSegments() {
        segmentsBoardPanel.removeAll();
        tableModel.setRowCount(0);

        Project selected = currentProject;
        if (selected == null) {
            lblProjMeta.setText("Belum ada project di database.");
            segmentsBoardPanel.revalidate();
            segmentsBoardPanel.repaint();
            return;
        }

        currentSegments = Segment.getByProject(selected.getId());
        lblProjMeta.setText("Project " + selected.getKey() + " (" + selected.getName() + ") — "
                + currentSegments.size() + " segment aktif.");

        int no = 1;
        for (Segment seg : currentSegments) {
            segmentsBoardPanel.add(buildSegmentCard(seg));
            tableModel.addRow(new Object[]{
                no++,
                seg.getPosition(),
                seg.getName(),
                seg.getId() != null ? seg.getId().toString() : "-"
            });
        }

        // Kartu paling kanan: Add segment (persis tampilan web DoTo)
        segmentsBoardPanel.add(buildAddSegmentCard(selected));

        segmentsBoardPanel.revalidate();
        segmentsBoardPanel.repaint();

        // [REVISI] isi ulang pilihan segment & daftar task
        refreshSegmentCombo();
        reloadTasks();
    }

    // [REVISI] Isi combo segment untuk form tambah task
    private void refreshSegmentCombo() {
        Segment previous = (Segment) cmbTaskSegment.getSelectedItem();
        cmbTaskSegment.removeAllItems();
        if (currentSegments != null) {
            for (Segment s : currentSegments) {
                cmbTaskSegment.addItem(s);
                if (previous != null && previous.getId() != null && previous.getId().equals(s.getId())) {
                    cmbTaskSegment.setSelectedItem(s);
                }
            }
        }
    }

    // [REVISI] Muat task dari database, isi tabel, dan perbarui hitungan per status
    private void reloadTasks() {
        taskModel.setRowCount(0);
        for (JLabel lbl : statusChipCounts.values()) {
            lbl.setText("0");
        }
        if (currentProject == null) {
            currentTasks = null;
            return;
        }

        currentTasks = Task.getByProject(currentProject.getId(), false);

        Map<UUID, String> segNames = new HashMap<>();
        if (currentSegments != null) {
            for (Segment s : currentSegments) {
                segNames.put(s.getId(), s.getName());
            }
        }

        Map<String, Integer> counts = new HashMap<>();
        for (Task t : currentTasks) {
            counts.merge(t.getStatus(), 1, Integer::sum);
            taskModel.addRow(new Object[]{
                t.getDisplayId(),
                t.getTitle(),
                segNames.getOrDefault(t.getSegmentId(), "-"),
                t.getStatus(),
                t.getPriority(),
                t.getAssigneeUsername() != null ? t.getAssigneeUsername() : "-"
            });
        }
        for (Map.Entry<String, JLabel> en : statusChipCounts.entrySet()) {
            en.getValue().setText(String.valueOf(counts.getOrDefault(en.getKey(), 0)));
        }
    }

    // [REVISI] Tambah task baru dengan kategori status yang dipilih
    private void tambahTask() {
        if (currentProject == null) {
            JOptionPane.showMessageDialog(this, "Belum ada project yang dipilih.");
            return;
        }
        String title = txtNewTask.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Judul task wajib diisi!");
            return;
        }
        Segment seg = (Segment) cmbTaskSegment.getSelectedItem();
        if (seg == null) {
            JOptionPane.showMessageDialog(this, "Buat segment terlebih dahulu sebelum menambah task.");
            return;
        }
        String status = (String) cmbTaskStatus.getSelectedItem();
        String priority = (String) cmbTaskPriority.getSelectedItem();

        String res = Task.create(currentProject.getId(), currentProject.getKey(), seg.getId(),
                title, priority, status, null,
                currentUser != null ? currentUser.getId() : null);
        if ("SUCCESS".equals(res)) {
            txtNewTask.setText("");
            reloadTasks();
        } else {
            JOptionPane.showMessageDialog(this, res, "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    // [REVISI] Ubah status task yang dipilih di tabel
    private void ubahStatusTerpilih() {
        int row = tblTask.getSelectedRow();
        if (row < 0 || currentTasks == null || row >= currentTasks.size()) {
            JOptionPane.showMessageDialog(this, "Pilih task di tabel terlebih dahulu!");
            return;
        }
        Task t = currentTasks.get(row);
        String newStatus = (String) cmbChangeStatus.getSelectedItem();
        if (Task.updateStatus(t.getId(), newStatus)) {
            reloadTasks();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal mengubah status task.", "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel buildSegmentCard(Segment seg) {
        UIComponents.RoundedPanel card = new UIComponents.RoundedPanel(18, new Color(255, 255, 255, 185));
        card.setBorderColor(new Color(255, 255, 255, 230));
        card.setPreferredSize(new Dimension(240, 190));
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Bagian Atas: Nama Segment & Badge Posisi
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel lblName = new JLabel(seg.getName());
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblName.setForeground(UIComponents.TEXT_DARK);

        UIComponents.RoundedPanel posBadge = new UIComponents.RoundedPanel(10, new Color(241, 245, 249));
        posBadge.setBorder(new EmptyBorder(3, 8, 3, 8));
        JLabel lblPos = new JLabel("#" + seg.getPosition());
        lblPos.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblPos.setForeground(UIComponents.TEXT_MUTED);
        posBadge.add(lblPos);

        top.add(lblName, BorderLayout.WEST);
        top.add(posBadge, BorderLayout.EAST);

        // Info tengah
        JLabel lblInfo = new JLabel("<html>Kolom alur kerja Kanban pada proyek ini.</html>");
        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblInfo.setForeground(UIComponents.TEXT_MUTED);

        // Tombol Edit & Hapus di Bawah
        JPanel actions = new JPanel(new GridLayout(1, 2, 8, 0));
        actions.setOpaque(false);

        UIComponents.RoundedButton btnEdit = new UIComponents.RoundedButton("Edit", new Color(224, 242, 254));
        btnEdit.setForeground(new Color(3, 105, 161));
        btnEdit.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnEdit.addActionListener(e -> showEditDialog(seg));

        UIComponents.RoundedButton btnHapus = new UIComponents.RoundedButton("Hapus", new Color(254, 226, 226));
        btnHapus.setForeground(new Color(185, 28, 28));
        btnHapus.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnHapus.addActionListener(e -> hapusSegment(seg));

        actions.add(btnEdit);
        actions.add(btnHapus);

        card.add(top, BorderLayout.NORTH);
        card.add(lblInfo, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildAddSegmentCard(Project selectedProject) {
        UIComponents.RoundedPanel addCard = new UIComponents.RoundedPanel(18, new Color(255, 255, 255, 165));
        addCard.setBorderColor(new Color(255, 255, 255, 225));
        addCard.setPreferredSize(new Dimension(245, 190));
        addCard.setLayout(new BoxLayout(addCard, BoxLayout.Y_AXIS));
        addCard.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel lblAdd = new JLabel("Add segment");
        lblAdd.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblAdd.setForeground(UIComponents.TEXT_DARK);
        lblAdd.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtNewSegment = new UIComponents.RoundedTextField("New segment");
        txtNewSegment.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtNewSegment.setAlignmentX(Component.LEFT_ALIGNMENT);

        UIComponents.GradientButton btnAdd = new UIComponents.GradientButton(
                "Add segment", UIComponents.PINK_START, UIComponents.PINK_END);
        btnAdd.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnAdd.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAdd.addActionListener(e -> {
            String name = txtNewSegment.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama segment wajib diisi!");
                return;
            }
            String res = Segment.create(selectedProject.getId(), name);
            if ("SUCCESS".equals(res)) {
                txtNewSegment.setText("");
                reloadSegments();
            } else {
                JOptionPane.showMessageDialog(this, res, "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        });

        addCard.add(lblAdd);
        addCard.add(Box.createVerticalStrut(12));
        addCard.add(txtNewSegment);
        addCard.add(Box.createVerticalStrut(12));
        addCard.add(btnAdd);
        return addCard;
    }

    private void showEditDialog(Segment seg) {
        JTextField txtNama = new JTextField(seg.getName());
        JTextField txtPosisi = new JTextField(String.valueOf(seg.getPosition()));

        Object[] fields = {
            "Nama Segment:", txtNama,
            "Urutan Posisi:", txtPosisi
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Edit Segment", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                String newName = txtNama.getText().trim();
                int newPos = Integer.parseInt(txtPosisi.getText().trim());
                String res = Segment.update(seg.getId(), newName, newPos);
                if ("SUCCESS".equals(res)) {
                    reloadSegments();
                } else {
                    JOptionPane.showMessageDialog(this, res, "Gagal", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Posisi harus berupa angka!");
            }
        }
    }

    private void hapusSegment(Segment seg) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin menghapus segment \"" + seg.getName() + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String res = Segment.delete(seg.getId());
            if ("SUCCESS".equals(res)) {
                reloadSegments();
            } else {
                JOptionPane.showMessageDialog(this, res, "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel createSimpleNavBar() {
        UIComponents.RoundedPanel navBar = new UIComponents.RoundedPanel(0, new Color(255, 255, 255, 165));
        navBar.setBorderColor(new Color(255, 255, 255, 210));
        navBar.setLayout(new BorderLayout());
        navBar.setPreferredSize(new Dimension(0, 56));
        navBar.setBorder(new EmptyBorder(8, 22, 8, 22));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        leftPanel.setOpaque(false);

        UIComponents.GradientBadge logoIcon = new UIComponents.GradientBadge("D", new Color(59, 130, 246), new Color(37, 99, 235), 10);
        logoIcon.setPreferredSize(new Dimension(28, 28));
        logoIcon.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel lblBrand = new JLabel("Doto");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBrand.setForeground(UIComponents.TEXT_DARK);
        lblBrand.setBorder(new EmptyBorder(0, 0, 0, 14));

        leftPanel.add(logoIcon);
        leftPanel.add(lblBrand);

        String[] tabs = {"Welcome", "Projects"};
        for (String tab : tabs) {
            boolean isActive = tab.equalsIgnoreCase("Projects");
            UIComponents.RoundedButton btnTab = new UIComponents.RoundedButton(tab, isActive ? new Color(15, 23, 42) : new Color(0, 0, 0, 0));
            btnTab.setBorderColor(null);
            btnTab.setRadius(16);
            btnTab.setFont(new Font("Segoe UI", isActive ? Font.BOLD : Font.PLAIN, 12));
            btnTab.setForeground(isActive ? Color.WHITE : UIComponents.TEXT_MUTED);
            btnTab.setBorder(new EmptyBorder(6, 14, 6, 14));
            btnTab.addActionListener(e -> {
                if (!isActive) {
                    UIComponents.navigateToTab(this, currentUser, tab);
                }
            });
            leftPanel.add(btnTab);
        }

        navBar.add(leftPanel, BorderLayout.WEST);
        return navBar;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SegmentDoto().setVisible(true));
    }
}
