package id.ac.polinema;

import id.ac.polinema.backend.Project;
import id.ac.polinema.backend.User;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class ProjectsDoto extends JFrame {

    private final User currentUser;
    private JPanel projectsGridPanel;
    private JLabel lblProjectCount;
    private UIComponents.RoundedTextField txtKey;
    private UIComponents.RoundedTextField txtName;

    public ProjectsDoto() {
        this(null);
    }

    public ProjectsDoto(User user) {
        this.currentUser = (user != null) ? user : User.findFirstUser();

        setTitle("Doto - Projects Workspace");
        setSize(1240, 720);
        setMinimumSize(new Dimension(1024, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        UIComponents.PastelBackgroundPanel root = new UIComponents.PastelBackgroundPanel();
        root.add(UIComponents.createTopNavBar(this, currentUser, "Projects", null), BorderLayout.NORTH);

        // Konten Tengah
        JPanel mainContent = new JPanel();
        mainContent.setOpaque(false);
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBorder(new EmptyBorder(32, 140, 40, 140));

        // Header Workspace
        JLabel lblEyebrow = new JLabel("WORKSPACE");
        lblEyebrow.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblEyebrow.setForeground(UIComponents.ACCENT_PINK);
        lblEyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel("Projects");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(UIComponents.TEXT_DARK);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblProjectCount = new JLabel("Loading projects...");
        lblProjectCount.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblProjectCount.setForeground(UIComponents.TEXT_MUTED);
        lblProjectCount.setBorder(new EmptyBorder(4, 0, 20, 0));
        lblProjectCount.setAlignmentX(Component.LEFT_ALIGNMENT);

        mainContent.add(lblEyebrow);
        mainContent.add(lblTitle);
        mainContent.add(lblProjectCount);

        // Split Row: Kiri "All projects" (lebar) & Kanan "New project" (form)
        JPanel splitPanel = new JPanel(new BorderLayout(20, 0));
        splitPanel.setOpaque(false);
        splitPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        splitPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 360));

        // Kiri: Card All projects
        UIComponents.RoundedPanel allProjectsCard = new UIComponents.RoundedPanel(20, new Color(255, 255, 255, 165));
        allProjectsCard.setBorderColor(new Color(255, 255, 255, 230));
        allProjectsCard.setLayout(new BorderLayout(0, 14));
        allProjectsCard.setBorder(new EmptyBorder(20, 22, 22, 22));

        JLabel lblAllTitle = new JLabel("All projects");
        lblAllTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblAllTitle.setForeground(UIComponents.TEXT_DARK);
        allProjectsCard.add(lblAllTitle, BorderLayout.NORTH);

        projectsGridPanel = new JPanel(new GridLayout(0, 3, 14, 14));
        projectsGridPanel.setOpaque(false);
        refreshProjectCards();

        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setOpaque(false);
        gridWrapper.add(projectsGridPanel, BorderLayout.NORTH);

        JScrollPane gridScroll = new JScrollPane(gridWrapper);
        gridScroll.setOpaque(false);
        gridScroll.getViewport().setOpaque(false);
        gridScroll.setBorder(null);
        gridScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        gridScroll.getVerticalScrollBar().setUnitIncrement(14);
        allProjectsCard.add(gridScroll, BorderLayout.CENTER);

        // Kanan: Card New project
        UIComponents.RoundedPanel newProjectCard = new UIComponents.RoundedPanel(20, new Color(255, 255, 255, 175));
        newProjectCard.setBorderColor(new Color(255, 255, 255, 235));
        newProjectCard.setPreferredSize(new Dimension(280, 270));
        newProjectCard.setLayout(new BoxLayout(newProjectCard, BoxLayout.Y_AXIS));
        newProjectCard.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblNewTitle = new JLabel("New project");
        lblNewTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNewTitle.setForeground(UIComponents.TEXT_DARK);
        lblNewTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKey = new JLabel("Key");
        lblKey.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblKey.setForeground(UIComponents.TEXT_MUTED);
        lblKey.setBorder(new EmptyBorder(12, 0, 4, 0));
        lblKey.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtKey = new UIComponents.RoundedTextField("KEY (e.g. WEB)");
        txtKey.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtKey.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblName = new JLabel("Name");
        lblName.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblName.setForeground(UIComponents.TEXT_MUTED);
        lblName.setBorder(new EmptyBorder(10, 0, 4, 0));
        lblName.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtName = new UIComponents.RoundedTextField("Project name");
        txtName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtName.setAlignmentX(Component.LEFT_ALIGNMENT);

        UIComponents.GradientButton btnCreate = new UIComponents.GradientButton(
                "Create project", UIComponents.PINK_START, UIComponents.PINK_END);
        btnCreate.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnCreate.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnCreate.addActionListener(e -> createNewProject());

        newProjectCard.add(lblNewTitle);
        newProjectCard.add(lblKey);
        newProjectCard.add(txtKey);
        newProjectCard.add(lblName);
        newProjectCard.add(txtName);
        newProjectCard.add(Box.createVerticalStrut(16));
        newProjectCard.add(btnCreate);

        splitPanel.add(allProjectsCard, BorderLayout.CENTER);
        splitPanel.add(newProjectCard, BorderLayout.EAST);

        mainContent.add(splitPanel);
        root.add(mainContent, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void refreshProjectCards() {
        projectsGridPanel.removeAll();
        List<Project> projectList = Project.getAllForUser(currentUser != null ? currentUser.getId() : null);

        Color[][] palettes = {
                {new Color(59, 130, 246), new Color(168, 85, 247)},
                {new Color(236, 72, 153), new Color(139, 92, 246)},
                {new Color(168, 85, 247), new Color(236, 72, 153)}
        };

        if (projectList.isEmpty()) {
            JLabel empty = new JLabel("Belum ada project yang Anda ikuti. Buat baru atau minta di-invite.");
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            empty.setForeground(UIComponents.TEXT_MUTED);
            projectsGridPanel.add(empty);
        } else {
            for (int i = 0; i < projectList.size(); i++) {
                Color[] pair = palettes[i % palettes.length];
                projectsGridPanel.add(createProjectCard(projectList.get(i), pair[0], pair[1]));
            }
        }

        lblProjectCount.setText(projectList.size() + " projects — pick one to open its board.");
        projectsGridPanel.revalidate();
        projectsGridPanel.repaint();
    }

    private void createNewProject() {
        String key = txtKey.getText().trim().toUpperCase();
        String name = txtName.getText().trim();

        if (key.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Key dan Name project wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Project created = Project.create(key, name, currentUser != null ? currentUser.getId() : null);
        if (created != null) {
            txtKey.setText("");
            txtName.setText("");
            refreshProjectCards();
            JOptionPane.showMessageDialog(this, "Project '" + created.getName() + "' berhasil disimpan ke database!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new SegmentDoto(currentUser, created).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan project ke database.", "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createProjectCard(Project project, Color c1, Color c2) {
        UIComponents.RoundedPanel card = new UIComponents.RoundedPanel(16, new Color(255, 255, 255, 235));
        card.setBorderColor(new Color(226, 232, 240));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        card.setPreferredSize(new Dimension(210, 155));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        UIComponents.GradientBadge badge = new UIComponents.GradientBadge(project.getKey(), c1, c2, 10);
        badge.setPreferredSize(new Dimension(Math.max(36, project.getKey().length() * 10 + 16), 28));
        badge.setMaximumSize(new Dimension(Math.max(36, project.getKey().length() * 10 + 16), 28));
        badge.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblName = new JLabel(project.getName());
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblName.setForeground(UIComponents.TEXT_DARK);
        lblName.setBorder(new EmptyBorder(10, 0, 4, 0));
        lblName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblOpen = new JLabel("Open board →");
        lblOpen.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblOpen.setForeground(UIComponents.TEXT_MUTED);
        lblOpen.setBorder(new EmptyBorder(0, 0, 8, 0));
        lblOpen.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        bottomRow.setOpaque(false);
        bottomRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        bottomRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        boolean isOwner = currentUser != null && currentUser.getId() != null
                && currentUser.getId().equals(project.getCreatedBy());

        UIComponents.RoundedButton btnAnggota = new UIComponents.RoundedButton("Anggota", new Color(224, 242, 254));
        btnAnggota.setForeground(new Color(3, 105, 161));
        btnAnggota.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnAnggota.setBorder(new EmptyBorder(4, 10, 4, 10));
        btnAnggota.addActionListener(e -> showMembersDialog(project, isOwner));

        UIComponents.RoundedButton btnHapus = new UIComponents.RoundedButton("Hapus",
                isOwner ? new Color(254, 226, 226) : new Color(241, 245, 249));
        btnHapus.setForeground(isOwner ? new Color(185, 28, 28) : new Color(148, 163, 184));
        btnHapus.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnHapus.setBorder(new EmptyBorder(4, 10, 4, 10));
        btnHapus.addActionListener(e -> {
            if (!isOwner) {
                JOptionPane.showMessageDialog(
                        this,
                        "Akses ditolak! Anda hanya dapat menghapus project buatan Anda sendiri.",
                        "Tidak Diizinkan",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Yakin ingin menghapus project \"" + project.getName() + "\" beserta semua segment dan task di dalamnya?",
                    "Konfirmasi Hapus Project",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                String res = Project.delete(project.getId(), currentUser.getId());
                if ("SUCCESS".equals(res)) {
                    refreshProjectCards();
                } else {
                    JOptionPane.showMessageDialog(this, res, "Gagal", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        bottomRow.add(btnAnggota);
        bottomRow.add(btnHapus);

        card.add(badge);
        card.add(lblName);
        card.add(lblOpen);
        card.add(bottomRow);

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
                dispose();
                new SegmentDoto(currentUser, project).setVisible(true);
            }

        });

        return card;
    }

    private void showMembersDialog(Project project, boolean isOwner) {
        JDialog dialog = new JDialog(this, "Anggota Project: " + project.getName(), true);
        dialog.setSize(420, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(12, 12));

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(new EmptyBorder(14, 16, 14, 16));

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> listView = new JList<>(listModel);
        java.util.List<User> currentMembers = new java.util.ArrayList<>();

        Runnable reloadMembers = () -> {
            listModel.clear();
            currentMembers.clear();
            currentMembers.addAll(Project.getMembers(project.getId()));
            for (User m : currentMembers) {
                String tag = m.getId().equals(project.getCreatedBy()) ? " (Owner)" : "";
                listModel.addElement(m.getUsername() + " — " + m.getEmail() + tag);
            }
        };
        reloadMembers.run();

        content.add(new JLabel("Daftar Anggota Project:"), BorderLayout.NORTH);
        content.add(new JScrollPane(listView), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));

        if (isOwner) {
            JComboBox<User> cmbUsers = new JComboBox<>();
            for (User u : User.getAllUsers()) {
                cmbUsers.addItem(u);
            }
            cmbUsers.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof User u) {
                        setText(u.getUsername() + " (" + u.getEmail() + ")");
                    }
                    return this;
                }
            });

            JPanel addRow = new JPanel(new BorderLayout(8, 0));
            addRow.add(cmbUsers, BorderLayout.CENTER);
            JButton btnTambah = new JButton("+ Tambah");
            btnTambah.addActionListener(e -> {
                User picked = (User) cmbUsers.getSelectedItem();
                if (picked != null) {
                    String res = Project.addMember(project.getId(), picked.getId());
                    if ("SUCCESS".equals(res)) {
                        reloadMembers.run();
                    } else {
                        JOptionPane.showMessageDialog(dialog, res, "Gagal", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            addRow.add(btnTambah, BorderLayout.EAST);

            JButton btnKeluarkan = new JButton("Keluarkan Anggota Terpilih");
            btnKeluarkan.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnKeluarkan.addActionListener(e -> {
                int idx = listView.getSelectedIndex();
                if (idx < 0 || idx >= currentMembers.size()) {
                    JOptionPane.showMessageDialog(dialog, "Pilih anggota yang akan dikeluarkan terlebih dahulu.");
                    return;
                }
                User target = currentMembers.get(idx);
                if (target.getId().equals(project.getCreatedBy())) {
                    JOptionPane.showMessageDialog(dialog, "Pembuat project (Owner) tidak dapat dikeluarkan.");
                    return;
                }
                String res = Project.removeMember(project.getId(), target.getId());
                if ("SUCCESS".equals(res)) {
                    reloadMembers.run();
                } else {
                    JOptionPane.showMessageDialog(dialog, res, "Gagal", JOptionPane.ERROR_MESSAGE);
                }
            });

            bottomPanel.add(new JLabel("Invite Anggota Baru:"));
            bottomPanel.add(Box.createVerticalStrut(4));
            bottomPanel.add(addRow);
            bottomPanel.add(Box.createVerticalStrut(8));
            bottomPanel.add(btnKeluarkan);
        } else {
            JLabel lblNote = new JLabel("Hanya pembuat project (Owner) yang dapat menambah/mengeluarkan anggota.");
            lblNote.setForeground(Color.GRAY);
            bottomPanel.add(lblNote);
        }

        content.add(bottomPanel, BorderLayout.SOUTH);
        dialog.add(content, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ProjectsDoto().setVisible(true));
    }
}
