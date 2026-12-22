package com.taskflow.service;

import com.taskflow.dao.MemberDAO;
import com.taskflow.dao.ProjectDAO;
import com.taskflow.exception.ServiceException;
import com.taskflow.model.Member;
import com.taskflow.model.Project;
import com.taskflow.model.Role;
import com.taskflow.model.Session;
import com.taskflow.model.TaskStatus;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Business logic and role-based access control for Projects.
 */
public class ProjectService {

    private final ProjectDAO projectDAO = new ProjectDAO();
    private final MemberDAO memberDAO = new MemberDAO();

    private void requireSession(Session session) throws ServiceException {
        if (session == null || session.getRole() == null || session.getAdminId() <= 0) {
            throw new ServiceException("Session invalide.");
        }
    }

    private void requireAdmin(Session session) throws ServiceException {
        requireSession(session);
        if (session.getRole() != Role.ADMIN || session.getUserId() != session.getAdminId()) {
            throw new ServiceException("Accès refusé. Action réservée aux administrateurs.");
        }
    }

    private String validateProjectName(String name) throws ServiceException {
        if (name == null || name.trim().isEmpty()) {
            throw new ServiceException("Le nom du projet est obligatoire.");
        }
        String trimmed = name.trim();
        if (trimmed.length() > 100) {
            throw new ServiceException("Le nom du projet ne doit pas dépasser 100 caractères.");
        }
        return trimmed;
    }

    public List<Project> listProjects(Session session) throws ServiceException {
        requireSession(session);
        try {
            if (session.getRole() == Role.ADMIN) {
                return projectDAO.findAllByAdminId(session.getAdminId());
            }
            return projectDAO.findByMemberId(session.getUserId());
        } catch (SQLException e) {
            throw new ServiceException("Impossible de charger les projets.", e);
        }
    }

    public int createProject(Session session, String name, String description) throws ServiceException {
        requireAdmin(session);
        String validName = validateProjectName(name);
        String validDesc = description == null ? "" : description.trim();
        try {
            return projectDAO.create(session.getAdminId(), validName, validDesc);
        } catch (SQLException e) {
            throw new ServiceException("Impossible de créer le projet : " + e.getMessage(), e);
        }
    }

    public void updateProject(Session session, int projectId, String name, String description) throws ServiceException {
        requireAdmin(session);
        String validName = validateProjectName(name);
        String validDesc = description == null ? "" : description.trim();
        try {
            boolean updated = projectDAO.update(session.getAdminId(), projectId, validName, validDesc);
            if (!updated) {
                throw new ServiceException("Projet introuvable ou accès non autorisé.");
            }
        } catch (SQLException e) {
            throw new ServiceException("Impossible de modifier le projet.", e);
        }
    }

    public void deleteProject(Session session, int projectId) throws ServiceException {
        requireAdmin(session);
        try {
            boolean deleted = projectDAO.delete(session.getAdminId(), projectId);
            if (!deleted) {
                throw new ServiceException("Projet introuvable ou déjà supprimé.");
            }
        } catch (SQLException e) {
            throw new ServiceException("Impossible de supprimer le projet.", e);
        }
    }

    // --- Members Management ---

    public List<Member> listProjectMembers(Session session, int projectId) throws ServiceException {
        requireSession(session);
        try {
            return projectDAO.findMembersByProjectId(projectId);
        } catch (SQLException e) {
            throw new ServiceException("Impossible de charger les membres du projet.", e);
        }
    }

    public List<Member> listAvailableMembers(Session session) throws ServiceException {
        requireAdmin(session);
        try {
            return memberDAO.findAllByAdminId(session.getAdminId());
        } catch (SQLException e) {
            throw new ServiceException("Impossible de charger la liste des membres.", e);
        }
    }

    public void addMemberToProject(Session session, int projectId, int memberId) throws ServiceException {
        requireAdmin(session);
        try {
            if (projectDAO.isMemberAssigned(projectId, memberId)) {
                throw new ServiceException("Ce membre est déjà affecté à ce projet.");
            }
            projectDAO.addMemberToProject(projectId, memberId);
        } catch (SQLException e) {
            throw new ServiceException("Impossible d'ajouter le membre au projet.", e);
        }
    }

    public void removeMemberFromProject(Session session, int projectId, int memberId) throws ServiceException {
        requireAdmin(session);
        try {
            boolean removed = projectDAO.removeMemberFromProject(projectId, memberId);
            if (!removed) {
                throw new ServiceException("Ce membre n'est pas affecté à ce projet.");
            }
        } catch (SQLException e) {
            throw new ServiceException("Impossible de retirer le membre du projet.", e);
        }
    }

    // --- Progress & Dashboard Stats ---

    public int getProjectProgress(Session session, int projectId) throws ServiceException {
        requireSession(session);
        try {
            return projectDAO.getProjectProgress(projectId);
        } catch (SQLException e) {
            throw new ServiceException("Impossible de calculer la progression du projet.", e);
        }
    }

    public Map<TaskStatus, Integer> getTaskDistribution(Session session) throws ServiceException {
        requireAdmin(session);
        try {
            return projectDAO.getTaskDistributionByAdmin(session.getAdminId());
        } catch (SQLException e) {
            throw new ServiceException("Impossible de charger la répartition des tâches.", e);
        }
    }
}
