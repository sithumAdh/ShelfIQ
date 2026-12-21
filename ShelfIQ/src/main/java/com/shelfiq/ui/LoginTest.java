
package com.shelfiq.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.shelfiq.model.User;

import javax.swing.*;

public class LoginTest {

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("ShelfIQ - Login");

            frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
            );

            LoginPanel loginPanel = new LoginPanel(user -> {

                JOptionPane.showMessageDialog(
                    frame,
                    "Welcome, " + user.getFullName()
                    + "\nRole: " + user.getRole()
                );

            });

            frame.setContentPane(loginPanel);
            frame.setSize(550, 550);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
