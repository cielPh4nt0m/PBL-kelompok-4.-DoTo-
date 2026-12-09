package id.ac.polinema.backend;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Project {
    private UUID id;
    private String key;
    private String name;
    private int nextSeq;
    private int archiveAfterHours;
    private UUID createdBy;
    private long createdAt;

    public Project(UUID id, String key, String name, int nextSeq,
                   int archiveAfterHours, UUID createdBy, long createdAt) {
        this.id = id;
        this.key = key;
        this.name = name;
        this.nextSeq = nextSeq;
        this.archiveAfterHours = archiveAfterHours;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getKey() { return key; }
    public String getName() { return name; }
    public int getNextSeq() { return nextSeq; }
    public int getArchiveAfterHours() { return archiveAfterHours; }
    public UUID getCreatedBy() { return createdBy; }
    public long getCreatedAt() { return createdAt; }

    public static List<Project> getAll() {
        List<Project> list = new ArrayList<>();
        String sql = "SELECT id, key, name, next_seq, archive_after_hours, created_by, created_at " +
                     "FROM projects ORDER BY created_at DESC";

        try (Connection c = DBHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static Project findByKey(String key) {
        String sql = "SELECT id, key, name, next_seq, archive_after_hours, created_by, created_at " +
                     "FROM projects WHERE key = ? LIMIT 1";

        try (Connection c = DBHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Overload jika createdBy bertipe UUID
    public static Project create(String key, String name, UUID createdBy) {
        UUID newId = UUID.randomUUID();
        long now = System.currentTimeMillis();
        String sql = "INSERT INTO projects (id, key, name, next_seq, archive_after_hours, created_by, created_at) " +
                     "VALUES (?, ?, ?, 1, 72, ?, ?)";

        try (Connection c = DBHelper.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setObject(1, newId);
            ps.setString(2, key);
            ps.setString(3, name);
            ps.setObject(4, createdBy);
            ps.setLong(5, now);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                return new Project(newId, key, name, 1, 72, createdBy, now);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Overload jika createdBy bertipe String (misal UUID dalam bentuk teks)
    public static Project create(String key, String name, String createdByStr) {
        UUID createdByUuid = null;
        if (createdByStr != null && !createdByStr.isBlank()) {
            try {
                createdByUuid = UUID.fromString(createdByStr.trim());
            } catch (IllegalArgumentException ignored) {
                createdByUuid = null;
            }
        }
        return create(key, name, createdByUuid);
    }

    private static Project mapRow(ResultSet rs) throws SQLException {
        return new Project(
            (UUID) rs.getObject("id"),
            rs.getString("key"),
            rs.getString("name"),
            rs.getInt("next_seq"),
            rs.getInt("archive_after_hours"),
            (UUID) rs.getObject("created_by"),
            rs.getLong("created_at")
        );
    }

    public static String delete(UUID projectId) {
        if (projectId == null) {
            return "ID project tidak valid.";
        }
        try (Connection c = DBHelper.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement psTasks = c.prepareStatement("DELETE FROM tasks WHERE project_id = ?")) {
                    psTasks.setObject(1, projectId);
                    psTasks.executeUpdate();
                }
                try (PreparedStatement psSegs = c.prepareStatement("DELETE FROM segments WHERE project_id = ?")) {
                    psSegs.setObject(1, projectId);
                    psSegs.executeUpdate();
                }
                try (PreparedStatement psProj = c.prepareStatement("DELETE FROM projects WHERE id = ?")) {
                    psProj.setObject(1, projectId);
                    if (psProj.executeUpdate() > 0) {
                        c.commit();
                        return "SUCCESS";
                    }
                }
                c.rollback();
                return "Project tidak ditemukan.";
            } catch (SQLException ex) {
                c.rollback();
                ex.printStackTrace();
                return "Gagal menghapus project: " + ex.getMessage();
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Koneksi database gagal: " + e.getMessage();
        }
    }
}
