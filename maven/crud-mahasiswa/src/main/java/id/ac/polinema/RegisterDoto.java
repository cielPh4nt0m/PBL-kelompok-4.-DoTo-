package id.ac.polinema;

import java.awt.*;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import id.ac.polinema.backend.User;

public class RegisterDoto extends JFrame {

    // Warna border normal & merah untuk validasi inline error, serta pola format email
    private static final Color COLOR_BORDER = new Color(226, 232, 240);
    private static final Color COLOR_ERROR = new Color(220, 38, 38);
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");

    private JTextField txtUsername;
    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private UIComponents.RoundedPanel passContainer;
    private UIComponents.RoundedPanel confirmPassContainer;
    // Label pesan error berwarna merah tepat di bawah masing-masing field
    private JLabel lblUsernameError;
    private JLabel lblEmailError;
    private JLabel lblPassError;
    private JLabel lblConfirmError;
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
        cardPanel.setPreferredSize(new Dimension(380, 495));
        cardPanel.setLayout(null);

        // 1. Judul & Subjudul Card
        JLabel lblTitle = new JLabel("Register");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(30, 41, 59));
        lblTitle.setBounds(35, 22, 200, 28);
        cardPanel.add(lblTitle);

        JLabel lblSub = new JLabel("let's finish your work with us!");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(148, 163, 184));
        lblSub.setBounds(35, 50, 250, 18);
        cardPanel.add(lblSub);

        // 2. Field Username
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUser.setForeground(new Color(100, 116, 139));
        lblUser.setBounds(35, 76, 150, 18);
        cardPanel.add(lblUser);

        txtUsername = createRoundedTextField();
        txtUsername.setBounds(35, 96, 310, 36);
        cardPanel.add(txtUsername);

        lblUsernameError = createErrorLabel();
        lblUsernameError.setBounds(35, 133, 310, 16);
        cardPanel.add(lblUsernameError);

        // 3. Field Email
        JLabel lblEmail = new JLabel("Email");
        lblEmail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblEmail.setForeground(new Color(100, 116, 139));
        lblEmail.setBounds(35, 154, 150, 18);
        cardPanel.add(lblEmail);

        txtEmail = createRoundedTextField();
        txtEmail.setBounds(35, 174, 310, 36);
        cardPanel.add(txtEmail);

        lblEmailError = createErrorLabel();
        lblEmailError.setBounds(35, 211, 310, 16);
        cardPanel.add(lblEmailError);

        // 4. Field Password
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPass.setForeground(new Color(100, 116, 139));
        lblPass.setBounds(35, 232, 150, 18);
        cardPanel.add(lblPass);

        txtPassword = new JPasswordField();
        btnShow = new JButton("Show");
        passContainer = createPasswordContainer(txtPassword, btnShow);
        passContainer.setBounds(35, 252, 310, 36);
        cardPanel.add(passContainer);

        lblPassError = createErrorLabel();
        lblPassError.setBounds(35, 289, 310, 16);
        cardPanel.add(lblPassError);

        // 5. Field Konfirmasi Password
        JLabel lblConfirmPass = new JLabel("Konfirmasi Password");
        lblConfirmPass.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblConfirmPass.setForeground(new Color(100, 116, 139));
        lblConfirmPass.setBounds(35, 310, 200, 18);
        cardPanel.add(lblConfirmPass);

        txtConfirmPassword = new JPasswordField();
        btnShowConfirm = new JButton("Show");
        confirmPassContainer = createPasswordContainer(txtConfirmPassword, btnShowConfirm);
        confirmPassContainer.setBounds(35, 330, 310, 36);
        cardPanel.add(confirmPassContainer);

        lblConfirmError = createErrorLabel();
        lblConfirmError.setBounds(35, 367, 310, 16);
        cardPanel.add(lblConfirmError);

        // 6. Tombol Get Started (Pink Cerah Bergradien)
        btnSubmit = new UIComponents.GradientButton("Get Started", new Color(244, 63, 130), new Color(236, 72, 153));
        btnSubmit.setBounds(35, 394, 310, 42);
        btnSubmit.addActionListener(e -> prosesRegister());
        cardPanel.add(btnSubmit);

        // 7. Tautan Bawah: "Already have an account? Sign in"
        JPanel bottomNav = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        bottomNav.setOpaque(false);
        bottomNav.setBounds(35, 448, 310, 30);

        setupInlineValidationListeners();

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

    /**
     * Memasang listener pada tiap input agar pesan error merah langsung update
     * atau hilang otomatis saat user mengetik (tanpa popup baru).
     */
    private void setupInlineValidationListeners() {
        txtUsername.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { setFieldError(txtUsername, lblUsernameError, null); }
            @Override
            public void removeUpdate(DocumentEvent e) { setFieldError(txtUsername, lblUsernameError, null); }
            @Override
            public void changedUpdate(DocumentEvent e) { setFieldError(txtUsername, lblUsernameError, null); }
        });

        // Validasi format email secara langsung saat user mengetik (mis. wajib ada @domain)
        txtEmail.getDocument().addDocumentListener(new DocumentListener() {
            private void validateEmailLive() {
                String email = txtEmail.getText().trim();
                if (email.isEmpty()) {
                    setFieldError(txtEmail, lblEmailError, null);
                } else if (!EMAIL_PATTERN.matcher(email).matches()) {
                    setFieldError(txtEmail, lblEmailError, "Format email tidak valid! Contoh: nama@gmail.com");
                } else {
                    setFieldError(txtEmail, lblEmailError, null);
                }
            }
            @Override
            public void insertUpdate(DocumentEvent e) { validateEmailLive(); }
            @Override
            public void removeUpdate(DocumentEvent e) { validateEmailLive(); }
            @Override
            public void changedUpdate(DocumentEvent e) { validateEmailLive(); }
        });

        txtPassword.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { setContainerError(passContainer, lblPassError, null); }
            @Override
            public void removeUpdate(DocumentEvent e) { setContainerError(passContainer, lblPassError, null); }
            @Override
            public void changedUpdate(DocumentEvent e) { setContainerError(passContainer, lblPassError, null); }
        });

        txtConfirmPassword.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { setContainerError(confirmPassContainer, lblConfirmError, null); }
            @Override
            public void removeUpdate(DocumentEvent e) { setContainerError(confirmPassContainer, lblConfirmError, null); }
            @Override
            public void changedUpdate(DocumentEvent e) { setContainerError(confirmPassContainer, lblConfirmError, null); }
        });
    }

    // Membuat JLabel kecil berwarna merah untuk menampilkan pesan validasi di bawah input
    private JLabel createErrorLabel() {
        JLabel lbl = new JLabel("");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(COLOR_ERROR);
        return lbl;
    }

    // Menampilkan/menghapus pesan error merah dan mengubah warna border JTextField
    private void setFieldError(JTextField field, JLabel errorLabel, String message) {
        errorLabel.setText(message != null ? message : "");
        field.putClientProperty("hasError", message != null);
        field.repaint();
    }

    // Menampilkan/menghapus pesan error merah dan mengubah warna border panel password
    private void setContainerError(UIComponents.RoundedPanel container, JLabel errorLabel, String message) {
        errorLabel.setText(message != null ? message : "");
        container.setBorderColor(message != null ? COLOR_ERROR : COLOR_BORDER);
        container.repaint();
    }

    // Mereset semua pesan & border merah sebelum validasi ulang saat klik Get Started
    private void clearAllErrors() {
        setFieldError(txtUsername, lblUsernameError, null);
        setFieldError(txtEmail, lblEmailError, null);
        setContainerError(passContainer, lblPassError, null);
        setContainerError(confirmPassContainer, lblConfirmError, null);
    }

    private void prosesRegister() {
        clearAllErrors();

        String username = txtUsername.getText().trim();
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String confirmPassword = new String(txtConfirmPassword.getPassword()).trim();

        boolean valid = true;
        JComponent firstInvalid = null;

        if (username.isEmpty()) {
            setFieldError(txtUsername, lblUsernameError, "Username wajib diisi!");
            firstInvalid = txtUsername;
            valid = false;
        }

        if (email.isEmpty()) {
            setFieldError(txtEmail, lblEmailError, "Email wajib diisi!");
            if (firstInvalid == null) firstInvalid = txtEmail;
            valid = false;
        } else if (!EMAIL_PATTERN.matcher(email).matches()) {
            setFieldError(txtEmail, lblEmailError, "Format email tidak valid! Contoh: nama@gmail.com");
            if (firstInvalid == null) firstInvalid = txtEmail;
            valid = false;
        }

        if (password.isEmpty()) {
            setContainerError(passContainer, lblPassError, "Password wajib diisi!");
            if (firstInvalid == null) firstInvalid = txtPassword;
            valid = false;
        } else if (password.length() < 6) {
            setContainerError(passContainer, lblPassError, "Password minimal 6 karakter!");
            if (firstInvalid == null) firstInvalid = txtPassword;
            valid = false;
        }

        if (confirmPassword.isEmpty()) {
            setContainerError(confirmPassContainer, lblConfirmError, "Konfirmasi password wajib diisi!");
            if (firstInvalid == null) firstInvalid = txtConfirmPassword;
            valid = false;
        } else if (!password.equals(confirmPassword)) {
            setContainerError(confirmPassContainer, lblConfirmError, "Konfirmasi password tidak cocok!");
            if (firstInvalid == null) firstInvalid = txtConfirmPassword;
            valid = false;
        }

        if (!valid) {
            if (firstInvalid != null) firstInvalid.requestFocus();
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
        } else if (hasil != null && hasil.startsWith("Username ")) {
            setFieldError(txtUsername, lblUsernameError, hasil);
            txtUsername.requestFocus();
            txtUsername.selectAll();
        } else if (hasil != null && hasil.startsWith("Email ")) {
            setFieldError(txtEmail, lblEmailError, hasil);
            txtEmail.requestFocus();
            txtEmail.selectAll();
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
                boolean hasError = Boolean.TRUE.equals(getClientProperty("hasError"));
                g2.setColor(hasError ? COLOR_ERROR : COLOR_BORDER);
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
