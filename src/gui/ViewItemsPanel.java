package gui;

import controller.LibraryManager;
import model.LibraryItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class ViewItemsPanel extends JPanel {
    private LibraryManager manager;
    private JTable table;
    private DefaultTableModel tableModel;

    public ViewItemsPanel(LibraryManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout());
        
        String[] columns = {"ID", "Type", "Title", "Author", "Year", "Availability", "Extra Info"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        table = new JTable(tableModel);
        
        // Custom renderer for Availability column
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if ("Available".equals(value)) {
                    c.setForeground(new Color(0, 150, 0));
                } else {
                    c.setForeground(Color.RED);
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton deleteBtn = new JButton("Delete Selected");
        deleteBtn.addActionListener(e -> deleteSelected());
        bottomPanel.add(deleteBtn);
        add(bottomPanel, BorderLayout.SOUTH);
        
        refreshTable();
    }
    
    private void deleteSelected() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            String id = (String) tableModel.getValueAt(selectedRow, 0);
            LibraryItem toDelete = null;
            for (LibraryItem item : manager.getInventory()) {
                if (item.getId().equals(id)) {
                    toDelete = item;
                    break;
                }
            }
            if (toDelete != null) {
                int confirm = JOptionPane.showConfirmDialog(this, "Delete " + toDelete.getTitle() + "?");
                if (confirm == JOptionPane.YES_OPTION) {
                    manager.deleteItem(toDelete);
                    refreshTable();
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an item to delete.");
        }
    }
    
    public void refreshTable() {
        tableModel.setRowCount(0);
        for (LibraryItem item : manager.getInventory()) {
            Object[] row = {
                item.getId(),
                item.getType(),
                item.getTitle(),
                item.getAuthor(),
                item.getYear(),
                item.isAvailable() ? "Available" : "Borrowed",
                item.getExtraInfo()
            };
            tableModel.addRow(row);
        }
    }
}
