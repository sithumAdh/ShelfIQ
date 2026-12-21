
package com.shelfiq.ui;

import com.formdev.flatlaf.FlatLightLaf;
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

            frame.setContentPane(
                new PurchaseOrderManagementPanel()
            );

            frame.setVisible(true);
        });
    }
}
