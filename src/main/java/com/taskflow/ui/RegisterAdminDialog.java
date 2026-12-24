/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.taskflow.ui;

import com.taskflow.service.AuthService;
import com.taskflow.exception.ServiceException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

public class RegisterAdminDialog extends JDialog {

    private final AuthService authService = new AuthService();

    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();

    private final JPasswordField passwordField =
            new JPasswordField();

    private final JPasswordField confirmField =
            new JPasswordField();

    private final JButton registerButton =
            new JButton("S'inscrire");

    private final JButton cancelButton =
            new JButton("Annuler");

    public RegisterAdminDialog(JFrame parent) {

        super(parent, "TaskFlow - Inscription", true);

        setSize(420, 490);
        setLocationRelativeTo(parent);
        setResizable(false);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        initComponents();
    }

    private void initComponents() {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBorder(new EmptyBorder(25, 35, 25, 35));
        panel.setBackground(new Color(244, 246, 250));

        JLabel title = new JLabel("Creer un compte");

        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(new Color(37, 99, 235));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(25));

        addField(panel, "Nom complet", nameField);
        addField(panel, "Email", emailField);
        addField(panel, "Mot de passe", passwordField);
        addField(panel, "Confirmer le mot de passe", confirmField);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));

        registerButton.setBackground(new Color(37, 99, 235));
        registerButton.setForeground(Color.WHITE);

        buttons.add(cancelButton);
        buttons.add(registerButton);

        buttons.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );

        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(buttons);

        registerButton.addActionListener(e -> register());
        cancelButton.addActionListener(e -> dispose());

        getRootPane().setDefaultButton(registerButton);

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

    private void register() {

        String fullName = nameField.getText();
        String email = emailField.getText();

        char[] password = passwordField.getPassword();
        char[] confirm = confirmField.getPassword();

        boolean identical = Arrays.equals(password, confirm);

        Arrays.fill(confirm, '\0');

        if (!identical) {

            Arrays.fill(password, '\0');

            JOptionPane.showMessageDialog(
                    this,
                    "Les mots de passe ne correspondent pas",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        registerButton.setEnabled(false);
        cancelButton.setEnabled(false);
        registerButton.setText("Inscription...");

        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        SwingWorker<Integer, Void> worker =
                new SwingWorker<Integer, Void>() {

            @Override
            protected Integer doInBackground()
                    throws ServiceException {

                try {

                    return authService.registerAdmin(
                            fullName, email, password
                    );

                } finally {

                    Arrays.fill(password, '\0');
                }
            }

            @Override
            protected void done() {

                try {

                    get();

                    JOptionPane.showMessageDialog(
                            RegisterAdminDialog.this,
                            "Compte cree avec succes !"
                    );

                    dispose();

                } catch (ExecutionException e) {

                    Throwable cause = e.getCause();

                    String message = cause instanceof ServiceException
                            ? cause.getMessage()
                            : "Une erreur est survenue";

                    JOptionPane.showMessageDialog(
                            RegisterAdminDialog.this,
                            message,
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE
                    );

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                } finally {

                    registerButton.setEnabled(true);
                    cancelButton.setEnabled(true);
                    registerButton.setText("S'inscrire");

                    passwordField.setText("");
                    confirmField.setText("");

                    setDefaultCloseOperation(
                            JDialog.DISPOSE_ON_CLOSE
                    );
                }
            }
        };

        worker.execute();
    }
}
