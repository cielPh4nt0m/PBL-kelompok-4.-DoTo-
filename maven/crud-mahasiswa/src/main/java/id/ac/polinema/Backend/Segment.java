package id.ac.polinema.backend;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Segment {
    private UUID id;
    private UUID projectId;
    private String name;
    private int position;
    private Timestamp createdAt;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public void setProjectId(UUID projectId) {
        this.projectId = projectId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public static List<Segment> getByProject(UUID projectId) {
        List<Segment> list = new ArrayList<>();
        if (projectId == null) {
            return list;
        }
        String sql = "SELECT id, project_id, name, position, created_at " +
                     "FROM segments WHERE project_id = ? ORDER BY position ASC, created_at ASC";
        try (var c = DBHelper.getConnection();
             var ps = c.prepareStatement(sql)) {
            ps.setObject(1, projectId);
            try (var rs = ps.executeQuery()) {
                while (rs.next()) {
                    Segment s = new Segment();
                    s.setId(rs.getObject("id", UUID.class));
                    s.setProjectId(rs.getObject("project_id", UUID.class));
                    s.setName(rs.getString("name"));
                    s.setPosition(rs.getInt("position"));
                    s.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(s);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static UUID createAndGetId(UUID projectId, String name) {
        if (projectId == null || name == null || name.trim().isEmpty()) {
            return null;
        }
        String cleanName = name.trim();
        String posSql = "SELECT COALESCE(MAX(position), 0) + 1 AS next_pos FROM segments WHERE project_id = ?";
        String insertSql = "INSERT INTO segments (id, project_id, name, position) VALUES (gen_random_uuid(), ?, ?, ?) RETURNING id";
        try (var c = DBHelper.getConnection()) {
            int nextPos = 1;
            try (var psPos = c.prepareStatement(posSql)) {
                psPos.setObject(1, projectId);
                try (var rs = psPos.executeQuery()) {
                    if (rs.next()) {
                        nextPos = rs.getInt("next_pos");
                    }
                }
            }
            try (var psIns = c.prepareStatement(insertSql)) {
                psIns.setObject(1, projectId);
                psIns.setString(2, cleanName);
                psIns.setInt(3, nextPos);
                try (var rs = psIns.executeQuery()) {
                    if (rs.next()) {
                        return rs.getObject("id", UUID.class);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String create(UUID projectId, String name) {
        if (projectId == null) {
            return "Project belum dipilih atau tidak ditemukan di database.";
        }
        String cleanName = name.trim();
        String posSql = "SELECT COALESCE(MAX(position), 0) + 1 AS next_pos FROM segments WHERE project_id = ?";
        String insertSql = "INSERT INTO segments (id, project_id, name, position) VALUES (gen_random_uuid(), ?, ?, ?)";
        try (var c = DBHelper.getConnection()) {
            int nextPos = 1;
            try (var psPos = c.prepareStatement(posSql)) {
                psPos.setObject(1, projectId);
                try (var rs = psPos.executeQuery()) {
                    if (rs.next()) {
                        nextPos = rs.getInt("next_pos");
                    }
                }
            }
            try (var psIns = c.prepareStatement(insertSql)) {
                psIns.setObject(1, projectId);
                psIns.setString(2, cleanName);
                psIns.setInt(3, nextPos);
                if (psIns.executeUpdate() > 0) {
                    return "SUCCESS";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Gagal menambah segment: " + e.getMessage();
        }
        return "Gagal menambah segment.";
    }

    public static String update(UUID id, String newName, int newPosition) {
            if (id == null || newName == null || newName.trim().isEmpty()) {
                return "ID atau nama segment tidak valid.";
            }
            String sql = "UPDATE segments SET name = ?, position = ? WHERE id = ?";
            try (var c = DBHelper.getConnection();
                 var ps = c.prepareStatement(sql)) {
                ps.setString(1, newName.trim());
                ps.setInt(2, newPosition);
                ps.setObject(3, id);
                if (ps.executeUpdate() > 0) {
                    return "SUCCESS";
                }
            } catch (SQLException e) {
                e.printStackTrace();
                return "Gagal mengubah segment: " + e.getMessage();
            }
            return "Segment tidak ditemukan.";
        }

        public static String delete(UUID id) {
            if (id == null) {
                return "ID segment tidak valid.";
            }
            String sql = "DELETE FROM segments WHERE id = ?";
            try (var c = DBHelper.getConnection();
                 var ps = c.prepareStatement(sql)) {
                ps.setObject(1, id);
                if (ps.executeUpdate() > 0) {
                    return "SUCCESS";
                }
            } catch (SQLException e) {
                e.printStackTrace();
                return "Gagal menghapus segment (pastikan tidak ada task di dalamnya): " + e.getMessage();
            }
            return "Segment tidak ditemukan.";
        }

        @Override
        public String toString() {
            return name != null ? name : "";
        }
}
