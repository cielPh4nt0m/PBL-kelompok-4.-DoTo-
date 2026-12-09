package id.ac.polinema;

import id.ac.polinema.backend.DBHelper;
import id.ac.polinema.backend.User;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class ChangePasswordDoto extends JFrame {

    private final User user;
    private JPasswordField txtOld, txtNew, txtConfirm;
    private JButton btnShow;

    public ChangePasswordDoto(User user) {
        this.user = user;

        setTitle("Doto - Change Password");
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 580));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Latar gradien pastel (sama dengan LoginDoto)
        JPanel bg = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(248, 226, 236),
                        getWidth(), getHeight(), new Color(214, 234, 252)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        bg.setLayout(new GridBagLayout());

        // Header kiri atas
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        header.setOpaque(false);
        JLabel logo = new JLabel("Doto");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logo.setForeground(new Color(30, 41, 59));
        JLabel tag = new JLabel("•  Manajemen Tugas Tim & Agen AI");
        tag.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tag.setForeground(new Color(100, 116, 139));
        header.add(logo);
        header.add(tag);

        // Kartu putih rounded
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(null);
        card.setPreferredSize(new Dimension(380, 470));

        JLabel title = new JLabel("Change password");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(30, 41, 59));
        title.setBounds(35, 25, 300, 30);
        card.add(title);

        JLabel sub = new JLabel("Use a strong password you don't use elsewhere");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(148, 163, 184));
        sub.setBounds(35, 55, 310, 20);
        card.add(sub);

        txtOld = addField(card, "Current password", 90);
        txtNew = addField(card, "New password", 165);
        txtConfirm = addField(card, "Confirm new password", 240);

        btnShow = new JButton("Show password");
        btnShow.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btnShow.setForeground(new Color(100, 116, 139));
        btnShow.setContentAreaFilled(false);
        btnShow.setBorderPainted(false);
        btnShow.setFocusPainted(false);
        btnShow.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnShow.setBounds(35, 318, 130, 20);
        btnShow.addActionListener(e -> toggleShow());
        card.add(btnShow);

        // Tombol pink gradien
        JButton save = new JButton("Save Password") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(244, 63, 130),
                        getWidth(), 0, new Color(236, 72, 153)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        save.setFont(new Font("Segoe UI", Font.BOLD, 13));
        save.setForeground(Color.WHITE);
        save.setContentAreaFilled(false);
        save.setBorderPainted(false);
        save.setFocusPainted(false);
        save.setCursor(new Cursor(Cursor.HAND_CURSOR));
        save.setBounds(35, 350, 310, 42);
        save.addActionListener(e -> prosesUbah());
        card.add(save);

        JButton cancel = new JButton("Cancel");
        cancel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        cancel.setForeground(new Color(30, 41, 59));
        cancel.setContentAreaFilled(false);
        cancel.setBorderPainted(false);
        cancel.setFocusPainted(false);
        cancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancel.setBounds(35, 400, 310, 25);
        cancel.addActionListener(e -> dispose());
        card.add(cancel);

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        bg.add(card);
        add(bg, BorderLayout.CENTER);
    }

    private JPasswordField addField(JPanel card, String label, int y) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(100, 116, 139));
        lbl.setBounds(35, y, 250, 18);
        card.add(lbl);

        JPasswordField pf = new JPasswordField() {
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
        pf.setOpaque(false);
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pf.setBorder(new EmptyBorder(0, 12, 0, 12));
        pf.setBounds(35, y + 20, 310, 38);
        card.add(pf);
        return pf;
    }

    private void toggleShow() {
        boolean show = btnShow.getText().equals("Show password");
        char echo = show ? (char) 0 : '•';
        txtOld.setEchoChar(echo);
        txtNew.setEchoChar(echo);
        txtConfirm.setEchoChar(echo);
        btnShow.setText(show ? "Hide password" : "Show password");
    }

    private void prosesUbah() {
        String oldP = new String(txtOld.getPassword());
        String newP = new String(txtNew.getPassword());
        String conf = new String(txtConfirm.getPassword());

        if (oldP.isEmpty() || newP.isEmpty() || conf.isEmpty()) {
            warn("Semua kolom wajib diisi!");
        } else if (newP.length() < 8) {
            warn("Password baru minimal 8 karakter!");
        } else if (!newP.equals(conf)) {
            warn("Konfirmasi password tidak sama!");
        } else if (newP.equals(oldP)) {
            warn("Password baru harus berbeda dari yang lama!");
        } else if (ubahPassword(oldP, newP)) {
            JOptionPane.showMessageDialog(this, "Password berhasil diubah!",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Password lama salah!",
                    "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Cek password lama + update dalam satu query.
    // Kalau password lama salah, tidak ada baris yang berubah dan hasilnya false.
    private boolean ubahPassword(String oldP, String newP) {
        if (user == null || user.getId() == null) return false;

        String sql = "UPDATE users SET password_hash = ? WHERE id = ? AND password_hash = ?";
        try (var c = DBHelper.getConnection();
                var ps = c.prepareStatement(sql)) {
            ps.setString(1, newP);
            ps.setObject(2, user.getId());   // UUID
            ps.setString(3, oldP);

            if (ps.executeUpdate() == 1) {
                user.setPasswordHash(newP);  // sinkronkan objek yang sedang login
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal terhubung ke database:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    // Untuk tes cepat: langsung buka halaman ini dengan user pertama di database
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChangePasswordDoto(User.findFirstUser()).setVisible(true));
    }
}
