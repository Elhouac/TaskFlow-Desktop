/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.taskflow.ui;

import com.taskflow.model.Role;
import com.taskflow.model.Session;
import com.taskflow.service.AuthService;
import com.taskflow.exception.ServiceException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

public class LoginFrame extends JFrame {

    private final AuthService authService = new AuthService();

    private final JTextField emailField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JComboBox<Role> roleBox =
            new JComboBox<>(Role.values());

    private final JButton loginButton =
            new JButton("Se connecter");

    private final JButton registerButton =
            new JButton("Creer un compte");

    public LoginFrame() {

        setTitle("TaskFlow - Connexion");
        setSize(420, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
    }

    private void initComponents() {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(25, 35, 25, 35));
        panel.setBackground(new Color(244, 246, 250));

        JLabel title = new JLabel("TaskFlow");
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(new Color(37, 99, 235));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Gestion de projets et de taches");
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(8));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(25));

        addField(panel, "Type de compte", roleBox);
        addField(panel, "Email", emailField);
        addField(panel, "Mot de passe", passwordField);

        loginButton.setBackground(new Color(37, 99, 235));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginButton.setMaximumSize(new Dimension(350, 38));
        registerButton.setMaximumSize(new Dimension(350, 38));

        panel.add(loginButton);
        panel.add(Box.createVerticalStrut(10));
        panel.add(registerButton);

        loginButton.addActionListener(e -> login());

        registerButton.addActionListener(e ->
                JOptionPane.showMessageDialog(
                        this,
                        "Inscription bientot disponible"
                )
        );

        getRootPane().setDefaultButton(loginButton);

        setContentPane(panel);
    }

    private void addField(JPanel panel, String text,
                          JComponent field) {

        JLabel label = new JLabel(text);

        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 35)
        );

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(15));
    }

    private void login() {

        String email = emailField.getText();
        char[] password = passwordField.getPassword();
        Role role = (Role) roleBox.getSelectedItem();

        loginButton.setEnabled(false);
        loginButton.setText("Connexion...");

        SwingWorker<Session, Void> worker =
                new SwingWorker<Session, Void>() {

            @Override
            protected Session doInBackground()
                    throws ServiceException {

                try {
                    return authService.login(
                            role, email, password
                    );
                } finally {
                    Arrays.fill(password, '\0');
                }
            }

            @Override
            protected void done() {

                try {

                    Session session = get();

                    JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            "Bienvenue " + session.getFullName()
                            + "\nRole : " + session.getRole()
                    );

                } catch (ExecutionException e) {

                    Throwable cause = e.getCause();

                    String message = cause instanceof ServiceException
                            ? cause.getMessage()
                            : "Une erreur est survenue";

                    JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            message,
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE
                    );

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                } finally {

                    loginButton.setEnabled(true);
                    loginButton.setText("Se connecter");
                    passwordField.setText("");
                }
            }
        };

        worker.execute();
    }
}
