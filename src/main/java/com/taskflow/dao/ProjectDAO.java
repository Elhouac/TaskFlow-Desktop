package com.taskflow.dao;

import com.taskflow.config.DatabaseConnection;
import com.taskflow.model.Member;
import com.taskflow.model.Project;
import com.taskflow.model.TaskStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Data Access Object for projects and project-member assignments.
 */
public class ProjectDAO {

    public List<Project> findAllByAdminId(int adminId) throws SQLException {
        String sql = """
                SELECT id, admin_id, name, description
                FROM projects
                WHERE admin_id = ?
                ORDER BY id DESC
                """;
        List<Project> projects = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, adminId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    projects.add(mapProject(rs));
                }
            }
        }
        return projects;
    }

    public List<Project> findByMemberId(int memberId) throws SQLException {
        String sql = """
                SELECT p.id, p.admin_id, p.name, p.description
                FROM projects p
                INNER JOIN project_members pm ON pm.project_id = p.id
                WHERE pm.member_id = ?
                ORDER BY p.id DESC
                """;
        List<Project> projects = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    projects.add(mapProject(rs));
                }
            }
        }
        return projects;
    }

    public Optional<Project> findById(int adminId, int projectId) throws SQLException {
        String sql = """
                SELECT id, admin_id, name, description
                FROM projects
                WHERE admin_id = ? AND id = ?
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, adminId);
            ps.setInt(2, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapProject(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int create(int adminId, String name, String description) throws SQLException {
        String sql = """
                INSERT INTO projects (admin_id, name, description)
                VALUES (?, ?, ?)
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, adminId);
            ps.setString(2, name);
            ps.setString(3, description);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Creating project failed, no ID obtained.");
    }

    public boolean update(int adminId, int projectId, String name, String description) throws SQLException {
        String sql = """
                UPDATE projects
                SET name = ?, description = ?
                WHERE id = ? AND admin_id = ?
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, description);
            ps.setInt(3, projectId);
            ps.setInt(4, adminId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int adminId, int projectId) throws SQLException {
        String sql = "DELETE FROM projects WHERE id = ? AND admin_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setInt(2, adminId);
            return ps.executeUpdate() > 0;
        }
    }

    // --- Project Members ---

    public List<Member> findMembersByProjectId(int projectId) throws SQLException {
        String sql = """
                SELECT m.id, m.admin_id, m.full_name, m.email
                FROM members m
                INNER JOIN project_members pm ON pm.member_id = m.id
                WHERE pm.project_id = ?
                ORDER BY m.full_name
                """;
        List<Member> members = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    members.add(new Member(
                            rs.getInt("id"),
                            rs.getInt("admin_id"),
                            rs.getString("full_name"),
                            rs.getString("email")
                    ));
                }
            }
        }
        return members;
    }

    public boolean isMemberAssigned(int projectId, int memberId) throws SQLException {
        String sql = "SELECT 1 FROM project_members WHERE project_id = ? AND member_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setInt(2, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void addMemberToProject(int projectId, int memberId) throws SQLException {
        String sql = "INSERT INTO project_members (project_id, member_id) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setInt(2, memberId);
            ps.executeUpdate();
        }
    }

    public boolean removeMemberFromProject(int projectId, int memberId) throws SQLException {
        String sql = "DELETE FROM project_members WHERE project_id = ? AND member_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            ps.setInt(2, memberId);
            return ps.executeUpdate() > 0;
        }
    }

    // --- Progress & Task Statistics ---

    public int getProjectProgress(int projectId) throws SQLException {
        String sql = """
                SELECT
                    COUNT(*) AS total,
                    SUM(CASE WHEN status = 'DONE' THEN 1 ELSE 0 END) AS done_count
                FROM tasks
                WHERE project_id = ?
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, projectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int total = rs.getInt("total");
                    int done = rs.getInt("done_count");
                    if (total == 0) {
                        return 0;
                    }
                    return (int) Math.round((done * 100.0) / total);
                }
            }
        }
        return 0;
    }

    public Map<TaskStatus, Integer> getTaskDistributionByAdmin(int adminId) throws SQLException {
        Map<TaskStatus, Integer> counts = new EnumMap<>(TaskStatus.class);
        for (TaskStatus status : TaskStatus.values()) {
            counts.put(status, 0);
        }
        String sql = """
                SELECT t.status, COUNT(*) AS cnt
                FROM tasks t
                INNER JOIN projects p ON p.id = t.project_id
                WHERE p.admin_id = ?
                GROUP BY t.status
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, adminId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String statusStr = rs.getString("status");
                    if (statusStr != null) {
                        try {
                            TaskStatus status = TaskStatus.valueOf(statusStr.toUpperCase());
                            counts.put(status, rs.getInt("cnt"));
                        } catch (IllegalArgumentException ignored) {
                            // Ignore unknown status values
                        }
                    }
                }
            }
        }
        return counts;
    }

    private Project mapProject(ResultSet rs) throws SQLException {
        return new Project(
                rs.getInt("id"),
                rs.getInt("admin_id"),
                rs.getString("name"),
                rs.getString("description")
        );
    }
}
