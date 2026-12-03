package id.ac.polinema;

import id.ac.polinema.backend.Project;
import id.ac.polinema.backend.Segment;
import id.ac.polinema.backend.Task;
import id.ac.polinema.backend.User;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class KanbanBoardDoto extends JFrame {

    private final User currentUser;
    private final Project currentProject;
    private JPanel columnsContainer;
    private JLabel lblProjMeta;
    private JCheckBox chkArchived;
    private UIComponents.RoundedTextField txtNewSegment;

    public KanbanBoardDoto() {
        this(null, null);
    }

    public KanbanBoardDoto(User user, String projectKey, String projectName) {
        this(user, Project.findByKey(projectKey));
    }

    public KanbanBoardDoto(User user, Project project) {
        this.currentUser = (user != null) ? user : User.findFirstUser();
        if (project != null) {
            this.currentProject = project;
        } else {
            List<Project> all = Project.getAll();
            this.currentProject = all.isEmpty() ? null : all.get(0);
        }

        String pKey = currentProject != null ? currentProject.getKey() : "PRJ";
        String pName = currentProject != null ? currentProject.getName() : "Belum Ada Project";

        setTitle("Doto - " + pName + " Kanban Board");
        setSize(1280, 740);
        setMinimumSize(new Dimension(1080, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        UIComponents.PastelBackgroundPanel root = new UIComponents.PastelBackgroundPanel();
        root.add(UIComponents.createTopNavBar(this, currentUser, "Projects", null), BorderLayout.NORTH);

        JPanel bodyWrapper = new JPanel(new BorderLayout(0, 16));
        bodyWrapper.setOpaque(false);
        bodyWrapper.setBorder(new EmptyBorder(20, 48, 24, 48));

        // Header Project Board
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));

        JLabel lblBreadcrumb = new JLabel("PROJECTS / " + pKey);
        lblBreadcrumb.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblBreadcrumb.setForeground(UIComponents.ACCENT_PINK);

        JLabel lblProjTitle = new JLabel(pName);
        lblProjTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblProjTitle.setForeground(UIComponents.TEXT_DARK);

        lblProjMeta = new JLabel("Memuat data board...");
        lblProjMeta.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblProjMeta.setForeground(UIComponents.TEXT_MUTED);

        titleBlock.add(lblBreadcrumb);
        titleBlock.add(lblProjTitle);
        titleBlock.add(lblProjMeta);

        // Tombol Kanan: Members & Show archived
        JPanel controlsRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        controlsRight.setOpaque(false);

        UIComponents.RoundedButton btnMembers = new UIComponents.RoundedButton("Members", new Color(216, 180, 254, 150));
        btnMembers.setForeground(new Color(126, 34, 206));
        btnMembers.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnMembers.setBorder(new EmptyBorder(7, 16, 7, 16));
        btnMembers.addActionListener(e -> showMembersDialog());

        UIComponents.RoundedPanel chkWrap = new UIComponents.RoundedPanel(14, new Color(255, 255, 255, 210));
        chkWrap.setBorderColor(new Color(226, 232, 240));
        chkWrap.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 4));
        chkArchived = new JCheckBox("Show archived");
        chkArchived.setOpaque(false);
        chkArchived.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkArchived.setForeground(UIComponents.TEXT_DARK);
        chkArchived.addActionListener(e -> reloadBoard());
        chkWrap.add(chkArchived);

        controlsRight.add(btnMembers);
        controlsRight.add(chkWrap);

        headerPanel.add(titleBlock, BorderLayout.WEST);
        headerPanel.add(controlsRight, BorderLayout.EAST);

        // Area Kolom Kanban (Scrollable Horizontal)
        columnsContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        columnsContainer.setOpaque(false);
        reloadBoard();

        JScrollPane scrollBoard = new JScrollPane(columnsContainer);
        scrollBoard.setOpaque(false);
        scrollBoard.getViewport().setOpaque(false);
        scrollBoard.setBorder(null);
        scrollBoard.getHorizontalScrollBar().setUnitIncrement(16);

        bodyWrapper.add(headerPanel, BorderLayout.NORTH);
        bodyWrapper.add(scrollBoard, BorderLayout.CENTER);

        root.add(bodyWrapper, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void reloadBoard() {
        columnsContainer.removeAll();
        if (currentProject == null) {
            lblProjMeta.setText("Belum ada project di database.");
            JLabel emptyMsg = new JLabel("Silakan buat project di menu Projects terlebih dahulu.");
            emptyMsg.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            emptyMsg.setForeground(UIComponents.TEXT_MUTED);
            columnsContainer.add(emptyMsg);
            columnsContainer.revalidate();
            columnsContainer.repaint();
            return;
        }

        List<Segment> segments = Segment.getByProject(currentProject.getId());
        List<Task> allTasks = Task.getByProject(currentProject.getId(), chkArchived.isSelected());

        int archiveHours = currentProject.getArchiveAfterHours() > 0 ? currentProject.getArchiveAfterHours() : 72;
        lblProjMeta.setText(allTasks.size() + " tasks across " + segments.size()
                + " segments. Done tasks are archived after " + archiveHours + " hours.");

        for (Segment seg : segments) {
            List<Task> segTasks = new ArrayList<>();
            for (Task t : allTasks) {
                if (seg.getId().equals(t.getSegmentId())) {
                    segTasks.add(t);
                }
            }
            columnsContainer.add(buildSegmentColumnUI(seg, segTasks));
        }

        columnsContainer.add(buildAddSegmentColumn());
        columnsContainer.revalidate();
        columnsContainer.repaint();
    }

    private JPanel buildSegmentColumnUI(Segment seg, List<Task> segTasks) {
        UIComponents.RoundedPanel colCard = new UIComponents.RoundedPanel(18, new Color(255, 255, 255, 155));
        colCard.setBorderColor(new Color(255, 255, 255, 220));
        colCard.setLayout(new BorderLayout(0, 8));
        colCard.setBorder(new EmptyBorder(14, 14, 14, 14));
        colCard.setPreferredSize(new Dimension(265, 520));

        // Header Kolom Segment
        JPanel colHeader = new JPanel(new BorderLayout());
        colHeader.setOpaque(false);
        JLabel lblSegName = new JLabel(seg.getName());
        lblSegName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSegName.setForeground(UIComponents.TEXT_DARK);

        UIComponents.RoundedPanel countBadge = new UIComponents.RoundedPanel(12, new Color(241, 245, 249));
        countBadge.setPreferredSize(new Dimension(26, 22));
        countBadge.setLayout(new GridBagLayout());
        JLabel lblCount = new JLabel(String.valueOf(segTasks.size()));
        lblCount.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblCount.setForeground(UIComponents.TEXT_MUTED);
        countBadge.add(lblCount);

        colHeader.add(lblSegName, BorderLayout.WEST);
        colHeader.add(countBadge, BorderLayout.EAST);

        // Isi Status Groups
        JPanel groupsPanel = new JPanel();
        groupsPanel.setOpaque(false);
        groupsPanel.setLayout(new BoxLayout(groupsPanel, BoxLayout.Y_AXIS));

        List<String> statuses = Arrays.asList("Idea", "Todo", "In Progress", "Needs Review", "Done");
        for (String status : statuses) {
            List<Task> matching = new ArrayList<>();
            for (Task t : segTasks) {
                if (status.equalsIgnoreCase(t.getStatus())) {
                    matching.add(t);
                }
            }

            JPanel statusHeader = new JPanel(new BorderLayout());
            statusHeader.setOpaque(false);
            statusHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
            statusHeader.setBorder(new EmptyBorder(6, 2, 4, 2));
            statusHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblStatus = new JLabel("• " + status.toUpperCase());
            lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 10));
            lblStatus.setForeground(getStatusDotColor(status));

            JLabel lblStatusCount = new JLabel(String.valueOf(matching.size()));
            lblStatusCount.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            lblStatusCount.setForeground(UIComponents.TEXT_MUTED);

            statusHeader.add(lblStatus, BorderLayout.WEST);
            statusHeader.add(lblStatusCount, BorderLayout.EAST);
            groupsPanel.add(statusHeader);

            for (Task task : matching) {
                groupsPanel.add(buildTaskCard(task));
                groupsPanel.add(Box.createVerticalStrut(6));
            }
        }

        // Tombol "+ Task" di bawah kolom
        UIComponents.RoundedButton btnAddTask = new UIComponents.RoundedButton("+ Task", new Color(255, 255, 255, 120));
        btnAddTask.setBorderColor(new Color(236, 72, 153, 90));
        btnAddTask.setForeground(UIComponents.ACCENT_PINK);
        btnAddTask.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnAddTask.setPreferredSize(new Dimension(0, 32));
        btnAddTask.addActionListener(e -> showAddTaskDialog(seg));

        JScrollPane innerScroll = new JScrollPane(groupsPanel);
        innerScroll.setOpaque(false);
        innerScroll.getViewport().setOpaque(false);
        innerScroll.setBorder(null);
        innerScroll.getVerticalScrollBar().setUnitIncrement(12);

        colCard.add(colHeader, BorderLayout.NORTH);
        colCard.add(innerScroll, BorderLayout.CENTER);
        colCard.add(btnAddTask, BorderLayout.SOUTH);

        return colCard;
    }

    private JPanel buildTaskCard(Task task) {
        UIComponents.RoundedPanel card = new UIComponents.RoundedPanel(12, Color.WHITE);
        card.setBorderColor(new Color(226, 232, 240));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(10, 12, 10, 12));
        card.setMaximumSize(new Dimension(235, 135));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Baris atas: Display ID + Badge Priority
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblId = new JLabel(task.getDisplayId() != null ? task.getDisplayId() : "TASK");
        lblId.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblId.setForeground(UIComponents.ACCENT_PINK);

        String prio = task.getPriority() != null ? task.getPriority() : "MEDIUM";
        boolean isUrgent = "URGENT".equalsIgnoreCase(prio);
        UIComponents.RoundedPanel prioBadge = new UIComponents.RoundedPanel(8,
                isUrgent ? new Color(254, 226, 226) : new Color(254, 243, 199));
        prioBadge.setBorder(new EmptyBorder(2, 6, 2, 6));
        JLabel lblPrio = new JLabel(prio);
        lblPrio.setFont(new Font("Segoe UI", Font.BOLD, 9));
        lblPrio.setForeground(isUrgent ? new Color(220, 38, 38) : new Color(217, 119, 6));
        prioBadge.add(lblPrio);

        topRow.add(lblId, BorderLayout.WEST);
        topRow.add(prioBadge, BorderLayout.EAST);

        JLabel lblTitle = new JLabel("<html><body style='width:185px'>" + task.getTitle() + "</body></html>");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblTitle.setForeground(UIComponents.TEXT_DARK);
        lblTitle.setBorder(new EmptyBorder(4, 0, 4, 0));
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        String assignee = task.getAssigneeUsername() != null ? "@" + task.getAssigneeUsername() : "@unassigned";
        String dateStr = task.getCreatedAt() != null
                ? new SimpleDateFormat("yyyy-MM-dd").format(task.getCreatedAt())
                : "-";
        JLabel lblMeta = new JLabel(assignee + " · " + dateStr);
        lblMeta.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblMeta.setForeground(UIComponents.TEXT_MUTED);
        lblMeta.setBorder(new EmptyBorder(0, 0, 6, 0));
        lblMeta.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Dropdown status tersambung ke database
        String[] opts = {"Idea", "Todo", "In Progress", "Needs Review", "Done"};
        JComboBox<String> cbStatus = new JComboBox<>(opts);
        cbStatus.setSelectedItem(task.getStatus());
        cbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        cbStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        cbStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbStatus.addActionListener(e -> {
            String newStatus = (String) cbStatus.getSelectedItem();
            if (newStatus != null && !newStatus.equals(task.getStatus())) {
                if (Task.updateStatus(task.getId(), newStatus)) {
                    reloadBoard();
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal memperbarui status task di database.");
                }
            }
        });

        card.add(topRow);
        card.add(lblTitle);
        card.add(lblMeta);
        card.add(cbStatus);
        return card;
    }

    private JPanel buildAddSegmentColumn() {
        UIComponents.RoundedPanel addSegCard = new UIComponents.RoundedPanel(18, new Color(255, 255, 255, 165));
        addSegCard.setBorderColor(new Color(255, 255, 255, 225));
        addSegCard.setPreferredSize(new Dimension(245, 150));
        addSegCard.setLayout(new BoxLayout(addSegCard, BoxLayout.Y_AXIS));
        addSegCard.setBorder(new EmptyBorder(16, 16, 16, 16));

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
            String res = Segment.create(currentProject.getId(), name);
            if ("SUCCESS".equals(res)) {
                txtNewSegment.setText("");
                reloadBoard();
            } else {
                JOptionPane.showMessageDialog(this, res, "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        });

        addSegCard.add(lblAdd);
        addSegCard.add(Box.createVerticalStrut(10));
        addSegCard.add(txtNewSegment);
        addSegCard.add(Box.createVerticalStrut(10));
        addSegCard.add(btnAdd);
        return addSegCard;
    }

    private void showAddTaskDialog(Segment seg) {
        JTextField txtTitle = new JTextField();
        JComboBox<String> cbPrio = new JComboBox<>(new String[]{"low", "medium", "high", "urgent"});
        cbPrio.setSelectedItem("high");
        JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Idea", "Todo", "In Progress", "Needs Review", "Done"});
        cbStatus.setSelectedItem("Todo");

        List<User> users = User.getAllUsers();
        JComboBox<String> cbAssignee = new JComboBox<>();
        for (User u : users) {
            cbAssignee.addItem(u.getUsername());
        }

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
        form.add(new JLabel("Judul Task:"));
        form.add(txtTitle);
        form.add(new JLabel("Priority:"));
        form.add(cbPrio);
        form.add(new JLabel("Status:"));
        form.add(cbStatus);
        form.add(new JLabel("Assignee:"));
        form.add(cbAssignee);

        int opt = JOptionPane.showConfirmDialog(this, form, "Tambah Task di '" + seg.getName() + "'",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (opt == JOptionPane.OK_OPTION && !txtTitle.getText().trim().isEmpty()) {
            User selectedAssignee = null;
            int idx = cbAssignee.getSelectedIndex();
            if (idx >= 0 && idx < users.size()) {
                selectedAssignee = users.get(idx);
            }
            String res = Task.create(
                    currentProject.getId(),
                    currentProject.getKey(),
                    seg.getId(),
                    txtTitle.getText().trim(),
                    (String) cbPrio.getSelectedItem(),
                    (String) cbStatus.getSelectedItem(),
                    selectedAssignee != null ? selectedAssignee.getId() : null,
                    currentUser != null ? currentUser.getId() : null
            );
            if ("SUCCESS".equals(res)) {
                reloadBoard();
            } else {
                JOptionPane.showMessageDialog(this, res, "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showMembersDialog() {
        List<User> users = User.getAllUsers();
        StringBuilder sb = new StringBuilder("Daftar Pengguna Terdaftar:\n");
        for (User u : users) {
            sb.append("• @").append(u.getUsername()).append(" (").append(u.getEmail()).append(")\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Project Members", JOptionPane.INFORMATION_MESSAGE);
    }

    private Color getStatusDotColor(String status) {
        switch (status.toLowerCase()) {
            case "idea": return new Color(139, 92, 246);
            case "todo": return new Color(59, 130, 246);
            case "in progress": return new Color(245, 158, 11);
            case "needs review": return new Color(20, 184, 166);
            case "done": return new Color(34, 197, 94);
            default: return UIComponents.TEXT_MUTED;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KanbanBoardDoto().setVisible(true));
    }
}
