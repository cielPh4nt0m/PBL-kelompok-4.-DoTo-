package id.ac.polinema;

import id.ac.polinema.backend.Project;
import id.ac.polinema.backend.Segment;
import id.ac.polinema.backend.Task;
import id.ac.polinema.backend.User;
import java.awt.*;
import java.util.Collections;
import java.util.List;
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
        scrollCards.setPreferredSize(new Dimension(0, 345));
        scrollCards.getHorizontalScrollBar().setUnitIncrement(16);

        // ================= TABEL RINGKASAN SEGMENT (kiri bawah) =================
        UIComponents.RoundedPanel tableCard = new UIComponents.RoundedPanel(18, new Color(255, 255, 255, 195));
        tableCard.setBorderColor(new Color(255, 255, 255, 230));
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel lblTableTitle = new JLabel("Daftar Segment Aktif");
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTableTitle.setForeground(UIComponents.TEXT_DARK);

        String[] cols = {"No", "Posisi", "Nama Segment", "Prioritas", "Deskripsi Tugas", "ID Segment"};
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

        // ================= BAGIAN BAWAH: HANYA DAFTAR SEGMENT AKTIF =================
        JPanel centerPanel = new JPanel(new BorderLayout(0, 14));
        centerPanel.setOpaque(false);
        centerPanel.add(scrollCards, BorderLayout.NORTH);
        centerPanel.add(tableCard, BorderLayout.CENTER);

        bodyWrapper.add(headerPanel, BorderLayout.NORTH);
        bodyWrapper.add(centerPanel, BorderLayout.CENTER);

        root.add(bodyWrapper, BorderLayout.CENTER);
        setContentPane(root);

        loadProjects(initialProject);
    }

    private void loadProjects(Project initialProject) {
        if (initialProject != null) {
            this.currentProject = initialProject;
        } else {
            List<Project> projects = Project.getAllForUser(currentUser != null ? currentUser.getId() : null);
            this.currentProject = projects.isEmpty() ? null : projects.get(0);
        }
        reloadSegments();
    }

    private void reloadSegments() {
        segmentsBoardPanel.removeAll();
        tableModel.setRowCount(0);

        Project selected = currentProject;
        if (selected == null) {
            currentSegments = Collections.emptyList();
            lblProjMeta.setText("Belum ada project di database.");
            segmentsBoardPanel.revalidate();
            segmentsBoardPanel.repaint();
            return;
        }

        List<Segment> loadedSegments = Segment.getByProject(selected.getId());
        currentSegments = loadedSegments != null ? loadedSegments : Collections.<Segment>emptyList();
        lblProjMeta.setText("Project " + selected.getKey() + " (" + selected.getName() + ") — "
                + currentSegments.size() + " segment aktif.");

        boolean isMember = currentUser != null && Project.isMember(selected.getId(), currentUser.getId());

        int no = 1;
        for (Segment seg : currentSegments) {
            String desc = Task.getDescriptionBySegment(seg.getId());
            String prio = Task.getPriorityBySegment(seg.getId());
            segmentsBoardPanel.add(buildSegmentCard(seg, desc, prio, isMember));
            tableModel.addRow(new Object[]{
                no++,
                seg.getPosition(),
                seg.getName(),
                prio,
                (desc != null && !desc.isBlank()) ? desc : "-",
                seg.getId() != null ? seg.getId().toString() : "-"
            });
        }

        // Kartu paling kanan: Add segment (khusus anggota project).
        if (isMember) {
            segmentsBoardPanel.add(buildAddSegmentCard(selected));
        } else {
            UIComponents.RoundedPanel readOnlyCard = new UIComponents.RoundedPanel(18, new Color(255, 255, 255, 165));
            readOnlyCard.setBorderColor(new Color(255, 255, 255, 225));
            readOnlyCard.setPreferredSize(new Dimension(245, 180));
            readOnlyCard.setLayout(new BorderLayout());
            readOnlyCard.setBorder(new EmptyBorder(16, 16, 16, 16));
            JLabel lblRO = new JLabel("<html><b>Mode Lihat Saja</b><br><br>Anda belum ditambahkan sebagai anggota project ini.</html>");
            lblRO.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblRO.setForeground(UIComponents.TEXT_MUTED);
            lblRO.setVerticalAlignment(SwingConstants.TOP);
            readOnlyCard.add(lblRO, BorderLayout.CENTER);
            segmentsBoardPanel.add(readOnlyCard);
        }
        segmentsBoardPanel.revalidate();
        segmentsBoardPanel.repaint();

    }

    private JPanel buildSegmentCard(Segment seg, String desc, String prio, boolean isMember) {
        UIComponents.RoundedPanel card = new UIComponents.RoundedPanel(18, new Color(255, 255, 255, 185));
        card.setBorderColor(new Color(255, 255, 255, 230));
        card.setPreferredSize(new Dimension(240, 320));
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Bagian Atas: Nama Segment + Badge Posisi + Badge Prioritas
        JPanel topWrapper = new JPanel();
        topWrapper.setOpaque(false);
        topWrapper.setLayout(new BoxLayout(topWrapper, BoxLayout.Y_AXIS));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);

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

        // Badge Prioritas
        String pText = (prio != null && !prio.isBlank()) ? prio.toUpperCase() : "MEDIUM";
        Color pBg;
        Color pFg;
        switch (pText) {
            case "URGENT":
                pBg = new Color(254, 226, 226);
                pFg = new Color(220, 38, 38);
                break;
            case "HIGH":
                pBg = new Color(254, 243, 199);
                pFg = new Color(217, 119, 6);
                break;
            case "LOW":
                pBg = new Color(241, 245, 249);
                pFg = new Color(100, 116, 139);
                break;
            default:
                pBg = new Color(219, 234, 254);
                pFg = new Color(37, 99, 235);
                break;
        }
        JPanel prioRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        prioRow.setOpaque(false);
        prioRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        prioRow.setBorder(new EmptyBorder(6, 0, 0, 0));
        UIComponents.RoundedPanel prioBadge = new UIComponents.RoundedPanel(8, pBg);
        prioBadge.setBorder(new EmptyBorder(2, 8, 2, 8));
        JLabel lblPrio = new JLabel(pText);
        lblPrio.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblPrio.setForeground(pFg);
        prioBadge.add(lblPrio);
        prioRow.add(prioBadge);

        topWrapper.add(top);
        topWrapper.add(prioRow);

        // Info tengah: Deskripsi tugas
        String displayDesc = (desc != null && !desc.isBlank()) ? desc : "Belum ada deskripsi tugas.";
        JLabel lblInfo = new JLabel("<html><body style='width:190px'>" + displayDesc + "</body></html>");
        lblInfo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblInfo.setForeground(UIComponents.TEXT_MUTED);
        lblInfo.setVerticalAlignment(SwingConstants.TOP);

        // Tombol Edit & Hapus di Bawah
        JPanel actions = new JPanel(new GridLayout(1, 2, 8, 0));
        actions.setOpaque(false);

        UIComponents.RoundedButton btnEdit = new UIComponents.RoundedButton("Edit",
                isMember ? new Color(224, 242, 254) : new Color(241, 245, 249));
        btnEdit.setForeground(isMember ? new Color(3, 105, 161) : new Color(148, 163, 184));
        btnEdit.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnEdit.addActionListener(e -> {
            if (!isMember) {
                JOptionPane.showMessageDialog(this, "Akses ditolak! Anda belum ditambahkan sebagai anggota project ini.",
                        "Tidak Diizinkan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            showEditDialog(seg);
        });

        UIComponents.RoundedButton btnHapus = new UIComponents.RoundedButton("Hapus",
                isMember ? new Color(254, 226, 226) : new Color(241, 245, 249));
        btnHapus.setForeground(isMember ? new Color(185, 28, 28) : new Color(148, 163, 184));
        btnHapus.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnHapus.addActionListener(e -> {
            if (!isMember) {
                JOptionPane.showMessageDialog(this, "Akses ditolak! Anda belum ditambahkan sebagai anggota project ini.",
                        "Tidak Diizinkan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            hapusSegment(seg);
        });

        actions.add(btnEdit);
        actions.add(btnHapus);

        card.add(topWrapper, BorderLayout.NORTH);
        card.add(lblInfo, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildAddSegmentCard(Project selectedProject) {
        UIComponents.RoundedPanel addCard = new UIComponents.RoundedPanel(18, new Color(255, 255, 255, 165));
        addCard.setBorderColor(new Color(255, 255, 255, 225));
        addCard.setPreferredSize(new Dimension(245, 320));
        addCard.setLayout(new BoxLayout(addCard, BoxLayout.Y_AXIS));
        addCard.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel lblAdd = new JLabel("Tambah Segment");
        lblAdd.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblAdd.setForeground(UIComponents.TEXT_DARK);
        lblAdd.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtNewSegment = new UIComponents.RoundedTextField("Judul");
        txtNewSegment.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        txtNewSegment.setAlignmentX(Component.LEFT_ALIGNMENT);

        UIComponents.RoundedTextField txtDesc = new UIComponents.RoundedTextField("Deskripsi tugas");
        txtDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        txtDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKategori = new JLabel("Kategori:");
        lblKategori.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblKategori.setForeground(UIComponents.TEXT_MUTED);
        lblKategori.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] kategoriOpts = {"Idea", "Todo", "In Progress", "Needs Review", "Done"};
        JComboBox<String> cmbKategori = new JComboBox<>(kategoriOpts);
        cmbKategori.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbKategori.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        cmbKategori.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPrioritas = new JLabel("Prioritas:");
        lblPrioritas.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblPrioritas.setForeground(UIComponents.TEXT_MUTED);
        lblPrioritas.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] prioOpts = {"Low", "Medium", "High", "Urgent"};
        JComboBox<String> cmbPrioritas = new JComboBox<>(prioOpts);
        cmbPrioritas.setSelectedItem("Medium");
        cmbPrioritas.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbPrioritas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        cmbPrioritas.setAlignmentX(Component.LEFT_ALIGNMENT);

        UIComponents.GradientButton btnAdd = new UIComponents.GradientButton(
                "Add segment", UIComponents.PINK_START, UIComponents.PINK_END);
        btnAdd.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnAdd.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAdd.addActionListener(e -> {
            String judul = txtNewSegment.getText().trim();
            String deskripsi = txtDesc.getText().trim();
            if (judul.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Judul wajib diisi!");
                return;
            }
            String kategori = (String) cmbKategori.getSelectedItem();
            String prioritas = (String) cmbPrioritas.getSelectedItem();
            String fullName = judul + " (" + kategori + ")";
            UUID segId = Segment.createAndGetId(selectedProject.getId(), fullName);
            if (segId != null) {
                UUID uid = currentUser != null ? currentUser.getId() : null;
                Task.createWithDescription(selectedProject.getId(), selectedProject.getKey(), segId,
                        judul, deskripsi, prioritas, kategori, uid, uid);
                txtNewSegment.setText("");
                txtDesc.setText("");
                reloadSegments();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menambah segment & task.", "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        });

        addCard.add(lblAdd);
        addCard.add(Box.createVerticalStrut(6));
        addCard.add(txtNewSegment);
        addCard.add(Box.createVerticalStrut(6));
        addCard.add(txtDesc);
        addCard.add(Box.createVerticalStrut(6));
        addCard.add(lblKategori);
        addCard.add(Box.createVerticalStrut(2));
        addCard.add(cmbKategori);
        addCard.add(Box.createVerticalStrut(6));
        addCard.add(lblPrioritas);
        addCard.add(Box.createVerticalStrut(2));
        addCard.add(cmbPrioritas);
        addCard.add(Box.createVerticalStrut(8));
        addCard.add(btnAdd);
        return addCard;
    }

    private void showEditDialog(Segment seg) {
        JTextField txtNama = new JTextField(seg.getName());
        JTextArea txtDeskripsi = new JTextArea(Task.getDescriptionBySegment(seg.getId()), 3, 20);
        txtDeskripsi.setLineWrap(true);
        txtDeskripsi.setWrapStyleWord(true);
        JScrollPane scrollDesc = new JScrollPane(txtDeskripsi);
        JTextField txtPosisi = new JTextField(String.valueOf(seg.getPosition()));
        String[] kategoriOpts = {"Idea", "Todo", "In Progress", "Needs Review", "Done"};
        JComboBox<String> cmbKategori = new JComboBox<>(kategoriOpts);

        String[] prioOpts = {"Low", "Medium", "High", "Urgent"};
        JComboBox<String> cmbPrioritas = new JComboBox<>(prioOpts);
        String curPrio = Task.getPriorityBySegment(seg.getId());
        for (String optPrio : prioOpts) {
            if (optPrio.equalsIgnoreCase(curPrio)) {
                cmbPrioritas.setSelectedItem(optPrio);
                break;
            }
        }

        Object[] fields = {
            "Judul:", txtNama,
            "Deskripsi Tugas:", scrollDesc,
            "Kategori:", cmbKategori,
            "Prioritas:", cmbPrioritas,
            "Urutan Posisi:", txtPosisi
        };

        int opt = JOptionPane.showConfirmDialog(this, fields, "Edit Segment", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            try {
                String newName = txtNama.getText().trim();
                if (newName.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Judul wajib diisi!");
                    return;
                }
                String newDesc = txtDeskripsi.getText().trim();
                String kategori = (String) cmbKategori.getSelectedItem();
                String prioritas = (String) cmbPrioritas.getSelectedItem();
                String cleanJudul = newName.replaceAll("\\s*\\((Idea|Todo|In Progress|Needs Review|Done)\\)$", "");
                newName = cleanJudul + " (" + kategori + ")";
                int newPos = Integer.parseInt(txtPosisi.getText().trim());
                String res = Segment.update(seg.getId(), newName, newPos);
                if ("SUCCESS".equals(res)) {
                    Task.updateBySegment(seg.getId(), cleanJudul, newDesc, prioritas, kategori);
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
