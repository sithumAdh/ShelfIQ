
package com.shelfiq.ui;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;

public class ReportsTest {

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame(
                "ShelfIQ - Reports & Analytics"
            );

            frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
            );

            frame.setSize(1250, 750);
            frame.setLocationRelativeTo(null);

            frame.setContentPane(new ReportsPanel());

            frame.setVisible(true);
        });
    }
}
