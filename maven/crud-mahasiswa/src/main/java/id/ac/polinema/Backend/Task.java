package id.ac.polinema.backend;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Task {
    // [REVISI] Daftar kategori/status resmi. Dipakai bersama oleh halaman Segment dan Dashboard
    // supaya nama status selalu sama dan angka di dashboard tersinkron.
    public static final String[] STATUSES = { "Idea", "Todo", "In Progress", "Needs Review", "Done" };
    public static final String[] PRIORITIES = { "LOW", "MEDIUM", "HIGH" };

    private UUID id;
    private UUID projectId;
    private UUID segmentId;
    private int seq;
    private String displayId;
    private String title;
    private String description;
    private String status;
    private String priority;
    private UUID assigneeId;
    private String assigneeUsername;
    private UUID createdBy;
    private Timestamp archivedAt;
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

    public UUID getSegmentId() {
        return segmentId;
    }

    public void setSegmentId(UUID segmentId) {
        this.segmentId = segmentId;
    }

    public int getSeq() {
        return seq;
    }

    public void setSeq(int seq) {
        this.seq = seq;
    }

    public String getDisplayId() {
        return displayId;
    }

    public void setDisplayId(String displayId) {
        this.displayId = displayId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public UUID getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(UUID assigneeId) {
        this.assigneeId = assigneeId;
    }

    public String getAssigneeUsername() {
        return assigneeUsername;
    }

    public void setAssigneeUsername(String assigneeUsername) {
        this.assigneeUsername = assigneeUsername;
    }

    public UUID getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UUID createdBy) {
        this.createdBy = createdBy;
    }

    public Timestamp getArchivedAt() {
        return archivedAt;
    }

    public void setArchivedAt(Timestamp archivedAt) {
        this.archivedAt = archivedAt;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public static String toDbStatus(String uiStatus) {
        if (uiStatus == null) return "todo";
        switch (uiStatus.trim().toLowerCase()) {
            case "idea": return "idea";
            case "todo": return "todo";
            case "in progress":
            case "in_progress": return "in_progress";
            case "needs review":
            case "needs_review": return "needs_review";
            case "done": return "done";
            default: return "todo";
        }
    }

    public static String toDisplayStatus(String dbStatus) {
        if (dbStatus == null) return "Todo";
        switch (dbStatus.trim().toLowerCase()) {
            case "idea": return "Idea";
            case "todo": return "Todo";
            case "in_progress":
            case "in progress": return "In Progress";
            case "needs_review":
            case "needs review": return "Needs Review";
            case "done": return "Done";
            default: return "Todo";
        }
    }

    public static List<Task> getByProject(UUID projectId, boolean includeArchived) {
        List<Task> list = new ArrayList<>();
        if (projectId == null) {
            return list;
        }
        String sql = "SELECT t.id, t.project_id, t.segment_id, t.seq, t.display_id, t.title, t.description, " +
                     "t.status, t.priority, t.assignee_id, t.created_by, t.archived_at, t.created_at, " +
                     "u.username AS assignee_username " +
                     "FROM tasks t " +
                     "LEFT JOIN users u ON t.assignee_id = u.id " +
                     "WHERE t.project_id = ? " +
                     (includeArchived ? "" : "AND t.archived_at IS NULL ") +
                     "ORDER BY t.seq ASC, t.created_at ASC";
        try (var c = DBHelper.getConnection();
             var ps = c.prepareStatement(sql)) {
            ps.setObject(1, projectId);
            try (var rs = ps.executeQuery()) {
                while (rs.next()) {
                    Task t = new Task();
                    t.setId(rs.getObject("id", UUID.class));
                    t.setProjectId(rs.getObject("project_id", UUID.class));
                    t.setSegmentId(rs.getObject("segment_id", UUID.class));
                    t.setSeq(rs.getInt("seq"));
                    t.setDisplayId(rs.getString("display_id"));
                    t.setTitle(rs.getString("title"));
                    t.setDescription(rs.getString("description"));
                    t.setStatus(toDisplayStatus(rs.getString("status")));
                    String prio = rs.getString("priority");
                    t.setPriority(prio != null ? prio.toUpperCase() : "MEDIUM");
                    t.setAssigneeId(rs.getObject("assignee_id", UUID.class));
                    t.setAssigneeUsername(rs.getString("assignee_username"));
                    t.setCreatedBy(rs.getObject("created_by", UUID.class));
                    t.setArchivedAt(rs.getTimestamp("archived_at"));
                    t.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(t);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static Map<String, Integer> getStatusCountsForUser(UUID userId) {
        Map<String, Integer> counts = new HashMap<>();
        counts.put("Idea", 0);
        counts.put("Todo", 0);
        counts.put("In Progress", 0);
        counts.put("Needs Review", 0);
        counts.put("Done", 0);

        if (userId == null) {
            return counts;
        }

        String sql = "SELECT status, COUNT(*) AS cnt FROM tasks " +
                     "WHERE archived_at IS NULL AND assignee_id = ? GROUP BY status";
        try (var c = DBHelper.getConnection();
             var ps = c.prepareStatement(sql)) {
            ps.setObject(1, userId);
            try (var rs = ps.executeQuery()) {
                while (rs.next()) {
                    String display = toDisplayStatus(rs.getString("status"));
                    counts.put(display, counts.getOrDefault(display, 0) + rs.getInt("cnt"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return counts;
    }

    public static String create(UUID projectId, String projectKey, UUID segmentId, String title,
                                String priority, String uiStatus, UUID assigneeId, UUID createdBy) {
        return createWithDescription(projectId, projectKey, segmentId, title, "", priority, uiStatus, assigneeId, createdBy);
    }

    public static String createWithDescription(UUID projectId, String projectKey, UUID segmentId, String title,
                                               String description, String priority, String uiStatus,
                                               UUID assigneeId, UUID createdBy) {
        if (projectId == null || segmentId == null) {
            return "Project atau Segment tidak valid.";
        }

        UUID actorId = createdBy;
        if (actorId == null) {
            User first = User.findFirstUser();
            if (first != null) {
                actorId = first.getId();
            }
        }

        String seqSql = "UPDATE projects SET next_seq = COALESCE(next_seq, 1) + 1 WHERE id = ? RETURNING next_seq - 1";
        String insertSql = "INSERT INTO tasks (id, project_id, segment_id, seq, display_id, title, description, status, priority, assignee_id, created_by) " +
                           "VALUES (gen_random_uuid(), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (var c = DBHelper.getConnection()) {
            c.setAutoCommit(false);
            try {
                int seq = 1;
                try (var psSeq = c.prepareStatement(seqSql)) {
                    psSeq.setObject(1, projectId);
                    try (var rs = psSeq.executeQuery()) {
                        if (rs.next()) {
                            seq = rs.getInt(1);
                        }
                    }
                }

                String displayId = projectKey.toUpperCase() + "-" + seq;
                try (var psIns = c.prepareStatement(insertSql)) {
                    psIns.setObject(1, projectId);
                    psIns.setObject(2, segmentId);
                    psIns.setInt(3, seq);
                    psIns.setString(4, displayId);
                    psIns.setString(5, title.trim());
                    psIns.setString(6, description != null ? description.trim() : "");
                    psIns.setString(7, toDbStatus(uiStatus));
                    psIns.setString(8, priority != null ? priority.trim().toLowerCase() : "medium");
                    psIns.setObject(9, assigneeId != null ? assigneeId : actorId);
                    psIns.setObject(10, actorId);
                    psIns.executeUpdate();
                }
                c.commit();
                return "SUCCESS";
            } catch (SQLException ex) {
                c.rollback();
                ex.printStackTrace();
                return "Gagal menambah task: " + ex.getMessage();
            } finally {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Koneksi database gagal: " + e.getMessage();
        }
    }

    public static boolean updateStatus(UUID taskId, String uiStatus) {
        if (taskId == null) return false;
        String sql = "UPDATE tasks SET status = ?, status_changed_at = CURRENT_TIMESTAMP, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        return DBHelper.executeQuery(sql, toDbStatus(uiStatus), taskId);
    }

    public static String getDescriptionBySegment(UUID segmentId) {
        if (segmentId == null) return "";
        String sql = "SELECT description FROM tasks WHERE segment_id = ? LIMIT 1";
        try (var c = DBHelper.getConnection();
             var ps = c.prepareStatement(sql)) {
            ps.setObject(1, segmentId);
            try (var rs = ps.executeQuery()) {
                if (rs.next()) {
                    String desc = rs.getString("description");
                    return desc != null ? desc : "";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "";
    }

    public static String getPriorityBySegment(UUID segmentId) {
        if (segmentId == null) return "MEDIUM";
        String sql = "SELECT priority FROM tasks WHERE segment_id = ? LIMIT 1";
        try (var c = DBHelper.getConnection();
             var ps = c.prepareStatement(sql)) {
            ps.setObject(1, segmentId);
            try (var rs = ps.executeQuery()) {
                if (rs.next()) {
                    String p = rs.getString("priority");
                    return (p != null && !p.isBlank()) ? p.trim().toUpperCase() : "MEDIUM";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "MEDIUM";
    }

    public static void updateBySegment(UUID segmentId, String title, String description, String uiStatus) {
        updateBySegment(segmentId, title, description, "medium", uiStatus);
    }

    public static void updateBySegment(UUID segmentId, String title, String description, String priority, String uiStatus) {
        if (segmentId == null) return;
        String dbPrio = (priority != null && !priority.isBlank()) ? priority.trim().toLowerCase() : "medium";
        String sql = "UPDATE tasks SET title = ?, description = ?, priority = ?, status = ? WHERE segment_id = ?";
        DBHelper.executeQuery(sql, title, description != null ? description.trim() : "", dbPrio, toDbStatus(uiStatus), segmentId);
    }
}
