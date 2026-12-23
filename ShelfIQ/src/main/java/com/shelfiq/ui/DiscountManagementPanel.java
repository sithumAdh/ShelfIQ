
package com.shelfiq.ui;

import com.shelfiq.dao.DiscountRuleDAO;
import com.shelfiq.model.DiscountRule;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class DiscountManagementPanel extends JPanel {

    private final DiscountRuleDAO ruleDAO = new DiscountRuleDAO();

    private JTable ruleTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public DiscountManagementPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        loadRules();
    }

    // HEADER
    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Discount Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JButton addButton = new JButton("+ Add Discount Rule");
        addButton.setBackground(new Color(20, 160, 145));
        addButton.setForeground(Color.WHITE);

        addButton.addActionListener(e -> showRuleForm(null));

        panel.add(title, BorderLayout.WEST);
        panel.add(addButton, BorderLayout.EAST);

        return panel;
    }

    // TABLE PANEL
    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(250, 35));

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchRules());

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadRules());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setOpaque(false);

        toolbar.add(searchField);
        toolbar.add(searchButton);
        toolbar.add(refreshButton);

        String[] columns = {
            "Rule ID",
            "Category ID",
            "Days Before Expiry",
            "Discount Percentage"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ruleTable = new JTable(tableModel);
        ruleTable.setRowHeight(35);
        ruleTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(ruleTable);

        JButton editButton = new JButton("Edit Selected");
        editButton.addActionListener(e -> editSelectedRule());

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelectedRule());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);

        actions.add(editButton);
        actions.add(deleteButton);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    // LOAD RULES
    private void loadRules() {

        try {
            displayRules(ruleDAO.getAllRules());
        } catch (SQLException e) {
            showError(e);
        }
    }

    // SEARCH RULES
    private void searchRules() {

        try {
            displayRules(
                ruleDAO.searchRules(searchField.getText().trim())
            );
        } catch (SQLException e) {
            showError(e);
        }
    }

    // DISPLAY RULES
    private void displayRules(List<DiscountRule> rules) {

        tableModel.setRowCount(0);

        for (DiscountRule rule : rules) {

            tableModel.addRow(new Object[] {
                rule.getRuleId(),
                rule.getCategoryId(),
                rule.getDaysBeforeExpiry(),
                rule.getDiscountPercentage() + "%"
            });
        }
    }

    // ADD / EDIT FORM
    private void showRuleForm(DiscountRule existingRule) {

        JTextField categoryField = new JTextField(
            existingRule == null ? "" :
                String.valueOf(existingRule.getCategoryId())
        );

        JTextField daysField = new JTextField(
            existingRule == null ? "" :
                String.valueOf(existingRule.getDaysBeforeExpiry())
        );

        JTextField percentageField = new JTextField(
            existingRule == null ? "" :
                existingRule.getDiscountPercentage().toString()
        );

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

        form.add(new JLabel("Category ID:"));
        form.add(categoryField);

        form.add(new JLabel("Days Before Expiry:"));
        form.add(daysField);

        form.add(new JLabel("Discount Percentage:"));
        form.add(percentageField);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            existingRule == null
                ? "Add Discount Rule" : "Edit Discount Rule",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            int categoryId = Integer.parseInt(
                categoryField.getText().trim()
            );

            int days = Integer.parseInt(
                daysField.getText().trim()
            );

            BigDecimal percentage = new BigDecimal(
                percentageField.getText().trim()
            );

            if (categoryId <= 0 || days < 0 ||
                percentage.signum() <= 0 ||
                percentage.compareTo(new BigDecimal("100")) > 0) {

                throw new IllegalArgumentException(
                    "Enter valid category, expiry days and discount."
                );
            }

            DiscountRule rule = new DiscountRule(
                existingRule == null
                    ? 0 : existingRule.getRuleId(),
                categoryId,
                days,
                percentage
            );

            boolean success;

            if (existingRule == null) {
                success = ruleDAO.addRule(rule);
            } else {
                success = ruleDAO.updateRule(rule);
            }

            if (success) {

                JOptionPane.showMessageDialog(
                    this,
                    "Discount rule saved successfully!"
                );

                loadRules();
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numeric values.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException | SQLException e) {
            showError(e);
        }
    }

    // EDIT SELECTED RULE
    private void editSelectedRule() {

        int row = ruleTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Select a discount rule first."
            );
            return;
        }

        int ruleId = (int) tableModel.getValueAt(row, 0);

        try {

            DiscountRule rule = ruleDAO.getRuleById(ruleId);

            if (rule != null) {
                showRuleForm(rule);
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    // DELETE SELECTED RULE
    private void deleteSelectedRule() {

        int row = ruleTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Select a discount rule first."
            );
            return;
        }

        int ruleId = (int) tableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this discount rule?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (ruleDAO.deleteRule(ruleId)) {

                JOptionPane.showMessageDialog(
                    this, "Discount rule deleted successfully!"
                );

                loadRules();
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void showError(Exception e) {

        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Discount Management Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
