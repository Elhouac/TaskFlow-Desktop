/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/*package com.taskflow;

import com.taskflow.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;*/

/**
 *
 * @author ORIGINAL
 
 public class Main {
    
    public static void main(String[] args) {

        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("Connexion reussie !");
        } catch (SQLException e) {
            System.out.println("Erreur de connexion");
            System.out.println(e.getMessage());
        }
    }
    
} */



package com.taskflow;

import com.taskflow.ui.LoginFrame;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            LoginFrame frame = new LoginFrame();
            frame.setVisible(true);

        });
    }
}
