package id.ac.polinema.backend;

import java.sql.*;
import java.util.UUID;

public class User {
    private UUID id;
    private String username;
    private String email;
    private String name;
    private String passwordHash;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public User login(String usernameOrEmail, String passwordInput) {
        String sql = "SELECT id, username, email, name, password_hash " +
                "FROM users WHERE username = ? OR email = ? LIMIT 1";
        try (var c = DBHelper.getConnection();
                var ps = c.prepareStatement(sql)) {
            ps.setString(1, usernameOrEmail.trim());
            ps.setString(2, usernameOrEmail.trim());

            try (var rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    // Ganti bagian ini dengan verifikasi hash (mis. BCrypt/SHA-256) sesuai cara
                    // kamu menyimpan password
                    if (storedHash != null && storedHash.equals(passwordInput)) {
                        User u = new User();
                        u.setId(rs.getObject("id", UUID.class));
                        u.setUsername(rs.getString("username"));
                        u.setEmail(rs.getString("email"));
                        u.setName(rs.getString("name"));
                        u.setPasswordHash(storedHash);
                        return u;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean isUsernameTaken(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT 1 FROM users WHERE LOWER(username) = LOWER(?) LIMIT 1";
        try (var c = DBHelper.getConnection();
             var ps = c.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (var rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public String register(String username, String email, String password) {
        String cleanUsername = username.trim();
        String cleanEmail = email.trim();

        // 1. Cek apakah username atau email sudah pernah terdaftar (case-insensitive)
        String checkSql = "SELECT username, email FROM users WHERE LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?)";
        try (var c = DBHelper.getConnection();
             var psCheck = c.prepareStatement(checkSql)) {
            psCheck.setString(1, cleanUsername);
            psCheck.setString(2, cleanEmail);
            try (var rs = psCheck.executeQuery()) {
                while (rs.next()) {
                    if (cleanUsername.equalsIgnoreCase(rs.getString("username"))) {
                        return "Username '" + cleanUsername + "' sudah digunakan! Silakan pilih username lain.";
                    }
                    if (cleanEmail.equalsIgnoreCase(rs.getString("email"))) {
                        return "Email '" + cleanEmail + "' sudah terdaftar!";
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Koneksi database bermasalah: " + e.getMessage();
        }

        // 2. Insert user baru ke database
        String insertSql = "INSERT INTO users (id, username, email, name, password_hash) VALUES (gen_random_uuid(), ?, ?, ?, ?)";
        try (var c = DBHelper.getConnection();
             var psInsert = c.prepareStatement(insertSql)) {
            psInsert.setString(1, username.trim());
            psInsert.setString(2, email.trim());
            psInsert.setString(3, username.trim()); // Default nama diisi username
            psInsert.setString(4, password);
            int affected = psInsert.executeUpdate();
            if (affected > 0) {
                return "SUCCESS";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Gagal menyimpan ke database: " + e.getMessage();
        }
        return "Gagal melakukan registrasi.";
    }

    public static User findFirstUser() {
        String sql = "SELECT id, username, email, name, password_hash FROM users ORDER BY created_at ASC LIMIT 1";
        try (var c = DBHelper.getConnection();
             var ps = c.prepareStatement(sql);
             var rs = ps.executeQuery()) {
            if (rs.next()) {
                User u = new User();
                u.setId(rs.getObject("id", UUID.class));
                u.setUsername(rs.getString("username"));
                u.setEmail(rs.getString("email"));
                u.setName(rs.getString("name"));
                u.setPasswordHash(rs.getString("password_hash"));
                return u;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static java.util.List<User> getAllUsers() {
        java.util.List<User> list = new java.util.ArrayList<>();
        String sql = "SELECT id, username, email, name FROM users ORDER BY username ASC";
        try (var c = DBHelper.getConnection();
             var ps = c.prepareStatement(sql);
             var rs = ps.executeQuery()) {
            while (rs.next()) {
                User u = new User();
                u.setId(rs.getObject("id", UUID.class));
                u.setUsername(rs.getString("username"));
                u.setEmail(rs.getString("email"));
                u.setName(rs.getString("name"));
                list.add(u);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean changePassword(String oldPassword, String newPassword) {
    if (id == null) return false;

    // Cek password lama dan update dalam satu query, jadi kalau password lama salah
    // tidak ada baris yang berubah (affected = 0).
    String sql = "UPDATE users SET password_hash = ? WHERE id = ? AND password_hash = ?";
    try (var c = DBHelper.getConnection();
            var ps = c.prepareStatement(sql)) {
        ps.setString(1, newPassword);
        ps.setObject(2, id);          // UUID
        ps.setString(3, oldPassword);

        if (ps.executeUpdate() == 1) {
            this.passwordHash = newPassword; // sinkronkan objek yang sedang login
            return true;
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return false;
    }

    public static User findByEmail(String email) throws SQLException {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT id, username, email, name, password_hash " +
                "FROM users WHERE LOWER(email) = LOWER(?) LIMIT 1";
        try (var c = DBHelper.getConnection();
                var ps = c.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (var rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getObject("id", UUID.class));
                    u.setUsername(rs.getString("username"));
                    u.setEmail(rs.getString("email"));
                    u.setName(rs.getString("name"));
                    u.setPasswordHash(rs.getString("password_hash"));
                    return u;
                }
            }
        }
        return null;
    }

    public boolean resetPassword(String newPassword) throws SQLException {
        if (id == null || newPassword == null || newPassword.isEmpty()) {
            return false;
        }
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        try (var c = DBHelper.getConnection();
                var ps = c.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setObject(2, id);
            if (ps.executeUpdate() == 1) {
                this.passwordHash = newPassword;
                return true;
            }
        }
        return false;
    }
}
