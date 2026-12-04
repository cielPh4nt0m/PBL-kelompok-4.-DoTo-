package id.ac.polinema;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import id.ac.polinema.backend.ApiToken;
import id.ac.polinema.backend.User;

public class ApiTokensDoto extends JFrame {

    private final User currentUser;
    private UIComponents.RoundedTextField txtTokenLabel;
    private JPanel tokenRowsPanel;

    public ApiTokensDoto() {
        this(null);
    }

    public ApiTokensDoto(User user) {
        this.currentUser = (user != null) ? user : User.findFirstUser();

        setTitle("Doto - API Tokens");
        setSize(1240, 720);
        setMinimumSize(new Dimension(1024, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        UIComponents.PastelBackgroundPanel root = new UIComponents.PastelBackgroundPanel();
        root.add(UIComponents.createTopNavBar(this, currentUser, "Tokens", null), BorderLayout.NORTH);

        // Wrapper Konten Terpusat
        JPanel mainContent = new JPanel();
        mainContent.setOpaque(false);
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBorder(new EmptyBorder(36, 180, 40, 180));

        // Header Account / API tokens
        JLabel lblEyebrow = new JLabel("ACCOUNT");
        lblEyebrow.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblEyebrow.setForeground(UIComponents.ACCENT_PINK);
        lblEyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel("API tokens");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(UIComponents.TEXT_DARK);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Tokens let the doto CLI and AI agents (MCP) act as you. Treat them like passwords.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(UIComponents.TEXT_MUTED);
        lblSub.setBorder(new EmptyBorder(4, 0, 22, 0));
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        mainContent.add(lblEyebrow);
        mainContent.add(lblTitle);
        mainContent.add(lblSub);

        // Card 1: New token
        UIComponents.RoundedPanel newTokenCard = new UIComponents.RoundedPanel(18, new Color(255, 255, 255, 175));
        newTokenCard.setBorderColor(new Color(255, 255, 255, 235));
        newTokenCard.setLayout(new BorderLayout(0, 12));
        newTokenCard.setBorder(new EmptyBorder(18, 22, 20, 22));
        newTokenCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        newTokenCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblNewToken = new JLabel("New token");
        lblNewToken.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNewToken.setForeground(UIComponents.TEXT_DARK);

        JPanel inputRow = new JPanel(new BorderLayout(12, 0));
        inputRow.setOpaque(false);
        txtTokenLabel = new UIComponents.RoundedTextField("Label (e.g. laptop CLI)");
        txtTokenLabel.setPreferredSize(new Dimension(0, 38));

        UIComponents.GradientButton btnCreateToken = new UIComponents.GradientButton(
                "Create token", UIComponents.PINK_START, UIComponents.PINK_END);
        btnCreateToken.setPreferredSize(new Dimension(130, 38));
        btnCreateToken.addActionListener(e -> createNewToken());

        inputRow.add(txtTokenLabel, BorderLayout.CENTER);
        inputRow.add(btnCreateToken, BorderLayout.EAST);

        newTokenCard.add(lblNewToken, BorderLayout.NORTH);
        newTokenCard.add(inputRow, BorderLayout.CENTER);

        mainContent.add(newTokenCard);
        mainContent.add(Box.createVerticalStrut(18));

        // Card 2: Your tokens
        UIComponents.RoundedPanel yourTokensCard = new UIComponents.RoundedPanel(18, new Color(255, 255, 255, 175));
        yourTokensCard.setBorderColor(new Color(255, 255, 255, 235));
        yourTokensCard.setLayout(new BorderLayout(0, 12));
        yourTokensCard.setBorder(new EmptyBorder(18, 22, 20, 22));
        yourTokensCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));
        yourTokensCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblYourTokens = new JLabel("Your tokens");
        lblYourTokens.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblYourTokens.setForeground(UIComponents.TEXT_DARK);

        tokenRowsPanel = new JPanel();
        tokenRowsPanel.setOpaque(false);
        tokenRowsPanel.setLayout(new BoxLayout(tokenRowsPanel, BoxLayout.Y_AXIS));
        renderTokenTable();

        JScrollPane tableScroll = new JScrollPane(tokenRowsPanel);
        tableScroll.setOpaque(false);
        tableScroll.getViewport().setOpaque(false);
        tableScroll.setBorder(null);

        yourTokensCard.add(lblYourTokens, BorderLayout.NORTH);
        yourTokensCard.add(tableScroll, BorderLayout.CENTER);

        mainContent.add(yourTokensCard);

        root.add(mainContent, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void createNewToken() {
        String label = txtTokenLabel.getText().trim();
        if (label.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan label token terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String rawToken = ApiToken.create(currentUser != null ? currentUser.getId() : null, label);
        if (rawToken != null) {
            txtTokenLabel.setText("");
            renderTokenTable();
            JTextField tfToken = new JTextField(rawToken);
            tfToken.setEditable(false);
            JPanel msg = new JPanel(new GridLayout(0, 1, 4, 4));
            msg.add(new JLabel("Token berhasil dibuat! Simpan token ini karena tidak akan ditampilkan lagi:"));
            msg.add(tfToken);
            JOptionPane.showMessageDialog(this, msg, "API Token Baru", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Gagal membuat token di database.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void renderTokenTable() {
        tokenRowsPanel.removeAll();

        // Header Kolom
        JPanel headerRow = new JPanel(new GridLayout(1, 5, 10, 0));
        headerRow.setOpaque(false);
        headerRow.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                new EmptyBorder(6, 4, 8, 4)));
        headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        String[] headers = {"LABEL", "CREATED", "LAST USED", "STATUS", ""};
        for (String h : headers) {
            JLabel lbl = new JLabel(h);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
            lbl.setForeground(UIComponents.TEXT_MUTED);
            headerRow.add(lbl);
        }
        tokenRowsPanel.add(headerRow);

        List<ApiToken> tokenList = ApiToken.getByUser(currentUser != null ? currentUser.getId() : null);
        SimpleDateFormat fmt = new SimpleDateFormat("dd MMM yyyy, HH:mm");

        if (tokenList.isEmpty()) {
            JLabel empty = new JLabel("Belum ada API token tersimpan.");
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            empty.setForeground(UIComponents.TEXT_MUTED);
            empty.setBorder(new EmptyBorder(14, 4, 14, 4));
            tokenRowsPanel.add(empty);
        } else {
            for (ApiToken item : tokenList) {
                JPanel row = new JPanel(new GridLayout(1, 5, 10, 0));
                row.setOpaque(false);
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(241, 245, 249)),
                        new EmptyBorder(10, 4, 10, 4)));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

                JLabel lblLabel = new JLabel(item.getLabel());
                lblLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lblLabel.setForeground(UIComponents.TEXT_DARK);

                String createdStr = item.getCreatedAt() != null ? fmt.format(item.getCreatedAt()) : "-";
                JLabel lblCreated = new JLabel(createdStr);
                lblCreated.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                lblCreated.setForeground(UIComponents.TEXT_MUTED);

                String lastUsedStr = item.getLastUsedAt() != null ? fmt.format(item.getLastUsedAt()) : "Never";
                JLabel lblLastUsed = new JLabel(lastUsedStr);
                lblLastUsed.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                lblLastUsed.setForeground(UIComponents.TEXT_MUTED);

                boolean active = item.isActive();
                JLabel lblStatus = new JLabel(active ? "Active" : "Revoked");
                lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                lblStatus.setForeground(active ? new Color(22, 163, 74) : UIComponents.TEXT_MUTED);

                JButton btnRevoke = new JButton(active ? "Revoke" : "Revoked");
                btnRevoke.setHorizontalAlignment(SwingConstants.LEFT);
                btnRevoke.setFont(new Font("Segoe UI", Font.BOLD, 12));
                btnRevoke.setForeground(active ? new Color(220, 38, 38) : UIComponents.TEXT_MUTED);
                btnRevoke.setEnabled(active);
                btnRevoke.setContentAreaFilled(false);
                btnRevoke.setBorderPainted(false);
                btnRevoke.setFocusPainted(false);
                btnRevoke.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btnRevoke.addActionListener(e -> {
                    if (ApiToken.revoke(item.getId())) {
                        renderTokenTable();
                    } else {
                        JOptionPane.showMessageDialog(this, "Gagal me-revoke token.");
                    }
                });

                row.add(lblLabel);
                row.add(lblCreated);
                row.add(lblLastUsed);
                row.add(lblStatus);
                row.add(btnRevoke);
                tokenRowsPanel.add(row);
            }
        }

        tokenRowsPanel.revalidate();
        tokenRowsPanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ApiTokensDoto().setVisible(true));
    }
}
