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

    public static List<Project> getAllForUser(UUID userId) {
        List<Project> list = new ArrayList<>();
        if (userId == null) {
            return list;
        }
        try (Connection c = DBHelper.getConnection()) {
            ensureMembersTable(c);
            String sql = "SELECT DISTINCT p.id, p.key, p.name, p.next_seq, p.archive_after_hours, p.created_by, p.created_at " +
                         "FROM projects p " +
                         "LEFT JOIN project_members pm ON pm.project_id = p.id AND pm.user_id = ? " +
                         "WHERE p.created_by = ? OR pm.user_id IS NOT NULL " +
                         "ORDER BY p.created_at DESC";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setObject(1, userId);
                ps.setObject(2, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapRow(rs));
                    }
                }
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
                if (createdBy != null) {
                    addMember(newId, createdBy);
                }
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
        return delete(projectId, null, true);
    }

    public static String delete(UUID projectId, UUID requesterId) {
        return delete(projectId, requesterId, false);
    }

    private static String delete(UUID projectId, UUID requesterId, boolean skipOwnerCheck) {
        if (projectId == null) {
            return "ID project tidak valid.";
        }
        try (Connection c = DBHelper.getConnection()) {
            if (!skipOwnerCheck) {
                if (requesterId == null) {
                    return "Akses ditolak! User tidak dikenali.";
                }
                try (PreparedStatement psOwner = c.prepareStatement("SELECT created_by FROM projects WHERE id = ?")) {
                    psOwner.setObject(1, projectId);
                    try (ResultSet rs = psOwner.executeQuery()) {
                        if (!rs.next()) {
                            return "Project tidak ditemukan.";
                        }
                        UUID ownerId = (UUID) rs.getObject("created_by");
                        if (ownerId == null || !ownerId.equals(requesterId)) {
                            return "Akses ditolak! Anda hanya dapat menghapus project buatan Anda sendiri.";
                        }
                    }
                }
            }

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
                try (PreparedStatement psMembers = c.prepareStatement("DELETE FROM project_members WHERE project_id = ?")) {
                    psMembers.setObject(1, projectId);
                    psMembers.executeUpdate();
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

    private static void ensureMembersTable(Connection c) throws SQLException {
        String ddl = "CREATE TABLE IF NOT EXISTS project_members (" +
                     "project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE, " +
                     "user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE, " +
                     "joined_at BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM clock_timestamp()) * 1000)::BIGINT, " +
                     "PRIMARY KEY (project_id, user_id))";
        try (java.sql.Statement st = c.createStatement()) {
            st.execute(ddl);
        }
    }

    public static boolean isMember(UUID projectId, UUID userId) {
        if (projectId == null || userId == null) {
            return false;
        }
        try (Connection c = DBHelper.getConnection()) {
            ensureMembersTable(c);
            String sql = "SELECT 1 FROM projects p " +
                         "LEFT JOIN project_members pm ON pm.project_id = p.id AND pm.user_id = ? " +
                         "WHERE p.id = ? AND (p.created_by = ? OR pm.user_id IS NOT NULL) LIMIT 1";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setObject(1, userId);
                ps.setObject(2, projectId);
                ps.setObject(3, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static List<User> getMembers(UUID projectId) {
        List<User> list = new ArrayList<>();
        if (projectId == null) {
            return list;
        }
        try (Connection c = DBHelper.getConnection()) {
            ensureMembersTable(c);
            String sql = "SELECT u.id, u.username, u.email, u.name " +
                         "FROM users u " +
                         "JOIN projects p ON p.id = ? " +
                         "LEFT JOIN project_members pm ON pm.project_id = p.id AND pm.user_id = u.id " +
                         "WHERE p.created_by = u.id OR pm.user_id IS NOT NULL " +
                         "ORDER BY u.username ASC";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setObject(1, projectId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        User u = new User();
                        u.setId(rs.getObject("id", UUID.class));
                        u.setUsername(rs.getString("username"));
                        u.setEmail(rs.getString("email"));
                        u.setName(rs.getString("name"));
                        list.add(u);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static String addMember(UUID projectId, UUID userId) {
        if (projectId == null || userId == null) {
            return "Project atau User tidak valid.";
        }
        try (Connection c = DBHelper.getConnection()) {
            ensureMembersTable(c);
            String sql = "INSERT INTO project_members (project_id, user_id, joined_at) VALUES (?, ?, ?) ON CONFLICT DO NOTHING";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setObject(1, projectId);
                ps.setObject(2, userId);
                ps.setLong(3, System.currentTimeMillis());
                ps.executeUpdate();
                return "SUCCESS";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Gagal menambah anggota: " + e.getMessage();
        }
    }

    public static String removeMember(UUID projectId, UUID userId) {
        if (projectId == null || userId == null) {
            return "Project atau User tidak valid.";
        }
        try (Connection c = DBHelper.getConnection()) {
            ensureMembersTable(c);
            String sql = "DELETE FROM project_members WHERE project_id = ? AND user_id = ?";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setObject(1, projectId);
                ps.setObject(2, userId);
                ps.executeUpdate();
                return "SUCCESS";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Gagal mengeluarkan anggota: " + e.getMessage();
        }
    }
}
