/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.taskflow.ui;

import com.taskflow.model.Role;
import com.taskflow.model.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {

    private final Session session;

    private final CardLayout cardLayout = new CardLayout();

    private final JPanel contentPanel =
            new JPanel(cardLayout);

    private final Color sidebarColor =
            new Color(24, 34, 53);

    public MainFrame(Session session) {

        this.session = session;

        setTitle("TaskFlow - " + session.getRole());
        setSize(1100, 700);
        setMinimumSize(new Dimension(850, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {

        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(
                new Color(244, 246, 250)
        );

        if (session.getRole() == Role.ADMIN) {

            contentPanel.add(
                    createPage("Dashboard"),
                    "dashboard"
            );

            contentPanel.add(
                    createPage("Membres"),
                    "members"
            );
        }

        contentPanel.add(
                createPage("Projets"),
                "projects"
        );

        contentPanel.add(
                createPage("Taches"),
                "tasks"
        );

        add(contentPanel, BorderLayout.CENTER);

        if (session.getRole() == Role.ADMIN) {
            cardLayout.show(contentPanel, "dashboard");
        } else {
            cardLayout.show(contentPanel, "projects");
        }
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();

        sidebar.setLayout(
                new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(sidebarColor);
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel logo = new JLabel("TaskFlow");

        logo.setFont(new Font("SansSerif", Font.BOLD, 28));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(35));

        if (session.getRole() == Role.ADMIN) {

            sidebar.add(
                    createMenuButton("Dashboard", "dashboard")
            );
        }

        sidebar.add(
                createMenuButton("Projets", "projects")
        );

        if (session.getRole() == Role.ADMIN) {

            sidebar.add(
                    createMenuButton("Membres", "members")
            );
        }

        sidebar.add(
                createMenuButton("Taches", "tasks")
        );

        sidebar.add(Box.createVerticalGlue());

        JLabel userLabel =
                new JLabel(session.getFullName());

        userLabel.setForeground(Color.WHITE);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel roleLabel =
                new JLabel(session.getRole().toString());

        roleLabel.setForeground(Color.LIGHT_GRAY);
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(userLabel);
        sidebar.add(roleLabel);
        sidebar.add(Box.createVerticalStrut(15));

        JButton logoutButton = new JButton("Deconnexion");

        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        logoutButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 40)
        );

        logoutButton.addActionListener(e -> logout());

        sidebar.add(logoutButton);

        return sidebar;
    }

    private JButton createMenuButton(String text,
                                     String page) {

        JButton button = new JButton(text);

        button.setForeground(Color.WHITE);
        button.setBackground(sidebarColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45)
        );

        button.addActionListener(e ->
                cardLayout.show(contentPanel, page)
        );

        return button;
    }

    private JPanel createPage(String title) {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(new Color(244, 246, 250));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel heading = new JLabel(title);

        heading.setFont(
                new Font("SansSerif", Font.BOLD, 28)
        );

        JLabel message = new JLabel(
                "Bienvenue, " + session.getFullName()
                + " - Module en cours de developpement"
        );

        panel.add(heading, BorderLayout.NORTH);
        panel.add(message, BorderLayout.CENTER);

        return panel;
    }

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Voulez-vous vous deconnecter ?",
                "Deconnexion",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            dispose();

            new LoginFrame().setVisible(true);
        }
    }
}
