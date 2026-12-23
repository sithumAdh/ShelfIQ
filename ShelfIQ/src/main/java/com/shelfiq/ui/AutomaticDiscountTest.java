
package com.shelfiq.ui;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.SwingUtilities;

public class AutomaticDiscountTest {

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            javax.swing.JFrame frame = new javax.swing.JFrame(
                "ShelfIQ - Automatic Discounts"
            );

            frame.setDefaultCloseOperation(
                javax.swing.JFrame.EXIT_ON_CLOSE
            );

            frame.setSize(1350, 750);
            frame.setLocationRelativeTo(null);

            frame.setContentPane(
                new AutomaticDiscountPanel()
            );

            frame.setVisible(true);
        });
    }
}
