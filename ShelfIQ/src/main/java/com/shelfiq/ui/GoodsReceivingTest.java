
package com.shelfiq.ui;

import com.formdev.flatlaf.FlatLightLaf;
import com.shelfiq.model.User;
import javax.swing.SwingUtilities;

public class GoodsReceivingTest {

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            javax.swing.JFrame frame = new javax.swing.JFrame(
                "ShelfIQ - Goods Receiving"
            );

            frame.setDefaultCloseOperation(
                javax.swing.JFrame.EXIT_ON_CLOSE
            );

            frame.setSize(1250, 750);
            frame.setLocationRelativeTo(null);

            User user = new User(
                2,
                "Nimal Fernando",
                "nimal@shelfiq.com",
                "0712345678",
                "Inventory Staff"
            );

            frame.setContentPane(
                new GoodsReceivingPanel(user)
            );

            frame.setVisible(true);
        });
    }
}
