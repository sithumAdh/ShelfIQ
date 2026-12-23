
package com.shelfiq.ui;

import com.shelfiq.model.User;

import javax.swing.*;
import java.awt.*;

public class MainDashboard extends JFrame {

    private final User user;
    private JPanel contentPanel;

    public MainDashboard(User user) {

        this.user = user;

        setTitle("ShelfIQ - Dashboard");
        setSize(1350, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createContent(), BorderLayout.CENTER);
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(new Color(30, 42, 56));

        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(
            BorderFactory.createEmptyBorder(25, 15, 20, 15)
        );

        JLabel logo = new JLabel("ShelfIQ");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 27));

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(35));

        addMenuButton(sidebar, "Dashboard", null);

        if (user.getRole().equalsIgnoreCase("Store Manager")) {

            addMenuButton(sidebar, "Products",
                new ProductManagementPanel());

            addMenuButton(sidebar, "Sales",
                new SalesManagementPanel());

            addMenuButton(sidebar, "Purchase Orders",
                new PurchaseOrderManagementPanel());

            addMenuButton(sidebar, "Goods Receiving",
                new GoodsReceivingPanel());

            addMenuButton(sidebar, "Suppliers",
                new SupplierManagementPanel());
            
            addMenuButton(sidebar, "Inventory Batches",
                new InventoryBatchManagementPanel());

            addMenuButton(sidebar, "Expiry Management",
                new ExpiryManagementPanel());

            addMenuButton(sidebar, "Reorder Management",
                new ReorderManagementPanel());
            
            addMenuButton(sidebar, "Discount Management",
                new DiscountManagementPanel());
            
            addMenuButton(sidebar, "Automatic Discounts",
                new AutomaticDiscountPanel());
            
            addMenuButton(sidebar, "Reports & Analytics",
                new ReportsPanel());

        } else if (user.getRole().equalsIgnoreCase("Inventory Staff")) {

            addMenuButton(sidebar, "Products",
                new ProductManagementPanel());

            addMenuButton(sidebar, "Goods Receiving",
                new GoodsReceivingPanel());
            
            addMenuButton(sidebar, "Inventory Batches",
                new InventoryBatchManagementPanel());

            addMenuButton(sidebar, "Expiry Management",
                new ExpiryManagementPanel());

            addMenuButton(sidebar, "Reorder Management",
                new ReorderManagementPanel());

addMenuButton(sidebar, "Sales",
    new SalesManagementPanel());

        } else if (user.getRole().equalsIgnoreCase("Supplier")) {

            addMenuButton(sidebar, "Supplier Portal",
                new SupplierPortalPanel(user));
        }

        sidebar.add(Box.createVerticalGlue());

        JButton logoutButton = new JButton("Logout");

        logoutButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 40)
        );

        logoutButton.addActionListener(e -> logout());

        sidebar.add(logoutButton);

        return sidebar;
    }

    private void addMenuButton(
            JPanel sidebar,
            String name,
            JPanel panel) {

        JButton button = new JButton(name);

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );

        button.setBackground(new Color(45, 60, 78));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        button.addActionListener(e -> {

            if (panel == null) {
                showWelcome();
            } else {
                contentPanel.removeAll();
                contentPanel.add(panel, BorderLayout.CENTER);
                contentPanel.revalidate();
                contentPanel.repaint();
            }
        });

        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(8));
    }

    private JPanel createContent() {

        contentPanel = new JPanel(new BorderLayout());

        contentPanel.setBackground(
            new Color(245, 247, 250)
        );

        showWelcome();

        return contentPanel;
    }

    private void showWelcome() {

        contentPanel.removeAll();

        JPanel welcome = new JPanel(new GridBagLayout());
        welcome.setBackground(new Color(245, 247, 250));

        JLabel message = new JLabel(
            "Welcome to ShelfIQ, " + user.getFullName() + "!"
        );

        message.setFont(
            new Font("Segoe UI", Font.BOLD, 26)
        );

        welcome.add(message);

        contentPanel.add(welcome, BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void logout() {

        dispose();

        SwingUtilities.invokeLater(() -> {
            new LoginWindow().setVisible(true);
        });
    }
}
