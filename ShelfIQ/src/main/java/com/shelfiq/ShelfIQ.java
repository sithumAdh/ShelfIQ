package com.shelfiq;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ShelfIQ extends JFrame {

    private final Color NAVY = new Color(24, 35, 52);
    private final Color BACKGROUND = new Color(245, 247, 250);
    private final Color TEAL = new Color(20, 160, 145);
    private final Color TEXT = new Color(45, 55, 72);
    private final Color MUTED = new Color(125, 135, 150);

    public ShelfIQ() {

        setTitle("ShelfIQ - Inventory Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1350, 850);
        setMinimumSize(new Dimension(1050, 700));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createDashboard(), BorderLayout.CENTER);
    }

    // SIDEBAR

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBorder(new EmptyBorder(25, 18, 20, 18));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("ShelfIQ");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 27));
        logo.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("SMART INVENTORY SYSTEM");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        subtitle.setForeground(new Color(160, 175, 195));

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);

        sidebar.add(Box.createVerticalStrut(45));

        addSection(sidebar, "MAIN MENU");

        addMenuItem(sidebar, "Dashboard", true);
        addMenuItem(sidebar, "Products", false);
        addMenuItem(sidebar, "Categories", false);
        addMenuItem(sidebar, "Inventory Batches", false);

        sidebar.add(Box.createVerticalStrut(25));

        addSection(sidebar, "INVENTORY OPERATIONS");

        addMenuItem(sidebar, "Expiry Management", false);
        addMenuItem(sidebar, "Reorder Management", false);
        addMenuItem(sidebar, "Purchase Orders", false);
        addMenuItem(sidebar, "Sales", false);

        sidebar.add(Box.createVerticalStrut(25));

        addSection(sidebar, "SYSTEM");

        addMenuItem(sidebar, "User Management", false);
        addMenuItem(sidebar, "Settings", false);

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("ShelfIQ v1.0");
        footer.setForeground(new Color(145, 155, 175));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        sidebar.add(footer);

        return sidebar;
    }

    private void addSection(JPanel panel, String title) {

        JLabel label = new JLabel(title);
        label.setForeground(new Color(130, 150, 175));
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setBorder(new EmptyBorder(0, 10, 12, 0));

        panel.add(label);
    }

    private void addMenuItem(JPanel panel, String name, boolean active) {

        JLabel item = new JLabel("   " + name);

        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        item.setForeground(active ? Color.WHITE :
                new Color(190, 200, 215));

        item.setOpaque(true);

        item.setBackground(active ? TEAL : NAVY);

        item.setBorder(new EmptyBorder(12, 8, 12, 8));

        item.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(item);
        panel.add(Box.createVerticalStrut(5));
    }

    // MAIN DASHBOARD

    private JPanel createDashboard() {

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BACKGROUND);

        JPanel content = new JPanel();
        content.setBackground(BACKGROUND);
        content.setBorder(new EmptyBorder(25, 30, 25, 30));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(createHeader());
        content.add(Box.createVerticalStrut(28));

        JLabel overview = new JLabel("Overview");
        overview.setFont(new Font("Segoe UI", Font.BOLD, 21));
        overview.setForeground(TEXT);

        content.add(overview);

        JLabel description = new JLabel(
                "Monitor your inventory performance at a glance."
        );

        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setForeground(MUTED);

        content.add(Box.createVerticalStrut(5));
        content.add(description);
        content.add(Box.createVerticalStrut(20));

        // KPI CARDS

        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 0));
        cards.setBackground(BACKGROUND);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 125));

        cards.add(createCard("TOTAL PRODUCTS", "—", "Product records"));
        cards.add(createCard("AVAILABLE STOCK", "—", "Units in inventory"));
        cards.add(createCard("LOW STOCK ALERTS", "—", "Reorder required"));
        cards.add(createCard("EXPIRING SOON", "—", "Upcoming expiries"));

        content.add(cards);
        content.add(Box.createVerticalStrut(25));

        // LOWER DASHBOARD PANELS

        JPanel lower = new JPanel(new GridLayout(1, 2, 18, 0));
        lower.setBackground(BACKGROUND);
        lower.setPreferredSize(new Dimension(1000, 360));
        lower.setMaximumSize(new Dimension(Integer.MAX_VALUE, 360));

        lower.add(createStockPanel());
        lower.add(createExpiryPanel());

        content.add(lower);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        main.add(scroll, BorderLayout.CENTER);

        return main;
    }

    // TOP HEADER

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));

        JLabel welcome = new JLabel("Welcome to ShelfIQ");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcome.setForeground(TEXT);

        JLabel role = new JLabel("STORE MANAGER");
        role.setFont(new Font("Segoe UI", Font.BOLD, 11));
        role.setForeground(TEAL);

        JPanel user = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        user.setBackground(BACKGROUND);
        user.add(role);

        header.add(welcome, BorderLayout.WEST);
        header.add(user, BorderLayout.EAST);

        return header;
    }

    // DASHBOARD CARDS

    private JPanel createCard(String title, String value, String note) {

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(230, 233, 238)
                ),
                new EmptyBorder(17, 15, 17, 15)
        ));

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 10));
        heading.setForeground(MUTED);

        JLabel number = new JLabel(value);
        number.setFont(new Font("Segoe UI", Font.BOLD, 27));
        number.setForeground(TEXT);

        JLabel info = new JLabel(note);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        info.setForeground(MUTED);

        card.add(heading);
        card.add(Box.createVerticalStrut(10));
        card.add(number);
        card.add(Box.createVerticalStrut(5));
        card.add(info);

        return card;
    }

    // STOCK TABLE

    private JPanel createStockPanel() {

        JPanel panel = createWhitePanel();

        panel.setLayout(new BorderLayout(0, 15));

        JLabel title = new JLabel("Low Stock Products");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(TEXT);

        String[] columns = {
            "Product", "Current Stock", "Reorder Point"
        };

        Object[][] data = {
            {"Fresh Milk 1L", "75", "89"},
            {"White Bread", "100", "74"},
            {"Coca Cola 500ml", "80", "93"},
            {"Red Apple 1kg", "60", "71"}
        };

        JTable table = createTable(columns, data);

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    // EXPIRY PANEL

    private JPanel createExpiryPanel() {

        JPanel panel = createWhitePanel();

        panel.setLayout(new BorderLayout(0, 15));

        JLabel title = new JLabel("Expiry Monitoring");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(TEXT);

        JPanel list = new JPanel();
        list.setBackground(Color.WHITE);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        addExpiryItem(list, "Fresh Milk 1L", "Batch B001", "3 days left");
        addExpiryItem(list, "White Bread", "Batch B003", "2 days left");
        addExpiryItem(list, "Red Apple 1kg", "Batch B005", "1 day left");

        panel.add(title, BorderLayout.NORTH);
        panel.add(list, BorderLayout.CENTER);

        return panel;
    }

    private void addExpiryItem(
            JPanel panel,
            String product,
            String batch,
            String expiry
    ) {

        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(Color.WHITE);
        item.setBorder(new EmptyBorder(12, 5, 12, 5));

        JPanel details = new JPanel();
        details.setBackground(Color.WHITE);
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(product);
        name.setFont(new Font("Segoe UI", Font.BOLD, 13));
        name.setForeground(TEXT);

        JLabel batchLabel = new JLabel(batch);
        batchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        batchLabel.setForeground(MUTED);

        JLabel days = new JLabel(expiry);
        days.setFont(new Font("Segoe UI", Font.BOLD, 11));
        days.setForeground(new Color(220, 130, 45));

        details.add(name);
        details.add(Box.createVerticalStrut(4));
        details.add(batchLabel);

        item.add(details, BorderLayout.CENTER);
        item.add(days, BorderLayout.EAST);

        panel.add(item);
        panel.add(new JSeparator());
    }

    // TABLE STYLING

    private JTable createTable(String[] columns, Object[][] data) {

        DefaultTableModel model = new DefaultTableModel(data, columns) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);

        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setForeground(TEXT);
        table.setGridColor(new Color(235, 238, 242));
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(220, 242, 238));

        table.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 11)
        );

        table.getTableHeader().setBackground(
                new Color(245, 247, 250)
        );

        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setPreferredSize(
                new Dimension(0, 38)
        );

        return table;
    }

    // WHITE PANEL

    private JPanel createWhitePanel() {

        JPanel panel = new JPanel();

        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(230, 233, 238)
                ),
                new EmptyBorder(20, 18, 20, 18)
        ));

        return panel;
    }

    // APPLICATION STARTING POINT

    public static void main(String[] args) {

        FlatLightLaf.setup();

        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 10);

        SwingUtilities.invokeLater(() -> {

            ShelfIQ app = new ShelfIQ();

            app.setVisible(true);

        });
    }
}
