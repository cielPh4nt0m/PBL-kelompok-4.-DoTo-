package id.ac.polinema;

import java.awt.*;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import id.ac.polinema.backend.User;

public class RegisterDoto extends JFrame {

    private JTextField txtUsername;
    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private JButton btnShow;
    private JButton btnShowConfirm;
    private JButton btnSubmit;
    private JButton btnSignIn;

    public RegisterDoto() {
        setTitle("Doto - Register");
        setSize(1000, 700);
        setMinimumSize(new Dimension(850, 640));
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

                // Ornamen floating tile dekoratif di kiri dan kanan
                g2.setColor(new Color(255, 255, 255, 110));
                g2.fillRoundRect(80, 140, 75, 75, 20, 20);
                g2.fillRoundRect(60, 360, 65, 65, 18, 18);
                g2.fillRoundRect(w - 150, 110, 80, 80, 22, 22);
                g2.fillRoundRect(w - 180, 260, 70, 70, 18, 18);
                g2.fillRoundRect(w - 110, 420, 75, 75, 20, 20);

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
        cardPanel.setPreferredSize(new Dimension(380, 550));
        cardPanel.setLayout(null);

        // 1. Judul & Subjudul Card
        JLabel lblTitle = new JLabel("Register");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(30, 41, 59));
        lblTitle.setBounds(35, 25, 200, 30);
        cardPanel.add(lblTitle);

        JLabel lblSub = new JLabel("let's finish your work with us!");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(148, 163, 184));
        lblSub.setBounds(35, 55, 250, 20);
        cardPanel.add(lblSub);

        // 2. Field Username
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUser.setForeground(new Color(100, 116, 139));
        lblUser.setBounds(35, 85, 150, 18);
        cardPanel.add(lblUser);

        txtUsername = createRoundedTextField();
        txtUsername.setBounds(35, 105, 310, 38);
        cardPanel.add(txtUsername);

        // 3. Field Email
        JLabel lblEmail = new JLabel("Email");
        lblEmail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblEmail.setForeground(new Color(100, 116, 139));
        lblEmail.setBounds(35, 150, 150, 18);
        cardPanel.add(lblEmail);

        txtEmail = createRoundedTextField();
        txtEmail.setBounds(35, 170, 310, 38);
        cardPanel.add(txtEmail);

        // 4. Field Password
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPass.setForeground(new Color(100, 116, 139));
        lblPass.setBounds(35, 215, 150, 18);
        cardPanel.add(lblPass);

        txtPassword = new JPasswordField();
        btnShow = new JButton("Show");
        UIComponents.RoundedPanel passContainer = createPasswordContainer(txtPassword, btnShow);
        passContainer.setBounds(35, 235, 310, 38);
        cardPanel.add(passContainer);

        // 5. Field Konfirmasi Password
        JLabel lblConfirmPass = new JLabel("Konfirmasi Password");
        lblConfirmPass.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblConfirmPass.setForeground(new Color(100, 116, 139));
        lblConfirmPass.setBounds(35, 280, 200, 18);
        cardPanel.add(lblConfirmPass);

        txtConfirmPassword = new JPasswordField();
        btnShowConfirm = new JButton("Show");
        UIComponents.RoundedPanel confirmPassContainer = createPasswordContainer(txtConfirmPassword, btnShowConfirm);
        confirmPassContainer.setBounds(35, 300, 310, 38);
        cardPanel.add(confirmPassContainer);

        // 6. Tombol Get Started (Pink Cerah Bergradien)
        btnSubmit = new UIComponents.GradientButton("Get Started", new Color(244, 63, 130), new Color(236, 72, 153));
        btnSubmit.setBounds(35, 355, 310, 42);
        btnSubmit.addActionListener(e -> prosesRegister());
        cardPanel.add(btnSubmit);

        // 7. Label "or"
        JLabel lblOr = new JLabel("or", JLabel.CENTER);
        lblOr.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblOr.setForeground(new Color(160, 174, 192));
        lblOr.setBounds(35, 403, 310, 18);
        cardPanel.add(lblOr);

        // 8. Tombol Google SSO Modern
        UIComponents.RoundedButton btnGoogle = new UIComponents.RoundedButton("G  Daftar dengan Google",
                new Color(248, 250, 252));
        btnGoogle.setForeground(new Color(51, 65, 85));
        btnGoogle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnGoogle.setBounds(35, 428, 310, 38);
        cardPanel.add(btnGoogle);

        // 9. Tautan Bawah: "Already have an account? Sign in"
        JPanel bottomNav = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        bottomNav.setOpaque(false);
        bottomNav.setBounds(35, 485, 310, 30);

        JLabel lblHaveAcc = new JLabel("Already have an account?");
        lblHaveAcc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblHaveAcc.setForeground(new Color(100, 116, 139));

        btnSignIn = new JButton("Sign in");
        btnSignIn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSignIn.setForeground(new Color(30, 41, 59));
        btnSignIn.setBorderPainted(false);
        btnSignIn.setContentAreaFilled(false);
        btnSignIn.setFocusPainted(false);
        btnSignIn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSignIn.addActionListener(e -> {
            dispose();
            new LoginDoto().setVisible(true);
        });

        bottomNav.add(lblHaveAcc);
        bottomNav.add(btnSignIn);
        cardPanel.add(bottomNav);

        // Susun tata letak keseluruhan
        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        backgroundPanel.add(cardPanel);
        add(backgroundPanel, BorderLayout.CENTER);
    }

    private void prosesRegister() {
        String username = txtUsername.getText().trim();
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String confirmPassword = new String(txtConfirmPassword.getPassword()).trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!Pattern.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$", email)) {
            JOptionPane.showMessageDialog(this, "Format email tidak valid! Contoh: nama@gmail.com",
                    "Validasi Email", JOptionPane.WARNING_MESSAGE);
            txtEmail.requestFocus();
            return;
        }

        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password minimal 6 karakter!",
                    "Validasi Password", JOptionPane.WARNING_MESSAGE);
            txtPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Konfirmasi password tidak cocok dengan password!",
                    "Validasi Password", JOptionPane.ERROR_MESSAGE);
            txtConfirmPassword.requestFocus();
            return;
        }

        User user = new User();
        String hasil = user.register(username, email, password);

        if ("SUCCESS".equals(hasil)) {
            JOptionPane.showMessageDialog(this,
                    "Registrasi berhasil!\nAkun Anda telah tersimpan di database.\nSilakan login.", "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new LoginDoto().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, hasil, "Registrasi Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private UIComponents.RoundedPanel createPasswordContainer(JPasswordField field, JButton toggleBtn) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(new EmptyBorder(0, 12, 0, 12));
        field.setOpaque(false);

        UIComponents.RoundedPanel container = new UIComponents.RoundedPanel(12, new Color(248, 250, 252));
        container.setBorderColor(new Color(226, 232, 240));
        container.setLayout(new BorderLayout());
        container.add(field, BorderLayout.CENTER);

        toggleBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        toggleBtn.setForeground(new Color(100, 116, 139));
        toggleBtn.setContentAreaFilled(false);
        toggleBtn.setBorderPainted(false);
        toggleBtn.setFocusPainted(false);
        toggleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleBtn.addActionListener(e -> {
            if (toggleBtn.getText().equals("Show")) {
                field.setEchoChar((char) 0);
                toggleBtn.setText("Hide");
            } else {
                field.setEchoChar('•');
                toggleBtn.setText("Show");
            }
        });
        container.add(toggleBtn, BorderLayout.EAST);
        return container;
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
            new RegisterDoto().setVisible(true);
        });
    }
}
