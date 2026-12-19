/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.taskflow.dao;

import com.taskflow.config.DatabaseConnection;
import com.taskflow.model.Admin;
import com.taskflow.model.AccountCredentials;
import java.sql.*;
import java.util.Optional;
import java.util.Locale;

public class AdminDAO {

    public Optional<AccountCredentials> findCredentialsByEmail(
            String email) throws SQLException {

        String sql = "SELECT id, full_name, password_hash "
                   + "FROM admins WHERE email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim().toLowerCase(Locale.ROOT));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    int id = rs.getInt("id");

                    AccountCredentials credentials =
                            new AccountCredentials(
                                    id,
                                    id,
                                    rs.getString("full_name"),
                                    rs.getString("password_hash")
                            );

                    return Optional.of(credentials);
                }

                return Optional.empty();
            }
        }
    }

    public int insert(Admin admin, String passwordHash)
            throws SQLException {

        String sql = "INSERT INTO admins "
                   + "(full_name, email, password_hash) "
                   + "VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, admin.getFullName());
            ps.setString(2, admin.getEmail().trim()
                    .toLowerCase(Locale.ROOT));
            ps.setString(3, passwordHash);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new SQLException("Insertion impossible");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    int id = rs.getInt(1);

                    if (id > 0) {
                        return id;
                    }
                }

                throw new SQLException("Identifiant non genere");
            }
        }
    }
}
