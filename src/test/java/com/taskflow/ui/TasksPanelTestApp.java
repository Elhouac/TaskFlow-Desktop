package com.taskflow.ui;

import com.taskflow.model.Role;
import com.taskflow.model.Session;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/**
 * Lanceur de test autonome pour vérifier l'interface graphique {@link TasksPanel}
 * en mode ADMIN ou MEMBER avec une session simulée.
 */
public class TasksPanelTestApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Conserver le Look & Feel par défaut si le thème système échoue.
            }

            JFrame frame = new JFrame("TaskFlow — Test TasksPanel");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(980, 620);
            frame.setLocationRelativeTo(null);
            frame.setLayout(new BorderLayout());

            JPanel container = new JPanel(new BorderLayout());
            JPanel sessionBar = createSessionBar(frame, container);

            frame.add(sessionBar, BorderLayout.NORTH);
            frame.add(container, BorderLayout.CENTER);

            Session defaultSession = new Session(1, 1, Role.ADMIN, "Badr Sabir");
            container.add(new TasksPanel(defaultSession), BorderLayout.CENTER);

            frame.setVisible(true);
        });
    }

    private static JPanel createSessionBar(JFrame frame, JPanel container) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setBorder(BorderFactory.createTitledBorder("Session de test"));

        JComboBox<Role> roleCombo = new JComboBox<>(Role.values());
        JTextField userIdField = new JTextField("1", 4);
        JTextField adminIdField = new JTextField("1", 4);
        JTextField nameField = new JTextField("Badr Sabir", 12);
        JButton applyButton = new JButton("Charger la session");

        applyButton.addActionListener(e -> {
            try {
                Role role = (Role) roleCombo.getSelectedItem();
                int userId = Integer.parseInt(userIdField.getText().trim());
                int adminId = Integer.parseInt(adminIdField.getText().trim());
                String fullName = nameField.getText().trim();

                if (userId <= 0 || adminId <= 0 || fullName.isEmpty()) {
                    JOptionPane.showMessageDialog(
                            frame,
                            "userId et adminId doivent être > 0 et le nom ne doit pas être vide.",
                            "Session invalide",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }
                if (role == Role.ADMIN && userId != adminId) {
                    userId = adminId;
                    userIdField.setText(String.valueOf(adminId));
                }

                Session session = new Session(userId, adminId, role, fullName);
                container.removeAll();
                container.add(new TasksPanel(session), BorderLayout.CENTER);
                container.revalidate();
                container.repaint();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                        frame,
                        "userId et adminId doivent être des entiers valides.",
                        "Session invalide",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });

        bar.add(new JLabel("Rôle :"));
        bar.add(roleCombo);
        bar.add(new JLabel("userId :"));
        bar.add(userIdField);
        bar.add(new JLabel("adminId :"));
        bar.add(adminIdField);
        bar.add(new JLabel("Nom :"));
        bar.add(nameField);
        bar.add(applyButton);

        return bar;
    }
}
