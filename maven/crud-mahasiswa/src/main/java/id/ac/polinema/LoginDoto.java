package id.ac.polinema;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import id.ac.polinema.backend.User;

public class LoginDoto extends JFrame {

    private JTextField txtUsernameOrEmail;
    private JPasswordField txtPassword;
    private JButton btnShow;
    private JButton btnSubmit;
    private JButton btnRegister;

    public LoginDoto() {
        setTitle("Doto - Sign In");
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 580));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Panel Utama dengan latar belakang gradien halus pastel (merah muda ke biru
        // muda)
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Background gradien lembut
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(248, 226, 236),
                        w, h, new Color(214, 234, 252));
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);

                // Ornamen floating tile dekoratif sesuai posisi di gambar
                g2.setColor(new Color(255, 255, 255, 110));
                g2.fillRoundRect(120, 150, 80, 80, 22, 22);
                g2.fillRoundRect(130, 290, 75, 75, 20, 20);
                g2.fillRoundRect(w / 2 - 40, 30, 80, 80, 22, 22);
                g2.fillRoundRect(w - 140, 160, 80, 80, 22, 22);
                g2.fillRoundRect(w - 160, 340, 70, 70, 18, 18);
                g2.fillRoundRect(w - 200, 500, 75, 75, 20, 20);

                g2.dispose();
            }
        };
        backgroundPanel.setLayout(new GridBagLayout());

        // Header logo kecil di kiri atas
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        headerPanel.setOpaque(false);
        JLabel lblLogo = new JLabel("Doto");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblLogo.setForeground(new Color(30, 41, 59));

        JLabel lblTagline = new JLabel("•  Manajemen Tugas Tim & Agen AI");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTagline.setForeground(new Color(100, 116, 139));

        headerPanel.add(lblLogo);
        headerPanel.add(lblTagline);

        // Card Container Putih di Tengah
        UIComponents.RoundedPanel cardPanel = new UIComponents.RoundedPanel(28, Color.WHITE);
        cardPanel.setPreferredSize(new Dimension(380, 470));
        cardPanel.setLayout(null);

        // 1. Judul & Subjudul Card
        JLabel lblTitle = new JLabel("Sign in");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(30, 41, 59));
        lblTitle.setBounds(35, 25, 200, 30);
        cardPanel.add(lblTitle);

        JLabel lblSub = new JLabel("Do everything in a blink of an eye -");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(148, 163, 184));
        lblSub.setBounds(35, 55, 250, 20);
        cardPanel.add(lblSub);

        // 2. Field Username or email
        JLabel lblUser = new JLabel("Username or email");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUser.setForeground(new Color(100, 116, 139));
        lblUser.setBounds(35, 90, 150, 18);
        cardPanel.add(lblUser);

        txtUsernameOrEmail = createRoundedTextField();
        txtUsernameOrEmail.setBounds(35, 110, 310, 38);
        cardPanel.add(txtUsernameOrEmail);

        // 3. Field Password
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPass.setForeground(new Color(100, 116, 139));
        lblPass.setBounds(35, 160, 150, 18);
        cardPanel.add(lblPass);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPassword.setBorder(new EmptyBorder(0, 12, 0, 50));
        txtPassword.setOpaque(false);

        // Container pembungkus password dengan tombol 'Show' di dalam field
        UIComponents.RoundedPanel passContainer = new UIComponents.RoundedPanel(12, new Color(248, 250, 252));
        passContainer.setBorderColor(new Color(226, 232, 240));
        passContainer.setBounds(35, 180, 310, 38);
        passContainer.setLayout(new BorderLayout());
        passContainer.add(txtPassword, BorderLayout.CENTER);

        btnShow = new JButton("Show");
        btnShow.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btnShow.setForeground(new Color(100, 116, 139));
        btnShow.setContentAreaFilled(false);
        btnShow.setBorderPainted(false);
        btnShow.setFocusPainted(false);
        btnShow.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnShow.addActionListener(e -> {
            if (btnShow.getText().equals("Show")) {
                txtPassword.setEchoChar((char) 0);
                btnShow.setText("Hide");
            } else {
                txtPassword.setEchoChar('•');
                btnShow.setText("Show");
            }
        });
        passContainer.add(btnShow, BorderLayout.EAST);
        cardPanel.add(passContainer);

        // Forgot password
        JLabel lblForgot = new JLabel("Forgot Password?", JLabel.RIGHT);
        lblForgot.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblForgot.setForeground(new Color(100, 116, 139));
        lblForgot.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblForgot.setBounds(195, 223, 150, 18);
        lblForgot.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new ForgotPasswordDoto().setVisible(true);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                lblForgot.setForeground(UIComponents.ACCENT_PINK);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                lblForgot.setForeground(new Color(100, 116, 139));
            }
        });
        cardPanel.add(lblForgot);

        // 4. Tombol Get Started (Pink Cerah Bergradien)
        btnSubmit = new UIComponents.GradientButton("Get Started", new Color(244, 63, 130), new Color(236, 72, 153));
        btnSubmit.setBounds(35, 250, 310, 42);
        btnSubmit.addActionListener(e -> prosesLogin());
        cardPanel.add(btnSubmit);

        // 5. Tautan: "Don't have an account? Register"
        JPanel registerNav = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        registerNav.setOpaque(false);
        registerNav.setBounds(35, 300, 310, 25);

        JLabel lblNoAcc = new JLabel("Don't have an account?");
        lblNoAcc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblNoAcc.setForeground(new Color(100, 116, 139));

        btnRegister = new JButton("Register");
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnRegister.setForeground(new Color(30, 41, 59));
        btnRegister.setBorderPainted(false);
        btnRegister.setContentAreaFilled(false);
        btnRegister.setFocusPainted(false);
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegister.addActionListener(e -> {
            dispose();
            new RegisterDoto().setVisible(true);
        });

        registerNav.add(lblNoAcc);
        registerNav.add(btnRegister);
        cardPanel.add(registerNav);

        // 6. Label "or"
        JLabel lblOr = new JLabel("or", JLabel.CENTER);
        lblOr.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblOr.setForeground(new Color(160, 174, 192));
        lblOr.setBounds(35, 328, 310, 18);
        cardPanel.add(lblOr);

        // 7. Tombol Google SSO Modern
        UIComponents.RoundedButton btnGoogle = new UIComponents.RoundedButton("G  Login dengan Google",
                new Color(248, 250, 252));
        btnGoogle.setForeground(new Color(51, 65, 85));
        btnGoogle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnGoogle.setBounds(35, 352, 310, 38);
        cardPanel.add(btnGoogle);

        // Susun tata letak keseluruhan
        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        backgroundPanel.add(cardPanel);
        add(backgroundPanel, BorderLayout.CENTER);
    }

    private void prosesLogin() {
        String userInput = txtUsernameOrEmail.getText().trim();
        String passInput = new String(txtPassword.getPassword()).trim();

        if (userInput.isEmpty() || passInput.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username/email dan password wajib diisi!", "Peringatan",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        User loggedInUser = new User().login(userInput, passInput);
        if (loggedInUser != null) {
            JOptionPane.showMessageDialog(this, "Selamat datang, " + loggedInUser.getName() + "!", "Login Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new DashboardDoto(loggedInUser).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Login gagal! Periksa kembali username/email dan password Anda.",
                    "Kredensial Salah", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JTextField createRoundedTextField() {
        JTextField tf = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(248, 250, 252));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(226, 232, 240));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tf.setOpaque(false);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(new EmptyBorder(0, 12, 0, 12));
        return tf;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginDoto().setVisible(true);
        });
    }
}
