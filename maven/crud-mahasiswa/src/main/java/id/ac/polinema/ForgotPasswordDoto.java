package id.ac.polinema;

import id.ac.polinema.backend.User;
import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.HexFormat;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class ForgotPasswordDoto extends JFrame {

    private static final String STEP_EMAIL = "STEP_EMAIL";
    private static final String STEP_OTP = "STEP_OTP";
    private static final String STEP_RESET = "STEP_RESET";
    private static final String STEP_SUCCESS = "STEP_SUCCESS";

    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int OTP_LENGTH = 6;
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    private static final SecureRandom RANDOM = new SecureRandom();

    private static final Color FIELD_BG = new Color(248, 250, 252);
    private static final Color SUBTEXT = new Color(148, 163, 184);
    private static final Color SUCCESS_GREEN = new Color(22, 163, 74);
    private static final Color SUCCESS_BG = new Color(240, 253, 244);
    private static final Color OTP_BOX_BG = new Color(253, 242, 248);
    private static final Color OTP_BOX_BORDER = new Color(251, 207, 232);

    private final CardLayout stepCards = new CardLayout();
    private final JPanel stepContainer = new JPanel(stepCards);

    private StepPill pillEmail;
    private StepPill pillOtp;
    private StepPill pillReset;

    private UIComponents.RoundedTextField txtEmail;
    private UIComponents.RoundedTextField txtOtp;
    private JLabel lblOtpAccount;
    private JLabel lblOtpPreview;
    private JLabel lblResetAccount;
    private JPasswordField txtNewPassword;
    private JPasswordField txtConfirmPassword;
    private JButton btnShowNew;
    private JButton btnShowConfirm;
    private JLabel lblSuccessInfo;

    private User targetUser;
    private String activeOtp;

    public ForgotPasswordDoto() {
        setTitle("Doto - Forgot Password");
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 580));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(248, 226, 236),
                        w, h, new Color(214, 234, 252));
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);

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

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        headerPanel.setOpaque(false);
        JLabel lblLogo = new JLabel("Doto");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblLogo.setForeground(UIComponents.TEXT_DARK);

        JLabel lblTagline = new JLabel("•  Manajemen Tugas Tim & Agen AI");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTagline.setForeground(UIComponents.TEXT_MUTED);

        headerPanel.add(lblLogo);
        headerPanel.add(lblTagline);

        UIComponents.RoundedPanel cardPanel = new UIComponents.RoundedPanel(28, Color.WHITE);
        cardPanel.setPreferredSize(new Dimension(420, 495));
        cardPanel.setLayout(new BorderLayout(0, 14));
        cardPanel.setBorder(new EmptyBorder(26, 34, 24, 34));

        cardPanel.add(buildCardHeader(), BorderLayout.NORTH);

        stepContainer.setOpaque(false);
        stepContainer.add(buildEmailStep(), STEP_EMAIL);
        stepContainer.add(buildOtpStep(), STEP_OTP);
        stepContainer.add(buildResetStep(), STEP_RESET);
        stepContainer.add(buildSuccessStep(), STEP_SUCCESS);
        cardPanel.add(stepContainer, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        backgroundPanel.add(cardPanel);
        add(backgroundPanel, BorderLayout.CENTER);

        showStep(STEP_EMAIL);
    }

    private JPanel buildCardHeader() {
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Forgot password");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(UIComponents.TEXT_DARK);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Pulihkan akses akun DoTo dalam 3 langkah");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(SUBTEXT);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel stepsRow = new JPanel(new GridLayout(1, 3, 8, 0));
        stepsRow.setOpaque(false);
        stepsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        stepsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        pillEmail = new StepPill("1. Email");
        pillOtp = new StepPill("2. OTP");
        pillReset = new StepPill("3. Sandi");

        stepsRow.add(pillEmail);
        stepsRow.add(pillOtp);
        stepsRow.add(pillReset);

        top.add(lblTitle);
        top.add(Box.createVerticalStrut(4));
        top.add(lblSub);
        top.add(Box.createVerticalStrut(14));
        top.add(stepsRow);
        return top;
    }

    private JPanel buildEmailStep() {
        JPanel panel = createStepPanel();

        JLabel lblDesc = new JLabel(
                "<html>Masukkan email yang terdaftar di akun DoTo untuk mendapatkan kode OTP verifikasi.</html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDesc.setForeground(UIComponents.TEXT_MUTED);
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblEmail = createFieldLabel("Email");
        txtEmail = new UIComponents.RoundedTextField("contoh: nama@gmail.com");
        txtEmail.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtEmail.setPreferredSize(new Dimension(350, 40));
        txtEmail.addActionListener(e -> handleSendOtp());

        UIComponents.GradientButton btnSend = createPrimaryButton("Kirim Kode OTP");
        btnSend.addActionListener(e -> handleSendOtp());

        JButton btnBack = createLinkButton("← Kembali ke Sign In");
        btnBack.addActionListener(e -> openLogin());

        panel.add(lblDesc);
        panel.add(Box.createVerticalStrut(20));
        panel.add(lblEmail);
        panel.add(Box.createVerticalStrut(6));
        panel.add(txtEmail);
        panel.add(Box.createVerticalStrut(24));
        panel.add(btnSend);
        panel.add(Box.createVerticalStrut(14));
        panel.add(centerRow(btnBack));
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel buildOtpStep() {
        JPanel panel = createStepPanel();

        lblOtpAccount = new JLabel("Akun: -");
        lblOtpAccount.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblOtpAccount.setForeground(UIComponents.TEXT_MUTED);
        lblOtpAccount.setAlignmentX(Component.LEFT_ALIGNMENT);

        UIComponents.RoundedPanel otpBanner = new UIComponents.RoundedPanel(12, OTP_BOX_BG);
        otpBanner.setBorderColor(OTP_BOX_BORDER);
        otpBanner.setLayout(new BorderLayout(8, 4));
        otpBanner.setBorder(new EmptyBorder(10, 14, 10, 14));
        otpBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        otpBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));

        JLabel lblSimNote = new JLabel("Kode OTP simulasi (tanpa email SMTP):");
        lblSimNote.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSimNote.setForeground(UIComponents.TEXT_MUTED);

        lblOtpPreview = new JLabel("------");
        lblOtpPreview.setFont(new Font("Monospaced", Font.BOLD, 20));
        lblOtpPreview.setForeground(UIComponents.ACCENT_PINK);

        JButton btnResend = createLinkButton("Kirim Ulang");
        btnResend.setForeground(UIComponents.ACCENT_PINK);
        btnResend.addActionListener(e -> handleResendOtp());

        JPanel leftOtp = new JPanel();
        leftOtp.setOpaque(false);
        leftOtp.setLayout(new BoxLayout(leftOtp, BoxLayout.Y_AXIS));
        leftOtp.add(lblSimNote);
        leftOtp.add(Box.createVerticalStrut(2));
        leftOtp.add(lblOtpPreview);

        otpBanner.add(leftOtp, BorderLayout.CENTER);
        otpBanner.add(btnResend, BorderLayout.EAST);

        JLabel lblOtp = createFieldLabel("Masukkan 6 digit kode OTP");
        txtOtp = new UIComponents.RoundedTextField("000000");
        txtOtp.setFont(new Font("Monospaced", Font.BOLD, 16));
        txtOtp.setHorizontalAlignment(SwingConstants.CENTER);
        txtOtp.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtOtp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        txtOtp.setPreferredSize(new Dimension(350, 42));
        ((AbstractDocument) txtOtp.getDocument()).setDocumentFilter(new NumericLengthFilter(OTP_LENGTH));
        txtOtp.addActionListener(e -> handleVerifyOtp());

        UIComponents.GradientButton btnVerify = createPrimaryButton("Verifikasi OTP");
        btnVerify.addActionListener(e -> handleVerifyOtp());

        JButton btnChangeEmail = createLinkButton("← Ubah Email");
        btnChangeEmail.addActionListener(e -> showStep(STEP_EMAIL));

        panel.add(lblOtpAccount);
        panel.add(Box.createVerticalStrut(12));
        panel.add(otpBanner);
        panel.add(Box.createVerticalStrut(16));
        panel.add(lblOtp);
        panel.add(Box.createVerticalStrut(6));
        panel.add(txtOtp);
        panel.add(Box.createVerticalStrut(20));
        panel.add(btnVerify);
        panel.add(Box.createVerticalStrut(12));
        panel.add(centerRow(btnChangeEmail));
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel buildResetStep() {
        JPanel panel = createStepPanel();

        lblResetAccount = new JLabel("Akun: -");
        lblResetAccount.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblResetAccount.setForeground(UIComponents.TEXT_MUTED);
        lblResetAccount.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblNew = createFieldLabel("Password baru");
        txtNewPassword = new JPasswordField();
        btnShowNew = createShowButton(txtNewPassword);
        UIComponents.RoundedPanel newPassBox = wrapPasswordField(txtNewPassword, btnShowNew);

        JLabel lblConfirm = createFieldLabel("Konfirmasi password baru");
        txtConfirmPassword = new JPasswordField();
        btnShowConfirm = createShowButton(txtConfirmPassword);
        UIComponents.RoundedPanel confirmPassBox = wrapPasswordField(txtConfirmPassword, btnShowConfirm);
        txtConfirmPassword.addActionListener(e -> handleSavePassword());

        JLabel lblHint = new JLabel("Minimal 6 karakter dan berbeda dari password lama.");
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblHint.setForeground(SUBTEXT);
        lblHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        UIComponents.GradientButton btnSave = createPrimaryButton("Simpan Password Baru");
        btnSave.addActionListener(e -> handleSavePassword());

        JButton btnBackOtp = createLinkButton("← Kembali ke Verifikasi OTP");
        btnBackOtp.addActionListener(e -> showStep(STEP_OTP));

        panel.add(lblResetAccount);
        panel.add(Box.createVerticalStrut(14));
        panel.add(lblNew);
        panel.add(Box.createVerticalStrut(6));
        panel.add(newPassBox);
        panel.add(Box.createVerticalStrut(14));
        panel.add(lblConfirm);
        panel.add(Box.createVerticalStrut(6));
        panel.add(confirmPassBox);
        panel.add(Box.createVerticalStrut(8));
        panel.add(lblHint);
        panel.add(Box.createVerticalStrut(20));
        panel.add(btnSave);
        panel.add(Box.createVerticalStrut(12));
        panel.add(centerRow(btnBackOtp));
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel buildSuccessStep() {
        JPanel panel = createStepPanel();

        UIComponents.RoundedPanel box = new UIComponents.RoundedPanel(14, SUCCESS_BG);
        box.setBorderColor(new Color(187, 247, 208));
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(new EmptyBorder(18, 18, 18, 18));
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JLabel lblDone = new JLabel("Password berhasil diperbarui!");
        lblDone.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblDone.setForeground(SUCCESS_GREEN);
        lblDone.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblSuccessInfo = new JLabel("<html>Silakan masuk kembali menggunakan password baru Anda.</html>");
        lblSuccessInfo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSuccessInfo.setForeground(UIComponents.TEXT_DARK);
        lblSuccessInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        box.add(lblDone);
        box.add(Box.createVerticalStrut(8));
        box.add(lblSuccessInfo);

        UIComponents.GradientButton btnLogin = createPrimaryButton("Kembali ke Sign In");
        btnLogin.addActionListener(e -> openLogin());

        JButton btnResetAnother = createLinkButton("Reset akun lain");
        btnResetAnother.addActionListener(e -> resetFlow());

        panel.add(Box.createVerticalStrut(10));
        panel.add(box);
        panel.add(Box.createVerticalStrut(24));
        panel.add(btnLogin);
        panel.add(Box.createVerticalStrut(14));
        panel.add(centerRow(btnResetAnother));
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private void handleSendOtp() {
        String email = txtEmail.getText().trim();
        if (email.isEmpty()) {
            warn("Email wajib diisi!");
            return;
        }
        if (!isValidEmail(email)) {
            warn("Format email tidak valid! Contoh: nama@gmail.com");
            return;
        }

        try {
            User found = User.findByEmail(email);
            if (found == null) {
                warn("Email '" + email + "' belum terdaftar di database.");
                return;
            }
            targetUser = found;
            activeOtp = generateOtp();

            String displayName = (found.getName() != null && !found.getName().isBlank())
                    ? found.getName()
                    : found.getUsername();
            lblOtpAccount.setText("Akun: " + displayName + " (" + found.getEmail() + ")");
            lblOtpPreview.setText(activeOtp);
            txtOtp.setText("");
            showStep(STEP_OTP);
            txtOtp.requestFocusInWindow();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Gagal terhubung ke database:\n" + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleResendOtp() {
        if (targetUser == null) {
            showStep(STEP_EMAIL);
            return;
        }
        activeOtp = generateOtp();
        lblOtpPreview.setText(activeOtp);
        txtOtp.setText("");
        txtOtp.requestFocusInWindow();
        JOptionPane.showMessageDialog(this,
                "Kode OTP baru telah dibuat: " + activeOtp,
                "OTP Diperbarui", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleVerifyOtp() {
        String error = validateOtpInput(txtOtp.getText(), activeOtp);
        if (error != null) {
            warn(error);
            return;
        }

        lblResetAccount.setText("Reset sandi untuk: " + targetUser.getEmail());
        clearPasswordFields();
        showStep(STEP_RESET);
        txtNewPassword.requestFocusInWindow();
    }

    private void handleSavePassword() {
        if (targetUser == null) {
            showStep(STEP_EMAIL);
            return;
        }

        String newPass = new String(txtNewPassword.getPassword());
        String confirmPass = new String(txtConfirmPassword.getPassword());
        String error = validateNewPassword(newPass, confirmPass, targetUser.getPasswordHash());
        if (error != null) {
            warn(error);
            return;
        }

        try {
            if (targetUser.resetPassword(newPass)) {
                String savedEmail = targetUser.getEmail();
                String savedName = (targetUser.getName() != null && !targetUser.getName().isBlank())
                        ? targetUser.getName()
                        : targetUser.getUsername();
                activeOtp = null;
                clearPasswordFields();
                lblSuccessInfo.setText("<html>Password untuk <b>" + escapeHtml(savedName) + "</b> ("
                        + escapeHtml(savedEmail)
                        + ") telah disimpan ke database. Silakan login menggunakan password baru Anda.</html>");
                showStep(STEP_SUCCESS);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Gagal memperbarui password. Data akun tidak ditemukan di database.",
                        "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan password ke database:\n" + ex.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showStep(String step) {
        stepCards.show(stepContainer, step);
        switch (step) {
            case STEP_EMAIL:
                pillEmail.setState(StepState.ACTIVE);
                pillOtp.setState(StepState.PENDING);
                pillReset.setState(StepState.PENDING);
                break;
            case STEP_OTP:
                pillEmail.setState(StepState.DONE);
                pillOtp.setState(StepState.ACTIVE);
                pillReset.setState(StepState.PENDING);
                break;
            case STEP_RESET:
                pillEmail.setState(StepState.DONE);
                pillOtp.setState(StepState.DONE);
                pillReset.setState(StepState.ACTIVE);
                break;
            case STEP_SUCCESS:
                pillEmail.setState(StepState.DONE);
                pillOtp.setState(StepState.DONE);
                pillReset.setState(StepState.DONE);
                break;
            default:
                break;
        }
    }

    private void resetFlow() {
        targetUser = null;
        activeOtp = null;
        txtEmail.setText("");
        txtOtp.setText("");
        clearPasswordFields();
        showStep(STEP_EMAIL);
        txtEmail.requestFocusInWindow();
    }

    private void clearPasswordFields() {
        txtNewPassword.setText("");
        txtConfirmPassword.setText("");
        txtNewPassword.setEchoChar('•');
        txtConfirmPassword.setEchoChar('•');
        btnShowNew.setText("Show");
        btnShowConfirm.setText("Show");
    }

    private void openLogin() {
        dispose();
        new LoginDoto().setVisible(true);
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    private JPanel createStepPanel() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(UIComponents.TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private UIComponents.GradientButton createPrimaryButton(String text) {
        UIComponents.GradientButton btn = new UIComponents.GradientButton(
                text, UIComponents.PINK_START, UIComponents.PINK_END);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(350, 42));
        return btn;
    }

    private JButton createLinkButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setForeground(UIComponents.TEXT_DARK);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel centerRow(JComponent comp) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        row.add(comp);
        return row;
    }

    private JButton createShowButton(JPasswordField field) {
        JButton btn = new JButton("Show");
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btn.setForeground(UIComponents.TEXT_MUTED);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            if ("Show".equals(btn.getText())) {
                field.setEchoChar((char) 0);
                btn.setText("Hide");
            } else {
                field.setEchoChar('•');
                btn.setText("Show");
            }
        });
        return btn;
    }

    private UIComponents.RoundedPanel wrapPasswordField(JPasswordField field, JButton toggleBtn) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(new EmptyBorder(0, 12, 0, 8));
        field.setOpaque(false);
        field.setEchoChar('•');

        UIComponents.RoundedPanel box = new UIComponents.RoundedPanel(12, FIELD_BG);
        box.setBorderColor(UIComponents.BORDER_SOFT);
        box.setLayout(new BorderLayout());
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        box.setPreferredSize(new Dimension(350, 40));
        box.add(field, BorderLayout.CENTER);
        box.add(toggleBtn, BorderLayout.EAST);
        return box;
    }

    private static String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static String generateOtp() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }

    public static String validateOtpInput(String input, String expectedOtp) {
        String code = input == null ? "" : input.trim();
        if (code.isEmpty()) {
            return "Kode OTP wajib diisi!";
        }
        if (code.length() != OTP_LENGTH || !code.chars().allMatch(Character::isDigit)) {
            return "Kode OTP harus terdiri dari 6 digit angka!";
        }
        if (expectedOtp == null || !expectedOtp.equals(code)) {
            return "Kode OTP tidak cocok! Periksa kembali kode Anda.";
        }
        return null;
    }

    public static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }

    public static String validateNewPassword(String newPassword, String confirmPassword, String currentPassword) {
        if (newPassword == null || newPassword.isEmpty() || confirmPassword == null || confirmPassword.isEmpty()) {
            return "Password baru dan konfirmasi wajib diisi!";
        }
        if (newPassword.length() < MIN_PASSWORD_LENGTH) {
            return "Password baru minimal " + MIN_PASSWORD_LENGTH + " karakter!";
        }
        if (!newPassword.equals(confirmPassword)) {
            return "Konfirmasi password tidak cocok dengan password baru!";
        }
        if (currentPassword != null) {
            String inputHash = sha256Hex(newPassword);
            String storedHash = sha256Hex(currentPassword);
            if (MessageDigest.isEqual(
                    inputHash.getBytes(StandardCharsets.UTF_8),
                    storedHash.getBytes(StandardCharsets.UTF_8))) {
                return "Password baru harus berbeda dari password lama!";
            }
        }
        return null;
    }

    private enum StepState {
        PENDING, ACTIVE, DONE
    }

    private static class StepPill extends JLabel {
        private Color bgColor = FIELD_BG;
        private Color borderColor = UIComponents.BORDER_SOFT;

        StepPill(String text) {
            super(text, SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setOpaque(false);
            setBorder(new EmptyBorder(4, 8, 4, 8));
            setState(StepState.PENDING);
        }

        void setState(StepState state) {
            switch (state) {
                case ACTIVE:
                    bgColor = OTP_BOX_BG;
                    borderColor = UIComponents.PINK_END;
                    setForeground(UIComponents.ACCENT_PINK);
                    break;
                case DONE:
                    bgColor = SUCCESS_BG;
                    borderColor = new Color(134, 239, 172);
                    setForeground(SUCCESS_GREEN);
                    break;
                case PENDING:
                default:
                    bgColor = FIELD_BG;
                    borderColor = UIComponents.BORDER_SOFT;
                    setForeground(SUBTEXT);
                    break;
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class NumericLengthFilter extends DocumentFilter {
        private final int maxLength;

        NumericLengthFilter(int maxLength) {
            this.maxLength = maxLength;
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            if (string == null) {
                return;
            }
            String digits = string.replaceAll("\\D", "");
            int allowed = maxLength - fb.getDocument().getLength();
            if (allowed > 0 && !digits.isEmpty()) {
                super.insertString(fb, offset, digits.substring(0, Math.min(allowed, digits.length())), attr);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            if (text == null) {
                super.replace(fb, offset, length, null, attrs);
                return;
            }
            String digits = text.replaceAll("\\D", "");
            if (!text.isEmpty() && digits.isEmpty()) {
                return;
            }
            int allowed = maxLength - (fb.getDocument().getLength() - length);
            if (allowed > 0) {
                super.replace(fb, offset, length, digits.substring(0, Math.min(allowed, digits.length())), attrs);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ForgotPasswordDoto().setVisible(true));
    }
}
