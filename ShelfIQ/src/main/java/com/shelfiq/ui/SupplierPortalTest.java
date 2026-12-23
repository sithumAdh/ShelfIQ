
package com.shelfiq.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.shelfiq.model.User;

import javax.swing.*;

public class SupplierPortalTest {

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            User supplier = new User(
                4,
                "FreshMart Suppliers",
                "freshmart@supplier.com",
                "0764567890",
                "Supplier"
            );

            JFrame frame = new JFrame(
                "ShelfIQ - Supplier Portal"
            );

            frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
            );

            frame.setSize(1200, 750);
            frame.setLocationRelativeTo(null);

            frame.setContentPane(
                new SupplierPortalPanel(supplier)
            );

            frame.setVisible(true);
        });
    }
}