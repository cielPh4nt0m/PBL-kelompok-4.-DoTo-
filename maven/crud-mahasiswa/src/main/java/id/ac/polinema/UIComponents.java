package id.ac.polinema;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import id.ac.polinema.backend.User;

public class UIComponents {

    public static final Color PINK_START = new Color(244, 63, 130);
    public static final Color PINK_END = new Color(236, 72, 153);
    public static final Color TEXT_DARK = new Color(30, 41, 59);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color BORDER_SOFT = new Color(226, 232, 240);
    public static final Color ACCENT_PINK = new Color(219, 39, 119);

    // Panel latar belakang gradien pastel khas Doto
    public static class PastelBackgroundPanel extends JPanel {
        public PastelBackgroundPanel() {
            setLayout(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Gradien dasar pink-biru pastel
            GradientPaint gp = new GradientPaint(
                    0, 0, new Color(248, 224, 238),
                    w, h, new Color(212, 238, 252));
            g2.setPaint(gp);
            g2.fillRect(0, 0, w, h);

            // Soft radial glow pink di kiri atas
            RadialGradientPaint pinkGlow = new RadialGradientPaint(
                    new Point((int) (w * 0.15), (int) (h * 0.25)),
                    Math.max(w, h) * 0.45f,
                    new float[]{0f, 1f},
                    new Color[]{new Color(244, 114, 182, 70), new Color(244, 114, 182, 0)});
            g2.setPaint(pinkGlow);
            g2.fillRect(0, 0, w, h);

            // Soft radial glow biru cyan di kanan atas
            RadialGradientPaint blueGlow = new RadialGradientPaint(
                    new Point((int) (w * 0.85), (int) (h * 0.2)),
                    Math.max(w, h) * 0.45f,
                    new float[]{0f, 1f},
                    new Color[]{new Color(56, 189, 248, 65), new Color(56, 189, 248, 0)});
            g2.setPaint(blueGlow);
            g2.fillRect(0, 0, w, h);

            g2.dispose();
        }
    }

    // Panel dengan rounded corner dan dukungan warna transparan (glassmorphism)
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color bgColor;
        private Color borderColor = null;

        public RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
        }

        public void setBgColor(Color bgColor) {
            this.bgColor = bgColor;
            repaint();
        }

