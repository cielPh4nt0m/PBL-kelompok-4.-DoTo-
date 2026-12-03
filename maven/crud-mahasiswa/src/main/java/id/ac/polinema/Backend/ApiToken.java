package id.ac.polinema.backend;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ApiToken {
    private UUID id;
    private UUID userId;
    private String label;
    private Timestamp createdAt;
    private Timestamp lastUsedAt;
    private Timestamp revokedAt;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getLastUsedAt() {
        return lastUsedAt;
    }

    public void setLastUsedAt(Timestamp lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }

    public Timestamp getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(Timestamp revokedAt) {
        this.revokedAt = revokedAt;
    }

    public boolean isActive() {
        return revokedAt == null;
    }

    public static List<ApiToken> getByUser(UUID userId) {
        List<ApiToken> list = new ArrayList<>();
        if (userId == null) {
            return list;
        }
        String sql = "SELECT id, user_id, label, created_at, last_used_at, revoked_at " +
                     "FROM api_tokens WHERE user_id = ? ORDER BY created_at DESC";
        try (var c = DBHelper.getConnection();
             var ps = c.prepareStatement(sql)) {
            ps.setObject(1, userId);
            try (var rs = ps.executeQuery()) {
                while (rs.next()) {
                    ApiToken t = new ApiToken();
                    t.setId(rs.getObject("id", UUID.class));
                    t.setUserId(rs.getObject("user_id", UUID.class));
                    t.setLabel(rs.getString("label"));
                    t.setCreatedAt(rs.getTimestamp("created_at"));
                    t.setLastUsedAt(rs.getTimestamp("last_used_at"));
                    t.setRevokedAt(rs.getTimestamp("revoked_at"));
                    list.add(t);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static String create(UUID userId, String label) {
        UUID ownerId = userId;
        if (ownerId == null) {
            User first = User.findFirstUser();
            if (first != null) {
                ownerId = first.getId();
            }
        }
        if (ownerId == null) {
            return null;
        }

        String rawToken = "doto_" + UUID.randomUUID().toString().replace("-", "");
        String tokenHash = sha256Hex(rawToken);
        String sql = "INSERT INTO api_tokens (id, user_id, token_hash, label) VALUES (gen_random_uuid(), ?, ?, ?)";
        try (var c = DBHelper.getConnection();
             var ps = c.prepareStatement(sql)) {
            ps.setObject(1, ownerId);
            ps.setString(2, tokenHash);
            ps.setString(3, label.trim());
            if (ps.executeUpdate() > 0) {
                return rawToken;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean revoke(UUID tokenId) {
        if (tokenId == null) return false;
        String sql = "UPDATE api_tokens SET revoked_at = CURRENT_TIMESTAMP WHERE id = ?";
        return DBHelper.executeQuery(sql, tokenId);
    }

    private static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return input;
        }
    }
}
