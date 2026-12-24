package com.taskflow.ui;

import com.taskflow.model.Role;
import com.taskflow.model.Session;

import javax.swing.*;
import java.awt.*;

/**
 * Lanceur temporaire pour prévisualiser ProjectsPanel et DashboardPanel dans NetBeans.
 * Clic droit sur ce fichier -> Run File (Shift + F6).
 */
public class TestUI {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Changez Role.ADMIN par Role.MEMBER pour tester la vue membre
            Session session = new Session(1, 1, Role.ADMIN, "Anas Jbara");

            JFrame frame = new JFrame("TaskFlow - Aperçu UI (Tracky)");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1240, 780);
            frame.setMinimumSize(new Dimension(980, 640));
            frame.setLocationRelativeTo(null);

            CardLayout cardLayout = new CardLayout();
            JPanel container = new JPanel(cardLayout);

            ProjectsPanel projectsPanel = new ProjectsPanel(session);
            DashboardPanel dashboardPanel = new DashboardPanel(session);

            projectsPanel.setNavigationListener(item -> {
                if ("Dashboard".equals(item)) {
                    dashboardPanel.refreshData();
                    cardLayout.show(container, "DASHBOARD");
                } else if ("Déconnexion".equals(item)) {
                    frame.dispose();
                }
            });

            dashboardPanel.setNavigationListener(item -> {
                if ("Projets".equals(item)) {
                    projectsPanel.refreshData();
                    cardLayout.show(container, "PROJECTS");
                } else if ("Déconnexion".equals(item)) {
                    frame.dispose();
                }
            });

            container.add(projectsPanel, "PROJECTS");
            container.add(dashboardPanel, "DASHBOARD");

            frame.setContentPane(container);
            frame.setVisible(true);
        });
    }
}
