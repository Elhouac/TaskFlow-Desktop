/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.taskflow.service;

import com.taskflow.dao.AdminDAO;
import com.taskflow.exception.ServiceException;
import com.taskflow.model.Admin;
import com.taskflow.model.AccountCredentials;
import com.taskflow.model.Role;
import com.taskflow.model.Session;
import com.taskflow.util.PasswordUtil;

import java.sql.SQLException;
import java.util.Optional;
import java.util.Locale;

public class AuthService {

    private final AdminDAO adminDAO = new AdminDAO();

    public int registerAdmin(String fullName, String email,
                             char[] password)
            throws ServiceException {

        if (fullName == null || fullName.trim().isEmpty()
                || fullName.trim().length() > 100) {

            throw new ServiceException("Nom complet invalide");
        }

        email = normalizeEmail(email);

        if (password == null || password.length < 8) {
            throw new ServiceException(
                    "Le mot de passe doit contenir au moins 8 caracteres"
            );
        }

        try {

            if (adminDAO.findCredentialsByEmail(email).isPresent()) {
                throw new ServiceException("Cet email existe deja");
            }

            Admin admin = new Admin(0, fullName.trim(), email);

            String passwordHash = PasswordUtil.hash(password);

            return adminDAO.insert(admin, passwordHash);

        } catch (SQLException e) {

            throw new ServiceException(
                    "Impossible de creer le compte", e
            );
        }
    }

    public Session login(Role role, String email,
                         char[] password)
            throws ServiceException {

        email = normalizeEmail(email);

        if (role == null || password == null
                || password.length == 0) {

            throw new ServiceException(
                    "Veuillez remplir tous les champs"
            );
        }

        try {

            Optional<AccountCredentials> result;

            if (role == Role.ADMIN) {

                result = adminDAO.findCredentialsByEmail(email);

            } else {

                throw new ServiceException(
                        "Connexion membre pas encore disponible"
                );
            }

            if (result.isEmpty()) {
                throw new ServiceException(
                        "Email ou mot de passe incorrect"
                );
            }

            AccountCredentials account = result.get();

            if (!PasswordUtil.verify(
                    password, account.getPasswordHash())) {

                throw new ServiceException(
                        "Email ou mot de passe incorrect"
                );
            }

            return new Session(
                    account.getUserId(),
                    account.getAdminId(),
                    role,
                    account.getFullName()
            );

        } catch (SQLException e) {

            throw new ServiceException(
                    "Erreur lors de la connexion", e
            );
        }
    }

    private String normalizeEmail(String email)
            throws ServiceException {

        if (email == null) {
            throw new ServiceException("Email obligatoire");
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        if (email.length() > 150
                || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new ServiceException("Email invalide");
        }

        return email;
    }
}
