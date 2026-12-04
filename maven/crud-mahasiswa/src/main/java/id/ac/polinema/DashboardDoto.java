package id.ac.polinema;

import id.ac.polinema.backend.Project;
import id.ac.polinema.backend.Task;
import id.ac.polinema.backend.User;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class DashboardDoto extends JFrame {

    private final User currentUser;
    private boolean sidebarCollapsed = false;
    private JPanel sidebarPanel;
    private final List<Project> projects;
    private final Map<String, Integer> statusCounts;

    public DashboardDoto() {
        this(null);
    }

    public DashboardDoto(User user) {
        User resolvedUser = (user != null) ? user : User.findFirstUser();
        this.currentUser = resolvedUser;

        String username = (resolvedUser != null && resolvedUser.getUsername() != null)
                ? resolvedUser.getUsername()
                : "fanlojianfraser";
        String email = (resolvedUser != null && resolvedUser.getEmail() != null)
                ? resolvedUser.getEmail()
                : "fanlojianfraser@gmail.com";

        this.projects = Project.getAll();
        this.statusCounts = Task.getStatusCountsForUser(resolvedUser != null ? resolvedUser.getId() : null);

        setTitle("Doto - Project Dashboard");
        setSize(1240, 720);
        setMinimumSize(new Dimension(1024, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        UIComponents.PastelBackgroundPanel root = new UIComponents.PastelBackgroundPanel();
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        // 1. SIDEBAR KIRI
        sidebarPanel = buildSidebar(username, email);
        root.add(sidebarPanel, BorderLayout.WEST);

        // 2. KONTEN UTAMA (Container Putih Rounded Besar)
        UIComponents.RoundedPanel mainContainer = new UIComponents.RoundedPanel(24, new Color(255, 255, 255, 215));
        mainContainer.setBorderColor(new Color(255, 255, 255, 240));
        mainContainer.setLayout(new BorderLayout());
        mainContainer.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Top Header: Welcome + Icon Lonceng
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);
        JLabel lblWelcome = new JLabel("Welcome to Doto, " + username);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblWelcome.setForeground(UIComponents.TEXT_DARK);

        UIComponents.RoundedButton btnNotif = new UIComponents.RoundedButton("🔔", new Color(248, 250, 252));
        btnNotif.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        btnNotif.setPreferredSize(new Dimension(36, 36));
        btnNotif.setRadius(18);
        btnNotif.addActionListener(e -> JOptionPane.showMessageDialog(this, "Belum ada notifikasi baru."));

        topHeader.add(lblWelcome, BorderLayout.WEST);
        topHeader.add(btnNotif, BorderLayout.EAST);

        // Body Content
        JPanel contentBody = new JPanel();
        contentBody.setOpaque(false);
        contentBody.setLayout(new BoxLayout(contentBody, BoxLayout.Y_AXIS));
        contentBody.setBorder(new EmptyBorder(20, 0, 0, 0));

        // 5 Kartu Status Ringkas dari database
        JPanel statsRow = new JPanel(new GridLayout(1, 5, 14, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] statusNames = { "Idea", "Todo", "In Progress", "Needs Review", "Done" };
        int totalTasks = 0;
        for (String status : statusNames) {
            int count = statusCounts.getOrDefault(status, 0);
            totalTasks += count;
            statsRow.add(createStatCard(String.valueOf(count), status));
        }
        contentBody.add(statsRow);

        int doneCount = statusCounts.getOrDefault("Done", 0);
        int percent = totalTasks > 0 ? (int) Math.round((doneCount * 100.0) / totalTasks) : 0;

        // Progress Bar + Text X% done
        JPanel progressRow = new JPanel(new BorderLayout(14, 0));
        progressRow.setOpaque(false);
        progressRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        progressRow.setBorder(new EmptyBorder(14, 0, 10, 0));
        progressRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setValue(percent);
        progressBar.setPreferredSize(new Dimension(0, 6));
        progressBar.setBackground(new Color(226, 232, 240));
        progressBar.setForeground(UIComponents.PINK_START);
        progressBar.setBorderPainted(false);

        JLabel lblProgressInfo = new JLabel(
                percent + "% done · " + doneCount + " of " + totalTasks + " tasks assigned to you");
        lblProgressInfo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblProgressInfo.setForeground(UIComponents.TEXT_MUTED);

        JPanel barWrapper = new JPanel(new GridBagLayout());
        barWrapper.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        barWrapper.add(progressBar, gbc);

        progressRow.add(barWrapper, BorderLayout.CENTER);
        progressRow.add(lblProgressInfo, BorderLayout.EAST);
        contentBody.add(progressRow);

        // Section: Progress per project
        JLabel lblSection = new JLabel("Progress per project");
        lblSection.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSection.setForeground(UIComponents.TEXT_DARK);
        lblSection.setBorder(new EmptyBorder(12, 0, 2, 0));
        lblSection.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentBody.add(lblSection);

        String subText = totalTasks == 0
                ? "No tasks assigned to you yet."
                : "You have " + totalTasks + " active tasks across " + projects.size() + " projects.";
        JLabel lblSectionSub = new JLabel(subText);
        lblSectionSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSectionSub.setForeground(UIComponents.TEXT_MUTED);
        lblSectionSub.setBorder(new EmptyBorder(0, 0, 16, 0));
        lblSectionSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentBody.add(lblSectionSub);

        // Ambil project pertama dari database untuk shortcut
        Project firstProject = projects.isEmpty() ? null : projects.get(0);
        String firstKey = firstProject != null ? firstProject.getKey() : "PRJ";
        String firstName = firstProject != null ? firstProject.getName() : "Project Board";

        // 4 Kartu Shortcut Aksi
        JPanel actionCardsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        actionCardsRow.setOpaque(false);
        actionCardsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));
        actionCardsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        actionCardsRow.add(createShortcutCard(
                firstKey, new Color(59, 130, 246), new Color(168, 85, 247),
                firstName + " — Calendar",
                "See task deadlines on the calendar, upcoming schedule, and filter by team member →",
                () -> JOptionPane.showMessageDialog(this, "Membuka tampilan Calendar " + firstName)));
        actionCardsRow.add(createShortcutCard(
                firstKey, new Color(236, 72, 153), new Color(139, 92, 246),
                firstName + " — Kanban Board",
                "Manage segment columns, task cards, and activity history →",
                () -> openKanban(firstProject)));
        actionCardsRow.add(createShortcutCard(
                "AI", new Color(219, 39, 119), new Color(147, 51, 234),
                "AI Agent Assistant",
                "Create tasks, change status/priority, and summarize the board with your approval →",
                () -> JOptionPane.showMessageDialog(this, "Membuka AI Agent Assistant")));
        actionCardsRow.add(createShortcutCard(
                "ALL", new Color(168, 85, 247), new Color(236, 72, 153),
                "All Projects (" + projects.size() + ")",
                "Manage all team projects and API token settings →",
                () -> {
                    dispose();
                    new ProjectsDoto(currentUser).setVisible(true);
                }));

        contentBody.add(actionCardsRow);

        mainContainer.add(topHeader, BorderLayout.NORTH);
        mainContainer.add(contentBody, BorderLayout.CENTER);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.setBorder(new EmptyBorder(0, 10, 0, 0));
        centerWrapper.add(mainContainer, BorderLayout.CENTER);

        root.add(centerWrapper, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void openKanban(Project project) {
        if (project == null) {
            JOptionPane.showMessageDialog(this, "Belum ada project di database. Silakan buat project terlebih dahulu.");
            dispose();
            new ProjectsDoto(currentUser).setVisible(true);
            return;
        }
        dispose();
        new KanbanBoardDoto(currentUser, project).setVisible(true);
    }

    private JPanel buildSidebar(String username, String email) {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(new EmptyBorder(8, 8, 8, 10));

        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));

        // Brand Logo Doto
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        brandPanel.setOpaque(false);
        brandPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        UIComponents.GradientBadge brandIcon = new UIComponents.GradientBadge("D", new Color(59, 130, 246),
                new Color(37, 99, 235), 10);
        brandIcon.setPreferredSize(new Dimension(32, 32));
        brandIcon.setFont(new Font("Segoe UI", Font.BOLD, 15));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel lblDoto = new JLabel("Doto");
        lblDoto.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblDoto.setForeground(UIComponents.TEXT_DARK);
        JLabel lblSub = new JLabel("Team Task & AI Agent Management");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        lblSub.setForeground(UIComponents.TEXT_MUTED);
        brandText.add(lblDoto);
        brandText.add(lblSub);

        brandPanel.add(brandIcon);
        brandPanel.add(brandText);
        topStack.add(brandPanel);
        topStack.add(Box.createVerticalStrut(12));

        // User Profile Card
        UIComponents.RoundedPanel profileCard = new UIComponents.RoundedPanel(16, new Color(255, 255, 255, 190));
        profileCard.setBorderColor(new Color(255, 255, 255, 230));
        profileCard.setLayout(new BorderLayout(8, 0));
        profileCard.setBorder(new EmptyBorder(8, 10, 8, 10));
        profileCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        profileCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        UIComponents.GradientBadge avatar = new UIComponents.GradientBadge(
                username.substring(0, 1).toUpperCase(),
                new Color(234, 88, 12), new Color(219, 39, 119), 26);
        avatar.setPreferredSize(new Dimension(30, 30));

        JPanel userInfo = new JPanel();
        userInfo.setOpaque(false);
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        JLabel lblUName = new JLabel(username);
        lblUName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUName.setForeground(UIComponents.TEXT_DARK);
        JLabel lblUEmail = new JLabel(email);
        lblUEmail.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblUEmail.setForeground(UIComponents.TEXT_MUTED);
        userInfo.add(lblUName);
        userInfo.add(lblUEmail);

        JLabel lblChevron = new JLabel("^");
        lblChevron.setForeground(UIComponents.TEXT_MUTED);

        profileCard.add(avatar, BorderLayout.WEST);
        profileCard.add(userInfo, BorderLayout.CENTER);
        profileCard.add(lblChevron, BorderLayout.EAST);
        topStack.add(profileCard);
        topStack.add(Box.createVerticalStrut(14));

        // Sidebar Navigation Items
        topStack.add(createSidebarNavItem("⊞  Project Dashboard", true, () -> {
        }));
        topStack.add(createSidebarNavItem("☰  Task List", false,
                () -> openKanban(projects.isEmpty() ? null : projects.get(0))));
        topStack.add(createSidebarNavItem("🔑  API Tokens", false, () -> {
            dispose();
            new ApiTokensDoto(currentUser).setVisible(true);
        }));
        topStack.add(createSidebarNavItem("🤖  AI Agent", false,
                () -> JOptionPane.showMessageDialog(this, "Halaman AI Agent")));

        topStack.add(Box.createVerticalStrut(18));

        // Section Projects + Tombol '+'
        JPanel projHeader = new JPanel(new BorderLayout());
        projHeader.setOpaque(false);
        projHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        projHeader.setBorder(new EmptyBorder(0, 8, 0, 8));
        projHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblProjHeader = new JLabel("Projects");
        lblProjHeader.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblProjHeader.setForeground(UIComponents.TEXT_DARK);

        JButton btnAddProj = new JButton("+");
        btnAddProj.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnAddProj.setForeground(UIComponents.TEXT_DARK);
        btnAddProj.setContentAreaFilled(false);
        btnAddProj.setBorderPainted(false);
        btnAddProj.setFocusPainted(false);
        btnAddProj.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAddProj.addActionListener(e -> {
            dispose();
            new ProjectsDoto(currentUser).setVisible(true);
        });

        projHeader.add(lblProjHeader, BorderLayout.WEST);
        projHeader.add(btnAddProj, BorderLayout.EAST);
        topStack.add(projHeader);
        topStack.add(Box.createVerticalStrut(6));

        // Daftar Project dari PostgreSQL
        if (projects.isEmpty()) {
            JLabel lblEmpty = new JLabel("  (Belum ada project)");
            lblEmpty.setFont(new Font("Segoe UI", Font.ITALIC, 11));
            lblEmpty.setForeground(UIComponents.TEXT_MUTED);
            lblEmpty.setAlignmentX(Component.LEFT_ALIGNMENT);
            topStack.add(lblEmpty);
        } else {
            for (Project p : projects) {
                topStack.add(createSidebarProjectItem(p));
            }
        }

        // Bottom Menu: Settings & Collapse
        JPanel bottomStack = new JPanel();
        bottomStack.setOpaque(false);
        bottomStack.setLayout(new BoxLayout(bottomStack, BoxLayout.Y_AXIS));
        bottomStack.add(createSidebarNavItem("⚙  Settings", false,
                () -> JOptionPane.showMessageDialog(this, "Pengaturan Aplikasi")));
        bottomStack.add(createSidebarNavItem("<  Collapse", false, () -> {
            sidebarCollapsed = !sidebarCollapsed;
            sidebarPanel.setPreferredSize(new Dimension(sidebarCollapsed ? 65 : 235, 0));
            revalidate();
        }));

        sidebar.add(topStack, BorderLayout.NORTH);
        sidebar.add(bottomStack, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createSidebarNavItem(String text, boolean active, Runnable action) {
        JButton btn = new JButton(text);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
        btn.setForeground(active ? UIComponents.TEXT_DARK : new Color(51, 65, 85));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(7, 10, 7, 10));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JButton createSidebarProjectItem(Project project) {
        JButton btn = new JButton(">  " + project.getName());
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setForeground(new Color(51, 65, 85));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(5, 10, 5, 10));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> openKanban(project));
        return btn;
    }

    private JPanel createStatCard(String count, String label) {
        UIComponents.RoundedPanel card = new UIComponents.RoundedPanel(14, new Color(241, 245, 249, 210));
        card.setBorderColor(new Color(226, 232, 240));
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblCount = new JLabel(count);
        lblCount.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblCount.setForeground(UIComponents.TEXT_DARK);

        JLabel lblName = new JLabel(label);
        lblName.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblName.setForeground(UIComponents.TEXT_MUTED);

        card.add(lblCount, BorderLayout.WEST);
        card.add(lblName, BorderLayout.EAST);
        return card;
    }

    private JPanel createShortcutCard(String badgeText, Color c1, Color c2, String title, String desc,
            Runnable onClick) {
        UIComponents.RoundedPanel card = new UIComponents.RoundedPanel(16, Color.WHITE);
        card.setBorderColor(new Color(226, 232, 240));
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        UIComponents.GradientBadge badge = new UIComponents.GradientBadge(badgeText, c1, c2, 10);
        badge.setPreferredSize(new Dimension(Math.max(34, badgeText.length() * 9 + 14), 30));
        badgeRow.add(badge);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("<html><b>" + title + "</b></html>");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(UIComponents.TEXT_DARK);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDesc = new JLabel("<html><body style='width:165px'>" + desc + "</body></html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDesc.setForeground(UIComponents.TEXT_MUTED);
        lblDesc.setBorder(new EmptyBorder(4, 0, 0, 0));
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(lblTitle);
        textPanel.add(lblDesc);

        card.add(badgeRow, BorderLayout.NORTH);
        card.add(textPanel, BorderLayout.CENTER);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorderColor(UIComponents.PINK_END);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorderColor(new Color(226, 232, 240));
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.run();
            }
        });

        return card;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DashboardDoto().setVisible(true));
    }
}
