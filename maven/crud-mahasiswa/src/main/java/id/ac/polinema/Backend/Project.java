package id.ac.polinema.backend;

import java.sql.*;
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
    private Timestamp createdAt;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getNextSeq() {
        return nextSeq;
    }

    public void setNextSeq(int nextSeq) {
        this.nextSeq = nextSeq;
    }

    public int getArchiveAfterHours() {
        return archiveAfterHours;
    }

    public void setArchiveAfterHours(int archiveAfterHours) {
        this.archiveAfterHours = archiveAfterHours;
    }

    public UUID getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UUID createdBy) {
        this.createdBy = createdBy;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public static List<Project> getAll() {
        List<Project> list = new ArrayList<>();
        String sql = "SELECT id, \"key\", name, next_seq, archive_after_hours, created_by, created_at " +
                     "FROM projects ORDER BY created_at ASC";
        try (var c = DBHelper.getConnection();
             var ps = c.prepareStatement(sql);
             var rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static Project findByKey(String key) {
        String sql = "SELECT id, \"key\", name, next_seq, archive_after_hours, created_by, created_at " +
                     "FROM projects WHERE UPPER(\"key\") = UPPER(?) LIMIT 1";
        try (var c = DBHelper.getConnection();
             var ps = c.prepareStatement(sql)) {
            ps.setString(1, key.trim());
            try (var rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String create(String key, String name, UUID createdBy) {
        String cleanKey = key.trim().toUpperCase();
        String cleanName = name.trim();

        if (findByKey(cleanKey) != null) {
            return "Project key '" + cleanKey + "' sudah digunakan!";
        }

        UUID ownerId = createdBy;
        if (ownerId == null) {
            User first = User.findFirstUser();
            if (first != null) {
                ownerId = first.getId();
            }
        }

        String sql = "INSERT INTO projects (id, \"key\", name, next_seq, archive_after_hours, created_by) " +
                     "VALUES (gen_random_uuid(), ?, ?, 1, 72, ?)";
        try (var c = DBHelper.getConnection();
             var ps = c.prepareStatement(sql)) {
            ps.setString(1, cleanKey);
            ps.setString(2, cleanName);
            ps.setObject(3, ownerId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                return "SUCCESS";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Gagal membuat project: " + e.getMessage();
        }
        return "Gagal membuat project.";
    }

    private static Project mapRow(ResultSet rs) throws SQLException {
        Project p = new Project();
        p.setId(rs.getObject("id", UUID.class));
        p.setKey(rs.getString("key"));
        p.setName(rs.getString("name"));
        p.setNextSeq(rs.getInt("next_seq"));
        p.setArchiveAfterHours(rs.getInt("archive_after_hours"));
        p.setCreatedBy(rs.getObject("created_by", UUID.class));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        return p;
    }
}
