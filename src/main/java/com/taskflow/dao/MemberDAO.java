package com.taskflow.dao;

import com.taskflow.config.DatabaseConnection;
import com.taskflow.model.AccountCredentials;

import java.sql.*;
import java.util.Locale;
import java.util.Optional;

import com.taskflow.model.Member;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    public Optional<AccountCredentials> findCredentialsByEmail(
            String email) throws SQLException {

        if (email == null || email.isBlank()) {
            return Optional.empty();
        }

        String sql = """
                SELECT id, admin_id, full_name, password_hash
                FROM members
                WHERE email = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim().toLowerCase(Locale.ROOT));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(new AccountCredentials(
                            rs.getInt("id"),
                            rs.getInt("admin_id"),
                            rs.getString("full_name"),
                            rs.getString("password_hash")
                    ));
                }
            }
        }

        return Optional.empty();
    }

    //récupérer tous les membres appartenant à un administrateur.
    public List<Member> findAllByAdminId(int adminId) throws SQLException {

        String sql = """
            SELECT id, admin_id, full_name, email
            FROM members
            WHERE admin_id = ?
            ORDER BY full_name
            """;

        List<Member> members = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, adminId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Member member = new Member(
                            rs.getInt("id"),
                            rs.getInt("admin_id"),
                            rs.getString("full_name"),
                            rs.getString("email")
                    );

                    members.add(member);
                }
            }
        }

        return members;
    }


// Récupérer un membre précis appartenant à un administrateur.
    public Optional<Member> findById(int adminId, int memberId)
            throws SQLException {

        String sql = """
            SELECT id, admin_id, full_name, email
            FROM members
            WHERE admin_id = ? AND id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, adminId);
            ps.setInt(2, memberId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(new Member(
                            rs.getInt("id"),
                            rs.getInt("admin_id"),
                            rs.getString("full_name"),
                            rs.getString("email")
                    ));
                }
            }
        }

        return Optional.empty();
    }


    public List<Member> findAllByProjectId(int adminId, int projectId)
            throws SQLException {

        String sql = """
            SELECT m.id, m.admin_id, m.full_name, m.email
            FROM members m
            INNER JOIN project_members pm ON m.id = pm.member_id
            INNER JOIN projects p ON pm.project_id = p.id
            WHERE p.id = ?
            AND p.admin_id = ?
            AND m.admin_id = ?
            ORDER BY m.full_name
            """;

        List<Member> members = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, projectId);
            ps.setInt(2, adminId);
            ps.setInt(3, adminId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Member member = new Member(
                            rs.getInt("id"),
                            rs.getInt("admin_id"),
                            rs.getString("full_name"),
                            rs.getString("email")
                    );

                    members.add(member);
                }
            }
        }

        return members;
    }


//Insérer un nouveau membre dans la base de données.

    public int insert(Member member, String passwordHash)
            throws SQLException {

        String sql = """
            INSERT INTO members (admin_id, full_name, email, password_hash)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, member.getAdminId());
            ps.setString(2, member.getFullName());
            ps.setString(3, member.getEmail().trim().toLowerCase(Locale.ROOT));
            ps.setString(4, passwordHash);

            int affectedRows = ps.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Member creation failed.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

            throw new SQLException("Member ID could not be retrieved.");
        }
    }

    //Modifier le nom et l'adresse email d'un membre.
    public boolean update(Member member) throws SQLException {

        String sql = """
            UPDATE members
            SET full_name = ?, email = ?
            WHERE id = ? AND admin_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, member.getFullName());
            ps.setString(2, member.getEmail().trim().toLowerCase(Locale.ROOT));
            ps.setInt(3, member.getId());
            ps.setInt(4, member.getAdminId());

            if (ps.executeUpdate() > 0) {
                return true;
            }

            String checkSql = """
                SELECT 1 FROM members
                WHERE id = ? AND admin_id = ?
                """;

            try (PreparedStatement check = conn.prepareStatement(checkSql)) {

                check.setInt(1, member.getId());
                check.setInt(2, member.getAdminId());

                try (ResultSet rs = check.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

//Supprimer un membre appartenant à un administrateur.
    public boolean delete(int adminId, int memberId)
            throws SQLException {

        String sql = """
            DELETE FROM members
            WHERE id = ? AND admin_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, memberId);
            ps.setInt(2, adminId);

            return ps.executeUpdate() > 0;
        }
    }
}