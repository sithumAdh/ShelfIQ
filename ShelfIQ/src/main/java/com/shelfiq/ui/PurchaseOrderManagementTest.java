
package com.shelfiq.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.shelfiq.model.User;
import javax.swing.SwingUtilities;

public class PurchaseOrderManagementTest {

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            javax.swing.JFrame frame = new javax.swing.JFrame(
                "ShelfIQ - Purchase Order Management"
            );

            frame.setDefaultCloseOperation(
                javax.swing.JFrame.EXIT_ON_CLOSE
            );

            frame.setSize(1300, 750);
            frame.setLocationRelativeTo(null);

            User manager = new User(
                1,
                "Kasun Perera",
                "kasun@shelfiq.com",
                "0771234567",
                "Store Manager"
            );

            frame.setContentPane(
                new PurchaseOrderManagementPanel(manager)
            );

            frame.setVisible(true);
        });
    }
}
