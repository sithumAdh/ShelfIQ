
package com.shelfiq.ui;

import com.shelfiq.dao.UserDAO;
import com.shelfiq.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.function.Consumer;

public class LoginPanel extends JPanel {

    private final UserDAO userDAO = new UserDAO();

    private JTextField emailField;
    private JPasswordField passwordField;

    private final Consumer<User> onLoginSuccess;

    public LoginPanel(Consumer<User> onLoginSuccess) {

        this.onLoginSuccess = onLoginSuccess;

        setLayout(new GridBagLayout());
        setBackground(new Color(245, 247, 250));

        add(createLoginForm());
    }

    private JPanel createLoginForm() {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setPreferredSize(new Dimension(400, 420));
        panel.setBackground(Color.WHITE);
        panel.setBorder(
            BorderFactory.createEmptyBorder(35, 40, 35, 40)
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1;

        JLabel title = new JLabel("ShelfIQ");
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitle = new JLabel("Inventory Management System");
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        subtitle.setForeground(Color.GRAY);

        emailField = new JTextField();
        emailField.setPreferredSize(new Dimension(300, 38));

        passwordField = new JPasswordField();
        passwordField.setPreferredSize(new Dimension(300, 38));

        JButton loginButton = new JButton("LOGIN");
        loginButton.setBackground(new Color(20, 160, 145));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));

        loginButton.addActionListener(e -> login());

        gbc.gridy = 0;
        panel.add(title, gbc);

        gbc.gridy = 1;
        panel.add(subtitle, gbc);

        gbc.gridy = 2;
        panel.add(new JLabel("Email Address"), gbc);

        gbc.gridy = 3;
        panel.add(emailField, gbc);

        gbc.gridy = 4;
        panel.add(new JLabel("Password"), gbc);

        gbc.gridy = 5;
        panel.add(passwordField, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(25, 0, 10, 0);
        panel.add(loginButton, gbc);

        return panel;
    }

    private void login() {

        String email = emailField.getText().trim();
        String password = new String(
            passwordField.getPassword()
        );

        if (email.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter your email and password.",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            User user = userDAO.authenticate(email, password);

            if (user == null) {

                JOptionPane.showMessageDialog(
                    this,
                    "Invalid email or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
                );

                passwordField.setText("");
                return;
            }

            if (onLoginSuccess != null) {
                onLoginSuccess.accept(user);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to connect to the database.\n"
                + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
