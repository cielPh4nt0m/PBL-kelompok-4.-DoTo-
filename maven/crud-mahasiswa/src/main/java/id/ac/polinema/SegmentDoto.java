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
        scrollCards.setPreferredSize(new Dimension(0, 255));
        scrollCards.getHorizontalScrollBar().setUnitIncrement(16);

        // ================= TABEL RINGKASAN SEGMENT (kiri bawah) =================
        UIComponents.RoundedPanel tableCard = new UIComponents.RoundedPanel(18, new Color(255, 255, 255, 195));
        tableCard.setBorderColor(new Color(255, 255, 255, 230));
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(new EmptyBorder(14, 16, 14, 16));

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

        // Kartu paling kanan: Add segment.
        segmentsBoardPanel.add(buildAddSegmentCard(selected));
        segmentsBoardPanel.revalidate();
        segmentsBoardPanel.repaint();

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
        addCard.setPreferredSize(new Dimension(245, 235));
        addCard.setLayout(new BoxLayout(addCard, BoxLayout.Y_AXIS));
        addCard.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel lblAdd = new JLabel("Tambah Segment");
        lblAdd.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblAdd.setForeground(UIComponents.TEXT_DARK);
        lblAdd.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtNewSegment = new UIComponents.RoundedTextField("Judul");
        txtNewSegment.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtNewSegment.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKategori = new JLabel("Kategori:");
        lblKategori.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblKategori.setForeground(UIComponents.TEXT_MUTED);
        lblKategori.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[] kategoriOpts = {"Idea", "Todo", "In Progress", "Needs Review", "Done"};
        JComboBox<String> cmbKategori = new JComboBox<>(kategoriOpts);
        cmbKategori.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbKategori.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbKategori.setAlignmentX(Component.LEFT_ALIGNMENT);

        UIComponents.GradientButton btnAdd = new UIComponents.GradientButton(
                "Add segment", UIComponents.PINK_START, UIComponents.PINK_END);
        btnAdd.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnAdd.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAdd.addActionListener(e -> {
            String judul = txtNewSegment.getText().trim();
            if (judul.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Judul wajib diisi!");
                return;
            }
            String kategori = (String) cmbKategori.getSelectedItem();
            String fullName = judul + " (" + kategori + ")";
            UUID segId = Segment.createAndGetId(selectedProject.getId(), fullName);
            if (segId != null) {
                UUID uid = currentUser != null ? currentUser.getId() : null;
                Task.create(selectedProject.getId(), selectedProject.getKey(), segId, judul, "medium", kategori, uid, uid);
                txtNewSegment.setText("");
                reloadSegments();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menambah segment & task.", "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        });

        addCard.add(lblAdd);
        addCard.add(Box.createVerticalStrut(8));
        addCard.add(txtNewSegment);
        addCard.add(Box.createVerticalStrut(8));
        addCard.add(lblKategori);
        addCard.add(Box.createVerticalStrut(4));
        addCard.add(cmbKategori);
        addCard.add(Box.createVerticalStrut(10));
        addCard.add(btnAdd);
        return addCard;
    }

    private void showEditDialog(Segment seg) {
        JTextField txtNama = new JTextField(seg.getName());
        JTextField txtPosisi = new JTextField(String.valueOf(seg.getPosition()));
        String[] kategoriOpts = {"Idea", "Todo", "In Progress", "Needs Review", "Done"};
        JComboBox<String> cmbKategori = new JComboBox<>(kategoriOpts);

        Object[] fields = {
            "Judul:", txtNama,
            "Kategori:", cmbKategori,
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
                String kategori = (String) cmbKategori.getSelectedItem();
                String cleanJudul = newName.replaceAll("\\s*\\((Idea|Todo|In Progress|Needs Review|Done)\\)$", "");
                newName = cleanJudul + " (" + kategori + ")";
                int newPos = Integer.parseInt(txtPosisi.getText().trim());
                String res = Segment.update(seg.getId(), newName, newPos);
                if ("SUCCESS".equals(res)) {
                    Task.updateBySegment(seg.getId(), cleanJudul, kategori);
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
