
package com.shelfiq.ui;

import com.shelfiq.model.User;

import javax.swing.*;

public class LoginWindow extends JFrame {

    public LoginWindow() {

        setTitle("ShelfIQ - Login");
        setSize(550, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        LoginPanel loginPanel = new LoginPanel(this::openDashboard);

        setContentPane(loginPanel);
    }

    private void openDashboard(User user) {

        dispose();

        MainDashboard dashboard = new MainDashboard(user);
        dashboard.setVisible(true);
    }

    public static void main(String[] args) {

        com.formdev.flatlaf.FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {
            new LoginWindow().setVisible(true);
        });
    }
}