        public void setBorderColor(Color c) {
            this.borderColor = c;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Tombol bergradien pink cerah
    public static class GradientButton extends JButton {
        private final Color color1, color2;
        private int radius = 12;

        public GradientButton(String text, Color c1, Color c2) {
            super(text);
            this.color1 = c1;
            this.color2 = c2;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        public void setRadius(int radius) {
            this.radius = radius;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), 0, color2);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Tombol rounded biasa (Glass/White/Dark pill)
    public static class RoundedButton extends JButton {
        private Color bgColor;
        private Color borderColor = BORDER_SOFT;
        private int radius = 14;

        public RoundedButton(String text, Color bgColor) {
            super(text);
            this.bgColor = bgColor;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        public void setBgColor(Color bgColor) {
            this.bgColor = bgColor;
            repaint();
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        public void setRadius(int radius) {
            this.radius = radius;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // TextField modern dengan rounded border dan placeholder
    public static class RoundedTextField extends JTextField {
        private String placeholder = "";
        private int radius = 10;

        public RoundedTextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setForeground(TEXT_DARK);
            setBorder(new EmptyBorder(6, 12, 6, 12));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(255, 255, 255, 220));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.setColor(isFocusOwner() ? PINK_END : new Color(203, 213, 225));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();

            super.paintComponent(g);

            if (getText().isEmpty() && !isFocusOwner() && placeholder != null && !placeholder.isEmpty()) {
                Graphics2D gText = (Graphics2D) g.create();
                gText.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gText.setColor(new Color(148, 163, 184));
                gText.setFont(getFont());
                FontMetrics fm = gText.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                gText.drawString(placeholder, 12, y);
                gText.dispose();
            }
        }
    }

    // Badge kotak bergradien (K4, HAI, ASD12, AI, ALL, atau logo Doto)
    public static class GradientBadge extends JLabel {
        private final Color c1, c2;
        private final int radius;

        public GradientBadge(String text, Color c1, Color c2, int radius) {
            super(text, SwingConstants.CENTER);
            this.c1 = c1;
            this.c2 = c2;
            this.radius = radius;
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Top Navigation Bar bersama untuk halaman Projects, Kanban, dan API Tokens
    public static JPanel createTopNavBar(JFrame currentFrame, User currentUser, String activeTab, Consumer<String> onTabSelected) {
        RoundedPanel navBar = new RoundedPanel(0, new Color(255, 255, 255, 165));
        navBar.setBorderColor(new Color(255, 255, 255, 210));
        navBar.setLayout(new BorderLayout());
        navBar.setPreferredSize(new Dimension(0, 56));
        navBar.setBorder(new EmptyBorder(8, 22, 8, 22));

        // Kiri: Logo + Tab Menu
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        leftPanel.setOpaque(false);

        GradientBadge logoIcon = new GradientBadge("D", new Color(59, 130, 246), new Color(37, 99, 235), 10);
        logoIcon.setPreferredSize(new Dimension(28, 28));
        logoIcon.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel lblBrand = new JLabel("Doto");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBrand.setForeground(TEXT_DARK);
        lblBrand.setBorder(new EmptyBorder(0, 0, 0, 14));

        leftPanel.add(logoIcon);
        leftPanel.add(lblBrand);

        String[] tabs = {"Welcome", "Calendar", "Projects", "AI", "Tokens"};
        for (String tab : tabs) {
            boolean isActive = tab.equalsIgnoreCase(activeTab);
            RoundedButton btnTab = new RoundedButton(tab, isActive ? new Color(15, 23, 42) : new Color(0, 0, 0, 0));
            btnTab.setBorderColor(null);
            btnTab.setRadius(16);
            btnTab.setFont(new Font("Segoe UI", isActive ? Font.BOLD : Font.PLAIN, 12));
            btnTab.setForeground(isActive ? Color.WHITE : TEXT_MUTED);
            btnTab.setBorder(new EmptyBorder(6, 14, 6, 14));
            btnTab.addActionListener(e -> {
                if (!isActive) {
                    if (onTabSelected != null) {
                        onTabSelected.accept(tab);
                    } else {
                        navigateToTab(currentFrame, currentUser, tab);
                    }
                }
            });
            leftPanel.add(btnTab);
        }

        // Kanan: Avatar + Username + Settings + Log out
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        rightPanel.setOpaque(false);

        String username = (currentUser != null && currentUser.getUsername() != null)
                ? currentUser.getUsername()
                : "fanlojianfraser";

        GradientBadge avatar = new GradientBadge(
                username.substring(0, 1).toUpperCase(),
                new Color(234, 88, 12),
                new Color(219, 39, 119),
                24);
        avatar.setPreferredSize(new Dimension(26, 26));

        JLabel lblUser = new JLabel(username);
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUser.setForeground(TEXT_DARK);

        RoundedButton btnSettings = new RoundedButton("⚙", new Color(255, 255, 255, 190));
        btnSettings.setRadius(16);
        btnSettings.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 13));
        btnSettings.setForeground(TEXT_DARK);
        btnSettings.setPreferredSize(new Dimension(30, 30));
        btnSettings.addActionListener(e -> JOptionPane.showMessageDialog(currentFrame, "Pengaturan akun untuk " + username));

        RoundedButton btnLogout = new RoundedButton("Log out", new Color(255, 255, 255, 210));
        btnLogout.setRadius(16);
        btnLogout.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnLogout.setForeground(TEXT_DARK);
        btnLogout.setBorder(new EmptyBorder(5, 14, 5, 14));
        btnLogout.addActionListener(e -> {
            currentFrame.dispose();
            new LoginDoto().setVisible(true);
        });

        rightPanel.add(avatar);
        rightPanel.add(lblUser);
        rightPanel.add(btnSettings);
        rightPanel.add(btnLogout);

        navBar.add(leftPanel, BorderLayout.WEST);
        navBar.add(rightPanel, BorderLayout.EAST);
        return navBar;
    }

    public static void navigateToTab(JFrame currentFrame, User currentUser, String tab) {
        switch (tab) {
            case "Welcome":
                currentFrame.dispose();
                new DashboardDoto(currentUser).setVisible(true);
                break;
            case "Projects":
                currentFrame.dispose();
                new ProjectsDoto(currentUser).setVisible(true);
                break;
            case "Tokens":
                currentFrame.dispose();
                new ApiTokensDoto(currentUser).setVisible(true);
                break;
            case "Calendar":
            case "AI":
                JOptionPane.showMessageDialog(currentFrame, "Halaman " + tab + " dapat ditambahkan berikutnya.");
                break;
            default:
                break;
        }
    }
}
